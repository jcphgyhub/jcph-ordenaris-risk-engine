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
 * Pruebas unitarias para ProductoEstrictoRule.
 *
 * Valida el comportamiento de la regla cuando:
 * - El producto es ARRENDAMIENTO_FINANCIERO y el riesgo actual es BAJO
 * - El producto es ARRENDAMIENTO_FINANCIERO y el riesgo actual es MEDIO
 * - El producto no es estricto
 * - El contexto ya viene en RECHAZADO
 * - Falta información obligatoria
 */
class ProductoEstrictoRuleTest {

    // ========================
    // Batería de datos reutilizable
    // ========================

    // Solicitud base con producto estricto
    private final EvaluationRequest requestProductoEstricto = new EvaluationRequest(
            "EMP-STRICT-TEST",
            new BigDecimal("40000"),
            ProductoFinanciero.ARRENDAMIENTO_FINANCIERO,
            LocalDate.now()
    );

    // Solicitud con producto no estricto: línea operativa
    private final EvaluationRequest requestLineaOperativa = new EvaluationRequest(
            "EMP-LINE-TEST",
            new BigDecimal("25000"),
            ProductoFinanciero.LINEA_OPERATIVA,
            LocalDate.now()
    );

    // Solicitud con producto no estricto: crédito revolvente
    private final EvaluationRequest requestCreditoRevolvente = new EvaluationRequest(
            "EMP-REVOLVING-TEST",
            new BigDecimal("30000"),
            ProductoFinanciero.CREDITO_REVOLVENTE,
            LocalDate.now()
    );

    // Datos contables de empresa madura
    private final DatosContables datosEmpresaMadura = new DatosContables(
            new BigDecimal("120000"),
            new BigDecimal("40000"),
            new BigDecimal("250000"),
            LocalDate.of(2020, 1, 1)
    );

    // Datos contables alternativos
    private final DatosContables datosAlternativos = new DatosContables(
            new BigDecimal("70000"),
            new BigDecimal("22000"),
            new BigDecimal("160000"),
            LocalDate.of(2021, 7, 15)
    );

    // Historial base sin impacto para esta regla
    private final HistorialPagos historialBase = new HistorialPagos(
            false,
            false,
            false
    );

    // Historial excelente, irrelevante para esta regla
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

    // Información legal con alertas secundarias, irrelevantes para esta regla
    private final InformacionLegal legalConAlertas = new InformacionLegal(
            false,
            true,
            true,
            "Existen observaciones legales secundarias"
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

    private EvaluationContext crearContextoBase(EvaluationRequest request) {
        return crearContexto(request, datosEmpresaMadura, historialBase, legalBase);
    }

    /**
     * Caso 1:
     * Debe incrementar el riesgo de BAJO a MEDIO cuando el producto
     * es ARRENDAMIENTO_FINANCIERO.
     */
    @Test
    void shouldIncreaseRiskFromLowToMediumWhenProductIsStrict() {

        EvaluationContext context = crearContextoBase(requestProductoEstricto);
        ProductoEstrictoRule rule = new ProductoEstrictoRule();

        var result = rule.evaluate(context);

        assertTrue(result.aplica(), "La regla debe aplicarse");
        assertEquals(NivelRiesgo.MEDIO, context.nivelRiesgoActual(), "El riesgo debe subir a MEDIO");
        assertEquals(NivelRiesgo.BAJO, result.nivelAntes(), "El nivel inicial debe ser BAJO");
        assertEquals(NivelRiesgo.MEDIO, result.nivelDespues(), "El nivel final debe ser MEDIO");
        assertTrue(result.cambioNivel(), "Debe existir cambio de nivel");
        assertTrue(result.aumentoRiesgo(), "La regla debe aumentar el riesgo");
        assertFalse(result.esRechazo(), "No debe ser rechazo");
    }

    /**
     * Caso 2:
     * Debe incrementar el riesgo de MEDIO a ALTO cuando el producto
     * es ARRENDAMIENTO_FINANCIERO y el contexto ya estaba en MEDIO.
     */
    @Test
    void shouldIncreaseRiskFromMediumToHighWhenProductIsStrict() {

        EvaluationContext context = crearContexto(
                requestProductoEstricto,
                datosAlternativos,
                historialExcelente,
                legalConAlertas
        );
        context.establecerNivelRiesgo(NivelRiesgo.MEDIO);

        ProductoEstrictoRule rule = new ProductoEstrictoRule();

        var result = rule.evaluate(context);

        assertTrue(result.aplica(), "La regla debe aplicarse");
        assertEquals(NivelRiesgo.ALTO, context.nivelRiesgoActual(), "El riesgo debe subir a ALTO");
        assertEquals(NivelRiesgo.MEDIO, result.nivelAntes(), "El nivel inicial debe ser MEDIO");
        assertEquals(NivelRiesgo.ALTO, result.nivelDespues(), "El nivel final debe ser ALTO");
        assertTrue(result.cambioNivel(), "Debe existir cambio de nivel");
        assertTrue(result.aumentoRiesgo(), "La regla debe aumentar el riesgo");
    }

    /**
     * Caso 3:
     * No debe aplicarse cuando el producto es LINEA_OPERATIVA,
     * ya que no es un producto estricto.
     */
    @Test
    void shouldNotApplyWhenProductIsLineaOperativa() {

        EvaluationContext context = crearContextoBase(requestLineaOperativa);
        ProductoEstrictoRule rule = new ProductoEstrictoRule();

        var result = rule.evaluate(context);

        assertFalse(result.aplica(), "La regla no debe aplicarse");
        assertEquals(NivelRiesgo.BAJO, context.nivelRiesgoActual(), "El riesgo debe permanecer en BAJO");
        assertEquals(NivelRiesgo.BAJO, result.nivelAntes(), "El nivel inicial debe ser BAJO");
        assertEquals(NivelRiesgo.BAJO, result.nivelDespues(), "El nivel final debe permanecer en BAJO");
        assertTrue(result.sinImpacto(), "No debe existir impacto");
        assertFalse(result.cambioNivel(), "No debe cambiar el nivel");
    }

    /**
     * Caso 4:
     * Si el contexto ya viene en estado RECHAZADO, la regla debe respetar ese estado
     * aun cuando el producto sea ARRENDAMIENTO_FINANCIERO.
     */
    @Test
    void shouldKeepRejectedWhenContextWasAlreadyRejectedAndProductIsStrict() {

        EvaluationContext context = crearContexto(
                requestProductoEstricto,
                datosAlternativos,
                historialBase,
                legalConAlertas
        );
        context.establecerNivelRiesgo(NivelRiesgo.RECHAZADO);

        ProductoEstrictoRule rule = new ProductoEstrictoRule();

        var result = rule.evaluate(context);

        assertTrue(result.aplica(), "La regla debe aplicarse");
        assertEquals(NivelRiesgo.RECHAZADO, context.nivelRiesgoActual(), "Debe mantenerse en RECHAZADO");
        assertEquals(NivelRiesgo.RECHAZADO, result.nivelAntes(), "El nivel antes ya era RECHAZADO");
        assertEquals(NivelRiesgo.RECHAZADO, result.nivelDespues(), "El nivel después debe seguir en RECHAZADO");
        assertFalse(result.cambioNivel(), "No debe cambiar el nivel");
        assertTrue(result.esRechazo(), "El resultado debe seguir siendo rechazo");
    }

    /**
     * Caso 5:
     * Debe fallar al construir el contexto cuando el historial de pagos es nulo.
     *
     * Este caso cubre la validación obligatoria previa al uso de la regla.
     */
    @Test
    void shouldThrowExceptionWhenCreatingContextWithNullHistorialPagos() {

        assertThrows(
                NullPointerException.class,
                () -> crearContexto(
                        requestCreditoRevolvente,
                        datosEmpresaMadura,
                        null,
                        legalBase
                ),
                "Debe fallar al crear el contexto cuando historialPagos es nulo"
        );
    }
}