package cl.duoc.recetas.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record RecetaRequest(
        @NotNull(message = "El paciente es obligatorio") Long idPaciente,
        @NotNull(message = "La sucursal es obligatoria") Long idSucursal,
        @NotNull(message = "El médico es obligatorio") Long idMedico,
        String observacion,
        @NotEmpty(message = "La receta debe tener al menos un medicamento")
        List<@Valid DetalleRecetaRequest> detalles
) {
}
