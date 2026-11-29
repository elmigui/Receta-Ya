package cl.duoc.RecetaYa.dto;

import cl.duoc.RecetaYa.model.Usuario;

import java.time.LocalDateTime;

public record UsuarioResponse(
        Long id,
        String nUsuario,
        String aUsuario,
        LocalDateTime fRegistro,
        String email,
        String rut,
        String estado,
        String rol
) {

    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNUsuario(),
                usuario.getAUsuario(),
                usuario.getFRegistro(),
                usuario.getEmail(),
                usuario.getRut(),
                usuario.getEstado() != null ? usuario.getEstado().name() : null,
                usuario.getRol() != null ? usuario.getRol().getNRol() : null
        );
    }
}
