package cl.duoc.RecetaYa.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "roles")
public class Rol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "n_rol", nullable = false, unique = true, length = 50)
    private String nRol;

    @Column(length = 200)
    private String descripcion;
}
