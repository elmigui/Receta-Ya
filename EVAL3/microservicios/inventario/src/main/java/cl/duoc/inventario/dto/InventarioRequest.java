package cl.duoc.inventario.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record InventarioRequest(
        @NotNull(message = "El medicamento es obligatorio") Long medicamentoId,
        @NotNull(message = "La sucursal es obligatoria") Long sucursalId,
        @NotNull(message = "El stock disponible es obligatorio")
        @Min(value = 0, message = "El stock disponible no puede ser negativo") Integer stockDisponible,
        @Min(value = 0, message = "El stock reservado no puede ser negativo") Integer stockReservado
) {
}
