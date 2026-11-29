package cl.duoc.recetas.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "sucursales")
public class Sucursal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "n_sucursal", nullable = false, length = 100)
    private String nSucursal;

    @Column(length = 200)
    private String direccion;

    @Column(name = "f_apertura")
    private LocalDate fApertura;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoSucursal estado;
}
