package com.kargo.kargo.takipno;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class RastgeleTakipNumarasiUretici implements TakipNumarasiUretici {

    private final SecureRandom rastgele = new SecureRandom();

    @Override
    public String uret() {
        StringBuilder numara = new StringBuilder(ONEK);
        for (int sira = 0; sira < RASTGELE_UZUNLUK; sira++) {
            numara.append(ALFABE.charAt(rastgele.nextInt(ALFABE.length())));
        }
        return numara.toString();
    }
}
