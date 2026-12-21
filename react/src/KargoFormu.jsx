import { useState } from "react";

const ALAN = "border border-slate-300 rounded-lg px-2.5 py-2 w-full";

function MusteriAlani({ baslik, onek, tur, cagir, kayitli, setKayitli }) {
  const [hata, setHata] = useState("");

  async function telefonlaAra(e) {
    const telefon = e.target.value.trim();
    if (!telefon || kayitli) return;
    try {
      const sonuc = await cagir(
        "GET",
        `/musteriler?tur=${tur}&telefon=${encodeURIComponent(telefon)}`,
      );
      setKayitli(sonuc.icerik[0] ?? null);
    } catch (err) {
      setHata(err.message);
    }
  }

  return (
    <fieldset className="space-y-2 border border-slate-200 rounded-lg p-2.5">
      <legend className="px-1 font-semibold">{baslik}</legend>
      <input
        name={`${onek}Telefon`}
        type="tel"
        placeholder="Telefon (05xx xxx xx xx)"
        required
        onBlur={telefonlaAra}
        onChange={() => {
          setKayitli(null);
          setHata("");
        }}
        className={ALAN}
      />
      {hata && <p className="text-rose-600">{hata}</p>}
      {kayitli ? (
        <p className="text-emerald-700">
          Kayıtlı müşteri kullanılacak:{" "}
          <b>
            {kayitli.ad} {kayitli.soyad}
          </b>
          , {kayitli.adres.acikAdres}, {kayitli.adres.ilce}/{kayitli.adres.il}
        </p>
      ) : (
        <>
          <div className="grid grid-cols-2 gap-2">
            <input
              name={`${onek}Ad`}
              placeholder="Ad"
              required
              minLength={2}
              maxLength={50}
              className={ALAN}
            />
            <input
              name={`${onek}Soyad`}
              placeholder="Soyad"
              required
              minLength={2}
              maxLength={50}
              className={ALAN}
            />
            <input
              name={`${onek}Il`}
              placeholder="İl"
              required
              minLength={2}
              maxLength={50}
              className={ALAN}
            />
            <input
              name={`${onek}Ilce`}
              placeholder="İlçe"
              required
              minLength={2}
              maxLength={50}
              className={ALAN}
            />
          </div>
          <input
            name={`${onek}Adres`}
            placeholder="Açık adres (en az 10 karakter)"
            required
            minLength={10}
            maxLength={250}
            className={ALAN}
          />
        </>
      )}
    </fieldset>
  );
}

const yeniMusteri = (form, onek) => ({
  ad: form.get(`${onek}Ad`).trim(),
  soyad: form.get(`${onek}Soyad`).trim(),
  telefon: form.get(`${onek}Telefon`).trim(),
  adres: {
    il: form.get(`${onek}Il`).trim(),
    ilce: form.get(`${onek}Ilce`).trim(),
    acikAdres: form.get(`${onek}Adres`).trim(),
  },
});

export default function KargoFormu({ subeler, cikisSubesiSecilir, cagir, olusturuldu }) {
  const [tur, setTur] = useState("STANDART");
  const [gonderici, setGonderici] = useState(null);
  const [alici, setAlici] = useState(null);
  const [hata, setHata] = useState("");
  const [gonderiliyor, setGonderiliyor] = useState(false);

  const aktifSubeler = subeler.filter((s) => s.aktif);

  async function gonder(e) {
    e.preventDefault();
    const formElemani = e.currentTarget;
    const form = new FormData(formElemani);
    const istek = {
      tur,
      varisSubeId: Number(form.get("varisSubeId")),
      agirlikKg: Number(form.get("agirlikKg")),
      boyut: {
        enCm: Number(form.get("enCm")),
        boyCm: Number(form.get("boyCm")),
        yukseklikCm: Number(form.get("yukseklikCm")),
      },
      ...(cikisSubesiSecilir && { cikisSubeId: Number(form.get("cikisSubeId")) }),
      ...(tur === "KIRILABILIR" && { beyanDegeri: Number(form.get("beyanDegeri")) }),
      ...(gonderici
        ? { gondericiId: gonderici.id }
        : { yeniGonderici: yeniMusteri(form, "gonderici") }),
      ...(alici ? { aliciId: alici.id } : { yeniAlici: yeniMusteri(form, "alici") }),
    };
    setHata("");
    setGonderiliyor(true);
    try {
      const kargo = await cagir("POST", "/kargolar", istek);
      formElemani.reset();
      setTur("STANDART");
      setGonderici(null);
      setAlici(null);
      olusturuldu(kargo);
    } catch (err) {
      setHata(err.message);
    } finally {
      setGonderiliyor(false);
    }
  }

  const subeSecenekleri = aktifSubeler.map((s) => (
    <option key={s.id} value={s.id}>
      {s.ad} ({s.sehir})
    </option>
  ));

  return (
    <form onSubmit={gonder} className="space-y-2 text-xs">
      <MusteriAlani
        baslik="Gönderici"
        onek="gonderici"
        tur="GONDERICI"
        cagir={cagir}
        kayitli={gonderici}
        setKayitli={setGonderici}
      />
      <MusteriAlani
        baslik="Alıcı"
        onek="alici"
        tur="ALICI"
        cagir={cagir}
        kayitli={alici}
        setKayitli={setAlici}
      />
      <div className="grid grid-cols-2 gap-2">
        {cikisSubesiSecilir && (
          <select
            name="cikisSubeId"
            required
            defaultValue=""
            aria-label="Çıkış şubesi"
            className={`${ALAN} bg-white`}
          >
            <option value="" disabled>
              Çıkış şubesi
            </option>
            {subeSecenekleri}
          </select>
        )}
        <select
          name="varisSubeId"
          required
          defaultValue=""
          aria-label="Varış şubesi"
          className={`${ALAN} bg-white`}
        >
          <option value="" disabled>
            Varış şubesi
          </option>
          {subeSecenekleri}
        </select>
        <select
          value={tur}
          onChange={(e) => setTur(e.target.value)}
          aria-label="Kargo türü"
          className={`${ALAN} bg-white`}
        >
          <option value="STANDART">Standart Kargo</option>
          <option value="HIZLI">Hızlı Kargo (en fazla 30 kg)</option>
          <option value="KIRILABILIR">Kırılabilir Kargo</option>
        </select>
        <input
          name="agirlikKg"
          type="number"
          min="0.01"
          max="1000"
          step="0.01"
          placeholder="Ağırlık (kg)"
          required
          className={ALAN}
        />
        {tur === "KIRILABILIR" && (
          <input
            name="beyanDegeri"
            type="number"
            min="0.01"
            max="1000000"
            step="0.01"
            placeholder="Beyan değeri (TL)"
            required
            className={ALAN}
          />
        )}
      </div>
      <div className="grid grid-cols-3 gap-2">
        <input
          name="enCm"
          type="number"
          min="1"
          max="300"
          placeholder="En (cm)"
          required
          className={ALAN}
        />
        <input
          name="boyCm"
          type="number"
          min="1"
          max="300"
          placeholder="Boy (cm)"
          required
          className={ALAN}
        />
        <input
          name="yukseklikCm"
          type="number"
          min="1"
          max="300"
          placeholder="Yükseklik (cm)"
          required
          className={ALAN}
        />
      </div>
      {aktifSubeler.length === 0 && (
        <p className="text-amber-700">Önce "Şube &amp; Araç Yönetimi" sekmesinden şube ekleyin.</p>
      )}
      {hata && <p className="text-rose-600 font-medium">{hata}</p>}
      <button
        type="submit"
        disabled={gonderiliyor}
        className="w-full bg-orange-500 hover:bg-orange-600 disabled:opacity-50 text-white font-semibold rounded-lg py-2 cursor-pointer"
      >
        Kargo Oluştur &amp; Ücret Hesapla
      </button>
    </form>
  );
}
