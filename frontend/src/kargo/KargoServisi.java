
package kargo;

import java.util.HashMap;
import java.util.Map;

public class KargoServisi implements KargoYonetim {
    private final Map<String, Kargo> kargolar = new HashMap<String, Kargo>();
    private int sayac = 0;

    @Override
    public String kargoOlustur(KargoTuru tur, Gonderici gonderici, Alici alici, double agirlik) {
        sayac++;
        String no = String.format("TRK-%06d", sayac);
        Kargo kargo;
        if (tur == KargoTuru.HIZLI) {
            kargo = new HizliKargo(no, gonderici, alici, agirlik);
        } else {
            kargo = new StandartKargo(no, gonderici, alici, agirlik);
        }
        kargolar.put(no, kargo);
        return no;
    }

    @Override
    public KargoGoruntu sorgula(String takipNo) {
        return kargolar.get(takipNo);
    }

    @Override
    public void durumGuncelle(String takipNo, KargoDurumu yeniDurum, String aciklama) {
        Kargo kargo = kargolar.get(takipNo);
        if (kargo == null) {
            throw new IllegalArgumentException("Bu takip numarasıyla kargo yok.");
        }
        kargo.durumGuncelle(yeniDurum, aciklama);
    }
}