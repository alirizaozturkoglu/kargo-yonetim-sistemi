export const VARSAYILAN_API_ADRESI = import.meta.env.VITE_API_URL || "http://localhost:8080/api";

export class ApiHatasi extends Error {
  constructor(mesaj, durum) {
    super(mesaj);
    this.durum = durum;
  }
}

export async function istekGonder(apiAdresi, token, metot, yol, govde) {
  const basliklar = {};
  if (govde) basliklar["Content-Type"] = "application/json";
  if (token) basliklar.Authorization = `Bearer ${token}`;

  let cevap;
  try {
    cevap = await fetch(`${apiAdresi.trim().replace(/\/+$/, "")}${yol}`, {
      method: metot,
      headers: basliklar,
      body: govde ? JSON.stringify(govde) : undefined,
    });
  } catch {
    throw new ApiHatasi("Sunucuya ulaşılamadı. Backend çalışıyor mu?", 0);
  }
  const veri = await cevap.json().catch(() => null);
  if (!cevap.ok) throw new ApiHatasi(hataMesaji(veri, cevap.status), cevap.status);
  return veri;
}

function hataMesaji(veri, durum) {
  const alanlar = (veri?.alanHatalari ?? []).map((hata) => hata.mesaj);
  if (alanlar.length > 0) return alanlar.join(" ");
  return veri?.detail || `Sunucu hatası (HTTP ${durum})`;
}

export const subeyiCevir = (s) => ({ id: s.id, kod: s.kod, ad: s.ad, sehir: s.il, aktif: s.aktif });

export const araciCevir = (a) => ({
  id: a.id,
  plaka: a.plaka,
  tur: a.turEtiketi,
  kapasite: a.kapasiteKg,
  kalanKapasite: a.kalanKapasiteKg,
  durum: a.durumEtiketi,
  subeId: a.sube.id,
  sube: a.sube.ad,
  yuk: a.yuk.map((y) => y.takipNo),
});

export const kargoyuCevir = (k) => ({
  takipNo: k.takipNo,
  gonderici: k.gondericiAdi,
  alici: k.aliciAdi,
  tur: k.tur,
  olcu: `${k.agirlikKg} kg`,
  sube: k.mevcutSube.ad,
  subeId: k.mevcutSube.id,
  varisSubesi: k.varisSubesi.ad,
  ucret: k.ucret,
  durum: k.durum,
  durumEtiketi: k.durumEtiketi,
});

export const takibiCevir = (t) => ({
  takipNo: t.takipNo,
  gonderici: t.gondericiMaskeli,
  alici: t.aliciMaskeli,
  sube: t.mevcutSube,
  durumEtiketi: t.durumEtiketi,
  tahminiTeslim: t.tahminiTeslimTarihi,
});

export const loguCevir = (l) => ({
  id: l.id,
  zaman: new Date(l.zaman).toLocaleString("tr-TR"),
  actor: l.yapanKullaniciAdi || "-",
  islem: l.islemTuru,
  detay: [l.hedef, l.ayrinti].filter(Boolean).join(" | "),
});
