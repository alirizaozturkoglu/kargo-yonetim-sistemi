package com.kargo.sube.web;

import com.kargo.guvenlik.OturumdakiPersonel;
import com.kargo.ortak.web.AktiflikIstegi;
import com.kargo.sube.dto.SubeCevabi;
import com.kargo.sube.dto.SubeEkleIstegi;
import com.kargo.sube.dto.SubeGuncelleIstegi;
import com.kargo.sube.servis.SubeServisi;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/subeler")
@Tag(name = "Şubeler")
public class SubeController {

    private final SubeServisi subeServisi;

    public SubeController(SubeServisi subeServisi) {
        this.subeServisi = subeServisi;
    }

    @GetMapping
    @Operation(summary = "Şubeleri listele", description = "Giriş yapmış her personel görebilir.")
    public List<SubeCevabi> listele() {
        return subeServisi.listele();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Şube ayrıntısı")
    public SubeCevabi getir(@PathVariable Long id) {
        return subeServisi.getir(id);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SUBE_YONET')")
    @Operation(summary = "Şube ekle", description = "Sadece yönetici.")
    public ResponseEntity<SubeCevabi> ekle(@Valid @RequestBody SubeEkleIstegi istek,
                                           @AuthenticationPrincipal OturumdakiPersonel oturum) {
        SubeCevabi sube = subeServisi.ekle(istek, oturum.kullaniciAdi());
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}").buildAndExpand(sube.id()).toUri())
                .body(sube);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('SUBE_YONET')")
    @Operation(summary = "Şube bilgilerini güncelle", description = "Sadece yönetici.")
    public SubeCevabi guncelle(@PathVariable Long id,
                               @Valid @RequestBody SubeGuncelleIstegi istek,
                               @AuthenticationPrincipal OturumdakiPersonel oturum) {
        return subeServisi.guncelle(id, istek, oturum.kullaniciAdi());
    }

    @PatchMapping("/{id}/aktiflik")
    @PreAuthorize("hasAuthority('SUBE_YONET')")
    @Operation(summary = "Şubeyi aktifleştir ya da pasifleştir", description = "Sadece yönetici.")
    public SubeCevabi aktiflikDegistir(@PathVariable Long id,
                                       @Valid @RequestBody AktiflikIstegi istek,
                                       @AuthenticationPrincipal OturumdakiPersonel oturum) {
        return subeServisi.aktiflikDegistir(id, istek.aktif(), oturum.kullaniciAdi());
    }
}
