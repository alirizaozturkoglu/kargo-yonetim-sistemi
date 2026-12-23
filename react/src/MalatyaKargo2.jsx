import React, { useEffect, useState } from "react";

const FEATURE_CARDS = [
  {
    tag: "Canlı İzleme",
    title: "Canlı Sevkiyat Takibi ve İzleme",
    desc: "Akıllı IoT telemetri ile yükünüzün her saniyesini görün. Araç içi sıcaklık, nem ve rota bilgilerini anlık olarak takip edin.",
    metric: "%99.2 Zamanında Teslimat",
  },
  {
    tag: "Güvenlik",
    title: "Sürücü Davranış Analizi",
    desc: "Sert fren, rölanti süresi ve keskin dönüşleri tek bir skor kartında özetleyin. Kargonuzun güvenle ve zamanında ulaşmasını sağlayın.",
    metric: "15.000+ Doğrulanmış Araç",
  },
  {
    tag: "Raporlama",
    title: "Kapsamlı Performans Göstergeleri",
    desc: "Teslimat süreleri, maliyet analizleri, finansal akış ve sürücü verimliliğini tek panelden gerçek zamanlı olarak yönetin.",
    metric: "Anlık KPI Paneli",
  },
];

// Harita üzerindeki şehir koordinatları (SVG viewBox: 0 0 800 380)
const CITY_COORDS = {
  İstanbul: { x: 185, y: 95 },
  İzmir: { x: 105, y: 235 },
  Ankara: { x: 325, y: 150 },
  Kayseri: { x: 435, y: 215 },
  Malatya: { x: 545, y: 235 },
  Elazığ: { x: 590, y: 220 },
  Gaziantep: { x: 515, y: 300 },
};

const DEMO_SHIPMENTS = {
  "MLT-2026-001": {
    code: "MLT-2026-001",
    sender: "Malatya Kayısı Pazarı",
    receiver: "Ayşe Demir",
    origin: "Malatya",
    destination: "İstanbul",
    route: ["Malatya", "Kayseri", "Ankara", "İstanbul"],
    currentStopIndex: 2, // Ankara civarı
    status: "Transfer Merkezinde",
    eta: "24 Aralık 2026 • 14:30",
    weight: "4.2 kg",
    plate: "44 MK 2026",
    temp: "18.4°C",
    steps: [
      { title: "Gönderi Kabul Edildi", loc: "Malatya Merkez Şube", time: "22 Ara • 16:40", done: true },
      { title: "Aktarma Merkezinden Çıktı", loc: "Kayseri Lojistik Üssü", time: "23 Ara • 04:15", done: true },
      { title: "Araç Ankara Transferinde", loc: "Ankara Bölge Merkezi", time: "23 Ara • 18:20", done: true },
      { title: "Dağıtıma Çıkacak", loc: "İstanbul Anadolu Şube", time: "Tahmini 24 Ara • 09:00", done: false },
    ],
  },
  "MLT-2026-002": {
    code: "MLT-2026-002",
    sender: "Battalgazi Teknoloji",
    receiver: "Mehmet Kaya",
    origin: "Malatya",
    destination: "Ankara",
    route: ["Malatya", "Kayseri", "Ankara"],
    currentStopIndex: 2,
    status: "Dağıtımda",
    eta: "Bugün • 18:00'e kadar",
    weight: "1.8 kg",
    plate: "06 KRG 44",
    temp: "20.1°C",
    steps: [
      { title: "Gönderi Kabul Edildi", loc: "Malatya Yeşilyurt Şube", time: "22 Ara • 11:10", done: true },
      { title: "Aktarma Tamamlandı", loc: "Kayseri Lojistik Üssü", time: "22 Ara • 23:05", done: true },
      { title: "Kuryeye Teslim Edildi", loc: "Ankara Çankaya Dağıtım", time: "23 Ara • 09:30", done: true },
      { title: "Teslimat Bekleniyor", loc: "Alıcı Adresi", time: "Bugün", done: false },
    ],
  },
  "MLT-2026-003": {
    code: "MLT-2026-003",
    sender: "İnönü Tekstil A.Ş.",
    receiver: "Zeynep Aksoy",
    origin: "Malatya",
    destination: "İzmir",
    route: ["Malatya", "Kayseri", "Ankara", "İzmir"],
    currentStopIndex: 3,
    status: "Teslim Edildi",
    eta: "Teslim edildi (23 Ara • 13:12)",
    weight: "7.5 kg",
    plate: "35 MLT 044",
    temp: "19.0°C",
    steps: [
      { title: "Gönderi Kabul Edildi", loc: "Malatya OSB Şube", time: "20 Ara • 15:00", done: true },
      { title: "Ankara Transfer", loc: "Ankara Bölge Merkezi", time: "21 Ara • 08:45", done: true },
      { title: "İzmir Şubeye Ulaştı", loc: "İzmir Bornova Şube", time: "22 Ara • 19:20", done: true },
      { title: "Alıcıya Teslim Edildi", loc: "Zeynep Aksoy (İmzalı)", time: "23 Ara • 13:12", done: true },
    ],
  },
};

function ProWireframeTruck({ wheelRotation, activeHotspot, setActiveHotspot }) {
  const wheels = [
    { cx: 342, cy: 256, rx: 14, ry: 22 },
    { cx: 382, cy: 253, rx: 16, ry: 24 },
    { cx: 425, cy: 250, rx: 18, ry: 27 },
    { cx: 525, cy: 242, rx: 20, ry: 29 },
    { cx: 616, cy: 235, rx: 18, ry: 26 },
  ];

  const trailerXs = [150, 212, 276, 342, 412, 480];

  const hotspots = [
    {
      id: "efficiency",
      label: "Sevkiyat Verimliliği",
      x: 280,
      y: 122,
      stats: [
        { key: "Yük Optimizasyonu", value: "Yüksek" },
        { key: "Teslimat Durumu", value: "Zamanında" },
      ],
    },
    {
      id: "vehicle",
      label: "Araç ve Rota",
      x: 448,
      y: 256,
      stats: [
        { key: "Aktif Güzergâh", value: "Malatya → Kayseri" },
        { key: "Tahmini Varış", value: "2 sa 15 dk" },
      ],
    },
    {
      id: "driver",
      label: "Sürücü Uygunluğu",
      x: 682,
      y: 188,
      stats: [
        { key: "Sürücü Belgesi", value: "Geçerli" },
        { key: "Araç İzni", value: "Doğrulandı" },
      ],
    },
  ];

  return (
    <div style={{ position: "relative", width: "100%" }}>
      <svg
        viewBox="0 0 820 340"
        style={{ width: "100%", height: "auto", overflow: "visible" }}
      >
        <defs>
          <linearGradient id="wireStroke" x1="0%" y1="0%" x2="100%" y2="0%">
            <stop offset="0%" stopColor="#1d4ed8" stopOpacity="0.65" />
            <stop offset="45%" stopColor="#3b82f6" stopOpacity="0.95" />
            <stop offset="100%" stopColor="#60a5fa" stopOpacity="0.85" />
          </linearGradient>
          <linearGradient id="bodyFill" x1="0%" y1="0%" x2="100%" y2="100%">
            <stop offset="0%" stopColor="#1e3a8a" stopOpacity="0.28" />
            <stop offset="60%" stopColor="#0f172a" stopOpacity="0.16" />
            <stop offset="100%" stopColor="#2563eb" stopOpacity="0.18" />
          </linearGradient>
          <filter id="neonGlow" x="-20%" y="-20%" width="140%" height="140%">
            <feGaussianBlur stdDeviation="2.6" result="blur" />
            <feMerge>
              <feMergeNode in="blur" />
              <feMergeNode in="SourceGraphic" />
            </feMerge>
          </filter>
          <radialGradient id="underGlow" cx="50%" cy="50%" r="50%">
            <stop offset="0%" stopColor="#3b82f6" stopOpacity="0.32" />
            <stop offset="60%" stopColor="#6366f1" stopOpacity="0.12" />
            <stop offset="100%" stopColor="#020624" stopOpacity="0" />
          </radialGradient>
          <linearGradient id="beamGrad" x1="0%" y1="0%" x2="100%" y2="0%">
            <stop offset="0%" stopColor="#93c5fd" stopOpacity="0.35" />
            <stop offset="100%" stopColor="#3b82f6" stopOpacity="0" />
          </linearGradient>
        </defs>

        <ellipse cx="420" cy="268" rx="310" ry="38" fill="url(#underGlow)" />

        <g opacity="0.28" stroke="#60a5fa" strokeWidth="0.9" fill="none">
          <polygon points="108,84 446,104 446,232 108,246" />
          <line x1="108" y1="138" x2="446" y2="148" />
          <line x1="108" y1="194" x2="446" y2="192" />
          {trailerXs.map((x, i) => (
            <line
              key={`bg-${i}`}
              x1={x - 36}
              y1={84 + i * 3.8}
              x2={x - 36}
              y2={245 - i * 2.5}
            />
          ))}
        </g>

        <g filter="url(#neonGlow)">
          <polygon
            points="146,74 494,98 494,240 146,258"
            fill="url(#bodyFill)"
            stroke="url(#wireStroke)"
            strokeWidth="1.5"
          />
          <polygon
            points="108,84 446,104 494,98 146,74"
            fill="rgba(59,130,246,0.08)"
            stroke="#3b82f6"
            strokeWidth="1.1"
          />
          <polygon
            points="108,84 146,74 146,258 108,246"
            fill="rgba(30,58,138,0.22)"
            stroke="#60a5fa"
            strokeWidth="1.2"
          />
          <line x1="146" y1="134" x2="494" y2="146" stroke="#3b82f6" strokeWidth="1" opacity="0.7" />
          <line x1="146" y1="196" x2="494" y2="194" stroke="#3b82f6" strokeWidth="1" opacity="0.7" />
          <line x1="146" y1="234" x2="494" y2="222" stroke="#60a5fa" strokeWidth="1.1" opacity="0.85" />

          {trailerXs.map((x, i) => {
            const topY = 74 + ((x - 146) / 348) * 24;
            const botY = 258 - ((x - 146) / 348) * 18;
            return (
              <g key={`rib-${i}`}>
                <line x1={x} y1={topY} x2={x} y2={botY} stroke="#3b82f6" strokeWidth="1" opacity="0.75" />
                <circle cx={x} cy={topY} r="1.8" fill="#93c5fd" />
                <circle cx={x} cy={botY} r="1.6" fill="#60a5fa" />
              </g>
            );
          })}

          <polygon
            points="170,257 488,240 488,253 170,268"
            fill="rgba(15,23,42,0.5)"
            stroke="#3b82f6"
            strokeWidth="1"
          />
          <line x1="186" y1="258" x2="186" y2="274" stroke="#60a5fa" strokeWidth="1.4" />
          <line x1="200" y1="257" x2="200" y2="272" stroke="#60a5fa" strokeWidth="1.4" />
        </g>

        <g filter="url(#neonGlow)">
          <path
            d="M 500,118 C 516,96 565,98 602,118 L 626,154 L 642,166 L 646,232 L 500,242 Z"
            fill="url(#bodyFill)"
            stroke="#60a5fa"
            strokeWidth="1.5"
          />
          <path
            d="M 500,148 L 624,154 M 500,188 L 642,188 M 546,104 L 546,239 M 588,112 L 588,236"
            fill="none"
            stroke="#3b82f6"
            strokeWidth="0.9"
            opacity="0.7"
          />
          <polygon
            points="554,126 594,128 614,158 554,162"
            fill="rgba(59,130,246,0.18)"
            stroke="#93c5fd"
            strokeWidth="1.1"
          />
          <polygon
            points="602,124 624,154 640,166 618,164"
            fill="rgba(147,197,253,0.16)"
            stroke="#93c5fd"
            strokeWidth="1"
          />
          <path
            d="M 596,136 L 607,136 L 607,160 L 598,160"
            fill="rgba(30,58,138,0.4)"
            stroke="#93c5fd"
            strokeWidth="1"
          />
          <line x1="628" y1="196" x2="646" y2="196" stroke="#60a5fa" strokeWidth="1" />
          <line x1="628" y1="206" x2="646" y2="206" stroke="#60a5fa" strokeWidth="1" />
          <line x1="628" y1="216" x2="646" y2="216" stroke="#60a5fa" strokeWidth="1" />
          <rect
            x="498"
            y="220"
            width="42"
            height="20"
            rx="4"
            fill="rgba(30,58,138,0.35)"
            stroke="#3b82f6"
            strokeWidth="1"
          />
          <circle cx="642" cy="212" r="3.2" fill="#e0f2fe" />
          <polygon points="642,212 790,178 790,248" fill="url(#beamGrad)" />
        </g>

        {wheels.map((w, idx) => (
          <g key={idx}>
            <ellipse
              cx={w.cx - 5}
              cy={w.cy + 1}
              rx={w.rx}
              ry={w.ry}
              fill="rgba(2,6,23,0.75)"
              stroke="#1d4ed8"
              strokeWidth="1"
            />
            <ellipse
              cx={w.cx}
              cy={w.cy}
              rx={w.rx}
              ry={w.ry}
              fill="#03071e"
              stroke="#60a5fa"
              strokeWidth="1.6"
              filter="url(#neonGlow)"
            />
            <ellipse
              cx={w.cx}
              cy={w.cy}
              rx={w.rx * 0.56}
              ry={w.ry * 0.56}
              fill="rgba(37,99,235,0.16)"
              stroke="#93c5fd"
              strokeWidth="1.1"
            />
            <g
              style={{
                transformOrigin: `${w.cx}px ${w.cy}px`,
                transform: `rotate(${wheelRotation}deg)`,
              }}
            >
              <line x1={w.cx - w.rx * 0.5} y1={w.cy} x2={w.cx + w.rx * 0.5} y2={w.cy} stroke="#60a5fa" strokeWidth="1" />
              <line x1={w.cx} y1={w.cy - w.ry * 0.5} x2={w.cx} y2={w.cy + w.ry * 0.5} stroke="#60a5fa" strokeWidth="1" />
            </g>
            <circle cx={w.cx} cy={w.cy} r="2.2" fill="#e0f2fe" />
          </g>
        ))}

        {hotspots.map((spot) => (
          <g
            key={spot.id}
            style={{ cursor: "pointer" }}
            onMouseEnter={() => setActiveHotspot(spot)}
            onMouseLeave={() => setActiveHotspot(null)}
            onClick={() =>
              setActiveHotspot(activeHotspot?.id === spot.id ? null : spot)
            }
          >
            <circle
              cx={spot.x}
              cy={spot.y}
              r="18"
              fill="rgba(15, 23, 42, 0.45)"
              stroke="rgba(147, 197, 253, 0.85)"
              strokeWidth="1.2"
            />
            <circle cx={spot.x} cy={spot.y} r="3" fill="#ffffff" />
            <text
              x={spot.x + 26}
              y={spot.y + 4}
              fill="#f1f5f9"
              fontSize="12.5"
              fontWeight="500"
            >
              {spot.label}
            </text>
          </g>
        ))}
      </svg>

      {activeHotspot && (
        <div
          style={{
            position: "absolute",
            top: "6px",
            left: "34%",
            minWidth: 230,
            padding: "14px 16px",
            borderRadius: 10,
            background: "rgba(5, 13, 48, 0.9)",
            backdropFilter: "blur(12px)",
            border: "1px solid rgba(96, 165, 250, 0.45)",
            boxShadow: "0 12px 32px rgba(0,0,0,0.5)",
          }}
        >
          <div style={{ fontWeight: 700, fontSize: 13.5, marginBottom: 8, color: "#f8fafc" }}>
            {activeHotspot.label}
          </div>
          {activeHotspot.stats.map((s) => (
            <div
              key={s.key}
              style={{
                display: "flex",
                justifyContent: "space-between",
                fontSize: 12.5,
                padding: "4px 0",
                borderTop: "1px solid rgba(148,163,184,0.16)",
              }}
            >
              <span style={{ color: "#94a3b8" }}>{s.key}</span>
              <strong style={{ color: "#60a5fa" }}>{s.value}</strong>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

// HARİTALI KARGO TAKİP BİLEŞENİ
function TurkeyRouteMap({ shipment }) {
  const routePoints = shipment.route.map((name) => ({
    name,
    ...CITY_COORDS[name],
  }));

  const fullPathD = routePoints
    .map((p, i) => `${i === 0 ? "M" : "L"} ${p.x} ${p.y}`)
    .join(" ");

  const activePoints = routePoints.slice(0, shipment.currentStopIndex + 1);
  const activePathD = activePoints
    .map((p, i) => `${i === 0 ? "M" : "L"} ${p.x} ${p.y}`)
    .join(" ");

  const truckPos = routePoints[shipment.currentStopIndex] || routePoints[0];

  return (
    <div style={styles.mapWrapper}>
      <div style={styles.mapHeader}>
        <span style={styles.liveDot} />
        <span>
          Canlı Güzergâh Haritası — <strong>{shipment.origin} → {shipment.destination}</strong>
        </span>
        <span style={styles.mapPlate}>{shipment.plate} • {shipment.temp}</span>
      </div>

      <svg viewBox="0 0 800 380" style={{ width: "100%", height: "auto", display: "block" }}>
        <defs>
          <radialGradient id="mapGlow" cx="50%" cy="50%" r="55%">
            <stop offset="0%" stopColor="#1e3a8a" stopOpacity="0.4" />
            <stop offset="100%" stopColor="#020617" stopOpacity="0" />
          </radialGradient>
          <linearGradient id="routeActive" x1="0%" y1="0%" x2="100%" y2="0%">
            <stop offset="0%" stopColor="#38bdf8" />
            <stop offset="100%" stopColor="#ff6337" />
          </linearGradient>
        </defs>

        {/* Arka plan harita ızgarası */}
        <rect x="0" y="0" width="800" height="380" fill="url(#mapGlow)" />
        {[80, 160, 240, 320, 400, 480, 560, 640, 720].map((x) => (
          <line key={`gx-${x}`} x1={x} y1="0" x2={x} y2="380" stroke="rgba(148,163,184,0.06)" />
        ))}
        {[60, 120, 180, 240, 300].map((y) => (
          <line key={`gy-${y}`} x1="0" y1={y} x2="800" y2={y} stroke="rgba(148,163,184,0.06)" />
        ))}

        {/* Türkiye stilize silüeti */}
        <path
          d="M 75,115 L 155,70 L 235,62 L 320,58 L 430,72 L 540,78 L 655,72 L 735,105 L 750,185 L 715,260 L 620,295 L 545,320 L 450,315 L 355,332 L 265,305 L 165,300 L 85,265 L 62,195 Z"
          fill="rgba(15, 29, 78, 0.72)"
          stroke="rgba(96, 165, 250, 0.35)"
          strokeWidth="1.8"
        />

        {/* Tüm Türkiye ana şube ağı (arka plan çizgileri) */}
        <path
          d="M 545,235 L 590,220 M 545,235 L 515,300 M 545,235 L 435,215 L 325,150 L 185,95 M 325,150 L 105,235"
          fill="none"
          stroke="rgba(148,163,184,0.18)"
          strokeWidth="1.2"
          strokeDasharray="4 6"
        />

        {/* Seçili kargo tam güzergahı (kesikli) */}
        <path
          d={fullPathD}
          fill="none"
          stroke="rgba(148,163,184,0.45)"
          strokeWidth="3"
          strokeDasharray="7 7"
        />

        {/* Kat edilen aktif rota */}
        <path
          d={activePathD}
          fill="none"
          stroke="url(#routeActive)"
          strokeWidth="4"
          strokeLinecap="round"
        />

        {/* Tüm şehir noktaları */}
        {Object.entries(CITY_COORDS).map(([name, pos]) => {
          const isOnRoute = shipment.route.includes(name);
          const isPassed =
            isOnRoute &&
            shipment.route.indexOf(name) <= shipment.currentStopIndex;
          return (
            <g key={name}>
              <circle
                cx={pos.x}
                cy={pos.y}
                r={isOnRoute ? 7 : 4}
                fill={isPassed ? "#ff6337" : isOnRoute ? "#38bdf8" : "#475569"}
                stroke="#020617"
                strokeWidth="2"
              />
              <text
                x={pos.x}
                y={pos.y - 14}
                textAnchor="middle"
                fill={isOnRoute ? "#f8fafc" : "#64748b"}
                fontSize={isOnRoute ? 12 : 10.5}
                fontWeight={isOnRoute ? 700 : 400}
              >
                {name}
              </text>
            </g>
          );
        })}

        {/* Anlık Araç İşaretçisi */}
        <g transform={`translate(${truckPos.x}, ${truckPos.y})`}>
          <circle r="19" fill="rgba(255, 99, 55, 0.22)" stroke="#ff6337" strokeWidth="1.5" />
          <circle r="9" fill="#ff6337" stroke="#fff" strokeWidth="2" />
          <text y="34" textAnchor="middle" fill="#ffd166" fontSize="11" fontWeight="700">
            Aktif Araç
          </text>
        </g>
      </svg>
    </div>
  );
}

export default function MalatyaKargo2() {
  const [scrollY, setScrollY] = useState(0);
  const [activeHotspot, setActiveHotspot] = useState(null);

  // Kargo takip state
  const [trackingInput, setTrackingInput] = useState("MLT-2026-001");
  const [selectedCode, setSelectedCode] = useState("MLT-2026-001");
  const [trackError, setTrackError] = useState("");

  // Müşteri girişi state
  const [showLoginModal, setShowLoginModal] = useState(false);
  const [loginEmail, setLoginEmail] = useState("");
  const [loginPassword, setLoginPassword] = useState("");
  const [loggedUser, setLoggedUser] = useState(null);

  useEffect(() => {
    const handleScroll = () => setScrollY(window.scrollY || 0);
    window.addEventListener("scroll", handleScroll, { passive: true });
    handleScroll();
    return () => window.removeEventListener("scroll", handleScroll);
  }, []);

  const vh = typeof window !== "undefined" ? window.innerHeight : 800;
  const heroProgress = Math.min(Math.max(scrollY / (vh * 0.9), 0), 1);
  const truckTranslateX = -heroProgress * 65;
  const truckOpacity = 1 - Math.max(heroProgress - 0.55, 0) / 0.45;
  const wheelRotation = scrollY * 0.6;
  const lineShift = scrollY * 0.25;
  const waveProgress = Math.min(Math.max((scrollY - vh * 1.1) / (vh * 0.9), 0), 1);

  const activeShipment = DEMO_SHIPMENTS[selectedCode] || DEMO_SHIPMENTS["MLT-2026-001"];

  const handleTrackSubmit = (e) => {
    e.preventDefault();
    const cleaned = trackingInput.trim().toUpperCase();
    if (DEMO_SHIPMENTS[cleaned]) {
      setSelectedCode(cleaned);
      setTrackError("");
    } else {
      setTrackError("Kayıt bulunamadı. Demo kodlar: MLT-2026-001, MLT-2026-002, MLT-2026-003");
    }
  };

  const handleLoginSubmit = (e) => {
    e.preventDefault();
    if (!loginEmail.trim()) return;
    setLoggedUser({
      name: loginEmail.includes("@") ? loginEmail.split("@")[0] : loginEmail,
      email: loginEmail,
    });
    setShowLoginModal(false);
    setLoginPassword("");
  };

  const jumpToTracking = (code) => {
    setTrackingInput(code);
    setSelectedCode(code);
    setTrackError("");
    const el = document.getElementById("kargo-takip");
    if (el) el.scrollIntoView({ behavior: "smooth" });
  };

  return (
    <div style={styles.page}>
      {/* Üst Menü */}
      <header style={styles.navbar}>
        <div style={styles.navLeft}>
          <div style={styles.logo}>
            <span style={styles.logoAccent}>M</span> MALATYA KARGO
          </div>
          <a href="#kargo-takip" style={styles.ctaBtn}>
            Kargo Takip
          </a>
        </div>
        <nav style={styles.navLinks}>
          <a href="#platform" style={styles.navLink}>Platform</a>
          <a href="#kargo-takip" style={styles.navLink}>Haritalı Takip</a>
          <a href="#takip" style={styles.navLink}>Özellikler</a>
          <a href="#odemeler" style={styles.navLink}>Ödemeler</a>
          {loggedUser ? (
            <button
              style={styles.userBadgeBtn}
              onClick={() => setLoggedUser(null)}
              title="Çıkış yapmak için tıkla"
            >
              👤 {loggedUser.name} (Çıkış)
            </button>
          ) : (
            <button
              style={styles.loginNavBtn}
              onClick={() => setShowLoginModal(true)}
            >
              Müşteri Girişi
            </button>
          )}
        </nav>
      </header>

      {/* MÜŞTERİ GİRİŞİ MODAL */}
      {showLoginModal && (
        <div style={styles.modalBackdrop} onClick={() => setShowLoginModal(false)}>
          <div style={styles.modalCard} onClick={(e) => e.stopPropagation()}>
            <div style={styles.modalHeader}>
              <div>
                <span style={styles.cardTag}>Müşteri Portalı</span>
                <h2 style={{ margin: "6px 0 0", fontSize: 24 }}>Müşteri Girişi</h2>
              </div>
              <button
                style={styles.closeBtn}
                onClick={() => setShowLoginModal(false)}
              >
                ✕
              </button>
            </div>
            <p style={{ color: "#94a3b8", fontSize: 13.5, marginTop: 8 }}>
              Gönderilerinizi yönetmek ve canlı haritada takip etmek için giriş yapın. (Demo modda herhangi bir e-posta/şifre ile giriş yapabilirsiniz.)
            </p>
            <form onSubmit={handleLoginSubmit} style={{ display: "grid", gap: 14, marginTop: 18 }}>
              <div>
                <label style={styles.label}>E-posta veya Telefon</label>
                <input
                  type="text"
                  required
                  placeholder="ornek@mail.com"
                  value={loginEmail}
                  onChange={(e) => setLoginEmail(e.target.value)}
                  style={styles.input}
                />
              </div>
              <div>
                <label style={styles.label}>Şifre</label>
                <input
                  type="password"
                  required
                  placeholder="••••••••"
                  value={loginPassword}
                  onChange={(e) => setLoginPassword(e.target.value)}
                  style={styles.input}
                />
              </div>
              <button type="submit" style={{ ...styles.ctaBtn, width: "100%", padding: "12px", textAlign: "center" }}>
                Giriş Yap
              </button>
            </form>
          </div>
        </div>
      )}

      {/* Sabit Arka Plan Neon Çizgileri */}
      <div style={styles.fixedBg}>
        <svg viewBox="0 0 1440 900" preserveAspectRatio="none" style={{ width: "100%", height: "100%" }}>
          <defs>
            <linearGradient id="orangeLine" x1="0%" y1="0%" x2="100%" y2="0%">
              <stop offset="0%" stopColor="#ff6a3d" stopOpacity="0.1" />
              <stop offset="50%" stopColor="#ff8a4c" stopOpacity="0.9" />
              <stop offset="100%" stopColor="#ffd166" stopOpacity="0.4" />
            </linearGradient>
            <linearGradient id="cyanLine" x1="0%" y1="0%" x2="100%" y2="0%">
              <stop offset="0%" stopColor="#38bdf8" stopOpacity="0.1" />
              <stop offset="60%" stopColor="#60a5fa" stopOpacity="0.85" />
              <stop offset="100%" stopColor="#e0f2fe" stopOpacity="0.5" />
            </linearGradient>
          </defs>

          <g style={{ transform: `translateX(${-lineShift * 0.4}px)` }}>
            <path d="M -100 720 Q 480 610 820 560 T 1650 860" fill="none" stroke="url(#orangeLine)" strokeWidth="2.5" />
            <path d="M -100 755 Q 520 650 860 595 T 1650 890" fill="none" stroke="url(#cyanLine)" strokeWidth="2" />
            <path d="M -100 790 Q 560 690 910 630 T 1650 930" fill="none" stroke="url(#orangeLine)" strokeWidth="1.5" opacity="0.7" />
            <path d="M -100 830 Q 600 730 960 665 T 1650 960" fill="none" stroke="url(#cyanLine)" strokeWidth="1.2" opacity="0.6" />
          </g>

          <g style={{ opacity: waveProgress, transition: "opacity 0.2s linear" }}>
            <path d={`M 0 650 C 260 650, 320 ${280 - waveProgress * 50}, 440 430 S 660 680, 900 580`} fill="none" stroke="#ff7a45" strokeWidth="2.5" />
            <path d={`M 0 675 C 240 675, 350 ${360 - waveProgress * 60}, 480 510 S 700 660, 980 610`} fill="none" stroke="#38bdf8" strokeWidth="2" />
            <path d={`M 0 695 C 290 695, 380 ${240 - waveProgress * 30}, 520 470 S 740 675, 1020 640`} fill="none" stroke="#ffffff" strokeWidth="1.2" opacity="0.65" />
          </g>
        </svg>
      </div>

      {/* BÖLÜM 1: HERO (Sticky - Kaydırdıkça tır sola gider) */}
      <section style={styles.heroTrack}>
        <div style={styles.heroSticky}>
          <div
            style={{
              ...styles.heroLeftText,
              opacity: Math.max(1 - heroProgress * 1.4, 0),
              transform: `translateY(${heroProgress * 40}px)`,
            }}
          >
            <p style={styles.heroDesc}>
              Gerçek zamanlı takip, otomasyon, genişleyen lojistik ağı ve dijital
              ödemelerle eşsiz operasyonel performans elde edin. Geleceğin kargo
              yönetimine katılın.
            </p>
            <div style={{ display: "flex", gap: 12, marginTop: 18 }}>
              <a href="#kargo-takip" style={styles.ctaBtn}>Kargomu Takip Et</a>
              <button style={styles.ghostBtn} onClick={() => setShowLoginModal(true)}>
                Müşteri Girişi
              </button>
            </div>
          </div>

          <div
            style={{
              ...styles.heroTitleWrap,
              opacity: Math.max(1 - heroProgress * 1.3, 0),
              transform: `translateX(${heroProgress * 60}px)`,
            }}
          >
            <h1 style={styles.heroTitle}>
              <span style={{ color: "#ff6337" }}>Birleşik</span> <br />
              Lojistik <br />
              Platformu
            </h1>
          </div>

          <div
            style={{
              ...styles.truckContainer,
              transform: `translate(-50%, -50%) translateX(${truckTranslateX}vw)`,
              opacity: truckOpacity,
            }}
          >
            <ProWireframeTruck
              wheelRotation={wheelRotation}
              activeHotspot={activeHotspot}
              setActiveHotspot={setActiveHotspot}
            />
          </div>

          <div
            style={{
              ...styles.scrollHint,
              opacity: Math.max(1 - heroProgress * 3, 0),
            }}
          >
            ↓ Kamyonu hareket ettirmek için aşağı kaydırın
          </div>
        </div>
      </section>

      {/* BÖLÜM 2: HARİTALI KARGO TAKİP SAYFASI */}
      <section id="kargo-takip" style={styles.trackingSection}>
        <div style={styles.trackingHeader}>
          <div>
            <span style={styles.cardTag}>Canlı Takip Merkezi</span>
            <h2 style={styles.sectionSubTitle}>Haritalı Kargo Takip</h2>
          </div>

          {/* Arama Kutusu */}
          <form onSubmit={handleTrackSubmit} style={styles.searchBar}>
            <input
              type="text"
              value={trackingInput}
              onChange={(e) => setTrackingInput(e.target.value)}
              placeholder="Takip No girin (ör. MLT-2026-001)"
              style={styles.searchInput}
            />
            <button type="submit" style={styles.ctaBtn}>Sorgula</button>
          </form>
        </div>

        {/* Hızlı Demo Butonları */}
        <div style={styles.demoChips}>
          <span style={{ color: "#94a3b8", fontSize: 13 }}>Hızlı Test:</span>
          {Object.keys(DEMO_SHIPMENTS).map((code) => (
            <button
              key={code}
              onClick={() => jumpToTracking(code)}
              style={{
                ...styles.chipBtn,
                borderColor: selectedCode === code ? "#ff6337" : "rgba(148,163,184,0.28)",
                color: selectedCode === code ? "#fff" : "#cbd5e1",
              }}
            >
              {code}
            </button>
          ))}
        </div>

        {trackError && <p style={{ color: "#fb7185", fontSize: 13.5, marginTop: 8 }}>{trackError}</p>}

        {/* Müşteri giriş yaptıysa kayıtlı kargolar paneli */}
        {loggedUser && (
          <div style={styles.customerPanel}>
            <div style={{ fontWeight: 600, fontSize: 14 }}>
              Hoş geldin, <span style={{ color: "#7dd3fc" }}>{loggedUser.name}</span> — Kayıtlı Gönderilerin ({Object.keys(DEMO_SHIPMENTS).length})
            </div>
            <div style={{ display: "flex", gap: 10, flexWrap: "wrap" }}>
              {Object.values(DEMO_SHIPMENTS).map((s) => (
                <button
                  key={s.code}
                  style={styles.chipBtn}
                  onClick={() => jumpToTracking(s.code)}
                >
                  {s.code} ({s.status})
                </button>
              ))}
            </div>
          </div>
        )}

        {/* Harita + Detay Kartı Grid */}
        <div style={styles.trackingGrid}>
          <TurkeyRouteMap shipment={activeShipment} />

          <div style={styles.glassCard}>
            <div style={styles.statusRow}>
              <span style={styles.cardTag}>{activeShipment.code}</span>
              <span style={styles.metricBadge}>{activeShipment.status}</span>
            </div>

            <h3 style={{ fontSize: 22, margin: "12px 0 6px" }}>
              {activeShipment.origin} → {activeShipment.destination}
            </h3>
            <p style={{ color: "#94a3b8", fontSize: 13.5, margin: "0 0 18px" }}>
              Alıcı: <strong style={{ color: "#e2e8f0" }}>{activeShipment.receiver}</strong> • Ağırlık: {activeShipment.weight}
            </p>

            <div style={styles.etaBox}>
              <span style={{ color: "#94a3b8", fontSize: 12 }}>Tahmini Teslimat</span>
              <strong style={{ color: "#ffd166", fontSize: 15 }}>{activeShipment.eta}</strong>
            </div>

            <div style={{ marginTop: 22, display: "grid", gap: 14 }}>
              {activeShipment.steps.map((step, i) => (
                <div key={i} style={styles.stepRow}>
                  <div
                    style={{
                      ...styles.stepDot,
                      background: step.done ? "#38bdf8" : "rgba(148,163,184,0.25)",
                      boxShadow: step.done ? "0 0 12px rgba(56,189,248,0.65)" : "none",
                    }}
                  />
                  <div>
                    <div style={{ fontWeight: 600, fontSize: 14, color: step.done ? "#f8fafc" : "#94a3b8" }}>
                      {step.title}
                    </div>
                    <div style={{ fontSize: 12.5, color: "#94a3b8" }}>
                      {step.loc} • {step.time}
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      </section>

      {/* BÖLÜM 3: PLATFORM TANITIMI */}
      <section id="platform" style={styles.section}>
        <div style={styles.rightColumn}>
          <p style={styles.bigLead}>
            <strong>Malatya Kargo</strong>; gerçek zamanlı görünürlük,
            otomasyon, şube ve araç yönetimi ile dijital ödemeleri tek çatı
            altında birleştiren yeni nesil bir lojistik platformudur. Mevcut
            işleyişinizi bozmadan günler içinde entegre edin.
          </p>
        </div>
      </section>

      {/* BÖLÜM 4: CANLI TAKİP & KPI KARTLARI */}
      <section id="takip" style={styles.section}>
        <div style={styles.cardsColumn}>
          {FEATURE_CARDS.map((card) => (
            <div key={card.title} style={styles.glassCard}>
              <span style={styles.cardTag}>{card.tag}</span>
              <h2 style={styles.cardTitle}>{card.title}</h2>
              <p style={styles.cardDesc}>{card.desc}</p>
              <div style={styles.cardFooter}>
                <span style={styles.metricBadge}>{card.metric}</span>
                <a href="#kargo-takip" style={{ ...styles.ghostBtn, textDecoration: "none" }}>
                  Haritada Gör
                </a>
              </div>
            </div>
          ))}
        </div>
      </section>

      {/* BÖLÜM 5: ANINDA ÖDEME */}
      <section id="odemeler" style={styles.section}>
        <div style={styles.splitRow}>
          <h2 style={styles.sectionBigTitle}>
            Platform İçi <br />
            Anında Ödemeler
          </h2>
          <div style={styles.glassCard}>
            <span style={styles.cardTag}>Dijital Cüzdan</span>
            <h3 style={styles.cardTitle}>Hızlı ve Güvenli Tahsilat</h3>
            <p style={styles.cardDesc}>
              Teslimat onaylandığı anda iş ortaklarınızla saniyeler içinde
              ödeme yapın veya tahsilat alın. Finansal belirsizlikleri ve uzun
              vade süreçlerini ortadan kaldırın.
            </p>
          </div>
        </div>
      </section>

      {/* BÖLÜM 6: ENTEGRASYON & ALT BİLGİ */}
      <section id="entegrasyon" style={styles.sectionFooter}>
        <div style={styles.splitRow}>
          <h2 style={styles.sectionBigTitle}>
            Kesintisiz <br />
            Entegrasyon
          </h2>
          <div style={styles.glassCard}>
            <h3 style={styles.cardTitle}>Mevcut Sistemlerle Uyumlu</h3>
            <p style={styles.cardDesc}>
              ERP, muhasebe ve şube yazılımlarınızı değiştirmeden API
              üzerinden Malatya Kargo altyapısına bağlanın.
            </p>
            <div style={styles.badgeGrid}>
              {["REST API", "ERP Bağlantısı", "E-Fatura", "SMS Bildirim"].map((b) => (
                <span key={b} style={styles.intBadge}>{b}</span>
              ))}
            </div>
          </div>
        </div>
        <footer style={styles.footer}>
          <span>© 2026 Malatya Kargo — Birleşik Lojistik Platformu</span>
          <span>Gizlilik Politikası • Kullanım Koşulları</span>
        </footer>
      </section>
    </div>
  );
}

const styles = {
  page: {
    minHeight: "100vh",
    background:
      "radial-gradient(circle at 60% 35%, #0a1b7a 0%, #030b38 50%, #02051c 100%)",
    color: "#f8fafc",
    fontFamily: "'Segoe UI', Inter, system-ui, sans-serif",
    overflowX: "clip",
    position: "relative",
  },
  fixedBg: { position: "fixed", inset: 0, zIndex: 0, pointerEvents: "none" },
  navbar: {
    position: "fixed",
    top: 0,
    left: 0,
    right: 0,
    zIndex: 40,
    display: "flex",
    justifyContent: "space-between",
    alignItems: "center",
    padding: "14px 36px",
    background: "rgba(3, 11, 56, 0.65)",
    backdropFilter: "blur(12px)",
    borderBottom: "1px solid rgba(148, 163, 184, 0.14)",
    flexWrap: "wrap",
    gap: 12,
  },
  navLeft: { display: "flex", alignItems: "center", gap: 18 },
  logo: { fontWeight: 800, fontSize: 17, letterSpacing: 1.5 },
  logoAccent: {
    display: "inline-block",
    padding: "2px 8px",
    marginRight: 6,
    borderRadius: 4,
    background: "linear-gradient(135deg, #ff6337, #ff4d4f)",
    color: "#fff",
  },
  ctaBtn: {
    background: "linear-gradient(135deg, #ff6337, #f97316)",
    color: "#fff",
    border: "none",
    padding: "9px 18px",
    borderRadius: 6,
    fontWeight: 600,
    cursor: "pointer",
    textDecoration: "none",
    fontSize: 14,
  },
  navLinks: { display: "flex", alignItems: "center", gap: 20, flexWrap: "wrap" },
  navLink: { color: "#cbd5e1", textDecoration: "none", fontSize: 14, fontWeight: 500 },
  loginNavBtn: {
    background: "rgba(56, 189, 248, 0.14)",
    color: "#e0f2fe",
    border: "1px solid rgba(56, 189, 248, 0.45)",
    padding: "8px 16px",
    borderRadius: 6,
    fontWeight: 600,
    cursor: "pointer",
    fontSize: 13.5,
  },
  userBadgeBtn: {
    background: "rgba(34, 197, 94, 0.16)",
    color: "#bbf7d0",
    border: "1px solid rgba(34, 197, 94, 0.4)",
    padding: "8px 14px",
    borderRadius: 999,
    fontWeight: 600,
    cursor: "pointer",
    fontSize: 13,
  },
  modalBackdrop: {
    position: "fixed",
    inset: 0,
    zIndex: 80,
    background: "rgba(2, 6, 23, 0.72)",
    backdropFilter: "blur(6px)",
    display: "flex",
    alignItems: "center",
    justifyContent: "center",
    padding: 20,
  },
  modalCard: {
    width: "min(430px, 100%)",
    background: "rgba(10, 20, 56, 0.96)",
    border: "1px solid rgba(96, 165, 250, 0.35)",
    borderRadius: 16,
    padding: 28,
    boxShadow: "0 24px 60px rgba(0,0,0,0.6)",
  },
  modalHeader: { display: "flex", justifyContent: "space-between", alignItems: "flex-start" },
  closeBtn: {
    background: "transparent",
    border: "none",
    color: "#94a3b8",
    fontSize: 20,
    cursor: "pointer",
  },
  label: { display: "block", fontSize: 13, color: "#cbd5e1", marginBottom: 6 },
  input: {
    width: "100%",
    boxSizing: "border-box",
    padding: "11px 14px",
    borderRadius: 8,
    border: "1px solid rgba(148,163,184,0.3)",
    background: "rgba(2, 6, 23, 0.65)",
    color: "#f8fafc",
    fontSize: 14,
    outline: "none",
  },
  heroTrack: { height: "165vh", position: "relative", zIndex: 2 },
  heroSticky: { position: "sticky", top: 0, height: "100vh", overflow: "hidden" },
  heroLeftText: { position: "absolute", left: "6%", bottom: "16%", maxWidth: 380, zIndex: 4 },
  heroDesc: { color: "#cbd5e1", lineHeight: 1.65, fontSize: 15.5, margin: 0 },
  heroTitleWrap: { position: "absolute", right: "6%", top: "18%", textAlign: "right", zIndex: 4 },
  heroTitle: { fontSize: "clamp(42px, 6vw, 84px)", fontWeight: 500, lineHeight: 1.02, margin: 0, letterSpacing: -1.5 },
  truckContainer: { position: "absolute", top: "52%", left: "50%", width: "min(860px, 82vw)", zIndex: 3, transition: "opacity 0.15s linear" },
  scrollHint: { position: "absolute", bottom: 24, left: "50%", transform: "translateX(-50%)", fontSize: 13, color: "#94a3b8" },
  trackingSection: {
    position: "relative",
    zIndex: 3,
    padding: "96px 7% 60px",
  },
  trackingHeader: {
    display: "flex",
    justifyContent: "space-between",
    alignItems: "flex-end",
    flexWrap: "wrap",
    gap: 20,
  },
  sectionSubTitle: { fontSize: "clamp(28px, 3.6vw, 44px)", margin: "6px 0 0", fontWeight: 600 },
  searchBar: { display: "flex", gap: 10, width: "min(440px, 100%)" },
  searchInput: {
    flex: 1,
    padding: "11px 14px",
    borderRadius: 8,
    border: "1px solid rgba(96, 165, 250, 0.35)",
    background: "rgba(3, 11, 56, 0.8)",
    color: "#f8fafc",
    fontSize: 14,
    outline: "none",
  },
  demoChips: { display: "flex", alignItems: "center", gap: 10, flexWrap: "wrap", marginTop: 16 },
  chipBtn: {
    background: "rgba(255,255,255,0.05)",
    border: "1px solid rgba(148,163,184,0.28)",
    color: "#cbd5e1",
    padding: "6px 12px",
    borderRadius: 999,
    fontSize: 12.5,
    cursor: "pointer",
  },
  customerPanel: {
    marginTop: 18,
    padding: "14px 18px",
    borderRadius: 12,
    background: "rgba(14, 116, 144, 0.2)",
    border: "1px solid rgba(56, 189, 248, 0.35)",
    display: "flex",
    justifyContent: "space-between",
    alignItems: "center",
    flexWrap: "wrap",
    gap: 12,
  },
  trackingGrid: {
    display: "grid",
    gridTemplateColumns: "minmax(300px, 1.45fr) minmax(290px, 1fr)",
    gap: 24,
    marginTop: 24,
    alignItems: "start",
  },
  mapWrapper: {
    background: "rgba(8, 17, 48, 0.78)",
    backdropFilter: "blur(14px)",
    border: "1px solid rgba(96, 165, 250, 0.28)",
    borderRadius: 16,
    overflow: "hidden",
    boxShadow: "0 20px 50px rgba(2, 6, 23, 0.5)",
  },
  mapHeader: {
    display: "flex",
    alignItems: "center",
    gap: 10,
    padding: "14px 18px",
    borderBottom: "1px solid rgba(148,163,184,0.16)",
    fontSize: 13.5,
    flexWrap: "wrap",
  },
  liveDot: {
    width: 9,
    height: 9,
    borderRadius: "50%",
    background: "#22c55e",
    boxShadow: "0 0 10px #22c55e",
    display: "inline-block",
  },
  mapPlate: { marginLeft: "auto", color: "#7dd3fc", fontSize: 12.5, fontWeight: 600 },
  statusRow: { display: "flex", justifyContent: "space-between", alignItems: "center", gap: 10 },
  etaBox: {
    padding: "12px 14px",
    borderRadius: 10,
    background: "rgba(255, 209, 102, 0.08)",
    border: "1px solid rgba(255, 209, 102, 0.25)",
    display: "flex",
    flexDirection: "column",
    gap: 4,
  },
  stepRow: { display: "flex", gap: 12, alignItems: "flex-start" },
  stepDot: { width: 11, height: 11, borderRadius: "50%", marginTop: 4, flexShrink: 0 },
  section: { position: "relative", zIndex: 2, minHeight: "80vh", display: "flex", alignItems: "center", padding: "80px 8%" },
  rightColumn: { marginLeft: "auto", maxWidth: 620 },
  bigLead: { fontSize: "clamp(24px, 2.8vw, 38px)", lineHeight: 1.38, fontWeight: 400, color: "#e2e8f0" },
  cardsColumn: { marginLeft: "auto", display: "flex", flexDirection: "column", gap: 28, width: "min(520px, 100%)" },
  glassCard: {
    background: "rgba(13, 25, 65, 0.68)",
    backdropFilter: "blur(16px)",
    border: "1px solid rgba(148, 163, 184, 0.22)",
    borderRadius: 14,
    padding: "28px",
    boxShadow: "0 20px 50px rgba(2, 6, 23, 0.45)",
  },
  cardTag: { fontSize: 12, textTransform: "uppercase", letterSpacing: 1.2, color: "#ff8a4c", fontWeight: 700 },
  cardTitle: { fontSize: 28, margin: "10px 0 12px", fontWeight: 500 },
  cardDesc: { color: "#cbd5e1", lineHeight: 1.65, fontSize: 15, margin: 0 },
  cardFooter: { display: "flex", justifyContent: "space-between", alignItems: "center", marginTop: 22 },
  metricBadge: { fontSize: 12.5, color: "#7dd3fc", background: "rgba(56, 189, 248, 0.14)", padding: "5px 11px", borderRadius: 999, fontWeight: 600 },
  ghostBtn: { background: "rgba(255,255,255,0.06)", color: "#f8fafc", border: "1px solid rgba(255,255,255,0.22)", padding: "8px 16px", borderRadius: 6, cursor: "pointer", fontSize: 14 },
  splitRow: { display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(290px, 1fr))", gap: 40, width: "100%", alignItems: "center" },
  sectionBigTitle: { fontSize: "clamp(36px, 5vw, 68px)", lineHeight: 1.05, fontWeight: 500, margin: 0 },
  badgeGrid: { display: "flex", flexWrap: "wrap", gap: 10, marginTop: 20 },
  intBadge: { padding: "8px 14px", borderRadius: 8, background: "rgba(255,255,255,0.08)", border: "1px solid rgba(148,163,184,0.25)", fontSize: 13, fontWeight: 600 },
  sectionFooter: { position: "relative", zIndex: 2, padding: "90px 8% 36px" },
  footer: { marginTop: 72, paddingTop: 24, borderTop: "1px solid rgba(148,163,184,0.18)", display: "flex", justifyContent: "space-between", flexWrap: "wrap", gap: 12, color: "#94a3b8", fontSize: 13 },
};