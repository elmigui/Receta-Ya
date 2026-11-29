package cl.duoc.inventario.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "medicamentos")
public class Medicamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "n_medicamento", nullable = false, unique = true, length = 120)
    private String nMedicamento;

    @Column(length = 300)
    private String descripcion;

    private String farmaceutica;

    @Column(precision = 12, scale = 2)
    private BigDecimal precio;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private EstadoMedicamento estado;
}
