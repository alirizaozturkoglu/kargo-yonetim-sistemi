package com.kargo.kargo.model;

import com.kargo.arac.model.Kamyonet;
import com.kargo.kisi.model.Adres;
import com.kargo.kisi.model.Alici;
import com.kargo.ortak.istisna.DogrulamaException;
import com.kargo.ortak.istisna.GecersizDurumGecisiException;
import com.kargo.ortak.istisna.IsKuraliIhlaliException;
import com.kargo.ortak.model.Boyut;
import com.kargo.ortak.model.Telefon;
import com.kargo.sube.model.Sube;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static com.kargo.kargo.model.KargoTestVerisi.TARIFE;
import static com.kargo.kargo.model.KargoTestVerisi.ZAMAN;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class KargoTest {

    private final KargoTestVerisi veri = new KargoTestVerisi();

    @Test
    void yeniKargoOlusturulduDurumundaVeTekHareketKaydiylaBaslar() {
        StandartKargo kargo = veri.standart("2");

        assertThat(kargo.durum()).isEqualTo(KargoDurumu.OLUSTURULDU);
        assertThat(kargo.hareketler()).hasSize(1);
        assertThat(kargo.hareketler().getFirst().yeniDurum()).isEqualTo(KargoDurumu.OLUSTURULDU);
        assertThat(kargo.mevcutSube()).isSameAs(veri.istanbul);
    }

    @Test
    void standartUcretTabanArtiKiloUcretidir() {
        assertThat(veri.standart("2").ucret()).isEqualByComparingTo("70.00");
    }

    @Test
    void desiAgirliktanBuyukseDesiFaturalanir() {
        StandartKargo kargo = new StandartKargo(veri.bilgiler("1", new Boyut(30, 30, 30), veri.ankara));

        assertThat(kargo.faturalanacakAgirlik()).isEqualByComparingTo("9.00");
        assertThat(kargo.ucret()).isEqualByComparingTo("140.00");
    }

    @Test
    void cokBicimliUcretHesabiTureGoreDegisir() {
        Kargo hizli = new HizliKargo(veri.bilgiler("2", new Boyut(10, 10, 10), veri.ankara));
        Kargo kirilabilir = new KirilabilirKargo(veri.bilgiler("2", new Boyut(10, 10, 10), veri.ankara),
                new BigDecimal("1000"));

        assertThat(hizli.ucret()).isEqualByComparingTo("135.00");
        assertThat(kirilabilir.ucret()).isEqualByComparingTo("90.00");
        assertThat(hizli.ucretHesapla(TARIFE)).isNotEqualByComparingTo(kirilabilir.ucretHesapla(TARIFE));
    }

    @Test
    void tahminiTeslimTarihiHaftaSonunuAtlar() {
        assertThat(veri.standart("2").tahminiTeslimTarihi()).isEqualTo(LocalDate.of(2026, 11, 4));
        assertThat(new HizliKargo(veri.bilgiler("2", new Boyut(10, 10, 10), veri.ankara)).tahminiTeslimTarihi())
                .isEqualTo(LocalDate.of(2026, 11, 2));
    }

    @Test
    void hizliKargoOtuzKilodanAgirOlamaz() {
        assertThatThrownBy(() -> new HizliKargo(veri.bilgiler("31", new Boyut(10, 10, 10), veri.ankara)))
                .isInstanceOf(DogrulamaException.class);
    }

    @Test
    void kirilabilirKargodaBeyanDegeriZorunludur() {
        assertThatThrownBy(() -> new KirilabilirKargo(veri.bilgiler("2", new Boyut(10, 10, 10), veri.ankara), null))
                .isInstanceOf(DogrulamaException.class);
    }

    @Test
    void gondericiVeAliciAyniTelefonaSahipOlamaz() {
        Alici ayniTelefonluAlici = new Alici("Ali", "Demir", Telefon.olustur("05321112233"),
                new Adres("Ankara", "Çankaya", "Atatürk Bulvarı No 2", null), null);
        KargoBilgileri bilgiler = new KargoBilgileri("KRG23456789AB", veri.gonderici, ayniTelefonluAlici,
                veri.istanbul, veri.ankara, BigDecimal.ONE, new Boyut(10, 10, 10), null, veri.istanbulGorevlisi,
                ZAMAN, KargoTestVerisi.CUMA, TARIFE);

        assertThatThrownBy(() -> new StandartKargo(bilgiler)).isInstanceOf(DogrulamaException.class);
    }

    @Test
    void herDurumDegisikligiHareketKaydiUretir() {
        StandartKargo kargo = veri.standart("2");

        HareketKaydi hareket = kargo.durumDegistir(KargoDurumu.SUBEDE_KABUL, null, veri.istanbulGorevlisi, ZAMAN);

        assertThat(kargo.hareketler()).hasSize(2).last().isSameAs(hareket);
        assertThat(hareket.oncekiDurum()).isEqualTo(KargoDurumu.OLUSTURULDU);
        assertThat(hareket.islemYapanAdi()).isEqualTo("Ayşe Yılmaz");
    }

    @Test
    void gecersizGecisReddedilirVeKayitEklenmez() {
        StandartKargo kargo = veri.standart("2");

        assertThatThrownBy(() -> kargo.durumDegistir(KargoDurumu.TESLIM_EDILDI, null, veri.istanbulGorevlisi, ZAMAN))
                .isInstanceOf(GecersizDurumGecisiException.class);
        assertThat(kargo.hareketler()).hasSize(1);
        assertThat(kargo.durum()).isEqualTo(KargoDurumu.OLUSTURULDU);
    }

    @Test
    void farkliSehreGidenKargoTransferMerkeziniAtlayamaz() {
        StandartKargo kargo = veri.standart("2");
        kargo.durumDegistir(KargoDurumu.SUBEDE_KABUL, null, veri.istanbulGorevlisi, ZAMAN);

        assertThatThrownBy(() -> kargo.durumDegistir(KargoDurumu.VARIS_SUBESINDE, null, veri.ankaraGorevlisi, ZAMAN))
                .isInstanceOf(GecersizDurumGecisiException.class);
    }

    @Test
    void ayniIldekiSubeyeGidenKargoTransferMerkeziniAtlayabilir() {
        Sube besiktas = new Sube("IST02", "Beşiktaş", "istanbul");
        StandartKargo kargo = new StandartKargo(veri.bilgiler("2", new Boyut(10, 10, 10), besiktas));
        kargo.durumDegistir(KargoDurumu.SUBEDE_KABUL, null, veri.istanbulGorevlisi, ZAMAN);

        kargo.durumDegistir(KargoDurumu.VARIS_SUBESINDE, null, veri.istanbulGorevlisi, ZAMAN);

        assertThat(kargo.durum()).isEqualTo(KargoDurumu.VARIS_SUBESINDE);
        assertThat(kargo.mevcutSube()).isSameAs(besiktas);
    }

    @Test
    void aracaYuklenmedenDagitimaCikilamaz() {
        StandartKargo kargo = varisSubesindeKargo();

        assertThatThrownBy(() -> kargo.durumDegistir(KargoDurumu.DAGITIMA_CIKTI, null, veri.ankaraGorevlisi, ZAMAN))
                .isInstanceOf(IsKuraliIhlaliException.class);
    }

    @Test
    void teslimEdilenKargoAractanInerVeArtikDegistirilemez() {
        StandartKargo kargo = varisSubesindeKargo();
        Kamyonet kamyonet = new Kamyonet("06 ABC 123", veri.ankara);
        kamyonet.yukle(kargo);
        kargo.durumDegistir(KargoDurumu.DAGITIMA_CIKTI, null, veri.ankaraGorevlisi, ZAMAN);

        kargo.durumDegistir(KargoDurumu.TESLIM_EDILDI, null, veri.ankaraGorevlisi, ZAMAN);

        assertThat(kargo.arac()).isNull();
        assertThat(kamyonet.yuk()).isEmpty();
        assertThat(kargo.teslimZamani()).isEqualTo(ZAMAN);
        assertThatThrownBy(() -> kargo.durumDegistir(KargoDurumu.IADE_SURECINDE, "deneme", veri.ankaraGorevlisi, ZAMAN))
                .isInstanceOf(GecersizDurumGecisiException.class);
    }

    @Test
    void teslimEdilemediDurumundaAciklamaZorunludur() {
        StandartKargo kargo = varisSubesindeKargo();
        new Kamyonet("06 ABC 123", veri.ankara).yukle(kargo);
        kargo.durumDegistir(KargoDurumu.DAGITIMA_CIKTI, null, veri.ankaraGorevlisi, ZAMAN);

        assertThatThrownBy(() -> kargo.durumDegistir(KargoDurumu.TESLIM_EDILEMEDI, "  ", veri.ankaraGorevlisi, ZAMAN))
                .isInstanceOf(DogrulamaException.class);
    }

    @Test
    void hareketListesiDisaridanDegistirilemez() {
        StandartKargo kargo = veri.standart("2");

        assertThatThrownBy(() -> kargo.hareketler().clear()).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void gecikmeTahminiTarihtenSonraBaslar() {
        StandartKargo kargo = veri.standart("2");

        assertThat(kargo.gecikmisMi(kargo.tahminiTeslimTarihi())).isFalse();
        assertThat(kargo.gecikmisMi(kargo.tahminiTeslimTarihi().plusDays(1))).isTrue();
    }

    private StandartKargo varisSubesindeKargo() {
        StandartKargo kargo = veri.standart("2");
        kargo.durumDegistir(KargoDurumu.SUBEDE_KABUL, null, veri.istanbulGorevlisi, ZAMAN);
        kargo.durumDegistir(KargoDurumu.TRANSFER_MERKEZINDE, null, veri.istanbulGorevlisi, ZAMAN);
        kargo.durumDegistir(KargoDurumu.VARIS_SUBESINDE, null, veri.ankaraGorevlisi, ZAMAN);
        return kargo;
    }
}
