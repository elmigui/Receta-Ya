package cl.duoc.recetas.service;

import cl.duoc.recetas.model.DetalleReceta;
import cl.duoc.recetas.model.Receta;
import cl.duoc.recetas.model.ReservaStock;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;

@Service
public class ReservaEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(ReservaEventPublisher.class);

    private final String queueUrl;
    private final SqsClient sqsClient;

    public ReservaEventPublisher(@Value("${app.sqs.queue-url:}") String queueUrl,
                                 @Value("${app.sqs.region:us-east-1}") String region) {
        this.queueUrl = queueUrl == null ? "" : queueUrl.trim();
        this.sqsClient = this.queueUrl.isBlank()
                ? null
                : SqsClient.builder().region(Region.of(region)).build();
    }

    public void publicar(Receta receta, ReservaStock reserva) {
        if (sqsClient == null) {
            log.info("SQS_QUEUE_URL no configurada; la reserva de la receta {} queda para el procesador local",
                    receta.getId());
            return;
        }

        // El mensaje solo contiene números, por lo que se construye sin dependencias extra.
        StringBuilder body = new StringBuilder();
        body.append("{\"evento\":\"RECETA_EMITIDA\"")
                .append(",\"recetaId\":").append(receta.getId())
                .append(",\"reservaId\":").append(reserva.getId())
                .append(",\"sucursalId\":").append(receta.getSucursal().getId())
                .append(",\"detalles\":[");

        boolean primero = true;
        for (DetalleReceta detalle : receta.getDetalles()) {
            if (!primero) {
                body.append(',');
            }
            primero = false;
            body.append("{\"medicamentoId\":").append(detalle.getMedicamentoId())
                    .append(",\"cantidad\":").append(detalle.getCantidad())
                    .append('}');
        }
        body.append("]}");

        final String mensaje = body.toString();
        final Long recetaId = receta.getId();

        // Se publica después del commit para que la Lambda encuentre la reserva en la base.
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    enviar(mensaje, recetaId);
                }
            });
        } else {
            enviar(mensaje, recetaId);
        }
    }

    private void enviar(String mensaje, Long recetaId) {
        try {
            String messageId = sqsClient.sendMessage(request -> request
                    .queueUrl(queueUrl)
                    .messageBody(mensaje)).messageId();

            log.info("Receta {} publicada en SQS (messageId={})", recetaId, messageId);
        } catch (Exception e) {
            log.warn("No se pudo publicar la receta {} en SQS; la reserva queda para el procesador local: {}",
                    recetaId, e.getMessage());
        }
    }

    @PreDestroy
    public void cerrar() {
        if (sqsClient != null) {
            sqsClient.close();
        }
    }
}
