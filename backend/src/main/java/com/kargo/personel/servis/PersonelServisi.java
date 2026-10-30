package com.kargo.personel.servis;

import com.kargo.guvenlik.OturumdakiPersonel;
import com.kargo.ortak.web.SayfaCevabi;
import com.kargo.personel.dto.PersonelCevabi;
import com.kargo.personel.dto.PersonelEkleIstegi;
import com.kargo.personel.dto.PersonelGuncelleIstegi;
import com.kargo.personel.dto.SifreSifirlaIstegi;
import com.kargo.personel.model.KargoGorevlisi;
import com.kargo.personel.model.Personel;
import com.kargo.personel.model.Rol;

public interface PersonelServisi {

    PersonelCevabi ekle(PersonelEkleIstegi istek, OturumdakiPersonel islemYapan);

    SayfaCevabi<PersonelCevabi> listele(Rol rol, Long subeId, Boolean aktif, String arama, int sayfa, int boyut);

    PersonelCevabi getir(Long id);

    PersonelCevabi guncelle(Long id, PersonelGuncelleIstegi istek, OturumdakiPersonel islemYapan);

    PersonelCevabi aktiflikDegistir(Long id, boolean aktif, OturumdakiPersonel islemYapan);

    void sifreSifirla(Long id, SifreSifirlaIstegi istek, OturumdakiPersonel islemYapan);

    PersonelCevabi kilidiAc(Long id, OturumdakiPersonel islemYapan);

    Personel aktifPersoneliGetir(Long id);

    KargoGorevlisi aktifGorevliyiGetir(Long id);
}
