# Kargo Takip ve Yönetim Sistemi — Backend

Spring Boot 4 (Java 21) ile yazılmış REST API. Frontend (React) ayrı geliştirilir ve bu API'yi kullanır.

## İçindekiler
1. [Çalıştırma](#1-çalıştırma)
2. [Roller](#2-roller)
3. [Frontend için API özeti](#3-frontend-için-api-özeti)
4. [Kargo durumları](#4-kargo-durumları)
5. [Hata cevapları](#5-hata-cevapları)
6. [Güvenlik](#6-güvenlik)
7. [Proje yapısı ve nesneye yönelik tasarım](#7-proje-yapısı-ve-nesneye-yönelik-tasarım)
8. [Testler](#8-testler)

---

## 1. Çalıştırma

Gereken: **JDK 21**. Maven kurmaya gerek yok, proje `mvnw` ile gelir. Veritabanı (H2) dosya olarak `backend/data/` altında otomatik oluşur.

```powershell
cd kargo-yonetim-sistemi/backend
.\mvnw spring-boot:run
```

Mac/Linux:

```bash
cd kargo-yonetim-sistemi/backend
./mvnw spring-boot:run
```

| Adres | Ne |
|---|---|
| `http://localhost:8080/api` | API |
| `http://localhost:8080/swagger-ui.html` | Swagger UI: bütün uç noktalar, örnek istekler, "Authorize" ile token girerek deneme |
| `http://localhost:8080/v3/api-docs` | OpenAPI JSON (frontend için tip üretmekte kullanılabilir) |

### İlk yönetici

Kodda hiçbir hazır kullanıcı ya da şifre **yoktur**. Veritabanında yönetici yoksa ilk açılışta ortam değişkenleriyle bir kez oluşturulur:

```powershell
$env:KARGO_ILK_YONETICI_KULLANICI_ADI="<kullanici-adi>"
$env:KARGO_ILK_YONETICI_SIFRE="<guclu-bir-sifre>"
.\mvnw spring-boot:run
```

Mac/Linux:

```bash
export KARGO_ILK_YONETICI_KULLANICI_ADI="<kullanici-adi>"
export KARGO_ILK_YONETICI_SIFRE="<guclu-bir-sifre>"
./mvnw spring-boot:run
```

IntelliJ'de bu değerler *Run Configuration → Environment variables* alanına yazılır. Yönetici oluştuktan sonra bu iki değişkeni **silin**. Diğer personeli yönetici, API üzerinden ekler.

### Ortam değişkenleri

| Değişken | Zorunlu | Açıklama |
|---|:-:|---|
| `KARGO_ILK_YONETICI_KULLANICI_ADI`, `KARGO_ILK_YONETICI_SIFRE` | Sadece ilk açılışta | İlk yönetici hesabı |
| `KARGO_JWT_GIZLI_ANAHTAR` | Hayır | En az 32 baytlık Base64 anahtar. Tanımlı değilse her açılışta geçici anahtar üretilir ve yeniden başlatınca oturumlar kapanır |
| `KARGO_CORS_ADRESLERI` | Hayır | Frontend adresleri, virgülle. Varsayılan `http://localhost:5173,http://localhost:3000` |
| `KARGO_SUNUCU_ADRESI` | Hayır | Varsayılan `127.0.0.1`: sunucu sadece bu bilgisayardan erişilebilir |
| `KARGO_SUNUCU_PORTU` | Hayır | Varsayılan `8080` |

Şifre, anahtar ya da `.env` dosyası **repoya eklenmez**. `data/` ve `logs/` klasörleri `.gitignore`'dadır.

### React arayüzü

Backend çalışırken ayrı bir terminalde (Node.js 22 veya üstü):

```bash
cd kargo-yonetim-sistemi/react
npm install
npm run dev
```

Arayüz `http://localhost:5173` adresinde açılır ve `http://localhost:8080/api` adresindeki backend'e bağlanır. Başka bir adres için `VITE_API_URL` ortam değişkeni kullanılır. "Mod: Demo" düğmesi, backend olmadan örnek veriyle gösterim içindir.

### Docker Compose İle Başlatmak
> [!WARNING]
> Compose şeması tamamen geliştirme içindir. İçindeki `admin` şifresi ve JWT anahtarı herkese açıktır, PRODDA KULLANILMAMALIDIR!
```
docker compose watch
```
Sadece bunu çalıştırarak Docker compose yapabilirsiniz.

### Sunum için GitHub Codespaces

GitHub'da **Code → Codespaces → Create codespace on main** ile açılan terminalde:

```bash
bash sunum.sh
```

Betik rastgele bir yönetici şifresi ve JWT anahtarı üretir, `.env` dosyasına yazar (git'e girmez), uygulamayı başlatır ve giriş bilgilerini gösterir. Arayüz **Ports** sekmesindeki `5173` adresinden açılır.

---

## 2. Roller

| Rol | Giriş | Yapabildikleri |
|---|---|---|
| Gönderici / Alıcı | Yok | Sadece takip numarasıyla kargo durumu ve hareket geçmişi (`/api/takip/{takipNo}`). Kişisel bilgiler maskelenir |
| Kargo Görevlisi | Kullanıcı adı + şifre | Gönderici/alıcı ekleme, kargo oluşturma, kendi şubesindeki kargoların durumunu güncelleme, kendi şubesinin araçlarına yükleme/indirme |
| Yönetici | Kullanıcı adı + şifre | Görevlinin her şeyi (bütün şubelerde) + personel, şube ve araç yönetimi, raporlar, işlem logları |

---

## 3. Frontend için API özeti

Ayrıntılar ve örnek gövdeler Swagger UI'da. Tarih/zaman alanları ISO-8601 biçimindedir (`2026-10-30T14:05:00Z`, tarih: `2026-10-30`).

### Giriş akışı
1. `POST /api/auth/giris` → `{ kullaniciAdi, sifre }` → `{ token, tip: "Bearer", gecerlilikSaniye, personel }`
2. Sonraki isteklerde başlık: `Authorization: Bearer <token>`
3. `401` gelirse token geçersizdir (süresi doldu, şifre değişti ya da hesap pasifleştirildi). Kullanıcı giriş ekranına yönlendirilir.
4. Çıkış: token istemcide silinir.
5. `GET /api/auth/ben` → giriş yapan personel ve `yetkiler` listesi. Menüler bu listeye göre gösterilir.
6. `PUT /api/auth/sifre` → `{ mevcutSifre, yeniSifre }` → yeni token döner, eskisi geçersiz olur.

### Uç noktalar

| Metot | Yol | Kim | Açıklama |
|---|---|---|---|
| GET | `/api/takip/{takipNo}` | Herkes | Girişsiz kargo sorgusu (maskeli). IP başına dakikada 30 istek |
| GET | `/api/subeler` | Personel | Şube listesi (seçim kutuları için) |
| GET | `/api/subeler/{id}` | Personel | Şube ayrıntısı |
| POST / PUT / PATCH | `/api/subeler`, `/{id}`, `/{id}/aktiflik` | Yönetici | Şube ekle / güncelle / aktiflik |
| POST | `/api/musteriler/gondericiler`, `/api/musteriler/alicilar` | Personel | Gönderici / alıcı ekle |
| GET | `/api/musteriler?tur=&telefon=&arama=` | Personel | Müşteri ara |
| GET / PUT | `/api/musteriler/{id}` | Personel | Ayrıntı / güncelle |
| POST | `/api/kargolar` | Personel | Kargo oluştur. Gönderici ve alıcı için ya `gondericiId`/`aliciId` ya da `yeniGonderici`/`yeniAlici` gönderilir |
| GET | `/api/kargolar?durum=&tur=&subeId=&musteriId=&baslangic=&bitis=&takipNo=&gecikmis=` | Personel | Filtreli liste. Görevli sadece kendi şubesiyle ilgili kargoları görür |
| GET | `/api/kargolar/turler`, `/api/kargolar/durumlar` | Personel | Seçim listeleri |
| GET | `/api/kargolar/{takipNo}` | Personel | Maskesiz ayrıntı + hareketler |
| GET | `/api/kargolar/{takipNo}/hareketler` | Personel | Hareket geçmişi (işlemi yapan dahil) |
| GET | `/api/kargolar/{takipNo}/sonraki-durumlar` | Personel | Bu kargo için seçilebilecek durumlar. **Durum listesini frontend'de kodlamayın, buradan alın** |
| PATCH | `/api/kargolar/{takipNo}/durum` | Personel | `{ yeniDurum, aciklama }` |
| POST | `/api/kargolar/{takipNo}/iptal` | Personel | `{ aciklama }`. Sadece "Oluşturuldu" durumunda |
| GET | `/api/araclar?subeId=&durum=&tur=` | Personel | Araçlar, doluluk ve yük listesi |
| GET | `/api/araclar/{id}` | Personel | Araç ayrıntısı. Görevli sadece kendi şubesinin aracını görür |
| POST | `/api/araclar` | Yönetici | `{ tur, plaka, subeId }` |
| PUT | `/api/araclar/{id}/gorevli` | Yönetici | `{ gorevliId }` (boş = atamayı kaldır) |
| PATCH | `/api/araclar/{id}/durum` | Yönetici | `{ durum: MUSAIT / YOLDA / BAKIMDA }` |
| POST | `/api/araclar/{id}/yuk` | Personel | `{ takipNo }` → kargoyu araca yükle |
| DELETE | `/api/araclar/{id}/yuk/{takipNo}` | Personel | Kargoyu araçtan indir |
| POST / GET / PUT | `/api/personeller`, `/{id}` | Yönetici | Personel ekle / listele / güncelle |
| PATCH | `/api/personeller/{id}/aktiflik` | Yönetici | `{ aktif }` |
| POST | `/api/personeller/{id}/sifre-sifirla`, `/{id}/kilidi-ac` | Yönetici | Şifre sıfırla / kilitli hesabı aç |
| GET | `/api/raporlar/ozet`, `/durumlar`, `/subeler`, `/ciro`, `/gecikenler` | Yönetici | Raporlar |
| GET | `/api/islem-loglari?tur=&kullaniciAdi=&baslangic=&bitis=` | Yönetici | Kim, ne zaman, ne yaptı |

Listeler `?sayfa=0&boyut=20` ile sayfalanır ve şu biçimde döner: `{ icerik, sayfa, boyut, toplamEleman, toplamSayfa }`.

---

## 4. Kargo durumları

```
OLUSTURULDU ─► SUBEDE_KABUL ─► TRANSFER_MERKEZINDE ─► VARIS_SUBESINDE ─► DAGITIMA_CIKTI ─► TESLIM_EDILDI
     │               └──────── (aynı şehir) ─────────────►┘                      │
     ▼                                                                    TESLIM_EDILEMEDI ─► DAGITIMA_CIKTI
   IPTAL                                                                          └─► IADE_SURECINDE ─► IADE_EDILDI
```

- `TESLIM_EDILDI`, `IADE_EDILDI` ve `IPTAL` son durumlardır, sonrasında değişiklik yapılamaz.
- `DAGITIMA_CIKTI` için kargo önce bir araca yüklenmelidir. Teslimde kargo araçtan otomatik iner.
- `TESLIM_EDILEMEDI`, `IADE_SURECINDE` ve `IPTAL` için açıklama zorunludur.
- `VARIS_SUBESINDE` durumuna varış şubesinin görevlisi geçirir. Diğer adımları kargonun bulunduğu şubenin görevlisi yapar.
- Her durum değişikliği bir **hareket kaydı** oluşturur. Kayıtlar `logs/hareketler.log` dosyasına ve işlem loguna da yazılır.

**Ücret:** Faturalanan ağırlık = max(gerçek kg, desi), desi = en × boy × yükseklik / 3000.

| Tür | Ücret | Teslim |
|---|---|---|
| Standart | 50 TL + kg × 10 TL | 3 iş günü |
| Hızlı (en fazla 30 kg) | standart × 1,5 + 30 TL | 1 iş günü |
| Kırılabilir (beyan değeri zorunlu, motosikletle taşınmaz) | standart + beyan değeri × %2 | 3 iş günü |

Tarifeler `application.properties` içindeki `kargo.ucret.*` ayarlarındadır.

---

## 5. Hata cevapları

Bütün hatalar aynı biçimde (RFC 9457) döner:

```json
{
  "status": 422,
  "title": "Unprocessable Content",
  "detail": "'Teslim edildi' durumundaki kargonun durumu değiştirilemez.",
  "hataKodu": "GECERSIZ_DURUM_GECISI",
  "zaman": "2026-10-30T14:05:00Z",
  "alanHatalari": [ { "alan": "telefon", "mesaj": "Geçerli bir telefon numarası girin." } ]
}
```

`detail` kullanıcıya gösterilebilir. `alanHatalari` sadece doğrulama hatalarında gelir; mesajlar ilgili form alanının altına yazılabilir.

| hataKodu | HTTP | Anlamı |
|---|---|---|
| `DOGRULAMA_HATASI` | 400 | Form alanlarında hata |
| `GECERSIZ_ISTEK` | 400 | Bozuk JSON, yanlış parametre |
| `KIMLIK_DOGRULAMA_GEREKLI` | 401 | Token yok ya da geçersiz |
| `GIRIS_HATALI` | 401 | Kullanıcı adı/şifre hatalı ya da hesap kilitli |
| `ERISIM_REDDEDILDI` | 403 | Rolün bu işleme yetkisi yok |
| `YETKISIZ_ISLEM` | 403 | Başka şubenin kaydı |
| `KAYNAK_BULUNAMADI` | 404 | Kayıt yok |
| `ZATEN_VAR` | 409 | Kullanıcı adı, plaka, şube kodu ya da telefon zaten kayıtlı |
| `ESZAMANLI_GUNCELLEME` | 409 | Kayıt başka biri tarafından değiştirildi; sayfa yenilenmeli |
| `VERI_CAKISMASI` | 409 | Kayıt mevcut verilerle çakışıyor |
| `IS_KURALI_IHLALI` | 422 | İş kuralı (ör. araca yüklenmeden dağıtım) |
| `GECERSIZ_DURUM_GECISI` | 422 | İzin verilmeyen durum geçişi |
| `KAPASITE_ASILDI` | 422 | Aracın kapasitesi yetersiz |
| `ARAC_UYGUN_DEGIL` | 422 | Araç bu kargoyu taşıyamaz ya da bakımda |
| `COK_FAZLA_ISTEK` | 429 | Dakikalık istek sınırı aşıldı |
| `BEKLENMEYEN_HATA` | 500 | Sunucu hatası (ayrıntı sadece sunucu logunda) |

---

## 6. Güvenlik

- **Kodda hazır hesap yok.** İlk yönetici sadece ortam değişkeniyle oluşturulur, kayıt (sign-up) uç noktası yoktur. Tek istisna, geliştirme amaçlı `compose.yml` dosyasındaki `admin` hesabıdır.
- Şifreler BCrypt ile saklanır. En az 10 karakter, harf ve rakam içermeli, kullanıcı adını içermemeli.
- 5 hatalı girişte hesap 15 dakika kilitlenir. Giriş ucu IP başına dakikada 20 istekle sınırlıdır. Hata mesajı, kullanıcı adının var olup olmadığını belli etmez.
- JWT 8 saat geçerlidir. Şifre değişince, personel pasifleştirilince ya da şubesi değişince eski token'lar anında geçersiz olur.
- Girişsiz takip sorgusunda ad soyadın sadece baş harfi, adresin sadece il/ilçesi gösterilir, telefon hiç gösterilmez. Takip numaraları tahmin edilemeyecek şekilde rastgele üretilir.
- CORS sadece izin verilen adreslere açıktır. Sunucu varsayılan olarak sadece `127.0.0.1`'i dinler.
- Hata cevaplarında iç ayrıntı (stack trace, sınıf adı) yoktur. Loglara şifre ya da token yazılmaz, kullanıcı girdisi loga yazılmadan önce temizlenir.

---

## 7. Proje yapısı ve nesneye yönelik tasarım

| Klasör | İçerik |
|---|---|
| `backend/` | Spring Boot REST API |
| `react/` | React + Vite web arayüzü |
| `frontend/` | Java konsol ve Swing uygulaması (API'den bağımsız çalışır) |

Backend paketleri:

```
backend/src/main/java/com/kargo/
├── ortak/      TemelEntity, değer nesneleri (Telefon, Boyut), istisnalar, hata yakalayıcı, iş günü
├── guvenlik/   JWT, güvenlik zinciri, CORS, istek hız sınırı
├── sube/       Şube
├── kisi/       Kisi (soyut) → Musteri (soyut) → Gonderici, Alici
├── personel/   Personel (soyut) → KargoGorevlisi, Yonetici; giriş ve personel yönetimi
├── kargo/      Kargo (soyut) → StandartKargo, HizliKargo, KirilabilirKargo; KargoDurumu, HareketKaydi
├── arac/       Arac (soyut) → Motosiklet, Kamyonet, Kamyon
├── rapor/      Raporlar
└── denetim/    İşlem logu, hareket log dosyası (olay dinleyicileri)
```

Her paket `model / repository / servis / dto / web` katmanlarına ayrılır. Controller sadece servis **arayüzünü** bilir, başka paketlerin repository'lerine doğrudan erişilmez.

| İlke | Projedeki örnekler |
|---|---|
| Kapsülleme | Entity'lerde toplu setter yok. Kargonun durumu sadece `durumDegistir(...)` ile değişir ve bu metot her seferinde hareket kaydı üretir. Listeler dışarıya salt-okunur kopya olarak verilir. Şifre hash'i dışarı verilmez, sadece `sifreEslesiyorMu(...)` vardır |
| Kalıtım | `TemelEntity`, `Kisi → Musteri / Personel`, `Kargo`, `Arac` ve istisna hiyerarşileri |
| Çok biçimlilik | `ucretHesapla()` ve `teslimSuresiGun()` kargo türüne göre, `tasiyabilirMi()` araç türüne göre, `yetkiler()` ve `tumSubelereErisebilir()` personel türüne göre değişir |
| Soyutlama | Soyut sınıflar (`Kisi`, `Kargo`, `Arac`, `Personel`), arayüzler (`Ucretlendirilebilir`, `TakipNumarasiUretici`, bütün `…Servisi` arayüzleri) |
| Hareketler nesnelerle | `HareketKaydi` (değiştirilemez), `KargoDurumu` (geçiş kuralları olan enum), `KargoDurumuDegistiOlayi` |
| Tasarım desenleri | Fabrika (`KargoFabrikasi`), Strateji (`TakipNumarasiUretici`, `UcretTarifesi`), Gözlemci (olay dinleyicileri), Durum makinesi (`KargoDurumu`), Değer nesnesi (`Telefon`, `Adres`, `Boyut`) |

---

## 8. Testler

```powershell
cd kargo-yonetim-sistemi/backend
.\mvnw verify
```

Mac/Linux:

```bash
cd kargo-yonetim-sistemi/backend
./mvnw verify
```

- Testler bellek içi ayrı bir veritabanında çalışır ve `backend/data/` klasörüne dokunmaz.
- Test kullanıcıları her testte rastgele şifreyle oluşturulur ve test bitince silinir.
- Kapsam:
  - Alan kuralları: durum geçişleri, ücretler, araç kapasitesi, hesap kilitleme.
  - Güvenlik: yetkiler, token geçersizleştirme, CORS, güvenlik başlıkları.
  - Uçtan uca kargo akışı: oluşturmadan teslime kadar.
