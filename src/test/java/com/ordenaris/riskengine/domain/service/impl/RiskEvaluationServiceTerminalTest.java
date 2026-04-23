package com.ordenaris.riskengine.domain.service.impl;



import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.ordenaris.riskengine.domain.enums.NivelRiesgo;
import com.ordenaris.riskengine.domain.enums.ProductoFinanciero;
import com.ordenaris.riskengine.domain.enums.RuleType;
import com.ordenaris.riskengine.domain.model.DatosContables;
import com.ordenaris.riskengine.domain.model.EvaluationContext;
import com.ordenaris.riskengine.domain.model.EvaluationRequest;
import com.ordenaris.riskengine.domain.model.HistorialPagos;
import com.ordenaris.riskengine.domain.model.InformacionLegal;
import com.ordenaris.riskengine.domain.result.EvaluationResult;
import com.ordenaris.riskengine.domain.result.RuleEvaluationResult;
import com.ordenaris.riskengine.domain.rule.RiskRule;

/**
 * Pruebas unitarias para validar comportamiento terminal del motor.
 *
 * Verifica que cuando una regla terminal se activa:
 * - El flujo se detiene correctamente
 * - No se ejecutan reglas posteriores
 * - El resultado final queda en RECHAZADO
 * - El motivo final prioriza la causa terminal
 */
class RiskEvaluationServiceTerminalTest {

    // ========================
    // Batería de datos reutilizable
    // ========================

    private final EvaluationRequest requestBase = new EvaluationRequest(
            "EMP-TERMINAL-TEST",
            new BigDecimal("30000"),
            ProductoFinanciero.LINEA_OPERATIVA,
            LocalDate.now()
    );

    private final DatosContables datosBase = new DatosContables(
            new BigDecimal("100000"),
            new BigDecimal("30000"),
            new BigDecimal("180000"),
            LocalDate.of(2020, 1, 1)
    );

    private final HistorialPagos historialBase = new HistorialPagos(
            false,
            false,
            false
    );

    private final InformacionLegal legalBase = new InformacionLegal(
            false,
            false,
            false,
            ""
    );

    private EvaluationContext crearContextoBase() {
        return new EvaluationContext(requestBase, datosBase, historialBase, legalBase);
    }

    // ========================
    // Reglas fake para probar corte terminal
    // ========================

    /**
     * Regla fake que solo registra su ejecución.
     */
    private static final class TrackingRule implements RiskRule {

        private final RuleType ruleType;
        private final int priority;
        private final List<String> executionLog;

        private TrackingRule(RuleType ruleType, int priority, List<String> executionLog) {
            this.ruleType = ruleType;
            this.priority = priority;
            this.executionLog = executionLog;
        }

        @Override
        public RuleEvaluationResult evaluate(EvaluationContext context) {
            executionLog.add(ruleType.name());

            return new RuleEvaluationResult(
                    ruleType,
                    false,
                    context.nivelRiesgoActual(),
                    context.nivelRiesgoActual(),
                    "Regla ejecutada sin impacto"
            );
        }

        @Override
        public RuleType getType() {
            return ruleType;
        }

        @Override
        public boolean isTerminal() {
            return false;
        }

        @Override
        public int getPriority() {
            return priority;
        }
    }

    /**
     * Regla terminal fake que cambia el contexto a RECHAZADO.
     */
    private static final class TerminalRejectRule implements RiskRule {

        private final RuleType ruleType;
        private final int priority;
        private final List<String> executionLog;

        private TerminalRejectRule(RuleType ruleType, int priority, List<String> executionLog) {
            this.ruleType = ruleType;
            this.priority = priority;
            this.executionLog = executionLog;
        }

        @Override
        public RuleEvaluationResult evaluate(EvaluationContext context) {
            executionLog.add(ruleType.name());

            NivelRiesgo antes = context.nivelRiesgoActual();
            context.establecerNivelRiesgo(NivelRiesgo.RECHAZADO);

            return new RuleEvaluationResult(
                    ruleType,
                    true,
                    antes,
                    context.nivelRiesgoActual(),
                    "La regla terminal marcó la evaluación como RECHAZADO"
            );
        }

        @Override
        public RuleType getType() {
            return ruleType;
        }

        @Override
        public boolean isTerminal() {
            return true;
        }

        @Override
        public int getPriority() {
            return priority;
        }
    }

    /**
     * Regla terminal fake que aplica pero no deja el contexto en RECHAZADO.
     *
     * Este caso sirve para validar que el motor solo corta
     * cuando la regla es terminal y el contexto efectivamente quedó rechazado.
     */
    private static final class TerminalWithoutRejectRule implements RiskRule {

        private final RuleType ruleType;
        private final int priority;
        private final List<String> executionLog;

        private TerminalWithoutRejectRule(RuleType ruleType, int priority, List<String> executionLog) {
            this.ruleType = ruleType;
            this.priority = priority;
            this.executionLog = executionLog;
        }

        @Override
        public RuleEvaluationResult evaluate(EvaluationContext context) {
            executionLog.add(ruleType.name());

            NivelRiesgo antes = context.nivelRiesgoActual();
            context.establecerNivelRiesgo(NivelRiesgo.ALTO);

            return new RuleEvaluationResult(
                    ruleType,
                    true,
                    antes,
                    context.nivelRiesgoActual(),
                    "La regla terminal aplicó, pero no dejó el contexto en rechazo"
            );
        }

        @Override
        public RuleType getType() {
            return ruleType;
        }

        @Override
        public boolean isTerminal() {
            return true;
        }

        @Override
        public int getPriority() {
            return priority;
        }
    }

    /**
     * Caso 1:
     * Debe detener la ejecución cuando una regla terminal
     * deja el contexto en RECHAZADO.
     *
     * Justificación:
     * Este es el comportamiento crítico esperado del motor ante condiciones bloqueantes.
     */
    @Test
    void shouldStopFlowWhenTerminalRuleRejectsContext() {

        List<String> executionLog = new ArrayList<>();

        List<RiskRule> rules = List.of(
                new TrackingRule(RuleType.DEMANDA_LEGAL_ABIERTA, 1, executionLog),
                new TerminalRejectRule(RuleType.DEUDA_ACTIVA, 2, executionLog),
                new TrackingRule(RuleType.HISTORIAL_EXCELENTE, 3, executionLog)
        );

        RiskEvaluationServiceImpl service = new RiskEvaluationServiceImpl(rules);

        EvaluationResult result = service.evaluate(crearContextoBase());

        assertEquals(
                List.of(
                        RuleType.DEMANDA_LEGAL_ABIERTA.name(),
                        RuleType.DEUDA_ACTIVA.name()
                ),
                executionLog,
                "La ejecución debe detenerse después de la regla terminal"
        );
        assertEquals(NivelRiesgo.RECHAZADO, result.nivelRiesgoFinal());
        assertTrue(result.esRechazado());
        assertEquals(2, result.totalReglas());
    }

    /**
     * Caso 2:
     * No debe ejecutar reglas posteriores después de una terminal que rechaza.
     *
     * Justificación:
     * El motor debe evitar evaluaciones innecesarias una vez alcanzado un estado terminal.
     */
    @Test
    void shouldNotExecuteRulesAfterTerminalRejectRule() {

        List<String> executionLog = new ArrayList<>();

        List<RiskRule> rules = List.of(
                new TerminalRejectRule(RuleType.DEUDA_ACTIVA, 1, executionLog),
                new TrackingRule(RuleType.ALTA_SOLICITUD_VS_VENTAS, 2, executionLog),
                new TrackingRule(RuleType.PRODUCTO_ESTRICTO, 3, executionLog)
        );

        RiskEvaluationServiceImpl service = new RiskEvaluationServiceImpl(rules);

        EvaluationResult result = service.evaluate(crearContextoBase());

        assertEquals(List.of(RuleType.DEUDA_ACTIVA.name()), executionLog);
        assertEquals(1, result.totalReglas());
        assertEquals(1, result.reglasAplicadas().size());
        assertEquals(NivelRiesgo.RECHAZADO, result.nivelRiesgoFinal());
    }

    /**
     * Caso 3:
     * Debe priorizar el motivo final de la regla terminal que rechazó.
     *
     * Justificación:
     * La salida del motor debe explicar la causa crítica principal del rechazo.
     */
    @Test
    void shouldUseRejectReasonAsFinalReasonWhenTerminalRuleRejects() {

        List<String> executionLog = new ArrayList<>();

        List<RiskRule> rules = List.of(
                new TrackingRule(RuleType.DEMANDA_LEGAL_ABIERTA, 1, executionLog),
                new TerminalRejectRule(RuleType.DEUDA_ACTIVA, 2, executionLog)
        );

        RiskEvaluationServiceImpl service = new RiskEvaluationServiceImpl(rules);

        EvaluationResult result = service.evaluate(crearContextoBase());

        assertTrue(result.motivoFinal().contains("RECHAZADO"));
        assertTrue(result.esRechazado());
    }

    /**
     * Caso 4:
     * No debe cortar el flujo si una regla terminal aplica,
     * pero no deja el contexto en RECHAZADO.
     *
     * Justificación:
     * El corte depende de dos condiciones:
     * - la regla es terminal
     * - el contexto quedó rechazado
     */
    @Test
    void shouldContinueFlowWhenTerminalRuleDoesNotRejectContext() {

        List<String> executionLog = new ArrayList<>();

        List<RiskRule> rules = List.of(
                new TerminalWithoutRejectRule(RuleType.DEUDA_ACTIVA, 1, executionLog),
                new TrackingRule(RuleType.HISTORIAL_EXCELENTE, 2, executionLog)
        );

        RiskEvaluationServiceImpl service = new RiskEvaluationServiceImpl(rules);

        EvaluationResult result = service.evaluate(crearContextoBase());

        assertEquals(
                List.of(
                        RuleType.DEUDA_ACTIVA.name(),
                        RuleType.HISTORIAL_EXCELENTE.name()
                ),
                executionLog,
                "El flujo no debe detenerse si no hubo rechazo real"
        );
        assertEquals(NivelRiesgo.ALTO, result.nivelRiesgoFinal());
        assertFalse(result.esRechazado());
        assertEquals(2, result.totalReglas());
    }

    /**
     * Caso 5:
     * Debe conservar en los resultados individuales solo las reglas efectivamente ejecutadas
     * antes del corte terminal.
     *
     * Justificación:
     * La trazabilidad del motor debe reflejar solo la ejecución real del flujo.
     */
    @Test
    void shouldKeepOnlyExecutedRulesInFinalTraceWhenTerminalRuleCutsFlow() {

        List<String> executionLog = new ArrayList<>();

        List<RiskRule> rules = List.of(
                new TrackingRule(RuleType.EMPRESA_NUEVA, 1, executionLog),
                new TerminalRejectRule(RuleType.DEUDA_ACTIVA, 2, executionLog),
                new TrackingRule(RuleType.PRODUCTO_ESTRICTO, 3, executionLog),
                new TrackingRule(RuleType.HISTORIAL_EXCELENTE, 4, executionLog)
        );

        RiskEvaluationServiceImpl service = new RiskEvaluationServiceImpl(rules);

        EvaluationResult result = service.evaluate(crearContextoBase());

        assertEquals(2, result.ruleResults().size(), "Solo deben registrarse las reglas ejecutadas");
        assertEquals(RuleType.EMPRESA_NUEVA, result.ruleResults().get(0).ruleType());
        assertEquals(RuleType.DEUDA_ACTIVA, result.ruleResults().get(1).ruleType());
        assertEquals(NivelRiesgo.RECHAZADO, result.nivelRiesgoFinal());
    }
}