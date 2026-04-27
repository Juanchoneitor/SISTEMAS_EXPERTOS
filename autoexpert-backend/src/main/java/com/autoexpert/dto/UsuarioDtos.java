package com.autoexpert.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public class UsuarioDtos {

    public record UsuarioResponse(
            Long id,
            String nombre,
            String email,
            String rol,
            Boolean activo,
            LocalDateTime fechaCreacion,
            LocalDateTime fechaActualizacion
    ) {}

    public record UsuarioUpdateRequest(
            @NotBlank String nombre,
            @Email @NotBlank String email,
            @NotBlank String rol,
            Boolean activo
    ) {}
}
