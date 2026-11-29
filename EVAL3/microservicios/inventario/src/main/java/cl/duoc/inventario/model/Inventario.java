package cl.duoc.inventario.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "inventarios",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_inventario_medicamento_sucursal",
                columnNames = {"id_medicamento", "id_sucursal"}
        )
)
public class Inventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "stock_disponible", nullable = false)
    private Integer stockDisponible;

    @Column(name = "stock_reservado", nullable = false)
    private Integer stockReservado;

    @Column(name = "id_medicamento", nullable = false)
    private Long medicamentoId;

    @Column(name = "id_sucursal", nullable = false)
    private Long sucursalId;
}
