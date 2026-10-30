package kargo;
public class Gonderici extends Kisi {
    public Gonderici(String ad, String telefon) {
        super(ad, telefon);
    }

    @Override
    public String getRol() {
        return "Gönderici";
    }
}