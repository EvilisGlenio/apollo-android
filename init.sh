#!/usr/bin/env bash
# bash init.sh       -> compila o app (debug) e os testes de UI, e roda os testes de unidade
# Testes de UI (precisam de emulador): ./gradlew connectedDebugAndroidTest
# bash init.sh stop  -> para o daemon do Gradle
set -euo pipefail
cd "$(dirname "$0")"
if [ "${1:-}" = "stop" ]; then
  ./gradlew --stop
  exit 0
fi
if ! ./gradlew --console=plain assembleDebug assembleDebugAndroidTest testDebugUnitTest; then
  echo "init.sh: FALHOU. Veja app/build/reports/tests/testDebugUnitTest/index.html" >&2
  exit 1
fi
echo "init.sh: build e testes ok"
