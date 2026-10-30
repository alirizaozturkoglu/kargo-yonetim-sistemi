package com.kargo.arac.servis;

import com.kargo.arac.dto.AracCevabi;
import com.kargo.arac.dto.AracEkleIstegi;
import com.kargo.arac.model.AracDurumu;
import com.kargo.arac.model.AracTuru;
import com.kargo.guvenlik.OturumdakiPersonel;

import java.util.List;

public interface AracServisi {

    AracCevabi ekle(AracEkleIstegi istek, OturumdakiPersonel oturum);

    List<AracCevabi> listele(Long subeId, AracDurumu durum, AracTuru tur, OturumdakiPersonel oturum);

    AracCevabi getir(Long id, OturumdakiPersonel oturum);

    AracCevabi gorevliAta(Long id, Long gorevliId, OturumdakiPersonel oturum);

    AracCevabi durumDegistir(Long id, AracDurumu durum, OturumdakiPersonel oturum);

    AracCevabi kargoYukle(Long id, String takipNo, OturumdakiPersonel oturum);

    AracCevabi kargoIndir(Long id, String takipNo, OturumdakiPersonel oturum);
}
