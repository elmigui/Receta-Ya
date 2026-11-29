#!/usr/bin/env bash
# Crea una API HTTP de Amazon API Gateway que reenvía todo al gateway de la EC2.
# Uso: ./scripts/create-api-gateway.sh <IP_PUBLICA_EC2>
set -euo pipefail

EC2_IP="${1:?Uso: $0 <IP_PUBLICA_EC2>}"
REGION="${AWS_REGION:-us-east-1}"
API_NAME="${API_NAME:-recetaya-api}"

echo "Creando API HTTP $API_NAME ..."
API_ID=$(aws apigatewayv2 create-api \
  --name "$API_NAME" \
  --protocol-type HTTP \
  --region "$REGION" \
  --query ApiId --output text)

echo "Creando integración HTTP_PROXY hacia http://$EC2_IP:8080/{proxy} ..."
INTEGRATION_ID=$(aws apigatewayv2 create-integration \
  --api-id "$API_ID" \
  --integration-type HTTP_PROXY \
  --integration-method ANY \
  --integration-uri "http://$EC2_IP:8080/{proxy}" \
  --payload-format-version 1.0 \
  --region "$REGION" \
  --query IntegrationId --output text)

aws apigatewayv2 create-route \
  --api-id "$API_ID" \
  --route-key "ANY /{proxy+}" \
  --target "integrations/$INTEGRATION_ID" \
  --region "$REGION" >/dev/null

ROOT_INTEGRATION_ID=$(aws apigatewayv2 create-integration \
  --api-id "$API_ID" \
  --integration-type HTTP_PROXY \
  --integration-method ANY \
  --integration-uri "http://$EC2_IP:8080/" \
  --payload-format-version 1.0 \
  --region "$REGION" \
  --query IntegrationId --output text)

aws apigatewayv2 create-route \
  --api-id "$API_ID" \
  --route-key "ANY /" \
  --target "integrations/$ROOT_INTEGRATION_ID" \
  --region "$REGION" >/dev/null

aws apigatewayv2 create-stage \
  --api-id "$API_ID" \
  --stage-name '$default' \
  --auto-deploy \
  --region "$REGION" >/dev/null 2>&1 || true

ENDPOINT=$(aws apigatewayv2 get-api --api-id "$API_ID" --region "$REGION" --query ApiEndpoint --output text)

echo
echo "API_ID=$API_ID"
echo "INVOKE_URL=$ENDPOINT"
echo
echo "Prueba:"
echo "  curl -i $ENDPOINT/"
echo "  curl -s -X POST $ENDPOINT/auth/login -H 'Content-Type: application/json' -d '{\"username\":\"admin\",\"password\":\"1234\"}'"
