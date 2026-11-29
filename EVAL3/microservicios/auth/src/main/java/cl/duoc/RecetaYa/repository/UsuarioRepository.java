package cl.duoc.RecetaYa.repository;

import cl.duoc.RecetaYa.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    @Query("select u from Usuario u where u.nUsuario = :nUsuario")
    Optional<Usuario> findByNUsuario(@Param("nUsuario") String nUsuario);

    @Query("select case when count(u) > 0 then true else false end from Usuario u where u.nUsuario = :nUsuario")
    boolean existsByNUsuario(@Param("nUsuario") String nUsuario);

    boolean existsByEmail(String email);

    boolean existsByRut(String rut);
}
