package com.ordenaris.riskengine.domain.rule.impl;

import java.util.Objects;

import org.springframework.stereotype.Component;

import com.ordenaris.riskengine.domain.enums.ProductoFinanciero;
import com.ordenaris.riskengine.domain.enums.RuleType;
import com.ordenaris.riskengine.domain.model.EvaluationContext;
import com.ordenaris.riskengine.domain.model.EvaluationRequest;
import com.ordenaris.riskengine.domain.result.RuleEvaluationResult;
import com.ordenaris.riskengine.domain.rule.RiskRule;

/**
 * Regla de dominio que evalúa si el producto solicitado requiere
 * una política de riesgo más estricta.
 *
 * <p>Si el producto financiero es ARRENDAMIENTO_FINANCIERO,
 * el nivel de riesgo debe incrementarse en un punto, conforme
 * a los requisitos funcionales de la prueba técnica.</p>
 *
 * <p>Esta regla pertenece al dominio porque representa una política
 * de negocio pura asociada al tipo de producto, sin depender de API,
 * infraestructura, base de datos o frameworks.</p>
 *
 * <p><b>Justificación en arquitectura hexagonal:</b></p>
 * <p>En arquitectura hexagonal, las reglas del negocio viven en el núcleo
 * del sistema y operan sobre modelos internos como EvaluationContext.
 * Esta clase implementa una política funcional del dominio y devuelve
 * un resultado desacoplado de cualquier adaptador externo.</p>
 */
@Component
public final class ProductoEstrictoRule implements RiskRule {

    /**
     * Tipo de regla dentro del dominio.
     *
     * <p>Se utiliza para trazabilidad, auditoría y construcción
     * del resultado final del motor.</p>
     */
    private static final RuleType RULE_TYPE = RuleType.PRODUCTO_ESTRICTO;

    /**
     * Evalúa si el producto solicitado es de política estricta.
     *
     * <p>Si el producto es ARRENDAMIENTO_FINANCIERO, incrementa el nivel
     * de riesgo actual en un punto. Si el contexto ya está en RECHAZADO,
     * ese estado terminal se respeta y no se degrada.</p>
     *
     * @param context contexto completo de evaluación
     * @return resultado individual de la evaluación de esta regla
     * @throws NullPointerException si el contexto es nulo
     */
    @Override
    public RuleEvaluationResult evaluate(EvaluationContext context) {
        Objects.requireNonNull(context, "context es obligatorio");

        var nivelAntes = context.nivelRiesgoActual();
        EvaluationRequest request = context.evaluationRequest();
        ProductoFinanciero producto = request.productoFinanciero();

        if (producto.esEstricto()) {
            if (!context.esRechazado()) {
                context.establecerNivelRiesgo(producto.aplicarImpacto(context.nivelRiesgoActual()));
            }

            return new RuleEvaluationResult(
                    getType(),
                    true,
                    nivelAntes,
                    context.nivelRiesgoActual(),
                    "El producto solicitado es ARRENDAMIENTO_FINANCIERO, por lo que el riesgo aumenta un nivel."
            );
        }

        return new RuleEvaluationResult(
                getType(),
                false,
                nivelAntes,
                context.nivelRiesgoActual(),
                "El producto solicitado no requiere una política de riesgo estricta."
        );
    }

    /**
     * Obtiene el tipo de regla.
     *
     * @return tipo de regla de dominio
     */
    @Override
    public RuleType getType() {
        return RULE_TYPE;
    }

    /**
     * Indica que esta regla no es terminal.
     *
     * <p>Aunque incrementa el riesgo, no produce por sí sola
     * un estado terminal como RECHAZADO.</p>
     *
     * @return {@code false}, porque esta regla no es terminal
     */
    @Override
    public boolean isTerminal() {
        return false;
    }

    /**
     * Define la prioridad de ejecución de la regla.
     *
     * <p>Se recomienda ejecutarla después de reglas críticas o de piso
     * mínimo, pero antes de reglas reductoras como historial excelente.</p>
     *
     * @return prioridad media de ejecución
     */
    @Override
    public int getPriority() {
        return 5;
    }
}