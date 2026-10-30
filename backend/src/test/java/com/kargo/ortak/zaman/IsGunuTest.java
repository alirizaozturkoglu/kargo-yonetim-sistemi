package com.kargo.ortak.zaman;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class IsGunuTest {

    @Test
    void cumadanBirIsGunuSonrasiPazartesidir() {
        assertThat(IsGunu.ekle(LocalDate.of(2026, 10, 30), 1)).isEqualTo(LocalDate.of(2026, 11, 2));
    }

    @Test
    void cumartesidenBaslayincaHaftaSonuSayilmaz() {
        assertThat(IsGunu.ekle(LocalDate.of(2026, 10, 31), 3)).isEqualTo(LocalDate.of(2026, 11, 4));
    }

    @Test
    void haftaIcindeGunlerArdArdaEklenir() {
        assertThat(IsGunu.ekle(LocalDate.of(2026, 10, 26), 3)).isEqualTo(LocalDate.of(2026, 10, 29));
    }
}
