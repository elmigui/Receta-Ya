package cl.duoc.inventario.repository;

import cl.duoc.inventario.model.Inventario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InventarioRepository extends JpaRepository<Inventario, Long> {

    Optional<Inventario> findByMedicamentoIdAndSucursalId(Long medicamentoId, Long sucursalId);

    boolean existsByMedicamentoIdAndSucursalId(Long medicamentoId, Long sucursalId);

    List<Inventario> findBySucursalId(Long sucursalId);
}
