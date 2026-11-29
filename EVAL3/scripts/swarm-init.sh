#!/usr/bin/env bash
# Inicializa el nodo manager del cluster Docker Swarm.
# Uso: ./scripts/swarm-init.sh [IP_PRIVADA_MANAGER]
set -euo pipefail

MANAGER_IP="${1:-$(hostname -I | awk '{print $1}')}"

echo "Inicializando Swarm en $MANAGER_IP ..."
docker swarm init --advertise-addr "$MANAGER_IP"

echo
echo "Nodos del cluster:"
docker node ls

echo
echo "Comando para unir un worker (cópialo y ejecútalo en la EC2 worker):"
docker swarm join-token worker
