package com.kargo.sube.dto;

import com.kargo.sube.model.Sube;

public record SubeCevabi(Long id, String kod, String ad, String il, boolean aktif) {

    public static SubeCevabi olustur(Sube sube) {
        return new SubeCevabi(sube.id(), sube.kod(), sube.ad(), sube.il(), sube.aktifMi());
    }
}
