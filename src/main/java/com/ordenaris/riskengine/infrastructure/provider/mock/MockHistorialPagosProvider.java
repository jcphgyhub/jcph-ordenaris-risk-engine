package com.ordenaris.riskengine.infrastructure.provider.mock;


import java.util.Map;

import org.springframework.stereotype.Component;

import com.ordenaris.riskengine.domain.exception.BusinessException;
import com.ordenaris.riskengine.domain.model.HistorialPagos;
import com.ordenaris.riskengine.domain.provider.HistorialPagosProvider;

/**
 * Implementación mock del puerto {@link HistorialPagosProvider}.
 *
 * <p>Simula una fuente de datos de historial de pagos en memoria,
 * permitiendo ejecutar el motor de evaluación sin dependencias externas
 * como bases de datos o APIs.</p>
 *
 * <p><b>Arquitectura hexagonal:</b></p>
 * <p>Este componente es un adaptador de infraestructura que implementa
 * un puerto definido en el dominio.</p>
 */
@Component
public class MockHistorialPagosProvider implements HistorialPagosProvider {

    private final Map<String, HistorialPagos> historialPorEmpresa;

    public MockHistorialPagosProvider() {
       
    	this.historialPorEmpresa = Map.ofEntries(
    	        Map.entry("EMP-001", new HistorialPagos(
    	                false,
    	                true,
    	                true
    	        )),
    	        Map.entry("EMP-002", new HistorialPagos(
    	                true,
    	                false,
    	                false
    	        )),
    	        Map.entry("EMP-003", new HistorialPagos(
    	                false,
    	                true,
    	                true
    	        )),
    	        Map.entry("EMP-004", new HistorialPagos(
    	                false,
    	                false,
    	                false
    	        )),
    	        Map.entry("EMP-LOW-001", new HistorialPagos(
    	                false,
    	                false,
    	                false
    	        )),
    	        Map.entry("EMP-HISTORY-001", new HistorialPagos(
    	                false,
    	                true,
    	                true
    	        )),
    	        Map.entry("EMP-REJECT-001", new HistorialPagos(
    	                true,
    	                false,
    	                false
    	        )),
    	        Map.entry("EMP-LEGAL-001", new HistorialPagos(
    	                false,
    	                false,
    	                false
    	        )),
    	        Map.entry("EMP-NEW-001", new HistorialPagos(
    	                false,
    	                false,
    	                false
    	        )),
    	        Map.entry("EMP-HIGH-001", new HistorialPagos(
    	                false,
    	                false,
    	                false
    	        )),
    	        Map.entry("EMP-STRICT-001", new HistorialPagos(
    	                false,
    	                false,
    	                false
    	        )),
    	        Map.entry("EMP-BORDER-001", new HistorialPagos(
    	                false,
    	                false,
    	                false
    	        )),
    	        Map.entry("EMP-COMBO-001", new HistorialPagos(
    	                false,
    	                true,
    	                true
    	        )),
    	        Map.entry("EMP-COMBO-002", new HistorialPagos(
    	                false,
    	                false,
    	                false
    	        ))
    	);
    }

    @Override
    public HistorialPagos obtenerPorEmpresaId(String empresaId) {
        validarEmpresaId(empresaId);

        HistorialPagos historial = historialPorEmpresa.get(empresaId);
        if (historial == null) {
            throw new BusinessException(
                    "HISTORIAL_PAGOS_NO_ENCONTRADO",
                    "No existe historial de pagos para la empresa",
                    Map.of("empresaId", empresaId)
            );
        }

        return historial;
    }

    private void validarEmpresaId(String empresaId) {
        if (empresaId == null || empresaId.isBlank()) {
            throw new IllegalArgumentException("empresaId es obligatorio");
        }
    }
}