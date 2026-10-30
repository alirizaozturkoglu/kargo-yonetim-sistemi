package kargo;

public interface KargoYonetim extends KargoSorgulama {
    String kargoOlustur(KargoTuru tur, Gonderici gonderici, Alici alici, double agirlik);
    void durumGuncelle(String takipNo, KargoDurumu yeniDurum, String aciklama);
}
