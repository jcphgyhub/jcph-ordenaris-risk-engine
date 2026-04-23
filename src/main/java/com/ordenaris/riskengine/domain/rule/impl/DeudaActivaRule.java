package com.ordenaris.riskengine.domain.rule.impl;



import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.ordenaris.riskengine.domain.enums.NivelRiesgo;
import com.ordenaris.riskengine.domain.enums.RuleType;
import com.ordenaris.riskengine.domain.exception.BusinessException;
import com.ordenaris.riskengine.domain.model.EvaluationContext;
import com.ordenaris.riskengine.domain.model.HistorialPagos;
import com.ordenaris.riskengine.domain.result.RuleEvaluationResult;
import com.ordenaris.riskengine.domain.rule.RiskRule;

/**
 * Regla de dominio que evalúa si la empresa tiene deuda vencida
 * mayor a 90 días.
 */
@Component
public final class DeudaActivaRule implements RiskRule {

    private static final RuleType RULE_TYPE = RuleType.DEUDA_ACTIVA;

    @Override
    public RuleEvaluationResult evaluate(EvaluationContext context) {

        // 🔹 Validación técnica → IllegalArgumentException
        if (context == null) {
            throw new IllegalArgumentException("context es obligatorio");
        }

        NivelRiesgo nivelAntes = context.nivelRiesgoActual();
        HistorialPagos historialPagos = context.historialPagos();

        // 🔹 Validación de negocio (defensiva)
        if (historialPagos == null) {
            throw new BusinessException(
                    "HISTORIAL_PAGOS_INEXISTENTE",
                    "No existe información de historial de pagos para evaluar la deuda activa",
                    Map.of("empresaId", context.evaluationRequest().empresaId())
            );
        }

        if (historialPagos.tieneDeudaActivaCritica()) {
            context.establecerNivelRiesgo(NivelRiesgo.RECHAZADO);

            return new RuleEvaluationResult(
                    getType(),
                    true,
                    nivelAntes,
                    context.nivelRiesgoActual(),
                    "La empresa presenta deuda vencida mayor a 90 días, por lo que la evaluación se clasifica como RECHAZADO."
            );
        }

        return new RuleEvaluationResult(
                getType(),
                false,
                nivelAntes,
                context.nivelRiesgoActual(),
                "No se detectó deuda vencida mayor a 90 días."
        );
    }

    @Override
    public RuleType getType() {
        return RULE_TYPE;
    }

    @Override
    public boolean isTerminal() {
        return true;
    }

    @Override
    public int getPriority() {
        return 1;
    }
}