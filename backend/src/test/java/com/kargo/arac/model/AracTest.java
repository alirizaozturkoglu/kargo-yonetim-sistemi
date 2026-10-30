package com.kargo.arac.model;

import com.kargo.kargo.model.Kargo;
import com.kargo.kargo.model.KargoDurumu;
import com.kargo.kargo.model.KargoTestVerisi;
import com.kargo.kargo.model.KirilabilirKargo;
import com.kargo.kargo.model.StandartKargo;
import com.kargo.ortak.istisna.AracUygunDegilException;
import com.kargo.ortak.istisna.DogrulamaException;
import com.kargo.ortak.istisna.IsKuraliIhlaliException;
import com.kargo.ortak.istisna.KapasiteAsildiException;
import com.kargo.ortak.model.Boyut;
import com.kargo.personel.model.KargoGorevlisi;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.kargo.kargo.model.KargoTestVerisi.ZAMAN;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AracTest {

    private final KargoTestVerisi veri = new KargoTestVerisi();

    @Test
    void motosikletKirilabilirKargoTasiyamaz() {
        Motosiklet motosiklet = new Motosiklet("34 MTR 01", veri.istanbul);
        KirilabilirKargo kargo = kabulEdilmis(new KirilabilirKargo(
                veri.bilgiler("1", new Boyut(10, 10, 10), veri.ankara), new BigDecimal("500")));

        assertThat(motosiklet.tasiyabilirMi(kargo)).isFalse();
        assertThatThrownBy(() -> motosiklet.yukle(kargo)).isInstanceOf(AracUygunDegilException.class);
    }

    @Test
    void kamyonetKirilabilirKargoTasiyabilir() {
        Kamyonet kamyonet = new Kamyonet("34 KMY 01", veri.istanbul);
        KirilabilirKargo kargo = kabulEdilmis(new KirilabilirKargo(
                veri.bilgiler("1", new Boyut(10, 10, 10), veri.ankara), new BigDecimal("500")));

        kamyonet.yukle(kargo);

        assertThat(kargo.arac()).isSameAs(kamyonet);
        assertThat(kamyonet.mevcutYukKg()).isEqualByComparingTo("1");
    }

    @Test
    void kapasiteAsilamaz() {
        Motosiklet motosiklet = new Motosiklet("34 MTR 01", veri.istanbul);
        for (int sira = 0; sira < 6; sira++) {
            motosiklet.yukle(kabulEdilmis(veri.standart("5")));
        }

        assertThatThrownBy(() -> motosiklet.yukle(kabulEdilmis(veri.standart("1"))))
                .isInstanceOf(KapasiteAsildiException.class);
        assertThat(motosiklet.dolulukYuzdesi()).isEqualTo(100);
    }

    @Test
    void yukluAracBakimaAlinamaz() {
        Kamyonet kamyonet = new Kamyonet("34 KMY 01", veri.istanbul);
        kamyonet.yukle(kabulEdilmis(veri.standart("2")));

        assertThatThrownBy(() -> kamyonet.durumDegistir(AracDurumu.BAKIMDA)).isInstanceOf(IsKuraliIhlaliException.class);
    }

    @Test
    void bakimdakiAracaYuklemeYapilamaz() {
        Kamyonet kamyonet = new Kamyonet("34 KMY 01", veri.istanbul);
        kamyonet.durumDegistir(AracDurumu.BAKIMDA);

        assertThatThrownBy(() -> kamyonet.yukle(kabulEdilmis(veri.standart("2"))))
                .isInstanceOf(AracUygunDegilException.class);
    }

    @Test
    void baskaSubedekiKargoYuklenemez() {
        Kamyonet ankaraAraci = new Kamyonet("06 KMY 01", veri.ankara);

        assertThatThrownBy(() -> ankaraAraci.yukle(kabulEdilmis(veri.standart("2"))))
                .isInstanceOf(IsKuraliIhlaliException.class);
    }

    @Test
    void ayniKargoIkiAracaYuklenemez() {
        StandartKargo kargo = kabulEdilmis(veri.standart("2"));
        new Kamyonet("34 KMY 01", veri.istanbul).yukle(kargo);

        assertThatThrownBy(() -> new Kamyonet("34 KMY 02", veri.istanbul).yukle(kargo))
                .isInstanceOf(IsKuraliIhlaliException.class);
    }

    @Test
    void aracSadeceKendiSubesindekiGorevliyeAtanir() {
        Kamyonet kamyonet = new Kamyonet("34 KMY 01", veri.istanbul);
        KargoGorevlisi ankaraGorevlisi = veri.ankaraGorevlisi;

        assertThatThrownBy(() -> kamyonet.gorevliyeAta(ankaraGorevlisi)).isInstanceOf(IsKuraliIhlaliException.class);
        kamyonet.gorevliyeAta(veri.istanbulGorevlisi);
        assertThat(kamyonet.atananGorevli()).isSameAs(veri.istanbulGorevlisi);
    }

    @Test
    void plakaNormallesirVeBicimiDenetlenir() {
        assertThat(Arac.plakaDogrula(" 34   abc 123 ")).isEqualTo("34 ABC 123");
        assertThatThrownBy(() -> Arac.plakaDogrula("99 ABC 123")).isInstanceOf(DogrulamaException.class);
        assertThatThrownBy(() -> Arac.plakaDogrula("34ABC123")).isInstanceOf(DogrulamaException.class);
    }

    private <T extends Kargo> T kabulEdilmis(T kargo) {
        kargo.durumDegistir(KargoDurumu.SUBEDE_KABUL, null, veri.istanbulGorevlisi, ZAMAN);
        return kargo;
    }
}
