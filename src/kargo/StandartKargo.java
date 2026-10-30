package kargo;

public class StandartKargo extends Kargo {
    public StandartKargo(String takipNo, Gonderici g, Alici a, double agirlik) {
        super(takipNo, g, a, agirlik);
    }

    @Override
    public double ucretHesapla() {
        return 50 + 5 * getAgirlik();
    }

    @Override
    public String getTur() {
        return "Standart";
    }
}