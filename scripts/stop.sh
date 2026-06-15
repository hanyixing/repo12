#!/usr/bin/env bash
# ============================================================
# stop.sh - Stop the JFinal demo application
# ============================================================
# Usage:
#   ./scripts/stop.sh           # Stop Docker services (default)
#   ./scripts/stop.sh local     # Stop local java process
# ============================================================
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
MODE="${1:-docker}"

case "$MODE" in
  docker)
    echo "Stopping Docker services..."
    cd "$PROJECT_ROOT"
    docker compose down
    echo "Docker services stopped."
    ;;
  local)
    echo "Stopping local JFinal demo process..."
    PID=$(pgrep -f "java.*app.jar" || true)
    if [ -n "$PID" ]; then
      kill "$PID"
      echo "Stopped local process (PID=$PID)."
    else
      echo "No local app process found."
    fi
    ;;
  *)
    echo "Usage: $0 [docker|local]"
    exit 1
    ;;
esac
