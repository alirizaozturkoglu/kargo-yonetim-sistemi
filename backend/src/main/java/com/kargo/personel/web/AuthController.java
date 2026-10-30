package com.kargo.personel.web;

import com.kargo.guvenlik.OturumdakiPersonel;
import com.kargo.personel.dto.GirisCevabi;
import com.kargo.personel.dto.GirisIstegi;
import com.kargo.personel.dto.PersonelCevabi;
import com.kargo.personel.dto.SifreDegistirIstegi;
import com.kargo.personel.servis.KimlikDogrulamaServisi;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final KimlikDogrulamaServisi kimlikDogrulamaServisi;

    public AuthController(KimlikDogrulamaServisi kimlikDogrulamaServisi) {
        this.kimlikDogrulamaServisi = kimlikDogrulamaServisi;
    }

    @PostMapping("/giris")
    public ResponseEntity<GirisCevabi> girisYap(@Valid @RequestBody GirisIstegi istek) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(kimlikDogrulamaServisi.girisYap(istek));
    }

    @GetMapping("/ben")
    public PersonelCevabi benKimim(@AuthenticationPrincipal OturumdakiPersonel oturum) {
        return kimlikDogrulamaServisi.benKimim(oturum.id());
    }

    @PutMapping("/sifre")
    public ResponseEntity<GirisCevabi> sifreDegistir(@AuthenticationPrincipal OturumdakiPersonel oturum,
                                                     @Valid @RequestBody SifreDegistirIstegi istek) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(kimlikDogrulamaServisi.sifreDegistir(oturum.id(), istek));
    }
}
