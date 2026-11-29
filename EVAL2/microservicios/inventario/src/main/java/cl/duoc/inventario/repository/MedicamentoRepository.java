package cl.duoc.inventario.repository;

import cl.duoc.inventario.model.Medicamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MedicamentoRepository extends JpaRepository<Medicamento, Long> {

    @Query("select case when count(m) > 0 then true else false end from Medicamento m where m.nMedicamento = :nMedicamento")
    boolean existsByNMedicamento(@Param("nMedicamento") String nMedicamento);
}
