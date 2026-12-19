package com.kargo.guvenlik;

import com.jayway.jsonpath.JsonPath;
import com.kargo.TestSifreleri;
import com.kargo.personel.model.KargoGorevlisi;
import com.kargo.personel.model.Yonetici;
import com.kargo.personel.repository.PersonelRepository;
import com.kargo.sube.model.Sube;
import com.kargo.sube.repository.SubeRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class GuvenlikEntegrasyonTest {

    private static final String YONETICI_KULLANICI_ADI = "test.yonetici";
    private static final String GOREVLI_KULLANICI_ADI = "test.gorevli";

    @Autowired
    private MockMvc istekGonderici;

    @Autowired
    private PersonelRepository personelRepository;

    @Autowired
    private SubeRepository subeRepository;

    @Autowired
    private PasswordEncoder sifreKodlayici;

    private Sube sube;
    private Yonetici yonetici;
    private KargoGorevlisi gorevli;
    private String yoneticiSifresi;
    private String gorevliSifresi;

    @BeforeEach
    void testKullanicilariniOlustur() {
        sube = subeRepository.save(new Sube("TST01", "Test Şubesi", "İstanbul"));
        yoneticiSifresi = TestSifreleri.rastgele();
        gorevliSifresi = TestSifreleri.rastgele();
        yonetici = personelRepository.save(new Yonetici("Test", "Yönetici", null,
                YONETICI_KULLANICI_ADI, sifreKodlayici.encode(yoneticiSifresi), null));
        gorevli = personelRepository.save(new KargoGorevlisi("Test", "Görevli", null,
                GOREVLI_KULLANICI_ADI, sifreKodlayici.encode(gorevliSifresi), sube));
    }

    @AfterEach
    void testKullanicilariniSil() {
        personelRepository.deleteAll();
        subeRepository.deleteAll();
        assertThat(personelRepository.count()).isZero();
    }

    @Test
    void dogruBilgilerleGirisTokenDonerVeOnbellegeAlinmaz() throws Exception {
        girisIstegi(YONETICI_KULLANICI_ADI, yoneticiSifresi)
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("no-store")))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tip").value("Bearer"))
                .andExpect(jsonPath("$.personel.rol").value("YONETICI"))
                .andExpect(content().string(not(containsString("sifre"))))
                .andExpect(content().string(not(containsString(yoneticiSifresi))));
    }

    @Test
    void yanlisSifreVeOlmayanKullaniciAyniCevabiAlir() throws Exception {
        String yanlisSifreCevabi = girisIstegi(YONETICI_KULLANICI_ADI, TestSifreleri.rastgele())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.hataKodu").value("GIRIS_HATALI"))
                .andReturn().getResponse().getContentAsString();
        String olmayanKullaniciCevabi = girisIstegi("olmayan.kullanici", TestSifreleri.rastgele())
                .andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();

        assertThat(JsonPath.<String>read(yanlisSifreCevabi, "$.detail"))
                .isEqualTo(JsonPath.<String>read(olmayanKullaniciCevabi, "$.detail"));
    }

    @Test
    void besHataliGiristenSonraDogruSifreDeReddedilir() throws Exception {
        for (int deneme = 0; deneme < 5; deneme++) {
            girisIstegi(GOREVLI_KULLANICI_ADI, TestSifreleri.rastgele()).andExpect(status().isUnauthorized());
        }

        girisIstegi(GOREVLI_KULLANICI_ADI, gorevliSifresi).andExpect(status().isUnauthorized());
    }

    @Test
    void tokensizIstekReddedilir() throws Exception {
        istekGonderici.perform(get("/api/auth/ben"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.hataKodu").value("KIMLIK_DOGRULAMA_GEREKLI"));
    }

    @Test
    void sahteTokenReddedilir() throws Exception {
        istekGonderici.perform(get("/api/auth/ben").header(HttpHeaders.AUTHORIZATION,
                        "Bearer eyJhbGciOiJub25lIn0.eyJzdWIiOiIxIiwidHN2IjowfQ."))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void acikKayitUcuYoktur() throws Exception {
        istekGonderici.perform(post("/api/auth/kayit").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void gorevliPersonelYonetimineErisemez() throws Exception {
        String token = token(GOREVLI_KULLANICI_ADI, gorevliSifresi);

        istekGonderici.perform(get("/api/personeller").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.hataKodu").value("ERISIM_REDDEDILDI"));
    }

    @Test
    void yoneticiGorevliEkleyebilirVeCevaptaSifreYoktur() throws Exception {
        String token = token(YONETICI_KULLANICI_ADI, yoneticiSifresi);
        String yeniSifre = TestSifreleri.rastgele();

        istekGonderici.perform(post("/api/personeller")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rol":"GOREVLI","ad":"Yeni","soyad":"Görevli","telefon":"0532 111 22 33",
                                 "kullaniciAdi":"yeni.gorevli","sifre":"%s","subeId":%d}
                                """.formatted(yeniSifre, sube.id())))
                .andExpect(status().isCreated())
                .andExpect(header().exists(HttpHeaders.LOCATION))
                .andExpect(jsonPath("$.kullaniciAdi").value("yeni.gorevli"))
                .andExpect(content().string(not(containsString("sifre"))))
                .andExpect(content().string(not(containsString(yeniSifre))));
    }

    @Test
    void zayifSifreylePersonelEklenemez() throws Exception {
        String token = token(YONETICI_KULLANICI_ADI, yoneticiSifresi);

        istekGonderici.perform(post("/api/personeller")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rol":"GOREVLI","ad":"Yeni","soyad":"Görevli",
                                 "kullaniciAdi":"zayif.gorevli","sifre":"123456","subeId":%d}
                                """.formatted(sube.id())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.hataKodu").value("DOGRULAMA_HATASI"));
    }

    @Test
    void pasiflestirilenPersonelinTokeniHemenGecersizOlur() throws Exception {
        String gorevliTokeni = token(GOREVLI_KULLANICI_ADI, gorevliSifresi);
        String yoneticiTokeni = token(YONETICI_KULLANICI_ADI, yoneticiSifresi);

        istekGonderici.perform(patch("/api/personeller/{id}/aktiflik", gorevli.id())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + yoneticiTokeni)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"aktif\":false}"))
                .andExpect(status().isOk());

        istekGonderici.perform(get("/api/auth/ben").header(HttpHeaders.AUTHORIZATION, "Bearer " + gorevliTokeni))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void sifreDegisinceEskiTokenGecersizOlur() throws Exception {
        String eskiToken = token(GOREVLI_KULLANICI_ADI, gorevliSifresi);
        String yeniSifre = TestSifreleri.rastgele();

        String cevap = istekGonderici.perform(put("/api/auth/sifre")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + eskiToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mevcutSifre\":\"%s\",\"yeniSifre\":\"%s\"}".formatted(gorevliSifresi, yeniSifre)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        istekGonderici.perform(get("/api/auth/ben").header(HttpHeaders.AUTHORIZATION, "Bearer " + eskiToken))
                .andExpect(status().isUnauthorized());
        istekGonderici.perform(get("/api/auth/ben")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + JsonPath.read(cevap, "$.token")))
                .andExpect(status().isOk());
    }

    @Test
    void besHataliMevcutSifredenSonraSifreDegistirilemez() throws Exception {
        String token = token(GOREVLI_KULLANICI_ADI, gorevliSifresi);
        for (int deneme = 0; deneme < 5; deneme++) {
            sifreDegistirmeIstegi(token, TestSifreleri.rastgele()).andExpect(status().isUnprocessableContent());
        }

        sifreDegistirmeIstegi(token, gorevliSifresi).andExpect(status().isUnprocessableContent());
    }

    private ResultActions sifreDegistirmeIstegi(String token, String mevcutSifre) throws Exception {
        return istekGonderici.perform(put("/api/auth/sifre")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"mevcutSifre\":\"%s\",\"yeniSifre\":\"%s\"}"
                        .formatted(mevcutSifre, TestSifreleri.rastgele())));
    }

    @Test
    void yoneticiKendiniVeSonYoneticiyiPasiflestiremez() throws Exception {
        String token = token(YONETICI_KULLANICI_ADI, yoneticiSifresi);

        istekGonderici.perform(patch("/api/personeller/{id}/aktiflik", yonetici.id())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"aktif\":false}"))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.hataKodu").value("IS_KURALI_IHLALI"));
    }

    @Test
    void gorevliSubeEkleyemez() throws Exception {
        String token = token(GOREVLI_KULLANICI_ADI, gorevliSifresi);

        istekGonderici.perform(post("/api/subeler")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kod\":\"ANK01\",\"ad\":\"Çankaya\",\"il\":\"Ankara\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void bozukJsonIcinIcBilgiSizdirilmaz() throws Exception {
        istekGonderici.perform(post("/api/auth/giris").contentType(MediaType.APPLICATION_JSON).content("{bozuk"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.hataKodu").value("GECERSIZ_ISTEK"))
                .andExpect(content().string(not(containsString("Exception"))))
                .andExpect(content().string(not(containsString("tools.jackson"))));
    }

    @Test
    void yabanciAdrestenCorsIstegiReddedilir() throws Exception {
        istekGonderici.perform(options("/api/auth/giris")
                        .header(HttpHeaders.ORIGIN, "https://kotu-site.example")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isForbidden());
    }

    @Test
    void izinliAdrestenCorsIstegiKabulEdilir() throws Exception {
        istekGonderici.perform(options("/api/auth/giris")
                        .header(HttpHeaders.ORIGIN, "http://localhost:5173")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"));
    }

    @Test
    void guvenlikBasliklariEklenir() throws Exception {
        istekGonderici.perform(get("/api/auth/ben"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("Referrer-Policy", "no-referrer"));
    }

    @Test
    void apiDokumaniGirissizAcilir() throws Exception {
        istekGonderici.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }

    private ResultActions girisIstegi(String kullaniciAdi, String sifre) throws Exception {
        return istekGonderici.perform(post("/api/auth/giris")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"kullaniciAdi\":\"%s\",\"sifre\":\"%s\"}".formatted(kullaniciAdi, sifre)));
    }

    private String token(String kullaniciAdi, String sifre) throws Exception {
        String cevap = girisIstegi(kullaniciAdi, sifre)
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(cevap, "$.token");
    }
}
