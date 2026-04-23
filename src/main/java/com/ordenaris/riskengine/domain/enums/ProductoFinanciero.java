package com.ordenaris.riskengine.domain.enums;

/**
 * Enum que representa los tipos de productos financieros evaluados
 * por el motor de riesgo.
 *
 * <p>Define el lenguaje del dominio para clasificar el producto solicitado
 * y permite que las reglas reaccionen según su naturaleza.</p>
 *
 * <p><b>Arquitectura hexagonal:</b></p>
 * <p>Pertenece al dominio porque modela un concepto de negocio,
 * independiente de API, infraestructura o persistencia.</p>
 */
public enum ProductoFinanciero {

    /**
     * Financiamiento para capital de trabajo.
     */
    LINEA_OPERATIVA(false, 0),

    /**
     * Crédito reutilizable con disposición continua.
     */
    CREDITO_REVOLVENTE(false, 0),

    /**
     * Arrendamiento financiero (mayor exigencia de riesgo).
     */
    ARRENDAMIENTO_FINANCIERO(true, 1);

    /**
     * Indica si el producto requiere política estricta.
     */
    private final boolean estricto;

    /**
     * Impacto sugerido en niveles de riesgo (pasos a incrementar).
     */
    private final int incrementoRiesgo;

    ProductoFinanciero(boolean estricto, int incrementoRiesgo) {
        this.estricto = estricto;
        this.incrementoRiesgo = incrementoRiesgo;
    }

    /**
     * Indica si el producto es de política estricta.
     *
     * @return true si requiere mayor control de riesgo
     */
    public boolean esEstricto() {
        return estricto;
    }

    /**
     * Obtiene el incremento de riesgo sugerido por el producto.
     *
     * @return número de niveles a incrementar
     */
    public int incrementoRiesgo() {
        return incrementoRiesgo;
    }

    /**
     * Aplica el impacto del producto sobre un nivel de riesgo dado.
     *
     * <p>Encapsula la lógica para evitar que las reglas conozcan
     * detalles de cómo cada producto afecta el riesgo.</p>
     *
     * @param nivelActual nivel actual del contexto
     * @return nivel ajustado según el producto
     */
    public NivelRiesgo aplicarImpacto(NivelRiesgo nivelActual) {

        NivelRiesgo resultado = nivelActual;

        for (int i = 0; i < incrementoRiesgo; i++) {
            resultado = resultado.aumentar();
        }

        return resultado;
    }
}