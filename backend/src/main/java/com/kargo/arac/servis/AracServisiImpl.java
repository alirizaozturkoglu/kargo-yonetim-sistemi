package com.kargo.arac.servis;

import com.kargo.arac.dto.AracCevabi;
import com.kargo.arac.dto.AracEkleIstegi;
import com.kargo.arac.model.Arac;
import com.kargo.arac.model.AracDurumu;
import com.kargo.arac.model.AracTuru;
import com.kargo.arac.model.Kamyon;
import com.kargo.arac.model.Kamyonet;
import com.kargo.arac.model.Motosiklet;
import com.kargo.arac.repository.AracRepository;
import com.kargo.denetim.IslemOlayi;
import com.kargo.denetim.model.IslemTuru;
import com.kargo.guvenlik.OturumdakiPersonel;
import com.kargo.kargo.model.Kargo;
import com.kargo.kargo.olay.KargoAracHareketiOlayi;
import com.kargo.kargo.servis.KargoErisimDenetcisi;
import com.kargo.kargo.servis.KargoServisi;
import com.kargo.ortak.istisna.KaynakBulunamadiException;
import com.kargo.ortak.istisna.ZatenVarException;
import com.kargo.personel.model.KargoGorevlisi;
import com.kargo.personel.servis.PersonelServisi;
import com.kargo.sube.model.Sube;
import com.kargo.sube.servis.SubeServisi;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class AracServisiImpl implements AracServisi {

    private final AracRepository aracRepository;
    private final SubeServisi subeServisi;
    private final PersonelServisi personelServisi;
    private final KargoServisi kargoServisi;
    private final KargoErisimDenetcisi erisimDenetcisi;
    private final ApplicationEventPublisher olayYayinci;
    private final Clock saat;

    public AracServisiImpl(AracRepository aracRepository,
                           SubeServisi subeServisi,
                           PersonelServisi personelServisi,
                           KargoServisi kargoServisi,
                           KargoErisimDenetcisi erisimDenetcisi,
                           ApplicationEventPublisher olayYayinci,
                           Clock saat) {
        this.aracRepository = aracRepository;
        this.subeServisi = subeServisi;
        this.personelServisi = personelServisi;
        this.kargoServisi = kargoServisi;
        this.erisimDenetcisi = erisimDenetcisi;
        this.olayYayinci = olayYayinci;
        this.saat = saat;
    }

    @Override
    public AracCevabi ekle(AracEkleIstegi istek, OturumdakiPersonel oturum) {
        String plaka = Arac.plakaDogrula(istek.plaka());
        if (aracRepository.plakaVarMi(plaka)) {
            throw new ZatenVarException("Bu plakayla kayıtlı bir araç zaten var.");
        }
        Sube sube = subeServisi.aktifSubeyiGetir(istek.subeId());
        Arac arac = switch (istek.tur()) {
            case MOTOSIKLET -> new Motosiklet(plaka, sube);
            case KAMYONET -> new Kamyonet(plaka, sube);
            case KAMYON -> new Kamyon(plaka, sube);
        };
        Arac kaydedilen = aracRepository.save(arac);
        islemOlayi(IslemTuru.ARAC_EKLENDI, oturum, kaydedilen, "tur=" + kaydedilen.tur());
        return AracCevabi.olustur(kaydedilen);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AracCevabi> listele(Long subeId, AracDurumu durum, AracTuru tur, OturumdakiPersonel oturum) {
        Long sorguSubesi = erisimDenetcisi.tumSubelereErisebilirMi(oturum) ? subeId : oturum.subeId();
        Class<? extends Arac> sinif = tur == null ? null : switch (tur) {
            case MOTOSIKLET -> Motosiklet.class;
            case KAMYONET -> Kamyonet.class;
            case KAMYON -> Kamyon.class;
        };
        return aracRepository.filtrele(sorguSubesi, durum, sinif).stream().map(AracCevabi::olustur).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AracCevabi getir(Long id, OturumdakiPersonel oturum) {
        return AracCevabi.olustur(erisilebilirArac(id, oturum));
    }

    @Override
    public AracCevabi gorevliAta(Long id, Long gorevliId, OturumdakiPersonel oturum) {
        Arac arac = araciBul(id);
        KargoGorevlisi gorevli = gorevliId == null ? null : personelServisi.aktifGorevliyiGetir(gorevliId);
        arac.gorevliyeAta(gorevli);
        islemOlayi(IslemTuru.ARAC_GOREVLI_ATAMASI, oturum, arac,
                gorevli == null ? "atama kaldırıldı" : "gorevli=" + gorevli.kullaniciAdi());
        return AracCevabi.olustur(arac);
    }

    @Override
    public AracCevabi durumDegistir(Long id, AracDurumu durum, OturumdakiPersonel oturum) {
        Arac arac = araciBul(id);
        arac.durumDegistir(durum);
        islemOlayi(IslemTuru.ARAC_DURUMU_DEGISTI, oturum, arac, "durum=" + durum);
        return AracCevabi.olustur(arac);
    }

    @Override
    public AracCevabi kargoYukle(Long id, String takipNo, OturumdakiPersonel oturum) {
        Arac arac = erisilebilirArac(id, oturum);
        Kargo kargo = kargoServisi.islemYapilabilirKargoyuGetir(takipNo, oturum);
        arac.yukle(kargo);
        aracRepository.flush();
        olayYayinci.publishEvent(new KargoAracHareketiOlayi(kargo.takipNo(), arac.plaka(), true,
                oturum.kullaniciAdi(), Instant.now(saat)));
        return AracCevabi.olustur(arac);
    }

    @Override
    public AracCevabi kargoIndir(Long id, String takipNo, OturumdakiPersonel oturum) {
        Arac arac = erisilebilirArac(id, oturum);
        Kargo kargo = kargoServisi.islemYapilabilirKargoyuGetir(takipNo, oturum);
        arac.indir(kargo);
        aracRepository.flush();
        olayYayinci.publishEvent(new KargoAracHareketiOlayi(kargo.takipNo(), arac.plaka(), false,
                oturum.kullaniciAdi(), Instant.now(saat)));
        return AracCevabi.olustur(arac);
    }

    private Arac erisilebilirArac(Long id, OturumdakiPersonel oturum) {
        Arac arac = araciBul(id);
        erisimDenetcisi.subeyeErisimiDogrula(oturum, arac.sube());
        return arac;
    }

    private Arac araciBul(Long id) {
        return aracRepository.findById(id).orElseThrow(() -> new KaynakBulunamadiException("Araç"));
    }

    private void islemOlayi(IslemTuru tur, OturumdakiPersonel oturum, Arac arac, String ayrinti) {
        olayYayinci.publishEvent(new IslemOlayi(tur, oturum.kullaniciAdi(), "arac:" + arac.plaka(), ayrinti));
    }
}
