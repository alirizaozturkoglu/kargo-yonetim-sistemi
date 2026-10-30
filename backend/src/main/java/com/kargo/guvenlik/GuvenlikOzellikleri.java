package com.kargo.guvenlik;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.util.List;

@Validated
@ConfigurationProperties("kargo")
public record GuvenlikOzellikleri(
        @NotNull Jwt jwt,
        @NotNull Giris guvenlik,
        @NotNull Cors cors,
        @NotNull IlkYonetici ilkYonetici,
        @NotNull Takip takip
) {

    public record Takip(@Min(1) @Max(10_000) int dakikalikSorguSiniri) {
    }

    public record Jwt(String gizliAnahtar, @NotNull Duration gecerlilik) {

        @Override
        public String toString() {
            return "Jwt[gecerlilik=" + gecerlilik + "]";
        }
    }

    public record Giris(@Min(3) @Max(20) int enFazlaBasarisizGiris,
                        @NotNull Duration kilitSuresi,
                        @Min(1) @Max(10_000) int dakikalikGirisSiniri) {
    }

    public record Cors(@NotEmpty List<String> izinliAdresler) {
    }

    public record IlkYonetici(String kullaniciAdi, String sifre) {

        public boolean tanimliMi() {
            return kullaniciAdi != null && !kullaniciAdi.isBlank() && sifre != null && !sifre.isBlank();
        }

        @Override
        public String toString() {
            return "IlkYonetici[tanimli=" + tanimliMi() + "]";
        }
    }
}
