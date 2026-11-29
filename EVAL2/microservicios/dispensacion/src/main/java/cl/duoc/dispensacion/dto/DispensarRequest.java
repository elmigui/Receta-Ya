package cl.duoc.dispensacion.dto;

import jakarta.validation.constraints.NotNull;

public record DispensarRequest(
        @NotNull(message = "La receta es obligatoria") Long recetaId,
        @NotNull(message = "El farmacéutico es obligatorio") Long idFarmaceutico
) {
}
