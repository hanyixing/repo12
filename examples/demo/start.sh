#!/usr/bin/env bash
#
# start.sh — build and start the jfinal-demo stack (app + mysql + redis).
#
# Usage:
#   ./start.sh [env]          env = dev|test|prod   (default: prod)
#   APP_ENV=test ./start.sh   same, via environment variable
#
# Note: "dev" targets localhost DB/redis and is intended for running outside a
# container; inside the compose network use "prod" (default) or "test".
set -euo pipefail
cd "$(dirname "$0")"

APP_ENV="${1:-${APP_ENV:-prod}}"
export APP_ENV

echo ">> Starting jfinal-demo stack (APP_ENV=${APP_ENV})"
docker compose up -d --build

echo
echo ">> Services:"
docker compose ps

echo
echo ">> App will be reachable at http://localhost:8080/  (health: /health)"
echo ">> Follow logs with:  docker compose logs -f app"
