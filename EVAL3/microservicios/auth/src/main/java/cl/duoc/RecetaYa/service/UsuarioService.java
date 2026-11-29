package cl.duoc.RecetaYa.service;

import cl.duoc.RecetaYa.dto.UsuarioRequest;
import cl.duoc.RecetaYa.dto.UsuarioResponse;
import cl.duoc.RecetaYa.model.EstadoUsuario;
import cl.duoc.RecetaYa.model.Rol;
import cl.duoc.RecetaYa.model.Usuario;
import cl.duoc.RecetaYa.repository.RolRepository;
import cl.duoc.RecetaYa.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          RolRepository rolRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream()
                .map(UsuarioResponse::from)
                .toList();
    }

    public UsuarioResponse buscar(Long id) {
        return UsuarioResponse.from(obtener(id));
    }

    public UsuarioResponse crear(UsuarioRequest datos) {
        if (datos.password() == null || datos.password().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La contraseña es obligatoria");
        }
        if (usuarioRepository.existsByNUsuario(datos.nUsuario())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un usuario con ese nombre de usuario");
        }
        if (usuarioRepository.existsByEmail(datos.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un usuario con ese email");
        }
        if (usuarioRepository.existsByRut(datos.rut())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un usuario con ese RUT");
        }

        Usuario nuevo = new Usuario();
        nuevo.setNUsuario(datos.nUsuario());
        nuevo.setAUsuario(datos.aUsuario());
        nuevo.setFRegistro(LocalDateTime.now());
        nuevo.setEmail(datos.email());
        nuevo.setPasswordHash(passwordEncoder.encode(datos.password()));
        nuevo.setRut(datos.rut());
        nuevo.setEstado(datos.estado() != null ? datos.estado() : EstadoUsuario.ACTIVO);
        nuevo.setRol(obtenerRol(datos.idRol()));

        return UsuarioResponse.from(usuarioRepository.save(nuevo));
    }

    public UsuarioResponse actualizar(Long id, UsuarioRequest datos) {
        Usuario existente = obtener(id);

        if (!existente.getNUsuario().equals(datos.nUsuario())
                && usuarioRepository.existsByNUsuario(datos.nUsuario())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un usuario con ese nombre de usuario");
        }
        if (!existente.getEmail().equals(datos.email())
                && usuarioRepository.existsByEmail(datos.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un usuario con ese email");
        }
        if (!existente.getRut().equals(datos.rut())
                && usuarioRepository.existsByRut(datos.rut())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un usuario con ese RUT");
        }

        existente.setNUsuario(datos.nUsuario());
        existente.setAUsuario(datos.aUsuario());
        existente.setEmail(datos.email());
        existente.setRut(datos.rut());
        if (datos.password() != null && !datos.password().isBlank()) {
            existente.setPasswordHash(passwordEncoder.encode(datos.password()));
        }
        if (datos.estado() != null) {
            existente.setEstado(datos.estado());
        }
        existente.setRol(obtenerRol(datos.idRol()));

        return UsuarioResponse.from(usuarioRepository.save(existente));
    }

    public void eliminar(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        }
        usuarioRepository.deleteById(id);
    }

    private Usuario obtener(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    private Rol obtenerRol(Long idRol) {
        return rolRepository.findById(idRol)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Rol no encontrado"));
    }
}
