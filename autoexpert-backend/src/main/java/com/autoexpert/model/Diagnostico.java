package com.autoexpert.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "diagnosticos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Diagnostico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehiculo_id", nullable = false)
    private Vehiculo vehiculo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String resultado;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String explicacion;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "diagnostico_sintomas",
        joinColumns = @JoinColumn(name = "diagnostico_id"),
        inverseJoinColumns = @JoinColumn(name = "sintoma_id")
    )
    @Builder.Default
    private Set<Sintoma> sintomas = new HashSet<>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "diagnostico_reglas",
        joinColumns = @JoinColumn(name = "diagnostico_id"),
        inverseJoinColumns = @JoinColumn(name = "regla_id")
    )
    @Builder.Default
    private Set<Regla> reglasDisparadas = new HashSet<>();

    @PrePersist
    void prePersist() {
        if (fecha == null) fecha = LocalDateTime.now();
    }
}
