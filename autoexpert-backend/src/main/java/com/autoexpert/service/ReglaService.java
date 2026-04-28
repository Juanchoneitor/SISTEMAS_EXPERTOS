package com.autoexpert.service;

import com.autoexpert.dto.ReglaDtos.*;
import com.autoexpert.exception.NotFoundException;
import com.autoexpert.model.Regla;
import com.autoexpert.model.Sintoma;
import com.autoexpert.repository.ReglaRepository;
import com.autoexpert.repository.SintomaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ReglaService {

    private final ReglaRepository reglaRepository;
    private final SintomaRepository sintomaRepository;

    public List<ReglaResponse> listar() {
        return reglaRepository.findAll().stream().map(this::toResponse).toList();
    }

    public ReglaResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Transactional
    public ReglaResponse crear(ReglaRequest req) {
        Regla r = new Regla();
        aplicar(r, req);
        return toResponse(reglaRepository.save(r));
    }

    @Transactional
    public ReglaResponse actualizar(Long id, ReglaRequest req) {
        Regla r = buscar(id);
        aplicar(r, req);
        return toResponse(reglaRepository.save(r));
    }

    @Transactional
    public void eliminar(Long id) {
        reglaRepository.delete(buscar(id));
    }

    private void aplicar(Regla r, ReglaRequest req) {
        r.setNombre(req.nombre());
        r.setDescripcion(req.descripcion());
        r.setDiagnostico(req.diagnostico());
        r.setRecomendacion(req.recomendacion());
        r.setPrioridad(req.prioridad() != null ? req.prioridad() : 1);
        r.setActiva(req.activa() != null ? req.activa() : true);
        Set<Sintoma> sintomas = new HashSet<>(sintomaRepository.findAllById(req.sintomaIds()));
        if (sintomas.size() != req.sintomaIds().size()) {
            throw new NotFoundException("Alguno de los sintomas indicados no existe");
        }
        r.setSintomas(sintomas);
    }

    private Regla buscar(Long id) {
        return reglaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Regla " + id + " no encontrada"));
    }

    private ReglaResponse toResponse(Regla r) {
        return new ReglaResponse(
                r.getId(), r.getNombre(), r.getDescripcion(), r.getDiagnostico(),
                r.getRecomendacion(), r.getPrioridad(), r.getActiva(),
                r.getFechaCreacion(), r.getFechaActualizacion(),
                r.getSintomas().stream().map(SintomaService::toResponse).toList()
        );
    }
}
