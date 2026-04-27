package com.autoexpert.service;

import com.autoexpert.dto.DiagnosticoDtos.*;
import com.autoexpert.dto.SintomaDtos;
import com.autoexpert.exception.BadRequestException;
import com.autoexpert.exception.NotFoundException;
import com.autoexpert.inference.MotorInferencia;
import com.autoexpert.inference.MotorInferencia.ResultadoInferencia;
import com.autoexpert.model.*;
import com.autoexpert.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DiagnosticoService {

    private final DiagnosticoRepository diagnosticoRepository;
    private final VehiculoRepository vehiculoRepository;
    private final SintomaRepository sintomaRepository;
    private final UsuarioRepository usuarioRepository;
    private final MotorInferencia motorInferencia;

    @Transactional
    public DiagnosticoResponse ejecutar(DiagnosticoRequest req) {
        Vehiculo vehiculo = vehiculoRepository.findById(req.vehiculoId())
                .orElseThrow(() -> new NotFoundException("Vehiculo " + req.vehiculoId() + " no encontrado"));

        Set<Sintoma> sintomas = new HashSet<>(sintomaRepository.findAllById(req.sintomaIds()));
        if (sintomas.size() != req.sintomaIds().size()) {
            throw new BadRequestException("Alguno de los sintomas indicados no existe");
        }

        Usuario usuarioActual = usuarioActual();
        if (usuarioActual == null) {
            throw new BadRequestException("No se pudo identificar el usuario autenticado");
        }

        ResultadoInferencia resultado = motorInferencia.inferir(sintomas);

        Diagnostico d = Diagnostico.builder()
                .vehiculo(vehiculo)
                .usuario(usuarioActual)
                .resultado(resultado.resultado())
                .explicacion(resultado.explicacion())
                .sintomas(sintomas)
                .reglasDisparadas(new HashSet<>(resultado.reglasDisparadas()))
                .build();

        return toResponse(diagnosticoRepository.save(d));
    }

    public List<DiagnosticoResponse> historialPorVehiculo(Long vehiculoId) {
        if (!vehiculoRepository.existsById(vehiculoId)) {
            throw new NotFoundException("Vehiculo " + vehiculoId + " no encontrado");
        }
        return diagnosticoRepository.findByVehiculoIdOrderByFechaDesc(vehiculoId)
                .stream().map(this::toResponse).toList();
    }

    public List<DiagnosticoResponse> historialGeneral() {
        return diagnosticoRepository.findAllByOrderByFechaDesc()
                .stream().map(this::toResponse).toList();
    }

    public DiagnosticoResponse obtener(Long id) {
        return toResponse(diagnosticoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Diagnostico " + id + " no encontrado")));
    }

    private Usuario usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return null;
        return usuarioRepository.findByEmail(auth.getName()).orElse(null);
    }

    private DiagnosticoResponse toResponse(Diagnostico d) {
        List<SintomaDtos.SintomaResponse> sintomas = d.getSintomas().stream()
                .map(SintomaService::toResponse).toList();
        List<ReglaDisparadaDto> reglas = d.getReglasDisparadas().stream()
                .map(r -> new ReglaDisparadaDto(r.getId(), r.getNombre(),
                        r.getDiagnostico(), r.getRecomendacion(), r.getPrioridad()))
                .toList();
        return new DiagnosticoResponse(
                d.getId(),
                d.getVehiculo().getId(),
                d.getVehiculo().getPlaca(),
                d.getUsuario().getId(),
                d.getUsuario().getNombre(),
                d.getFecha(),
                d.getResultado(),
                d.getExplicacion(),
                sintomas,
                reglas
        );
    }
}
