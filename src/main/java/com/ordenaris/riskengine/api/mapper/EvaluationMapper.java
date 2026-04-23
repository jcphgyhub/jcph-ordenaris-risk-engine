package com.ordenaris.riskengine.api.mapper;



import java.util.List;
import java.util.Objects;

import com.ordenaris.riskengine.api.dto.request.EvaluationRequestDto;
import com.ordenaris.riskengine.api.dto.response.EvaluationResponseDto;
import com.ordenaris.riskengine.api.dto.response.RuleEvaluationResponseDto;
import com.ordenaris.riskengine.domain.model.EvaluationRequest;
import com.ordenaris.riskengine.domain.result.EvaluationResult;

/**
 * Mapper de la capa API.
 *
 * <p>Convierte entre DTOs (entrada/salida HTTP) y modelos del dominio,
 * evitando acoplar controladores/handlers al dominio.</p>
 *
 * <p><b>Arquitectura hexagonal:</b></p>
 * <p>Pertenece a la capa de API como adaptador de transformación.</p>
 */
public final class EvaluationMapper {

    private EvaluationMapper() {
        // utility class
    }

    // ========================
    // Request
    // ========================

    /**
     * Convierte DTO de entrada a modelo de dominio.
     */
    public static EvaluationRequest toDomain(EvaluationRequestDto dto) {
        Objects.requireNonNull(dto, "dto es obligatorio");

        return new EvaluationRequest(
                dto.empresaId(),
                dto.montoSolicitado(),
                dto.productoFinanciero(),
                dto.fechaSolicitud()
        );
    }

    // ========================
    // Response
    // ========================

    /**
     * Convierte resultado del dominio a DTO de salida.
     */
    public static EvaluationResponseDto toResponse(EvaluationResult domain) {
        Objects.requireNonNull(domain, "domain es obligatorio");

        return new EvaluationResponseDto(
                domain.empresaId(),
                domain.nivelRiesgoFinal(),
                domain.motivoFinal(),
                mapRuleResults(domain)
        );
    }

    /**
     * Convierte lista de resultados de reglas del dominio a DTOs.
     */
    private static List<RuleEvaluationResponseDto> mapRuleResults(EvaluationResult domain) {
        return domain.ruleResults()
                .stream()
                .map(RuleEvaluationResponseDto::fromDomain)
                .toList(); // Java 16+
    }
}