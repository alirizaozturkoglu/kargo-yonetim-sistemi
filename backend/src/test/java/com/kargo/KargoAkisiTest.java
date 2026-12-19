package com.kargo;

import com.jayway.jsonpath.JsonPath;
import com.kargo.arac.repository.AracRepository;
import com.kargo.denetim.repository.IslemLoguRepository;
import com.kargo.kargo.repository.KargoRepository;
import com.kargo.kisi.repository.MusteriRepository;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.net.URI;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class KargoAkisiTest {

    private static final String TAKIP_BICIMI = "^KRG[2-9A-HJ-NP-Z]{10}$";

    @Autowired
    private MockMvc istekGonderici;

    @Autowired
    private PasswordEncoder sifreKodlayici;

    @Autowired
    private SubeRepository subeRepository;

    @Autowired
    private PersonelRepository personelRepository;

    @Autowired
    private MusteriRepository musteriRepository;

    @Autowired
    private KargoRepository kargoRepository;

    @Autowired
    private AracRepository aracRepository;

    @Autowired
    private IslemLoguRepository islemLoguRepository;

    private Sube istanbul;
    private Sube ankara;
    private String yoneticiTokeni;
    private String istanbulTokeni;
    private String ankaraTokeni;

    @BeforeEach
    void testVerisiniHazirla() throws Exception {
        istanbul = subeRepository.save(new Sube("IST01", "Kadıköy", "İstanbul"));
        ankara = subeRepository.save(new Sube("ANK01", "Çankaya", "Ankara"));
        yoneticiTokeni = personelOlusturVeGirisYap("test.yonetici", null, true);
        istanbulTokeni = personelOlusturVeGirisYap("test.istanbul", istanbul, false);
        ankaraTokeni = personelOlusturVeGirisYap("test.ankara", ankara, false);
    }

    @AfterEach
    void testVerisiniSil() {
        kargoRepository.deleteAll();
        aracRepository.deleteAll();
        musteriRepository.deleteAll();
        personelRepository.deleteAll();
        subeRepository.deleteAll();
        islemLoguRepository.deleteAll();
        assertThat(List.of(kargoRepository.count(), aracRepository.count(), musteriRepository.count(),
                personelRepository.count(), subeRepository.count(), islemLoguRepository.count()))
                .containsOnly(0L);
    }

    @Test
    void kargoOlusturulmadanTeslimeKadarBastanSonaIzlenir() throws Exception {
        Long ankaraKamyonetiId = aracEkle("KAMYONET", "06 KMY 101", ankara);

        String kargo = cevap(istek(post("/api/kargolar"), istanbulTokeni,
                yeniKargoJson("HIZLI", "2.5", null, "05321112233", "05324445566"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.takipNo").value(matchesPattern(TAKIP_BICIMI)))
                .andExpect(jsonPath("$.durum").value("OLUSTURULDU"))
                .andExpect(jsonPath("$.cikisSubesi.kod").value("IST01"))
                .andExpect(jsonPath("$.ucret").value(142.5)));
        String takipNo = JsonPath.read(kargo, "$.takipNo");

        istekGonderici.perform(get("/api/takip/{no}", takipNo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.durum").value("OLUSTURULDU"))
                .andExpect(jsonPath("$.hareketler", hasSize(1)))
                .andExpect(jsonPath("$.gondericiMaskeli").value("Ali D."))
                .andExpect(jsonPath("$.aliciKonumu").value("Kadıköy / İstanbul"))
                .andExpect(content().string(not(containsString("05321112233"))))
                .andExpect(content().string(not(containsString("05324445566"))))
                .andExpect(content().string(not(containsString("Moda"))))
                .andExpect(content().string(not(containsString("test.istanbul"))));

        durumGuncelle(takipNo, istanbulTokeni, "SUBEDE_KABUL", null).andExpect(status().isOk());
        durumGuncelle(takipNo, istanbulTokeni, "TRANSFER_MERKEZINDE", null).andExpect(status().isOk());
        durumGuncelle(takipNo, istanbulTokeni, "VARIS_SUBESINDE", null)
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.hataKodu").value("YETKISIZ_ISLEM"));
        durumGuncelle(takipNo, ankaraTokeni, "VARIS_SUBESINDE", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mevcutSube.kod").value("ANK01"));
        durumGuncelle(takipNo, ankaraTokeni, "DAGITIMA_CIKTI", null)
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.hataKodu").value("IS_KURALI_IHLALI"));

        istek(post("/api/araclar/{id}/yuk", ankaraKamyonetiId), ankaraTokeni, "{\"takipNo\":\"" + takipNo + "\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.yuk", hasSize(1)));
        durumGuncelle(takipNo, ankaraTokeni, "DAGITIMA_CIKTI", null).andExpect(status().isOk());
        durumGuncelle(takipNo, ankaraTokeni, "TESLIM_EDILDI", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.arac").value(nullValue()))
                .andExpect(jsonPath("$.teslimZamani").isNotEmpty());
        durumGuncelle(takipNo, ankaraTokeni, "IADE_SURECINDE", "deneme")
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.hataKodu").value("GECERSIZ_DURUM_GECISI"));

        istek(get("/api/kargolar/{no}/hareketler", takipNo), istanbulTokeni, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)))
                .andExpect(jsonPath("$[5].yeniDurum").value("TESLIM_EDILDI"));
        istek(get("/api/islem-loglari").param("tur", "KARGO_DURUMU_DEGISTI"), yoneticiTokeni, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.toplamEleman").value(5));
        istek(get("/api/raporlar/ozet"), yoneticiTokeni, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.toplamKargo").value(1))
                .andExpect(jsonPath("$.teslimEdilen").value(1));
        istek(get("/api/raporlar/ozet"), istanbulTokeni, null).andExpect(status().isForbidden());
    }

    @Test
    void kirilabilirKargoMotosikleteYuklenemez() throws Exception {
        Long motosikletId = aracEkle("MOTOSIKLET", "34 MTR 101", istanbul);
        String takipNo = JsonPath.read(cevap(istek(post("/api/kargolar"), istanbulTokeni,
                yeniKargoJson("KIRILABILIR", "1", "750")).andExpect(status().isCreated())), "$.takipNo");
        durumGuncelle(takipNo, istanbulTokeni, "SUBEDE_KABUL", null).andExpect(status().isOk());

        istek(post("/api/araclar/{id}/yuk", motosikletId), istanbulTokeni, "{\"takipNo\":\"" + takipNo + "\"}")
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.hataKodu").value("ARAC_UYGUN_DEGIL"));
    }

    @Test
    void baskaSubeninAracinaYuklemeYapilamaz() throws Exception {
        Long ankaraAraci = aracEkle("KAMYONET", "06 KMY 102", ankara);
        String takipNo = JsonPath.read(cevap(istek(post("/api/kargolar"), istanbulTokeni,
                yeniKargoJson("STANDART", "3", null)).andExpect(status().isCreated())), "$.takipNo");

        istek(post("/api/araclar/{id}/yuk", ankaraAraci), istanbulTokeni, "{\"takipNo\":\"" + takipNo + "\"}")
                .andExpect(status().isForbidden());
    }

    @Test
    void olusturulanKargoIptalEdilebilirAmaKabuldenSonraEdilemez() throws Exception {
        String ilk = JsonPath.read(cevap(istek(post("/api/kargolar"), istanbulTokeni,
                yeniKargoJson("STANDART", "3", null)).andExpect(status().isCreated())), "$.takipNo");

        istek(post("/api/kargolar/{no}/iptal", ilk), istanbulTokeni, "{\"aciklama\":\"Müşteri vazgeçti\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.durum").value("IPTAL"));
        istek(post("/api/kargolar/{no}/iptal", ilk), istanbulTokeni, "{\"aciklama\":\"Tekrar\"}")
                .andExpect(status().is(422));
    }

    @Test
    void ayniTelefonlaIkinciGondericiEklenemez() throws Exception {
        istek(post("/api/musteriler/gondericiler"), istanbulTokeni, musteriJson("Ali", "Demir", "05321112233"))
                .andExpect(status().isCreated());

        istek(post("/api/musteriler/gondericiler"), istanbulTokeni, musteriJson("Veli", "Demir", "0532 111 22 33"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.hataKodu").value("ZATEN_VAR"));
    }

    @Test
    void gorevliBaskaSubeninKargosunuGoremez() throws Exception {
        Sube izmir = subeRepository.save(new Sube("IZM01", "Konak", "İzmir"));
        String izmirTokeni = personelOlusturVeGirisYap("test.izmir", izmir, false);
        String takipNo = JsonPath.read(cevap(istek(post("/api/kargolar"), istanbulTokeni,
                yeniKargoJson("STANDART", "3", null)).andExpect(status().isCreated())), "$.takipNo");

        istek(get("/api/kargolar/{no}", takipNo), izmirTokeni, null).andExpect(status().isForbidden());
        istek(get("/api/kargolar"), izmirTokeni, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.toplamEleman").value(0));
        istek(get("/api/kargolar"), yoneticiTokeni, null)
                .andExpect(jsonPath("$.toplamEleman").value(1));
    }

    @Test
    void takipNumarasiBicimiVeVarligiDenetlenir() throws Exception {
        istekGonderici.perform(get("/api/takip/{no}", "KRG' OR 1=1"))
                .andExpect(status().isBadRequest());
        istekGonderici.perform(get("/api/takip/{no}", "KRG23456789AB"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.hataKodu").value("KAYNAK_BULUNAMADI"));
    }

    @Test
    void girissizTakipSorgusuHizSiniriylaKorunur() throws Exception {
        for (int sira = 0; sira < 30; sira++) {
            istekGonderici.perform(get("/api/takip/{no}", "KRG23456789AB").with(istek -> {
                istek.setRemoteAddr("10.20.30.40");
                return istek;
            })).andExpect(status().isNotFound());
        }

        istekGonderici.perform(get("/api/takip/{no}", "KRG23456789AB").with(istek -> {
                    istek.setRemoteAddr("10.20.30.40");
                    return istek;
                }))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.hataKodu").value("COK_FAZLA_ISTEK"));
    }

    @Test
    void hizSiniriKodlanmisAdresleAsilamaz() throws Exception {
        for (int sira = 0; sira < 30; sira++) {
            istekGonderici.perform(get(URI.create("/api/t%61kip/KRG23456789AB")).with(istek -> {
                istek.setRemoteAddr("10.20.30.41");
                return istek;
            })).andExpect(status().isNotFound());
        }

        istekGonderici.perform(get(URI.create("/api/t%61kip/KRG23456789AB")).with(istek -> {
                    istek.setRemoteAddr("10.20.30.41");
                    return istek;
                }))
                .andExpect(status().isTooManyRequests());
    }

    @Test
    void basarisizGirisIslemLogunaKullaniciAdiOlmadanYazilir() throws Exception {
        istekGonderici.perform(post("/api/auth/giris").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kullaniciAdi\":\"olmayan.hesap\",\"sifre\":\"" + TestSifreleri.rastgele() + "\"}"))
                .andExpect(status().isUnauthorized());

        istek(get("/api/islem-loglari").param("tur", "GIRIS_BASARISIZ"), yoneticiTokeni, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.toplamEleman").value(1))
                .andExpect(content().string(not(containsString("olmayan.hesap"))));
    }

    private String personelOlusturVeGirisYap(String kullaniciAdi, Sube sube, boolean yonetici) throws Exception {
        String sifre = TestSifreleri.rastgele();
        String sifreOzeti = sifreKodlayici.encode(sifre);
        personelRepository.save(yonetici
                ? new Yonetici("Test", "Yönetici", null, kullaniciAdi, sifreOzeti, null)
                : new KargoGorevlisi("Test", "Görevli", null, kullaniciAdi, sifreOzeti, sube));
        String cevap = cevap(istekGonderici.perform(post("/api/auth/giris").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kullaniciAdi\":\"%s\",\"sifre\":\"%s\"}".formatted(kullaniciAdi, sifre)))
                .andExpect(status().isOk()));
        return JsonPath.read(cevap, "$.token");
    }

    private Long aracEkle(String tur, String plaka, Sube sube) throws Exception {
        String cevap = cevap(istek(post("/api/araclar"), yoneticiTokeni,
                "{\"tur\":\"%s\",\"plaka\":\"%s\",\"subeId\":%d}".formatted(tur, plaka, sube.id()))
                .andExpect(status().isCreated()));
        return ((Number) JsonPath.read(cevap, "$.id")).longValue();
    }

    private ResultActions durumGuncelle(String takipNo, String token, String durum, String aciklama) throws Exception {
        String govde = aciklama == null
                ? "{\"yeniDurum\":\"%s\"}".formatted(durum)
                : "{\"yeniDurum\":\"%s\",\"aciklama\":\"%s\"}".formatted(durum, aciklama);
        return istek(patch("/api/kargolar/{no}/durum", takipNo), token, govde);
    }

    private ResultActions istek(MockHttpServletRequestBuilder istek, String token, String govde) throws Exception {
        istek.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        if (govde != null) {
            istek.contentType(MediaType.APPLICATION_JSON).content(govde);
        }
        return istekGonderici.perform(istek);
    }

    private static String cevap(ResultActions sonuc) throws Exception {
        return sonuc.andReturn().getResponse().getContentAsString();
    }

    private String yeniKargoJson(String tur, String agirlik, String beyanDegeri) {
        return yeniKargoJson(tur, agirlik, beyanDegeri, rastgeleTelefon(), rastgeleTelefon());
    }

    private String yeniKargoJson(String tur, String agirlik, String beyanDegeri,
                                 String gondericiTelefonu, String aliciTelefonu) {
        return """
                {"tur":"%s",
                 "yeniGonderici":%s,
                 "yeniAlici":%s,
                 "varisSubeId":%d,
                 "agirlikKg":%s,
                 "boyut":{"enCm":10,"boyCm":10,"yukseklikCm":10},
                 "icerikAciklamasi":"Kitap"%s}
                """.formatted(tur,
                musteriJson("Ali", "Demir", gondericiTelefonu),
                musteriJson("Zeynep", "Şahin", aliciTelefonu),
                ankara.id(), agirlik,
                beyanDegeri == null ? "" : ",\"beyanDegeri\":" + beyanDegeri);
    }

    private static String musteriJson(String ad, String soyad, String telefon) {
        return """
                {"ad":"%s","soyad":"%s","telefon":"%s",
                 "adres":{"il":"İstanbul","ilce":"Kadıköy","acikAdres":"Moda Caddesi No 1"}}
                """.formatted(ad, soyad, telefon);
    }

    private static String rastgeleTelefon() {
        return "053" + String.format("%08d", (long) (Math.random() * 100_000_000L));
    }
}
