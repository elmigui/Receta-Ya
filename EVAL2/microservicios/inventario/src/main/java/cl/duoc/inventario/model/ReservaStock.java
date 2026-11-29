package cl.duoc.inventario.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "reservas_stock")
public class ReservaStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoReserva estado;

    @Column(name = "f_solicitud", nullable = false)
    private LocalDateTime fSolicitud;

    @Column(name = "f_procesamiento")
    private LocalDateTime fProcesamiento;

    @Column(name = "id_receta", nullable = false)
    private Long recetaId;

    @Column(name = "id_sucursal")
    private Long sucursalId;

    @OneToMany(mappedBy = "reserva", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<DetalleReserva> detalles = new ArrayList<>();

    public void agregarDetalle(DetalleReserva detalle) {
        detalle.setReserva(this);
        this.detalles.add(detalle);
    }
}
