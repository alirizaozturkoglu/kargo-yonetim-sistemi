package com.kargo.sube.servis;

import com.kargo.sube.dto.SubeCevabi;
import com.kargo.sube.dto.SubeEkleIstegi;
import com.kargo.sube.dto.SubeGuncelleIstegi;
import com.kargo.sube.model.Sube;

import java.util.List;

public interface SubeServisi {

    SubeCevabi ekle(SubeEkleIstegi istek, String islemYapan);

    SubeCevabi guncelle(Long id, SubeGuncelleIstegi istek, String islemYapan);

    SubeCevabi aktiflikDegistir(Long id, boolean aktif, String islemYapan);

    List<SubeCevabi> listele();

    SubeCevabi getir(Long id);

    Sube aktifSubeyiGetir(Long id);
}
