package com.kargo.personel.servis;

import com.kargo.TestSifreleri;
import com.kargo.guvenlik.GuvenlikOzellikleri;
import com.kargo.personel.model.Personel;
import com.kargo.personel.model.Yonetici;
import com.kargo.personel.repository.PersonelRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class IlkYoneticiKurulumuTest {

    private final PersonelRepository personelRepository = mock(PersonelRepository.class);
    private final PasswordEncoder sifreKodlayici = new BCryptPasswordEncoder(4);

    @Test
    void ortamDegiskeniYoksaKullaniciOlusturulmaz() {
        when(personelRepository.yoneticiVarMi()).thenReturn(false);

        kurulum(null, null).run(null);

        verify(personelRepository, never()).save(any());
    }

    @Test
    void yoneticiVarsaYeniKullaniciOlusturulmaz() {
        when(personelRepository.yoneticiVarMi()).thenReturn(true);

        kurulum("ilk.yonetici", TestSifreleri.rastgele()).run(null);

        verify(personelRepository, never()).save(any());
    }

    @Test
    void ortamDegiskeniVarsaSifresiOzetlenmisYoneticiOlusturulur() {
        String sifre = TestSifreleri.rastgele();
        when(personelRepository.yoneticiVarMi()).thenReturn(false);

        kurulum("ilk.yonetici", sifre).run(null);

        ArgumentCaptor<Personel> kaydedilen = ArgumentCaptor.forClass(Personel.class);
        verify(personelRepository).save(kaydedilen.capture());
        assertThat(kaydedilen.getValue()).isInstanceOf(Yonetici.class);
        assertThat(kaydedilen.getValue().kullaniciAdi()).isEqualTo("ilk.yonetici");
        assertThat(kaydedilen.getValue().sifreEslesiyorMu(sifre, sifreKodlayici)).isTrue();
    }

    @Test
    void zayifSifreyleUygulamaAcilmaz() {
        when(personelRepository.yoneticiVarMi()).thenReturn(false);

        assertThatThrownBy(() -> kurulum("ilk.yonetici", "zayif").run(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageNotContaining("zayif");
        verify(personelRepository, never()).save(any());
    }

    private IlkYoneticiKurulumu kurulum(String kullaniciAdi, String sifre) {
        GuvenlikOzellikleri ozellikler = new GuvenlikOzellikleri(
                new GuvenlikOzellikleri.Jwt(null, Duration.ofHours(1)),
                new GuvenlikOzellikleri.Giris(5, Duration.ofMinutes(15), 20),
                new GuvenlikOzellikleri.Cors(List.of("http://localhost:5173")),
                new GuvenlikOzellikleri.IlkYonetici(kullaniciAdi, sifre),
                new GuvenlikOzellikleri.Takip(30));
        return new IlkYoneticiKurulumu(personelRepository, sifreKodlayici, ozellikler);
    }
}
