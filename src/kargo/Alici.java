package kargo;
public class Alici extends Kisi {
    private final String adres;

    public Alici(String ad, String telefon, String adres) {
        super(ad, telefon);
        this.adres = adres;
    }

    public String getAdres() { return adres; }

    @Override
    public String getRol() {
        return "Alıcı";
    }
}