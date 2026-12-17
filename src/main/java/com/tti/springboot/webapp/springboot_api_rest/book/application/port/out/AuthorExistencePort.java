package com.tti.springboot.webapp.springboot_api_rest.book.application.port.out;

/**
 * Puerto de salida del slice "book": necesita saber si un autor existe.
 * No importa el slice "author"; la implementacion vive en el paquete bootstrap
 * y delega en el puerto de entrada de "author".
 */
public interface AuthorExistencePort {

    boolean exists(Long authorId);
}
