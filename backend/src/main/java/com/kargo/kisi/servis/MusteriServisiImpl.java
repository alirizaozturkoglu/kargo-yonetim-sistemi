package com.kargo.kisi.servis;

import com.kargo.denetim.IslemOlayi;
import com.kargo.denetim.model.IslemTuru;
import com.kargo.kisi.dto.AdresIstegi;
import com.kargo.kisi.dto.MusteriCevabi;
import com.kargo.kisi.dto.MusteriIstegi;
import com.kargo.kisi.model.Adres;
import com.kargo.kisi.model.Alici;
import com.kargo.kisi.model.Gonderici;
import com.kargo.kisi.model.Musteri;
import com.kargo.kisi.model.MusteriTuru;
import com.kargo.kisi.repository.MusteriRepository;
import com.kargo.kisi.repository.MusteriSpesifikasyonlari;
import com.kargo.ortak.istisna.KaynakBulunamadiException;
import com.kargo.ortak.istisna.ZatenVarException;
import com.kargo.ortak.model.Telefon;
import com.kargo.ortak.web.SayfaCevabi;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MusteriServisiImpl implements MusteriServisi {

    private static final long YENI_KAYIT = -1L;
    private static final Sort LISTE_SIRASI = Sort.by("soyad", "ad", "id");

    private final MusteriRepository musteriRepository;
    private final ApplicationEventPublisher olayYayinci;

    public MusteriServisiImpl(MusteriRepository musteriRepository, ApplicationEventPublisher olayYayinci) {
        this.musteriRepository = musteriRepository;
        this.olayYayinci = olayYayinci;
    }

    @Override
    public MusteriCevabi ekle(MusteriTuru tur, MusteriIstegi istek, String islemYapan) {
        Musteri musteri = switch (tur) {
            case GONDERICI -> yeniGonderici(istek, islemYapan);
            case ALICI -> yeniAlici(istek, islemYapan);
        };
        return MusteriCevabi.olustur(musteri);
    }

    @Override
    public Gonderici yeniGonderici(MusteriIstegi istek, String islemYapan) {
        Telefon telefon = Telefon.olustur(istek.telefon());
        telefonBenzersizMi(MusteriTuru.GONDERICI, telefon, YENI_KAYIT);
        Gonderici gonderici = musteriRepository.save(
                new Gonderici(istek.ad(), istek.soyad(), telefon, adres(istek.adres()), istek.eposta()));
        eklendiOlayi(gonderici, islemYapan);
        return gonderici;
    }

    @Override
    public Alici yeniAlici(MusteriIstegi istek, String islemYapan) {
        Telefon telefon = Telefon.olustur(istek.telefon());
        telefonBenzersizMi(MusteriTuru.ALICI, telefon, YENI_KAYIT);
        Alici alici = musteriRepository.save(
                new Alici(istek.ad(), istek.soyad(), telefon, adres(istek.adres()), istek.eposta()));
        eklendiOlayi(alici, islemYapan);
        return alici;
    }

    @Override
    public MusteriCevabi guncelle(Long id, MusteriIstegi istek, String islemYapan) {
        Musteri musteri = musteriyiBul(id);
        Telefon telefon = Telefon.olustur(istek.telefon());
        telefonBenzersizMi(musteri.tur(), telefon, musteri.id());
        musteri.bilgileriGuncelle(istek.ad(), istek.soyad(), telefon, adres(istek.adres()), istek.eposta());
        olayYayinci.publishEvent(new IslemOlayi(IslemTuru.MUSTERI_GUNCELLENDI, islemYapan,
                "musteri:" + musteri.id(), musteri.tur().name()));
        return MusteriCevabi.olustur(musteri);
    }

    @Override
    @Transactional(readOnly = true)
    public MusteriCevabi getir(Long id) {
        return MusteriCevabi.olustur(musteriyiBul(id));
    }

    @Override
    @Transactional(readOnly = true)
    public SayfaCevabi<MusteriCevabi> listele(MusteriTuru tur, String telefon, String arama, int sayfa, int boyut) {
        String numara = telefon == null || telefon.isBlank() ? null : Telefon.olustur(telefon).numara();
        return SayfaCevabi.olustur(
                musteriRepository.findAll(MusteriSpesifikasyonlari.filtrele(tur, numara, arama),
                        PageRequest.of(sayfa, boyut, LISTE_SIRASI)),
                MusteriCevabi::olustur);
    }

    @Override
    @Transactional(readOnly = true)
    public Gonderici gondericiGetir(Long id) {
        if (musteriyiBul(id) instanceof Gonderici gonderici) {
            return gonderici;
        }
        throw new KaynakBulunamadiException("Gönderici");
    }

    @Override
    @Transactional(readOnly = true)
    public Alici aliciGetir(Long id) {
        if (musteriyiBul(id) instanceof Alici alici) {
            return alici;
        }
        throw new KaynakBulunamadiException("Alıcı");
    }

    private void telefonBenzersizMi(MusteriTuru tur, Telefon telefon, Long haricId) {
        if (musteriRepository.ayniTelefonluBaskaMusteriVarMi(tur.sinif(), telefon.numara(), haricId)) {
            throw new ZatenVarException("Bu telefon numarasıyla kayıtlı bir " + tur.etiket()
                    + " zaten var. Listeden onu seçin.");
        }
    }

    private void eklendiOlayi(Musteri musteri, String islemYapan) {
        olayYayinci.publishEvent(new IslemOlayi(IslemTuru.MUSTERI_EKLENDI, islemYapan,
                "musteri:" + musteri.id(), musteri.tur().name()));
    }

    private Musteri musteriyiBul(Long id) {
        return musteriRepository.findById(id).orElseThrow(() -> new KaynakBulunamadiException("Müşteri"));
    }

    private static Adres adres(AdresIstegi istek) {
        return new Adres(istek.il(), istek.ilce(), istek.acikAdres(), istek.postaKodu());
    }
}
