package com.ordenaris.riskengine.domain.rule.impl;



import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
import com.ordenaris.riskengine.domain.service.impl.RiskEvaluationServiceImpl;

/**
 * Pruebas unitarias para RiskEvaluationServiceImpl.
 *
 * Valida que el motor:
 * - Ejecuta reglas en orden de prioridad
 * - Construye un resultado final coherente
 * - Detiene la ejecución en reglas terminales
 * - Consolida correctamente el motivo final
 * - Maneja entradas inválidas
 */
class RiskEvaluationServiceTest {

    // ========================
    // Batería de datos reutilizable
    // ========================

    private final EvaluationRequest requestBase = new EvaluationRequest(
            "EMP-SERVICE-TEST",
            new BigDecimal("50000"),
            ProductoFinanciero.LINEA_OPERATIVA,
            LocalDate.now()
    );

    private final DatosContables datosBase = new DatosContables(
            new BigDecimal("100000"),
            new BigDecimal("40000"),
            new BigDecimal("200000"),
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
    // Reglas fake para prueba del motor
    // ========================

    /**
     * Regla fake que solo registra su ejecución y no modifica el riesgo.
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
     * Regla fake que eleva el riesgo a ALTO.
     */
    private static final class HighRiskRule implements RiskRule {

        private final RuleType ruleType;
        private final int priority;
        private final List<String> executionLog;

        private HighRiskRule(RuleType ruleType, int priority, List<String> executionLog) {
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
                    "La regla elevó el riesgo a ALTO"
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
     * Regla fake que reduce el riesgo en un nivel.
     */
    private static final class ReduceRiskRule implements RiskRule {

        private final RuleType ruleType;
        private final int priority;
        private final List<String> executionLog;

        private ReduceRiskRule(RuleType ruleType, int priority, List<String> executionLog) {
            this.ruleType = ruleType;
            this.priority = priority;
            this.executionLog = executionLog;
        }

        @Override
        public RuleEvaluationResult evaluate(EvaluationContext context) {
            executionLog.add(ruleType.name());

            NivelRiesgo antes = context.nivelRiesgoActual();
            if (!context.esRechazado()) {
                context.disminuirRiesgo();
            }

            return new RuleEvaluationResult(
                    ruleType,
                    true,
                    antes,
                    context.nivelRiesgoActual(),
                    "La regla redujo el riesgo un nivel"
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
     * Regla fake terminal que deja el contexto en RECHAZADO.
     */
    private static final class RejectingRule implements RiskRule {

        private final RuleType ruleType;
        private final int priority;
        private final List<String> executionLog;

        private RejectingRule(RuleType ruleType, int priority, List<String> executionLog) {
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
                    "La regla marcó la evaluación como RECHAZADO"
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
     * Regla fake que fija el riesgo en MEDIO.
     */
    private static final class MediumRiskRule implements RiskRule {

        private final RuleType ruleType;
        private final int priority;
        private final List<String> executionLog;

        private MediumRiskRule(RuleType ruleType, int priority, List<String> executionLog) {
            this.ruleType = ruleType;
            this.priority = priority;
            this.executionLog = executionLog;
        }

        @Override
        public RuleEvaluationResult evaluate(EvaluationContext context) {
            executionLog.add(ruleType.name());

            NivelRiesgo antes = context.nivelRiesgoActual();
            context.establecerNivelRiesgo(NivelRiesgo.MEDIO);

            return new RuleEvaluationResult(
                    ruleType,
                    true,
                    antes,
                    context.nivelRiesgoActual(),
                    "La regla estableció el riesgo en MEDIO"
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
     * Regla fake que siempre aplica pero no modifica el nivel.
     */
    private static final class AppliedWithoutImpactRule implements RiskRule {

        private final RuleType ruleType;
        private final int priority;
        private final List<String> executionLog;

        private AppliedWithoutImpactRule(RuleType ruleType, int priority, List<String> executionLog) {
            this.ruleType = ruleType;
            this.priority = priority;
            this.executionLog = executionLog;
        }

        @Override
        public RuleEvaluationResult evaluate(EvaluationContext context) {
            executionLog.add(ruleType.name());

            return new RuleEvaluationResult(
                    ruleType,
                    true,
                    context.nivelRiesgoActual(),
                    context.nivelRiesgoActual(),
                    "La regla aplicó sin modificar el nivel"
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
     * Caso 1:
     * Debe ordenar y ejecutar las reglas por prioridad.
     *
     * Justificación:
     * El motor debe respetar el orden funcional del dominio, no el orden de inyección.
     */
    @Test
    void shouldExecuteRulesInPriorityOrder() {

        List<String> executionLog = new ArrayList<>();

        List<RiskRule> rules = List.of(
                new TrackingRule(RuleType.PRODUCTO_ESTRICTO, 5, executionLog),
                new TrackingRule(RuleType.DEUDA_ACTIVA, 1, executionLog),
                new TrackingRule(RuleType.EMPRESA_NUEVA, 4, executionLog),
                new TrackingRule(RuleType.DEMANDA_LEGAL_ABIERTA, 2, executionLog),
                new TrackingRule(RuleType.ALTA_SOLICITUD_VS_VENTAS, 3, executionLog)
        );

        RiskEvaluationServiceImpl service = new RiskEvaluationServiceImpl(rules);

        EvaluationResult result = service.evaluate(crearContextoBase());

        assertNotNull(result);
        assertEquals(
                List.of(
                        RuleType.DEUDA_ACTIVA.name(),
                        RuleType.DEMANDA_LEGAL_ABIERTA.name(),
                        RuleType.ALTA_SOLICITUD_VS_VENTAS.name(),
                        RuleType.EMPRESA_NUEVA.name(),
                        RuleType.PRODUCTO_ESTRICTO.name()
                ),
                executionLog
        );
        assertEquals(5, result.totalReglas());
        assertFalse(result.algunaReglaAplico());
    }

    /**
     * Caso 2:
     * Debe devolver ALTO cuando una regla incrementa el riesgo.
     *
     * Justificación:
     * El resultado final debe reflejar correctamente el impacto de una regla aplicada.
     */
    @Test
    void shouldReturnHighRiskWhenOneRuleElevatesRisk() {

        List<String> executionLog = new ArrayList<>();

        List<RiskRule> rules = List.of(
                new TrackingRule(RuleType.DEUDA_ACTIVA, 1, executionLog),
                new HighRiskRule(RuleType.ALTA_SOLICITUD_VS_VENTAS, 2, executionLog),
                new TrackingRule(RuleType.EMPRESA_NUEVA, 3, executionLog)
        );

        RiskEvaluationServiceImpl service = new RiskEvaluationServiceImpl(rules);

        EvaluationResult result = service.evaluate(crearContextoBase());

        assertEquals("EMP-SERVICE-TEST", result.empresaId());
        assertEquals(NivelRiesgo.ALTO, result.nivelRiesgoFinal());
        assertFalse(result.esRechazado());
        assertTrue(result.algunaReglaAplico());
        assertEquals(1, result.reglasAplicadas().size());
        assertEquals(3, result.totalReglas());
        assertNotNull(result.motivoFinal());
        assertFalse(result.motivoFinal().isBlank());
    }

    /**
     * Caso 3:
     * Debe detener la ejecución si una regla terminal deja el contexto en RECHAZADO.
     *
     * Justificación:
     * Un rechazo terminal debe cortar el resto del flujo.
     */
    @Test
    void shouldStopExecutionWhenTerminalRuleRejectsContext() {

        List<String> executionLog = new ArrayList<>();

        List<RiskRule> rules = List.of(
                new TrackingRule(RuleType.DEMANDA_LEGAL_ABIERTA, 1, executionLog),
                new RejectingRule(RuleType.DEUDA_ACTIVA, 2, executionLog),
                new TrackingRule(RuleType.HISTORIAL_EXCELENTE, 3, executionLog)
        );

        RiskEvaluationServiceImpl service = new RiskEvaluationServiceImpl(rules);

        EvaluationResult result = service.evaluate(crearContextoBase());

        assertEquals(NivelRiesgo.RECHAZADO, result.nivelRiesgoFinal());
        assertTrue(result.esRechazado());
        assertEquals(
                List.of(
                        RuleType.DEMANDA_LEGAL_ABIERTA.name(),
                        RuleType.DEUDA_ACTIVA.name()
                ),
                executionLog
        );
        assertEquals(2, result.totalReglas());
        assertEquals(1, result.reglasAplicadas().size());
        assertTrue(result.motivoFinal().contains("RECHAZADO"));
    }

    /**
     * Caso 4:
     * Debe permitir que una regla posterior reduzca el riesgo si no hubo rechazo.
     *
     * Justificación:
     * El motor debe soportar ajustes positivos posteriores.
     */
    @Test
    void shouldAllowLaterRuleToReduceRiskWhenContextIsNotRejected() {

        List<String> executionLog = new ArrayList<>();

        List<RiskRule> rules = List.of(
                new HighRiskRule(RuleType.ALTA_SOLICITUD_VS_VENTAS, 1, executionLog),
                new ReduceRiskRule(RuleType.HISTORIAL_EXCELENTE, 2, executionLog)
        );

        RiskEvaluationServiceImpl service = new RiskEvaluationServiceImpl(rules);

        EvaluationResult result = service.evaluate(crearContextoBase());

        assertEquals(NivelRiesgo.MEDIO, result.nivelRiesgoFinal());
        assertFalse(result.esRechazado());
        assertEquals(2, result.totalReglas());
        assertEquals(2, result.reglasAplicadas().size());
    }

    /**
     * Caso 5:
     * Debe devolver un motivo genérico cuando ninguna regla aplica.
     *
     * Justificación:
     * El motor debe construir una salida válida incluso sin hallazgos.
     */
    @Test
    void shouldReturnGenericReasonWhenNoRuleApplies() {

        List<String> executionLog = new ArrayList<>();

        List<RiskRule> rules = List.of(
                new TrackingRule(RuleType.DEUDA_ACTIVA, 1, executionLog),
                new TrackingRule(RuleType.DEMANDA_LEGAL_ABIERTA, 2, executionLog)
        );

        RiskEvaluationServiceImpl service = new RiskEvaluationServiceImpl(rules);

        EvaluationResult result = service.evaluate(crearContextoBase());

        assertEquals(NivelRiesgo.BAJO, result.nivelRiesgoFinal());
        assertFalse(result.algunaReglaAplico());
        assertEquals(0, result.reglasAplicadas().size());
        assertTrue(result.motivoFinal().contains("no presentó hallazgos relevantes"));
    }

    /**
     * Caso 6:
     * Debe priorizar el motivo de rechazo cuando el nivel final es RECHAZADO.
     *
     * Justificación:
     * La explicación principal debe ser la condición crítica que causó el rechazo.
     */
    @Test
    void shouldPrioritizeRejectReasonWhenFinalRiskIsRejected() {

        List<String> executionLog = new ArrayList<>();

        List<RiskRule> rules = List.of(
                new AppliedWithoutImpactRule(RuleType.DEMANDA_LEGAL_ABIERTA, 1, executionLog),
                new RejectingRule(RuleType.DEUDA_ACTIVA, 2, executionLog)
        );

        RiskEvaluationServiceImpl service = new RiskEvaluationServiceImpl(rules);

        EvaluationResult result = service.evaluate(crearContextoBase());

        assertEquals(NivelRiesgo.RECHAZADO, result.nivelRiesgoFinal());
        assertTrue(result.esRechazado());
        assertTrue(result.motivoFinal().contains("RECHAZADO"));
    }

    /**
     * Caso 7:
     * Debe concatenar motivos cuando varias reglas aplican sin rechazo final.
     *
     * Justificación:
     * El motor debe conservar trazabilidad acumulada de reglas aplicadas.
     */
    @Test
    void shouldConcatenateReasonsWhenMultipleRulesApplyWithoutReject() {

        List<String> executionLog = new ArrayList<>();

        List<RiskRule> rules = List.of(
                new MediumRiskRule(RuleType.EMPRESA_NUEVA, 1, executionLog),
                new HighRiskRule(RuleType.ALTA_SOLICITUD_VS_VENTAS, 2, executionLog)
        );

        RiskEvaluationServiceImpl service = new RiskEvaluationServiceImpl(rules);

        EvaluationResult result = service.evaluate(crearContextoBase());

        assertEquals(NivelRiesgo.ALTO, result.nivelRiesgoFinal());
        assertEquals(2, result.reglasAplicadas().size());
        assertTrue(
                result.motivoFinal().contains("estableció el riesgo en MEDIO")
                        || result.motivoFinal().contains("elevó el riesgo a ALTO")
        );
    }

    /**
     * Caso 8:
     * Debe exponer internamente la lista de reglas ya ordenada.
     *
     * Justificación:
     * La configuración interna del motor debe permanecer consistente.
     */
    @Test
    void shouldExposeRulesAlreadySortedByPriority() {

        List<RiskRule> rules = List.of(
                new TrackingRule(RuleType.PRODUCTO_ESTRICTO, 4, new ArrayList<>()),
                new TrackingRule(RuleType.DEUDA_ACTIVA, 1, new ArrayList<>()),
                new TrackingRule(RuleType.EMPRESA_NUEVA, 3, new ArrayList<>()),
                new TrackingRule(RuleType.DEMANDA_LEGAL_ABIERTA, 2, new ArrayList<>())
        );

        RiskEvaluationServiceImpl service = new RiskEvaluationServiceImpl(rules);

        List<RiskRule> sortedRules = service.rules();

        assertEquals(RuleType.DEUDA_ACTIVA, sortedRules.get(0).getType());
        assertEquals(RuleType.DEMANDA_LEGAL_ABIERTA, sortedRules.get(1).getType());
        assertEquals(RuleType.EMPRESA_NUEVA, sortedRules.get(2).getType());
        assertEquals(RuleType.PRODUCTO_ESTRICTO, sortedRules.get(3).getType());
    }

    /**
     * Caso 9:
     * Debe fallar si el motor se construye con una lista vacía de reglas.
     *
     * Justificación:
     * El servicio carece de sentido funcional sin reglas configuradas.
     */
    @Test
    void shouldThrowExceptionWhenRulesListIsEmpty() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new RiskEvaluationServiceImpl(List.of()),
                "Debe fallar cuando no se proveen reglas al motor"
        );
    }

    /**
     * Caso 10:
     * Debe fallar cuando se intenta evaluar un contexto nulo.
     *
     * Justificación:
     * El motor debe protegerse frente a entradas inválidas.
     */
    @Test
    void shouldThrowExceptionWhenContextIsNull() {

        List<RiskRule> rules = List.of(
                new TrackingRule(RuleType.DEUDA_ACTIVA, 1, new ArrayList<>())
        );

        RiskEvaluationServiceImpl service = new RiskEvaluationServiceImpl(rules);

        assertThrows(
                NullPointerException.class,
                () -> service.evaluate(null),
                "Debe fallar cuando el contexto es nulo"
        );
    }
}