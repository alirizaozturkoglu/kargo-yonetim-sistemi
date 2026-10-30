package com.kargo;

import java.util.UUID;

public final class TestSifreleri {

    private TestSifreleri() {
    }

    public static String rastgele() {
        return "Ts" + UUID.randomUUID().toString().replace("-", "").substring(0, 16) + "7";
    }
}
