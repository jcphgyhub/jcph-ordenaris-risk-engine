package com.ordenaris.riskengine.api.dto.response;


import com.ordenaris.riskengine.domain.enums.NivelRiesgo;
import com.ordenaris.riskengine.domain.enums.RuleType;
import com.ordenaris.riskengine.domain.result.RuleEvaluationResult;

/**
 * DTO de salida que representa el resultado de una regla evaluada.
 *
 * <p>Se utiliza para exponer trazabilidad del motor de riesgo hacia
 * el exterior (API REST), desacoplando el dominio del contrato HTTP.</p>
 *
 * <p><b>Arquitectura hexagonal:</b></p>
 * <p>Pertenece a la capa de API como DTO de salida.</p>
 */
public record RuleEvaluationResponseDto(

        /**
         * Tipo de regla evaluada.
         */
        RuleType ruleType,

        /**
         * Indica si la regla aplicó.
         */
        boolean aplica,

        /**
         * Nivel de riesgo antes de la regla.
         */
        NivelRiesgo nivelAntes,

        /**
         * Nivel de riesgo después de la regla.
         */
        NivelRiesgo nivelDespues,

        /**
         * Indica si hubo cambio de nivel.
         */
        boolean cambioNivel,

        /**
         * Motivo de la evaluación.
         */
        String motivo

) {

    /**
     * Mapper desde dominio.
     */
    public static RuleEvaluationResponseDto fromDomain(RuleEvaluationResult domain) {

        return new RuleEvaluationResponseDto(
                domain.ruleType(),
                domain.aplica(),
                domain.nivelAntes(),
                domain.nivelDespues(),
                domain.cambioNivel(),
                domain.motivo()
        );
    }
}