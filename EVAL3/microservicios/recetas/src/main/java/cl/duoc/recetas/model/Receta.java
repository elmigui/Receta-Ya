package cl.duoc.recetas.model;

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
@Table(name = "recetas")
public class Receta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "f_emision", nullable = false)
    private LocalDateTime fEmision;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoReceta estado;

    @Column(length = 300)
    private String observacion;

    @Column(nullable = false, unique = true, length = 40)
    private String codigo;

    @Column(name = "id_medico", nullable = false)
    private Long idMedico;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_paciente", nullable = false)
    private Paciente paciente;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_sucursal", nullable = false)
    private Sucursal sucursal;

    @OneToMany(mappedBy = "receta", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<DetalleReceta> detalles = new ArrayList<>();

    public void agregarDetalle(DetalleReceta detalle) {
        detalle.setReceta(this);
        this.detalles.add(detalle);
    }
}
