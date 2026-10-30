package com.kargo.rapor.web;

import com.kargo.guvenlik.OturumdakiPersonel;
import com.kargo.kargo.dto.KargoOzetCevabi;
import com.kargo.kargo.repository.KargoSpesifikasyonlari.KargoFiltresi;
import com.kargo.kargo.servis.KargoServisi;
import com.kargo.ortak.web.SayfaCevabi;
import com.kargo.rapor.dto.RaporCevaplari.CiroRaporu;
import com.kargo.rapor.dto.RaporCevaplari.DurumSatiri;
import com.kargo.rapor.dto.RaporCevaplari.OzetRaporu;
import com.kargo.rapor.dto.RaporCevaplari.SubeSatiri;
import com.kargo.rapor.servis.RaporServisi;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/raporlar")
@PreAuthorize("hasAuthority('RAPOR_GORUNTULE')")
@Tag(name = "Raporlar", description = "Sadece yönetici")
public class RaporController {

    private final RaporServisi raporServisi;
    private final KargoServisi kargoServisi;

    public RaporController(RaporServisi raporServisi, KargoServisi kargoServisi) {
        this.raporServisi = raporServisi;
        this.kargoServisi = kargoServisi;
    }

    @GetMapping("/ozet")
    @Operation(summary = "Genel özet")
    public OzetRaporu ozet() {
        return raporServisi.ozet();
    }

    @GetMapping("/durumlar")
    @Operation(summary = "Duruma göre kargo sayıları")
    public List<DurumSatiri> durumlar(@RequestParam(required = false) Long subeId) {
        return raporServisi.durumlar(subeId);
    }

    @GetMapping("/subeler")
    @Operation(summary = "Şubeye göre kargo sayıları")
    public List<SubeSatiri> subeler() {
        return raporServisi.subeler();
    }

    @GetMapping("/ciro")
    @Operation(summary = "Ciro raporu", description = "Tarih verilmezse bu ayın başından bugüne. İptal edilen kargolar hariç.")
    public CiroRaporu ciro(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate baslangic,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate bitis,
                           @RequestParam(required = false) Long subeId) {
        return raporServisi.ciro(baslangic, bitis, subeId);
    }

    @GetMapping("/gecikenler")
    @Operation(summary = "Geciken kargolar")
    public SayfaCevabi<KargoOzetCevabi> gecikenler(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Sayfa negatif olamaz.") int sayfa,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = "Sayfa boyutu en az 1 olmalı.")
            @Max(value = 100, message = "Sayfa boyutu en fazla 100 olabilir.") int boyut,
            @AuthenticationPrincipal OturumdakiPersonel oturum) {
        KargoFiltresi filtre = new KargoFiltresi(null, null, null, null, null, null, null, null, true);
        return kargoServisi.listele(filtre, sayfa, boyut, oturum);
    }
}
