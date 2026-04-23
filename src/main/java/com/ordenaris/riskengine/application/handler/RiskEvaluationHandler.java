package com.ordenaris.riskengine.application.handler;


import java.util.Objects;

import org.springframework.stereotype.Component;

import com.ordenaris.riskengine.domain.model.DatosContables;
import com.ordenaris.riskengine.domain.model.EvaluationContext;
import com.ordenaris.riskengine.domain.model.EvaluationRequest;
import com.ordenaris.riskengine.domain.model.HistorialPagos;
import com.ordenaris.riskengine.domain.model.InformacionLegal;
import com.ordenaris.riskengine.domain.provider.DatosContablesProvider;
import com.ordenaris.riskengine.domain.provider.HistorialPagosProvider;
import com.ordenaris.riskengine.domain.provider.VerificacionLegalProvider;
import com.ordenaris.riskengine.domain.result.EvaluationResult;
import com.ordenaris.riskengine.domain.service.RiskEvaluationService;

/**
 * Orquestador del caso de uso de evaluación de riesgo.
 *
 * <p>Este componente pertenece a la capa de aplicación y coordina
 * el flujo completo del caso de uso:</p>
 *
 * <ol>
 *   <li>Recibe la solicitud de evaluación.</li>
 *   <li>Consulta los providers definidos como puertos del dominio.</li>
 *   <li>Construye el {@link EvaluationContext}.</li>
 *   <li>Invoca al {@link RiskEvaluationService}.</li>
 *   <li>Devuelve el {@link EvaluationResult} final.</li>
 * </ol>
 *
 * <p><b>Arquitectura hexagonal:</b></p>
 * <p>Este handler vive en la capa de aplicación porque no contiene
 * reglas de negocio; únicamente coordina el caso de uso y delega
 * la lógica al dominio.</p>
 */
@Component
public class RiskEvaluationHandler {

    private final DatosContablesProvider datosContablesProvider;
    private final HistorialPagosProvider historialPagosProvider;
    private final VerificacionLegalProvider verificacionLegalProvider;
    private final RiskEvaluationService riskEvaluationService;

    public RiskEvaluationHandler(DatosContablesProvider datosContablesProvider,
                                 HistorialPagosProvider historialPagosProvider,
                                 VerificacionLegalProvider verificacionLegalProvider,
                                 RiskEvaluationService riskEvaluationService) {
        this.datosContablesProvider = Objects.requireNonNull(
                datosContablesProvider, "datosContablesProvider es obligatorio"
        );
        this.historialPagosProvider = Objects.requireNonNull(
                historialPagosProvider, "historialPagosProvider es obligatorio"
        );
        this.verificacionLegalProvider = Objects.requireNonNull(
                verificacionLegalProvider, "verificacionLegalProvider es obligatorio"
        );
        this.riskEvaluationService = Objects.requireNonNull(
                riskEvaluationService, "riskEvaluationService es obligatorio"
        );
    }

    /**
     * Ejecuta el caso de uso de evaluación de riesgo para una empresa.
     *
     * @param request solicitud de evaluación
     * @return resultado final de la evaluación
     * @throws NullPointerException si la solicitud es nula
     */
    public EvaluationResult handle(EvaluationRequest request) {
        Objects.requireNonNull(request, "request es obligatoria");

        DatosContables datosContables =
                datosContablesProvider.obtenerPorEmpresaId(request.empresaId());

        HistorialPagos historialPagos =
                historialPagosProvider.obtenerPorEmpresaId(request.empresaId());

        InformacionLegal informacionLegal =
                verificacionLegalProvider.obtenerPorEmpresaId(request.empresaId());

        EvaluationContext context = new EvaluationContext(
                request,
                datosContables,
                historialPagos,
                informacionLegal
        );

        return riskEvaluationService.evaluate(context);
    }
}