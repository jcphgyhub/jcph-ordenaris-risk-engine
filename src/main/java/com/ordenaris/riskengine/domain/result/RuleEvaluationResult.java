package com.ordenaris.riskengine.domain.result;


import java.util.Objects;

import com.ordenaris.riskengine.domain.enums.NivelRiesgo;
import com.ordenaris.riskengine.domain.enums.RuleType;

/**
 * Resultado individual de la evaluación de una regla del motor de riesgo.
 *
 * <p>Representa la trazabilidad de una política de negocio ejecutada
 * durante el proceso de evaluación crediticia.</p>
 *
 * <p>Se modela como record porque es un Value Object:
 * inmutable, sin identidad propia y utilizado como dato del dominio.</p>
 *
 * <p><b>Arquitectura hexagonal:</b></p>
 * <p>Pertenece al dominio porque representa un resultado del negocio,
 * independiente de API, infraestructura o frameworks.</p>
 */
public record RuleEvaluationResult(

        RuleType ruleType,
        
        // TODO: Renombrar "aplica" a un nombre más expresivo (ej. "seAplico" o "triggered")
        // para mejorar la legibilidad en tests y alinearlo con convenciones de dominio.
        
        // TODO: Evaluar renombrar "aplica" → "seAplico" o "triggered"
        // Motivo: mejorar expresividad del dominio y consistencia semántica en RuleEvaluationResult.
        // Impacto: afecta tests y consumidores del record.
        boolean aplica,
        
        NivelRiesgo nivelAntes,
        NivelRiesgo nivelDespues,
        String motivo

) {

    /**
     * Constructor compacto para validaciones del dominio.
     */
    public RuleEvaluationResult {

        Objects.requireNonNull(ruleType, "ruleType es obligatorio");
        Objects.requireNonNull(nivelAntes, "nivelAntes es obligatorio");
        Objects.requireNonNull(nivelDespues, "nivelDespues es obligatorio");

        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("motivo es obligatorio");
        }

        // 🔒 Normalización
        motivo = motivo.trim();
    }

    // ========================
    // Comportamiento de dominio
    // ========================

    /**
     * Indica si la regla modificó el nivel de riesgo.
     */
    public boolean cambioNivel() {
        return nivelAntes != nivelDespues; // enum → comparación por referencia es correcta
    }

    /**
     * Indica si la regla elevó el riesgo.
     */
    public boolean aumentoRiesgo() {
        return nivelDespues.esMayorQue(nivelAntes);
    }

    /**
     * Indica si la regla redujo el riesgo.
     */
    public boolean disminuyoRiesgo() {
        return nivelAntes.esMayorQue(nivelDespues);
    }

    /**
     * Indica si el resultado es terminal (rechazado).
     */
    public boolean esRechazo() {
        return nivelDespues.esRechazado();
    }

    /**
     * Indica si la regla no tuvo impacto.
     */
    public boolean sinImpacto() {
        return !aplica && !cambioNivel();
    }
}