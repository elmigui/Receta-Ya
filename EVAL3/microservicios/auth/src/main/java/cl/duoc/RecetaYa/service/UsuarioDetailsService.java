package cl.duoc.RecetaYa.service;

import cl.duoc.RecetaYa.model.EstadoUsuario;
import cl.duoc.RecetaYa.model.Usuario;
import cl.duoc.RecetaYa.repository.UsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByNUsuario(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        String autoridad = "ROLE_" + usuario.getRol().getNRol().toUpperCase();

        return User.builder()
                .username(usuario.getNUsuario())
                .password(usuario.getPasswordHash())
                .authorities(List.of(new SimpleGrantedAuthority(autoridad)))
                .disabled(usuario.getEstado() != EstadoUsuario.ACTIVO)
                .build();
    }
}
