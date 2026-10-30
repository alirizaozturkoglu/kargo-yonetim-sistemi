package com.kargo.sube.dto;

import com.kargo.sube.model.Sube;

public record SubeOzeti(Long id, String kod, String ad) {

    public static SubeOzeti olustur(Sube sube) {
        if (sube == null) {
            return null;
        }
        return new SubeOzeti(sube.id(), sube.kod(), sube.ad());
    }
}
