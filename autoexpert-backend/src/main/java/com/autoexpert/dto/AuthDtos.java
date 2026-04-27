package com.autoexpert.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AuthDtos {

    public record LoginRequest(
            @Email @NotBlank String email,
            @NotBlank String password
    ) {}

    public record RegisterRequest(
            @NotBlank String nombre,
            @Email @NotBlank String email,
            @NotBlank @Size(min = 6) String password,
            @NotBlank String rol // ADMIN o TECNICO
    ) {}

    public record AuthResponse(
            String token,
            Long usuarioId,
            String nombre,
            String email,
            String rol
    ) {}
}
