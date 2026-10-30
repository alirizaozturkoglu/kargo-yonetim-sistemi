package com.kargo.ortak.model;

import com.kargo.ortak.istisna.DogrulamaException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TelefonTest {

    @ParameterizedTest
    @ValueSource(strings = {"05321234567", "5321234567", "+905321234567", "905321234567", "0532 123 45 67", "(0532) 123-4567"})
    void farkliBicimlerAyniNumarayaNormallesir(String hamNumara) {
        assertThat(Telefon.olustur(hamNumara).numara()).isEqualTo("05321234567");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "123", "05321234", "0632123456789", "abcdefghijk", "01321234567"})
    void gecersizNumaraReddedilir(String hamNumara) {
        assertThatThrownBy(() -> Telefon.olustur(hamNumara)).isInstanceOf(DogrulamaException.class);
    }

    @Test
    void maskeliGosterimOrtaHaneleriGizler() {
        Telefon telefon = Telefon.olustur("05321234567");

        assertThat(telefon.maskeli()).isEqualTo("0532***4567");
        assertThat(telefon.toString()).doesNotContain("123");
    }
}
