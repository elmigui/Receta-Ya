package cl.duoc.dispensacion.dto;

import cl.duoc.dispensacion.model.EstadoDispensacion;
import jakarta.validation.constraints.NotNull;

public record DispensacionEstadoRequest(
        @NotNull(message = "El estado es obligatorio") EstadoDispensacion estado
) {
}
