package cl.duoc.RecetaYa.controller;

import cl.duoc.RecetaYa.dto.LoginRequest;
import cl.duoc.RecetaYa.service.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserDetailsService usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthController(UserDetailsService usuarios,
                          PasswordEncoder encoder,
                          JwtService jwtService) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public Map<String, String> login(@Valid @RequestBody LoginRequest request) {
        try {
            UserDetails user = usuarios.loadUserByUsername(request.username());

            if (!encoder.matches(request.password(), user.getPassword())) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
            }

            if (!user.isEnabled()) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "El usuario está inactivo o bloqueado");
            }

            List<String> roles = user.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList();

            return Map.of(
                    "token", jwtService.generarToken(user.getUsername(), roles),
                    "tipo", "Bearer"
            );
        } catch (UsernameNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
        }
    }
}
