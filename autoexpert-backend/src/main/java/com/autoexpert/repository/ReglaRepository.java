package com.autoexpert.repository;

import com.autoexpert.model.Regla;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReglaRepository extends JpaRepository<Regla, Long> {
    List<Regla> findByActivaTrueOrderByPrioridadDesc();
}
