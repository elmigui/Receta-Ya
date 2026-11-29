package cl.duoc.recetas.dto;

import cl.duoc.recetas.model.EstadoSucursal;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record SucursalRequest(
        @NotBlank(message = "El nombre de la sucursal es obligatorio") String nSucursal,
        String direccion,
        LocalDate fApertura,
        EstadoSucursal estado
) {
}
