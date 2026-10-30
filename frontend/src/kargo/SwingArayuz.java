package kargo;
 
import javax.swing.*;
import java.awt.*;
 

public class SwingArayuz extends JFrame {
    private final KargoSorgulama sorgu;
    private final KargoYonetim yonetim;
    private final KargoGorevlisi gorevli;
 
 
    private final JTextField sorguNo = new JTextField(16);
    private final JTextArea sonuc = new JTextArea(14, 44);
 

    private final CardLayout kartlar = new CardLayout();
    private final JPanel gorevliKok = new JPanel(kartlar);
    private final JTextField sicilAlani = new JTextField(10);
    private final JPasswordField sifreAlani = new JPasswordField(10);
 

    private final JTextField gondericiAd = new JTextField(12);
    private final JTextField gondericiTel = new JTextField(12);
    private final JTextField aliciAd = new JTextField(12);
    private final JTextField aliciTel = new JTextField(12);
    private final JTextField aliciAdres = new JTextField(12);
    private final JComboBox<KargoTuru> turKutusu = new JComboBox<KargoTuru>(KargoTuru.values());
    private final JTextField agirlikAlani = new JTextField(6);
 

    private final JTextField takipNoAlani = new JTextField(12);
    private final JComboBox<KargoDurumu> durumKutusu = new JComboBox<KargoDurumu>(KargoDurumu.values());
    private final JTextField aciklamaAlani = new JTextField(16);
 
    public SwingArayuz(KargoSorgulama sorgu, KargoYonetim yonetim, KargoGorevlisi gorevli) {
        this.sorgu = sorgu;
        this.yonetim = yonetim;
        this.gorevli = gorevli;
 
        setTitle("Kargo Takip ve Yönetim Sistemi");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
 
        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.addTab("Takip sorgula", sorguPaneli());
        sekmeler.addTab("Kargo görevlisi", gorevliPaneli());
        add(sekmeler);
 
        pack();
        setLocationRelativeTo(null);
    }
 

    private JPanel sorguPaneli() {
        JPanel ust = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton sorgulaBtn = new JButton("Sorgula");
        sorgulaBtn.addActionListener(e -> sorgula());
        ust.add(new JLabel("Takip no:"));
        ust.add(sorguNo);
        ust.add(sorgulaBtn);
 
        sonuc.setEditable(false);
        sonuc.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
 
        JPanel ana = new JPanel(new BorderLayout(0, 8));
        ana.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        ana.add(ust, BorderLayout.NORTH);
        ana.add(new JScrollPane(sonuc), BorderLayout.CENTER);
        return ana;
    }
 
    private void sorgula() {
        KargoGoruntu k = sorgu.sorgula(sorguNo.getText().trim());
        if (k == null) {
            sonuc.setText("Bu takip numarasıyla kargo bulunamadı.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Takip no : ").append(k.getTakipNo()).append("\n");
        sb.append("Tür      : ").append(k.getTur()).append("\n");
        sb.append(k.getGonderici()).append("\n");
        sb.append(k.getAlici()).append(" - ").append(k.getAlici().getAdres()).append("\n");
        sb.append(String.format("Ağırlık  : %.1f kg%n", k.getAgirlik()));
        sb.append(String.format("Ücret    : %.2f TL%n", k.ucretHesapla()));
        sb.append("Durum    : ").append(k.getDurum()).append("\n\n");
        sb.append("--- Hareket geçmişi ---\n");
        for (HareketKaydi h : k.getHareketler()) {
            sb.append(h).append("\n");
        }
        sonuc.setText(sb.toString());
        sonuc.setCaretPosition(0);
    }
 

    private JPanel gorevliPaneli() {
        gorevliKok.add(girisKarti(), "giris");
        gorevliKok.add(islemKarti(), "islem");
        return gorevliKok;
    }
 
    private JPanel girisKarti() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 16));
        JButton girisBtn = new JButton("Giriş yap");
        girisBtn.addActionListener(e -> girisYap());
        p.add(new JLabel("Sicil no:"));
        p.add(sicilAlani);
        p.add(new JLabel("Şifre:"));
        p.add(sifreAlani);
        p.add(girisBtn);
        return p;
    }
 
    private void girisYap() {
        String sifre = new String(sifreAlani.getPassword());
        if (gorevli.girisYap(sicilAlani.getText().trim(), sifre)) {
            sifreAlani.setText("");
            kartlar.show(gorevliKok, "islem");
        } else {
            JOptionPane.showMessageDialog(this, "Sicil no veya şifre hatalı.");
        }
    }
 
    private JPanel islemKarti() {
        JPanel ana = new JPanel();
        ana.setLayout(new BoxLayout(ana, BoxLayout.Y_AXIS));
        ana.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
 
        // Yeni kargo
        JPanel form = new JPanel(new GridLayout(0, 4, 8, 6));
        form.add(new JLabel("Gönderici adı:")); form.add(gondericiAd);
        form.add(new JLabel("Gönderici tel:")); form.add(gondericiTel);
        form.add(new JLabel("Alıcı adı:")); form.add(aliciAd);
        form.add(new JLabel("Alıcı tel:")); form.add(aliciTel);
        form.add(new JLabel("Alıcı adresi:")); form.add(aliciAdres);
        form.add(new JLabel("Ağırlık (kg):")); form.add(agirlikAlani);
        form.add(new JLabel("Tür:")); form.add(turKutusu);
        JButton olusturBtn = new JButton("Kargo oluştur");
        olusturBtn.addActionListener(e -> kargoOlustur());
        form.add(new JLabel()); 
 
        JPanel yeni = new JPanel(new BorderLayout(0, 6));
        yeni.setBorder(BorderFactory.createTitledBorder("Yeni kargo"));
        yeni.add(form, BorderLayout.CENTER);
        JPanel altYeni = new JPanel(new FlowLayout(FlowLayout.LEFT));
        altYeni.add(olusturBtn);
        yeni.add(altYeni, BorderLayout.SOUTH);
 
        // Durum güncelle
        JPanel guncelle = new JPanel(new FlowLayout(FlowLayout.LEFT));
        guncelle.setBorder(BorderFactory.createTitledBorder("Durum güncelle"));
        JButton guncelleBtn = new JButton("Güncelle");
        guncelleBtn.addActionListener(e -> durumGuncelle());
        guncelle.add(new JLabel("Takip no:")); guncelle.add(takipNoAlani);
        guncelle.add(new JLabel("Yeni durum:")); guncelle.add(durumKutusu);
        guncelle.add(new JLabel("Açıklama:")); guncelle.add(aciklamaAlani);
        guncelle.add(guncelleBtn);
 
        JButton cikisBtn = new JButton("Oturumu kapat");
        cikisBtn.addActionListener(e -> kartlar.show(gorevliKok, "giris"));
        JPanel cikis = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cikis.add(cikisBtn);
 
        ana.add(yeni);
        ana.add(guncelle);
        ana.add(cikis);
        return ana;
    }
 
    private void kargoOlustur() {
        calistir(() -> {
            Gonderici g = new Gonderici(gondericiAd.getText().trim(), gondericiTel.getText().trim());
            Alici a = new Alici(aliciAd.getText().trim(), aliciTel.getText().trim(), aliciAdres.getText().trim());
            double agirlik;
            try {
                agirlik = Double.parseDouble(agirlikAlani.getText().trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Ağırlık geçerli bir sayı olmalı.");
            }
            String no = yonetim.kargoOlustur((KargoTuru) turKutusu.getSelectedItem(), g, a, agirlik);
            takipNoAlani.setText(no);
            JOptionPane.showMessageDialog(this, "Kargo oluşturuldu. Takip no: " + no);
        });
    }
 
    private void durumGuncelle() {
        calistir(() -> {
            yonetim.durumGuncelle(takipNoAlani.getText().trim(),
                    (KargoDurumu) durumKutusu.getSelectedItem(), aciklamaAlani.getText().trim());
            JOptionPane.showMessageDialog(this, "Durum güncellendi.");
        });
    }
 

    private void calistir(Runnable islem) {
        try {
            islem.run();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }
}