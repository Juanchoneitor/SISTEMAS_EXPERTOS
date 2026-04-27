package com.autoexpert.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public class VehiculoDtos {

    public record VehiculoRequest(
            @NotBlank String placa,
            @NotBlank String marca,
            @NotBlank String modelo,
            Integer anio,
            Integer kilometraje,
            String propietario
    ) {}

    public record VehiculoResponse(
            Long id,
            String placa,
            String marca,
            String modelo,
            Integer anio,
            Integer kilometraje,
            String propietario,
            Long usuarioId,
            LocalDateTime fechaRegistro
    ) {}
}
