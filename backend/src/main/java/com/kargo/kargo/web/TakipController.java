package com.kargo.kargo.web;

import com.kargo.kargo.dto.TakipCevabi;
import com.kargo.kargo.servis.KargoSorgulamaServisi;
import com.kargo.kargo.takipno.TakipNumarasiUretici;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/takip")
@Tag(name = "Kargo Takip", description = "Gönderici ve alıcı için girişsiz sorgu")
public class TakipController {

    private final KargoSorgulamaServisi kargoSorgulamaServisi;

    public TakipController(KargoSorgulamaServisi kargoSorgulamaServisi) {
        this.kargoSorgulamaServisi = kargoSorgulamaServisi;
    }

    @GetMapping("/{takipNo}")
    @SecurityRequirements
    @Operation(summary = "Takip numarasıyla sorgula",
            description = "Giriş gerektirmez. Kişisel bilgiler maskelenir. IP başına dakikalık sorgu sınırı vardır.")
    public ResponseEntity<TakipCevabi> sorgula(
            @PathVariable @Pattern(regexp = TakipNumarasiUretici.BICIM, message = "Takip numarası biçimi geçersiz.")
            String takipNo) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(kargoSorgulamaServisi.takipNoIleSorgula(takipNo));
    }
}
