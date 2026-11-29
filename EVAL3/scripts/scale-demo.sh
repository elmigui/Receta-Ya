#!/usr/bin/env bash
# Demuestra escalabilidad horizontal en Docker Swarm.
# Uso: ./scripts/scale-demo.sh [REPLICAS_RECETAS] [REPLICAS_INVENTARIO]
set -euo pipefail

RECETAS="${1:-3}"
INVENTARIO="${2:-2}"

echo "Escalando recetas=$RECETAS e inventario=$INVENTARIO ..."
docker service scale "recetaya_recetas=$RECETAS" "recetaya_inventario=$INVENTARIO"

echo
docker service ls
