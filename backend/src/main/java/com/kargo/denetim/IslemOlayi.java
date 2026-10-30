package com.kargo.denetim;

import com.kargo.denetim.model.IslemTuru;

public record IslemOlayi(IslemTuru tur, String yapanKullaniciAdi, String hedef, String ayrinti) {
}
