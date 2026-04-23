package com.ordenaris.riskengine.domain.rule.impl;


import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.ordenaris.riskengine.domain.enums.NivelRiesgo;
import com.ordenaris.riskengine.domain.enums.ProductoFinanciero;
import com.ordenaris.riskengine.domain.exception.BusinessException;
import com.ordenaris.riskengine.domain.model.DatosContables;
import com.ordenaris.riskengine.domain.model.EvaluationContext;
import com.ordenaris.riskengine.domain.model.EvaluationRequest;
import com.ordenaris.riskengine.domain.model.HistorialPagos;
import com.ordenaris.riskengine.domain.model.InformacionLegal;

/**
 * Pruebas unitarias para DeudaActivaRule.
 *
 * Valida el comportamiento de la regla cuando:
 * - Existe deuda vencida crítica
 * - No existe deuda crítica
 * - El contexto ya viene en RECHAZADO
 * - El historial es excelente pero no tiene deuda
 * - Falta información obligatoria
 */
class DeudaActivaRuleTest {

    // ========================
    // Batería de datos reutilizable
    // ========================

    // Solicitud base estándar
    private final EvaluationRequest requestBase = new EvaluationRequest(
            "EMP-TEST",
            new BigDecimal("10000"),
            ProductoFinanciero.LINEA_OPERATIVA,
            LocalDate.now()
    );

    // Solicitud alternativa con producto estricto
    private final EvaluationRequest requestProductoEstricto = new EvaluationRequest(
            "EMP-STRICT-TEST",
            new BigDecimal("25000"),
            ProductoFinanciero.ARRENDAMIENTO_FINANCIERO,
            LocalDate.now()
    );

    // Datos contables de empresa madura
    private final DatosContables datosEmpresaMadura = new DatosContables(
            new BigDecimal("100000"),
            new BigDecimal("50000"),
            new BigDecimal("200000"),
            LocalDate.of(2020, 1, 1)
    );

    // Datos contables de empresa relativamente nueva
    private final DatosContables datosEmpresaNueva = new DatosContables(
            new BigDecimal("25000"),
            new BigDecimal("10000"),
            new BigDecimal("40000"),
            LocalDate.now().minusMonths(10)
    );

    // Historial con deuda crítica: debe disparar rechazo
    private final HistorialPagos historialConDeuda = new HistorialPagos(
            true,
            false,
            false
    );

    // Historial sin deuda y sin comportamiento destacable
    private final HistorialPagos historialSinDeuda = new HistorialPagos(
            false,
            false,
            false
    );

    // Historial excelente, pero sin deuda crítica
    private final HistorialPagos historialExcelente = new HistorialPagos(
            false,
            true,
            true
    );

    // Información legal limpia
    private final InformacionLegal legalBase = new InformacionLegal(
            false,
            false,
            false,
            ""
    );

    // Información legal con alertas, irrelevantes para esta regla
    private final InformacionLegal legalConAlertas = new InformacionLegal(
            true,
            true,
            false,
            "Juicio mercantil activo"
    );

    // ========================
    // Helpers
    // ========================

    private EvaluationContext crearContexto(
            EvaluationRequest request,
            DatosContables datos,
            HistorialPagos historial,
            InformacionLegal legal
    ) {
        return new EvaluationContext(request, datos, historial, legal);
    }

    private EvaluationContext crearContextoBase(HistorialPagos historial) {
        return crearContexto(requestBase, datosEmpresaMadura, historial, legalBase);
    }

    /**
     * Caso 1:
     * Debe establecer el riesgo en RECHAZADO cuando hay deuda vencida mayor a 90 días.
     */
    @Test
    void shouldSetRejectedWhenDebtOver90DaysExists() {

        EvaluationContext context = crearContextoBase(historialConDeuda);
        DeudaActivaRule rule = new DeudaActivaRule();

        var result = rule.evaluate(context);

        assertTrue(result.aplica(), "La regla debe aplicarse");
        assertEquals(NivelRiesgo.RECHAZADO, context.nivelRiesgoActual(), "El riesgo debe ser RECHAZADO");
        assertEquals(NivelRiesgo.BAJO, result.nivelAntes(), "El nivel inicial debe ser BAJO");
        assertEquals(NivelRiesgo.RECHAZADO, result.nivelDespues(), "El nivel final debe ser RECHAZADO");
        assertTrue(result.esRechazo(), "El resultado debe indicar rechazo");
        assertTrue(result.cambioNivel(), "Debe haber cambio de nivel");
    }

    /**
     * Caso 2:
     * No debe modificar el nivel de riesgo cuando no existe deuda crítica.
     */
    @Test
    void shouldKeepRiskWhenNoCriticalDebtExists() {

        EvaluationContext context = crearContextoBase(historialSinDeuda);
        DeudaActivaRule rule = new DeudaActivaRule();

        var result = rule.evaluate(context);

        assertFalse(result.aplica(), "La regla no debe aplicarse");
        assertEquals(NivelRiesgo.BAJO, context.nivelRiesgoActual(), "El riesgo debe permanecer en BAJO");
        assertEquals(NivelRiesgo.BAJO, result.nivelAntes(), "El nivel inicial debe ser BAJO");
        assertEquals(NivelRiesgo.BAJO, result.nivelDespues(), "El nivel final debe permanecer en BAJO");
        assertTrue(result.sinImpacto(), "El resultado debe indicar que no hubo impacto");
        assertFalse(result.esRechazo(), "No debe considerarse rechazo");
    }

    /**
     * Caso 3:
     * Aunque el historial sea excelente, esta regla no debe aplicarse
     * si no existe deuda crítica.
     */
    @Test
    void shouldNotApplyWhenHistoryIsExcellentButThereIsNoCriticalDebt() {

        EvaluationContext context = crearContextoBase(historialExcelente);
        DeudaActivaRule rule = new DeudaActivaRule();

        var result = rule.evaluate(context);

        assertFalse(result.aplica(), "La regla no debe aplicarse si no existe deuda crítica");
        assertEquals(NivelRiesgo.BAJO, context.nivelRiesgoActual(), "El riesgo debe permanecer en BAJO");
        assertTrue(result.sinImpacto(), "La regla no debe generar impacto");
        assertFalse(result.cambioNivel(), "No debe cambiar el nivel");
    }

    /**
     * Caso 4:
     * Si el contexto ya viene en estado RECHAZADO, la regla debe mantenerlo en RECHAZADO.
     * Este escenario valida consistencia del comportamiento ante un estado previo severo.
     */
    @Test
    void shouldKeepRejectedWhenContextWasAlreadyRejectedAndDebtStillExists() {

        EvaluationContext context = crearContexto(
                requestProductoEstricto,
                datosEmpresaNueva,
                historialConDeuda,
                legalConAlertas
        );

        // Simula que otra regla anterior ya dejó el contexto en RECHAZADO
        context.establecerNivelRiesgo(NivelRiesgo.RECHAZADO);

        DeudaActivaRule rule = new DeudaActivaRule();

        var result = rule.evaluate(context);

        assertTrue(result.aplica(), "La regla debe seguir aplicándose");
        assertEquals(NivelRiesgo.RECHAZADO, context.nivelRiesgoActual(), "Debe mantenerse en RECHAZADO");
        assertEquals(NivelRiesgo.RECHAZADO, result.nivelAntes(), "El nivel antes ya era RECHAZADO");
        assertEquals(NivelRiesgo.RECHAZADO, result.nivelDespues(), "El nivel después debe seguir en RECHAZADO");
        assertTrue(result.esRechazo(), "El resultado debe seguir siendo rechazo");
    }

    /**
     * Caso 5:
     * Debe lanzar BusinessException si no existe historial de pagos.
     */
    @Test
    void shouldThrowExceptionWhenCreatingContextWithNullHistorialPagos() {

        assertThrows(
                NullPointerException.class,
                () -> crearContexto(
                        requestBase,
                        datosEmpresaMadura,
                        null,
                        legalBase
                ),
                "Debe fallar al crear el contexto cuando historialPagos es nulo"
        );
    }
    
}