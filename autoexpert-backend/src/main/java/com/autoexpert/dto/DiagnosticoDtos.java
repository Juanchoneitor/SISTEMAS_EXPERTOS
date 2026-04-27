package com.autoexpert.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public class DiagnosticoDtos {

    public record DiagnosticoRequest(
            @NotNull Long vehiculoId,
            @NotEmpty Set<Long> sintomaIds
    ) {}

    public record ReglaDisparadaDto(
            Long id,
            String nombre,
            String diagnostico,
            String recomendacion,
            Integer prioridad
    ) {}

    public record DiagnosticoResponse(
            Long id,
            Long vehiculoId,
            String placaVehiculo,
            Long usuarioId,
            String nombreUsuario,
            LocalDateTime fecha,
            String resultado,
            String explicacion,
            List<SintomaDtos.SintomaResponse> sintomas,
            List<ReglaDisparadaDto> reglasDisparadas
    ) {}
}
