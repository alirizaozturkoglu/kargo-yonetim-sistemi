import { useState, useRef, useEffect } from "react";
import DurumPenceresi from "./DurumPenceresi.jsx";
import KargoFormu from "./KargoFormu.jsx";
import {
  ApiHatasi,
  VARSAYILAN_API_ADRESI,
  araciCevir,
  istekGonder,
  kargoyuCevir,
  loguCevir,
  subeyiCevir,
  takibiCevir,
} from "./api.js";

import { IS_DEVELOPMENT } from "./config/env";

const BASLANGIC_SUBELER = [
  { id: "SB-01", ad: "Malatya Merkez", sehir: "Malatya" },
  { id: "SB-02", ad: "Kadıköy Aktarma", sehir: "İstanbul" },
  { id: "SB-03", ad: "Çankaya Şube", sehir: "Ankara" },
];
const BASLANGIC_ARACLAR = [
  { plaka: "44 UNI 001", tur: "KAMYON", kapasite: 12000, durum: "YOLDA" },
  { plaka: "34 UNI 001", tur: "KAMYONET", kapasite: 2500, durum: "MUSAIT" },
  { plaka: "06 UNI 001", tur: "MOTOSIKLET", kapasite: 80, durum: "DAGITIMDA" },
];
const BASLANGIC_KARGOLAR = [
  {
    takipNo: "KRG-1001",
    gonderici: "Kaan Yılmaz",
    alici: "Zeynep Fidancı",
    tur: "HIZLI",
    desi: 3,
    sube: "Malatya Merkez",
    ucret: 135,
    durum: "DAGITIMDA",
  },
  {
    takipNo: "KRG-1002",
    gonderici: "Anadolu A.Ş.",
    alici: "MLT Kayısı Ltd.",
    tur: "KIRILABILIR",
    desi: 8,
    sube: "Kadıköy Aktarma",
    ucret: 260,
    durum: "SUBEDE",
  },
  {
    takipNo: "KRG-1003",
    gonderici: "Mehmet Demirci",
    alici: "Ayşe Toprak",
    tur: "STANDART",
    desi: 2,
    sube: "Çankaya Şube",
    ucret: 85,
    durum: "TESLIM_EDILDI",
  },
];
const BASLANGIC_DENETIM = [
  { zaman: "10:15:04", actor: "sistem", islem: "SISTEM_BASLATILDI", detay: "Kargo servisi aktif" },
];

const DURUM_AKISI = ["OLUSTURULDU", "SUBEDE", "DAGITIMDA", "TESLIM_EDILDI"];
const DEMO_DURUMLAR = [
  { durum: "OLUSTURULDU", etiket: "Oluşturuldu" },
  { durum: "SUBEDE", etiket: "Şubede" },
  { durum: "DAGITIMDA", etiket: "Dağıtımda" },
  { durum: "TESLIM_EDILDI", etiket: "Teslim Edildi" },
  { durum: "IPTAL", etiket: "İptal" },
];
const SON_DURUMLAR = ["TESLIM_EDILDI", "IADE_EDILDI", "IPTAL"];
const SAYFA_BOYUTU = 20;
const BOS_SAYILAR = { toplam: 0, dagitimda: 0, teslim: 0 };
const SEKMELER = [
  { id: "kargo", etiket: "Kargo Listesi & Durum Yönetimi" },
  { id: "filo", etiket: "Şube & Araç Yönetimi" },
  { id: "denetim", etiket: "Denetim Logları" },
];

const saatiAl = () => new Date().toTimeString().split(" ")[0];

export default function MalatyaKargo() {
  const [liveMode, setLiveMode] = useState(true);
  const [apiUrl, setApiUrl] = useState(VARSAYILAN_API_ADRESI);
  const [jwtToken, setJwtToken] = useState(null);
  const [currentUser, setCurrentUser] = useState(null);
  const [yetkiler, setYetkiler] = useState([]);

  const [branches, setBranches] = useState([]);
  const [vehicles, setVehicles] = useState([]);
  const [cargos, setCargos] = useState([]);
  const [audits, setAudits] = useState([]);

  const [loginOpen, setLoginOpen] = useState(false);
  const [loginError, setLoginError] = useState("");
  const [activeTab, setActiveTab] = useState("kargo");

  const [trackResult, setTrackResult] = useState(null);
  const [search, setSearch] = useState("");
  const [statusFilter, setStatusFilter] = useState("ALL");

  const [durumlar, setDurumlar] = useState([]);
  const [sayilar, setSayilar] = useState(BOS_SAYILAR);
  const [sayfa, setSayfa] = useState(0);
  const [toplamSayfa, setToplamSayfa] = useState(0);
  const [yenileme, setYenileme] = useState(0);
  const [secilenKargo, setSecilenKargo] = useState(null);
  const [bildirim, setBildirim] = useState(null);

  const [logs, setLogs] = useState([]);
  const [consoleOpen, setConsoleOpen] = useState(true);
  const consoleRef = useRef(null);

  const auth = Boolean(jwtToken && currentUser);
  const yetkiliMi = (yetki) => !liveMode || yetkiler.includes(yetki);
  const sekmeler = SEKMELER.filter((s) => s.id !== "denetim" || yetkiliMi("LOG_GORUNTULE"));

  const gunlukYaz = (msg) => setLogs((prev) => [...prev, `[${saatiAl()}] ${msg}`]);

  useEffect(() => {
    gunlukYaz("Sistem Misafir modunda başlatıldı. Yalnızca kargo takip sorgulaması açıktır.");
  }, []);

  useEffect(() => {
    if (consoleRef.current) consoleRef.current.scrollTop = consoleRef.current.scrollHeight;
  }, [logs]);

  const gunluguTemizle = () => setLogs([`[${saatiAl()}] Konsol temizlendi.`]);

  const verileriAyarla = (demo) => {
    setBranches(demo ? BASLANGIC_SUBELER : []);
    setVehicles(demo ? BASLANGIC_ARACLAR : []);
    setCargos(demo ? BASLANGIC_KARGOLAR : []);
    setAudits(demo ? BASLANGIC_DENETIM : []);
    setDurumlar(demo ? DEMO_DURUMLAR : []);
    setSayilar(BOS_SAYILAR);
    setSayfa(0);
    setToplamSayfa(0);
    setSearch("");
    setStatusFilter("ALL");
  };

  const oturumuSifirla = () => {
    setJwtToken(null);
    setCurrentUser(null);
    setYetkiler([]);
    setSecilenKargo(null);
    setBildirim(null);
    setActiveTab("kargo");
  };

  const moduDegistir = () => {
    const yeni = !liveMode;
    setLiveMode(yeni);
    oturumuSifirla();
    verileriAyarla(!yeni);
    setTrackResult(null);
    gunlukYaz(yeni ? "Canlı API moduna geçildi." : "Demo moduna geçildi.");
  };

  const girisPenceresiniAc = () => {
    setLoginError("");
    setLoginOpen(true);
  };

  const yetkiKontrolEt = (islemAdi) => {
    if (auth) return true;
    gunlukYaz(`YETKİSİZ İŞLEM ENGELLENDİ: "${islemAdi}" için Personel / Admin girişi zorunludur.`);
    girisPenceresiniAc();
    return false;
  };

  // Canlı modda işlem loglarını backend tutar; buradaki kayıt sadece demo içindir.
  const denetimKaydiEkle = (islem, detay, actor = currentUser || "misafir") => {
    if (!liveMode) setAudits((prev) => [{ zaman: saatiAl(), actor, islem, detay }, ...prev]);
  };

  async function apiCagir(method, path, body, fallback) {
    if (!liveMode) {
      const data = fallback();
      gunlukYaz(`[DEMO] ${method} ${path}`);
      return data;
    }
    try {
      const data = await istekGonder(apiUrl, jwtToken, method, path, body);
      gunlukYaz(`${method} ${path} -> Başarılı`);
      return data;
    } catch (err) {
      gunlukYaz(`${method} ${path} -> Hata: ${err.message}`);
      if (err instanceof ApiHatasi && err.durum === 401 && jwtToken) {
        oturumuSifirla();
        verileriAyarla(false);
        setLoginError("Oturumunuz sona erdi. Lütfen tekrar giriş yapın.");
        setLoginOpen(true);
      }
      throw err;
    }
  }

  const hatayiGoster = (err) => setBildirim({ hata: true, mesaj: err.message });
  const islemTamam = (mesaj) => {
    setBildirim({ hata: false, mesaj });
    setYenileme((n) => n + 1);
  };

  useEffect(() => {
    if (!liveMode || !jwtToken) return;
    let gecerli = true;
    const sayi = (durum) =>
      apiCagir("GET", `/kargolar?boyut=1${durum ? `&durum=${durum}` : ""}`).then(
        (s) => s.toplamEleman,
      );
    Promise.all([
      apiCagir("GET", "/subeler"),
      apiCagir("GET", "/araclar"),
      apiCagir("GET", "/kargolar/durumlar"),
      yetkiliMi("LOG_GORUNTULE") ? apiCagir("GET", "/islem-loglari?boyut=50") : { icerik: [] },
      sayi(),
      sayi("DAGITIMA_CIKTI"),
      sayi("TESLIM_EDILDI"),
    ])
      .then(([subeler, araclar, durumListesi, loglar, toplam, dagitimda, teslim]) => {
        if (!gecerli) return;
        setBranches(subeler.map(subeyiCevir));
        setVehicles(araclar.map(araciCevir));
        setDurumlar(durumListesi);
        setAudits(loglar.icerik.map(loguCevir));
        setSayilar({ toplam, dagitimda, teslim });
      })
      .catch((err) => gecerli && hatayiGoster(err));
    return () => {
      gecerli = false;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [liveMode, jwtToken, yenileme]);

  useEffect(() => {
    if (!liveMode || !jwtToken) return;
    let gecerli = true;
    const bekleme = setTimeout(() => {
      const sorgu = new URLSearchParams({ sayfa, boyut: SAYFA_BOYUTU });
      if (statusFilter !== "ALL") sorgu.set("durum", statusFilter);
      if (search.trim()) sorgu.set("takipNo", search.trim());
      apiCagir("GET", `/kargolar?${sorgu}`)
        .then((sonuc) => {
          if (!gecerli) return;
          setCargos(sonuc.icerik.map(kargoyuCevir));
          setToplamSayfa(sonuc.toplamSayfa);
        })
        .catch((err) => gecerli && hatayiGoster(err));
    }, 250);
    return () => {
      gecerli = false;
      clearTimeout(bekleme);
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [liveMode, jwtToken, yenileme, sayfa, statusFilter, search]);

  async function oturumAc(e) {
    e.preventDefault();
    const form = e.currentTarget;
    const kullaniciAdi = form.kullaniciAdi.value.trim();
    const sifre = form.sifre.value;
    if (!kullaniciAdi || !sifre) {
      setLoginError("Kullanıcı adı ve şifre boş bırakılamaz.");
      return;
    }
    try {
      const res = await apiCagir("POST", "/auth/giris", { kullaniciAdi, sifre }, () => ({
        kullaniciAdi,
        token: `demo-jwt-${Date.now()}`,
      }));
      const gelenToken = res?.token;
      if (!gelenToken) {
        throw new Error("Sunucu yanıtında token bulunamadı.");
      }
      setCurrentUser(res.personel?.kullaniciAdi || kullaniciAdi);
      setYetkiler(res.personel?.yetkiler ?? []);
      setJwtToken(gelenToken);
      setLoginOpen(false);
      denetimKaydiEkle("OTURUM_ACILDI", `${kullaniciAdi} personel girişi yaptı`, kullaniciAdi);
    } catch (err) {
      setLoginError(`Giriş başarısız: ${err.message}`);
    }
  }

  function oturumuKapat() {
    denetimKaydiEkle("OTURUM_KAPATILDI", `${currentUser} çıkış yaptı`);
    oturumuSifirla();
    if (liveMode) verileriAyarla(false);
    gunlukYaz("Oturum kapatıldı, Misafir moduna dönüldü.");
  }

  async function swingPenceresiniAc() {
    try {
      await apiCagir("POST", "/swing/ac", { kaynak: "WEB" }, () => ({
        durum: "SWING_ACILDI",
        sinif: "kargo.SwingArayuz",
      }));
      if (auth) denetimKaydiEkle("SWING_TETIKLENDI", "Web arayüzünden Swing penceresi istendi");
    } catch (_) {}
  }

  async function kargoTakipSorgula(e) {
    e.preventDefault();
    const code = e.currentTarget.trackNo.value.trim().toUpperCase();
    if (!code) return;
    try {
      const found = await apiCagir(
        "GET",
        `/takip/${encodeURIComponent(code)}`,
        null,
        () => cargos.find((c) => c.takipNo === code) || null,
      );
      setTrackResult(
        found
          ? { tip: "bulundu", kargo: liveMode ? takibiCevir(found) : found }
          : { tip: "yok", code },
      );
    } catch (err) {
      setTrackResult(
        err.durum === 404 ? { tip: "yok", code } : { tip: "hata", mesaj: err.message },
      );
    }
  }

  async function kargoOlustur(e) {
    e.preventDefault();
    if (!yetkiKontrolEt("Yeni Kargo Kaydı")) return;
    const form = e.currentTarget;
    const tur = form.cargoType.value;
    const desi = parseFloat(form.desi.value) || 1;
    const carpan = tur === "HIZLI" ? 35 : tur === "KIRILABILIR" ? 30 : 20;
    const yeni = {
      takipNo: `KRG-${1001 + cargos.length}`,
      gonderici: form.sender.value.trim(),
      alici: form.receiver.value.trim(),
      tur,
      desi,
      sube: form.branchSelect.value,
      ucret: Math.round(50 + desi * carpan),
      durum: "OLUSTURULDU",
    };
    try {
      await apiCagir("POST", "/kargolar", yeni, () => yeni);
      setCargos((prev) => [yeni, ...prev]);
      denetimKaydiEkle("KARGO_OLUSTURULDU", `${yeni.takipNo} (${yeni.tur}, ${yeni.ucret} ₺)`);
      form.reset();
    } catch (_) {}
  }

  async function kargoDurumunuGuncelle(takipNo, iptal = false) {
    if (!yetkiKontrolEt("Kargo Durum Güncelleme")) return;
    const k = cargos.find((c) => c.takipNo === takipNo);
    const yeniDurum = iptal ? "IPTAL" : DURUM_AKISI[DURUM_AKISI.indexOf(k.durum) + 1];
    if (!yeniDurum) return;
    try {
      await apiCagir("PATCH", `/kargolar/${takipNo}/durum`, { durum: yeniDurum }, () => ({
        takipNo,
        durum: yeniDurum,
      }));
      setCargos((prev) =>
        prev.map((c) => (c.takipNo === takipNo ? { ...c, durum: yeniDurum } : c)),
      );
      denetimKaydiEkle("DURUM_GUNCELLENDI", `${takipNo} -> ${yeniDurum}`);
    } catch (_) {}
  }

  async function subeEkle(e) {
    e.preventDefault();
    if (!yetkiKontrolEt("Şube Ekleme")) return;
    const form = e.currentTarget;
    if (liveMode) {
      const istek = {
        kod: form.branchCode.value.trim().toUpperCase(),
        ad: form.branchName.value.trim(),
        il: form.branchCity.value.trim(),
      };
      try {
        await apiCagir("POST", "/subeler", istek);
        form.reset();
        islemTamam(`${istek.ad} şubesi eklendi.`);
      } catch (err) {
        hatayiGoster(err);
      }
      return;
    }
    const yeni = {
      id: `SB-0${branches.length + 1}`,
      ad: form.branchName.value.trim(),
      sehir: form.branchCity.value.trim(),
    };
    try {
      await apiCagir("POST", "/subeler", yeni, () => yeni);
      setBranches((prev) => [...prev, yeni]);
      denetimKaydiEkle("SUBE_EKLENDI", `${yeni.ad} (${yeni.sehir})`);
      form.reset();
    } catch (_) {}
  }

  async function aracEkle(e) {
    e.preventDefault();
    if (!yetkiKontrolEt("Araç Ekleme")) return;
    const form = e.currentTarget;
    if (liveMode) {
      const istek = {
        tur: form.vehicleType.value,
        plaka: form.plate.value.trim().toUpperCase(),
        subeId: Number(form.vehicleBranch.value),
      };
      try {
        await apiCagir("POST", "/araclar", istek);
        form.reset();
        islemTamam(`${istek.plaka} plakalı araç eklendi.`);
      } catch (err) {
        hatayiGoster(err);
      }
      return;
    }
    const yeni = {
      plaka: form.plate.value.trim().toUpperCase(),
      tur: form.vehicleType.value,
      kapasite: Number(form.capacity.value),
      durum: "MUSAIT",
    };
    try {
      await apiCagir("POST", "/araclar", yeni, () => yeni);
      setVehicles((prev) => [...prev, yeni]);
      denetimKaydiEkle("ARAC_EKLENDI", `${yeni.plaka} (${yeni.tur})`);
      form.reset();
    } catch (_) {}
  }

  const q = search.trim().toLowerCase();
  // Canlı modda filtreleme ve sayfalama backend'de yapılır.
  const filtrelenmis = liveMode
    ? cargos
    : cargos.filter(
        (c) =>
          (statusFilter === "ALL" || c.durum === statusFilter) &&
          (!q ||
            c.takipNo.toLowerCase().includes(q) ||
            c.gonderici.toLowerCase().includes(q) ||
            c.alici.toLowerCase().includes(q)),
      );

  const gosterilenSayilar = liveMode
    ? sayilar
    : {
        toplam: cargos.length,
        dagitimda: cargos.filter((c) => c.durum === "DAGITIMDA").length,
        teslim: cargos.filter((c) => c.durum === "TESLIM_EDILDI").length,
      };

  const input = "border border-slate-300 rounded-lg";

  return (
    <div className="bg-slate-100 text-slate-800 font-sans min-h-screen flex flex-col">
      <header className="bg-slate-900 text-white px-4 py-3 shadow-md sticky top-0 z-20">
        <div className="max-w-6xl mx-auto flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-2.5">
            <span className="bg-orange-500 text-white font-black px-2 py-0.5 rounded-lg text-sm">
              İNÜ
            </span>
            <span className="font-bold text-base sm:text-lg tracking-tight">MALATYA KARGO</span>
          </div>

          <div className="flex flex-wrap items-center gap-2 text-xs">
            {IS_DEVELOPMENT && (
              <>
                <input
                  type="text"
                  value={apiUrl}
                  onChange={(e) => setApiUrl(e.target.value)}
                  title="Backend API Adresi"
                  className="bg-slate-800 border border-slate-700 rounded-lg px-2.5 py-1.5 text-slate-200 font-mono w-44"
                />
                <button
                  type="button"
                  onClick={moduDegistir}
                  className="bg-amber-500/20 text-amber-300 border border-amber-500/40 px-2.5 py-1.5 rounded-lg font-semibold cursor-pointer"
                >
                  {liveMode ? "Mod: Canlı API" : "Mod: Demo"}
                </button>
              </>
            )}

            {auth && (
              <span className="bg-slate-800 border border-slate-700 text-slate-200 px-2.5 py-1.5 rounded-lg text-xs font-medium">
                {currentUser ? `Hoş geldiniz, ${currentUser}` : "Hoş geldiniz"}
              </span>
            )}

            {auth ? (
              <button
                type="button"
                onClick={oturumuKapat}
                className="bg-rose-600 hover:bg-rose-700 text-white px-3 py-1.5 rounded-lg font-semibold cursor-pointer"
              >
                Çıkış Yap
              </button>
            ) : (
              <button
                type="button"
                onClick={girisPenceresiniAc}
                className="bg-orange-500 hover:bg-orange-600 text-white px-3 py-1.5 rounded-lg font-semibold cursor-pointer"
              >
                Personel Girişi
              </button>
            )}
            {!liveMode && (
              <button
                type="button"
                onClick={swingPenceresiniAc}
                className="bg-slate-800 hover:bg-slate-700 text-amber-300 border border-slate-600 px-3 py-1.5 rounded-lg font-semibold cursor-pointer"
              >
                Swing Penceresini Aç
              </button>
            )}
          </div>
        </div>
      </header>

      <main className="max-w-6xl w-full mx-auto p-4 space-y-4 flex-1">
        {auth && (
          <section className="grid grid-cols-2 sm:grid-cols-4 gap-3 text-xs">
            <Stat etiket="Toplam Kargo" deger={gosterilenSayilar.toplam} renk="text-slate-900" />
            <Stat etiket="Dağıtımda" deger={gosterilenSayilar.dagitimda} renk="text-orange-600" />
            <Stat etiket="Teslim Edildi" deger={gosterilenSayilar.teslim} renk="text-emerald-600" />
            <Stat
              etiket="Şube / Filo"
              deger={`${branches.length} / ${vehicles.length}`}
              renk="text-indigo-600"
            />
          </section>
        )}

        {bildirim && (
          <div
            role="status"
            className={`rounded-xl border px-4 py-3 text-xs flex justify-between gap-2 ${
              bildirim.hata
                ? "bg-rose-50 border-rose-200 text-rose-800"
                : "bg-emerald-50 border-emerald-200 text-emerald-800"
            }`}
          >
            <span>{bildirim.mesaj}</span>
            <button
              type="button"
              onClick={() => setBildirim(null)}
              aria-label="Bildirimi kapat"
              className="font-bold cursor-pointer"
            >
              ✕
            </button>
          </div>
        )}

        <div
          className={
            auth
              ? "grid grid-cols-1 md:grid-cols-2 gap-4"
              : "flex flex-row justify-center items-center min-h-[60vh]"
          }
        >
          <section
            className={`bg-white rounded-xl border border-slate-200 p-4 shadow-sm ${
              auth ? "w-full" : "w-full max-w-2xl"
            }`}
          >
            <div className="flex items-center justify-between mb-3">
              <h2 className="font-bold text-sm">Kargo Takip Sorgulama</h2>
            </div>
            <form onSubmit={kargoTakipSorgula} className="flex gap-2">
              <input
                name="trackNo"
                type="text"
                placeholder="Takip numarasını giriniz..."
                autoComplete="off"
                required
                className={`flex-1 ${input} px-3 py-2 text-xs font-mono`}
              />
              <button
                type="submit"
                className="bg-slate-900 hover:bg-slate-800 text-white px-4 py-2 rounded-lg text-xs font-semibold cursor-pointer"
              >
                Sorgula
              </button>
            </form>
            {trackResult && (
              <div className="mt-3 p-3 rounded-lg bg-slate-50 border border-slate-200 text-xs leading-relaxed text-slate-600">
                {trackResult.tip === "bulundu" && trackResult.kargo && (
                  <>
                    <b>{trackResult.kargo.takipNo}</b> | {trackResult.kargo.gonderici} →{" "}
                    {trackResult.kargo.alici} | Şube: <b>{trackResult.kargo.sube}</b>
                    {trackResult.kargo.ucret != null && (
                      <>
                        {" "}
                        | Ücret: <b>{trackResult.kargo.ucret} ₺</b>
                      </>
                    )}
                    {trackResult.kargo.tahminiTeslim && (
                      <>
                        {" "}
                        | Tahmini teslim:{" "}
                        <b>
                          {new Date(`${trackResult.kargo.tahminiTeslim}T00:00`).toLocaleDateString(
                            "tr-TR",
                          )}
                        </b>
                      </>
                    )}{" "}
                    | Durum:{" "}
                    <b className="text-orange-600">
                      {trackResult.kargo.durumEtiketi ?? trackResult.kargo.durum}
                    </b>
                  </>
                )}
                {trackResult.tip === "yok" && (
                  <span className="text-rose-600 font-semibold">
                    {trackResult.code} numaralı kargo kaydı bulunamadı.
                  </span>
                )}
                {trackResult.tip === "hata" && (
                  <span className="text-rose-600 font-semibold">{trackResult.mesaj}</span>
                )}
              </div>
            )}
          </section>

          {auth &&
            (liveMode ? (
              <KargoFormu
                subeler={branches}
                cikisSubesiSecilir={yetkiliMi("TUM_SUBELER")}
                cagir={apiCagir}
                olusturuldu={(k) =>
                  islemTamam(`Kargo oluşturuldu. Takip no: ${k.takipNo}, ücret: ${k.ucret} ₺`)
                }
              />
            ) : (
              <section className="bg-white rounded-xl border border-slate-200 p-4 shadow-sm relative">
                <div className="flex items-center justify-between mb-3">
                  <h2 className="font-bold text-sm">Yeni Kargo Kaydı</h2>
                </div>

                <form
                  onSubmit={kargoOlustur}
                  className="grid grid-cols-1 sm:grid-cols-2 gap-2 text-xs"
                >
                  <input
                    name="sender"
                    type="text"
                    placeholder="Gönderici Adı"
                    required
                    className={`${input} px-3 py-2`}
                  />
                  <input
                    name="receiver"
                    type="text"
                    placeholder="Alıcı Adı"
                    required
                    className={`${input} px-3 py-2`}
                  />
                  <select name="cargoType" className={`${input} px-3 py-2 bg-white`}>
                    <option value="STANDART">Standart Kargo</option>
                    <option value="HIZLI">Hızlı Kargo</option>
                    <option value="KIRILABILIR">Kırılabilir Kargo</option>
                  </select>
                  <div className="flex gap-2">
                    <input
                      name="desi"
                      type="number"
                      min="1"
                      step="0.5"
                      placeholder="Desi"
                      required
                      className={`w-24 ${input} px-2.5 py-2`}
                    />
                    <select name="branchSelect" className={`flex-1 ${input} px-2.5 py-2 bg-white`}>
                      {branches.map((b) => (
                        <option key={b.id} value={b.ad}>
                          {b.ad}
                        </option>
                      ))}
                    </select>
                  </div>
                  <button
                    type="submit"
                    className="sm:col-span-2 bg-orange-500 hover:bg-orange-600 text-white font-semibold rounded-lg py-2 cursor-pointer"
                  >
                    Kargo Oluştur &amp; Ücret Hesapla
                  </button>
                </form>
              </section>
            ))}
        </div>

        {auth && (
          <div className="space-y-4">
            <nav className="flex flex-wrap gap-2 border-b border-slate-200 pb-2 text-xs font-semibold">
              {sekmeler.map((s) => (
                <button
                  key={s.id}
                  type="button"
                  onClick={() => setActiveTab(s.id)}
                  className={`px-3.5 py-2 rounded-lg cursor-pointer ${
                    activeTab === s.id
                      ? "bg-slate-900 text-white"
                      : "bg-white text-slate-600 border border-slate-200 hover:bg-slate-50"
                  }`}
                >
                  {s.etiket}
                </button>
              ))}
            </nav>

            {activeTab === "kargo" && (
              <section className="bg-white rounded-xl border border-slate-200 p-4 shadow-sm overflow-x-auto">
                <div className="flex flex-wrap items-center justify-between gap-2 mb-3">
                  <h2 className="font-bold text-sm">Kayıtlı Kargolar</h2>
                  <div className="flex flex-wrap gap-2 text-xs">
                    <input
                      type="text"
                      value={search}
                      onChange={(e) => {
                        setSearch(e.target.value);
                        setSayfa(0);
                      }}
                      placeholder={liveMode ? "Takip no ara..." : "Takip no veya kişi ara..."}
                      className={`${input} px-2.5 py-1.5 w-44`}
                    />
                    <select
                      value={statusFilter}
                      onChange={(e) => {
                        setStatusFilter(e.target.value);
                        setSayfa(0);
                      }}
                      className={`${input} px-2.5 py-1.5 bg-white`}
                    >
                      <option value="ALL">Tüm Durumlar</option>
                      {durumlar.map((d) => (
                        <option key={d.durum} value={d.durum}>
                          {d.etiket}
                        </option>
                      ))}
                    </select>
                  </div>
                </div>
                <table className="w-full text-left text-xs border-collapse">
                  <thead>
                    <tr className="bg-slate-50 border-b border-slate-200 text-slate-600 uppercase">
                      <th className="py-2 px-3">Takip No</th>
                      <th className="py-2 px-3">Gönderici → Alıcı</th>
                      <th className="py-2 px-3">{liveMode ? "Tür / Ağırlık" : "Tür / Desi"}</th>
                      <th className="py-2 px-3">Şube / Ücret</th>
                      <th className="py-2 px-3">Durum</th>
                      <th className="py-2 px-3 text-right">İşlem</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100">
                    {filtrelenmis.map((c) => {
                      const aktif = !SON_DURUMLAR.includes(c.durum);
                      const renk =
                        c.durum === "TESLIM_EDILDI"
                          ? "text-emerald-600"
                          : c.durum === "IPTAL"
                            ? "text-rose-600"
                            : "text-orange-600";
                      return (
                        <tr key={c.takipNo}>
                          <td className="py-2 px-3 font-mono font-bold">{c.takipNo}</td>
                          <td className="py-2 px-3">
                            {c.gonderici} → {c.alici}
                          </td>
                          <td className="py-2 px-3">
                            {c.tur} ({c.olcu ?? `${c.desi} desi`})
                          </td>
                          <td className="py-2 px-3">
                            {c.sube}
                            {c.varisSubesi && ` → ${c.varisSubesi}`} • <b>{c.ucret} ₺</b>
                          </td>
                          <td className={`py-2 px-3 font-semibold ${renk}`}>
                            {c.durumEtiketi ?? c.durum}
                          </td>
                          <td className="py-2 px-3 text-right space-x-1">
                            {aktif && liveMode ? (
                              <button
                                onClick={() => setSecilenKargo(c)}
                                className="bg-emerald-600 text-white px-2 py-1 rounded-lg cursor-pointer"
                              >
                                Durum Değiştir
                              </button>
                            ) : aktif ? (
                              <>
                                <button
                                  onClick={() => kargoDurumunuGuncelle(c.takipNo)}
                                  className="bg-emerald-600 text-white px-2 py-1 rounded-lg cursor-pointer"
                                >
                                  İlerlet
                                </button>
                                <button
                                  onClick={() => kargoDurumunuGuncelle(c.takipNo, true)}
                                  className="bg-rose-100 text-rose-700 px-2 py-1 rounded-lg cursor-pointer"
                                >
                                  İptal
                                </button>
                              </>
                            ) : (
                              <span className="text-slate-400">Kapalı</span>
                            )}
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
                {filtrelenmis.length === 0 && (
                  <p className="py-4 text-center text-xs text-slate-500">Kargo bulunamadı.</p>
                )}
                {liveMode && toplamSayfa > 1 && (
                  <div className="flex items-center justify-end gap-2 mt-3 text-xs">
                    <button
                      type="button"
                      disabled={sayfa === 0}
                      onClick={() => setSayfa(sayfa - 1)}
                      className={`${input} px-2.5 py-1.5 disabled:opacity-40 cursor-pointer`}
                    >
                      Önceki
                    </button>
                    <span>
                      {sayfa + 1} / {toplamSayfa}
                    </span>
                    <button
                      type="button"
                      disabled={sayfa + 1 >= toplamSayfa}
                      onClick={() => setSayfa(sayfa + 1)}
                      className={`${input} px-2.5 py-1.5 disabled:opacity-40 cursor-pointer`}
                    >
                      Sonraki
                    </button>
                  </div>
                )}
              </section>
            )}

            {activeTab === "filo" && (
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <section className="bg-white rounded-xl border border-slate-200 p-4 shadow-sm space-y-3">
                  <h2 className="font-bold text-sm">Şubeler</h2>
                  {yetkiliMi("SUBE_YONET") && (
                    <form onSubmit={subeEkle} className="flex flex-wrap gap-2 text-xs">
                      {liveMode && (
                        <input
                          name="branchCode"
                          type="text"
                          placeholder="IST01"
                          pattern="[A-Za-z]{3}[0-9]{2}"
                          title="3 harf ve 2 rakam. Örnek: IST01"
                          required
                          className={`w-20 ${input} px-2.5 py-1.5 font-mono`}
                        />
                      )}
                      <input
                        name="branchName"
                        type="text"
                        placeholder="Şube Adı"
                        required
                        className={`flex-1 ${input} px-2.5 py-1.5`}
                      />
                      <input
                        name="branchCity"
                        type="text"
                        placeholder="Şehir"
                        required
                        className={`w-28 ${input} px-2.5 py-1.5`}
                      />
                      <button
                        type="submit"
                        className="bg-slate-900 text-white px-3 py-1.5 rounded-lg font-semibold cursor-pointer"
                      >
                        Ekle
                      </button>
                    </form>
                  )}
                  <table className="w-full text-left text-xs">
                    <thead>
                      <tr className="bg-slate-50 border-b text-slate-600">
                        <th className="py-2 px-2">Kod</th>
                        <th className="py-2 px-2">Şube Adı</th>
                        <th className="py-2 px-2">Şehir</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-100">
                      {branches.map((b) => (
                        <tr key={b.id}>
                          <td className="py-1.5 px-2 font-mono">{b.kod ?? b.id}</td>
                          <td className="py-1.5 px-2 font-semibold">{b.ad}</td>
                          <td className="py-1.5 px-2">{b.sehir}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </section>

                <section className="bg-white rounded-xl border border-slate-200 p-4 shadow-sm space-y-3">
                  <h2 className="font-bold text-sm">Araç Filosu</h2>
                  {yetkiliMi("ARAC_YONET") && (
                    <form onSubmit={aracEkle} className="flex flex-wrap gap-2 text-xs">
                      <input
                        name="plate"
                        type="text"
                        placeholder="Plaka"
                        required
                        className={`w-32 ${input} px-2.5 py-1.5 font-mono`}
                      />
                      <select name="vehicleType" className={`${input} px-2.5 py-1.5 bg-white`}>
                        <option value="KAMYON">Kamyon</option>
                        <option value="KAMYONET">Kamyonet</option>
                        <option value="MOTOSIKLET">Motosiklet</option>
                      </select>
                      {liveMode ? (
                        <select
                          name="vehicleBranch"
                          required
                          defaultValue=""
                          aria-label="Aracın şubesi"
                          className={`${input} px-2.5 py-1.5 bg-white`}
                        >
                          <option value="" disabled>
                            Şube
                          </option>
                          {branches
                            .filter((b) => b.aktif)
                            .map((b) => (
                              <option key={b.id} value={b.id}>
                                {b.ad}
                              </option>
                            ))}
                        </select>
                      ) : (
                        <input
                          name="capacity"
                          type="number"
                          min="50"
                          placeholder="Kapasite (kg)"
                          required
                          className={`w-28 ${input} px-2.5 py-1.5`}
                        />
                      )}
                      <button
                        type="submit"
                        className="bg-orange-500 text-white px-3 py-1.5 rounded-lg font-semibold cursor-pointer"
                      >
                        Ekle
                      </button>
                    </form>
                  )}
                  <table className="w-full text-left text-xs">
                    <thead>
                      <tr className="bg-slate-50 border-b text-slate-600">
                        <th className="py-2 px-2">Plaka</th>
                        <th className="py-2 px-2">Tür</th>
                        <th className="py-2 px-2">Kapasite</th>
                        <th className="py-2 px-2">Durum</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-100">
                      {vehicles.map((v, i) => (
                        <tr key={`${v.plaka}-${i}`}>
                          <td className="py-1.5 px-2 font-mono font-bold">
                            {v.plaka}
                            {v.sube && (
                              <span className="block font-sans font-normal text-slate-500">
                                {v.sube}
                              </span>
                            )}
                          </td>
                          <td className="py-1.5 px-2">{v.tur}</td>
                          <td className="py-1.5 px-2">{v.kapasite} kg</td>
                          <td className="py-1.5 px-2 text-emerald-600 font-semibold">{v.durum}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </section>
              </div>
            )}

            {activeTab === "denetim" && (
              <section className="bg-white rounded-xl border border-slate-200 p-4 shadow-sm">
                <div className="flex items-center justify-between mb-3">
                  <h2 className="font-bold text-sm">Sistem Denetim Logları (IslemLogu)</h2>
                  <span className="text-xs text-slate-500">Yetkili işlemler kaydedilir</span>
                </div>
                <ul className="divide-y divide-slate-100 text-xs font-mono">
                  {audits.map((a, i) => (
                    <li key={a.id ?? i} className="py-2 flex flex-wrap justify-between gap-2">
                      <span>
                        <b className="text-slate-800">
                          [{a.zaman}] {a.islem}
                        </b>{" "}
                        — {a.detay}
                      </span>
                      <span className="text-slate-400">@{a.actor}</span>
                    </li>
                  ))}
                </ul>
              </section>
            )}
          </div>
        )}

        {IS_DEVELOPMENT && (
          <section className="bg-slate-950 text-slate-200 rounded-xl border border-slate-800 p-3.5">
            <div className="flex items-center justify-between">
              <button
                type="button"
                onClick={() => setConsoleOpen((o) => !o)}
                className="text-xs font-mono font-bold text-amber-400 cursor-pointer"
              >
                <span>{consoleOpen ? "▼" : "▶"}</span> Canlı API Konsolu
              </button>
              <button
                type="button"
                onClick={gunluguTemizle}
                className="text-xs bg-slate-800 hover:bg-slate-700 px-2.5 py-1 rounded-lg text-slate-300 cursor-pointer"
              >
                Temizle
              </button>
            </div>
            {consoleOpen && (
              <pre
                ref={consoleRef}
                className="mt-2 text-xs font-mono max-h-40 overflow-y-auto text-slate-300 leading-relaxed"
              >
                {logs.join("\n")}
              </pre>
            )}
          </section>
        )}
      </main>

      {secilenKargo && (
        <DurumPenceresi
          key={secilenKargo.takipNo}
          kargo={secilenKargo}
          araclar={vehicles}
          cagir={apiCagir}
          kapat={() => setSecilenKargo(null)}
          degisti={islemTamam}
        />
      )}

      {loginOpen && (
        <div className="fixed inset-0 bg-slate-950/60 z-30 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl border border-slate-200 shadow-xl w-full max-w-sm p-5 space-y-4">
            <div className="flex items-center justify-between">
              <h3 className="font-bold text-sm text-slate-900">Personel / Admin Girişi</h3>
              <button
                type="button"
                onClick={() => setLoginOpen(false)}
                className="text-slate-400 hover:text-slate-700 text-sm font-bold cursor-pointer"
              >
                ✕
              </button>
            </div>
            <form onSubmit={oturumAc} className="space-y-3 text-xs">
              <div>
                <label className="block font-semibold text-slate-700 mb-1">Kullanıcı Adı</label>
                <input
                  name="kullaniciAdi"
                  type="text"
                  placeholder="Kullanıcı adınızı giriniz"
                  autoComplete="off"
                  autoFocus
                  required
                  className={`w-full ${input} px-3 py-2`}
                />
              </div>
              <div>
                <label className="block font-semibold text-slate-700 mb-1">Şifre</label>
                <input
                  name="sifre"
                  type="password"
                  placeholder="Şifrenizi giriniz"
                  autoComplete="new-password"
                  required
                  className={`w-full ${input} px-3 py-2`}
                />
              </div>
              {loginError && <p className="text-rose-600 font-medium">{loginError}</p>}
              <div className="flex justify-end gap-2 pt-1">
                <button
                  type="button"
                  onClick={() => setLoginOpen(false)}
                  className="px-3 py-2 rounded-lg border border-slate-300 text-slate-600 cursor-pointer"
                >
                  Vazgeç
                </button>
                <button
                  type="submit"
                  className="bg-orange-500 hover:bg-orange-600 text-white font-semibold px-4 py-2 rounded-lg cursor-pointer"
                >
                  Oturum Aç
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

function Stat({ etiket, deger, renk }) {
  return (
    <div className="bg-white rounded-xl border border-slate-200 p-3.5 shadow-sm">
      <div className="text-slate-500 font-medium">{etiket}</div>
      <div className={`text-2xl font-bold mt-1 ${renk}`}>{deger}</div>
    </div>
  );
}
