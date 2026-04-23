package com.ordenaris.riskengine.domain.model;


import java.util.Objects;

import com.ordenaris.riskengine.domain.enums.NivelRiesgo;

/**
 * Objeto central del dominio que agrupa toda la información necesaria
 * para ejecutar la evaluación de riesgo crediticio.
 *
 * <p>Este contexto reúne en una sola estructura la solicitud de evaluación
 * y la información complementaria obtenida desde los distintos proveedores
 * del dominio.</p>
 *
 * <p>Su propósito es permitir que todas las reglas del motor trabajen
 * sobre un único objeto coherente, evitando múltiples parámetros sueltos
 * y favoreciendo un diseño más mantenible y extensible.</p>
 *
 * <p><b>Justificación en arquitectura hexagonal:</b></p>
 * <p>Esta clase pertenece al dominio porque representa el estado interno
 * del proceso de evaluación. No depende de controladores, DTOs, base de datos,
 * infraestructura ni frameworks. Es utilizada directamente por reglas
 * y servicios del núcleo del negocio.</p>
 *
 * <p><b>Nota de diseño:</b></p>
 * <p>No se modela como {@code record} porque el contexto mantiene estado
 * mutable durante la evaluación, especialmente el nivel de riesgo actual.</p>
 */
public final class EvaluationContext {

    /**
     * Solicitud interna del dominio que originó la evaluación.
     *
     * <p>Contiene empresa, monto solicitado, producto financiero
     * y fecha de solicitud.</p>
     */
    private final EvaluationRequest evaluationRequest;

    /**
     * Información contable de la empresa evaluada.
     *
     * <p>Se usa en reglas relacionadas con ventas, activos, pasivos
     * y antigüedad del negocio.</p>
     */
    private final DatosContables datosContables;

    /**
     * Historial de pagos de la empresa.
     *
     * <p>Se usa en reglas relacionadas con deuda vencida y
     * comportamiento excelente de pago.</p>
     */
    private final HistorialPagos historialPagos;

    /**
     * Información legal de la empresa.
     *
     * <p>Se usa en reglas relacionadas con juicio mercantil
     * en curso y demás alertas legales.</p>
     */
    private final InformacionLegal informacionLegal;

    /**
     * Nivel de riesgo actual acumulado durante la evaluación.
     *
     * <p>Este es el único estado mutable del contexto, ya que las reglas
     * pueden incrementar, disminuir o fijar el nivel de riesgo conforme
     * avanza el proceso.</p>
     */
    private NivelRiesgo nivelRiesgoActual;

    /**
     * Construye un nuevo contexto de evaluación con toda la información
     * necesaria para ejecutar las reglas del negocio.
     *
     * <p>El nivel de riesgo inicial se establece en {@link NivelRiesgo#BAJO}
     * y a partir de ahí puede evolucionar durante el procesamiento.</p>
     *
     * @param evaluationRequest solicitud interna de evaluación
     * @param datosContables información contable de la empresa
     * @param historialPagos historial de pagos de la empresa
     * @param informacionLegal información legal de la empresa
     * @throws NullPointerException si alguno de los argumentos es nulo
     */
    public EvaluationContext(EvaluationRequest evaluationRequest,
                             DatosContables datosContables,
                             HistorialPagos historialPagos,
                             InformacionLegal informacionLegal) {
        this.evaluationRequest = Objects.requireNonNull(evaluationRequest, "evaluationRequest es obligatorio");
        this.datosContables = Objects.requireNonNull(datosContables, "datosContables es obligatorio");
        this.historialPagos = Objects.requireNonNull(historialPagos, "historialPagos es obligatorio");
        this.informacionLegal = Objects.requireNonNull(informacionLegal, "informacionLegal es obligatoria");
        this.nivelRiesgoActual = NivelRiesgo.BAJO;
    }

    /**
     * Obtiene la solicitud interna de evaluación.
     *
     * @return solicitud de evaluación del dominio
     */
    public EvaluationRequest evaluationRequest() {
        return evaluationRequest;
    }

    /**
     * Obtiene la información contable de la empresa.
     *
     * @return datos contables
     */
    public DatosContables datosContables() {
        return datosContables;
    }

    /**
     * Obtiene el historial de pagos de la empresa.
     *
     * @return historial de pagos
     */
    public HistorialPagos historialPagos() {
        return historialPagos;
    }

    /**
     * Obtiene la información legal de la empresa.
     *
     * @return información legal
     */
    public InformacionLegal informacionLegal() {
        return informacionLegal;
    }

    /**
     * Obtiene el nivel de riesgo actual del proceso.
     *
     * @return nivel de riesgo actual
     */
    public NivelRiesgo nivelRiesgoActual() {
        return nivelRiesgoActual;
    }

    /**
     * Establece explícitamente el nivel de riesgo actual.
     *
     * <p>Este método existe para reglas o servicios que necesiten fijar
     * un nivel concreto, por ejemplo {@code ALTO} o {@code RECHAZADO}.</p>
     *
     * @param nuevoNivel nuevo nivel de riesgo
     * @throws NullPointerException si el nivel es nulo
     */
    public void establecerNivelRiesgo(NivelRiesgo nuevoNivel) {
        this.nivelRiesgoActual = Objects.requireNonNull(nuevoNivel, "nuevoNivel es obligatorio");
    }

    /**
     * Incrementa el nivel de riesgo actual en un paso.
     *
     * <p>La lógica del incremento está encapsulada en el enum
     * {@link NivelRiesgo}.</p>
     */
    public void aumentarRiesgo() {
        this.nivelRiesgoActual = this.nivelRiesgoActual.aumentar();
    }

    /**
     * Disminuye el nivel de riesgo actual en un paso.
     *
     * <p>No aplica ninguna restricción adicional; si el enum ya está
     * en el nivel mínimo, conservará ese estado.</p>
     */
    public void disminuirRiesgo() {
        this.nivelRiesgoActual = this.nivelRiesgoActual.disminuir();
    }

    /**
     * Indica si el contexto ya alcanzó un estado terminal de rechazo.
     *
     * @return {@code true} si el riesgo actual es {@code RECHAZADO};
     *         {@code false} en caso contrario
     */
    public boolean esRechazado() {
        return this.nivelRiesgoActual.esRechazado();
    }
}