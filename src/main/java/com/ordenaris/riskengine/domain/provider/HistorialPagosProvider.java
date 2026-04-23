package com.ordenaris.riskengine.domain.provider;

import com.ordenaris.riskengine.domain.model.HistorialPagos;

/**
 * Puerto de salida del dominio para obtener el historial de pagos
 * de una empresa solicitante.
 *
 * <p>Este componente define la necesidad del negocio de consultar
 * el comportamiento de pago de una empresa sin indicar cómo ni desde
 * dónde se obtiene esa información.</p>
 *
 * <p>Su responsabilidad es desacoplar el núcleo del motor de evaluación
 * de cualquier fuente concreta de datos, como APIs, bases de datos,
 * servicios externos o implementaciones mock.</p>
 *
 * <p><b>Justificación en arquitectura hexagonal:</b></p>
 * <p>En arquitectura hexagonal, el dominio expresa sus dependencias
 * funcionales mediante puertos. Esta interfaz es uno de esos puertos:
 * el negocio necesita conocer el historial de pagos, pero no debe
 * depender de detalles técnicos ni de adaptadores externos. Las
 * implementaciones concretas de este contrato pertenecen a la capa
 * de infraestructura.</p>
 */
public interface HistorialPagosProvider {

    /**
     * Obtiene el historial de pagos asociado a una empresa.
     *
     * <p>Este método permite recuperar la información necesaria para
     * evaluar reglas del negocio como:</p>
     *
     * <ul>
     *   <li>DeudaActivaRule</li>
     *   <li>HistorialExcelenteRule</li>
     * </ul>
     *
     * <p>El valor devuelto debe ser un modelo interno del dominio,
     * desacoplado de DTOs, entidades de persistencia o respuestas
     * externas crudas.</p>
     *
     * @param empresaId identificador único de la empresa
     * @return historial de pagos de la empresa
     * @throws IllegalArgumentException si el identificador es nulo o vacío
     */
    HistorialPagos obtenerPorEmpresaId(String empresaId);
}