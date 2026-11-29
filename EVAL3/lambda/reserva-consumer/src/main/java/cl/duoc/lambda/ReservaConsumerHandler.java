package cl.duoc.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Consumidor serverless: recibe el mensaje de SQS y llama al endpoint interno
 * de Inventario para procesar la reserva de stock.
 *
 * Variable de entorno requerida: INVENTARIO_URL (ej. http://IP_EC2:8080).
 */
public class ReservaConsumerHandler implements RequestHandler<SQSEvent, String> {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    @Override
    public String handleRequest(SQSEvent event, Context context) {
        String inventarioUrl = System.getenv("INVENTARIO_URL");
        if (inventarioUrl == null || inventarioUrl.isBlank()) {
            throw new IllegalStateException("Falta la variable INVENTARIO_URL");
        }

        String base = inventarioUrl.endsWith("/")
                ? inventarioUrl.substring(0, inventarioUrl.length() - 1)
                : inventarioUrl;

        for (SQSEvent.SQSMessage message : event.getRecords()) {
            String body = message.getBody();
            long recetaId = -1;

            try {
                JsonNode json = MAPPER.readTree(body);
                recetaId = json.path("recetaId").asLong(-1);

                HttpRequest request = HttpRequest.newBuilder(URI.create(base + "/api/v1/reservas/procesar"))
                        .timeout(Duration.ofSeconds(15))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(body))
                        .build();

                HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());

                context.getLogger().log(String.format(
                        "SQS->Inventario messageId=%s recetaId=%s status=%s body=%s",
                        message.getMessageId(), recetaId, response.statusCode(), response.body()));

                if (response.statusCode() >= 300) {
                    throw new IllegalStateException("Inventario respondió HTTP " + response.statusCode());
                }
            } catch (Exception e) {
                context.getLogger().log(String.format(
                        "ERROR messageId=%s recetaId=%s detalle=%s",
                        message.getMessageId(), recetaId, e.getMessage()));
                // Se relanza para que SQS reintente el mensaje.
                throw new RuntimeException(e);
            }
        }

        return "OK";
    }
}
