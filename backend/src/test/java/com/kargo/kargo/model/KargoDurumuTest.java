package com.kargo.kargo.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class KargoDurumuTest {

    @Test
    void sonDurumlardanBaskaDurumaGecilemez() {
        assertThat(KargoDurumu.TESLIM_EDILDI.sonDurumMu()).isTrue();
        assertThat(KargoDurumu.IADE_EDILDI.sonDurumMu()).isTrue();
        assertThat(KargoDurumu.IPTAL.sonDurumMu()).isTrue();
        assertThat(KargoDurumu.TESLIM_EDILDI.sonrakiler()).isEmpty();
    }

    @Test
    void normalAkisAdimAdimIlerler() {
        assertThat(KargoDurumu.OLUSTURULDU.gecebilirMi(KargoDurumu.SUBEDE_KABUL)).isTrue();
        assertThat(KargoDurumu.SUBEDE_KABUL.gecebilirMi(KargoDurumu.TRANSFER_MERKEZINDE)).isTrue();
        assertThat(KargoDurumu.TRANSFER_MERKEZINDE.gecebilirMi(KargoDurumu.VARIS_SUBESINDE)).isTrue();
        assertThat(KargoDurumu.VARIS_SUBESINDE.gecebilirMi(KargoDurumu.DAGITIMA_CIKTI)).isTrue();
        assertThat(KargoDurumu.DAGITIMA_CIKTI.gecebilirMi(KargoDurumu.TESLIM_EDILDI)).isTrue();
    }

    @Test
    void adimAtlanamazVeGeriDonulemez() {
        assertThat(KargoDurumu.OLUSTURULDU.gecebilirMi(KargoDurumu.TESLIM_EDILDI)).isFalse();
        assertThat(KargoDurumu.DAGITIMA_CIKTI.gecebilirMi(KargoDurumu.OLUSTURULDU)).isFalse();
        assertThat(KargoDurumu.SUBEDE_KABUL.gecebilirMi(KargoDurumu.IPTAL)).isFalse();
    }

    @Test
    void teslimEdilemeyenKargoTekrarDagitimaCikarYaDaIadeEdilir() {
        assertThat(KargoDurumu.TESLIM_EDILEMEDI.sonrakiler())
                .containsExactlyInAnyOrder(KargoDurumu.DAGITIMA_CIKTI, KargoDurumu.IADE_SURECINDE);
        assertThat(KargoDurumu.IADE_SURECINDE.gecebilirMi(KargoDurumu.IADE_EDILDI)).isTrue();
    }
}
