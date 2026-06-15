#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT_DIR"

echo "Deteniendo contenedores del proyecto..."
docker compose down --remove-orphans 2>/dev/null || true

# Por si quedaron contenedores huérfanos con el mismo nombre
docker rm -f tigo-sports-store-db tigo-sports-store-mail 2>/dev/null || true

echo "Listo. Backend/frontend se detienen con Ctrl+C en ./run.sh"
