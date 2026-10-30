package kargo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Kargo implements KargoGoruntu {
    private final String takipNo;
    private final Gonderici gonderici;
    private final Alici alici;
    private final double agirlik;
    private KargoDurumu durum = KargoDurumu.OLUSTURULDU;
    private final List<HareketKaydi> hareketler = new ArrayList<HareketKaydi>();

    protected Kargo(String takipNo, Gonderici gonderici, Alici alici, double agirlik) {
        if (agirlik <= 0) {
            throw new IllegalArgumentException("Ağırlık sıfırdan büyük olmalı.");
        }
        this.takipNo = takipNo;
        this.gonderici = gonderici;
        this.alici = alici;
        this.agirlik = agirlik;
        hareketler.add(new HareketKaydi(durum, "Kargo kaydı oluşturuldu"));
    }

    public void durumGuncelle(KargoDurumu yeniDurum, String aciklama) {
        this.durum = yeniDurum;
        hareketler.add(new HareketKaydi(yeniDurum, aciklama));
    }

    public abstract double ucretHesapla();

    public abstract String getTur();

    public String getTakipNo() { return takipNo; }
    public Gonderici getGonderici() { return gonderici; }
    public Alici getAlici() { return alici; }
    public double getAgirlik() { return agirlik; }
    public KargoDurumu getDurum() { return durum; }

    public List<HareketKaydi> getHareketler() {
        return Collections.unmodifiableList(hareketler);
    }
}
