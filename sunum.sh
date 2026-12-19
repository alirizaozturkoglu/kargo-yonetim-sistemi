#!/usr/bin/env bash
# Projeyi sunum için başlatır. İlk çalıştırmada rastgele giriş bilgileri üretir.
set -euo pipefail
cd "$(dirname "$0")"

if [ ! -f .env ]; then
  (
    umask 077
    {
      echo "KARGO_ILK_YONETICI_KULLANICI_ADI=admin"
      echo "KARGO_ILK_YONETICI_SIFRE=Kg7$(openssl rand -hex 6)"
      echo "KARGO_JWT_GIZLI_ANAHTAR=$(openssl rand -base64 32)"
    } > .env
  )
fi

docker compose up -d --build

echo "Backend bekleniyor..."
for _ in $(seq 90); do
  # Girişsiz istekte 401 gelmesi, arayüzün backend'e ulaştığını gösterir.
  if [ "$(curl -s -o /dev/null -w '%{http_code}' http://localhost:5173/api/subeler)" = "401" ]; then
    echo
    echo "Hazır. Arayüz: 5173 portu (Codespaces'te Ports sekmesi)"
    grep -E '^KARGO_ILK_YONETICI_' .env
    exit 0
  fi
  sleep 1
done
echo "Backend açılmadı. Ayrıntı: docker compose logs backend" >&2
exit 1
