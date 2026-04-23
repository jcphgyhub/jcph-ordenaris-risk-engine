package com.ordenaris.riskengine.domain.rule.impl;

import java.util.Objects;

import org.springframework.stereotype.Component;

import com.ordenaris.riskengine.domain.enums.RuleType;
import com.ordenaris.riskengine.domain.model.EvaluationContext;
import com.ordenaris.riskengine.domain.model.HistorialPagos;
import com.ordenaris.riskengine.domain.result.RuleEvaluationResult;
import com.ordenaris.riskengine.domain.rule.RiskRule;

/**
 * Regla de dominio que evalúa si la empresa presenta un historial
 * de pagos excelente.
 *
 * <p>Si los últimos 12 pagos fueron puntuales y además no existió
 * refinanciamiento, el nivel de riesgo debe disminuir un nivel,
 * conforme a los requisitos funcionales de la prueba técnica.</p>
 *
 * <p>Esta regla pertenece al dominio porque representa una política
 * de negocio pura basada en comportamiento histórico de pago, sin
 * depender de API, infraestructura, base de datos o frameworks.</p>
 *
 * <p><b>Justificación en arquitectura hexagonal:</b></p>
 * <p>En arquitectura hexagonal, las reglas del negocio viven en el
 * núcleo del sistema y operan sobre modelos internos como
 * {@link EvaluationContext}. Esta clase implementa una política
 * funcional del dominio y devuelve un resultado desacoplado de
 * cualquier adaptador externo.</p>
 */
@Component
public final class HistorialExcelenteRule implements RiskRule {

    /**
     * Tipo de regla dentro del dominio.
     *
     * <p>Se utiliza para trazabilidad, auditoría y construcción
     * del resultado final del motor.</p>
     */
    private static final RuleType RULE_TYPE = RuleType.HISTORIAL_EXCELENTE;

    /**
     * Evalúa si la empresa cumple con la condición de historial excelente.
     *
     * <p>Si el historial es excelente, el nivel de riesgo actual disminuye
     * un nivel. Si el contexto ya está en {@code RECHAZADO}, ese estado
     * terminal se respeta y no se reduce.</p>
     *
     * @param context contexto completo de evaluación
     * @return resultado individual de la evaluación de esta regla
     * @throws NullPointerException si el contexto es nulo
     */
    @Override
    public RuleEvaluationResult evaluate(EvaluationContext context) {
        Objects.requireNonNull(context, "context es obligatorio");

        var nivelAntes = context.nivelRiesgoActual();
        HistorialPagos historialPagos = context.historialPagos();

        if (historialPagos.historialExcelente()) {
            if (!context.esRechazado()) {
                context.disminuirRiesgo();
            }

            return new RuleEvaluationResult(
                    getType(),
                    true,
                    nivelAntes,
                    context.nivelRiesgoActual(),
                    "La empresa presenta un historial excelente: los últimos 12 pagos fueron puntuales y no hubo refinanciamiento, por lo que el riesgo disminuye un nivel."
            );
        }

        return new RuleEvaluationResult(
                getType(),
                false,
                nivelAntes,
                context.nivelRiesgoActual(),
                "La empresa no cumple la condición de historial excelente."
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
     * <p>Aunque modifica el riesgo, no genera por sí sola
     * un estado terminal.</p>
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
     * <p>Se recomienda ejecutarla al final del flujo, ya que es la única
     * regla reductora y funciona como ajuste positivo final del riesgo.</p>
     *
     * @return prioridad final de ejecución
     */
    @Override
    public int getPriority() {
        return 6;
    }
}