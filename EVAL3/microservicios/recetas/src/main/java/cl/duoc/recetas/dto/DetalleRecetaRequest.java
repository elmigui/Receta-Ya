package cl.duoc.recetas.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record DetalleRecetaRequest(
        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser mayor que cero") Integer cantidad,
        String indicaciones,
        @NotNull(message = "El medicamento es obligatorio") Long medicamentoId
) {
}
