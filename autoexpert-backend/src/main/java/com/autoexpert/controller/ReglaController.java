package com.autoexpert.controller;

import com.autoexpert.dto.ReglaDtos.*;
import com.autoexpert.service.ReglaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reglas")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class ReglaController {

    private final ReglaService reglaService;

    @GetMapping
    public List<ReglaResponse> listar() {
        return reglaService.listar();
    }

    @GetMapping("/{id}")
    public ReglaResponse obtener(@PathVariable Long id) {
        return reglaService.obtener(id);
    }

    @PostMapping
    public ReglaResponse crear(@Valid @RequestBody ReglaRequest req) {
        return reglaService.crear(req);
    }

    @PutMapping("/{id}")
    public ReglaResponse actualizar(@PathVariable Long id, @Valid @RequestBody ReglaRequest req) {
        return reglaService.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        reglaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
