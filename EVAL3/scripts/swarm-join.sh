#!/usr/bin/env bash
# Une esta EC2 como worker al cluster Swarm.
# Uso: ./scripts/swarm-join.sh <IP_MANAGER> <TOKEN_WORKER> [IP_PRIVADA_WORKER]
set -euo pipefail

MANAGER_IP="${1:?Uso: $0 <IP_MANAGER> <TOKEN_WORKER> [IP_WORKER]}"
TOKEN="${2:?Falta el token de worker}"
WORKER_IP="${3:-$(hostname -I | awk '{print $1}')}"

echo "Uniendo $WORKER_IP al manager $MANAGER_IP ..."
docker swarm join --token "$TOKEN" --advertise-addr "$WORKER_IP" "$MANAGER_IP:2377"

echo
echo "Verifica desde el manager con: docker node ls"
