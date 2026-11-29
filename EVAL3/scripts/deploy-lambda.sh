#!/usr/bin/env bash
# Compila y despliega la Lambda Java, y la conecta a la cola SQS.
# Uso: INVENTARIO_URL=http://IP_EC2:8080 ./scripts/deploy-lambda.sh
set -euo pipefail

cd "$(dirname "$0")/.."

REGION="${AWS_REGION:-us-east-1}"
QUEUE_NAME="${QUEUE_NAME:-recetaya-reservas}"
FUNCTION_NAME="${FUNCTION_NAME:-recetaya-reserva-consumer}"
INVENTARIO_URL="${INVENTARIO_URL:?Define INVENTARIO_URL, por ejemplo http://IP_EC2:8080}"
ROLE_ARN="${ROLE_ARN:-arn:aws:iam::$(aws sts get-caller-identity --query Account --output text):role/LabRole}"

QUEUE_URL=$(aws sqs get-queue-url --queue-name "$QUEUE_NAME" --region "$REGION" --query QueueUrl --output text)
QUEUE_ARN=$(aws sqs get-queue-attributes --queue-url "$QUEUE_URL" --attribute-names QueueArn --region "$REGION" --query 'Attributes.QueueArn' --output text)

echo "Compilando Lambda ..."
chmod +x microservicios/recetas/mvnw
./microservicios/recetas/mvnw -q -B -f lambda/reserva-consumer/pom.xml clean package
JAR="lambda/reserva-consumer/target/reserva-consumer.jar"

if aws lambda get-function --function-name "$FUNCTION_NAME" --region "$REGION" >/dev/null 2>&1; then
  echo "Actualizando función existente ..."
  aws lambda update-function-code \
    --function-name "$FUNCTION_NAME" \
    --zip-file "fileb://$JAR" \
    --region "$REGION" >/dev/null
  aws lambda wait function-updated --function-name "$FUNCTION_NAME" --region "$REGION"
  aws lambda update-function-configuration \
    --function-name "$FUNCTION_NAME" \
    --timeout 20 \
    --memory-size 256 \
    --environment "Variables={INVENTARIO_URL=$INVENTARIO_URL}" \
    --region "$REGION" >/dev/null
else
  echo "Creando función ..."
  aws lambda create-function \
    --function-name "$FUNCTION_NAME" \
    --runtime java21 \
    --handler cl.duoc.lambda.ReservaConsumerHandler::handleRequest \
    --role "$ROLE_ARN" \
    --zip-file "fileb://$JAR" \
    --timeout 20 \
    --memory-size 256 \
    --environment "Variables={INVENTARIO_URL=$INVENTARIO_URL}" \
    --region "$REGION" >/dev/null
fi

echo "Conectando trigger SQS (si ya existe, se ignora) ..."
aws lambda create-event-source-mapping \
  --function-name "$FUNCTION_NAME" \
  --event-source-arn "$QUEUE_ARN" \
  --batch-size 1 \
  --enabled \
  --region "$REGION" >/dev/null 2>&1 || true

echo
aws lambda get-function --function-name "$FUNCTION_NAME" --region "$REGION" \
  --query 'Configuration.[FunctionName,Runtime,LastModified,State]' --output table
