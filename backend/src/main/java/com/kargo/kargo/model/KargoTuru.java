package com.kargo.kargo.model;

public enum KargoTuru {
    STANDART("Standart Kargo", "3 iş gününde teslim.", StandartKargo.class),
    HIZLI("Hızlı Kargo", "1 iş gününde teslim, en fazla 30 kg.", HizliKargo.class),
    KIRILABILIR("Kırılabilir Kargo", "Sigortalı taşıma, beyan değeri zorunlu, motosikletle taşınmaz.", KirilabilirKargo.class);

    private final String etiket;
    private final String aciklama;
    private final Class<? extends Kargo> sinif;

    KargoTuru(String etiket, String aciklama, Class<? extends Kargo> sinif) {
        this.etiket = etiket;
        this.aciklama = aciklama;
        this.sinif = sinif;
    }

    public String etiket() {
        return etiket;
    }

    public String aciklama() {
        return aciklama;
    }

    public Class<? extends Kargo> sinif() {
        return sinif;
    }
}
