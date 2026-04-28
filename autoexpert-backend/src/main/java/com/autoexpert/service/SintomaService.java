package com.autoexpert.service;

import com.autoexpert.dto.SintomaDtos.*;
import com.autoexpert.exception.BadRequestException;
import com.autoexpert.exception.NotFoundException;
import com.autoexpert.model.Sintoma;
import com.autoexpert.repository.SintomaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SintomaService {

    private final SintomaRepository sintomaRepository;

    public List<SintomaResponse> listar() {
        return sintomaRepository.findAllByOrderByOrdenAscIdAsc()
                .stream().map(SintomaService::toResponse).toList();
    }

    public SintomaResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Transactional
    public SintomaResponse crear(SintomaRequest req) {
        if (sintomaRepository.existsByCodigo(req.codigo())) {
            throw new BadRequestException("Ya existe un sintoma con ese codigo");
        }
        Sintoma s = Sintoma.builder()
                .codigo(req.codigo())
                .nombre(req.nombre())
                .descripcion(req.descripcion())
                .categoria(req.categoria())
                .orden(req.orden() != null ? req.orden() : 0)
                .build();
        return toResponse(sintomaRepository.save(s));
    }

    @Transactional
    public SintomaResponse actualizar(Long id, SintomaRequest req) {
        Sintoma s = buscar(id);
        if (!s.getCodigo().equals(req.codigo()) && sintomaRepository.existsByCodigo(req.codigo())) {
            throw new BadRequestException("Ya existe un sintoma con ese codigo");
        }
        s.setCodigo(req.codigo());
        s.setNombre(req.nombre());
        s.setDescripcion(req.descripcion());
        s.setCategoria(req.categoria());
        if (req.orden() != null) s.setOrden(req.orden());
        return toResponse(sintomaRepository.save(s));
    }

    @Transactional
    public void eliminar(Long id) {
        sintomaRepository.delete(buscar(id));
    }

    private Sintoma buscar(Long id) {
        return sintomaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Sintoma " + id + " no encontrado"));
    }

    public static SintomaResponse toResponse(Sintoma s) {
        return new SintomaResponse(s.getId(), s.getCodigo(), s.getNombre(),
                s.getDescripcion(), s.getCategoria(), s.getOrden());
    }
}
