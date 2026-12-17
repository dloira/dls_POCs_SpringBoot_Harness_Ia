package com.tti.springboot.webapp.springboot_api_rest.shared.domain.exception;

/**
 * Se lanza cuando la entidad solicitada no existe.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, Object id) {
        super(resource + " with id " + id + " not found");
    }
}
