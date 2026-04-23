package com.ordenaris.riskengine.domain.rule;



import com.ordenaris.riskengine.domain.model.EvaluationContext;
import com.ordenaris.riskengine.domain.result.RuleEvaluationResult;
import com.ordenaris.riskengine.domain.enums.RuleType;

/**
 * Interfaz base que define el contrato de todas las reglas
 * del motor de evaluación de riesgo.
 *
 * <p>Cada implementación representa una política de negocio
 * que evalúa el contexto y puede modificar el nivel de riesgo.</p>
 *
 * <p><b>Arquitectura hexagonal:</b></p>
 * <p>Pertenece al dominio porque modela comportamiento puro
 * del negocio. No depende de infraestructura, API ni frameworks.</p>
 *
 * <p>Las implementaciones concretas viven en:
 * <code>domain.rule.impl</code></p>
 */
public interface RiskRule {

    /**
     * Identificador de la regla dentro del dominio.
     *
     * <p>Permite trazabilidad, auditoría y construcción del resultado final.</p>
     *
     * @return tipo de regla
     */
    RuleType getType();

    /**
     * Ejecuta la regla sobre el contexto de evaluación.
     *
     * <p>La regla puede:
     * <ul>
     *   <li>modificar el nivel de riesgo del contexto</li>
     *   <li>no aplicar</li>
     *   <li>generar un estado terminal</li>
     * </ul>
     *
     * @param context contexto completo de evaluación
     * @return resultado de la evaluación de la regla
     */
    RuleEvaluationResult evaluate(EvaluationContext context);

    /**
     * Indica si la regla es terminal.
     *
     * <p>Una regla terminal puede detener el flujo del motor,
     * por ejemplo cuando el resultado es RECHAZADO.</p>
     *
     * @return true si la regla es terminal
     */
    default boolean isTerminal() {
        return false;
    }

    /**
     * Prioridad de ejecución de la regla.
     *
     * <p>Permite ordenar las reglas dentro del motor.</p>
     *
     * @return prioridad (menor número = mayor prioridad)
     */
    default int getPriority() {
        return 100;
    }
}