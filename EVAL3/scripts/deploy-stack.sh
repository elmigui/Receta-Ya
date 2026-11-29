#!/usr/bin/env bash
# Despliega el stack en el Swarm actual.
# Uso: ./scripts/deploy-stack.sh
set -euo pipefail

cd "$(dirname "$0")/.."

if [ -f .env ]; then
  set -a
  # shellcheck disable=SC1091
  . ./.env
  set +a
fi

docker stack deploy -c docker-stack.yml recetaya --with-registry-auth

echo
docker stack services recetaya
