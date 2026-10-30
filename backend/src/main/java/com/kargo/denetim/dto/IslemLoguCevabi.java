package com.kargo.denetim.dto;

import com.kargo.denetim.model.IslemLogu;
import com.kargo.denetim.model.IslemTuru;

import java.time.Instant;

public record IslemLoguCevabi(Long id, Instant zaman, IslemTuru islemTuru, String yapanKullaniciAdi, String hedef, String ayrinti) {

    public static IslemLoguCevabi olustur(IslemLogu kayit) {
        return new IslemLoguCevabi(kayit.id(), kayit.zaman(), kayit.islemTuru(),
                kayit.yapanKullaniciAdi(), kayit.hedef(), kayit.ayrinti());
    }
}
