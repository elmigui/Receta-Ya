package cl.duoc.RecetaYa.config;

import cl.duoc.RecetaYa.model.EstadoUsuario;
import cl.duoc.RecetaYa.model.Rol;
import cl.duoc.RecetaYa.model.Usuario;
import cl.duoc.RecetaYa.repository.RolRepository;
import cl.duoc.RecetaYa.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.demo.password}")
    private String adminPassword;

    public DataInitializer(RolRepository rolRepository,
                           UsuarioRepository usuarioRepository,
                           PasswordEncoder passwordEncoder) {
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Rol rolAdmin = crearRol("ADMIN", "Administrador del sistema");
        crearRol("MEDICO", "Emite recetas médicas");
        crearRol("FARMACEUTICO", "Consulta recetas y realiza dispensaciones");

        if (!usuarioRepository.existsByNUsuario("admin")) {
            Usuario admin = new Usuario();
            admin.setNUsuario("admin");
            admin.setAUsuario("Sistema");
            admin.setFRegistro(LocalDateTime.now());
            admin.setEmail("admin@recetaya.cl");
            admin.setPasswordHash(passwordEncoder.encode(adminPassword));
            admin.setRut("11.111.111-1");
            admin.setEstado(EstadoUsuario.ACTIVO);
            admin.setRol(rolAdmin);
            usuarioRepository.save(admin);
        }
    }

    private Rol crearRol(String nombre, String descripcion) {
        return rolRepository.findByNRol(nombre).orElseGet(() -> {
            Rol rol = new Rol();
            rol.setNRol(nombre);
            rol.setDescripcion(descripcion);
            return rolRepository.save(rol);
        });
    }
}
