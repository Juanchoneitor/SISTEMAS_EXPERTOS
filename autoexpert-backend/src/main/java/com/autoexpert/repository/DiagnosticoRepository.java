package com.autoexpert.repository;

import com.autoexpert.model.Diagnostico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DiagnosticoRepository extends JpaRepository<Diagnostico, Long> {
    List<Diagnostico> findByVehiculoIdOrderByFechaDesc(Long vehiculoId);
    List<Diagnostico> findAllByOrderByFechaDesc();
}
