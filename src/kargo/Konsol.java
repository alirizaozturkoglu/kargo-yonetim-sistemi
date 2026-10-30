
package kargo;

import java.util.Scanner;

public class Konsol {
    private final Scanner scanner = new Scanner(System.in);
    private final KargoSorgulama sorgu;
    private final KargoYonetim yonetim;
    private final KargoGorevlisi gorevli;

    public Konsol(KargoSorgulama sorgu, KargoYonetim yonetim, KargoGorevlisi gorevli) {
        this.sorgu = sorgu;
        this.yonetim = yonetim;
        this.gorevli = gorevli;
    }

    public void baslat() {
        while (true) {
            System.out.println();
            System.out.println("1) Kargo sorgula");
            System.out.println("2) Görevli girişi");
            System.out.println("0) Çıkış");
            String secim = oku("Seçim: ");
            if (secim.equals("1")) {
                sorgula();
            } else if (secim.equals("2")) {
                girisYap();
            } else if (secim.equals("0")) {
                return;
            } else {
                System.out.println("Geçersiz seçim.");
            }
        }
    }

    private void sorgula() {
        KargoGoruntu k = sorgu.sorgula(oku("Takip no: "));
        if (k == null) {
            System.out.println("Kargo bulunamadı.");
            return;
        }
        System.out.println(k.getGonderici());
        System.out.println(k.getAlici() + " - " + k.getAlici().getAdres());
        System.out.println("Tür: " + k.getTur() + " | Ücret: " + k.ucretHesapla() + " TL");
        System.out.println("Durum: " + k.getDurum());
        for (HareketKaydi h : k.getHareketler()) {
            System.out.println("  " + h);
        }
    }

    private void girisYap() {
        if (!gorevli.girisYap(oku("Sicil no: "), oku("Şifre: "))) {
            System.out.println("Giriş başarısız.");
            return;
        }
        while (true) {
            System.out.println();
            System.out.println("--- Görevli menüsü ---");
            System.out.println("1) Kargo oluştur");
            System.out.println("2) Durum güncelle");
            System.out.println("0) Oturumu kapat");
            String secim = oku("Seçim: ");
            try {
                if (secim.equals("1")) {
                    kargoOlustur();
                } else if (secim.equals("2")) {
                    durumGuncelle();
                } else if (secim.equals("0")) {
                    return;
                }
            } catch (RuntimeException e) {
                System.out.println("Hata: " + e.getMessage());
            }
        }
    }

    private void kargoOlustur() {
        Gonderici g = new Gonderici(oku("Gönderici adı: "), oku("Gönderici telefon: "));
        Alici a = new Alici(oku("Alıcı adı: "), oku("Alıcı telefon: "), oku("Alıcı adresi: "));
        KargoTuru tur = oku("Tür (1=Standart, 2=Hızlı): ").equals("2") ? KargoTuru.HIZLI : KargoTuru.STANDART;
        double agirlik = Double.parseDouble(oku("Ağırlık (kg): ").replace(',', '.'));
        System.out.println("Takip no: " + yonetim.kargoOlustur(tur, g, a, agirlik));
    }

    private void durumGuncelle() {
        String no = oku("Takip no: ");
        KargoDurumu[] durumlar = KargoDurumu.values();
        for (int i = 0; i < durumlar.length; i++) {
            System.out.println((i + 1) + ") " + durumlar[i]);
        }
        int secim = Integer.parseInt(oku("Yeni durum: "));
        yonetim.durumGuncelle(no, durumlar[secim - 1], oku("Açıklama: "));
        System.out.println("Güncellendi.");
    }

    private String oku(String istem) {
        System.out.print(istem);
        return scanner.nextLine().trim();
    }

    
}