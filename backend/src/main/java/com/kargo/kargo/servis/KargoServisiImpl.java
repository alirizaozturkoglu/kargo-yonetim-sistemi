package com.kargo.kargo.servis;

import com.kargo.guvenlik.OturumdakiPersonel;
import com.kargo.kargo.dto.BoyutIstegi;
import com.kargo.kargo.dto.DurumGuncelleIstegi;
import com.kargo.kargo.dto.HareketCevabi;
import com.kargo.kargo.dto.IptalIstegi;
import com.kargo.kargo.dto.KargoAyrintiCevabi;
import com.kargo.kargo.dto.KargoOlusturIstegi;
import com.kargo.kargo.dto.KargoOzetCevabi;
import com.kargo.kargo.dto.SecenekCevaplari.DurumSecenegi;
import com.kargo.kargo.fabrika.KargoFabrikasi;
import com.kargo.kargo.model.HareketKaydi;
import com.kargo.kargo.model.Kargo;
import com.kargo.kargo.model.KargoBilgileri;
import com.kargo.kargo.model.KargoDurumu;
import com.kargo.kargo.model.UcretTarifesi;
import com.kargo.kargo.olay.KargoDurumuDegistiOlayi;
import com.kargo.kargo.olay.KargoOlusturulduOlayi;
import com.kargo.kargo.repository.KargoRepository;
import com.kargo.kargo.repository.KargoSpesifikasyonlari;
import com.kargo.kargo.repository.KargoSpesifikasyonlari.KargoFiltresi;
import com.kargo.kargo.takipno.TakipNumarasiUretici;
import com.kargo.kisi.dto.MusteriIstegi;
import com.kargo.kisi.model.Alici;
import com.kargo.kisi.model.Gonderici;
import com.kargo.kisi.servis.MusteriServisi;
import com.kargo.ortak.istisna.DogrulamaException;
import com.kargo.ortak.istisna.KaynakBulunamadiException;
import com.kargo.ortak.istisna.YetkisizIslemException;
import com.kargo.ortak.model.Boyut;
import com.kargo.ortak.web.SayfaCevabi;
import com.kargo.ortak.zaman.IsGunu;
import com.kargo.personel.model.Personel;
import com.kargo.personel.model.Yetki;
import com.kargo.personel.servis.PersonelServisi;
import com.kargo.sube.model.Sube;
import com.kargo.sube.servis.SubeServisi;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class KargoServisiImpl implements KargoServisi {

    private static final int TAKIP_NO_DENEME_SAYISI = 5;
    private static final Sort LISTE_SIRASI = Sort.by(Sort.Direction.DESC, "olusturulmaZamani", "id");

    private final KargoRepository kargoRepository;
    private final KargoFabrikasi kargoFabrikasi;
    private final TakipNumarasiUretici takipNumarasiUretici;
    private final KargoErisimDenetcisi erisimDenetcisi;
    private final MusteriServisi musteriServisi;
    private final SubeServisi subeServisi;
    private final PersonelServisi personelServisi;
    private final UcretTarifesi ucretTarifesi;
    private final ApplicationEventPublisher olayYayinci;
    private final Clock saat;

    public KargoServisiImpl(KargoRepository kargoRepository,
                            KargoFabrikasi kargoFabrikasi,
                            TakipNumarasiUretici takipNumarasiUretici,
                            KargoErisimDenetcisi erisimDenetcisi,
                            MusteriServisi musteriServisi,
                            SubeServisi subeServisi,
                            PersonelServisi personelServisi,
                            UcretTarifesi ucretTarifesi,
                            ApplicationEventPublisher olayYayinci,
                            Clock saat) {
        this.kargoRepository = kargoRepository;
        this.kargoFabrikasi = kargoFabrikasi;
        this.takipNumarasiUretici = takipNumarasiUretici;
        this.erisimDenetcisi = erisimDenetcisi;
        this.musteriServisi = musteriServisi;
        this.subeServisi = subeServisi;
        this.personelServisi = personelServisi;
        this.ucretTarifesi = ucretTarifesi;
        this.olayYayinci = olayYayinci;
        this.saat = saat;
    }

    @Override
    public KargoAyrintiCevabi olustur(KargoOlusturIstegi istek, OturumdakiPersonel oturum) {
        Personel olusturan = personelServisi.aktifPersoneliGetir(oturum.id());
        Sube cikisSubesi = cikisSubesiniBelirle(istek.cikisSubeId(), olusturan, oturum);
        Sube varisSubesi = subeServisi.aktifSubeyiGetir(istek.varisSubeId());
        Gonderici gonderici = gondericiyiBelirle(istek.gondericiId(), istek.yeniGonderici(), oturum);
        Alici alici = aliciyiBelirle(istek.aliciId(), istek.yeniAlici(), oturum);
        Instant simdi = Instant.now(saat);
        KargoBilgileri bilgiler = new KargoBilgileri(
                benzersizTakipNumarasi(), gonderici, alici, cikisSubesi, varisSubesi, istek.agirlikKg(),
                boyut(istek.boyut()), istek.icerikAciklamasi(), olusturan, simdi, IsGunu.bugun(saat), ucretTarifesi);
        Kargo kargo = kargoRepository.save(kargoFabrikasi.olustur(istek.tur(), bilgiler, istek.beyanDegeri()));
        olayYayinci.publishEvent(new KargoOlusturulduOlayi(kargo.takipNo(), kargo.tur(),
                cikisSubesi.kod(), varisSubesi.kod(), oturum.kullaniciAdi(), simdi));
        return KargoAyrintiCevabi.olustur(kargo, IsGunu.bugun(saat));
    }

    @Override
    @Transactional(readOnly = true)
    public KargoAyrintiCevabi getir(String takipNo, OturumdakiPersonel oturum) {
        return KargoAyrintiCevabi.olustur(goruntulenebilirKargo(takipNo, oturum), IsGunu.bugun(saat));
    }

    @Override
    @Transactional(readOnly = true)
    public SayfaCevabi<KargoOzetCevabi> listele(KargoFiltresi filtre, int sayfa, int boyut, OturumdakiPersonel oturum) {
        LocalDate bugun = IsGunu.bugun(saat);
        KargoFiltresi erisimliFiltre = filtre.erisimSubesiyle(
                erisimDenetcisi.tumSubelereErisebilirMi(oturum) ? null : oturum.subeId());
        return SayfaCevabi.olustur(
                kargoRepository.findAll(KargoSpesifikasyonlari.filtrele(erisimliFiltre, bugun),
                        PageRequest.of(sayfa, boyut, LISTE_SIRASI)),
                kargo -> KargoOzetCevabi.olustur(kargo, bugun));
    }

    @Override
    @Transactional(readOnly = true)
    public List<HareketCevabi> hareketler(String takipNo, OturumdakiPersonel oturum) {
        return goruntulenebilirKargo(takipNo, oturum).hareketler().stream().map(HareketCevabi::olustur).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DurumSecenegi> sonrakiDurumlar(String takipNo, OturumdakiPersonel oturum) {
        Kargo kargo = goruntulenebilirKargo(takipNo, oturum);
        return kargo.durum().sonrakiler().stream()
                .filter(durum -> durum != KargoDurumu.VARIS_SUBESINDE
                        || kargo.durum() != KargoDurumu.SUBEDE_KABUL
                        || kargo.ayniSehirIciMi())
                .filter(durum -> durum != KargoDurumu.IPTAL || oturum.yetkisiVarMi(Yetki.KARGO_IPTAL))
                .map(DurumSecenegi::olustur)
                .toList();
    }

    @Override
    public KargoAyrintiCevabi durumGuncelle(String takipNo, DurumGuncelleIstegi istek, OturumdakiPersonel oturum) {
        if (istek.yeniDurum() == KargoDurumu.IPTAL && !oturum.yetkisiVarMi(Yetki.KARGO_IPTAL)) {
            throw new YetkisizIslemException("Kargo iptal etme yetkiniz yok.");
        }
        Kargo kargo = kargoyuBul(takipNo);
        erisimDenetcisi.durumGuncellemeyiDogrula(oturum, kargo, istek.yeniDurum());
        durumuDegistir(kargo, istek.yeniDurum(), istek.aciklama(), oturum);
        return KargoAyrintiCevabi.olustur(kargo, IsGunu.bugun(saat));
    }

    @Override
    public KargoAyrintiCevabi iptalEt(String takipNo, IptalIstegi istek, OturumdakiPersonel oturum) {
        Kargo kargo = kargoyuBul(takipNo);
        erisimDenetcisi.durumGuncellemeyiDogrula(oturum, kargo, KargoDurumu.IPTAL);
        durumuDegistir(kargo, KargoDurumu.IPTAL, istek.aciklama(), oturum);
        return KargoAyrintiCevabi.olustur(kargo, IsGunu.bugun(saat));
    }

    @Override
    public Kargo islemYapilabilirKargoyuGetir(String takipNo, OturumdakiPersonel oturum) {
        Kargo kargo = kargoyuBul(takipNo);
        erisimDenetcisi.subeyeErisimiDogrula(oturum, kargo.mevcutSube());
        return kargo;
    }

    private void durumuDegistir(Kargo kargo, KargoDurumu yeniDurum, String aciklama, OturumdakiPersonel oturum) {
        Personel islemYapan = personelServisi.aktifPersoneliGetir(oturum.id());
        HareketKaydi hareket = kargo.durumDegistir(yeniDurum, aciklama, islemYapan, Instant.now(saat));
        kargoRepository.flush();
        olayYayinci.publishEvent(new KargoDurumuDegistiOlayi(
                kargo.takipNo(),
                hareket.oncekiDurum(),
                hareket.yeniDurum(),
                hareket.sube() == null ? null : hareket.sube().kod(),
                oturum.kullaniciAdi(),
                hareket.aciklama(),
                hareket.zaman()));
    }

    private Kargo goruntulenebilirKargo(String takipNo, OturumdakiPersonel oturum) {
        Kargo kargo = kargoyuBul(takipNo);
        erisimDenetcisi.goruntulemeyiDogrula(oturum, kargo);
        return kargo;
    }

    private Kargo kargoyuBul(String takipNo) {
        return kargoRepository.takipNoIleBul(takipNo).orElseThrow(() -> new KaynakBulunamadiException("Kargo"));
    }

    private Sube cikisSubesiniBelirle(Long istenenSubeId, Personel olusturan, OturumdakiPersonel oturum) {
        if (!erisimDenetcisi.tumSubelereErisebilirMi(oturum)) {
            return subeServisi.aktifSubeyiGetir(olusturan.sube().id());
        }
        if (istenenSubeId == null) {
            throw new DogrulamaException("Çıkış şubesi seçilmeli.");
        }
        return subeServisi.aktifSubeyiGetir(istenenSubeId);
    }

    private Gonderici gondericiyiBelirle(Long id, MusteriIstegi yeni, OturumdakiPersonel oturum) {
        tekKaynakMi(id, yeni, "gönderici");
        return id != null ? musteriServisi.gondericiGetir(id) : musteriServisi.yeniGonderici(yeni, oturum.kullaniciAdi());
    }

    private Alici aliciyiBelirle(Long id, MusteriIstegi yeni, OturumdakiPersonel oturum) {
        tekKaynakMi(id, yeni, "alıcı");
        return id != null ? musteriServisi.aliciGetir(id) : musteriServisi.yeniAlici(yeni, oturum.kullaniciAdi());
    }

    private static void tekKaynakMi(Long id, MusteriIstegi yeni, String rol) {
        if ((id == null) == (yeni == null)) {
            throw new DogrulamaException("Ya kayıtlı bir " + rol + " seçin ya da yeni " + rol + " bilgisi girin.");
        }
    }

    private String benzersizTakipNumarasi() {
        for (int deneme = 0; deneme < TAKIP_NO_DENEME_SAYISI; deneme++) {
            String takipNo = takipNumarasiUretici.uret();
            if (!kargoRepository.takipNoVarMi(takipNo)) {
                return takipNo;
            }
        }
        throw new IllegalStateException("Benzersiz takip numarası üretilemedi.");
    }

    private static Boyut boyut(BoyutIstegi istek) {
        return new Boyut(istek.enCm(), istek.boyCm(), istek.yukseklikCm());
    }
}
