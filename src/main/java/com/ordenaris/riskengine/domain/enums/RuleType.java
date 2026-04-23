package com.ordenaris.riskengine.domain.enums;


/**
 * Enum que representa los tipos de reglas del motor de evaluación de riesgo.
 *
 * <p>Este componente pertenece al dominio porque define las políticas de negocio
 * que se aplican durante el análisis de riesgo crediticio.</p>
 *
 * <p>Se utiliza para identificar de manera consistente cada regla evaluada,
 * evitando el uso de Strings y facilitando trazabilidad, auditoría y mantenimiento.</p>
 *
 * <p><b>Justificación en arquitectura hexagonal:</b></p>
 * <p>RuleType forma parte del lenguaje del dominio, ya que modela explícitamente
 * las políticas de evaluación. No depende de infraestructura, API ni frameworks,
 * y es consumido por reglas y resultados del motor.</p>
 */
public enum RuleType {

    /**
     * Regla que evalúa si existe deuda vencida mayor a 90 días.
     * Puede generar un resultado RECHAZADO.
     */
    DEUDA_ACTIVA("Deuda Activa"),

    /**
     * Regla que compara el monto solicitado contra ventas promedio.
     * Puede elevar el riesgo a ALTO.
     */
    ALTA_SOLICITUD_VS_VENTAS("Alta Solicitud vs Ventas"),

    /**
     * Regla que evalúa la antigüedad de la empresa.
     * Define un nivel mínimo de riesgo (MEDIO).
     */
    EMPRESA_NUEVA("Empresa Nueva"),

    /**
     * Regla que evalúa si existe un proceso legal activo.
     * Eleva automáticamente el riesgo a ALTO.
     */
    DEMANDA_LEGAL_ABIERTA("Demanda Legal Abierta"),

    /**
     * Regla que evalúa comportamiento positivo de pagos.
     * Puede disminuir el nivel de riesgo.
     */
    HISTORIAL_EXCELENTE("Historial Excelente"),

    /**
     * Regla que aplica restricciones adicionales según el producto.
     * Incrementa el nivel de riesgo.
     */
    PRODUCTO_ESTRICTO("Producto Estricto");

    /**
     * Nombre funcional legible de la regla.
     *
     * <p>Este valor permite exponer una descripción más clara en respuestas,
     * trazabilidad o logs, sin depender directamente del nombre técnico
     * de la constante.</p>
     */
    private final String descripcion;

    /**
     * Constructor interno del enum.
     *
     * @param descripcion nombre funcional legible de la regla
     */
    RuleType(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Obtiene la descripción funcional de la regla.
     *
     * @return descripción legible de la regla
     */
    public String descripcion() {
        return descripcion;
    }

    /**
     * Indica si la regla es de tipo crítico o bloqueante.
     *
     * <p>Esto permite identificar reglas que tienen un impacto fuerte
     * en la evaluación, por ejemplo elevando el riesgo a un nivel alto
     * o terminal.</p>
     *
     * @return {@code true} si la regla es crítica; {@code false} en caso contrario
     */
    public boolean esCritica() {
        return switch (this) {
            case DEUDA_ACTIVA, DEMANDA_LEGAL_ABIERTA -> true;
            case ALTA_SOLICITUD_VS_VENTAS,
                 EMPRESA_NUEVA,
                 HISTORIAL_EXCELENTE,
                 PRODUCTO_ESTRICTO -> false;
        };
    }
}