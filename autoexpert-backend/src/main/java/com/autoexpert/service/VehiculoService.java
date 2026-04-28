package com.autoexpert.service;

import com.autoexpert.dto.VehiculoDtos.*;
import com.autoexpert.exception.BadRequestException;
import com.autoexpert.exception.NotFoundException;
import com.autoexpert.model.Usuario;
import com.autoexpert.model.Vehiculo;
import com.autoexpert.repository.UsuarioRepository;
import com.autoexpert.repository.VehiculoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VehiculoService {

    private final VehiculoRepository vehiculoRepository;
    private final UsuarioRepository usuarioRepository;

    public List<VehiculoResponse> listar() {
        return vehiculoRepository.findAll().stream().map(this::toResponse).toList();
    }

    public VehiculoResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Transactional
    public VehiculoResponse crear(VehiculoRequest req) {
        if (vehiculoRepository.existsByPlaca(req.placa())) {
            throw new BadRequestException("Ya existe un vehiculo con esa placa");
        }
        Usuario actual = usuarioActual();
        if (actual == null) {
            throw new BadRequestException("No se pudo identificar el usuario autenticado");
        }
        Vehiculo v = Vehiculo.builder()
                .placa(req.placa())
                .marca(req.marca())
                .modelo(req.modelo())
                .anio(req.anio())
                .kilometraje(req.kilometraje())
                .propietario(req.propietario())
                .usuario(actual)
                .build();
        return toResponse(vehiculoRepository.save(v));
    }

    @Transactional
    public VehiculoResponse actualizar(Long id, VehiculoRequest req) {
        Vehiculo v = buscar(id);
        if (!v.getPlaca().equals(req.placa()) && vehiculoRepository.existsByPlaca(req.placa())) {
            throw new BadRequestException("Ya existe un vehiculo con esa placa");
        }
        v.setPlaca(req.placa());
        v.setMarca(req.marca());
        v.setModelo(req.modelo());
        v.setAnio(req.anio());
        v.setKilometraje(req.kilometraje());
        v.setPropietario(req.propietario());
        return toResponse(vehiculoRepository.save(v));
    }

    @Transactional
    public void eliminar(Long id) {
        vehiculoRepository.delete(buscar(id));
    }

    public Vehiculo buscar(Long id) {
        return vehiculoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Vehiculo " + id + " no encontrado"));
    }

    private Usuario usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return null;
        return usuarioRepository.findByEmail(auth.getName()).orElse(null);
    }

    private VehiculoResponse toResponse(Vehiculo v) {
        return new VehiculoResponse(v.getId(), v.getPlaca(), v.getMarca(), v.getModelo(),
                v.getAnio(), v.getKilometraje(), v.getPropietario(),
                v.getUsuario() != null ? v.getUsuario().getId() : null,
                v.getFechaRegistro());
    }
}
