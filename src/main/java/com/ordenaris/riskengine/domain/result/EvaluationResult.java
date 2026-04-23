package com.ordenaris.riskengine.domain.result;


import java.util.List;
import java.util.Objects;

import com.ordenaris.riskengine.domain.enums.NivelRiesgo;

/**
 * Resultado final del motor de evaluación de riesgo.
 *
 * <p>Representa la decisión consolidada del dominio después de aplicar
 * todas las reglas de negocio.</p>
 *
 * <p>Se modela como record porque es un Value Object:
 * inmutable, sin identidad y utilizado como salida del dominio.</p>
 *
 * <p><b>Arquitectura hexagonal:</b></p>
 * <p>Pertenece al dominio porque encapsula el resultado del negocio,
 * independiente de cómo será expuesto (API, eventos, etc.).</p>
 */
public record EvaluationResult(

        String empresaId,
        NivelRiesgo nivelRiesgoFinal,
        String motivoFinal,
        List<RuleEvaluationResult> ruleResults

) {

    /**
     * Constructor compacto con validaciones.
     */
    public EvaluationResult {

        if (empresaId == null || empresaId.isBlank()) {
            throw new IllegalArgumentException("empresaId es obligatorio");
        }

        Objects.requireNonNull(nivelRiesgoFinal, "nivelRiesgoFinal es obligatorio");

        if (motivoFinal == null || motivoFinal.isBlank()) {
            throw new IllegalArgumentException("motivoFinal es obligatorio");
        }

        Objects.requireNonNull(ruleResults, "ruleResults es obligatorio");

        // 🔒 Inmutabilidad defensiva
        ruleResults = List.copyOf(ruleResults);

        // 🧼 Normalización
        motivoFinal = motivoFinal.trim();
    }

    // ========================
    // Comportamiento de dominio
    // ========================

    /**
     * Indica si el resultado es rechazado.
     */
    public boolean esRechazado() {
        return nivelRiesgoFinal.esRechazado();
    }

    /**
     * Total de reglas evaluadas.
     */
    public int totalReglas() {
        return ruleResults.size();
    }

    /**
     * Indica si alguna regla aplicó.
     */
    public boolean algunaReglaAplico() {
        return ruleResults.stream().anyMatch(RuleEvaluationResult::aplica);
    }

    /**
     * Obtiene solo las reglas que aplicaron.
     */
    public List<RuleEvaluationResult> reglasAplicadas() {
        return ruleResults.stream()
                .filter(RuleEvaluationResult::aplica)
                .toList(); // Java 16+
    }
}