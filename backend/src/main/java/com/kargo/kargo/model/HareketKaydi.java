package com.kargo.kargo.model;

import com.kargo.personel.model.Personel;
import com.kargo.sube.model.Sube;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

@Entity
@Immutable
@Table(name = "hareket_kayitlari", indexes = @Index(name = "ix_hareket_kargo_zaman", columnList = "kargo_id, zaman"))
public class HareketKaydi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kargo_id", nullable = false, updatable = false)
    private Kargo kargo;

    @Enumerated(EnumType.STRING)
    @Column(name = "onceki_durum", length = 30, updatable = false)
    private KargoDurumu oncekiDurum;

    @Enumerated(EnumType.STRING)
    @Column(name = "yeni_durum", nullable = false, length = 30, updatable = false)
    private KargoDurumu yeniDurum;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sube_id", updatable = false)
    private Sube sube;

    @Column(name = "islem_yapan_id", updatable = false)
    private Long islemYapanId;

    @Column(name = "islem_yapan_adi", nullable = false, length = 101, updatable = false)
    private String islemYapanAdi;

    @Column(name = "aciklama", length = 250, updatable = false)
    private String aciklama;

    @Column(name = "zaman", nullable = false, updatable = false)
    private Instant zaman;

    protected HareketKaydi() {
    }

    private HareketKaydi(Kargo kargo, KargoDurumu oncekiDurum, KargoDurumu yeniDurum, Sube sube,
                         Personel islemYapan, String aciklama, Instant zaman) {
        this.kargo = kargo;
        this.oncekiDurum = oncekiDurum;
        this.yeniDurum = yeniDurum;
        this.sube = sube;
        this.islemYapanId = islemYapan.id();
        this.islemYapanAdi = islemYapan.tamAd();
        this.aciklama = aciklama;
        this.zaman = zaman;
    }

    static HareketKaydi olustur(Kargo kargo, KargoDurumu oncekiDurum, KargoDurumu yeniDurum, Sube sube,
                                Personel islemYapan, String aciklama, Instant zaman) {
        return new HareketKaydi(kargo, oncekiDurum, yeniDurum, sube, islemYapan, aciklama, zaman);
    }

    public Long id() {
        return id;
    }

    public KargoDurumu oncekiDurum() {
        return oncekiDurum;
    }

    public KargoDurumu yeniDurum() {
        return yeniDurum;
    }

    public Sube sube() {
        return sube;
    }

    public Long islemYapanId() {
        return islemYapanId;
    }

    public String islemYapanAdi() {
        return islemYapanAdi;
    }

    public String aciklama() {
        return aciklama;
    }

    public Instant zaman() {
        return zaman;
    }
}
