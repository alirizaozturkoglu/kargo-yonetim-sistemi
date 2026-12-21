import { useEffect, useState } from "react";

const ALAN = "w-full border border-slate-300 rounded-lg px-3 py-2 bg-white";

export default function DurumPenceresi({ kargo, araclar, cagir, kapat, degisti }) {
  const [secenekler, setSecenekler] = useState(null);
  const [secilen, setSecilen] = useState("");
  const [aciklama, setAciklama] = useState("");
  const [aracId, setAracId] = useState("");
  const [hata, setHata] = useState("");
  const [gonderiliyor, setGonderiliyor] = useState(false);

  useEffect(() => {
    let gecerli = true;
    cagir("GET", `/kargolar/${kargo.takipNo}/sonraki-durumlar`)
      .then((liste) => gecerli && setSecenekler(liste))
      .catch((err) => gecerli && setHata(err.message));
    return () => {
      gecerli = false;
    };
    // Pencere her kargo için yeniden açılır; seçenekler bir kez yüklenir.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [kargo.takipNo]);

  const yukluArac = araclar.find((a) => a.yuk.includes(kargo.takipNo));
  const uygunAraclar = araclar.filter((a) => a.subeId === kargo.subeId);
  const dagitimaCikabilir = secenekler?.some((s) => s.durum === "DAGITIMA_CIKTI");
  const aciklamaZorunlu = secenekler?.find((s) => s.durum === secilen)?.aciklamaZorunlu ?? false;

  async function calistir(islem) {
    setHata("");
    setGonderiliyor(true);
    try {
      await islem();
    } catch (err) {
      setHata(err.message);
    } finally {
      setGonderiliyor(false);
    }
  }

  const aracaYukle = () =>
    calistir(async () => {
      await cagir("POST", `/araclar/${aracId}/yuk`, { takipNo: kargo.takipNo });
      degisti(`${kargo.takipNo} araca yüklendi.`);
    });

  const durumuKaydet = (e) => {
    e.preventDefault();
    calistir(async () => {
      const yeni = await cagir("PATCH", `/kargolar/${kargo.takipNo}/durum`, {
        yeniDurum: secilen,
        aciklama: aciklama.trim() || null,
      });
      degisti(`${kargo.takipNo}: ${yeni.durumEtiketi}`);
      kapat();
    });
  };

  return (
    <div className="fixed inset-0 bg-slate-950/60 z-30 flex items-center justify-center p-4">
      <div
        role="dialog"
        aria-label="Kargo durumu"
        className="bg-white rounded-2xl shadow-xl w-full max-w-sm p-5 space-y-3 text-xs"
      >
        <h3 className="font-bold text-sm">{kargo.takipNo}</h3>
        <p>
          Şu anki durum: <b>{kargo.durumEtiketi}</b> ({kargo.sube})
        </p>
        {!secenekler && !hata && <p>Yükleniyor...</p>}

        {dagitimaCikabilir &&
          (yukluArac ? (
            <p className="text-emerald-700">
              Araçta: <b>{yukluArac.plaka}</b>
            </p>
          ) : (
            <div className="space-y-2 border border-slate-200 rounded-lg p-2.5">
              <p>Dağıtıma çıkmadan önce kargo bir araca yüklenmeli.</p>
              <div className="flex gap-2">
                <select
                  value={aracId}
                  onChange={(e) => setAracId(e.target.value)}
                  aria-label="Araç"
                  className={ALAN}
                >
                  <option value="">
                    {uygunAraclar.length ? "Araç seçin" : "Bu şubede araç yok"}
                  </option>
                  {uygunAraclar.map((a) => (
                    <option key={a.id} value={a.id}>
                      {a.plaka} ({a.tur}, boş: {a.kalanKapasite} kg)
                    </option>
                  ))}
                </select>
                <button
                  type="button"
                  onClick={aracaYukle}
                  disabled={!aracId || gonderiliyor}
                  className="bg-slate-900 disabled:opacity-50 text-white px-3 rounded-lg font-semibold cursor-pointer"
                >
                  Yükle
                </button>
              </div>
            </div>
          ))}

        <form onSubmit={durumuKaydet} className="space-y-2">
          <select
            value={secilen}
            onChange={(e) => setSecilen(e.target.value)}
            required
            aria-label="Yeni durum"
            className={ALAN}
          >
            <option value="" disabled>
              Yeni durum seçin
            </option>
            {(secenekler ?? []).map((s) => (
              <option key={s.durum} value={s.durum}>
                {s.etiket}
              </option>
            ))}
          </select>
          <input
            value={aciklama}
            onChange={(e) => setAciklama(e.target.value)}
            required={aciklamaZorunlu}
            maxLength={250}
            placeholder={aciklamaZorunlu ? "Açıklama (zorunlu)" : "Açıklama (isteğe bağlı)"}
            className={ALAN}
          />
          <p className="text-slate-500">
            Açıklama takip sayfasında herkese görünür, kişisel bilgi yazmayın.
          </p>
          {hata && <p className="text-rose-600 font-medium">{hata}</p>}
          <div className="flex justify-end gap-2">
            <button
              type="button"
              onClick={kapat}
              className="px-3 py-2 rounded-lg border border-slate-300 cursor-pointer"
            >
              Kapat
            </button>
            <button
              type="submit"
              disabled={gonderiliyor}
              className="bg-orange-500 disabled:opacity-50 text-white font-semibold px-4 py-2 rounded-lg cursor-pointer"
            >
              Kaydet
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
