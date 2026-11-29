#!/usr/bin/env bash
# Prueba rápida del gateway y del flujo de autenticación.
# Uso: ./scripts/smoke-test.sh [URL_BASE]
set -euo pipefail

BASE="${1:-http://127.0.0.1:8080}"
BASE="${BASE%/}"

echo "1) Gateway: $BASE/"
curl -fsS "$BASE/" && echo

echo "2) Health auth: $BASE/actuator/health"
curl -fsS "$BASE/actuator/health" && echo

echo "3) Login admin"
curl -fsS -X POST "$BASE/auth/login" \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"1234"}' && echo

echo "OK"
