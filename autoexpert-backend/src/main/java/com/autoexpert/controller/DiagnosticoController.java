package com.autoexpert.controller;

import com.autoexpert.dto.DiagnosticoDtos.*;
import com.autoexpert.service.DiagnosticoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/diagnosticos")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','TECNICO')")
public class DiagnosticoController {

    private final DiagnosticoService diagnosticoService;

    @PostMapping
    public DiagnosticoResponse ejecutar(@Valid @RequestBody DiagnosticoRequest req) {
        return diagnosticoService.ejecutar(req);
    }

    @GetMapping("/{id}")
    public DiagnosticoResponse obtener(@PathVariable Long id) {
        return diagnosticoService.obtener(id);
    }

    @GetMapping("/historial/{vehiculoId}")
    public List<DiagnosticoResponse> historialPorVehiculo(@PathVariable Long vehiculoId) {
        return diagnosticoService.historialPorVehiculo(vehiculoId);
    }

    @GetMapping("/historial")
    public List<DiagnosticoResponse> historialGeneral() {
        return diagnosticoService.historialGeneral();
    }
}
