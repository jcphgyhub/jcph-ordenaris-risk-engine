package com.ordenaris.riskengine.domain.rule.impl;


import java.math.BigDecimal;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.ordenaris.riskengine.domain.enums.NivelRiesgo;
import com.ordenaris.riskengine.domain.enums.RuleType;
import com.ordenaris.riskengine.domain.model.DatosContables;
import com.ordenaris.riskengine.domain.model.EvaluationContext;
import com.ordenaris.riskengine.domain.model.EvaluationRequest;
import com.ordenaris.riskengine.domain.result.RuleEvaluationResult;
import com.ordenaris.riskengine.domain.rule.RiskRule;

/**
 * Regla de dominio que evalúa si el monto solicitado es desproporcionado
 * respecto al promedio mensual de ventas de la empresa.
 *
 * <p>Si el monto solicitado supera 8 veces las ventas promedio mensuales,
 * el riesgo debe clasificarse como {@link NivelRiesgo#ALTO}, conforme a
 * los requisitos funcionales de la prueba técnica.</p>
 *
 * <p>Esta regla pertenece al dominio porque representa una política
 * financiera del negocio, independiente de controladores, infraestructura,
 * base de datos o frameworks.</p>
 *
 * <p><b>Justificación en arquitectura hexagonal:</b></p>
 * <p>En arquitectura hexagonal, las reglas del negocio viven en el núcleo
 * del sistema y operan sobre modelos internos como {@link EvaluationContext}.
 * Esta clase implementa una política financiera explícita del dominio y
 * devuelve un resultado desacoplado de cualquier adaptador externo.</p>
 */
@Component
public final class AltaSolicitudVsVentasRule implements RiskRule {

    /**
     * Tipo de regla dentro del dominio.
     *
     * <p>Se usa para trazabilidad, auditoría y construcción del
     * resultado final del motor.</p>
     */
    private static final RuleType RULE_TYPE = RuleType.ALTA_SOLICITUD_VS_VENTAS;

    /**
     * Factor máximo permitido entre el monto solicitado y las ventas promedio.
     *
     * <p>Si el monto solicitado supera este múltiplo, el riesgo debe
     * elevarse a {@code ALTO}.</p>
     */
    private static final BigDecimal FACTOR_MAXIMO = BigDecimal.valueOf(8);

    /**
     * Evalúa la relación entre monto solicitado y ventas promedio mensuales.
     *
     * <p>Si el monto solicitado es mayor a 8 veces las ventas promedio
     * mensuales, se establece el nivel de riesgo en {@code ALTO}, salvo
     * que ya exista un estado más severo como {@code RECHAZADO}.</p>
     *
     * <p>Si la condición no se cumple, la regla no modifica el nivel
     * de riesgo actual, pero devuelve trazabilidad indicando que fue evaluada.</p>
     *
     * @param context contexto completo de evaluación
     * @return resultado individual de la evaluación de esta regla
     * @throws NullPointerException si el contexto es nulo
     */
    @Override
    public RuleEvaluationResult evaluate(EvaluationContext context) {
        Objects.requireNonNull(context, "context es obligatorio");

        NivelRiesgo nivelAntes = context.nivelRiesgoActual();
        EvaluationRequest request = context.evaluationRequest();
        DatosContables datosContables = context.datosContables();

        BigDecimal montoSolicitado = request.montoSolicitado();
        BigDecimal ventasPromedioMensual = datosContables.ventasPromedioMensual();
        BigDecimal umbralMaximo = ventasPromedioMensual.multiply(FACTOR_MAXIMO);

        if (montoSolicitado.compareTo(umbralMaximo) > 0) {
            if (!context.esRechazado()) {
                context.establecerNivelRiesgo(NivelRiesgo.ALTO);
            }

            return new RuleEvaluationResult(
                    getType(),
                    true,
                    nivelAntes,
                    context.nivelRiesgoActual(),
                    "El monto solicitado supera 8 veces las ventas promedio mensuales, por lo que el riesgo se clasifica como ALTO."
            );
        }

        return new RuleEvaluationResult(
                getType(),
                false,
                nivelAntes,
                context.nivelRiesgoActual(),
                "El monto solicitado no supera 8 veces las ventas promedio mensuales."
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
     * <p>Aunque tiene un impacto alto al fijar el riesgo en {@code ALTO},
     * no produce por sí sola un estado terminal como {@code RECHAZADO}.</p>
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
     * <p>Se recomienda ejecutarla después de reglas más severas como
     * deuda activa o demanda legal abierta, pero antes de ajustes
     * incrementales o reductores.</p>
     *
     * @return prioridad media-alta de ejecución
     */
    @Override
    public int getPriority() {
        return 3;
    }
}