#!/usr/bin/env bash
#
# stop.sh — stop the jfinal-demo stack.
#
# Usage:
#   ./stop.sh             stop containers, KEEP data volumes
#   ./stop.sh --clean     also remove named volumes (DESTROYS mysql/redis data)
set -euo pipefail
cd "$(dirname "$0")"

CLEAN=0
for arg in "$@"; do
  if [ "$arg" = "--clean" ]; then CLEAN=1; fi
done

if [ "$CLEAN" = "1" ]; then
  echo ">> Stopping and REMOVING volumes (this deletes mysql/redis data)"
  docker compose down -v
else
  echo ">> Stopping (data volumes preserved; pass --clean to also remove them)"
  docker compose down
fi

echo ">> Done."
