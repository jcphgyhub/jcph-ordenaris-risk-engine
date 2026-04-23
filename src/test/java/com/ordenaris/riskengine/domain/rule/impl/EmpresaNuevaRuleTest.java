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
 * Pruebas unitarias para EmpresaNuevaRule.
 *
 * Valida el comportamiento de la regla cuando:
 * - La empresa tiene menos de 18 meses y el riesgo actual es BAJO
 * - La empresa tiene menos de 18 meses y el riesgo actual ya es MEDIO
 * - La empresa tiene menos de 18 meses y el riesgo actual ya es ALTO
 * - La empresa tiene 18 meses o más
 * - Falta información obligatoria
 */
class EmpresaNuevaRuleTest {

    // ========================
    // Batería de datos reutilizable
    // ========================

    // Solicitud base estándar
    private final EvaluationRequest requestBase = new EvaluationRequest(
            "EMP-NEW-TEST",
            new BigDecimal("20000"),
            ProductoFinanciero.LINEA_OPERATIVA,
            LocalDate.now()
    );

    // Solicitud alternativa con producto estricto
    private final EvaluationRequest requestProductoEstricto = new EvaluationRequest(
            "EMP-STRICT-NEW-TEST",
            new BigDecimal("45000"),
            ProductoFinanciero.ARRENDAMIENTO_FINANCIERO,
            LocalDate.now()
    );

    // Datos contables de empresa nueva: menos de 18 meses
    private final DatosContables datosEmpresaNueva = new DatosContables(
            new BigDecimal("30000"),
            new BigDecimal("10000"),
            new BigDecimal("60000"),
            LocalDate.now().minusMonths(10)
    );

    // Datos contables de empresa madura: 18 meses o más
    private final DatosContables datosEmpresaMadura = new DatosContables(
            new BigDecimal("120000"),
            new BigDecimal("40000"),
            new BigDecimal("250000"),
            LocalDate.of(2022, 1, 1)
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
            "Existen alertas legales secundarias"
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

    private EvaluationContext crearContextoEmpresaNueva() {
        return crearContexto(requestBase, datosEmpresaNueva, historialBase, legalBase);
    }

    private EvaluationContext crearContextoEmpresaMadura() {
        return crearContexto(requestBase, datosEmpresaMadura, historialBase, legalBase);
    }

    /**
     * Caso 1:
     * Debe subir el riesgo a MEDIO cuando la empresa tiene menos de 18 meses
     * y el nivel actual es BAJO.
     */
    @Test
    void shouldSetMediumRiskWhenCompanyIsNewAndCurrentRiskIsLow() {

        EvaluationContext context = crearContextoEmpresaNueva();
        EmpresaNuevaRule rule = new EmpresaNuevaRule();

        var result = rule.evaluate(context);

        assertTrue(result.aplica(), "La regla debe aplicarse");
        assertEquals(NivelRiesgo.MEDIO, context.nivelRiesgoActual(), "El riesgo debe subir a MEDIO");
        assertEquals(NivelRiesgo.BAJO, result.nivelAntes(), "El nivel inicial debe ser BAJO");
        assertEquals(NivelRiesgo.MEDIO, result.nivelDespues(), "El nivel final debe ser MEDIO");
        assertTrue(result.cambioNivel(), "Debe haber cambio de nivel");
        assertTrue(result.aumentoRiesgo(), "La regla debe aumentar el riesgo");
        assertFalse(result.esRechazo(), "No debe considerarse rechazo");
    }

    /**
     * Caso 2:
     * Si la empresa tiene menos de 18 meses y el riesgo actual ya es MEDIO,
     * la regla debe aplicarse pero no cambiar el nivel.
     */
    @Test
    void shouldKeepMediumRiskWhenCompanyIsNewAndCurrentRiskIsAlreadyMedium() {

        EvaluationContext context = crearContexto(
                requestBase,
                datosEmpresaNueva,
                historialExcelente,
                legalBase
        );

        context.establecerNivelRiesgo(NivelRiesgo.MEDIO);

        EmpresaNuevaRule rule = new EmpresaNuevaRule();

        var result = rule.evaluate(context);

        assertTrue(result.aplica(), "La regla debe aplicarse");
        assertEquals(NivelRiesgo.MEDIO, context.nivelRiesgoActual(), "El riesgo debe mantenerse en MEDIO");
        assertEquals(NivelRiesgo.MEDIO, result.nivelAntes(), "El nivel inicial ya era MEDIO");
        assertEquals(NivelRiesgo.MEDIO, result.nivelDespues(), "El nivel final debe seguir en MEDIO");
        assertFalse(result.cambioNivel(), "No debe cambiar el nivel");
        assertFalse(result.sinImpacto(), "La regla sí aplica, aunque no cambie el nivel");
    }

    /**
     * Caso 3:
     * Si la empresa tiene menos de 18 meses y el riesgo actual ya es ALTO,
     * la regla debe respetar ese estado y no reducirlo.
     */
    @Test
    void shouldKeepHighRiskWhenCompanyIsNewAndCurrentRiskIsAlreadyHigh() {

        EvaluationContext context = crearContexto(
                requestProductoEstricto,
                datosEmpresaNueva,
                historialBase,
                legalConAlertas
        );

        context.establecerNivelRiesgo(NivelRiesgo.ALTO);

        EmpresaNuevaRule rule = new EmpresaNuevaRule();

        var result = rule.evaluate(context);

        assertTrue(result.aplica(), "La regla debe aplicarse");
        assertEquals(NivelRiesgo.ALTO, context.nivelRiesgoActual(), "El riesgo debe mantenerse en ALTO");
        assertEquals(NivelRiesgo.ALTO, result.nivelAntes(), "El nivel inicial ya era ALTO");
        assertEquals(NivelRiesgo.ALTO, result.nivelDespues(), "El nivel final debe seguir en ALTO");
        assertFalse(result.cambioNivel(), "No debe cambiar el nivel");
        assertFalse(result.esRechazo(), "No debe ser rechazo");
    }

    /**
     * Caso 4:
     * No debe aplicarse cuando la empresa tiene 18 meses o más de antigüedad.
     */
    @Test
    void shouldNotApplyWhenCompanyIsNotNew() {

        EvaluationContext context = crearContextoEmpresaMadura();
        EmpresaNuevaRule rule = new EmpresaNuevaRule();

        var result = rule.evaluate(context);

        assertFalse(result.aplica(), "La regla no debe aplicarse");
        assertEquals(NivelRiesgo.BAJO, context.nivelRiesgoActual(), "El riesgo debe permanecer en BAJO");
        assertEquals(NivelRiesgo.BAJO, result.nivelAntes(), "El nivel inicial debe ser BAJO");
        assertEquals(NivelRiesgo.BAJO, result.nivelDespues(), "El nivel final debe permanecer en BAJO");
        assertTrue(result.sinImpacto(), "No debe existir impacto");
        assertFalse(result.cambioNivel(), "No debe cambiar el nivel");
    }

    /**
     * Caso 5:
     * Debe fallar al construir el contexto cuando la solicitud es nula.
     *
     * Este caso cubre la validación obligatoria previa al uso de la regla.
     */
    @Test
    void shouldThrowExceptionWhenCreatingContextWithNullRequest() {

        assertThrows(
                NullPointerException.class,
                () -> crearContexto(
                        null,
                        datosEmpresaNueva,
                        historialBase,
                        legalBase
                ),
                "Debe fallar al crear el contexto cuando evaluationRequest es nulo"
        );
    }
}