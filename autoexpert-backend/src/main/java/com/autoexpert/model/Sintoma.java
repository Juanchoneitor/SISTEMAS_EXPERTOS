package com.autoexpert.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "sintomas")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Sintoma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String codigo;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(length = 80)
    private String categoria;

    @Column(nullable = false)
    private Integer orden = 0;

    @PrePersist
    void prePersist() {
        if (orden == null) orden = 0;
    }
}
