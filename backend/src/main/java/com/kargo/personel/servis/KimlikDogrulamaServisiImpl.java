package com.kargo.personel.servis;

import com.kargo.denetim.IslemOlayi;
import com.kargo.denetim.model.IslemTuru;
import com.kargo.guvenlik.GuvenlikOzellikleri;
import com.kargo.guvenlik.JwtServisi;
import com.kargo.guvenlik.OturumdakiPersonel;
import com.kargo.ortak.istisna.DogrulamaException;
import com.kargo.ortak.istisna.HataliGirisException;
import com.kargo.ortak.istisna.IsKuraliIhlaliException;
import com.kargo.ortak.istisna.KaynakBulunamadiException;
import com.kargo.personel.dto.GirisCevabi;
import com.kargo.personel.dto.GirisIstegi;
import com.kargo.personel.dto.PersonelCevabi;
import com.kargo.personel.dto.SifreDegistirIstegi;
import com.kargo.personel.model.Personel;
import com.kargo.personel.repository.PersonelRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class KimlikDogrulamaServisiImpl implements KimlikDogrulamaServisi {

    private static final Logger LOG = LoggerFactory.getLogger(KimlikDogrulamaServisiImpl.class);
    private static final String TOKEN_TIPI = "Bearer";

    private final PersonelRepository personelRepository;
    private final PasswordEncoder sifreKodlayici;
    private final JwtServisi jwtServisi;
    private final GuvenlikOzellikleri.Giris girisAyarlari;
    private final ApplicationEventPublisher olayYayinci;
    private final Clock saat;
    private final String sahteSifreOzeti;

    public KimlikDogrulamaServisiImpl(PersonelRepository personelRepository,
                                      PasswordEncoder sifreKodlayici,
                                      JwtServisi jwtServisi,
                                      GuvenlikOzellikleri ozellikler,
                                      ApplicationEventPublisher olayYayinci,
                                      Clock saat) {
        this.personelRepository = personelRepository;
        this.sifreKodlayici = sifreKodlayici;
        this.jwtServisi = jwtServisi;
        this.girisAyarlari = ozellikler.guvenlik();
        this.olayYayinci = olayYayinci;
        this.saat = saat;
        this.sahteSifreOzeti = sifreKodlayici.encode(UUID.randomUUID().toString());
    }

    @Override
    @Transactional(noRollbackFor = HataliGirisException.class)
    public GirisCevabi girisYap(GirisIstegi istek) {
        Instant simdi = Instant.now(saat);
        Optional<Personel> bulunan = normallestirilmisKullaniciAdi(istek.kullaniciAdi())
                .flatMap(personelRepository::kullaniciAdiylaBul);
        if (bulunan.isEmpty() || !bulunan.get().aktifMi() || bulunan.get().kilitliMi(simdi)) {
            sifreKodlayici.matches(istek.sifre(), sahteSifreOzeti);
            olay(IslemTuru.GIRIS_BASARISIZ, bulunan.map(Personel::kullaniciAdi).orElse(null),
                    "hesap bulunamadı, pasif ya da kilitli");
            throw new HataliGirisException();
        }
        Personel personel = bulunan.get();
        if (!personel.sifreEslesiyorMu(istek.sifre(), sifreKodlayici)) {
            boolean kilitlendi = personel.basarisizGirisKaydet(
                    simdi, girisAyarlari.enFazlaBasarisizGiris(), girisAyarlari.kilitSuresi());
            olay(IslemTuru.GIRIS_BASARISIZ, personel.kullaniciAdi(), "hatalı şifre");
            if (kilitlendi) {
                LOG.warn("Hesap çok sayıda hatalı giriş nedeniyle geçici olarak kilitlendi: personelId={}", personel.id());
                olay(IslemTuru.HESAP_KILITLENDI, personel.kullaniciAdi(), null);
            }
            throw new HataliGirisException();
        }
        personel.girisBasarili();
        olay(IslemTuru.GIRIS_BASARILI, personel.kullaniciAdi(), null);
        return girisCevabi(personel, simdi);
    }

    @Override
    @Transactional(readOnly = true)
    public PersonelCevabi benKimim(Long personelId) {
        return PersonelCevabi.olustur(personeliBul(personelId), Instant.now(saat));
    }

    @Override
    @Transactional(noRollbackFor = IsKuraliIhlaliException.class)
    public GirisCevabi sifreDegistir(Long personelId, SifreDegistirIstegi istek) {
        Instant simdi = Instant.now(saat);
        Personel personel = personeliBul(personelId);
        if (personel.kilitliMi(simdi)) {
            throw new IsKuraliIhlaliException("Çok sayıda hatalı deneme yapıldı. Lütfen daha sonra tekrar deneyin.");
        }
        if (!personel.sifreEslesiyorMu(istek.mevcutSifre(), sifreKodlayici)) {
            personel.basarisizGirisKaydet(simdi, girisAyarlari.enFazlaBasarisizGiris(), girisAyarlari.kilitSuresi());
            throw new IsKuraliIhlaliException("Mevcut şifre hatalı.");
        }
        if (personel.sifreEslesiyorMu(istek.yeniSifre(), sifreKodlayici)) {
            throw new IsKuraliIhlaliException("Yeni şifre mevcut şifreyle aynı olamaz.");
        }
        SifreKurali.dogrula(istek.yeniSifre(), personel.kullaniciAdi());
        personel.sifreyiDegistir(sifreKodlayici.encode(istek.yeniSifre()));
        personelRepository.flush();
        olay(IslemTuru.SIFRE_DEGISTI, personel.kullaniciAdi(), null);
        return girisCevabi(personel, Instant.now(saat));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OturumdakiPersonel> oturumuDogrula(Long personelId, int tokenSurumu) {
        return personelRepository.findById(personelId)
                .filter(Personel::aktifMi)
                .filter(personel -> personel.tokenSurumu() == tokenSurumu)
                .map(personel -> new OturumdakiPersonel(
                        personel.id(),
                        personel.kullaniciAdi(),
                        personel.rol(),
                        personel.sube() == null ? null : personel.sube().id(),
                        personel.yetkiler()));
    }

    private GirisCevabi girisCevabi(Personel personel, Instant simdi) {
        return new GirisCevabi(
                jwtServisi.tokenUret(personel.id(), personel.tokenSurumu()),
                TOKEN_TIPI,
                jwtServisi.gecerlilikSaniye(),
                PersonelCevabi.olustur(personel, simdi));
    }

    private void olay(IslemTuru tur, String kullaniciAdi, String ayrinti) {
        String hedef = kullaniciAdi == null ? "(geçersiz kullanıcı adı)" : "personel:" + kullaniciAdi;
        olayYayinci.publishEvent(new IslemOlayi(tur, kullaniciAdi, hedef, ayrinti));
    }

    private Personel personeliBul(Long personelId) {
        return personelRepository.findById(personelId).orElseThrow(() -> new KaynakBulunamadiException("Personel"));
    }

    private static Optional<String> normallestirilmisKullaniciAdi(String hamKullaniciAdi) {
        try {
            return Optional.of(Personel.kullaniciAdiDogrula(hamKullaniciAdi));
        } catch (DogrulamaException hata) {
            return Optional.empty();
        }
    }
}
