# Lambda `recetaya-reserva-consumer`

Función serverless Java 21 que consume mensajes de Amazon SQS y llama al endpoint
interno de Inventario para procesar la reserva de stock.

## Flujo

```
Recetas --(SQS)--> recetaya-reservas --(trigger)--> Lambda --(HTTP POST)-->
Inventario /api/v1/reservas/procesar
```

## Variables de entorno

| Variable | Obligatoria | Ejemplo |
|---|---|---|
| `INVENTARIO_URL` | Sí | `http://IP_PUBLICA_EC2:8080` |

## Handler

```
cl.duoc.lambda.ReservaConsumerHandler::handleRequest
```

## Compilar

Desde la raíz del repositorio:

```bash
./microservicios/recetas/mvnw -q -B -f lambda/reserva-consumer/pom.xml clean package
```

Genera `lambda/reserva-consumer/target/reserva-consumer.jar` (JAR con dependencias).

## Desplegar

```bash
INVENTARIO_URL=http://IP_PUBLICA_EC2:8080 ./scripts/deploy-lambda.sh
```

El script crea o actualiza la función, configura `INVENTARIO_URL`, usa `LabRole`
por defecto y conecta el trigger SQS.

## Probar

```bash
aws logs tail /aws/lambda/recetaya-reserva-consumer --since 10m --follow
```

Al emitir una receta debe aparecer una línea como:

```
SQS->Inventario messageId=... recetaId=... status=200 body={"reservasProcesadas":1}
```

## Reintentos

Si Inventario no responde o devuelve HTTP >= 300, el handler lanza una excepción.
SQS no elimina el mensaje y lo reintenta según la política de la cola. Si el
inventario no está disponible temporalmente, la solicitud permanece en la cola.
