package com.kargo.kisi.web;

import com.kargo.guvenlik.OturumdakiPersonel;
import com.kargo.kisi.dto.MusteriCevabi;
import com.kargo.kisi.dto.MusteriIstegi;
import com.kargo.kisi.model.MusteriTuru;
import com.kargo.kisi.servis.MusteriServisi;
import com.kargo.ortak.web.SayfaCevabi;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/musteriler")
@PreAuthorize("hasAuthority('MUSTERI_YONET')")
@Tag(name = "Müşteriler", description = "Gönderici ve alıcı kayıtları")
public class MusteriController {

    private final MusteriServisi musteriServisi;

    public MusteriController(MusteriServisi musteriServisi) {
        this.musteriServisi = musteriServisi;
    }

    @PostMapping("/gondericiler")
    @Operation(summary = "Gönderici ekle")
    public ResponseEntity<MusteriCevabi> gondericiEkle(@Valid @RequestBody MusteriIstegi istek,
                                                       @AuthenticationPrincipal OturumdakiPersonel oturum) {
        return olusturuldu(musteriServisi.ekle(MusteriTuru.GONDERICI, istek, oturum.kullaniciAdi()));
    }

    @PostMapping("/alicilar")
    @Operation(summary = "Alıcı ekle")
    public ResponseEntity<MusteriCevabi> aliciEkle(@Valid @RequestBody MusteriIstegi istek,
                                                   @AuthenticationPrincipal OturumdakiPersonel oturum) {
        return olusturuldu(musteriServisi.ekle(MusteriTuru.ALICI, istek, oturum.kullaniciAdi()));
    }

    @GetMapping
    @Operation(summary = "Müşterileri ara", description = "Türe, telefona ya da ad/soyada göre arama yapar.")
    public SayfaCevabi<MusteriCevabi> listele(
            @RequestParam(required = false) MusteriTuru tur,
            @RequestParam(required = false) @Size(max = 20, message = "Telefon çok uzun.") String telefon,
            @RequestParam(required = false) @Size(max = 50, message = "Arama metni çok uzun.") String arama,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Sayfa negatif olamaz.") int sayfa,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = "Sayfa boyutu en az 1 olmalı.")
            @Max(value = 100, message = "Sayfa boyutu en fazla 100 olabilir.") int boyut) {
        return musteriServisi.listele(tur, telefon, arama, sayfa, boyut);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Müşteri ayrıntısı")
    public MusteriCevabi getir(@PathVariable Long id) {
        return musteriServisi.getir(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Müşteri bilgilerini güncelle")
    public MusteriCevabi guncelle(@PathVariable Long id,
                                  @Valid @RequestBody MusteriIstegi istek,
                                  @AuthenticationPrincipal OturumdakiPersonel oturum) {
        return musteriServisi.guncelle(id, istek, oturum.kullaniciAdi());
    }

    private static ResponseEntity<MusteriCevabi> olusturuldu(MusteriCevabi musteri) {
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentContextPath()
                        .path("/api/musteriler/{id}").buildAndExpand(musteri.id()).toUri())
                .body(musteri);
    }
}
