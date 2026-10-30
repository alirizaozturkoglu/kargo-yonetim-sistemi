package com.kargo.kargo.servis;

import com.kargo.guvenlik.OturumdakiPersonel;
import com.kargo.kargo.dto.DurumGuncelleIstegi;
import com.kargo.kargo.dto.HareketCevabi;
import com.kargo.kargo.dto.IptalIstegi;
import com.kargo.kargo.dto.KargoAyrintiCevabi;
import com.kargo.kargo.dto.KargoOlusturIstegi;
import com.kargo.kargo.dto.KargoOzetCevabi;
import com.kargo.kargo.dto.SecenekCevaplari.DurumSecenegi;
import com.kargo.kargo.model.Kargo;
import com.kargo.kargo.repository.KargoSpesifikasyonlari.KargoFiltresi;
import com.kargo.ortak.web.SayfaCevabi;

import java.util.List;

public interface KargoServisi {

    KargoAyrintiCevabi olustur(KargoOlusturIstegi istek, OturumdakiPersonel oturum);

    KargoAyrintiCevabi getir(String takipNo, OturumdakiPersonel oturum);

    SayfaCevabi<KargoOzetCevabi> listele(KargoFiltresi filtre, int sayfa, int boyut, OturumdakiPersonel oturum);

    List<HareketCevabi> hareketler(String takipNo, OturumdakiPersonel oturum);

    List<DurumSecenegi> sonrakiDurumlar(String takipNo, OturumdakiPersonel oturum);

    KargoAyrintiCevabi durumGuncelle(String takipNo, DurumGuncelleIstegi istek, OturumdakiPersonel oturum);

    KargoAyrintiCevabi iptalEt(String takipNo, IptalIstegi istek, OturumdakiPersonel oturum);

    Kargo islemYapilabilirKargoyuGetir(String takipNo, OturumdakiPersonel oturum);
}
