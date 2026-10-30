package com.kargo.personel.model;

import com.kargo.ortak.istisna.DogrulamaException;
import com.kargo.sube.model.Sube;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PersonelTest {

    private static final Instant SIMDI = Instant.parse("2026-10-30T10:00:00Z");
    private static final Duration KILIT_SURESI = Duration.ofMinutes(15);

    private final Sube sube = new Sube("IST01", "Kadıköy", "İstanbul");

    @Test
    void esikKadarHataliGiristenSonraHesapKilitlenir() {
        KargoGorevlisi gorevli = yeniGorevli();

        for (int deneme = 1; deneme < 5; deneme++) {
            assertThat(gorevli.basarisizGirisKaydet(SIMDI, 5, KILIT_SURESI)).isFalse();
        }

        assertThat(gorevli.basarisizGirisKaydet(SIMDI, 5, KILIT_SURESI)).isTrue();
        assertThat(gorevli.kilitliMi(SIMDI.plusSeconds(60))).isTrue();
        assertThat(gorevli.kilitliMi(SIMDI.plus(KILIT_SURESI))).isFalse();
    }

    @Test
    void sifreDegisinceTokenSurumuArtarVeKilitKalkar() {
        KargoGorevlisi gorevli = yeniGorevli();
        for (int deneme = 0; deneme < 5; deneme++) {
            gorevli.basarisizGirisKaydet(SIMDI, 5, KILIT_SURESI);
        }
        int eskiSurum = gorevli.tokenSurumu();

        gorevli.sifreyiDegistir("yeni-hash");

        assertThat(gorevli.tokenSurumu()).isGreaterThan(eskiSurum);
        assertThat(gorevli.kilitliMi(SIMDI)).isFalse();
    }

    @Test
    void pasiflestirmeTokenlariGecersizKilar() {
        KargoGorevlisi gorevli = yeniGorevli();
        int eskiSurum = gorevli.tokenSurumu();

        gorevli.aktiflikDegistir(false);

        assertThat(gorevli.aktifMi()).isFalse();
        assertThat(gorevli.tokenSurumu()).isGreaterThan(eskiSurum);
    }

    @Test
    void gorevliSubesizOlusturulamaz() {
        assertThatThrownBy(() -> new KargoGorevlisi("Ayşe", "Yılmaz", null, "ayse.yilmaz", "hash", null))
                .isInstanceOf(DogrulamaException.class);
    }

    @Test
    void yoneticiSubesizOlusturulabilirVeTumYetkilereSahiptir() {
        Yonetici yonetici = new Yonetici("Ali", "Demir", null, "ali.demir", "hash", null);

        assertThat(yonetici.tumSubelereErisebilir()).isTrue();
        assertThat(yonetici.yetkiler()).containsExactlyInAnyOrder(Yetki.values());
    }

    @Test
    void gorevliYonetimYetkilerineSahipDegildir() {
        KargoGorevlisi gorevli = yeniGorevli();

        assertThat(gorevli.tumSubelereErisebilir()).isFalse();
        assertThat(gorevli.yetkisiVarMi(Yetki.PERSONEL_YONET)).isFalse();
        assertThat(gorevli.yetkisiVarMi(Yetki.KARGO_DURUM_GUNCELLE)).isTrue();
    }

    @Test
    void kullaniciAdiKucukHarfeCevrilirVeBicimiDenetlenir() {
        assertThat(Personel.kullaniciAdiDogrula("  Ayse.Yilmaz ")).isEqualTo("ayse.yilmaz");
        assertThatThrownBy(() -> Personel.kullaniciAdiDogrula("ay")).isInstanceOf(DogrulamaException.class);
        assertThatThrownBy(() -> Personel.kullaniciAdiDogrula("ayşe")).isInstanceOf(DogrulamaException.class);
        assertThatThrownBy(() -> Personel.kullaniciAdiDogrula("a' or 1=1")).isInstanceOf(DogrulamaException.class);
    }

    private KargoGorevlisi yeniGorevli() {
        return new KargoGorevlisi("Ayşe", "Yılmaz", null, "ayse.yilmaz", "hash", sube);
    }
}
