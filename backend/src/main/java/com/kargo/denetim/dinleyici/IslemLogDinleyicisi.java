package com.kargo.denetim.dinleyici;

import com.kargo.denetim.IslemOlayi;
import com.kargo.denetim.model.IslemTuru;
import com.kargo.denetim.servis.IslemLoguServisi;
import com.kargo.kargo.olay.KargoAracHareketiOlayi;
import com.kargo.kargo.olay.KargoDurumuDegistiOlayi;
import com.kargo.kargo.olay.KargoOlusturulduOlayi;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class IslemLogDinleyicisi {

    private final IslemLoguServisi islemLoguServisi;

    public IslemLogDinleyicisi(IslemLoguServisi islemLoguServisi) {
        this.islemLoguServisi = islemLoguServisi;
    }

    @TransactionalEventListener(fallbackExecution = true)
    public void islemYapildi(IslemOlayi olay) {
        islemLoguServisi.kaydet(olay);
    }

    @TransactionalEventListener(fallbackExecution = true)
    public void kargoOlusturuldu(KargoOlusturulduOlayi olay) {
        islemLoguServisi.kaydet(new IslemOlayi(IslemTuru.KARGO_OLUSTURULDU, olay.islemYapanKullaniciAdi(),
                "kargo:" + olay.takipNo(), "tur=" + olay.tur() + ", " + olay.cikisSubeKodu() + " -> " + olay.varisSubeKodu()));
    }

    @TransactionalEventListener(fallbackExecution = true)
    public void durumDegisti(KargoDurumuDegistiOlayi olay) {
        islemLoguServisi.kaydet(new IslemOlayi(IslemTuru.KARGO_DURUMU_DEGISTI, olay.islemYapanKullaniciAdi(),
                "kargo:" + olay.takipNo(), olay.oncekiDurum() + " -> " + olay.yeniDurum()));
    }

    @TransactionalEventListener(fallbackExecution = true)
    public void aracHareketi(KargoAracHareketiOlayi olay) {
        islemLoguServisi.kaydet(new IslemOlayi(
                olay.yuklendi() ? IslemTuru.KARGO_ARACA_YUKLENDI : IslemTuru.KARGO_ARACTAN_INDIRILDI,
                olay.islemYapanKullaniciAdi(), "kargo:" + olay.takipNo(), "arac=" + olay.plaka()));
    }
}
