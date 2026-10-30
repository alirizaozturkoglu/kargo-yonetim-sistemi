package com.kargo.arac.model;

import com.kargo.kargo.model.Kargo;
import com.kargo.ortak.istisna.AracUygunDegilException;
import com.kargo.ortak.istisna.DogrulamaException;
import com.kargo.ortak.istisna.IsKuraliIhlaliException;
import com.kargo.ortak.istisna.KapasiteAsildiException;
import com.kargo.ortak.model.TemelEntity;
import com.kargo.personel.model.KargoGorevlisi;
import com.kargo.sube.model.Sube;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Entity
@Table(name = "araclar")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "arac_turu", length = 20)
public abstract class Arac extends TemelEntity {

    private static final Pattern PLAKA_BICIMI = Pattern.compile("^(0[1-9]|[1-7][0-9]|8[01]) [A-Z]{1,3} \\d{2,4}$");
    private static final Pattern BOSLUKLAR = Pattern.compile("\\s+");

    @Column(name = "plaka", nullable = false, unique = true, updatable = false, length = 12)
    private String plaka;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sube_id", nullable = false)
    private Sube sube;

    @Enumerated(EnumType.STRING)
    @Column(name = "durum", nullable = false, length = 20)
    private AracDurumu durum = AracDurumu.MUSAIT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "atanan_gorevli_id")
    private KargoGorevlisi atananGorevli;

    @OneToMany(mappedBy = "arac")
    private List<Kargo> yuk = new ArrayList<>();

    protected Arac() {
    }

    protected Arac(String plaka, Sube sube) {
        if (sube == null) {
            throw new DogrulamaException("Aracın bir şubesi olmalı.");
        }
        this.plaka = plakaDogrula(plaka);
        this.sube = sube;
    }

    public abstract AracTuru tur();

    public abstract BigDecimal kapasiteKg();

    public abstract boolean tasiyabilirMi(Kargo kargo);

    public BigDecimal mevcutYukKg() {
        return yuk.stream().map(Kargo::agirlikKg).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal kalanKapasiteKg() {
        return kapasiteKg().subtract(mevcutYukKg());
    }

    public int dolulukYuzdesi() {
        return mevcutYukKg().multiply(BigDecimal.valueOf(100))
                .divide(kapasiteKg(), 0, RoundingMode.HALF_UP)
                .intValue();
    }

    public void yukle(Kargo kargo) {
        if (durum == AracDurumu.BAKIMDA) {
            throw new AracUygunDegilException("Bakımdaki araca kargo yüklenemez.");
        }
        if (!kargo.durum().aracaYuklenebilirMi()) {
            throw new IsKuraliIhlaliException("'" + kargo.durum().etiket() + "' durumundaki kargo araca yüklenemez.");
        }
        if (kargo.arac() != null) {
            throw new IsKuraliIhlaliException("Kargo zaten bir araçta.");
        }
        if (!sube.equals(kargo.mevcutSube())) {
            throw new IsKuraliIhlaliException("Kargo ile araç aynı şubede olmalı.");
        }
        if (!tasiyabilirMi(kargo)) {
            throw new AracUygunDegilException(tur().etiket() + " bu kargoyu taşıyamaz.");
        }
        if (kalanKapasiteKg().compareTo(kargo.agirlikKg()) < 0) {
            throw new KapasiteAsildiException("Aracın kalan kapasitesi (" + kalanKapasiteKg() + " kg) yetersiz.");
        }
        kargo.aracaYuklendi(this);
        yuk.add(kargo);
    }

    public void indir(Kargo kargo) {
        if (!yuk.remove(kargo)) {
            throw new IsKuraliIhlaliException("Kargo bu araçta değil.");
        }
        kargo.aractanIndirildi();
    }

    public void durumDegistir(AracDurumu yeniDurum) {
        if (yeniDurum == null) {
            throw new DogrulamaException("Araç durumu zorunlu.");
        }
        if (yeniDurum == AracDurumu.BAKIMDA && !yuk.isEmpty()) {
            throw new IsKuraliIhlaliException("Üzerinde kargo olan araç bakıma alınamaz.");
        }
        this.durum = yeniDurum;
    }

    public void gorevliyeAta(KargoGorevlisi gorevli) {
        if (gorevli != null) {
            if (!gorevli.aktifMi()) {
                throw new IsKuraliIhlaliException("Pasif personele araç atanamaz.");
            }
            if (!sube.equals(gorevli.sube())) {
                throw new IsKuraliIhlaliException("Araç sadece kendi şubesindeki görevliye atanabilir.");
            }
        }
        this.atananGorevli = gorevli;
    }

    public static String plakaDogrula(String hamPlaka) {
        if (hamPlaka == null || hamPlaka.isBlank()) {
            throw new DogrulamaException("Plaka boş olamaz.");
        }
        String plaka = BOSLUKLAR.matcher(hamPlaka.strip().toUpperCase(Locale.ROOT)).replaceAll(" ");
        if (!PLAKA_BICIMI.matcher(plaka).matches()) {
            throw new DogrulamaException("Plaka biçimi geçersiz. Örnek: 34 ABC 123");
        }
        return plaka;
    }

    public String plaka() {
        return plaka;
    }

    public Sube sube() {
        return sube;
    }

    public AracDurumu durum() {
        return durum;
    }

    public KargoGorevlisi atananGorevli() {
        return atananGorevli;
    }

    public List<Kargo> yuk() {
        return List.copyOf(yuk);
    }
}
