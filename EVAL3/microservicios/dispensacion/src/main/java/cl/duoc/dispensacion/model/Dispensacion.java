package cl.duoc.dispensacion.model;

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
@Table(name = "dispensaciones")
public class Dispensacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "f_dispensacion", nullable = false)
    private LocalDateTime fDispensacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoDispensacion estado;

    @Column(name = "id_receta", nullable = false)
    private Long recetaId;

    @Column(name = "id_farmaceutico", nullable = false)
    private Long idFarmaceutico;

    @OneToMany(mappedBy = "dispensacion", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<DetalleDispensacion> detalles = new ArrayList<>();

    public void agregarDetalle(DetalleDispensacion detalle) {
        detalle.setDispensacion(this);
        this.detalles.add(detalle);
    }
}
