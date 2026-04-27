package com.autoexpert.controller;

import com.autoexpert.dto.SintomaDtos.*;
import com.autoexpert.service.SintomaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sintomas")
@RequiredArgsConstructor
public class SintomaController {

    private final SintomaService sintomaService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','TECNICO')")
    public List<SintomaResponse> listar() {
        return sintomaService.listar();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TECNICO')")
    public SintomaResponse obtener(@PathVariable Long id) {
        return sintomaService.obtener(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public SintomaResponse crear(@Valid @RequestBody SintomaRequest req) {
        return sintomaService.crear(req);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public SintomaResponse actualizar(@PathVariable Long id, @Valid @RequestBody SintomaRequest req) {
        return sintomaService.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        sintomaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
