package com.kargo.kargo.model;

import com.kargo.arac.model.Arac;
import com.kargo.kisi.model.Alici;
import com.kargo.kisi.model.Gonderici;
import com.kargo.ortak.istisna.DogrulamaException;
import com.kargo.ortak.istisna.GecersizDurumGecisiException;
import com.kargo.ortak.istisna.IsKuraliIhlaliException;
import com.kargo.ortak.model.Boyut;
import com.kargo.ortak.model.TemelEntity;
import com.kargo.ortak.zaman.IsGunu;
import com.kargo.personel.model.Personel;
import com.kargo.sube.model.Sube;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "kargolar", indexes = {
        @Index(name = "ix_kargolar_durum", columnList = "durum"),
        @Index(name = "ix_kargolar_mevcut_sube", columnList = "mevcut_sube_id"),
        @Index(name = "ix_kargolar_olusturulma", columnList = "olusturulma_zamani"),
        @Index(name = "ix_kargolar_gonderici", columnList = "gonderici_id"),
        @Index(name = "ix_kargolar_alici", columnList = "alici_id"),
        @Index(name = "ix_kargolar_arac", columnList = "arac_id")
})
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "kargo_turu", length = 20)
public abstract class Kargo extends TemelEntity implements Ucretlendirilebilir {

    public static final BigDecimal EN_AZ_AGIRLIK = new BigDecimal("0.01");
    public static final BigDecimal EN_FAZLA_AGIRLIK = new BigDecimal("1000");
    private static final BigDecimal MOTOSIKLET_AGIRLIK_SINIRI = new BigDecimal("5");

    @Column(name = "takip_no", nullable = false, unique = true, updatable = false, length = 13)
    private String takipNo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "gonderici_id", nullable = false, updatable = false)
    private Gonderici gonderici;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "alici_id", nullable = false, updatable = false)
    private Alici alici;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cikis_sube_id", nullable = false, updatable = false)
    private Sube cikisSubesi;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "varis_sube_id", nullable = false, updatable = false)
    private Sube varisSubesi;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mevcut_sube_id", nullable = false)
    private Sube mevcutSube;

    @Column(name = "agirlik_kg", nullable = false, precision = 8, scale = 2, updatable = false)
    private BigDecimal agirlikKg;

    @Embedded
    private Boyut boyut;

    @Column(name = "icerik_aciklamasi", length = 250, updatable = false)
    private String icerikAciklamasi;

    @Enumerated(EnumType.STRING)
    @Column(name = "durum", nullable = false, length = 30)
    private KargoDurumu durum;

    @Column(name = "ucret", nullable = false, precision = 12, scale = 2, updatable = false)
    private BigDecimal ucret;

    @Column(name = "tahmini_teslim_tarihi", nullable = false, updatable = false)
    private LocalDate tahminiTeslimTarihi;

    @Column(name = "teslim_zamani")
    private Instant teslimZamani;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "arac_id")
    private Arac arac;

    @OneToMany(mappedBy = "kargo", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("zaman ASC, id ASC")
    private List<HareketKaydi> hareketler = new ArrayList<>();

    protected Kargo() {
    }

    protected Kargo(KargoBilgileri bilgiler) {
        if (bilgiler.gonderici() == null || bilgiler.alici() == null) {
            throw new DogrulamaException("Gönderici ve alıcı zorunlu.");
        }
        if (bilgiler.gonderici().telefon().equals(bilgiler.alici().telefon())) {
            throw new DogrulamaException("Gönderici ve alıcının telefon numarası aynı olamaz.");
        }
        if (bilgiler.cikisSubesi() == null || bilgiler.varisSubesi() == null) {
            throw new DogrulamaException("Çıkış ve varış şubesi zorunlu.");
        }
        if (bilgiler.boyut() == null) {
            throw new DogrulamaException("Kargo boyutları zorunlu.");
        }
        this.takipNo = bilgiler.takipNo();
        this.gonderici = bilgiler.gonderici();
        this.alici = bilgiler.alici();
        this.cikisSubesi = bilgiler.cikisSubesi();
        this.varisSubesi = bilgiler.varisSubesi();
        this.mevcutSube = bilgiler.cikisSubesi();
        this.agirlikKg = agirlikDogrula(bilgiler.agirlikKg());
        this.boyut = bilgiler.boyut();
        this.icerikAciklamasi = bosIseNull(bilgiler.icerikAciklamasi());
        this.durum = KargoDurumu.OLUSTURULDU;
        this.hareketler.add(HareketKaydi.olustur(this, null, KargoDurumu.OLUSTURULDU, cikisSubesi,
                bilgiler.olusturan(), "Kargo kaydı oluşturuldu.", bilgiler.zaman()));
    }

    protected final void ucretVeTeslimTarihiniBelirle(UcretTarifesi tarife, LocalDate bugun) {
        this.ucret = ucretHesapla(tarife).setScale(2, RoundingMode.HALF_UP);
        this.tahminiTeslimTarihi = IsGunu.ekle(bugun, teslimSuresiGun());
    }

    public abstract KargoTuru tur();

    public abstract int teslimSuresiGun();

    public boolean motosikletleTasinabilirMi() {
        return agirlikKg.compareTo(MOTOSIKLET_AGIRLIK_SINIRI) <= 0;
    }

    public BigDecimal faturalanacakAgirlik() {
        return agirlikKg.max(boyut.desi());
    }

    protected final BigDecimal standartUcret(UcretTarifesi tarife) {
        return tarife.taban().add(faturalanacakAgirlik().multiply(tarife.kgUcreti()));
    }

    public HareketKaydi durumDegistir(KargoDurumu yeniDurum, String aciklama, Personel islemYapan, Instant zaman) {
        if (yeniDurum == null) {
            throw new DogrulamaException("Yeni durum zorunlu.");
        }
        if (durum.sonDurumMu()) {
            throw new GecersizDurumGecisiException("'" + durum.etiket() + "' durumundaki kargonun durumu değiştirilemez.");
        }
        if (!durum.gecebilirMi(yeniDurum)) {
            throw new GecersizDurumGecisiException("'" + durum.etiket() + "' durumundan '"
                    + yeniDurum.etiket() + "' durumuna geçilemez.");
        }
        if (durum == KargoDurumu.SUBEDE_KABUL && yeniDurum == KargoDurumu.VARIS_SUBESINDE && !ayniSehirIciMi()) {
            throw new GecersizDurumGecisiException("Çıkış ve varış şubesi farklı illerde olduğu için kargo önce transfer merkezine gitmeli.");
        }
        String temizAciklama = bosIseNull(aciklama);
        if (yeniDurum.aciklamaZorunluMu() && temizAciklama == null) {
            throw new DogrulamaException("'" + yeniDurum.etiket() + "' durumu için açıklama zorunlu.");
        }
        if (yeniDurum == KargoDurumu.DAGITIMA_CIKTI && arac == null) {
            throw new IsKuraliIhlaliException("Dağıtıma çıkmak için kargo önce bir araca yüklenmeli.");
        }
        KargoDurumu oncekiDurum = durum;
        this.durum = yeniDurum;
        this.mevcutSube = yeniMevcutSube(yeniDurum, islemYapan);
        if (yeniDurum == KargoDurumu.TESLIM_EDILDI) {
            this.teslimZamani = zaman;
        }
        if (yeniDurum.aractanIndirmeGerektirirMi() && arac != null) {
            arac.indir(this);
        }
        HareketKaydi hareket = HareketKaydi.olustur(this, oncekiDurum, yeniDurum, mevcutSube, islemYapan,
                temizAciklama, zaman);
        hareketler.add(hareket);
        return hareket;
    }

    public void aracaYuklendi(Arac yuklenenArac) {
        if (arac != null) {
            throw new IsKuraliIhlaliException("Kargo zaten bir araçta.");
        }
        this.arac = yuklenenArac;
    }

    public void aractanIndirildi() {
        this.arac = null;
    }

    public boolean sonDurumdaMi() {
        return durum.sonDurumMu();
    }

    public boolean gecikmisMi(LocalDate bugun) {
        return !durum.sonDurumMu() && bugun.isAfter(tahminiTeslimTarihi);
    }

    public boolean ayniSehirIciMi() {
        return cikisSubesi.ayniIldeMi(varisSubesi);
    }

    public List<HareketKaydi> hareketler() {
        return List.copyOf(hareketler);
    }

    private Sube yeniMevcutSube(KargoDurumu yeniDurum, Personel islemYapan) {
        if (yeniDurum == KargoDurumu.VARIS_SUBESINDE) {
            return varisSubesi;
        }
        if (yeniDurum == KargoDurumu.IADE_EDILDI) {
            return cikisSubesi;
        }
        return islemYapan.sube() == null ? mevcutSube : islemYapan.sube();
    }

    private static BigDecimal agirlikDogrula(BigDecimal agirlik) {
        if (agirlik == null || agirlik.compareTo(EN_AZ_AGIRLIK) < 0 || agirlik.compareTo(EN_FAZLA_AGIRLIK) > 0) {
            throw new DogrulamaException("Ağırlık 0,01 ile 1000 kg arasında olmalı.");
        }
        return agirlik.setScale(2, RoundingMode.HALF_UP);
    }

    private static String bosIseNull(String metin) {
        if (metin == null || metin.isBlank()) {
            return null;
        }
        String temiz = metin.strip();
        if (temiz.length() > 250) {
            throw new DogrulamaException("Açıklama en fazla 250 karakter olabilir.");
        }
        return temiz;
    }

    public String takipNo() {
        return takipNo;
    }

    public Gonderici gonderici() {
        return gonderici;
    }

    public Alici alici() {
        return alici;
    }

    public Sube cikisSubesi() {
        return cikisSubesi;
    }

    public Sube varisSubesi() {
        return varisSubesi;
    }

    public Sube mevcutSube() {
        return mevcutSube;
    }

    public BigDecimal agirlikKg() {
        return agirlikKg;
    }

    public Boyut boyut() {
        return boyut;
    }

    public String icerikAciklamasi() {
        return icerikAciklamasi;
    }

    public KargoDurumu durum() {
        return durum;
    }

    public BigDecimal ucret() {
        return ucret;
    }

    public LocalDate tahminiTeslimTarihi() {
        return tahminiTeslimTarihi;
    }

    public Instant teslimZamani() {
        return teslimZamani;
    }

    public Arac arac() {
        return arac;
    }
}
