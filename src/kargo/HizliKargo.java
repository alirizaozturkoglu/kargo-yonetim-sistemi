package kargo;
public class HizliKargo extends Kargo {
    public HizliKargo(String takipNo, Gonderici g, Alici a, double agirlik) {
        super(takipNo, g, a, agirlik);
    }

    @Override
    public double ucretHesapla() {
        return 120 + 9 * getAgirlik();
    }

    @Override
    public String getTur() {
        return "Hızlı";
    }
}