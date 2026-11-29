package cl.duoc.recetas.dto;

import cl.duoc.recetas.model.Sexo;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record PacienteRequest(
        @NotBlank(message = "El nombre del paciente es obligatorio") String nPaciente,
        @NotBlank(message = "El apellido del paciente es obligatorio") String aPaciente,
        LocalDate fNacimiento,
        Sexo sexo,
        @NotBlank(message = "El RUT es obligatorio") String rut,
        @Email(message = "El email no tiene un formato válido") String email,
        String telefono
) {
}
