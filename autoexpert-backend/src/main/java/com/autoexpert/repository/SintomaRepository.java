package com.autoexpert.repository;

import com.autoexpert.model.Sintoma;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SintomaRepository extends JpaRepository<Sintoma, Long> {
    Optional<Sintoma> findByCodigo(String codigo);
    boolean existsByCodigo(String codigo);
    List<Sintoma> findAllByOrderByOrdenAscIdAsc();
}
