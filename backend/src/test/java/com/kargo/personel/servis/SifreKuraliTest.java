package com.kargo.personel.servis;

import com.kargo.TestSifreleri;
import com.kargo.ortak.istisna.DogrulamaException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SifreKuraliTest {

    @Test
    void kurallaraUyanSifreKabulEdilir() {
        assertThatCode(() -> SifreKurali.dogrula(TestSifreleri.rastgele(), "ayse")).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(strings = {"kisa1", "sadeceharflerden", "1234567890123", "bosluk iceren 12"})
    void zayifSifreReddedilir(String sifre) {
        assertThatThrownBy(() -> SifreKurali.dogrula(sifre, "ayse")).isInstanceOf(DogrulamaException.class);
    }

    @Test
    void kullaniciAdiniIcerenSifreReddedilir() {
        assertThatThrownBy(() -> SifreKurali.dogrula("Ayse.Yilmaz2026", "ayse.yilmaz"))
                .isInstanceOf(DogrulamaException.class);
    }

    @Test
    void yetmisIkiBayttanUzunSifreReddedilir() {
        assertThatThrownBy(() -> SifreKurali.dogrula("a1".repeat(37), "ayse")).isInstanceOf(DogrulamaException.class);
    }
}
