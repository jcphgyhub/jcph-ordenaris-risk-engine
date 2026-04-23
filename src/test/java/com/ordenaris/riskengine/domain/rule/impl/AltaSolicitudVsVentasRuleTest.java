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
 * Pruebas unitarias para AltaSolicitudVsVentasRule.
 *
 * Valida el comportamiento de la regla cuando:
 * - El monto solicitado supera 8 veces las ventas promedio
 * - El monto solicitado no supera el umbral
 * - El monto solicitado es exactamente igual al límite
 * - El contexto ya viene en RECHAZADO
 * - Falta información obligatoria
 */
class AltaSolicitudVsVentasRuleTest {

    // ========================
    // Batería de datos reutilizable
    // ========================

    // Solicitud base estándar para escenarios controlados
    private final EvaluationRequest requestBase = new EvaluationRequest(
            "EMP-HIGH-TEST",
            new BigDecimal("90000"),
            ProductoFinanciero.LINEA_OPERATIVA,
            LocalDate.now()
    );

    // Solicitud con monto moderado, por debajo del umbral
    private final EvaluationRequest requestMontoModerado = new EvaluationRequest(
            "EMP-MEDIUM-TEST",
            new BigDecimal("50000"),
            ProductoFinanciero.LINEA_OPERATIVA,
            LocalDate.now()
    );

    // Solicitud en el borde exacto del umbral: 8 x ventas
    private final EvaluationRequest requestMontoBorde = new EvaluationRequest(
            "EMP-BORDER-TEST",
            new BigDecimal("80000"),
            ProductoFinanciero.LINEA_OPERATIVA,
            LocalDate.now()
    );

    // Solicitud alternativa con producto estricto para escenario combinado
    private final EvaluationRequest requestProductoEstricto = new EvaluationRequest(
            "EMP-STRICT-TEST",
            new BigDecimal("120000"),
            ProductoFinanciero.ARRENDAMIENTO_FINANCIERO,
            LocalDate.now()
    );

    // Datos contables base con ventas de 10,000
    // Umbral de la regla = 8 * 10,000 = 80,000
    private final DatosContables datosBase = new DatosContables(
            new BigDecimal("10000"),
            new BigDecimal("5000"),
            new BigDecimal("30000"),
            LocalDate.of(2020, 1, 1)
    );

    // Datos contables de empresa madura con ventas más altas
    private final DatosContables datosVentasAltas = new DatosContables(
            new BigDecimal("20000"),
            new BigDecimal("8000"),
            new BigDecimal("50000"),
            LocalDate.of(2019, 5, 10)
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

    // Información legal con alertas, irrelevante para esta regla
    private final InformacionLegal legalConAlertas = new InformacionLegal(
            false,
            true,
            true,
            "Demandas y embargos registrados"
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
        return crearContexto(request, datosBase, historialBase, legalBase);
    }

    /**
     * Caso 1:
     * Debe establecer el riesgo en ALTO cuando el monto solicitado
     * supera 8 veces las ventas promedio mensuales.
     *
     * Ventas promedio: 10,000
     * Umbral máximo: 80,000
     * Monto solicitado: 90,000
     */
    @Test
    void shouldSetHighRiskWhenRequestedAmountExceedsEightTimesSales() {

        EvaluationContext context = crearContextoBase(requestBase);
        AltaSolicitudVsVentasRule rule = new AltaSolicitudVsVentasRule();

        var result = rule.evaluate(context);

        assertTrue(result.aplica(), "La regla debe aplicarse");
        assertEquals(NivelRiesgo.ALTO, context.nivelRiesgoActual(), "El riesgo debe quedar en ALTO");
        assertEquals(NivelRiesgo.BAJO, result.nivelAntes(), "El nivel inicial debe ser BAJO");
        assertEquals(NivelRiesgo.ALTO, result.nivelDespues(), "El nivel final debe ser ALTO");
        assertTrue(result.cambioNivel(), "Debe haber cambio de nivel");
        assertTrue(result.aumentoRiesgo(), "La regla debe aumentar el riesgo");
        assertFalse(result.esRechazo(), "No debe ser rechazo en este escenario");
    }

    /**
     * Caso 2:
     * No debe modificar el nivel de riesgo cuando el monto solicitado
     * no supera el umbral de 8 veces las ventas promedio.
     *
     * Ventas promedio: 10,000
     * Umbral máximo: 80,000
     * Monto solicitado: 50,000
     */
    @Test
    void shouldKeepRiskWhenRequestedAmountDoesNotExceedThreshold() {

        EvaluationContext context = crearContextoBase(requestMontoModerado);
        AltaSolicitudVsVentasRule rule = new AltaSolicitudVsVentasRule();

        var result = rule.evaluate(context);

        assertFalse(result.aplica(), "La regla no debe aplicarse");
        assertEquals(NivelRiesgo.BAJO, context.nivelRiesgoActual(), "El riesgo debe permanecer en BAJO");
        assertEquals(NivelRiesgo.BAJO, result.nivelAntes(), "El nivel inicial debe ser BAJO");
        assertEquals(NivelRiesgo.BAJO, result.nivelDespues(), "El nivel final debe permanecer en BAJO");
        assertTrue(result.sinImpacto(), "No debe existir impacto en el nivel");
        assertFalse(result.cambioNivel(), "No debe cambiar el nivel");
    }

    /**
     * Caso 3:
     * No debe aplicar cuando el monto solicitado es exactamente igual
     * a 8 veces las ventas promedio, porque la regla exige que sea mayor.
     *
     * Ventas promedio: 10,000
     * Umbral máximo: 80,000
     * Monto solicitado: 80,000
     */
    @Test
    void shouldNotApplyWhenRequestedAmountIsExactlyEightTimesSales() {

        EvaluationContext context = crearContextoBase(requestMontoBorde);
        AltaSolicitudVsVentasRule rule = new AltaSolicitudVsVentasRule();

        var result = rule.evaluate(context);

        assertFalse(result.aplica(), "La regla no debe aplicarse en el borde exacto");
        assertEquals(NivelRiesgo.BAJO, context.nivelRiesgoActual(), "El riesgo debe permanecer en BAJO");
        assertTrue(result.sinImpacto(), "No debe existir impacto");
        assertFalse(result.cambioNivel(), "No debe cambiar el nivel");
    }

    /**
     * Caso 4:
     * Si el contexto ya viene en estado RECHAZADO, la regla debe respetar ese estado
     * aun cuando el monto solicitado supere ampliamente el umbral.
     *
     * Este caso valida consistencia del comportamiento ante un estado previo severo.
     */
    @Test
    void shouldKeepRejectedWhenContextWasAlreadyRejectedAndAmountExceedsThreshold() {

        EvaluationContext context = crearContexto(
                requestProductoEstricto,
                datosVentasAltas,
                historialExcelente,
                legalConAlertas
        );

        // Ajuste manual para que el monto realmente supere el umbral
        // Ventas = 20,000 → umbral = 160,000
        // Para este escenario necesitamos un request mayor al umbral
        EvaluationRequest requestMayor = new EvaluationRequest(
                "EMP-STRICT-TEST",
                new BigDecimal("200000"),
                ProductoFinanciero.ARRENDAMIENTO_FINANCIERO,
                LocalDate.now()
        );

        context = crearContexto(
                requestMayor,
                datosVentasAltas,
                historialExcelente,
                legalConAlertas
        );

        // Simula que una regla previa ya dejó el contexto en RECHAZADO
        context.establecerNivelRiesgo(NivelRiesgo.RECHAZADO);

        AltaSolicitudVsVentasRule rule = new AltaSolicitudVsVentasRule();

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
     * Debe fallar al construir el contexto cuando los datos contables son nulos.
     *
     * Este caso cubre la validación obligatoria previa al uso de la regla.
     */
    @Test
    void shouldThrowExceptionWhenCreatingContextWithNullDatosContables() {

        assertThrows(
                NullPointerException.class,
                () -> crearContexto(
                        requestBase,
                        null,
                        historialBase,
                        legalBase
                ),
                "Debe fallar al crear el contexto cuando datosContables es nulo"
        );
    }
}