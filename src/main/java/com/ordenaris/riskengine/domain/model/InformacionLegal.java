package com.ordenaris.riskengine.domain.model;


/**
 * Modelo de dominio que representa la información legal relevante
 * de una empresa solicitante dentro del motor de evaluación de riesgo.
 *
 * <p>Este componente encapsula señales legales que pueden afectar
 * la clasificación crediticia, especialmente la existencia de
 * juicios mercantiles en curso y otras observaciones jurídicas
 * relevantes para el análisis.</p>
 *
 * <p>Se modela como un record porque representa un Value Object del dominio:
 * es inmutable, no posee identidad propia y se utiliza como dato rico
 * dentro del núcleo del negocio.</p>
 *
 * <p><b>Justificación en arquitectura hexagonal:</b></p>
 * <p>Pertenece a la capa de dominio porque representa información
 * del negocio utilizada directamente por las reglas de evaluación,
 * sin depender de API, persistencia, infraestructura ni frameworks.</p>
 */
public record InformacionLegal(

        /**
         * Indica si la empresa tiene un juicio mercantil activo o en curso.
         *
         * <p>Este dato soporta directamente la regla
         * {@code DemandaLegalAbiertaRule}, la cual eleva el riesgo
         * automáticamente a {@code ALTO}.</p>
         */
        boolean juicioMercantilEnCurso,

        /**
         * Indica si la empresa tiene demandas legales registradas.
         *
         * <p>Este atributo enriquece la visión jurídica del dominio
         * y deja preparado el modelo para futuras reglas de negocio.</p>
         */
        boolean tieneDemandas,

        /**
         * Indica si la empresa tiene embargos u otras restricciones legales.
         *
         * <p>Este dato fortalece el modelo legal del dominio y puede
         * utilizarse en reglas futuras relacionadas con alertas críticas.</p>
         */
        boolean tieneEmbargos,

        /**
         * Observaciones legales adicionales relevantes para la evaluación.
         *
         * <p>Permite conservar contexto jurídico descriptivo que puede
         * servir para trazabilidad, auditoría o explicación del resultado.</p>
         */
        String observaciones

) {

    /**
     * Constructor compacto del record.
     *
     * <p>Normaliza el campo de observaciones para evitar valores nulos
     * dentro del dominio y mantener un estado consistente.</p>
     */
    public InformacionLegal {
        observaciones = observaciones == null ? "" : observaciones.trim();
    }

    /**
     * Determina si existe una alerta legal relevante.
     *
     * <p>Este método agrupa en una sola operación las señales jurídicas
     * más importantes del modelo y mejora la expresividad del dominio.</p>
     *
     * @return {@code true} si existe juicio mercantil, demandas
     *         o embargos; {@code false} en caso contrario
     */
    public boolean tieneAlertaLegal() {
        return juicioMercantilEnCurso || tieneDemandas || tieneEmbargos;
    }

    /**
     * Determina si existe una condición legal crítica para el análisis.
     *
     * <p>Actualmente se considera crítica la existencia de juicio mercantil
     * en curso, ya que es una condición explícita de la prueba técnica.</p>
     *
     * @return {@code true} si existe juicio mercantil en curso;
     *         {@code false} en caso contrario
     */
    public boolean tieneCondicionLegalCritica() {
        return juicioMercantilEnCurso;
    }

    /**
     * Indica si existen observaciones legales registradas.
     *
     * @return {@code true} si hay observaciones no vacías;
     *         {@code false} en caso contrario
     */
    public boolean tieneObservaciones() {
        return !observaciones.isBlank();
    }
}