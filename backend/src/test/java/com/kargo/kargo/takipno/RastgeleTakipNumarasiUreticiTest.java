package com.kargo.kargo.takipno;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class RastgeleTakipNumarasiUreticiTest {

    private final TakipNumarasiUretici uretici = new RastgeleTakipNumarasiUretici();

    @Test
    void uretilenNumaraBicimeUyar() {
        for (int sira = 0; sira < 1000; sira++) {
            assertThat(uretici.uret()).matches(TakipNumarasiUretici.BICIM);
        }
    }

    @Test
    void karisabilecekKarakterlerKullanilmaz() {
        for (int sira = 0; sira < 1000; sira++) {
            assertThat(uretici.uret().substring(3)).doesNotContain("0", "O", "1", "I");
        }
    }

    @Test
    void numaralarTekrarlanmaz() {
        Set<String> numaralar = new HashSet<>();
        for (int sira = 0; sira < 10_000; sira++) {
            numaralar.add(uretici.uret());
        }
        assertThat(numaralar).hasSize(10_000);
    }
}
