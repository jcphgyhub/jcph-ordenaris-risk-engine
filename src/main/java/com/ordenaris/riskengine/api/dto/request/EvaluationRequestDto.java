package com.ordenaris.riskengine.api.dto.request;



import java.math.BigDecimal;
import java.time.LocalDate;

import com.ordenaris.riskengine.domain.enums.ProductoFinanciero;
import com.ordenaris.riskengine.domain.model.EvaluationRequest;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

/**
 * DTO de entrada para la API de evaluación de riesgo.
 *
 * <p>Representa la solicitud HTTP que llega desde el exterior del sistema.
 * Contiene únicamente los datos necesarios para iniciar el caso de uso.</p>
 *
 * <p><b>Arquitectura hexagonal:</b></p>
 * <p>Pertenece a la capa de API porque es un objeto de transporte (DTO),
 * desacoplado completamente del dominio.</p>
 *
 * <p><b>Nota:</b></p>
 * <p>Este DTO debe ser transformado a {@code EvaluationRequest}
 * antes de entrar al dominio.</p>
 */
@Schema(description = "Solicitud de evaluación de riesgo crediticio")
public record EvaluationRequestDto(

        /**
         * Identificador de la empresa.
         */
        @Schema(
                description = "Identificador único de la empresa",
                example = "EMP-001"
        )
        @NotBlank(message = "empresaId es obligatorio")
        String empresaId,

        /**
         * Monto solicitado.
         */
        @Schema(
                description = "Monto solicitado por la empresa",
                example = "100000.00"
        )
        @NotNull(message = "montoSolicitado es obligatorio")
        @DecimalMin(value = "0.01", inclusive = true, message = "montoSolicitado debe ser mayor a cero")
        BigDecimal montoSolicitado,

        /**
         * Producto financiero solicitado.
         */
        @Schema(
                description = "Tipo de producto financiero solicitado",
                example = "LINEA_OPERATIVA"
        )
        @NotNull(message = "productoFinanciero es obligatorio")
        ProductoFinanciero productoFinanciero,

        /**
         * Fecha de la solicitud.
         */
        @Schema(
                description = "Fecha en la que se realiza la solicitud",
                example = "2026-04-21"
        )
        @NotNull(message = "fechaSolicitud es obligatoria")
        @PastOrPresent(message = "fechaSolicitud no puede ser futura")
        LocalDate fechaSolicitud

) {

    /**
     * Constructor compacto para normalización ligera.
     */
    public EvaluationRequestDto {
        empresaId = empresaId == null ? null : empresaId.trim();
    }

    /**
     * Convierte este DTO en el modelo de dominio {@link EvaluationRequest}.
     */
    public EvaluationRequest toDomain() {
        return new EvaluationRequest(
                empresaId,
                montoSolicitado,
                productoFinanciero,
                fechaSolicitud
        );
    }
}