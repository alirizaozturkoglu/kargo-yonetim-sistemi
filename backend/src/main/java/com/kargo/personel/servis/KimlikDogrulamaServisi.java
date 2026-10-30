package com.kargo.personel.servis;

import com.kargo.guvenlik.OturumDogrulayici;
import com.kargo.personel.dto.GirisCevabi;
import com.kargo.personel.dto.GirisIstegi;
import com.kargo.personel.dto.PersonelCevabi;
import com.kargo.personel.dto.SifreDegistirIstegi;

public interface KimlikDogrulamaServisi extends OturumDogrulayici {

    GirisCevabi girisYap(GirisIstegi istek);

    PersonelCevabi benKimim(Long personelId);

    GirisCevabi sifreDegistir(Long personelId, SifreDegistirIstegi istek);
}
