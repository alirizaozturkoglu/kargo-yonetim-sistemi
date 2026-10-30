package com.kargo.ortak.web;

import jakarta.validation.constraints.NotNull;

public record AktiflikIstegi(@NotNull(message = "Aktiflik bilgisi zorunlu.") Boolean aktif) {
}
