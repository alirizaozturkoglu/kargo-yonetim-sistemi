package kargo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class HareketKaydi {
    private final LocalDateTime zaman = LocalDateTime.now();
    private final KargoDurumu durum;
    private final String aciklama;

    public HareketKaydi(KargoDurumu durum, String aciklama) {
        this.durum = durum;
        this.aciklama = aciklama;
    }

    public KargoDurumu getDurum() { return durum; }
    public String getAciklama() { return aciklama; }

    @Override
    public String toString() {
        return zaman.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
                + " | " + durum + " | " + aciklama;
    }
}