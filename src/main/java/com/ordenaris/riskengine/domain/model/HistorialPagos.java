package com.ordenaris.riskengine.domain.model;


/**
 * Modelo de dominio que representa el comportamiento histórico de pagos
 * de una empresa solicitante.
 *
 * <p>Este componente encapsula la información necesaria para evaluar
 * antecedentes de cumplimiento financiero dentro del motor de riesgo,
 * especialmente en reglas relacionadas con deuda activa y comportamiento
 * positivo de pago.</p>
 *
 * <p>Se modela como un record porque representa un Value Object del dominio:
 * es inmutable, no posee identidad propia y se utiliza como dato rico
 * dentro del núcleo del negocio.</p>
 *
 * <p><b>Justificación en arquitectura hexagonal:</b></p>
 * <p>Pertenece a la capa de dominio porque expresa un concepto del negocio
 * utilizado directamente por las reglas de evaluación, sin depender de API,
 * infraestructura, persistencia ni frameworks.</p>
 */
public record HistorialPagos(

        /**
         * Indica si la empresa presenta deuda vencida con antigüedad
         * mayor a 90 días.
         *
         * <p>Este dato soporta la regla {@code DeudaActivaRule}, que puede
         * llevar el resultado a {@code RECHAZADO}.</p>
         */
        boolean deudaVencidaMayor90Dias,

        /**
         * Indica si los últimos 12 pagos fueron realizados en tiempo.
         *
         * <p>Este dato soporta la regla {@code HistorialExcelenteRule},
         * ya que un comportamiento puntual puede disminuir el nivel de riesgo.</p>
         */
        boolean ultimos12PagosATiempo,

        /**
         * Indica si la empresa no ha requerido refinanciamiento reciente.
         *
         * <p>Este dato complementa la condición de historial excelente y
         * permite distinguir entre un cumplimiento normal y uno sobresaliente.</p>
         */
        boolean sinRefinanciamiento

) {

    /**
     * Constructor compacto del record.
     *
     * <p>En este caso no se requieren validaciones complejas porque todos
     * los componentes son booleanos y siempre tendrán un valor válido
     * dentro del dominio.</p>
     */
    public HistorialPagos {
        // No se requieren validaciones adicionales.
    }

    /**
     * Determina si la empresa cumple la condición de historial excelente.
     *
     * <p>Un historial se considera excelente cuando los últimos 12 pagos
     * fueron puntuales y además no existió refinanciamiento.</p>
     *
     * <p>Este método encapsula una condición compuesta del negocio para
     * evitar que las reglas repliquen la misma lógica en distintas partes
     * del sistema.</p>
     *
     * @return {@code true} si el historial es excelente;
     *         {@code false} en caso contrario
     */
    public boolean historialExcelente() {
        return ultimos12PagosATiempo && sinRefinanciamiento;
    }

    /**
     * Determina si existe una condición crítica de deuda activa.
     *
     * <p>Este método mejora la expresividad del dominio al permitir que
     * las reglas consulten directamente una condición de negocio en lugar
     * de depender de comparaciones sueltas sobre atributos internos.</p>
     *
     * @return {@code true} si existe deuda vencida mayor a 90 días;
     *         {@code false} en caso contrario
     */
    public boolean tieneDeudaActivaCritica() {
        return deudaVencidaMayor90Dias;
    }
}