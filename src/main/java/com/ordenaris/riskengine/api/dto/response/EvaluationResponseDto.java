package com.ordenaris.riskengine.api.dto.response;

import java.util.List;

import com.ordenaris.riskengine.domain.enums.NivelRiesgo;
import com.ordenaris.riskengine.domain.result.EvaluationResult;

/**
 * DTO de salida de la API para exponer el resultado final
 * de la evaluación de riesgo.
 *
 * <p>Desacopla el contrato HTTP del modelo interno del dominio.</p>
 *
 * <p><b>Arquitectura hexagonal:</b></p>
 * <p>Pertenece a la capa de API porque representa la respuesta
 * enviada al exterior del sistema.</p>
 */
public record EvaluationResponseDto(

        /**
         * Identificador de la empresa evaluada.
         */
        String empresaId,

        /**
         * Nivel de riesgo final resultante.
         */
        NivelRiesgo nivelRiesgoFinal,

        /**
         * Motivo final consolidado de la evaluación.
         */
        String motivoFinal,

        /**
         * Trazabilidad de reglas evaluadas.
         */
        List<RuleEvaluationResponseDto> reglas

) {

    /**
     * Constructor compacto con validaciones básicas.
     */
    public EvaluationResponseDto {
        if (empresaId == null || empresaId.isBlank()) {
            throw new IllegalArgumentException("empresaId es obligatorio");
        }

        if (nivelRiesgoFinal == null) {
            throw new IllegalArgumentException("nivelRiesgoFinal es obligatorio");
        }

        if (motivoFinal == null || motivoFinal.isBlank()) {
            throw new IllegalArgumentException("motivoFinal es obligatorio");
        }

        if (reglas == null) {
            throw new IllegalArgumentException("reglas es obligatorio");
        }

        motivoFinal = motivoFinal.trim();
        reglas = List.copyOf(reglas);
    }

    /**
     * Convierte el resultado del dominio en DTO de respuesta HTTP.
     */
    public static EvaluationResponseDto fromDomain(EvaluationResult domain) {
        return new EvaluationResponseDto(
                domain.empresaId(),
                domain.nivelRiesgoFinal(),
                domain.motivoFinal(),
                domain.ruleResults().stream()
                        .map(RuleEvaluationResponseDto::fromDomain)
                        .toList()
        );
    }
}