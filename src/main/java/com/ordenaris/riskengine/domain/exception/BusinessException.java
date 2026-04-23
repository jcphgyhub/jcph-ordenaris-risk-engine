package com.ordenaris.riskengine.domain.exception;




import java.util.Map;

/**
 * Excepción de negocio del dominio.
 */
public class BusinessException extends RuntimeException {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final String code;
    private final Map<String, Object> details;

    // 🔥 NUEVO: constructor simple solo con mensaje (útil en reglas rápidas)
    public BusinessException(String message) {
        super(message);
        this.code = "BUSINESS_ERROR";
        this.details = Map.of();
    }

    public BusinessException(String code, String message) {
        super(message);
        this.code = code;
        this.details = Map.of();
    }

    public BusinessException(String code, String message, Map<String, Object> details) {
        super(message);
        this.code = code;
        this.details = details == null ? Map.of() : Map.copyOf(details);
    }

    // NUEVO: override para mejor logging
    @Override
    public String toString() {
        return "BusinessException{" +
                "code='" + code + '\'' +
                ", message='" + getMessage() + '\'' +
                ", details=" + details +
                '}';
    }

    public String getCode() {
        return code;
    }

    public Map<String, Object> getDetails() {
        return details;
    }
}

/*
 * Porque representa un error del negocio, no de HTTP ni de infraestructura.
 * Ejemplos de cuándo usarla:
 * 		1	datos insuficientes para evaluar
 * 		2	inconsistencia en el contexto
 * 		3	regla inválida
 * 		4	estado no permitido en la evaluación
 * 		5	Eso pertenece al lenguaje del negocio.
 * 
 * Qué significa conceptualmente
 * 	BusinessException responde a:
 * 				“algo no es válido desde el punto de vista del negocio”
 * 
 * 		NO responde a:
 * 
 *			error HTTP
 *			error técnico
 *			error de framework
 * 
 */


/*

	BusinessException 
		se ubica en el dominio porque 
		representa errores propios de la lógica de negocio y 
		puede ser lanzada desde 
		reglas, 
		servicios del dominio o 
		validaciones internas, 
		independientemente del mecanismo de exposición (HTTP u otros).

*/