package com.ordenaris.riskengine.domain.model;


import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.ordenaris.riskengine.domain.enums.NivelRiesgo;
import com.ordenaris.riskengine.domain.enums.ProductoFinanciero;

/**
 * Pruebas unitarias para EvaluationContext.
 *
 * Valida el comportamiento del contexto respecto a:
 * - Nivel inicial de riesgo
 * - Establecimiento explícito de nivel
 * - Aumento de riesgo
 * - Disminución de riesgo
 * - Detección de estado rechazado
 * - Validación de dependencias obligatorias
 */
class EvaluationContextTest {

    // ========================
    // Batería de datos reutilizable
    // ========================

    private final EvaluationRequest requestBase = new EvaluationRequest(
            "EMP-CONTEXT-001",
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

    private final HistorialPagos historialExcelente = new HistorialPagos(
            false,
            true,
            true
    );

    private final InformacionLegal legalBase = new InformacionLegal(
            false,
            false,
            false,
            ""
    );

    private final InformacionLegal legalConAlertas = new InformacionLegal(
            false,
            true,
            true,
            "Existen observaciones legales secundarias"
    );

    // ========================
    // Helper
    // ========================

    private EvaluationContext crearContextoBase() {
        return new EvaluationContext(requestBase, datosBase, historialBase, legalBase);
    }

    /**
     * Caso 1:
     * Debe iniciar siempre en BAJO al crear el contexto.
     *
     * Justificación:
     * El motor parte de un estado base y a partir de ahí las reglas ajustan el riesgo.
     */
    @Test
    void shouldStartWithLowRiskByDefault() {

        EvaluationContext context = crearContextoBase();

        assertEquals(NivelRiesgo.BAJO, context.nivelRiesgoActual());
        assertFalse(context.esRechazado());
    }

    /**
     * Caso 2:
     * Debe permitir establecer el nivel de riesgo explícitamente en MEDIO.
     *
     * Justificación:
     * Algunas reglas y servicios requieren fijar un nivel concreto.
     */
    @Test
    void shouldSetRiskLevelExplicitlyToMedium() {

        EvaluationContext context = crearContextoBase();

        context.establecerNivelRiesgo(NivelRiesgo.MEDIO);

        assertEquals(NivelRiesgo.MEDIO, context.nivelRiesgoActual());
        assertFalse(context.esRechazado());
    }

    /**
     * Caso 3:
     * Debe permitir establecer el nivel de riesgo explícitamente en ALTO.
     *
     * Justificación:
     * El contexto debe aceptar modificaciones directas del nivel por parte del dominio.
     */
    @Test
    void shouldSetRiskLevelExplicitlyToHigh() {

        EvaluationContext context = crearContextoBase();

        context.establecerNivelRiesgo(NivelRiesgo.ALTO);

        assertEquals(NivelRiesgo.ALTO, context.nivelRiesgoActual());
        assertFalse(context.esRechazado());
    }

    /**
     * Caso 4:
     * Debe aumentar el riesgo de BAJO a MEDIO.
     *
     * Justificación:
     * El contexto encapsula la transición simple hacia un nivel más severo.
     */
    @Test
    void shouldIncreaseRiskFromLowToMedium() {

        EvaluationContext context = crearContextoBase();

        context.aumentarRiesgo();

        assertEquals(NivelRiesgo.MEDIO, context.nivelRiesgoActual());
    }

    /**
     * Caso 5:
     * Debe aumentar el riesgo de MEDIO a ALTO.
     *
     * Justificación:
     * El contexto debe soportar múltiples transiciones ascendentes.
     */
    @Test
    void shouldIncreaseRiskFromMediumToHigh() {

        EvaluationContext context = crearContextoBase();
        context.establecerNivelRiesgo(NivelRiesgo.MEDIO);

        context.aumentarRiesgo();

        assertEquals(NivelRiesgo.ALTO, context.nivelRiesgoActual());
    }

    /**
     * Caso 6:
     * Debe aumentar el riesgo de ALTO a RECHAZADO.
     *
     * Justificación:
     * El enum de riesgo define una transición terminal al seguir aumentando desde ALTO.
     */
    @Test
    void shouldIncreaseRiskFromHighToRejected() {

        EvaluationContext context = crearContextoBase();
        context.establecerNivelRiesgo(NivelRiesgo.ALTO);

        context.aumentarRiesgo();

        assertEquals(NivelRiesgo.RECHAZADO, context.nivelRiesgoActual());
        assertTrue(context.esRechazado());
    }

    /**
     * Caso 7:
     * Debe disminuir el riesgo de ALTO a MEDIO.
     *
     * Justificación:
     * El contexto debe soportar ajustes positivos del motor o de reglas reductoras.
     */
    @Test
    void shouldDecreaseRiskFromHighToMedium() {

        EvaluationContext context = crearContextoBase();
        context.establecerNivelRiesgo(NivelRiesgo.ALTO);

        context.disminuirRiesgo();

        assertEquals(NivelRiesgo.MEDIO, context.nivelRiesgoActual());
    }

    /**
     * Caso 8:
     * Debe disminuir el riesgo de MEDIO a BAJO.
     *
     * Justificación:
     * El dominio contempla reducciones de severidad cuando existen señales positivas.
     */
    @Test
    void shouldDecreaseRiskFromMediumToLow() {

        EvaluationContext context = crearContextoBase();
        context.establecerNivelRiesgo(NivelRiesgo.MEDIO);

        context.disminuirRiesgo();

        assertEquals(NivelRiesgo.BAJO, context.nivelRiesgoActual());
    }

    /**
     * Caso 9:
     * Debe disminuir el riesgo de RECHAZADO a ALTO.
     *
     * Justificación:
     * Conforme al comportamiento actual del enum NivelRiesgo, disminuir desde RECHAZADO
     * regresa a ALTO.
     */
    @Test
    void shouldDecreaseRiskFromRejectedToHigh() {

        EvaluationContext context = crearContextoBase();
        context.establecerNivelRiesgo(NivelRiesgo.RECHAZADO);

        context.disminuirRiesgo();

        assertEquals(NivelRiesgo.ALTO, context.nivelRiesgoActual());
        assertFalse(context.esRechazado());
    }

    /**
     * Caso 10:
     * Debe fallar al construir el contexto cuando falta una dependencia obligatoria.
     *
     * Justificación:
     * El contexto solo debe existir si todos los componentes del dominio necesarios
     * están presentes.
     */
    @Test
    void shouldThrowExceptionWhenEvaluationRequestIsNull() {

        assertThrows(
                NullPointerException.class,
                () -> new EvaluationContext(
                        null,
                        datosBase,
                        historialExcelente,
                        legalConAlertas
                ),
                "Debe fallar cuando evaluationRequest es nulo"
        );
    }
}