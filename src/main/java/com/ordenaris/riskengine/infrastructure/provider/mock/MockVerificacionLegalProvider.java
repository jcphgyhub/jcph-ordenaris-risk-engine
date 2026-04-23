package com.ordenaris.riskengine.infrastructure.provider.mock;


import java.util.Map;

import org.springframework.stereotype.Component;

import com.ordenaris.riskengine.domain.exception.BusinessException;
import com.ordenaris.riskengine.domain.model.InformacionLegal;
import com.ordenaris.riskengine.domain.provider.VerificacionLegalProvider;

/**
 * Implementación mock del puerto {@link VerificacionLegalProvider}.
 *
 * <p>Simula una fuente de datos legales en memoria para ejecutar el motor
 * de evaluación sin dependencias externas.</p>
 *
 * <p><b>Arquitectura hexagonal:</b></p>
 * <p>Este componente es un adaptador de infraestructura que implementa
 * un puerto definido en el dominio.</p>
 */
@Component
public class MockVerificacionLegalProvider implements VerificacionLegalProvider {

    private final Map<String, InformacionLegal> infoLegalPorEmpresa;

    public MockVerificacionLegalProvider() {
    	this.infoLegalPorEmpresa = Map.ofEntries(
    	        Map.entry("EMP-001", new InformacionLegal(
    	                false,
    	                false,
    	                false,
    	                "Sin observaciones relevantes"
    	        )),
    	        Map.entry("EMP-002", new InformacionLegal(
    	                true,
    	                true,
    	                false,
    	                "Juicio mercantil activo"
    	        )),
    	        Map.entry("EMP-003", new InformacionLegal(
    	                false,
    	                false,
    	                false,
    	                ""
    	        )),
    	        Map.entry("EMP-004", new InformacionLegal(
    	                false,
    	                true,
    	                true,
    	                "Demandas y embargos registrados"
    	        )),
    	        Map.entry("EMP-LOW-001", new InformacionLegal(
    	                false,
    	                false,
    	                false,
    	                "Sin observaciones"
    	        )),
    	        Map.entry("EMP-HISTORY-001", new InformacionLegal(
    	                false,
    	                false,
    	                false,
    	                "Historial legal limpio"
    	        )),
    	        Map.entry("EMP-REJECT-001", new InformacionLegal(
    	                false,
    	                false,
    	                false,
    	                "Sin observaciones"
    	        )),
    	        Map.entry("EMP-LEGAL-001", new InformacionLegal(
    	                true,
    	                true,
    	                false,
    	                "Juicio mercantil activo"
    	        )),
    	        Map.entry("EMP-NEW-001", new InformacionLegal(
    	                false,
    	                false,
    	                false,
    	                "Empresa sin alertas legales"
    	        )),
    	        Map.entry("EMP-HIGH-001", new InformacionLegal(
    	                false,
    	                false,
    	                false,
    	                "Sin observaciones"
    	        )),
    	        Map.entry("EMP-STRICT-001", new InformacionLegal(
    	                false,
    	                false,
    	                false,
    	                "Sin observaciones"
    	        )),
    	        Map.entry("EMP-BORDER-001", new InformacionLegal(
    	                false,
    	                false,
    	                false,
    	                "Caso borde financiero"
    	        )),
    	        Map.entry("EMP-COMBO-001", new InformacionLegal(
    	                false,
    	                false,
    	                false,
    	                "Escenario combinado positivo"
    	        )),
    	        Map.entry("EMP-COMBO-002", new InformacionLegal(
    	                true,
    	                true,
    	                true,
    	                "Juicio activo, demandas y embargos"
    	        ))
    	);
    }

    @Override
    public InformacionLegal obtenerPorEmpresaId(String empresaId) {
        validarEmpresaId(empresaId);

        InformacionLegal info = infoLegalPorEmpresa.get(empresaId);
        if (info == null) {
            throw new BusinessException(
                    "INFORMACION_LEGAL_NO_ENCONTRADA",
                    "No existe información legal para la empresa",
                    Map.of("empresaId", empresaId)
            );
        }

        return info;
    }

    private void validarEmpresaId(String empresaId) {
        if (empresaId == null || empresaId.isBlank()) {
            throw new IllegalArgumentException("empresaId es obligatorio");
        }
    }
}