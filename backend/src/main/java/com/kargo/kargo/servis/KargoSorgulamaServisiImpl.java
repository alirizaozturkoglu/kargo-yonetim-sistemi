package com.kargo.kargo.servis;

import com.kargo.kargo.dto.TakipCevabi;
import com.kargo.kargo.repository.KargoRepository;
import com.kargo.ortak.istisna.KaynakBulunamadiException;
import com.kargo.ortak.zaman.IsGunu;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class KargoSorgulamaServisiImpl implements KargoSorgulamaServisi {

    private final KargoRepository kargoRepository;
    private final Clock saat;

    public KargoSorgulamaServisiImpl(KargoRepository kargoRepository, Clock saat) {
        this.kargoRepository = kargoRepository;
        this.saat = saat;
    }

    @Override
    @Transactional(readOnly = true)
    public TakipCevabi takipNoIleSorgula(String takipNo) {
        return kargoRepository.takipNoIleBul(takipNo)
                .map(kargo -> TakipCevabi.olustur(kargo, IsGunu.bugun(saat)))
                .orElseThrow(() -> new KaynakBulunamadiException("Kargo"));
    }
}
