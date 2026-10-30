package com.kargo.kargo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record BoyutIstegi(
        @NotNull(message = "En zorunlu.")
        @Min(value = 1, message = "En en az 1 cm olmalı.")
        @Max(value = 300, message = "En en fazla 300 cm olabilir.")
        Integer enCm,
        @NotNull(message = "Boy zorunlu.")
        @Min(value = 1, message = "Boy en az 1 cm olmalı.")
        @Max(value = 300, message = "Boy en fazla 300 cm olabilir.")
        Integer boyCm,
        @NotNull(message = "Yükseklik zorunlu.")
        @Min(value = 1, message = "Yükseklik en az 1 cm olmalı.")
        @Max(value = 300, message = "Yükseklik en fazla 300 cm olabilir.")
        Integer yukseklikCm
) {
}
