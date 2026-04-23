package com.ordenaris.riskengine.domain.rule.impl;



import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.ordenaris.riskengine.domain.enums.NivelRiesgo;
import com.ordenaris.riskengine.domain.enums.ProductoFinanciero;
import com.ordenaris.riskengine.domain.model.DatosContables;
import com.ordenaris.riskengine.domain.model.EvaluationContext;
import com.ordenaris.riskengine.domain.model.EvaluationRequest;
import com.ordenaris.riskengine.domain.model.HistorialPagos;
import com.ordenaris.riskengine.domain.model.InformacionLegal;

/**
 * Pruebas unitarias para DemandaLegalAbiertaRule.
 *
 * Valida el comportamiento de la regla cuando:
 * - Existe juicio mercantil activo
 * - No existe juicio mercantil activo
 * - Hay alertas legales no críticas
 * - El contexto ya viene en RECHAZADO
 * - Falta información obligatoria
 */
class DemandaLegalAbiertaRuleTest {

    // ========================
    // Batería de datos reutilizable
    // ========================

    // Solicitud base estándar
    private final EvaluationRequest requestBase = new EvaluationRequest(
            "EMP-TEST",
            new BigDecimal("15000"),
            ProductoFinanciero.LINEA_OPERATIVA,
            LocalDate.now()
    );

    // Solicitud alternativa con producto estricto
    private final EvaluationRequest requestProductoEstricto = new EvaluationRequest(
            "EMP-LEGAL-STRICT-TEST",
            new BigDecimal("40000"),
            ProductoFinanciero.ARRENDAMIENTO_FINANCIERO,
            LocalDate.now()
    );

    // Datos contables de empresa madura
    private final DatosContables datosEmpresaMadura = new DatosContables(
            new BigDecimal("120000"),
            new BigDecimal("45000"),
            new BigDecimal("250000"),
            LocalDate.of(2019, 5, 10)
    );

    // Datos contables de empresa nueva
    private final DatosContables datosEmpresaNueva = new DatosContables(
            new BigDecimal("30000"),
            new BigDecimal("12000"),
            new BigDecimal("60000"),
            LocalDate.now().minusMonths(8)
    );

    // Historial limpio, irrelevante para esta regla
    private final HistorialPagos historialBase = new HistorialPagos(
            false,
            false,
            false
    );

    // Historial excelente, también irrelevante para esta regla
    private final HistorialPagos historialExcelente = new HistorialPagos(
            false,
            true,
            true
    );

    // Información legal sin problemas
    private final InformacionLegal legalBase = new InformacionLegal(
            false,
            false,
            false,
            ""
    );

    // Información legal crítica: juicio mercantil en curso
    private final InformacionLegal legalConJuicioMercantil = new InformacionLegal(
            true,
            true,
            false,
            "Existe juicio mercantil activo"
    );

    // Información legal con alertas, pero sin juicio mercantil
    private final InformacionLegal legalConAlertasNoCriticas = new InformacionLegal(
            false,
            true,
            true,
            "Existen demandas y embargos, pero no juicio mercantil activo"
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

    private EvaluationContext crearContextoBase(InformacionLegal legal) {
        return crearContexto(requestBase, datosEmpresaMadura, historialBase, legal);
    }

    /**
     * Caso 1:
     * Debe establecer el riesgo en ALTO cuando existe juicio mercantil en curso.
     */
    @Test
    void shouldSetHighRiskWhenThereIsActiveLegalClaim() {

        EvaluationContext context = crearContextoBase(legalConJuicioMercantil);
        DemandaLegalAbiertaRule rule = new DemandaLegalAbiertaRule();

        var result = rule.evaluate(context);

        assertTrue(result.aplica(), "La regla debe aplicarse");
        assertEquals(NivelRiesgo.ALTO, context.nivelRiesgoActual(), "El riesgo debe quedar en ALTO");
        assertEquals(NivelRiesgo.BAJO, result.nivelAntes(), "El nivel inicial debe ser BAJO");
        assertEquals(NivelRiesgo.ALTO, result.nivelDespues(), "El nivel final debe ser ALTO");
        assertTrue(result.cambioNivel(), "Debe haber cambio de nivel");
        assertTrue(result.aumentoRiesgo(), "La regla debe aumentar el riesgo");
        assertFalse(result.esRechazo(), "No debe ser rechazo");
    }

    /**
     * Caso 2:
     * No debe modificar el nivel de riesgo cuando no existe juicio mercantil activo.
     */
    @Test
    void shouldKeepRiskWhenThereIsNoActiveLegalClaim() {

        EvaluationContext context = crearContextoBase(legalBase);
        DemandaLegalAbiertaRule rule = new DemandaLegalAbiertaRule();

        var result = rule.evaluate(context);

        assertFalse(result.aplica(), "La regla no debe aplicarse");
        assertEquals(NivelRiesgo.BAJO, context.nivelRiesgoActual(), "El riesgo debe permanecer en BAJO");
        assertEquals(NivelRiesgo.BAJO, result.nivelAntes(), "El nivel inicial debe ser BAJO");
        assertEquals(NivelRiesgo.BAJO, result.nivelDespues(), "El nivel final debe permanecer en BAJO");
        assertTrue(result.sinImpacto(), "No debe haber impacto");
        assertFalse(result.cambioNivel(), "No debe cambiar el nivel");
    }

    /**
     * Caso 3:
     * Aunque existan otras alertas legales, esta regla no debe aplicarse
     * si no existe juicio mercantil en curso.
     */
    @Test
    void shouldNotApplyWhenThereAreLegalAlertsButNoActiveCommercialClaim() {

        EvaluationContext context = crearContexto(
                requestBase,
                datosEmpresaMadura,
                historialExcelente,
                legalConAlertasNoCriticas
        );

        DemandaLegalAbiertaRule rule = new DemandaLegalAbiertaRule();

        var result = rule.evaluate(context);

        assertFalse(result.aplica(), "La regla no debe aplicarse sin juicio mercantil activo");
        assertEquals(NivelRiesgo.BAJO, context.nivelRiesgoActual(), "El riesgo debe permanecer en BAJO");
        assertTrue(result.sinImpacto(), "La regla no debe generar impacto");
        assertFalse(result.cambioNivel(), "No debe cambiar el nivel");
    }

    /**
     * Caso 4:
     * Si el contexto ya viene en estado RECHAZADO, la regla debe respetar ese estado
     * aun cuando exista juicio mercantil activo.
     */
    @Test
    void shouldKeepRejectedWhenContextWasAlreadyRejectedAndLegalClaimExists() {

        EvaluationContext context = crearContexto(
                requestProductoEstricto,
                datosEmpresaNueva,
                historialBase,
                legalConJuicioMercantil
        );

        // Simula que una regla previa ya dejó el contexto en RECHAZADO
        context.establecerNivelRiesgo(NivelRiesgo.RECHAZADO);

        DemandaLegalAbiertaRule rule = new DemandaLegalAbiertaRule();

        var result = rule.evaluate(context);

        assertTrue(result.aplica(), "La regla debe seguir aplicándose");
        assertEquals(NivelRiesgo.RECHAZADO, context.nivelRiesgoActual(), "Debe mantenerse en RECHAZADO");
        assertEquals(NivelRiesgo.RECHAZADO, result.nivelAntes(), "El nivel antes ya era RECHAZADO");
        assertEquals(NivelRiesgo.RECHAZADO, result.nivelDespues(), "El nivel después debe seguir en RECHAZADO");
        assertFalse(result.cambioNivel(), "No debe cambiar el nivel porque ya estaba en RECHAZADO");
        assertTrue(result.esRechazo(), "El resultado final sigue siendo rechazo");
    }

    /**
     * Caso 5:
     * Debe fallar al construir el contexto cuando la información legal es nula.
     */
    @Test
    void shouldThrowExceptionWhenCreatingContextWithNullInformacionLegal() {

        assertThrows(
                NullPointerException.class,
                () -> crearContexto(
                        requestBase,
                        datosEmpresaMadura,
                        historialBase,
                        null
                ),
                "Debe fallar al crear el contexto cuando informacionLegal es nula"
        );
    }
}