package com.ordenaris.riskengine.infrastructure.provider.mock;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.ordenaris.riskengine.domain.exception.BusinessException;
import com.ordenaris.riskengine.domain.model.DatosContables;
import com.ordenaris.riskengine.domain.provider.DatosContablesProvider;

/**
 * Implementación mock del puerto {@link DatosContablesProvider}.
 *
 * <p>Su propósito es simular una fuente de datos contables en memoria
 * para ejecutar el flujo del motor de riesgo sin depender de base de datos,
 * APIs externas ni mecanismos de persistencia.</p>
 *
 * <p><b>Arquitectura hexagonal:</b></p>
 * <p>Este componente pertenece a infraestructura porque es un adaptador
 * concreto del puerto definido por el dominio.</p>
 */
@Component
public class MockDatosContablesProvider implements DatosContablesProvider {

    private final Map<String, DatosContables> datosPorEmpresa;

    public MockDatosContablesProvider() {
    	this.datosPorEmpresa = Map.ofEntries(
    	        Map.entry("EMP-001", new DatosContables(
    	                new BigDecimal("150000.00"),
    	                new BigDecimal("80000.00"),
    	                new BigDecimal("300000.00"),
    	                LocalDate.of(2022, 1, 10)
    	        )),
    	        Map.entry("EMP-002", new DatosContables(
    	                new BigDecimal("50000.00"),
    	                new BigDecimal("120000.00"),
    	                new BigDecimal("180000.00"),
    	                LocalDate.of(2025, 2, 1)
    	        )),
    	        Map.entry("EMP-003", new DatosContables(
    	                new BigDecimal("250000.00"),
    	                new BigDecimal("90000.00"),
    	                new BigDecimal("450000.00"),
    	                LocalDate.of(2020, 6, 15)
    	        )),
    	        Map.entry("EMP-004", new DatosContables(
    	                new BigDecimal("10000.00"),
    	                new BigDecimal("5000.00"),
    	                new BigDecimal("15000.00"),
    	                LocalDate.of(2025, 8, 20)
    	        )),
    	        Map.entry("EMP-LOW-001", new DatosContables(
    	                new BigDecimal("150000.00"),
    	                new BigDecimal("80000.00"),
    	                new BigDecimal("300000.00"),
    	                LocalDate.of(2021, 1, 10)
    	        )),
    	        Map.entry("EMP-HISTORY-001", new DatosContables(
    	                new BigDecimal("150000.00"),
    	                new BigDecimal("70000.00"),
    	                new BigDecimal("320000.00"),
    	                LocalDate.of(2020, 6, 15)
    	        )),
    	        Map.entry("EMP-REJECT-001", new DatosContables(
    	                new BigDecimal("50000.00"),
    	                new BigDecimal("120000.00"),
    	                new BigDecimal("180000.00"),
    	                LocalDate.of(2020, 2, 1)
    	        )),
    	        Map.entry("EMP-LEGAL-001", new DatosContables(
    	                new BigDecimal("120000.00"),
    	                new BigDecimal("50000.00"),
    	                new BigDecimal("250000.00"),
    	                LocalDate.of(2019, 3, 20)
    	        )),
    	        Map.entry("EMP-NEW-001", new DatosContables(
    	                new BigDecimal("90000.00"),
    	                new BigDecimal("20000.00"),
    	                new BigDecimal("100000.00"),
    	                LocalDate.now().minusMonths(10)
    	        )),
    	        Map.entry("EMP-HIGH-001", new DatosContables(
    	                new BigDecimal("10000.00"),
    	                new BigDecimal("5000.00"),
    	                new BigDecimal("30000.00"),
    	                LocalDate.of(2021, 5, 10)
    	        )),
    	        Map.entry("EMP-STRICT-001", new DatosContables(
    	                new BigDecimal("150000.00"),
    	                new BigDecimal("45000.00"),
    	                new BigDecimal("350000.00"),
    	                LocalDate.of(2020, 7, 1)
    	        )),
    	        Map.entry("EMP-BORDER-001", new DatosContables(
    	                new BigDecimal("10000.00"),
    	                new BigDecimal("4000.00"),
    	                new BigDecimal("25000.00"),
    	                LocalDate.of(2020, 9, 1)
    	        )),
    	        Map.entry("EMP-COMBO-001", new DatosContables(
    	                new BigDecimal("10000.00"),
    	                new BigDecimal("6000.00"),
    	                new BigDecimal("25000.00"),
    	                LocalDate.now().minusMonths(8)
    	        )),
    	        Map.entry("EMP-COMBO-002", new DatosContables(
    	                new BigDecimal("30000.00"),
    	                new BigDecimal("15000.00"),
    	                new BigDecimal("90000.00"),
    	                LocalDate.now().minusMonths(8)
    	        ))
    	);
    }

    @Override
    public DatosContables obtenerPorEmpresaId(String empresaId) {
        validarEmpresaId(empresaId);

        DatosContables datos = datosPorEmpresa.get(empresaId);
        if (datos == null) {
            throw new BusinessException(
                    "DATOS_CONTABLES_NO_ENCONTRADOS",
                    "No existe información contable para la empresa",
                    Map.of("empresaId", empresaId)
            );
        }

        return datos;
    }

    private void validarEmpresaId(String empresaId) {
        if (empresaId == null || empresaId.isBlank()) {
            throw new IllegalArgumentException("empresaId es obligatorio");
        }
    }
}