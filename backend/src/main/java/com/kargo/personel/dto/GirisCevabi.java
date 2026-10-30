package com.kargo.personel.dto;

public record GirisCevabi(String token, String tip, long gecerlilikSaniye, PersonelCevabi personel) {

    @Override
    public String toString() {
        return "GirisCevabi[personelId=" + (personel == null ? null : personel.id()) + "]";
    }
}
