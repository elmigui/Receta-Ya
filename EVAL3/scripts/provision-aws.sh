#!/usr/bin/env bash
# Aprovisiona la cola SQS del sistema (idempotente) e imprime URL y ARN.
# Uso: ./scripts/provision-aws.sh
set -euo pipefail

REGION="${AWS_REGION:-us-east-1}"
QUEUE_NAME="${QUEUE_NAME:-recetaya-reservas}"

# Si la cola ya existe, create-queue falla; se ignora.
aws sqs create-queue --queue-name "$QUEUE_NAME" --region "$REGION" \
  --attributes VisibilityTimeout=60 >/dev/null 2>&1 || true

QUEUE_URL=$(aws sqs get-queue-url --queue-name "$QUEUE_NAME" --region "$REGION" --query QueueUrl --output text)
QUEUE_ARN=$(aws sqs get-queue-attributes --queue-url "$QUEUE_URL" --attribute-names QueueArn --region "$REGION" --query 'Attributes.QueueArn' --output text)

echo "SQS_QUEUE_URL=$QUEUE_URL"
echo "SQS_QUEUE_ARN=$QUEUE_ARN"
