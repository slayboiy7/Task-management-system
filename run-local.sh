#!/usr/bin/env bash
set -euo pipefail

cd -- "$(dirname -- "${BASH_SOURCE[0]}")"

usage() {
  cat <<'EOF'
Использование: ./run-local.sh <команда>
  db         Запустить PostgreSQL и дождаться его готовности
  backend    Запустить Spring Boot
  frontend   Запустить Vite после npm ci
  stop-db    Остановить PostgreSQL с сохранением данных
EOF
}

case "${1:---help}" in
  db)       exec docker compose up --detach --wait db ;;
  backend)  exec ./mvnw spring-boot:run ;;
  frontend) exec npm --prefix task-management-frontend run dev -- --strictPort ;;
  stop-db)  exec docker compose stop db ;;
  -h|--help) usage ;;
  *) usage >&2; exit 2 ;;
esac
