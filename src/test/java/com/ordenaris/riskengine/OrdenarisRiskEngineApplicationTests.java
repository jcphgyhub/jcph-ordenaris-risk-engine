package com.ordenaris.riskengine;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.ordenaris.riskengine.api.controller.RiskEvaluationController;
import com.ordenaris.riskengine.application.handler.RiskEvaluationHandler;
import com.ordenaris.riskengine.domain.service.RiskEvaluationService;


/**
 * Prueba de integración básica del contexto Spring Boot.
 *
 * <p>Esta clase valida que la aplicación puede arrancar correctamente
 * dentro del entorno de pruebas y que los componentes principales
 * del flujo de evaluación de riesgo están disponibles en el contenedor
 * de Spring.</p>
 *
 * <p>Su propósito no es validar lógica de negocio, sino confirmar
 * que la configuración general de la aplicación es consistente y que
 * el wiring de dependencias funciona correctamente.</p>
 *
 * <p>Este tipo de prueba actúa como un "smoke test" del sistema.</p>
 */
@SpringBootTest
class OrdenarisRiskEngineApplicationTests {

    /**
     * Handler principal del caso de uso.
     *
     * <p>Spring debe inyectar este bean correctamente. Si no puede hacerlo,
     * el contexto fallará y esta prueba no pasará.</p>
     */
    @Autowired
    private RiskEvaluationHandler handler;

    /**
     * Servicio de dominio que ejecuta el motor de evaluación de riesgo.
     *
     * <p>Se valida que el bean del servicio exista y esté correctamente
     * registrado en el contexto de Spring.</p>
     */
    @Autowired
    private RiskEvaluationService service;

    /**
     * Controlador REST principal de la aplicación.
     *
     * <p>Se comprueba que el endpoint principal del sistema fue registrado
     * y puede ser inyectado sin problemas.</p>
     */
    @Autowired
    private RiskEvaluationController controller;

    /**
     * Verifica que el contexto de Spring Boot se levanta correctamente
     * y que los beans principales del flujo están disponibles.
     *
     * <p>Qué valida esta prueba:</p>
     * <ul>
     *   <li>Que la aplicación inicia en el entorno de test.</li>
     *   <li>Que Spring registra correctamente los componentes.</li>
     *   <li>Que las dependencias pueden ser inyectadas.</li>
     * </ul>
     *
     * <p>Qué no valida:</p>
     * <ul>
     *   <li>No prueba reglas de negocio.</li>
     *   <li>No prueba respuestas HTTP.</li>
     *   <li>No prueba escenarios funcionales.</li>
     * </ul>
     */
    @Test
    void contextLoads() {
        assertNotNull(handler);
        assertNotNull(service);
        assertNotNull(controller);
    }
}
