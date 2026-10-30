package com.kargo.denetim.web;

import com.kargo.denetim.dto.IslemLoguCevabi;
import com.kargo.denetim.model.IslemTuru;
import com.kargo.denetim.servis.IslemLoguServisi;
import com.kargo.ortak.web.SayfaCevabi;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/islem-loglari")
@PreAuthorize("hasAuthority('LOG_GORUNTULE')")
@Tag(name = "İşlem Logları", description = "Kim, ne zaman, ne yaptı. Sadece yönetici.")
public class IslemLoguController {

    private final IslemLoguServisi islemLoguServisi;

    public IslemLoguController(IslemLoguServisi islemLoguServisi) {
        this.islemLoguServisi = islemLoguServisi;
    }

    @GetMapping
    @Operation(summary = "İşlem loglarını listele", description = "En yeni kayıt en üstte.")
    public SayfaCevabi<IslemLoguCevabi> listele(
            @RequestParam(required = false) IslemTuru tur,
            @RequestParam(required = false) @Size(max = 30, message = "Kullanıcı adı çok uzun.") String kullaniciAdi,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate baslangic,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate bitis,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Sayfa negatif olamaz.") int sayfa,
            @RequestParam(defaultValue = "50") @Min(value = 1, message = "Sayfa boyutu en az 1 olmalı.")
            @Max(value = 200, message = "Sayfa boyutu en fazla 200 olabilir.") int boyut) {
        return islemLoguServisi.listele(tur, kullaniciAdi, baslangic, bitis, sayfa, boyut);
    }
}
