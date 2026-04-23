package com.ordenaris.riskengine.domain.enums;


/**
 * Enum que representa los niveles de riesgo del motor de evaluación.
 *
 * <p>Define el lenguaje común del dominio para clasificar el riesgo
 * de una empresa. Es utilizado por reglas, servicios y resultados.</p>
 *
 * <p><b>Arquitectura hexagonal:</b></p>
 * <p>Pertenece al dominio porque modela un concepto central del negocio,
 * independiente de API, infraestructura o persistencia.</p>
 */
public enum NivelRiesgo {

    /**
     * Riesgo bajo: condiciones favorables.
     */
    BAJO,

    /**
     * Riesgo medio: condiciones intermedias.
     */
    MEDIO,

    /**
     * Riesgo alto: condiciones de alerta.
     */
    ALTO,

    /**
     * Riesgo rechazado: estado terminal.
     */
    RECHAZADO;

    /**
     * Obtiene el siguiente nivel de riesgo más severo.
     *
     * @return siguiente nivel o el mismo si ya es RECHAZADO
     */
    public NivelRiesgo aumentar() {
        return switch (this) {
            case BAJO -> MEDIO;
            case MEDIO -> ALTO;
            case ALTO, RECHAZADO -> RECHAZADO;
        };
    }

    /**
     * Obtiene el siguiente nivel de riesgo menos severo.
     *
     * @return nivel inferior o el mismo si ya es BAJO
     */
    public NivelRiesgo disminuir() {
        return switch (this) {
            case RECHAZADO -> ALTO;
            case ALTO -> MEDIO;
            case MEDIO -> BAJO;
            case BAJO -> BAJO;
        };
    }

    /**
     * Determina si el nivel actual es más severo que otro.
     *
     * @param otro nivel a comparar
     * @return true si es más severo
     */
    public boolean esMayorQue(NivelRiesgo otro) {
        return this.ordinal() > otro.ordinal();
    }

    /**
     * Retorna el nivel más severo entre dos niveles.
     *
     * @param otro nivel a comparar
     * @return nivel más alto
     */
    public NivelRiesgo max(NivelRiesgo otro) {
        return esMayorQue(otro) ? this : otro;
    }

    /**
     * Indica si el nivel es terminal (RECHAZADO).
     *
     * @return true si es RECHAZADO
     */
    public boolean esRechazado() {
        return this == RECHAZADO;
    }
}