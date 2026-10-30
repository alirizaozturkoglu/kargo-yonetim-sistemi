package com.kargo.personel.web;

import com.kargo.guvenlik.OturumdakiPersonel;
import com.kargo.ortak.web.AktiflikIstegi;
import com.kargo.ortak.web.SayfaCevabi;
import com.kargo.personel.dto.PersonelCevabi;
import com.kargo.personel.dto.PersonelEkleIstegi;
import com.kargo.personel.dto.PersonelGuncelleIstegi;
import com.kargo.personel.dto.SifreSifirlaIstegi;
import com.kargo.personel.model.Rol;
import com.kargo.personel.servis.PersonelServisi;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.tags.Tag;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/personeller")
@PreAuthorize("hasAuthority('PERSONEL_YONET')")
@Tag(name = "Personel", description = "Kargo görevlisi ve yönetici hesapları")
public class PersonelController {

    private final PersonelServisi personelServisi;

    public PersonelController(PersonelServisi personelServisi) {
        this.personelServisi = personelServisi;
    }

    @PostMapping
    public ResponseEntity<PersonelCevabi> ekle(@Valid @RequestBody PersonelEkleIstegi istek,
                                               @AuthenticationPrincipal OturumdakiPersonel oturum) {
        PersonelCevabi personel = personelServisi.ekle(istek, oturum);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}").buildAndExpand(personel.id()).toUri())
                .body(personel);
    }

    @GetMapping
    public SayfaCevabi<PersonelCevabi> listele(
            @RequestParam(required = false) Rol rol,
            @RequestParam(required = false) Long subeId,
            @RequestParam(required = false) Boolean aktif,
            @RequestParam(required = false) @Size(max = 50, message = "Arama metni çok uzun.") String arama,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Sayfa negatif olamaz.") int sayfa,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = "Sayfa boyutu en az 1 olmalı.")
            @Max(value = 100, message = "Sayfa boyutu en fazla 100 olabilir.") int boyut) {
        return personelServisi.listele(rol, subeId, aktif, arama, sayfa, boyut);
    }

    @GetMapping("/{id}")
    public PersonelCevabi getir(@PathVariable Long id) {
        return personelServisi.getir(id);
    }

    @PutMapping("/{id}")
    public PersonelCevabi guncelle(@PathVariable Long id,
                                   @Valid @RequestBody PersonelGuncelleIstegi istek,
                                   @AuthenticationPrincipal OturumdakiPersonel oturum) {
        return personelServisi.guncelle(id, istek, oturum);
    }

    @PatchMapping("/{id}/aktiflik")
    public PersonelCevabi aktiflikDegistir(@PathVariable Long id,
                                           @Valid @RequestBody AktiflikIstegi istek,
                                           @AuthenticationPrincipal OturumdakiPersonel oturum) {
        return personelServisi.aktiflikDegistir(id, istek.aktif(), oturum);
    }

    @PostMapping("/{id}/sifre-sifirla")
    public ResponseEntity<Void> sifreSifirla(@PathVariable Long id,
                                             @Valid @RequestBody SifreSifirlaIstegi istek,
                                             @AuthenticationPrincipal OturumdakiPersonel oturum) {
        personelServisi.sifreSifirla(id, istek, oturum);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/kilidi-ac")
    public PersonelCevabi kilidiAc(@PathVariable Long id, @AuthenticationPrincipal OturumdakiPersonel oturum) {
        return personelServisi.kilidiAc(id, oturum);
    }
}
