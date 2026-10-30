package com.kargo.kargo.servis;

import com.kargo.kargo.dto.TakipCevabi;

public interface KargoSorgulamaServisi {

    TakipCevabi takipNoIleSorgula(String takipNo);
}
