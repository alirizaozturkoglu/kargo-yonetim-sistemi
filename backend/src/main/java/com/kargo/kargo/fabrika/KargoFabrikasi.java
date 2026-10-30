package com.kargo.kargo.fabrika;

import com.kargo.kargo.model.HizliKargo;
import com.kargo.kargo.model.Kargo;
import com.kargo.kargo.model.KargoBilgileri;
import com.kargo.kargo.model.KargoTuru;
import com.kargo.kargo.model.KirilabilirKargo;
import com.kargo.kargo.model.StandartKargo;
import com.kargo.ortak.istisna.DogrulamaException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class KargoFabrikasi {

    public Kargo olustur(KargoTuru tur, KargoBilgileri bilgiler, BigDecimal beyanDegeri) {
        if (tur == null) {
            throw new DogrulamaException("Kargo türü zorunlu.");
        }
        if (tur != KargoTuru.KIRILABILIR && beyanDegeri != null) {
            throw new DogrulamaException("Beyan değeri sadece kırılabilir kargoda girilir.");
        }
        return switch (tur) {
            case STANDART -> new StandartKargo(bilgiler);
            case HIZLI -> new HizliKargo(bilgiler);
            case KIRILABILIR -> new KirilabilirKargo(bilgiler, beyanDegeri);
        };
    }
}
