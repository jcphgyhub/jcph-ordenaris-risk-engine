package com.ordenaris.riskengine.domain.rule.impl;


import java.util.Objects;

import org.springframework.stereotype.Component;

import com.ordenaris.riskengine.domain.enums.NivelRiesgo;
import com.ordenaris.riskengine.domain.enums.RuleType;
import com.ordenaris.riskengine.domain.model.DatosContables;
import com.ordenaris.riskengine.domain.model.EvaluationContext;
import com.ordenaris.riskengine.domain.result.RuleEvaluationResult;
import com.ordenaris.riskengine.domain.rule.RiskRule;

/**
 * Regla de dominio que evalúa la antigüedad de la empresa solicitante.
 *
 * <p>Si la empresa tiene menos de 18 meses de existencia, el nivel de riesgo
 * no puede quedar por debajo de {@link NivelRiesgo#MEDIO}.</p>
 *
 * <p>Esta regla pertenece al dominio porque representa una política de negocio
 * relacionada con la madurez operativa de la empresa, sin depender de API,
 * infraestructura, base de datos o frameworks.</p>
 *
 * <p><b>Justificación en arquitectura hexagonal:</b></p>
 * <p>En arquitectura hexagonal, las reglas del negocio viven en el núcleo
 * del sistema y operan sobre modelos internos como {@link EvaluationContext}.
 * Esta clase implementa una política funcional del dominio y devuelve un
 * resultado desacoplado de cualquier adaptador externo.</p>
 */
@Component
public final class EmpresaNuevaRule implements RiskRule {

    /**
     * Tipo de regla dentro del dominio.
     *
     * <p>Se usa para trazabilidad, auditoría y construcción del resultado final.</p>
     */
    private static final RuleType RULE_TYPE = RuleType.EMPRESA_NUEVA;

    /**
     * Umbral de antigüedad mínima, en meses, requerido para que la empresa
     * no sea considerada nueva.
     */
    private static final int MESES_MINIMOS_ANTIGUEDAD = 18;

    /**
     * Evalúa si la empresa tiene una antigüedad menor a 18 meses.
     *
     * <p>Si se cumple esta condición y el nivel actual es menor a {@code MEDIO},
     * el contexto se ajusta a {@code MEDIO}. Si el riesgo ya está en
     * {@code MEDIO}, {@code ALTO} o {@code RECHAZADO}, no se degrada ese estado.</p>
     *
     * @param context contexto completo de evaluación
     * @return resultado individual de la evaluación de esta regla
     * @throws NullPointerException si el contexto es nulo
     */
    @Override
    public RuleEvaluationResult evaluate(EvaluationContext context) {
        Objects.requireNonNull(context, "context es obligatorio");

        NivelRiesgo nivelAntes = context.nivelRiesgoActual();
        DatosContables datosContables = context.datosContables();

        if (datosContables.esEmpresaNueva(MESES_MINIMOS_ANTIGUEDAD)) {
            if (!context.esRechazado() && NivelRiesgo.MEDIO.esMayorQue(context.nivelRiesgoActual())) {
                context.establecerNivelRiesgo(NivelRiesgo.MEDIO);
            }

            return new RuleEvaluationResult(
                    getType(),
                    true,
                    nivelAntes,
                    context.nivelRiesgoActual(),
                    "La empresa tiene menos de 18 meses de existencia, por lo que el riesgo no puede quedar por debajo de MEDIO."
            );
        }

        return new RuleEvaluationResult(
                getType(),
                false,
                nivelAntes,
                context.nivelRiesgoActual(),
                "La empresa tiene una antigüedad igual o mayor a 18 meses."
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
     * <p>Aunque impone un piso mínimo de riesgo, no produce un estado
     * terminal como {@code RECHAZADO}.</p>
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
     * <p>Se recomienda ejecutarla después de reglas de alto impacto
     * como deuda activa, demanda legal abierta y alta solicitud vs ventas,
     * pero antes de ajustes finales como historial excelente.</p>
     *
     * @return prioridad media de ejecución
     */
    @Override
    public int getPriority() {
        return 4;
    }
}