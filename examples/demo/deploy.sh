#!/usr/bin/env bash
#
# deploy.sh — guarded deploy of the jfinal-demo stack for a chosen environment.
#
# Usage:
#   ./deploy.sh <dev|test|prod> [--yes]
#
#   <env>     selects application-<env>.yml at runtime (APP_ENV)
#   --yes     skip the interactive confirmation for prod
#
# Behaviour:
#   - builds the image and starts the stack with the selected APP_ENV
#   - waits for the /health endpoint to report ready
#   - on failure: prints recent app logs and exits non-zero
set -euo pipefail
cd "$(dirname "$0")"

usage() {
  echo "Usage: $0 <dev|test|prod> [--yes]" >&2
  exit 2
}

ENV_NAME="${1:-}"
case "${ENV_NAME}" in
  dev|test|prod) ;;
  *) usage ;;
esac

AUTO_YES=0
if [ "${2:-}" = "--yes" ]; then AUTO_YES=1; fi

# Extra guard for prod deploys.
if [ "${ENV_NAME}" = "prod" ] && [ "${AUTO_YES}" != "1" ]; then
  printf "Deploy to PROD? [y/N] "
  read -r answer
  case "${answer}" in
    y|Y|yes|YES) ;;
    *) echo "Aborted."; exit 1 ;;
  esac
fi

export APP_ENV="${ENV_NAME}"

echo ">> Building and starting stack (APP_ENV=${ENV_NAME}) ..."
docker compose up -d --build

HEALTH_URL="http://localhost:8080/health"
echo ">> Waiting for ${HEALTH_URL} ..."
ok=0
for _ in $(seq 1 45); do
  if curl -fsS "${HEALTH_URL}" >/dev/null 2>&1; then
    ok=1
    break
  fi
  sleep 2
done

if [ "${ok}" = "1" ]; then
  echo ">> Health check passed. Deploy of '${ENV_NAME}' succeeded."
  echo
  docker compose ps
else
  echo "!! Health check FAILED for '${ENV_NAME}'. Recent app logs:" >&2
  docker compose logs --tail=60 app || true
  exit 1
fi
