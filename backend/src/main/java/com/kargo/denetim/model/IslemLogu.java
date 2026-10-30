package com.kargo.denetim.model;

import com.kargo.ortak.model.LogMetni;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

@Entity
@Immutable
@Table(name = "islem_loglari", indexes = {
        @Index(name = "ix_islem_loglari_zaman", columnList = "zaman"),
        @Index(name = "ix_islem_loglari_tur", columnList = "islem_turu")
})
public class IslemLogu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "zaman", nullable = false, updatable = false)
    private Instant zaman;

    @Enumerated(EnumType.STRING)
    @Column(name = "islem_turu", nullable = false, updatable = false, length = 40)
    private IslemTuru islemTuru;

    @Column(name = "yapan_kullanici_adi", length = 30, updatable = false)
    private String yapanKullaniciAdi;

    @Column(name = "hedef", length = 100, updatable = false)
    private String hedef;

    @Column(name = "ayrinti", length = 250, updatable = false)
    private String ayrinti;

    protected IslemLogu() {
    }

    public IslemLogu(Instant zaman, IslemTuru islemTuru, String yapanKullaniciAdi, String hedef, String ayrinti) {
        this.zaman = zaman;
        this.islemTuru = islemTuru;
        this.yapanKullaniciAdi = kisalt(yapanKullaniciAdi, 30);
        this.hedef = kisalt(hedef, 100);
        this.ayrinti = kisalt(ayrinti, 250);
    }

    private static String kisalt(String metin, int enUzun) {
        if (metin == null) {
            return null;
        }
        String temiz = LogMetni.temizle(metin);
        return temiz.length() > enUzun ? temiz.substring(0, enUzun) : temiz;
    }

    public Long id() {
        return id;
    }

    public Instant zaman() {
        return zaman;
    }

    public IslemTuru islemTuru() {
        return islemTuru;
    }

    public String yapanKullaniciAdi() {
        return yapanKullaniciAdi;
    }

    public String hedef() {
        return hedef;
    }

    public String ayrinti() {
        return ayrinti;
    }
}
