package com.kargo.personel.servis;

import com.kargo.denetim.IslemOlayi;
import com.kargo.denetim.model.IslemTuru;
import com.kargo.guvenlik.OturumdakiPersonel;
import com.kargo.ortak.istisna.IsKuraliIhlaliException;
import com.kargo.ortak.istisna.KaynakBulunamadiException;
import com.kargo.ortak.istisna.ZatenVarException;
import com.kargo.ortak.model.Telefon;
import com.kargo.ortak.web.SayfaCevabi;
import com.kargo.personel.dto.PersonelCevabi;
import com.kargo.personel.dto.PersonelEkleIstegi;
import com.kargo.personel.dto.PersonelGuncelleIstegi;
import com.kargo.personel.dto.SifreSifirlaIstegi;
import com.kargo.personel.model.KargoGorevlisi;
import com.kargo.personel.model.Personel;
import com.kargo.personel.model.Rol;
import com.kargo.personel.model.Yonetici;
import com.kargo.personel.repository.PersonelRepository;
import com.kargo.personel.repository.PersonelSpesifikasyonlari;
import com.kargo.sube.model.Sube;
import com.kargo.sube.servis.SubeServisi;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
@Transactional
public class PersonelServisiImpl implements PersonelServisi {

    private static final Sort LISTE_SIRASI = Sort.by("soyad", "ad", "id");

    private final PersonelRepository personelRepository;
    private final SubeServisi subeServisi;
    private final PasswordEncoder sifreKodlayici;
    private final ApplicationEventPublisher olayYayinci;
    private final Clock saat;

    public PersonelServisiImpl(PersonelRepository personelRepository,
                               SubeServisi subeServisi,
                               PasswordEncoder sifreKodlayici,
                               ApplicationEventPublisher olayYayinci,
                               Clock saat) {
        this.personelRepository = personelRepository;
        this.subeServisi = subeServisi;
        this.sifreKodlayici = sifreKodlayici;
        this.olayYayinci = olayYayinci;
        this.saat = saat;
    }

    @Override
    public PersonelCevabi ekle(PersonelEkleIstegi istek, OturumdakiPersonel islemYapan) {
        String kullaniciAdi = Personel.kullaniciAdiDogrula(istek.kullaniciAdi());
        if (personelRepository.kullaniciAdiVarMi(kullaniciAdi)) {
            throw new ZatenVarException("Bu kullanıcı adı zaten kullanılıyor.");
        }
        SifreKurali.dogrula(istek.sifre(), kullaniciAdi);
        Sube sube = subeyiGetir(istek.subeId());
        Telefon telefon = telefonOlustur(istek.telefon());
        String sifreOzeti = sifreKodlayici.encode(istek.sifre());
        Personel personel = switch (istek.rol()) {
            case GOREVLI -> new KargoGorevlisi(istek.ad(), istek.soyad(), telefon, kullaniciAdi, sifreOzeti, sube);
            case YONETICI -> new Yonetici(istek.ad(), istek.soyad(), telefon, kullaniciAdi, sifreOzeti, sube);
        };
        Personel kaydedilen = personelRepository.save(personel);
        olay(IslemTuru.PERSONEL_EKLENDI, islemYapan, kaydedilen, "rol=" + kaydedilen.rol());
        return cevap(kaydedilen);
    }

    @Override
    @Transactional(readOnly = true)
    public SayfaCevabi<PersonelCevabi> listele(Rol rol, Long subeId, Boolean aktif, String arama, int sayfa, int boyut) {
        return SayfaCevabi.olustur(
                personelRepository.findAll(PersonelSpesifikasyonlari.filtrele(rol, subeId, aktif, arama),
                        PageRequest.of(sayfa, boyut, LISTE_SIRASI)),
                this::cevap);
    }

    @Override
    @Transactional(readOnly = true)
    public PersonelCevabi getir(Long id) {
        return cevap(personeliBul(id));
    }

    @Override
    public PersonelCevabi guncelle(Long id, PersonelGuncelleIstegi istek, OturumdakiPersonel islemYapan) {
        Personel personel = personeliBul(id);
        personel.bilgileriGuncelle(istek.ad(), istek.soyad(), telefonOlustur(istek.telefon()), subeyiGetir(istek.subeId()));
        olay(IslemTuru.PERSONEL_GUNCELLENDI, islemYapan, personel, null);
        return cevap(personel);
    }

    @Override
    public PersonelCevabi aktiflikDegistir(Long id, boolean aktif, OturumdakiPersonel islemYapan) {
        Personel personel = personeliBul(id);
        if (!aktif) {
            if (personel.id().equals(islemYapan.id())) {
                throw new IsKuraliIhlaliException("Kendi hesabınızı pasifleştiremezsiniz.");
            }
            if (personel instanceof Yonetici && personel.aktifMi() && personelRepository.aktifYoneticiSayisi() <= 1) {
                throw new IsKuraliIhlaliException("Sistemdeki son aktif yönetici pasifleştirilemez.");
            }
        }
        personel.aktiflikDegistir(aktif);
        olay(IslemTuru.PERSONEL_AKTIFLIK_DEGISTI, islemYapan, personel, "aktif=" + aktif);
        return cevap(personel);
    }

    @Override
    public void sifreSifirla(Long id, SifreSifirlaIstegi istek, OturumdakiPersonel islemYapan) {
        if (id.equals(islemYapan.id())) {
            throw new IsKuraliIhlaliException("Kendi şifrenizi şifre değiştirme ekranından değiştirin.");
        }
        Personel personel = personeliBul(id);
        SifreKurali.dogrula(istek.yeniSifre(), personel.kullaniciAdi());
        personel.sifreyiDegistir(sifreKodlayici.encode(istek.yeniSifre()));
        olay(IslemTuru.SIFRE_SIFIRLANDI, islemYapan, personel, null);
    }

    @Override
    public PersonelCevabi kilidiAc(Long id, OturumdakiPersonel islemYapan) {
        Personel personel = personeliBul(id);
        personel.kilidiAc();
        olay(IslemTuru.PERSONEL_KILIDI_ACILDI, islemYapan, personel, null);
        return cevap(personel);
    }

    @Override
    @Transactional(readOnly = true)
    public Personel aktifPersoneliGetir(Long id) {
        Personel personel = personeliBul(id);
        if (!personel.aktifMi()) {
            throw new IsKuraliIhlaliException("Personel aktif değil.");
        }
        return personel;
    }

    @Override
    @Transactional(readOnly = true)
    public KargoGorevlisi aktifGorevliyiGetir(Long id) {
        if (aktifPersoneliGetir(id) instanceof KargoGorevlisi gorevli) {
            return gorevli;
        }
        throw new IsKuraliIhlaliException("Seçilen personel kargo görevlisi değil.");
    }

    private void olay(IslemTuru tur, OturumdakiPersonel islemYapan, Personel hedef, String ayrinti) {
        olayYayinci.publishEvent(new IslemOlayi(tur, islemYapan.kullaniciAdi(), "personel:" + hedef.kullaniciAdi(), ayrinti));
    }

    private Personel personeliBul(Long id) {
        return personelRepository.findById(id).orElseThrow(() -> new KaynakBulunamadiException("Personel"));
    }

    private Sube subeyiGetir(Long subeId) {
        return subeId == null ? null : subeServisi.aktifSubeyiGetir(subeId);
    }

    private static Telefon telefonOlustur(String telefon) {
        return telefon == null || telefon.isBlank() ? null : Telefon.olustur(telefon);
    }

    private PersonelCevabi cevap(Personel personel) {
        return PersonelCevabi.olustur(personel, Instant.now(saat));
    }
}
