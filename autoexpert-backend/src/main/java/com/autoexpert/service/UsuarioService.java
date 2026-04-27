package com.autoexpert.service;

import com.autoexpert.dto.UsuarioDtos.*;
import com.autoexpert.exception.BadRequestException;
import com.autoexpert.exception.NotFoundException;
import com.autoexpert.model.Rol;
import com.autoexpert.model.Usuario;
import com.autoexpert.repository.RolRepository;
import com.autoexpert.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream().map(this::toResponse).toList();
    }

    public UsuarioResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioUpdateRequest req) {
        Usuario u = buscar(id);
        if (!u.getEmail().equals(req.email()) && usuarioRepository.existsByEmail(req.email())) {
            throw new BadRequestException("El email ya esta registrado");
        }
        Rol rol = rolRepository.findByNombre(req.rol().toUpperCase())
                .orElseThrow(() -> new BadRequestException("Rol invalido"));
        u.setNombre(req.nombre());
        u.setEmail(req.email());
        u.setRol(rol);
        if (req.activo() != null) u.setActivo(req.activo());
        return toResponse(usuarioRepository.save(u));
    }

    @Transactional
    public void eliminar(Long id) {
        Usuario u = buscar(id);
        usuarioRepository.delete(u);
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario " + id + " no encontrado"));
    }

    private UsuarioResponse toResponse(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(),
                u.getRol().getNombre(), u.getActivo(), u.getFechaCreacion(),
                u.getFechaActualizacion());
    }
}
