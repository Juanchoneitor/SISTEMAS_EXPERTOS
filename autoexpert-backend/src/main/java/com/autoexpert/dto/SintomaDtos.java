package com.autoexpert.dto;

import jakarta.validation.constraints.NotBlank;

public class SintomaDtos {

    public record SintomaRequest(
            @NotBlank String codigo,
            @NotBlank String nombre,
            String descripcion,
            String categoria,
            Integer orden
    ) {}

    public record SintomaResponse(
            Long id,
            String codigo,
            String nombre,
            String descripcion,
            String categoria,
            Integer orden
    ) {}
}
