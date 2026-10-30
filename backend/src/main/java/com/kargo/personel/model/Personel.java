package com.kargo.personel.model;

import com.kargo.kisi.model.Kisi;
import com.kargo.ortak.istisna.DogrulamaException;
import com.kargo.ortak.model.Telefon;
import com.kargo.sube.model.Sube;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

@Entity
@Table(name = "personeller")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "personel_tipi", length = 20)
public abstract class Personel extends Kisi {

    private static final Pattern KULLANICI_ADI_BICIMI = Pattern.compile("^[a-z0-9._]{3,30}$");

    @Column(name = "kullanici_adi", nullable = false, unique = true, updatable = false, length = 30)
    private String kullaniciAdi;

    @Column(name = "sifre_ozeti", nullable = false, length = 100)
    private String sifreOzeti;

    @Column(name = "aktif", nullable = false)
    private boolean aktif = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sube_id")
    private Sube sube;

    @Column(name = "basarisiz_giris_sayisi", nullable = false)
    private int basarisizGirisSayisi;

    @Column(name = "kilit_bitis_zamani")
    private Instant kilitBitisZamani;

    @Column(name = "token_surumu", nullable = false)
    private int tokenSurumu;

    protected Personel() {
    }

    protected Personel(String ad, String soyad, Telefon telefon, String kullaniciAdi, String sifreOzeti, Sube sube) {
        super(ad, soyad, telefon);
        this.kullaniciAdi = kullaniciAdiDogrula(kullaniciAdi);
        this.sifreOzeti = sifreOzeti;
        this.sube = subeDogrula(sube);
    }

    public abstract Rol rol();

    public abstract Set<Yetki> yetkiler();

    public abstract boolean tumSubelereErisebilir();

    protected abstract Sube subeDogrula(Sube sube);

    @Override
    public String kisiTuru() {
        return rol().etiket();
    }

    public boolean yetkisiVarMi(Yetki yetki) {
        return yetkiler().contains(yetki);
    }

    public boolean sifreEslesiyorMu(String hamSifre, PasswordEncoder sifreKodlayici) {
        return sifreKodlayici.matches(hamSifre, sifreOzeti);
    }

    public void sifreyiDegistir(String yeniSifreOzeti) {
        this.sifreOzeti = yeniSifreOzeti;
        this.basarisizGirisSayisi = 0;
        this.kilitBitisZamani = null;
        tokenlariGecersizKil();
    }

    public void bilgileriGuncelle(String ad, String soyad, Telefon telefon, Sube sube) {
        kisiBilgileriniGuncelle(ad, soyad, telefon);
        Sube yeniSube = subeDogrula(sube);
        if (!ayniSubeMi(this.sube, yeniSube)) {
            this.sube = yeniSube;
            tokenlariGecersizKil();
        }
    }

    public void aktiflikDegistir(boolean aktif) {
        if (this.aktif != aktif) {
            this.aktif = aktif;
            tokenlariGecersizKil();
        }
    }

    public boolean kilitliMi(Instant simdi) {
        return kilitBitisZamani != null && simdi.isBefore(kilitBitisZamani);
    }

    public boolean basarisizGirisKaydet(Instant simdi, int enFazlaDeneme, Duration kilitSuresi) {
        basarisizGirisSayisi++;
        if (basarisizGirisSayisi >= enFazlaDeneme) {
            kilitBitisZamani = simdi.plus(kilitSuresi);
            basarisizGirisSayisi = 0;
            return true;
        }
        return false;
    }

    public void girisBasarili() {
        basarisizGirisSayisi = 0;
        kilitBitisZamani = null;
    }

    public void kilidiAc() {
        basarisizGirisSayisi = 0;
        kilitBitisZamani = null;
    }

    public static String kullaniciAdiDogrula(String hamKullaniciAdi) {
        if (hamKullaniciAdi == null) {
            throw new DogrulamaException("Kullanıcı adı boş olamaz.");
        }
        String temiz = hamKullaniciAdi.strip().toLowerCase(Locale.ROOT);
        if (!KULLANICI_ADI_BICIMI.matcher(temiz).matches()) {
            throw new DogrulamaException("Kullanıcı adı 3-30 karakter olmalı; sadece küçük harf, rakam, nokta ve alt çizgi içerebilir.");
        }
        return temiz;
    }

    private void tokenlariGecersizKil() {
        tokenSurumu++;
    }

    private static boolean ayniSubeMi(Sube birinci, Sube ikinci) {
        if (birinci == null || ikinci == null) {
            return birinci == ikinci;
        }
        return birinci.equals(ikinci);
    }

    public String kullaniciAdi() {
        return kullaniciAdi;
    }

    public boolean aktifMi() {
        return aktif;
    }

    public Sube sube() {
        return sube;
    }

    public int tokenSurumu() {
        return tokenSurumu;
    }
}
