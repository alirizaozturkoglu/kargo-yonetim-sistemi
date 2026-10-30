package com.kargo.kargo.servis;

import com.kargo.guvenlik.OturumdakiPersonel;
import com.kargo.kargo.model.Kargo;
import com.kargo.kargo.model.KargoDurumu;
import com.kargo.ortak.istisna.YetkisizIslemException;
import com.kargo.personel.model.Yetki;
import com.kargo.sube.model.Sube;
import org.springframework.stereotype.Component;

@Component
public class KargoErisimDenetcisi {

    public boolean tumSubelereErisebilirMi(OturumdakiPersonel oturum) {
        return oturum.yetkisiVarMi(Yetki.TUM_SUBELER);
    }

    public void goruntulemeyiDogrula(OturumdakiPersonel oturum, Kargo kargo) {
        if (tumSubelereErisebilirMi(oturum)) {
            return;
        }
        if (!ayniSube(oturum, kargo.mevcutSube())
                && !ayniSube(oturum, kargo.cikisSubesi())
                && !ayniSube(oturum, kargo.varisSubesi())) {
            throw new YetkisizIslemException("Bu kargo sizin şubenizle ilgili değil.");
        }
    }

    public void durumGuncellemeyiDogrula(OturumdakiPersonel oturum, Kargo kargo, KargoDurumu yeniDurum) {
        if (tumSubelereErisebilirMi(oturum)) {
            return;
        }
        Sube yetkiliSube = yeniDurum == KargoDurumu.VARIS_SUBESINDE ? kargo.varisSubesi() : kargo.mevcutSube();
        if (!ayniSube(oturum, yetkiliSube)) {
            throw new YetkisizIslemException("Bu işlemi sadece '" + yetkiliSube.ad() + "' şubesinin görevlisi yapabilir.");
        }
    }

    public void subeyeErisimiDogrula(OturumdakiPersonel oturum, Sube sube) {
        if (!tumSubelereErisebilirMi(oturum) && !ayniSube(oturum, sube)) {
            throw new YetkisizIslemException("Sadece kendi şubenizdeki kayıtlarda işlem yapabilirsiniz.");
        }
    }

    private static boolean ayniSube(OturumdakiPersonel oturum, Sube sube) {
        return sube != null && oturum.subeId() != null && oturum.subeId().equals(sube.id());
    }
}
