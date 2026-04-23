package com.ordenaris.riskengine.domain.provider;



import com.ordenaris.riskengine.domain.model.DatosContables;

/**
 * Puerto de salida del dominio para obtener información contable de una empresa.
 *
 * <p>Este componente define la necesidad del negocio de consultar datos
 * contables sin especificar cómo ni desde dónde se obtienen.</p>
 *
 * <p>Su responsabilidad es desacoplar el núcleo del motor de evaluación
 * de cualquier fuente concreta de datos, como bases de datos, APIs,
 * archivos o implementaciones mock.</p>
 *
 * <p><b>Justificación en arquitectura hexagonal:</b></p>
 * <p>En arquitectura hexagonal, el dominio define puertos para expresar
 * las dependencias funcionales del negocio. Esta interfaz es uno de esos
 * puertos: el motor de riesgo necesita datos contables, pero no debe
 * depender de tecnologías, proveedores externos ni implementaciones
 * concretas. Las implementaciones de este contrato viven en infraestructura.</p>
 */
public interface DatosContablesProvider {

    /**
     * Obtiene la información contable asociada a una empresa.
     *
     * <p>Este método permite recuperar los datos financieros necesarios
     * para evaluar reglas del negocio como:</p>
     *
     * <ul>
     *   <li>AltaSolicitudVsVentasRule</li>
     *   <li>EmpresaNuevaRule</li>
     * </ul>
     *
     * <p>El resultado debe ser un objeto completo del dominio, desacoplado
     * de DTOs, entidades de persistencia o formatos externos.</p>
     *
     * @param empresaId identificador único de la empresa
     * @return información contable de la empresa
     * @throws IllegalArgumentException si el identificador es nulo o vacío
     */
    DatosContables obtenerPorEmpresaId(String empresaId);
}