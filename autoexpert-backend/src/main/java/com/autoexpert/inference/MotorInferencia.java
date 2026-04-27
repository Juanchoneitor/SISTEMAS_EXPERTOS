package com.autoexpert.inference;

import com.autoexpert.model.Regla;
import com.autoexpert.model.Sintoma;
import com.autoexpert.repository.ReglaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Motor de inferencia basado en reglas (forward chaining).
 *
 * Estrategia:
 *  1. Carga todas las reglas activas ordenadas por prioridad descendente.
 *  2. Para cada regla, verifica que TODOS sus sintomas de condicion
 *     esten contenidos en el conjunto de sintomas observados (AND).
 *  3. Las reglas que cumplen la condicion se "disparan".
 *  4. El resultado combina los diagnosticos de las reglas disparadas
 *     y genera una explicacion del razonamiento.
 *
 * Permite incorporar nuevas reglas sin tocar el codigo (RNF3, RNF4):
 * basta con insertarlas/editarlas en la BD desde el endpoint de reglas.
 */
@Component
@RequiredArgsConstructor
public class MotorInferencia {

    private final ReglaRepository reglaRepository;

    public ResultadoInferencia inferir(Set<Sintoma> sintomasObservados) {
        List<Regla> reglasActivas = reglaRepository.findByActivaTrueOrderByPrioridadDesc();
        Set<Long> idsObservados = sintomasObservados.stream()
                .map(Sintoma::getId)
                .collect(Collectors.toSet());

        List<Regla> disparadas = new ArrayList<>();
        StringBuilder razonamiento = new StringBuilder();
        razonamiento.append("=== Razonamiento del motor de inferencia ===\n");
        razonamiento.append("Sintomas observados: ")
                .append(sintomasObservados.stream().map(Sintoma::getCodigo).sorted().toList())
                .append("\n\n");

        int regla = 1;
        for (Regla r : reglasActivas) {
            Set<Long> condiciones = r.getSintomas().stream()
                    .map(Sintoma::getId)
                    .collect(Collectors.toSet());
            boolean cumple = idsObservados.containsAll(condiciones);

            razonamiento.append(String.format("[Evaluacion %d] Regla \"%s\" (prioridad %d)\n",
                    regla++, r.getNombre(), r.getPrioridad()));
            razonamiento.append("   Condiciones: ")
                    .append(r.getSintomas().stream().map(Sintoma::getCodigo).sorted().toList())
                    .append("\n");
            razonamiento.append("   Resultado: ").append(cumple ? "DISPARADA" : "no aplica").append("\n\n");

            if (cumple) {
                disparadas.add(r);
            }
        }

        String resultado;
        if (disparadas.isEmpty()) {
            resultado = "No se pudo generar un diagnostico automatico con los sintomas ingresados. "
                    + "Se recomienda inspeccion manual por parte del tecnico.";
            razonamiento.append("Conclusion: ninguna regla cumple la condicion completa.\n");
        } else {
            resultado = disparadas.stream()
                    .map(r -> "- " + r.getDiagnostico() + " (Recomendacion: " + r.getRecomendacion() + ")")
                    .collect(Collectors.joining("\n"));
            razonamiento.append("Conclusion: se dispararon ")
                    .append(disparadas.size())
                    .append(" regla(s), ordenadas por prioridad.\n");
        }

        return new ResultadoInferencia(resultado, razonamiento.toString(), disparadas);
    }

    public record ResultadoInferencia(
            String resultado,
            String explicacion,
            List<Regla> reglasDisparadas
    ) {}
}
