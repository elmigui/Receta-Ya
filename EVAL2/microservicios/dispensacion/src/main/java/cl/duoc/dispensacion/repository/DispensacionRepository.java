package cl.duoc.dispensacion.repository;

import cl.duoc.dispensacion.model.Dispensacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DispensacionRepository extends JpaRepository<Dispensacion, Long> {
}
