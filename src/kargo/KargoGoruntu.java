package kargo;

import java.util.List;

public interface KargoGoruntu {
    String getTakipNo();
    String getTur();
    Gonderici getGonderici();
    Alici getAlici();
    double getAgirlik();
    KargoDurumu getDurum();
    double ucretHesapla();
    List<HareketKaydi> getHareketler();
}