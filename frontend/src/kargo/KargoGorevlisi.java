package kargo;
public class KargoGorevlisi extends Kisi {
    private final String sicilNo;
    private final String sifre;

    public KargoGorevlisi(String ad, String telefon, String sicilNo, String sifre) {
        super(ad, telefon);
        this.sicilNo = sicilNo;
        this.sifre = sifre;
    }

    public boolean girisYap(String sicil, String sifre) {
        return this.sicilNo.equals(sicil) && this.sifre.equals(sifre);
    }

    @Override
    public String getRol() {
        return "Kargo görevlisi";
    }
}