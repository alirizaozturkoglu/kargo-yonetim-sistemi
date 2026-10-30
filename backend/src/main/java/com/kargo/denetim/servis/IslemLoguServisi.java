package com.kargo.denetim.servis;

import com.kargo.denetim.IslemOlayi;
import com.kargo.denetim.dto.IslemLoguCevabi;
import com.kargo.denetim.model.IslemTuru;
import com.kargo.ortak.web.SayfaCevabi;

import java.time.LocalDate;

public interface IslemLoguServisi {

    void kaydet(IslemOlayi olay);

    SayfaCevabi<IslemLoguCevabi> listele(IslemTuru tur, String kullaniciAdi, LocalDate baslangic, LocalDate bitis,
                                         int sayfa, int boyut);
}
