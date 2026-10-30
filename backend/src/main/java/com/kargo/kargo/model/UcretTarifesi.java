package com.kargo.kargo.model;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

@Validated
@ConfigurationProperties("kargo.ucret")
public record UcretTarifesi(
        @NotNull @DecimalMin("0") BigDecimal taban,
        @NotNull @DecimalMin("0") BigDecimal kgUcreti,
        @NotNull @DecimalMin("0") BigDecimal ekspresUcreti,
        @NotNull @DecimalMin("1") BigDecimal hizliCarpan,
        @NotNull @DecimalMin("0") @DecimalMax("1") BigDecimal sigortaOrani
) {
}
