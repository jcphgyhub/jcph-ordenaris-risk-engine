package com.ordenaris.riskengine.domain.service;


import com.ordenaris.riskengine.domain.model.EvaluationContext;
import com.ordenaris.riskengine.domain.result.EvaluationResult;

/**
 * Contrato del servicio de evaluación de riesgo.
 *
 * <p>Define la operación principal del motor para evaluar el riesgo
 * crediticio a partir de un contexto de evaluación previamente armado.</p>
 *
 * <p><b>Arquitectura hexagonal:</b></p>
 * <p>Este contrato pertenece al dominio porque representa una capacidad
 * propia del negocio, sin depender de frameworks ni detalles técnicos.</p>
 */
public interface RiskEvaluationService {

    /**
     * Ejecuta la evaluación de riesgo sobre el contexto recibido.
     *
     * @param context contexto completo de evaluación
     * @return resultado final del motor
     */
    EvaluationResult evaluate(EvaluationContext context);
}