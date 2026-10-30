package com.kargo.denetim.dinleyici;

import com.kargo.kargo.olay.KargoAracHareketiOlayi;
import com.kargo.kargo.olay.KargoDurumuDegistiOlayi;
import com.kargo.kargo.olay.KargoOlusturulduOlayi;
import com.kargo.ortak.model.LogMetni;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class HareketLogDinleyicisi {

    private static final Logger HAREKET_LOGU = LoggerFactory.getLogger("HAREKET");

    @TransactionalEventListener(fallbackExecution = true)
    public void kargoOlusturuldu(KargoOlusturulduOlayi olay) {
        HAREKET_LOGU.info("{} | {} | - -> OLUSTURULDU | {} -> {} | {} | {}",
                olay.zaman(), olay.takipNo(), olay.cikisSubeKodu(), olay.varisSubeKodu(),
                LogMetni.temizle(olay.islemYapanKullaniciAdi()), olay.tur());
    }

    @TransactionalEventListener(fallbackExecution = true)
    public void durumDegisti(KargoDurumuDegistiOlayi olay) {
        HAREKET_LOGU.info("{} | {} | {} -> {} | {} | {} | {}",
                olay.zaman(), olay.takipNo(), olay.oncekiDurum(), olay.yeniDurum(),
                olay.subeKodu() == null ? "-" : olay.subeKodu(),
                LogMetni.temizle(olay.islemYapanKullaniciAdi()), LogMetni.temizle(olay.aciklama()));
    }

    @TransactionalEventListener(fallbackExecution = true)
    public void aracHareketi(KargoAracHareketiOlayi olay) {
        HAREKET_LOGU.info("{} | {} | {} {} | {}",
                olay.zaman(), olay.takipNo(), olay.yuklendi() ? "ARACA_YUKLENDI" : "ARACTAN_INDIRILDI",
                olay.plaka(), LogMetni.temizle(olay.islemYapanKullaniciAdi()));
    }
}
