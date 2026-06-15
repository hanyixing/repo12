#!/usr/bin/env bash
# ============================================================
# start.sh - Start the JFinal demo application
# ============================================================
# Usage:
#   ./scripts/start.sh              # Docker mode, dev env (default)
#   ./scripts/start.sh docker prod  # Docker mode, prod env
#   ./scripts/start.sh local dev    # Local JAR mode, dev env
# ============================================================
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
MODE="${1:-docker}"
PROFILE="${2:-dev}"

case "$MODE" in
  docker)
    echo "Starting JFinal demo in Docker mode (env=$PROFILE)..."
    cd "$PROJECT_ROOT"
    APP_ENV="$PROFILE" docker compose up -d --build
    echo ""
    echo "Application is starting at http://localhost:8080"
    echo "Health check: curl http://localhost:8080/health"
    ;;
  local)
    echo "Starting JFinal demo in local mode (env=$PROFILE)..."
    JAR="$PROJECT_ROOT/examples/demo/target/app.jar"
    if [ ! -f "$JAR" ]; then
      echo "Building app.jar..."
      (cd "$PROJECT_ROOT" && mvn install -DskipTests -q)
      (cd "$PROJECT_ROOT/examples/demo" && mvn clean package -DskipTests -q)
    fi
    APP_ENV="$PROFILE" java -jar "$JAR"
    ;;
  *)
    echo "Usage: $0 [docker|local] [dev|test|prod]"
    echo ""
    echo "Modes:"
    echo "  docker  - Start via docker compose (default)"
    echo "  local   - Start via local java -jar"
    echo ""
    echo "Environments:"
    echo "  dev     - Local development (default)"
    echo "  test    - Test environment"
    echo "  prod    - Production environment"
    exit 1
    ;;
esac
