package com.kargo.sube.servis;

import com.kargo.denetim.IslemOlayi;
import com.kargo.denetim.model.IslemTuru;
import com.kargo.ortak.istisna.IsKuraliIhlaliException;
import com.kargo.ortak.istisna.KaynakBulunamadiException;
import com.kargo.ortak.istisna.ZatenVarException;
import com.kargo.sube.dto.SubeCevabi;
import com.kargo.sube.dto.SubeEkleIstegi;
import com.kargo.sube.dto.SubeGuncelleIstegi;
import com.kargo.sube.model.Sube;
import com.kargo.sube.repository.SubeRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SubeServisiImpl implements SubeServisi {

    private final SubeRepository subeRepository;
    private final ApplicationEventPublisher olayYayinci;

    public SubeServisiImpl(SubeRepository subeRepository, ApplicationEventPublisher olayYayinci) {
        this.subeRepository = subeRepository;
        this.olayYayinci = olayYayinci;
    }

    @Override
    public SubeCevabi ekle(SubeEkleIstegi istek, String islemYapan) {
        String kod = Sube.kodDogrula(istek.kod());
        if (subeRepository.kodVarMi(kod)) {
            throw new ZatenVarException("Bu şube kodu zaten kullanılıyor.");
        }
        Sube sube = subeRepository.save(new Sube(kod, istek.ad(), istek.il()));
        olay(IslemTuru.SUBE_EKLENDI, islemYapan, sube, null);
        return SubeCevabi.olustur(sube);
    }

    @Override
    public SubeCevabi guncelle(Long id, SubeGuncelleIstegi istek, String islemYapan) {
        Sube sube = subeyiBul(id);
        sube.bilgileriGuncelle(istek.ad(), istek.il());
        olay(IslemTuru.SUBE_GUNCELLENDI, islemYapan, sube, null);
        return SubeCevabi.olustur(sube);
    }

    @Override
    public SubeCevabi aktiflikDegistir(Long id, boolean aktif, String islemYapan) {
        Sube sube = subeyiBul(id);
        sube.aktiflikDegistir(aktif);
        olay(IslemTuru.SUBE_AKTIFLIK_DEGISTI, islemYapan, sube, "aktif=" + aktif);
        return SubeCevabi.olustur(sube);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubeCevabi> listele() {
        return subeRepository.kodaGoreSiraliListe().stream().map(SubeCevabi::olustur).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SubeCevabi getir(Long id) {
        return SubeCevabi.olustur(subeyiBul(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Sube aktifSubeyiGetir(Long id) {
        Sube sube = subeyiBul(id);
        if (!sube.aktifMi()) {
            throw new IsKuraliIhlaliException("Seçilen şube aktif değil.");
        }
        return sube;
    }

    private void olay(IslemTuru tur, String islemYapan, Sube sube, String ayrinti) {
        olayYayinci.publishEvent(new IslemOlayi(tur, islemYapan, "sube:" + sube.kod(), ayrinti));
    }

    private Sube subeyiBul(Long id) {
        return subeRepository.findById(id).orElseThrow(() -> new KaynakBulunamadiException("Şube"));
    }
}
