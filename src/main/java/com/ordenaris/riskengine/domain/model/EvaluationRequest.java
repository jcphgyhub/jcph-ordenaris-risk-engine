package com.ordenaris.riskengine.domain.model;


import java.math.BigDecimal;
import java.time.LocalDate;

import com.ordenaris.riskengine.domain.enums.ProductoFinanciero;

/**
 * Modelo de dominio que representa la solicitud de evaluación de riesgo.
 *
 * <p>En Java 17+ se modela como un record para garantizar inmutabilidad,
 * simplicidad y claridad semántica.</p>
 *
 * <p><b>Arquitectura hexagonal:</b></p>
 * <p>Pertenece al dominio porque representa un concepto puro del negocio,
 * independiente de API, infraestructura o persistencia.</p>
 */
public record EvaluationRequest(

        /**
         * Identificador único de la empresa.
         */
        String empresaId,

        /**
         * Monto solicitado por la empresa.
         */
        BigDecimal montoSolicitado,

        /**
         * Producto financiero solicitado.
         */
        ProductoFinanciero productoFinanciero,

        /**
         * Fecha en la que se realiza la solicitud.
         */
        LocalDate fechaSolicitud

) {

    /**
     * Constructor compacto para validaciones del dominio.
     */
    public EvaluationRequest {

        if (empresaId == null || empresaId.isBlank()) {
            throw new IllegalArgumentException("empresaId es obligatorio");
        }

        if (montoSolicitado == null || montoSolicitado.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("montoSolicitado debe ser mayor a cero");
        }

        if (productoFinanciero == null) {
            throw new IllegalArgumentException("productoFinanciero es obligatorio");
        }

        if (fechaSolicitud == null) {
            throw new IllegalArgumentException("fechaSolicitud es obligatoria");
        }
    }
}