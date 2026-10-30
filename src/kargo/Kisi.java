package kargo;
public abstract class Kisi {
    private final String ad;
    private final String telefon;

    protected Kisi(String ad, String telefon) {
        this.ad = ad;
        this.telefon = telefon;
    }

    public String getAd() { return ad; }
    public String getTelefon() { return telefon; }

    public abstract String getRol();

    @Override
    public String toString() {
        return getRol() + ": " + ad + " (" + telefon + ")";
    }
}