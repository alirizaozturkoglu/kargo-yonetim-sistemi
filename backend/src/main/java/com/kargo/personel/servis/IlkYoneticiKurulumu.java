package com.kargo.personel.servis;

import com.kargo.guvenlik.GuvenlikOzellikleri;
import com.kargo.ortak.istisna.DogrulamaException;
import com.kargo.personel.model.Personel;
import com.kargo.personel.model.Yonetici;
import com.kargo.personel.repository.PersonelRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class IlkYoneticiKurulumu implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(IlkYoneticiKurulumu.class);

    private final PersonelRepository personelRepository;
    private final PasswordEncoder sifreKodlayici;
    private final GuvenlikOzellikleri.IlkYonetici ilkYonetici;

    public IlkYoneticiKurulumu(PersonelRepository personelRepository,
                               PasswordEncoder sifreKodlayici,
                               GuvenlikOzellikleri ozellikler) {
        this.personelRepository = personelRepository;
        this.sifreKodlayici = sifreKodlayici;
        this.ilkYonetici = ozellikler.ilkYonetici();
    }

    @Override
    @Transactional
    public void run(ApplicationArguments argumanlar) {
        if (personelRepository.yoneticiVarMi()) {
            if (ilkYonetici.tanimliMi()) {
                LOG.warn("Sistemde zaten yönetici var. KARGO_ILK_YONETICI_* ortam değişkenlerini kaldırın.");
            }
            return;
        }
        if (!ilkYonetici.tanimliMi()) {
            LOG.warn("Sistemde yönetici yok. KARGO_ILK_YONETICI_KULLANICI_ADI ve KARGO_ILK_YONETICI_SIFRE "
                    + "ortam değişkenlerini tanımlayıp uygulamayı yeniden başlatın.");
            return;
        }
        String kullaniciAdi;
        try {
            kullaniciAdi = Personel.kullaniciAdiDogrula(ilkYonetici.kullaniciAdi());
            SifreKurali.dogrula(ilkYonetici.sifre(), kullaniciAdi);
        } catch (DogrulamaException hata) {
            throw new IllegalStateException("İlk yönetici bilgileri geçersiz: " + hata.getMessage());
        }
        personelRepository.save(new Yonetici("Sistem", "Yöneticisi", null, kullaniciAdi,
                sifreKodlayici.encode(ilkYonetici.sifre()), null));
        LOG.info("İlk yönetici oluşturuldu: {}. KARGO_ILK_YONETICI_* ortam değişkenlerini şimdi kaldırın.", kullaniciAdi);
    }
}
