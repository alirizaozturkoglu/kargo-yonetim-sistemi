# UML Diyagramları

Kargo Yönetim Sistemi backend'inin (`backend/src/main/java/com/kargo`) UML diyagramları. Okunabilirlik için getter metotları ve kurucular gösterilmemiştir.

## 1. Sınıf diyagramı: alan modeli

```mermaid
classDiagram
    direction TB

    class TemelEntity {
        <<abstract>>
        -Long id
        -Instant olusturulmaZamani
        -Instant guncellenmeZamani
        -long surum
    }

    class Kisi {
        <<abstract>>
        -String ad
        -String soyad
        -Telefon telefon
        +kisiTuru()* String
        +tamAd() String
    }
    class Musteri {
        <<abstract>>
        -Adres adres
        -String eposta
        +tur()* MusteriTuru
        +bilgileriGuncelle(ad, soyad, telefon, adres, eposta) void
        +maskeliAd() String
    }
    class Gonderici {
        +tur() MusteriTuru
    }
    class Alici {
        +tur() MusteriTuru
    }
    class Personel {
        <<abstract>>
        -String kullaniciAdi
        -String sifreOzeti
        -boolean aktif
        -Sube sube
        -int basarisizGirisSayisi
        -Instant kilitBitisZamani
        -int tokenSurumu
        +rol()* Rol
        +yetkiler()* Set~Yetki~
        +tumSubelereErisebilir()* boolean
        #subeDogrula(Sube sube)* Sube
        +yetkisiVarMi(Yetki yetki) boolean
        +sifreyiDegistir(String yeniSifreOzeti) void
        +kilitliMi(Instant simdi) boolean
    }
    class KargoGorevlisi {
        +rol() Rol
        +yetkiler() Set~Yetki~
        +tumSubelereErisebilir() boolean
    }
    class Yonetici {
        +rol() Rol
        +yetkiler() Set~Yetki~
        +tumSubelereErisebilir() boolean
    }
    class Telefon {
        <<value object>>
        -String numara
        +olustur(String hamNumara)$ Telefon
        +maskeli() String
    }
    class Adres {
        <<value object>>
        -String il
        -String ilce
        -String acikAdres
        -String postaKodu
        +konum() String
    }

    class Sube {
        -String kod
        -String ad
        -String il
        -boolean aktif
        +bilgileriGuncelle(ad, il) void
        +aktiflikDegistir(boolean aktif) void
        +ayniIldeMi(Sube diger) boolean
    }

    class Ucretlendirilebilir {
        <<interface>>
        +ucretHesapla(UcretTarifesi tarife)* BigDecimal
    }
    class Kargo {
        <<abstract>>
        -String takipNo
        -Gonderici gonderici
        -Alici alici
        -Sube cikisSubesi
        -Sube varisSubesi
        -Sube mevcutSube
        -BigDecimal agirlikKg
        -Boyut boyut
        -String icerikAciklamasi
        -KargoDurumu durum
        -BigDecimal ucret
        -LocalDate tahminiTeslimTarihi
        -Instant teslimZamani
        -Arac arac
        -List~HareketKaydi~ hareketler
        +tur()* KargoTuru
        +teslimSuresiGun()* int
        +motosikletleTasinabilirMi() boolean
        +faturalanacakAgirlik() BigDecimal
        +durumDegistir(yeniDurum, aciklama, islemYapan, zaman) HareketKaydi
        +gecikmisMi(LocalDate bugun) boolean
        +ayniSehirIciMi() boolean
    }
    class StandartKargo {
        +ucretHesapla(UcretTarifesi tarife) BigDecimal
        +teslimSuresiGun() int
    }
    class HizliKargo {
        +ucretHesapla(UcretTarifesi tarife) BigDecimal
        +teslimSuresiGun() int
    }
    class KirilabilirKargo {
        -BigDecimal beyanDegeri
        +ucretHesapla(UcretTarifesi tarife) BigDecimal
        +teslimSuresiGun() int
        +motosikletleTasinabilirMi() boolean
    }
    class HareketKaydi {
        -Long id
        -Kargo kargo
        -KargoDurumu oncekiDurum
        -KargoDurumu yeniDurum
        -Sube sube
        -Long islemYapanId
        -String islemYapanAdi
        -String aciklama
        -Instant zaman
    }
    class Boyut {
        <<value object>>
        -int enCm
        -int boyCm
        -int yukseklikCm
        +desi() BigDecimal
    }
    class UcretTarifesi {
        <<record>>
        -BigDecimal taban
        -BigDecimal kgUcreti
        -BigDecimal ekspresUcreti
        -BigDecimal hizliCarpan
        -BigDecimal sigortaOrani
    }

    class Arac {
        <<abstract>>
        -String plaka
        -Sube sube
        -AracDurumu durum
        -KargoGorevlisi atananGorevli
        -List~Kargo~ yuk
        +tur()* AracTuru
        +kapasiteKg()* BigDecimal
        +tasiyabilirMi(Kargo kargo)* boolean
        +mevcutYukKg() BigDecimal
        +kalanKapasiteKg() BigDecimal
        +dolulukYuzdesi() int
        +yukle(Kargo kargo) void
        +indir(Kargo kargo) void
        +durumDegistir(AracDurumu yeniDurum) void
        +gorevliyeAta(KargoGorevlisi gorevli) void
    }
    class Motosiklet {
        +kapasiteKg() BigDecimal
        +tasiyabilirMi(Kargo kargo) boolean
    }
    class Kamyonet {
        +kapasiteKg() BigDecimal
        +tasiyabilirMi(Kargo kargo) boolean
    }
    class Kamyon {
        +kapasiteKg() BigDecimal
        +tasiyabilirMi(Kargo kargo) boolean
    }

    class KargoDurumu {
        <<enumeration>>
        OLUSTURULDU
        SUBEDE_KABUL
        TRANSFER_MERKEZINDE
        VARIS_SUBESINDE
        DAGITIMA_CIKTI
        TESLIM_EDILDI
        TESLIM_EDILEMEDI
        IADE_SURECINDE
        IADE_EDILDI
        IPTAL
        +sonrakiler() Set~KargoDurumu~
        +gecebilirMi(KargoDurumu hedef) boolean
        +sonDurumMu() boolean
    }
    class KargoTuru {
        <<enumeration>>
        STANDART
        HIZLI
        KIRILABILIR
    }
    class AracDurumu {
        <<enumeration>>
        MUSAIT
        YOLDA
        BAKIMDA
    }
    class AracTuru {
        <<enumeration>>
        MOTOSIKLET
        KAMYONET
        KAMYON
    }
    class MusteriTuru {
        <<enumeration>>
        GONDERICI
        ALICI
    }
    class Rol {
        <<enumeration>>
        GOREVLI
        YONETICI
    }
    class Yetki {
        <<enumeration>>
        MUSTERI_YONET
        KARGO_OLUSTUR
        KARGO_DURUM_GUNCELLE
        KARGO_IPTAL
        ARAC_YUKLE
        ARAC_YONET
        SUBE_YONET
        PERSONEL_YONET
        RAPOR_GORUNTULE
        LOG_GORUNTULE
        TUM_SUBELER
    }

    TemelEntity <|-- Kisi
    TemelEntity <|-- Sube
    TemelEntity <|-- Kargo
    TemelEntity <|-- Arac
    Kisi <|-- Musteri
    Kisi <|-- Personel
    Musteri <|-- Gonderici
    Musteri <|-- Alici
    Personel <|-- KargoGorevlisi
    Personel <|-- Yonetici
    Ucretlendirilebilir <|.. Kargo
    Kargo <|-- StandartKargo
    Kargo <|-- HizliKargo
    Kargo <|-- KirilabilirKargo
    Arac <|-- Motosiklet
    Arac <|-- Kamyonet
    Arac <|-- Kamyon

    Kisi *-- "0..1" Telefon
    Musteri *-- "1" Adres
    Kargo *-- "1" Boyut
    Kargo "1" *-- "1..*" HareketKaydi : hareketler
    Kargo "*" --> "1" Gonderici : gonderici
    Kargo "*" --> "1" Alici : alici
    Kargo "*" --> "1" Sube : cikis, varis, mevcut
    Arac "0..1" o-- "*" Kargo : yuk
    Arac "*" --> "1" Sube : sube
    Arac "*" --> "0..1" KargoGorevlisi : atananGorevli
    Personel "*" --> "0..1" Sube : sube
    HareketKaydi "*" --> "0..1" Sube : sube

    Kargo --> KargoDurumu
    HareketKaydi --> KargoDurumu
    Arac --> AracDurumu
    Kargo ..> KargoTuru
    Arac ..> AracTuru
    Musteri ..> MusteriTuru
    Personel ..> Rol
    Personel ..> Yetki
    Ucretlendirilebilir ..> UcretTarifesi
```

> `KargoGorevlisi` için şube zorunludur, `Yonetici` için isteğe bağlıdır.

## 2. Sınıf diyagramı: katmanlar ve servisler

Controller sınıfları servis arayüzlerine, servis gerçekleştirimleri de repository'lere ve diğer servislerin arayüzlerine bağlıdır.

```mermaid
classDiagram
    direction LR

    class KargoServisi {
        <<interface>>
    }
    class KargoSorgulamaServisi {
        <<interface>>
    }
    class KargoIstatistikServisi {
        <<interface>>
    }
    class AracServisi {
        <<interface>>
    }
    class MusteriServisi {
        <<interface>>
    }
    class PersonelServisi {
        <<interface>>
    }
    class KimlikDogrulamaServisi {
        <<interface>>
    }
    class OturumDogrulayici {
        <<interface>>
    }
    class SubeServisi {
        <<interface>>
    }
    class RaporServisi {
        <<interface>>
    }
    class IslemLoguServisi {
        <<interface>>
    }
    class TakipNumarasiUretici {
        <<interface>>
        +uret() String
    }
    class KargoRepository {
        <<interface>>
    }
    class AracRepository {
        <<interface>>
    }
    class MusteriRepository {
        <<interface>>
    }
    class PersonelRepository {
        <<interface>>
    }
    class SubeRepository {
        <<interface>>
    }
    class IslemLoguRepository {
        <<interface>>
    }
    class KargoFabrikasi {
        +olustur(tur, bilgiler, beyanDegeri) Kargo
    }

    KargoController --> KargoServisi
    TakipController --> KargoSorgulamaServisi
    AracController --> AracServisi
    MusteriController --> MusteriServisi
    PersonelController --> PersonelServisi
    AuthController --> KimlikDogrulamaServisi
    SubeController --> SubeServisi
    RaporController --> RaporServisi
    RaporController --> KargoServisi
    IslemLoguController --> IslemLoguServisi
    IslemLogDinleyicisi --> IslemLoguServisi
    JwtFiltresi --> OturumDogrulayici
    JwtFiltresi --> JwtServisi

    KargoServisi <|.. KargoServisiImpl
    KargoSorgulamaServisi <|.. KargoSorgulamaServisiImpl
    KargoIstatistikServisi <|.. KargoIstatistikServisiImpl
    AracServisi <|.. AracServisiImpl
    MusteriServisi <|.. MusteriServisiImpl
    PersonelServisi <|.. PersonelServisiImpl
    OturumDogrulayici <|-- KimlikDogrulamaServisi
    KimlikDogrulamaServisi <|.. KimlikDogrulamaServisiImpl
    SubeServisi <|.. SubeServisiImpl
    RaporServisi <|.. RaporServisiImpl
    IslemLoguServisi <|.. IslemLoguServisiImpl
    TakipNumarasiUretici <|.. RastgeleTakipNumarasiUretici

    KargoServisiImpl --> KargoRepository
    KargoServisiImpl --> KargoFabrikasi
    KargoServisiImpl --> TakipNumarasiUretici
    KargoServisiImpl --> KargoErisimDenetcisi
    KargoServisiImpl --> MusteriServisi
    KargoServisiImpl --> SubeServisi
    KargoServisiImpl --> PersonelServisi
    KargoSorgulamaServisiImpl --> KargoRepository
    KargoIstatistikServisiImpl --> KargoRepository
    AracServisiImpl --> AracRepository
    AracServisiImpl --> SubeServisi
    AracServisiImpl --> PersonelServisi
    AracServisiImpl --> KargoServisi
    AracServisiImpl --> KargoErisimDenetcisi
    MusteriServisiImpl --> MusteriRepository
    PersonelServisiImpl --> PersonelRepository
    PersonelServisiImpl --> SubeServisi
    KimlikDogrulamaServisiImpl --> PersonelRepository
    KimlikDogrulamaServisiImpl --> JwtServisi
    SubeServisiImpl --> SubeRepository
    RaporServisiImpl --> KargoIstatistikServisi
    RaporServisiImpl --> SubeServisi
    IslemLoguServisiImpl --> IslemLoguRepository
```

## 3. Durum diyagramı: kargo yaşam döngüsü

Geçişler `KargoDurumu.sonrakiler()` ve `Kargo.durumDegistir()` kurallarına göredir.

```mermaid
stateDiagram-v2
    [*] --> OLUSTURULDU
    OLUSTURULDU --> SUBEDE_KABUL
    OLUSTURULDU --> IPTAL : açıklama zorunlu
    SUBEDE_KABUL --> TRANSFER_MERKEZINDE
    SUBEDE_KABUL --> VARIS_SUBESINDE : şubeler aynı ildeyse
    TRANSFER_MERKEZINDE --> VARIS_SUBESINDE
    VARIS_SUBESINDE --> DAGITIMA_CIKTI : araca yüklüyse
    DAGITIMA_CIKTI --> TESLIM_EDILDI
    DAGITIMA_CIKTI --> TESLIM_EDILEMEDI : açıklama zorunlu
    TESLIM_EDILEMEDI --> DAGITIMA_CIKTI : araca yüklüyse
    TESLIM_EDILEMEDI --> IADE_SURECINDE : açıklama zorunlu
    IADE_SURECINDE --> IADE_EDILDI
    TESLIM_EDILDI --> [*]
    IADE_EDILDI --> [*]
    IPTAL --> [*]
```
