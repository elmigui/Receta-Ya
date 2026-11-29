package cl.duoc.recetas.repository;

import cl.duoc.recetas.model.Receta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecetaRepository extends JpaRepository<Receta, Long> {

    boolean existsByCodigo(String codigo);
}
