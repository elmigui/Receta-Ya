package cl.duoc.recetas.service;

import cl.duoc.recetas.dto.SucursalRequest;
import cl.duoc.recetas.model.EstadoSucursal;
import cl.duoc.recetas.model.Sucursal;
import cl.duoc.recetas.repository.SucursalRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SucursalService {

    private final SucursalRepository sucursalRepository;

    public SucursalService(SucursalRepository sucursalRepository) {
        this.sucursalRepository = sucursalRepository;
    }

    @Transactional(readOnly = true)
    public List<Sucursal> listar() {
        return sucursalRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Sucursal buscar(Long id) {
        return obtener(id);
    }

    @Transactional
    public Sucursal crear(SucursalRequest datos) {
        Sucursal sucursal = new Sucursal();
        sucursal.setNSucursal(datos.nSucursal());
        sucursal.setDireccion(datos.direccion());
        sucursal.setFApertura(datos.fApertura());
        sucursal.setEstado(datos.estado() != null ? datos.estado() : EstadoSucursal.ACTIVA);

        return sucursalRepository.save(sucursal);
    }

    @Transactional
    public Sucursal actualizar(Long id, SucursalRequest datos) {
        Sucursal sucursal = obtener(id);

        sucursal.setNSucursal(datos.nSucursal());
        sucursal.setDireccion(datos.direccion());
        sucursal.setFApertura(datos.fApertura());
        if (datos.estado() != null) {
            sucursal.setEstado(datos.estado());
        }

        return sucursalRepository.save(sucursal);
    }

    @Transactional
    public void eliminar(Long id) {
        Sucursal sucursal = obtener(id);
        sucursalRepository.delete(sucursal);
    }

    private Sucursal obtener(Long id) {
        return sucursalRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Sucursal no encontrada"));
    }
}
