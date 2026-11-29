package cl.duoc.RecetaYa.dto;

import cl.duoc.RecetaYa.model.EstadoUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UsuarioRequest(
        @NotBlank(message = "El nombre de usuario es obligatorio") String nUsuario,
        @NotBlank(message = "El apellido es obligatorio") String aUsuario,
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato válido") String email,
        String password,
        @NotBlank(message = "El RUT es obligatorio") String rut,
        @NotNull(message = "El rol es obligatorio") Long idRol,
        EstadoUsuario estado
) {
}
