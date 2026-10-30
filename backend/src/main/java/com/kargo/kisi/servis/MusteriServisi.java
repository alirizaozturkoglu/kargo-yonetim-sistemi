package com.kargo.kisi.servis;

import com.kargo.kisi.dto.MusteriCevabi;
import com.kargo.kisi.dto.MusteriIstegi;
import com.kargo.kisi.model.Alici;
import com.kargo.kisi.model.Gonderici;
import com.kargo.kisi.model.MusteriTuru;
import com.kargo.ortak.web.SayfaCevabi;

public interface MusteriServisi {

    MusteriCevabi ekle(MusteriTuru tur, MusteriIstegi istek, String islemYapan);

    MusteriCevabi guncelle(Long id, MusteriIstegi istek, String islemYapan);

    MusteriCevabi getir(Long id);

    SayfaCevabi<MusteriCevabi> listele(MusteriTuru tur, String telefon, String arama, int sayfa, int boyut);

    Gonderici gondericiGetir(Long id);

    Alici aliciGetir(Long id);

    Gonderici yeniGonderici(MusteriIstegi istek, String islemYapan);

    Alici yeniAlici(MusteriIstegi istek, String islemYapan);
}
