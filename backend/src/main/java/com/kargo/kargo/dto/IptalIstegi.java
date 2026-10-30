package com.kargo.kargo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record IptalIstegi(
        @NotBlank(message = "İptal açıklaması zorunlu.")
        @Size(max = 250, message = "Açıklama en fazla 250 karakter olabilir.")
        String aciklama
) {
}
