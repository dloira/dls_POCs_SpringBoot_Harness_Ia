package com.tti.springboot.webapp.springboot_api_rest.shared.domain.exception;

/**
 * Se lanza cuando una operacion viola una regla de negocio (p. ej. borrar un autor que tiene libros).
 */
public class BusinessRuleViolationException extends RuntimeException {

    public BusinessRuleViolationException(String message) {
        super(message);
    }
}
