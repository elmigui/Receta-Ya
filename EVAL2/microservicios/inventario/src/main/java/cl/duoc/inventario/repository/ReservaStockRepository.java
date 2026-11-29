package cl.duoc.inventario.repository;

import cl.duoc.inventario.model.EstadoReserva;
import cl.duoc.inventario.model.ReservaStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReservaStockRepository extends JpaRepository<ReservaStock, Long> {

    @Query("select r from ReservaStock r where r.estado = :estado order by r.fSolicitud asc")
    List<ReservaStock> buscarPorEstado(@Param("estado") EstadoReserva estado);
}
