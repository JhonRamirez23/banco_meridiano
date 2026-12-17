#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT_DIR"

for command_name in docker node npm; do
  if ! command -v "$command_name" >/dev/null 2>&1; then
    printf 'Falta el comando requerido: %s\n' "$command_name" >&2
    exit 1
  fi
done

if ! docker compose version >/dev/null 2>&1; then
  printf 'Docker Compose no está disponible. Inicia Docker Desktop e inténtalo de nuevo.\n' >&2
  exit 1
fi

if [[ ! -f backend/.env ]]; then
  cp backend/.env.example backend/.env
  printf 'Se creó backend/.env desde la plantilla local.\n'
fi

if [[ ! -d frontend/node_modules ]]; then
  printf 'Instalando dependencias del frontend...\n'
  (cd frontend && npm ci)
fi

COMPOSE=(docker compose --env-file "$ROOT_DIR/backend/.env" -f "$ROOT_DIR/backend/compose.yaml")
COMPOSE_STARTED=0

cleanup() {
  local exit_code=$?
  trap - EXIT

  if [[ "$COMPOSE_STARTED" -eq 1 ]]; then
    printf '\nDeteniendo API y PostgreSQL (se conserva el volumen)...\n'
    "${COMPOSE[@]}" down || printf 'No se pudieron detener los servicios automáticamente.\n' >&2
  fi

  exit "$exit_code"
}
trap cleanup EXIT

COMPOSE_STARTED=1
"${COMPOSE[@]}" up --build -d

printf '\nAPI:       http://localhost:8080\n'
printf 'Frontend:  http://localhost:4200\n'
printf 'Presiona Ctrl+C para detener Angular y los contenedores.\n\n'

cd frontend
export NG_ALLOWED_HOSTS='localhost,127.0.0.1'
npm start -- --host 0.0.0.0
