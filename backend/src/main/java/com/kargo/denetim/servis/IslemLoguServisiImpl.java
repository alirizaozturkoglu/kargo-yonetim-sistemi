package com.kargo.denetim.servis;

import com.kargo.denetim.IslemOlayi;
import com.kargo.denetim.dto.IslemLoguCevabi;
import com.kargo.denetim.model.IslemLogu;
import com.kargo.denetim.model.IslemTuru;
import com.kargo.denetim.repository.IslemLoguRepository;
import com.kargo.ortak.istisna.DogrulamaException;
import com.kargo.ortak.web.SayfaCevabi;
import com.kargo.ortak.zaman.IsGunu;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;

@Service
public class IslemLoguServisiImpl implements IslemLoguServisi {

    private final IslemLoguRepository islemLoguRepository;
    private final Clock saat;

    public IslemLoguServisiImpl(IslemLoguRepository islemLoguRepository, Clock saat) {
        this.islemLoguRepository = islemLoguRepository;
        this.saat = saat;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void kaydet(IslemOlayi olay) {
        islemLoguRepository.save(new IslemLogu(Instant.now(saat), olay.tur(), olay.yapanKullaniciAdi(),
                olay.hedef(), olay.ayrinti()));
    }

    @Override
    @Transactional(readOnly = true)
    public SayfaCevabi<IslemLoguCevabi> listele(IslemTuru tur, String kullaniciAdi, LocalDate baslangic,
                                                LocalDate bitis, int sayfa, int boyut) {
        if (baslangic != null && bitis != null && bitis.isBefore(baslangic)) {
            throw new DogrulamaException("Bitiş tarihi başlangıç tarihinden önce olamaz.");
        }
        return SayfaCevabi.olustur(islemLoguRepository.filtrele(
                        tur,
                        kullaniciAdi == null || kullaniciAdi.isBlank() ? null : kullaniciAdi.strip(),
                        baslangic == null ? null : baslangic.atStartOfDay(IsGunu.TURKIYE).toInstant(),
                        bitis == null ? null : bitis.plusDays(1).atStartOfDay(IsGunu.TURKIYE).toInstant(),
                        PageRequest.of(sayfa, boyut, Sort.by(Sort.Direction.DESC, "zaman", "id"))),
                IslemLoguCevabi::olustur);
    }
}
