package cl.duoc.RecetaYa.service;

import cl.duoc.RecetaYa.model.Rol;
import cl.duoc.RecetaYa.repository.RolRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RolService {

    private final RolRepository rolRepository;

    public RolService(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    public List<Rol> listar() {
        return rolRepository.findAll();
    }
}
