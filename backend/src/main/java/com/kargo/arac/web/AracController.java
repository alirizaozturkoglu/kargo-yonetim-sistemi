package com.kargo.arac.web;

import com.kargo.arac.dto.AracCevabi;
import com.kargo.arac.dto.AracEkleIstegi;
import com.kargo.arac.dto.AracIstekleri.AracDurumuIstegi;
import com.kargo.arac.dto.AracIstekleri.GorevliAtamaIstegi;
import com.kargo.arac.dto.AracIstekleri.YuklemeIstegi;
import com.kargo.arac.model.AracDurumu;
import com.kargo.arac.model.AracTuru;
import com.kargo.arac.servis.AracServisi;
import com.kargo.guvenlik.OturumdakiPersonel;
import com.kargo.kargo.takipno.TakipNumarasiUretici;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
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

import java.util.List;

@RestController
@RequestMapping("/api/araclar")
@Tag(name = "Araçlar", description = "Araç yönetimi ve kargo yükleme")
public class AracController {

    private final AracServisi aracServisi;

    public AracController(AracServisi aracServisi) {
        this.aracServisi = aracServisi;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ARAC_YONET')")
    @Operation(summary = "Araç ekle", description = "Sadece yönetici.")
    public ResponseEntity<AracCevabi> ekle(@Valid @RequestBody AracEkleIstegi istek,
                                           @AuthenticationPrincipal OturumdakiPersonel oturum) {
        AracCevabi arac = aracServisi.ekle(istek, oturum);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}").buildAndExpand(arac.id()).toUri())
                .body(arac);
    }

    @GetMapping
    @Operation(summary = "Araçları listele", description = "Görevli sadece kendi şubesinin araçlarını görür.")
    public List<AracCevabi> listele(@RequestParam(required = false) Long subeId,
                                    @RequestParam(required = false) AracDurumu durum,
                                    @RequestParam(required = false) AracTuru tur,
                                    @AuthenticationPrincipal OturumdakiPersonel oturum) {
        return aracServisi.listele(subeId, durum, tur, oturum);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Araç ayrıntısı ve yük listesi")
    public AracCevabi getir(@PathVariable Long id, @AuthenticationPrincipal OturumdakiPersonel oturum) {
        return aracServisi.getir(id, oturum);
    }

    @PutMapping("/{id}/gorevli")
    @PreAuthorize("hasAuthority('ARAC_YONET')")
    @Operation(summary = "Aracı görevliye ata", description = "gorevliId boş gönderilirse atama kaldırılır.")
    public AracCevabi gorevliAta(@PathVariable Long id,
                                 @RequestBody GorevliAtamaIstegi istek,
                                 @AuthenticationPrincipal OturumdakiPersonel oturum) {
        return aracServisi.gorevliAta(id, istek.gorevliId(), oturum);
    }

    @PatchMapping("/{id}/durum")
    @PreAuthorize("hasAuthority('ARAC_YONET')")
    @Operation(summary = "Araç durumunu değiştir", description = "Müsait, yolda ya da bakımda.")
    public AracCevabi durumDegistir(@PathVariable Long id,
                                    @Valid @RequestBody AracDurumuIstegi istek,
                                    @AuthenticationPrincipal OturumdakiPersonel oturum) {
        return aracServisi.durumDegistir(id, istek.durum(), oturum);
    }

    @PostMapping("/{id}/yuk")
    @PreAuthorize("hasAuthority('ARAC_YUKLE')")
    @Operation(summary = "Kargoyu araca yükle")
    public AracCevabi kargoYukle(@PathVariable Long id,
                                 @Valid @RequestBody YuklemeIstegi istek,
                                 @AuthenticationPrincipal OturumdakiPersonel oturum) {
        return aracServisi.kargoYukle(id, istek.takipNo(), oturum);
    }

    @DeleteMapping("/{id}/yuk/{takipNo}")
    @PreAuthorize("hasAuthority('ARAC_YUKLE')")
    @Operation(summary = "Kargoyu araçtan indir")
    public AracCevabi kargoIndir(
            @PathVariable Long id,
            @PathVariable @Pattern(regexp = TakipNumarasiUretici.BICIM, message = "Takip numarası biçimi geçersiz.")
            String takipNo,
            @AuthenticationPrincipal OturumdakiPersonel oturum) {
        return aracServisi.kargoIndir(id, takipNo, oturum);
    }
}
