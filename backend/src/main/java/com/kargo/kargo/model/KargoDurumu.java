package com.kargo.kargo.model;

import java.util.EnumSet;
import java.util.Set;

public enum KargoDurumu {
    OLUSTURULDU("Oluşturuldu"),
    SUBEDE_KABUL("Şubede kabul edildi"),
    TRANSFER_MERKEZINDE("Transfer merkezinde"),
    VARIS_SUBESINDE("Varış şubesinde"),
    DAGITIMA_CIKTI("Dağıtıma çıktı"),
    TESLIM_EDILDI("Teslim edildi"),
    TESLIM_EDILEMEDI("Teslim edilemedi"),
    IADE_SURECINDE("İade sürecinde"),
    IADE_EDILDI("İade edildi"),
    IPTAL("İptal edildi");

    private final String etiket;

    KargoDurumu(String etiket) {
        this.etiket = etiket;
    }

    public String etiket() {
        return etiket;
    }

    public Set<KargoDurumu> sonrakiler() {
        return switch (this) {
            case OLUSTURULDU -> EnumSet.of(SUBEDE_KABUL, IPTAL);
            case SUBEDE_KABUL -> EnumSet.of(TRANSFER_MERKEZINDE, VARIS_SUBESINDE);
            case TRANSFER_MERKEZINDE -> EnumSet.of(VARIS_SUBESINDE);
            case VARIS_SUBESINDE -> EnumSet.of(DAGITIMA_CIKTI);
            case DAGITIMA_CIKTI -> EnumSet.of(TESLIM_EDILDI, TESLIM_EDILEMEDI);
            case TESLIM_EDILEMEDI -> EnumSet.of(DAGITIMA_CIKTI, IADE_SURECINDE);
            case IADE_SURECINDE -> EnumSet.of(IADE_EDILDI);
            case TESLIM_EDILDI, IADE_EDILDI, IPTAL -> EnumSet.noneOf(KargoDurumu.class);
        };
    }

    public boolean gecebilirMi(KargoDurumu hedef) {
        return sonrakiler().contains(hedef);
    }

    public boolean sonDurumMu() {
        return sonrakiler().isEmpty();
    }

    public boolean aciklamaZorunluMu() {
        return this == TESLIM_EDILEMEDI || this == IADE_SURECINDE || this == IPTAL;
    }

    public boolean aracaYuklenebilirMi() {
        return this == SUBEDE_KABUL || this == VARIS_SUBESINDE || this == TESLIM_EDILEMEDI;
    }

    public boolean aractanIndirmeGerektirirMi() {
        return this == VARIS_SUBESINDE || this == TESLIM_EDILDI || this == IADE_SURECINDE || this == IPTAL;
    }
}
