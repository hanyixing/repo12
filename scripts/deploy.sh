#!/usr/bin/env bash
# ============================================================
# deploy.sh - Build and deploy JFinal framework + demo app
# ============================================================
# Usage:
#   ./scripts/deploy.sh                 # Build only (no publish)
#   ./scripts/deploy.sh 5.2.8           # Build + tag + publish to Maven Central
#
# Prerequisites for Maven Central publish:
#   - ~/.m2/settings.xml configured with server id "jfinal"
#   - GPG key available for artifact signing
# ============================================================
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
TAG="${1:-}"

echo "=========================================="
echo " JFinal Deploy Script"
echo "=========================================="

echo ""
echo "=== Step 1: Build JFinal framework ==="
cd "$PROJECT_ROOT"
mvn clean install -DskipTests

echo ""
echo "=== Step 2: Build demo application ==="
cd "$PROJECT_ROOT/examples/demo"
mvn clean package -DskipTests
echo "Demo JAR: $PROJECT_ROOT/examples/demo/target/app.jar"

echo ""
echo "=== Step 3: Docker build & tag ==="
cd "$PROJECT_ROOT"
docker compose build
if [ -n "$TAG" ]; then
  IMAGE_NAME="jfinal-demo"
  docker tag "${IMAGE_NAME}-app:latest" "${IMAGE_NAME}:${TAG}"
  docker tag "${IMAGE_NAME}-app:latest" "${IMAGE_NAME}:latest"
  echo "Tagged: ${IMAGE_NAME}:${TAG}"
  echo "Tagged: ${IMAGE_NAME}:latest"
fi

if [ -n "$TAG" ]; then
  echo ""
  echo "=== Step 4: Publish framework to Maven Central ==="
  echo "Publishing version: $TAG"
  echo "Requires: Sonatype credentials + GPG key in ~/.m2/settings.xml"
  cd "$PROJECT_ROOT"
  mvn clean deploy -DskipTests
  echo "Published to Maven Central."
fi

echo ""
echo "=========================================="
echo " Deploy complete!"
echo "=========================================="
