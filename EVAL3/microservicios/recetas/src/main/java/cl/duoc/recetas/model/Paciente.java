package cl.duoc.recetas.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "pacientes")
public class Paciente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "n_paciente", nullable = false, length = 80)
    private String nPaciente;

    @Column(name = "a_paciente", nullable = false, length = 80)
    private String aPaciente;

    @Column(name = "f_nacimiento")
    private LocalDate fNacimiento;

    @Column(name = "f_registro", nullable = false)
    private LocalDateTime fRegistro;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Sexo sexo;

    @Column(nullable = false, unique = true, length = 15)
    private String rut;

    @Column(length = 120)
    private String email;

    @Column(length = 20)
    private String telefono;
}
