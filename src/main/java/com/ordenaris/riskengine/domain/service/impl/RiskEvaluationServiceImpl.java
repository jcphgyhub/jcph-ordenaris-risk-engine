package com.ordenaris.riskengine.domain.service.impl;


import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.ordenaris.riskengine.domain.enums.NivelRiesgo;
import com.ordenaris.riskengine.domain.model.EvaluationContext;
import com.ordenaris.riskengine.domain.result.EvaluationResult;
import com.ordenaris.riskengine.domain.result.RuleEvaluationResult;
import com.ordenaris.riskengine.domain.rule.RiskRule;
import com.ordenaris.riskengine.domain.service.RiskEvaluationService;

/**
 * Implementación concreta del motor central de evaluación de riesgo.
 *
 * <p>Su responsabilidad es ejecutar las reglas de negocio sobre un contexto
 * de evaluación, acumular los resultados individuales, consolidar el nivel
 * de riesgo final y construir el motivo final de la decisión.</p>
 *
 * <p><b>Arquitectura hexagonal:</b></p>
 * <p>Aunque esta clase está registrada como bean de Spring para efectos de
 * ensamblaje de la aplicación, su lógica pertenece al núcleo del negocio
 * porque opera únicamente con modelos y reglas del dominio.</p>
 */
@Service
public class RiskEvaluationServiceImpl implements RiskEvaluationService {

    /**
     * Conjunto de reglas del dominio que deben ejecutarse durante la evaluación.
     */
    private final List<RiskRule> rules;

    /**
     * Construye el motor con el conjunto de reglas a ejecutar.
     *
     * <p>Las reglas se copian de forma defensiva y se ordenan por prioridad
     * para garantizar ejecución consistente.</p>
     *
     * @param rules lista de reglas del dominio
     */
    public RiskEvaluationServiceImpl(List<RiskRule> rules) {
        Objects.requireNonNull(rules, "rules es obligatorio");

        if (rules.isEmpty()) {
            throw new IllegalArgumentException("El motor requiere al menos una regla");
        }

        this.rules = List.copyOf(
                rules.stream()
                        .sorted(Comparator.comparingInt(RiskRule::getPriority))
                        .toList()
        );
    }

    /**
     * Ejecuta la evaluación de riesgo sobre el contexto recibido.
     *
     * <p>El motor ejecuta las reglas en orden de prioridad, acumula los
     * resultados individuales y construye un {@link EvaluationResult}
     * con la clasificación final y el motivo consolidado.</p>
     *
     * <p>Si una regla terminal deja el contexto en estado rechazado,
     * el motor detiene la ejecución posterior.</p>
     *
     * @param context contexto completo de evaluación
     * @return resultado final del motor
     */
    @Override
    public EvaluationResult evaluate(EvaluationContext context) {
        Objects.requireNonNull(context, "context es obligatorio");

        List<RuleEvaluationResult> ruleResults = new ArrayList<>();

        for (RiskRule rule : rules) {
            RuleEvaluationResult result = rule.evaluate(context);
            ruleResults.add(result);

            if (rule.isTerminal() && context.esRechazado()) {
                break;
            }
        }

        return new EvaluationResult(
                context.evaluationRequest().empresaId(),
                context.nivelRiesgoActual(),
                construirMotivoFinal(ruleResults, context.nivelRiesgoActual()),
                ruleResults
        );
    }

    /**
     * Construye el motivo final del resultado de evaluación.
     *
     * <p>Estrategia:</p>
     * <ul>
     *   <li>Si alguna regla aplicada produjo rechazo, se prioriza su motivo.</li>
     *   <li>Si no hay rechazo, se concatenan los motivos de las reglas aplicadas.</li>
     *   <li>Si ninguna regla aplicó, se devuelve un motivo genérico.</li>
     * </ul>
     *
     * @param ruleResults lista de resultados individuales de reglas
     * @param nivelFinal nivel de riesgo final consolidado
     * @return motivo final del resultado
     */
    private String construirMotivoFinal(List<RuleEvaluationResult> ruleResults, NivelRiesgo nivelFinal) {
        List<RuleEvaluationResult> aplicadas = ruleResults.stream()
                .filter(RuleEvaluationResult::aplica)
                .toList();

        if (aplicadas.isEmpty()) {
            return "La evaluación no presentó hallazgos relevantes; el nivel final se determinó con base en la ejecución estándar del motor.";
        }

        if (nivelFinal.esRechazado()) {
            return aplicadas.stream()
                    .filter(RuleEvaluationResult::esRechazo)
                    .map(RuleEvaluationResult::motivo)
                    .findFirst()
                    .orElse("La evaluación fue rechazada por una condición crítica del negocio.");
        }

        return aplicadas.stream()
                .map(RuleEvaluationResult::motivo)
                .collect(Collectors.joining(" "));
    }

    /**
     * Obtiene la lista de reglas configuradas en el motor.
     *
     * @return reglas configuradas
     */
    public List<RiskRule> rules() {
        return rules;
    }
}