package cl.duoc.inventario.dto;

import cl.duoc.inventario.model.EstadoMedicamento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record MedicamentoRequest(
        @NotBlank(message = "El nombre del medicamento es obligatorio") String nMedicamento,
        String descripcion,
        String farmaceutica,
        @NotNull(message = "El precio es obligatorio")
        @PositiveOrZero(message = "El precio no puede ser negativo") BigDecimal precio,
        EstadoMedicamento estado
) {
}
