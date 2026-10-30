package com.kargo.kargo.takipno;

public interface TakipNumarasiUretici {

    String ONEK = "KRG";
    String ALFABE = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    int RASTGELE_UZUNLUK = 10;
    String BICIM = "^KRG[2-9A-HJ-NP-Z]{10}$";

    String uret();
}
