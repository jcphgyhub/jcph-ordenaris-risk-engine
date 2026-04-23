package com.ordenaris.riskengine.domain.rule.impl;

import java.util.Objects;

import org.springframework.stereotype.Component;

import com.ordenaris.riskengine.domain.enums.NivelRiesgo;
import com.ordenaris.riskengine.domain.enums.RuleType;
import com.ordenaris.riskengine.domain.model.EvaluationContext;
import com.ordenaris.riskengine.domain.model.InformacionLegal;
import com.ordenaris.riskengine.domain.result.RuleEvaluationResult;
import com.ordenaris.riskengine.domain.rule.RiskRule;

/**
 * Regla de dominio que evalúa si la empresa tiene un juicio mercantil en curso.
 *
 * <p>Si esta condición se cumple, el nivel de riesgo debe elevarse
 * automáticamente a {@link NivelRiesgo#ALTO}, conforme a los requisitos
 * de la prueba técnica.</p>
 *
 * <p>Esta regla pertenece al dominio porque representa una política
 * de negocio pura, independiente de API, infraestructura, base de datos
 * o frameworks.</p>
 *
 * <p><b>Justificación en arquitectura hexagonal:</b></p>
 * <p>En arquitectura hexagonal, las reglas viven en el núcleo del dominio
 * y operan sobre modelos internos como {@link EvaluationContext}.
 * Esta clase implementa una política legal del negocio y devuelve un
 * resultado del dominio desacoplado de cualquier adaptador externo.</p>
 */
@Component
public final class DemandaLegalAbiertaRule implements RiskRule {

    /**
     * Tipo de regla dentro del dominio.
     *
     * <p>Se usa para trazabilidad, auditoría y construcción del resultado final.</p>
     */
    private static final RuleType RULE_TYPE = RuleType.DEMANDA_LEGAL_ABIERTA;

    /**
     * Evalúa la existencia de juicio mercantil en curso sobre el contexto recibido.
     *
     * <p>Si la información legal indica una condición crítica, el nivel de riesgo
     * se establece en {@code ALTO}, salvo que ya se encuentre en un estado más
     * severo como {@code RECHAZADO}.</p>
     *
     * <p>Si no existe la condición, la regla no modifica el nivel de riesgo actual,
     * pero devuelve trazabilidad indicando que fue evaluada.</p>
     *
     * @param context contexto completo de evaluación
     * @return resultado individual de la evaluación de esta regla
     * @throws NullPointerException si el contexto es nulo
     */
    @Override
    public RuleEvaluationResult evaluate(EvaluationContext context) {
        Objects.requireNonNull(context, "context es obligatorio");

        NivelRiesgo nivelAntes = context.nivelRiesgoActual();
        InformacionLegal informacionLegal = context.informacionLegal();

        if (informacionLegal.tieneCondicionLegalCritica()) {
            if (!context.esRechazado()) {
                context.establecerNivelRiesgo(NivelRiesgo.ALTO);
            }

            return new RuleEvaluationResult(
                    getType(),
                    true,
                    nivelAntes,
                    context.nivelRiesgoActual(),
                    "La empresa presenta un juicio mercantil en curso, por lo que el riesgo se clasifica como ALTO."
            );
        }

        return new RuleEvaluationResult(
                getType(),
                false,
                nivelAntes,
                context.nivelRiesgoActual(),
                "No se detectó juicio mercantil en curso."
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
     * <p>Aunque tiene un impacto fuerte al fijar el riesgo en {@code ALTO},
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
     * <p>Se recomienda que esta regla se ejecute muy temprano en el flujo,
     * debido a que representa una alerta legal crítica con impacto alto.</p>
     *
     * @return prioridad alta de ejecución
     */
    @Override
    public int getPriority() {
        return 2;
    }
}