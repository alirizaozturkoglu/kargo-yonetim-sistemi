package com.kargo.personel.dto;

import com.kargo.personel.model.Personel;
import com.kargo.personel.model.Rol;
import com.kargo.personel.model.Yetki;
import com.kargo.sube.dto.SubeOzeti;

import java.time.Instant;
import java.util.Set;
import java.util.TreeSet;

public record PersonelCevabi(
        Long id,
        String kullaniciAdi,
        String ad,
        String soyad,
        String telefon,
        Rol rol,
        String rolEtiketi,
        SubeOzeti sube,
        boolean aktif,
        boolean kilitli,
        Set<Yetki> yetkiler,
        Instant olusturulmaZamani
) {

    public static PersonelCevabi olustur(Personel personel, Instant simdi) {
        return new PersonelCevabi(
                personel.id(),
                personel.kullaniciAdi(),
                personel.ad(),
                personel.soyad(),
                personel.telefon() == null ? null : personel.telefon().numara(),
                personel.rol(),
                personel.rol().etiket(),
                SubeOzeti.olustur(personel.sube()),
                personel.aktifMi(),
                personel.kilitliMi(simdi),
                new TreeSet<>(personel.yetkiler()),
                personel.olusturulmaZamani());
    }
}
