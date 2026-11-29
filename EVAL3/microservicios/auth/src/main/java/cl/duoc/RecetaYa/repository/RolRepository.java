package cl.duoc.RecetaYa.repository;

import cl.duoc.RecetaYa.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Long> {

    @Query("select r from Rol r where r.nRol = :nRol")
    Optional<Rol> findByNRol(@Param("nRol") String nRol);

    @Query("select case when count(r) > 0 then true else false end from Rol r where r.nRol = :nRol")
    boolean existsByNRol(@Param("nRol") String nRol);
}
