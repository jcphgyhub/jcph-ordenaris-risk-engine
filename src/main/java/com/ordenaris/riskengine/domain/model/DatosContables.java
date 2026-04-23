package com.ordenaris.riskengine.domain.model;



import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;

/**
 * Modelo de dominio que representa la información contable de una empresa.
 *
 * <p>Se modela como record porque es un Value Object: inmutable,
 * sin identidad propia y utilizado como dato dentro del dominio.</p>
 *
 * <p><b>Arquitectura hexagonal:</b></p>
 * <p>Pertenece al dominio porque encapsula información financiera
 * utilizada directamente por reglas de negocio.</p>
 */
public record DatosContables(

        /**
         * Promedio mensual de ventas.
         */
        BigDecimal ventasPromedioMensual,

        /**
         * Total de pasivos de la empresa.
         */
        BigDecimal pasivos,

        /**
         * Total de activos de la empresa.
         */
        BigDecimal activos,

        /**
         * Fecha de constitución de la empresa.
         */
        LocalDate fechaConstitucion

) {

    /**
     * Constructor compacto para validaciones.
     */
    public DatosContables {

        if (ventasPromedioMensual == null || ventasPromedioMensual.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("ventasPromedioMensual no puede ser nulo ni negativo");
        }

        if (pasivos == null || pasivos.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("pasivos no puede ser nulo ni negativo");
        }

        if (activos == null || activos.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("activos no puede ser nulo ni negativo");
        }

        if (fechaConstitucion == null) {
            throw new IllegalArgumentException("fechaConstitucion es obligatoria");
        }

        if (fechaConstitucion.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("fechaConstitucion no puede ser futura");
        }
    }

    // ========================
    // Comportamiento de dominio
    // ========================

    /**
     * Calcula la antigüedad en meses de la empresa.
     */
    public int mesesAntiguedad() {
        Period periodo = Period.between(fechaConstitucion, LocalDate.now());
        return (periodo.getYears() * 12) + periodo.getMonths();
    }

    /**
     * Indica si la empresa es nueva según un umbral.
     */
    public boolean esEmpresaNueva(int mesesMinimos) {
        return mesesAntiguedad() < mesesMinimos;
    }

    /**
     * Calcula la relación entre monto solicitado y ventas.
     */
    public BigDecimal relacionMontoVsVentas(BigDecimal montoSolicitado) {

        if (montoSolicitado == null || montoSolicitado.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("montoSolicitado inválido");
        }

        if (ventasPromedioMensual.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalStateException("ventasPromedioMensual es cero");
        }

        return montoSolicitado.divide(ventasPromedioMensual, 2, RoundingMode.HALF_UP);
    }
}