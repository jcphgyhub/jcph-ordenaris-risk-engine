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
 * Pruebas unitarias para HistorialExcelenteRule.
 *
 * Valida el comportamiento de la regla cuando:
 * - El historial es excelente y el riesgo actual es ALTO
 * - El historial es excelente y el riesgo actual es MEDIO
 * - El historial es excelente y el riesgo actual es BAJO
 * - El historial no es excelente
 * - Falta información obligatoria
 */
class HistorialExcelenteRuleTest {

    // ========================
    // Batería de datos reutilizable
    // ========================

    // Solicitud base estándar
    private final EvaluationRequest requestBase = new EvaluationRequest(
            "EMP-HISTORY-TEST",
            new BigDecimal("25000"),
            ProductoFinanciero.LINEA_OPERATIVA,
            LocalDate.now()
    );

    // Solicitud alternativa con producto estricto
    private final EvaluationRequest requestProductoEstricto = new EvaluationRequest(
            "EMP-HISTORY-STRICT-TEST",
            new BigDecimal("40000"),
            ProductoFinanciero.ARRENDAMIENTO_FINANCIERO,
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
            new BigDecimal("80000"),
            new BigDecimal("25000"),
            new BigDecimal("180000"),
            LocalDate.of(2021, 6, 15)
    );

    // Historial excelente: pagos puntuales y sin refinanciamiento
    private final HistorialPagos historialExcelente = new HistorialPagos(
            false,
            true,
            true
    );

    // Historial no excelente: no cumple condiciones completas
    private final HistorialPagos historialNoExcelente = new HistorialPagos(
            false,
            true,
            false
    );

    // Historial irregular
    private final HistorialPagos historialIrregular = new HistorialPagos(
            false,
            false,
            false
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

    private EvaluationContext crearContextoBase(HistorialPagos historial) {
        return crearContexto(requestBase, datosEmpresaMadura, historial, legalBase);
    }

    /**
     * Caso 1:
     * Debe reducir el riesgo de ALTO a MEDIO cuando el historial es excelente.
     */
    @Test
    void shouldReduceRiskFromHighToMediumWhenHistoryIsExcellent() {

        EvaluationContext context = crearContextoBase(historialExcelente);
        context.establecerNivelRiesgo(NivelRiesgo.ALTO);

        HistorialExcelenteRule rule = new HistorialExcelenteRule();

        var result = rule.evaluate(context);

        assertTrue(result.aplica(), "La regla debe aplicarse");
        assertEquals(NivelRiesgo.MEDIO, context.nivelRiesgoActual(), "El riesgo debe bajar a MEDIO");
        assertEquals(NivelRiesgo.ALTO, result.nivelAntes(), "El nivel inicial debe ser ALTO");
        assertEquals(NivelRiesgo.MEDIO, result.nivelDespues(), "El nivel final debe ser MEDIO");
        assertTrue(result.cambioNivel(), "Debe existir cambio de nivel");
        assertTrue(result.disminuyoRiesgo(), "La regla debe reducir el riesgo");
        assertFalse(result.esRechazo(), "No debe ser rechazo");
    }

    /**
     * Caso 2:
     * Debe reducir el riesgo de MEDIO a BAJO cuando el historial es excelente.
     */
    @Test
    void shouldReduceRiskFromMediumToLowWhenHistoryIsExcellent() {

        EvaluationContext context = crearContexto(
                requestProductoEstricto,
                datosAlternativos,
                historialExcelente,
                legalConAlertas
        );
        context.establecerNivelRiesgo(NivelRiesgo.MEDIO);

        HistorialExcelenteRule rule = new HistorialExcelenteRule();

        var result = rule.evaluate(context);

        assertTrue(result.aplica(), "La regla debe aplicarse");
        assertEquals(NivelRiesgo.BAJO, context.nivelRiesgoActual(), "El riesgo debe bajar a BAJO");
        assertEquals(NivelRiesgo.MEDIO, result.nivelAntes(), "El nivel inicial debe ser MEDIO");
        assertEquals(NivelRiesgo.BAJO, result.nivelDespues(), "El nivel final debe ser BAJO");
        assertTrue(result.cambioNivel(), "Debe existir cambio de nivel");
        assertTrue(result.disminuyoRiesgo(), "La regla debe reducir el riesgo");
    }

    /**
     * Caso 3:
     * Si el historial es excelente y el riesgo actual ya es BAJO,
     * la regla debe aplicarse pero el nivel no debe bajar más.
     */
    @Test
    void shouldKeepLowRiskWhenHistoryIsExcellentAndCurrentRiskIsAlreadyLow() {

        EvaluationContext context = crearContextoBase(historialExcelente);

        HistorialExcelenteRule rule = new HistorialExcelenteRule();

        var result = rule.evaluate(context);

        assertTrue(result.aplica(), "La regla debe aplicarse");
        assertEquals(NivelRiesgo.BAJO, context.nivelRiesgoActual(), "El riesgo debe permanecer en BAJO");
        assertEquals(NivelRiesgo.BAJO, result.nivelAntes(), "El nivel inicial debe ser BAJO");
        assertEquals(NivelRiesgo.BAJO, result.nivelDespues(), "El nivel final debe seguir en BAJO");
        assertFalse(result.cambioNivel(), "No debe cambiar el nivel");
        assertFalse(result.sinImpacto(), "La regla sí aplica, aunque no cambie el nivel");
    }

    /**
     * Caso 4:
     * No debe aplicarse cuando el historial no es excelente.
     */
    @Test
    void shouldNotApplyWhenHistoryIsNotExcellent() {

        EvaluationContext context = crearContextoBase(historialNoExcelente);
        context.establecerNivelRiesgo(NivelRiesgo.ALTO);

        HistorialExcelenteRule rule = new HistorialExcelenteRule();

        var result = rule.evaluate(context);

        assertFalse(result.aplica(), "La regla no debe aplicarse");
        assertEquals(NivelRiesgo.ALTO, context.nivelRiesgoActual(), "El riesgo debe permanecer en ALTO");
        assertEquals(NivelRiesgo.ALTO, result.nivelAntes(), "El nivel inicial debe ser ALTO");
        assertEquals(NivelRiesgo.ALTO, result.nivelDespues(), "El nivel final debe permanecer en ALTO");
        assertTrue(result.sinImpacto(), "No debe existir impacto");
        assertFalse(result.cambioNivel(), "No debe cambiar el nivel");
    }

    /**
     * Caso 5:
     * Debe fallar al construir el contexto cuando la información legal es nula.
     *
     * Este caso cubre la validación obligatoria previa al uso de la regla.
     */
    @Test
    void shouldThrowExceptionWhenCreatingContextWithNullInformacionLegal() {

        assertThrows(
                NullPointerException.class,
                () -> crearContexto(
                        requestBase,
                        datosEmpresaMadura,
                        historialIrregular,
                        null
                ),
                "Debe fallar al crear el contexto cuando informacionLegal es nula"
        );
    }
}