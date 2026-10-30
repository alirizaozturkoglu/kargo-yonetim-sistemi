package com.kargo.kargo.web;

import com.kargo.guvenlik.OturumdakiPersonel;
import com.kargo.kargo.dto.DurumGuncelleIstegi;
import com.kargo.kargo.dto.HareketCevabi;
import com.kargo.kargo.dto.IptalIstegi;
import com.kargo.kargo.dto.KargoAyrintiCevabi;
import com.kargo.kargo.dto.KargoOlusturIstegi;
import com.kargo.kargo.dto.KargoOzetCevabi;
import com.kargo.kargo.dto.SecenekCevaplari.DurumSecenegi;
import com.kargo.kargo.dto.SecenekCevaplari.TurSecenegi;
import com.kargo.kargo.model.KargoDurumu;
import com.kargo.kargo.model.KargoTuru;
import com.kargo.kargo.repository.KargoSpesifikasyonlari.KargoFiltresi;
import com.kargo.kargo.servis.KargoServisi;
import com.kargo.kargo.takipno.TakipNumarasiUretici;
import com.kargo.ortak.istisna.DogrulamaException;
import com.kargo.ortak.web.SayfaCevabi;
import com.kargo.ortak.zaman.IsGunu;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/kargolar")
@Tag(name = "Kargolar", description = "Personelin kargo işlemleri")
public class KargoController {

    private static final String TAKIP_NO_MESAJI = "Takip numarası biçimi geçersiz.";

    private final KargoServisi kargoServisi;

    public KargoController(KargoServisi kargoServisi) {
        this.kargoServisi = kargoServisi;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('KARGO_OLUSTUR')")
    @Operation(summary = "Kargo oluştur",
            description = "Gönderici ve alıcı için ya kayıtlı ID ya da yeni müşteri bilgisi gönderilir. "
                    + "Görevli için çıkış şubesi kendi şubesidir.")
    public ResponseEntity<KargoAyrintiCevabi> olustur(@Valid @RequestBody KargoOlusturIstegi istek,
                                                      @AuthenticationPrincipal OturumdakiPersonel oturum) {
        KargoAyrintiCevabi kargo = kargoServisi.olustur(istek, oturum);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{takipNo}").buildAndExpand(kargo.takipNo()).toUri())
                .body(kargo);
    }

    @GetMapping
    @Operation(summary = "Kargoları listele", description = "Görevli sadece kendi şubesiyle ilgili kargoları görür.")
    public SayfaCevabi<KargoOzetCevabi> listele(
            @RequestParam(required = false) KargoDurumu durum,
            @RequestParam(required = false) KargoTuru tur,
            @RequestParam(required = false) Long subeId,
            @RequestParam(required = false) Long musteriId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate baslangic,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate bitis,
            @RequestParam(required = false) @Size(max = 13, message = "Takip numarası çok uzun.") String takipNo,
            @RequestParam(required = false, defaultValue = "false") boolean gecikmis,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Sayfa negatif olamaz.") int sayfa,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = "Sayfa boyutu en az 1 olmalı.")
            @Max(value = 100, message = "Sayfa boyutu en fazla 100 olabilir.") int boyut,
            @AuthenticationPrincipal OturumdakiPersonel oturum) {
        if (baslangic != null && bitis != null && bitis.isBefore(baslangic)) {
            throw new DogrulamaException("Bitiş tarihi başlangıç tarihinden önce olamaz.");
        }
        KargoFiltresi filtre = new KargoFiltresi(null, durum, tur, subeId, musteriId,
                baslangic == null ? null : baslangic.atStartOfDay(IsGunu.TURKIYE).toInstant(),
                bitis == null ? null : bitis.plusDays(1).atStartOfDay(IsGunu.TURKIYE).toInstant(),
                takipNo, gecikmis);
        return kargoServisi.listele(filtre, sayfa, boyut, oturum);
    }

    @GetMapping("/turler")
    @Operation(summary = "Kargo türleri", description = "Kargo oluşturma formundaki seçim listesi için.")
    public List<TurSecenegi> turler() {
        return Arrays.stream(KargoTuru.values()).map(TurSecenegi::olustur).toList();
    }

    @GetMapping("/durumlar")
    @Operation(summary = "Bütün kargo durumları", description = "Filtre listeleri için.")
    public List<DurumSecenegi> durumlar() {
        return Arrays.stream(KargoDurumu.values()).map(DurumSecenegi::olustur).toList();
    }

    @GetMapping("/{takipNo}")
    @Operation(summary = "Kargo ayrıntısı (maskesiz)")
    public KargoAyrintiCevabi getir(
            @PathVariable @Pattern(regexp = TakipNumarasiUretici.BICIM, message = TAKIP_NO_MESAJI) String takipNo,
            @AuthenticationPrincipal OturumdakiPersonel oturum) {
        return kargoServisi.getir(takipNo, oturum);
    }

    @GetMapping("/{takipNo}/hareketler")
    @Operation(summary = "Kargonun hareket geçmişi", description = "İşlemi yapan personelin adı dahil.")
    public List<HareketCevabi> hareketler(
            @PathVariable @Pattern(regexp = TakipNumarasiUretici.BICIM, message = TAKIP_NO_MESAJI) String takipNo,
            @AuthenticationPrincipal OturumdakiPersonel oturum) {
        return kargoServisi.hareketler(takipNo, oturum);
    }

    @GetMapping("/{takipNo}/sonraki-durumlar")
    @Operation(summary = "Seçilebilecek sonraki durumlar", description = "Durum güncelleme ekranındaki seçim listesi için.")
    public List<DurumSecenegi> sonrakiDurumlar(
            @PathVariable @Pattern(regexp = TakipNumarasiUretici.BICIM, message = TAKIP_NO_MESAJI) String takipNo,
            @AuthenticationPrincipal OturumdakiPersonel oturum) {
        return kargoServisi.sonrakiDurumlar(takipNo, oturum);
    }

    @PatchMapping("/{takipNo}/durum")
    @PreAuthorize("hasAuthority('KARGO_DURUM_GUNCELLE')")
    @Operation(summary = "Kargo durumunu güncelle", description = "Her güncelleme hareket geçmişine kaydedilir.")
    public KargoAyrintiCevabi durumGuncelle(
            @PathVariable @Pattern(regexp = TakipNumarasiUretici.BICIM, message = TAKIP_NO_MESAJI) String takipNo,
            @Valid @RequestBody DurumGuncelleIstegi istek,
            @AuthenticationPrincipal OturumdakiPersonel oturum) {
        return kargoServisi.durumGuncelle(takipNo, istek, oturum);
    }

    @PostMapping("/{takipNo}/iptal")
    @PreAuthorize("hasAuthority('KARGO_IPTAL')")
    @Operation(summary = "Kargoyu iptal et", description = "Sadece 'Oluşturuldu' durumundaki kargo iptal edilebilir.")
    public KargoAyrintiCevabi iptalEt(
            @PathVariable @Pattern(regexp = TakipNumarasiUretici.BICIM, message = TAKIP_NO_MESAJI) String takipNo,
            @Valid @RequestBody IptalIstegi istek,
            @AuthenticationPrincipal OturumdakiPersonel oturum) {
        return kargoServisi.iptalEt(takipNo, istek, oturum);
    }
}
