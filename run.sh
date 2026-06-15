#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT_DIR"

BACKEND_DIR="$ROOT_DIR/backend/tigo-sports-store-api"
FRONTEND_DIR="$ROOT_DIR/frontend/tigo-sports-store-web"
LOG_DIR="$ROOT_DIR/.run"
BACKEND_PID=""
FRONTEND_PID=""

log() { printf '\n[%s] %s\n' "$(date +%H:%M:%S)" "$*"; }

require_cmd() {
  if ! command -v "$1" >/dev/null 2>&1; then
    echo "Error: falta '$1'. Instálalo y vuelve a ejecutar ./run.sh" >&2
    exit 1
  fi
}

load_env() {
  set -a
  # shellcheck disable=SC1091
  source "$ROOT_DIR/.env"
  set +a
}

ensure_env_file() {
  if [[ ! -f "$ROOT_DIR/.env" ]]; then
    log "Creando .env desde .env.example..."
    cp "$ROOT_DIR/.env.example" "$ROOT_DIR/.env"
  fi

  load_env

  if [[ -z "${JWT_SECRET:-}" ]]; then
    log "Generando JWT_SECRET..."
    if command -v openssl >/dev/null 2>&1; then
      JWT_SECRET="$(openssl rand -base64 64 | tr -d '\n')"
    else
      JWT_SECRET="$(date +%s)-$(uuidgen 2>/dev/null || echo random-secret)"
    fi
    printf '\nJWT_SECRET=%s\n' "$JWT_SECRET" >> "$ROOT_DIR/.env"
    load_env
  fi
}

container_exists() {
  docker container inspect "$1" >/dev/null 2>&1
}

container_running() {
  [[ "$(docker inspect -f '{{.State.Running}}' "$1" 2>/dev/null || echo false)" == "true" ]]
}

start_existing_container() {
  local name="$1"
  if container_exists "$name" && ! container_running "$name"; then
    log "Iniciando contenedor existente: $name"
    docker start "$name" >/dev/null
  fi
}

start_docker_services() {
  start_existing_container "tigo-sports-store-db"
  start_existing_container "tigo-sports-store-mail"

  local db_exists=false mail_exists=false
  container_exists "tigo-sports-store-db" && db_exists=true
  container_exists "tigo-sports-store-mail" && mail_exists=true

  if $db_exists && $mail_exists; then
    log "Contenedores Docker reutilizados."
    return
  fi

  local services=()
  $db_exists || services+=(mysql)
  $mail_exists || services+=(mailpit)

  if ! docker compose up -d "${services[@]}"; then
    log "Conflicto de nombres. Recreando contenedores..."
    docker rm -f tigo-sports-store-db tigo-sports-store-mail 2>/dev/null || true
    docker compose up -d
  fi
}

mysql_ping() {
  docker compose exec -T mysql mysqladmin ping -h localhost --silent >/dev/null 2>&1 \
    || docker exec tigo-sports-store-db mysqladmin ping -h localhost --silent >/dev/null 2>&1
}

wait_for_mysql() {
  log "Esperando MySQL..."
  local attempts=0
  until mysql_ping; do
    attempts=$((attempts + 1))
    if [[ $attempts -ge 30 ]]; then
      echo "Error: MySQL no respondió a tiempo." >&2
      exit 1
    fi
    sleep 2
  done
  log "MySQL listo."
}

wait_for_url() {
  local url="$1"
  local label="$2"
  local pid="${3:-}"
  local attempts=0
  until curl -sf "$url" >/dev/null 2>&1; do
    if [[ -n "$pid" ]] && ! kill -0 "$pid" 2>/dev/null; then
      echo "Error: $label se detuvo antes de iniciar. Revisa $LOG_DIR/backend.log" >&2
      tail -n 25 "$LOG_DIR/backend.log" >&2 || true
      exit 1
    fi
    attempts=$((attempts + 1))
    if [[ $attempts -ge 60 ]]; then
      echo "Error: $label no respondió en $url" >&2
      if [[ -f "$LOG_DIR/backend.log" ]]; then
        tail -n 25 "$LOG_DIR/backend.log" >&2 || true
      fi
      exit 1
    fi
    sleep 2
  done
  log "$label listo."
}

apply_db_migrations() {
  log "Aplicando migraciones de BD..."
  local password="${DB_PASSWORD:-root}"
  local database="${DB_NAME:-tigo_sports_store}"
  for migration in "$ROOT_DIR"/database/migrations/*.sql; do
    [[ -f "$migration" ]] || continue
    docker exec -i tigo-sports-store-db \
      mysql -u"${DB_USER:-root}" -p"$password" "$database" <"$migration"
  done
}

cleanup() {
  log "Deteniendo backend y frontend..."
  [[ -n "$BACKEND_PID" ]] && kill "$BACKEND_PID" 2>/dev/null || true
  [[ -n "$FRONTEND_PID" ]] && kill "$FRONTEND_PID" 2>/dev/null || true
  wait "$BACKEND_PID" 2>/dev/null || true
  wait "$FRONTEND_PID" 2>/dev/null || true
}

trap cleanup EXIT INT TERM

main() {
  require_cmd docker
  require_cmd java
  require_cmd node
  require_cmd npm
  require_cmd curl

  ensure_env_file
  mkdir -p "$LOG_DIR"

  log "Levantando MySQL y Mailpit (Docker)..."
  start_docker_services
  wait_for_mysql
  apply_db_migrations

  if [[ ! -d "$FRONTEND_DIR/node_modules" ]]; then
    log "Instalando dependencias del frontend..."
    (cd "$FRONTEND_DIR" && npm install)
  fi

  log "Iniciando backend Spring Boot..."
  (
    cd "$BACKEND_DIR"
    ./gradlew bootRun --quiet
  ) >"$LOG_DIR/backend.log" 2>&1 &
  BACKEND_PID=$!

  wait_for_url "http://localhost:${SERVER_PORT:-8080}/v3/api-docs" "Backend" "$BACKEND_PID"

  log "Iniciando frontend React..."
  (
    cd "$FRONTEND_DIR"
    export VITE_API_URL="${VITE_API_URL:-http://localhost:8080}"
    npm run dev -- --host
  ) >"$LOG_DIR/frontend.log" 2>&1 &
  FRONTEND_PID=$!

  wait_for_url "http://localhost:5173" "Frontend"

  cat <<EOF

========================================
  Tigo Sports Store — en ejecución
========================================
  App:      http://localhost:5173
  API:      http://localhost:${SERVER_PORT:-8080}
  Swagger:  http://localhost:${SERVER_PORT:-8080}/swagger-ui/index.html
  Mailpit:  http://localhost:8025
  Logs:     $LOG_DIR/backend.log
            $LOG_DIR/frontend.log

  Ctrl+C para detener backend y frontend.
  Docker sigue activo (docker compose down para apagar todo).
========================================

EOF

  wait "$BACKEND_PID" "$FRONTEND_PID"
}

main "$@"
