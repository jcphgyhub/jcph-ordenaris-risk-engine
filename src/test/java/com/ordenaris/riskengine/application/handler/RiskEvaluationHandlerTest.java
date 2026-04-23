
package com.ordenaris.riskengine.application.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.ordenaris.riskengine.domain.enums.NivelRiesgo;
import com.ordenaris.riskengine.domain.enums.ProductoFinanciero;
import com.ordenaris.riskengine.domain.enums.RuleType;
import com.ordenaris.riskengine.domain.model.DatosContables;
import com.ordenaris.riskengine.domain.model.EvaluationContext;
import com.ordenaris.riskengine.domain.model.EvaluationRequest;
import com.ordenaris.riskengine.domain.model.HistorialPagos;
import com.ordenaris.riskengine.domain.model.InformacionLegal;
import com.ordenaris.riskengine.domain.provider.DatosContablesProvider;
import com.ordenaris.riskengine.domain.provider.HistorialPagosProvider;
import com.ordenaris.riskengine.domain.provider.VerificacionLegalProvider;
import com.ordenaris.riskengine.domain.result.EvaluationResult;
import com.ordenaris.riskengine.domain.result.RuleEvaluationResult;
import com.ordenaris.riskengine.domain.service.RiskEvaluationService;

/**
 * Pruebas unitarias para RiskEvaluationHandler.
 *
 * Valida que el handler:
 * - Consulta correctamente los providers
 * - Construye el EvaluationContext con los datos recuperados
 * - Delega la evaluación al RiskEvaluationService
 * - Devuelve el EvaluationResult sin modificarlo
 * - Falla correctamente ante entradas inválidas
 */
class RiskEvaluationHandlerTest {

    // ========================
    // Batería de datos reutilizable
    // ========================

    private final EvaluationRequest requestBase = new EvaluationRequest(
            "EMP-HANDLER-001",
            new BigDecimal("50000"),
            ProductoFinanciero.LINEA_OPERATIVA,
            LocalDate.now()
    );

    private final EvaluationRequest requestProductoEstricto = new EvaluationRequest(
            "EMP-HANDLER-002",
            new BigDecimal("120000"),
            ProductoFinanciero.ARRENDAMIENTO_FINANCIERO,
            LocalDate.now()
    );

    private final DatosContables datosBase = new DatosContables(
            new BigDecimal("120000"),
            new BigDecimal("40000"),
            new BigDecimal("250000"),
            LocalDate.of(2020, 1, 1)
    );

    private final DatosContables datosEmpresaNueva = new DatosContables(
            new BigDecimal("30000"),
            new BigDecimal("10000"),
            new BigDecimal("70000"),
            LocalDate.now().minusMonths(10)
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

    private final InformacionLegal legalConJuicio = new InformacionLegal(
            true,
            true,
            false,
            "Juicio mercantil activo"
    );

    private final EvaluationResult resultadoBajo = new EvaluationResult(
            "EMP-HANDLER-001",
            NivelRiesgo.BAJO,
            "La evaluación no presentó hallazgos relevantes; el nivel final se determinó con base en la ejecución estándar del motor.",
            List.of()
    );

    private final EvaluationResult resultadoAlto = new EvaluationResult(
            "EMP-HANDLER-001",
            NivelRiesgo.ALTO,
            "La empresa presenta un juicio mercantil en curso, por lo que el riesgo se clasifica como ALTO.",
            List.of(
                    new RuleEvaluationResult(
                            RuleType.DEMANDA_LEGAL_ABIERTA,
                            true,
                            NivelRiesgo.BAJO,
                            NivelRiesgo.ALTO,
                            "La empresa presenta un juicio mercantil en curso, por lo que el riesgo se clasifica como ALTO."
                    )
            )
    );

    private final EvaluationResult resultadoRechazado = new EvaluationResult(
            "EMP-HANDLER-002",
            NivelRiesgo.RECHAZADO,
            "La empresa presenta deuda vencida mayor a 90 días, por lo que la evaluación se clasifica como RECHAZADO.",
            List.of(
                    new RuleEvaluationResult(
                            RuleType.DEUDA_ACTIVA,
                            true,
                            NivelRiesgo.BAJO,
                            NivelRiesgo.RECHAZADO,
                            "La empresa presenta deuda vencida mayor a 90 días, por lo que la evaluación se clasifica como RECHAZADO."
                    )
            )
    );

    // ========================
    // Helper para construir handler
    // ========================

    private RiskEvaluationHandler crearHandler(
            DatosContablesProvider datosProvider,
            HistorialPagosProvider historialProvider,
            VerificacionLegalProvider legalProvider,
            RiskEvaluationService service
    ) {
        return new RiskEvaluationHandler(datosProvider, historialProvider, legalProvider, service);
    }

    /**
     * Caso 1:
     * Debe consultar los tres providers usando el empresaId recibido.
     *
     * Justificación:
     * El handler es el orquestador del caso de uso y debe recuperar
     * toda la información externa necesaria para la evaluación.
     */
    @Test
    void shouldCallAllProvidersUsingEmpresaIdFromRequest() {

        DatosContablesProvider datosProvider = mock(DatosContablesProvider.class);
        HistorialPagosProvider historialProvider = mock(HistorialPagosProvider.class);
        VerificacionLegalProvider legalProvider = mock(VerificacionLegalProvider.class);
        RiskEvaluationService service = mock(RiskEvaluationService.class);

        when(datosProvider.obtenerPorEmpresaId("EMP-HANDLER-001")).thenReturn(datosBase);
        when(historialProvider.obtenerPorEmpresaId("EMP-HANDLER-001")).thenReturn(historialBase);
        when(legalProvider.obtenerPorEmpresaId("EMP-HANDLER-001")).thenReturn(legalBase);
        when(service.evaluate(any(EvaluationContext.class))).thenReturn(resultadoBajo);

        RiskEvaluationHandler handler = crearHandler(datosProvider, historialProvider, legalProvider, service);

        handler.handle(requestBase);

        verify(datosProvider).obtenerPorEmpresaId("EMP-HANDLER-001");
        verify(historialProvider).obtenerPorEmpresaId("EMP-HANDLER-001");
        verify(legalProvider).obtenerPorEmpresaId("EMP-HANDLER-001");
    }

    /**
     * Caso 2:
     * Debe construir correctamente el EvaluationContext antes de llamar al servicio.
     *
     * Justificación:
     * El valor principal del handler es consolidar la entrada del dominio.
     */
    @Test
    void shouldBuildEvaluationContextCorrectlyBeforeCallingService() {

        DatosContablesProvider datosProvider = mock(DatosContablesProvider.class);
        HistorialPagosProvider historialProvider = mock(HistorialPagosProvider.class);
        VerificacionLegalProvider legalProvider = mock(VerificacionLegalProvider.class);
        RiskEvaluationService service = mock(RiskEvaluationService.class);

        when(datosProvider.obtenerPorEmpresaId("EMP-HANDLER-001")).thenReturn(datosBase);
        when(historialProvider.obtenerPorEmpresaId("EMP-HANDLER-001")).thenReturn(historialExcelente);
        when(legalProvider.obtenerPorEmpresaId("EMP-HANDLER-001")).thenReturn(legalConJuicio);
        when(service.evaluate(any(EvaluationContext.class))).thenReturn(resultadoAlto);

        RiskEvaluationHandler handler = crearHandler(datosProvider, historialProvider, legalProvider, service);

        handler.handle(requestBase);

        ArgumentCaptor<EvaluationContext> captor = ArgumentCaptor.forClass(EvaluationContext.class);
        verify(service).evaluate(captor.capture());

        EvaluationContext context = captor.getValue();

        assertEquals(requestBase, context.evaluationRequest());
        assertEquals(datosBase, context.datosContables());
        assertEquals(historialExcelente, context.historialPagos());
        assertEquals(legalConJuicio, context.informacionLegal());
        assertEquals(NivelRiesgo.BAJO, context.nivelRiesgoActual());
    }

    /**
     * Caso 3:
     * Debe delegar exactamente una vez al servicio de evaluación.
     *
     * Justificación:
     * El handler no debe ejecutar lógica de negocio duplicada ni invocar varias veces el motor.
     */
    @Test
    void shouldDelegateExactlyOnceToRiskEvaluationService() {

        DatosContablesProvider datosProvider = mock(DatosContablesProvider.class);
        HistorialPagosProvider historialProvider = mock(HistorialPagosProvider.class);
        VerificacionLegalProvider legalProvider = mock(VerificacionLegalProvider.class);
        RiskEvaluationService service = mock(RiskEvaluationService.class);

        when(datosProvider.obtenerPorEmpresaId("EMP-HANDLER-001")).thenReturn(datosBase);
        when(historialProvider.obtenerPorEmpresaId("EMP-HANDLER-001")).thenReturn(historialBase);
        when(legalProvider.obtenerPorEmpresaId("EMP-HANDLER-001")).thenReturn(legalBase);
        when(service.evaluate(any(EvaluationContext.class))).thenReturn(resultadoBajo);

        RiskEvaluationHandler handler = crearHandler(datosProvider, historialProvider, legalProvider, service);

        handler.handle(requestBase);

        verify(service, times(1)).evaluate(any(EvaluationContext.class));
    }

    /**
     * Caso 4:
     * Debe devolver exactamente el resultado recibido desde el servicio.
     *
     * Justificación:
     * El handler no debe transformar ni alterar el resultado final del dominio.
     */
    @Test
    void shouldReturnSameResultProvidedByService() {

        DatosContablesProvider datosProvider = mock(DatosContablesProvider.class);
        HistorialPagosProvider historialProvider = mock(HistorialPagosProvider.class);
        VerificacionLegalProvider legalProvider = mock(VerificacionLegalProvider.class);
        RiskEvaluationService service = mock(RiskEvaluationService.class);

        when(datosProvider.obtenerPorEmpresaId("EMP-HANDLER-001")).thenReturn(datosBase);
        when(historialProvider.obtenerPorEmpresaId("EMP-HANDLER-001")).thenReturn(historialBase);
        when(legalProvider.obtenerPorEmpresaId("EMP-HANDLER-001")).thenReturn(legalBase);
        when(service.evaluate(any(EvaluationContext.class))).thenReturn(resultadoBajo);

        RiskEvaluationHandler handler = crearHandler(datosProvider, historialProvider, legalProvider, service);

        EvaluationResult result = handler.handle(requestBase);

        assertEquals(resultadoBajo, result);
        assertEquals("EMP-HANDLER-001", result.empresaId());
        assertEquals(NivelRiesgo.BAJO, result.nivelRiesgoFinal());
    }

    /**
     * Caso 5:
     * Debe propagar correctamente un resultado de riesgo ALTO.
     *
     * Justificación:
     * El handler debe soportar distintos tipos de salida del motor.
     */
    @Test
    void shouldReturnHighRiskResultWhenServiceReturnsHighRisk() {

        DatosContablesProvider datosProvider = mock(DatosContablesProvider.class);
        HistorialPagosProvider historialProvider = mock(HistorialPagosProvider.class);
        VerificacionLegalProvider legalProvider = mock(VerificacionLegalProvider.class);
        RiskEvaluationService service = mock(RiskEvaluationService.class);

        when(datosProvider.obtenerPorEmpresaId("EMP-HANDLER-001")).thenReturn(datosBase);
        when(historialProvider.obtenerPorEmpresaId("EMP-HANDLER-001")).thenReturn(historialExcelente);
        when(legalProvider.obtenerPorEmpresaId("EMP-HANDLER-001")).thenReturn(legalConJuicio);
        when(service.evaluate(any(EvaluationContext.class))).thenReturn(resultadoAlto);

        RiskEvaluationHandler handler = crearHandler(datosProvider, historialProvider, legalProvider, service);

        EvaluationResult result = handler.handle(requestBase);

        assertEquals(NivelRiesgo.ALTO, result.nivelRiesgoFinal());
        assertFalse(result.esRechazado());
        assertEquals(1, result.totalReglas());
        assertTrue(result.algunaReglaAplico());
    }

    /**
     * Caso 6:
     * Debe propagar correctamente un resultado RECHAZADO.
     *
     * Justificación:
     * El handler debe respetar salidas terminales del motor de evaluación.
     */
    @Test
    void shouldReturnRejectedResultWhenServiceReturnsRejectedRisk() {

        DatosContablesProvider datosProvider = mock(DatosContablesProvider.class);
        HistorialPagosProvider historialProvider = mock(HistorialPagosProvider.class);
        VerificacionLegalProvider legalProvider = mock(VerificacionLegalProvider.class);
        RiskEvaluationService service = mock(RiskEvaluationService.class);

        when(datosProvider.obtenerPorEmpresaId("EMP-HANDLER-002")).thenReturn(datosEmpresaNueva);
        when(historialProvider.obtenerPorEmpresaId("EMP-HANDLER-002")).thenReturn(historialBase);
        when(legalProvider.obtenerPorEmpresaId("EMP-HANDLER-002")).thenReturn(legalBase);
        when(service.evaluate(any(EvaluationContext.class))).thenReturn(resultadoRechazado);

        RiskEvaluationHandler handler = crearHandler(datosProvider, historialProvider, legalProvider, service);

        EvaluationResult result = handler.handle(requestProductoEstricto);

        assertEquals(NivelRiesgo.RECHAZADO, result.nivelRiesgoFinal());
        assertTrue(result.esRechazado());
        assertEquals("EMP-HANDLER-002", result.empresaId());
    }

    /**
     * Caso 7:
     * Debe usar el empresaId correcto incluso para solicitudes distintas.
     *
     * Justificación:
     * El handler no debe quedarse acoplado a una sola batería de datos.
     */
    @Test
    void shouldUseCorrectEmpresaIdForAlternativeRequest() {

        DatosContablesProvider datosProvider = mock(DatosContablesProvider.class);
        HistorialPagosProvider historialProvider = mock(HistorialPagosProvider.class);
        VerificacionLegalProvider legalProvider = mock(VerificacionLegalProvider.class);
        RiskEvaluationService service = mock(RiskEvaluationService.class);

        when(datosProvider.obtenerPorEmpresaId("EMP-HANDLER-002")).thenReturn(datosEmpresaNueva);
        when(historialProvider.obtenerPorEmpresaId("EMP-HANDLER-002")).thenReturn(historialBase);
        when(legalProvider.obtenerPorEmpresaId("EMP-HANDLER-002")).thenReturn(legalBase);
        when(service.evaluate(any(EvaluationContext.class))).thenReturn(resultadoRechazado);

        RiskEvaluationHandler handler = crearHandler(datosProvider, historialProvider, legalProvider, service);

        handler.handle(requestProductoEstricto);

        verify(datosProvider).obtenerPorEmpresaId("EMP-HANDLER-002");
        verify(historialProvider).obtenerPorEmpresaId("EMP-HANDLER-002");
        verify(legalProvider).obtenerPorEmpresaId("EMP-HANDLER-002");
    }

    /**
     * Caso 8:
     * Debe propagar la excepción si un provider falla.
     *
     * Justificación:
     * El handler no debe ocultar fallas de recuperación de datos del dominio.
     */
    @Test
    void shouldPropagateExceptionWhenDatosContablesProviderFails() {

        DatosContablesProvider datosProvider = mock(DatosContablesProvider.class);
        HistorialPagosProvider historialProvider = mock(HistorialPagosProvider.class);
        VerificacionLegalProvider legalProvider = mock(VerificacionLegalProvider.class);
        RiskEvaluationService service = mock(RiskEvaluationService.class);

        when(datosProvider.obtenerPorEmpresaId("EMP-HANDLER-001"))
                .thenThrow(new IllegalArgumentException("empresaId inválido"));

        RiskEvaluationHandler handler = crearHandler(datosProvider, historialProvider, legalProvider, service);

        assertThrows(
                IllegalArgumentException.class,
                () -> handler.handle(requestBase),
                "Debe propagar la excepción del provider"
        );

        verify(service, never()).evaluate(any(EvaluationContext.class));
    }

    /**
     * Caso 9:
     * Debe fallar cuando el request es nulo.
     *
     * Justificación:
     * El caso de uso no puede ejecutarse sin una solicitud válida.
     */
    @Test
    void shouldThrowExceptionWhenRequestIsNull() {

        DatosContablesProvider datosProvider = mock(DatosContablesProvider.class);
        HistorialPagosProvider historialProvider = mock(HistorialPagosProvider.class);
        VerificacionLegalProvider legalProvider = mock(VerificacionLegalProvider.class);
        RiskEvaluationService service = mock(RiskEvaluationService.class);

        RiskEvaluationHandler handler = crearHandler(datosProvider, historialProvider, legalProvider, service);

        assertThrows(
                NullPointerException.class,
                () -> handler.handle(null),
                "Debe fallar cuando el request es nulo"
        );
    }

    /**
     * Caso 10:
     * Debe fallar al construir el handler cuando una dependencia obligatoria es nula.
     *
     * Justificación:
     * El handler requiere todos los puertos y el servicio para poder orquestar correctamente.
     */
    @Test
    void shouldThrowExceptionWhenAnyRequiredDependencyIsNull() {

        HistorialPagosProvider historialProvider = mock(HistorialPagosProvider.class);
        VerificacionLegalProvider legalProvider = mock(VerificacionLegalProvider.class);
        RiskEvaluationService service = mock(RiskEvaluationService.class);

        assertThrows(
                NullPointerException.class,
                () -> new RiskEvaluationHandler(
                        null,
                        historialProvider,
                        legalProvider,
                        service
                ),
                "Debe fallar cuando datosContablesProvider es nulo"
        );
    }
}