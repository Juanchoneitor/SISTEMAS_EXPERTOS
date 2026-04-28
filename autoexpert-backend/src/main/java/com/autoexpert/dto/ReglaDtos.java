package com.autoexpert.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public class ReglaDtos {

    public record ReglaRequest(
            @NotBlank String nombre,
            String descripcion,
            @NotBlank String diagnostico,
            @NotBlank String recomendacion,
            Integer prioridad,
            Boolean activa,
            @NotEmpty Set<Long> sintomaIds
    ) {}

    public record ReglaResponse(
            Long id,
            String nombre,
            String descripcion,
            String diagnostico,
            String recomendacion,
            Integer prioridad,
            Boolean activa,
            LocalDateTime fechaCreacion,
            LocalDateTime fechaActualizacion,
            List<SintomaDtos.SintomaResponse> sintomas
    ) {}
}
