package com.tti.springboot.webapp.springboot_api_rest.author.application.port.out;

/**
 * Puerto de salida del slice "author": necesita saber si un autor tiene libros
 * (para impedir borrarlo). No sabe nada del slice "book": la implementacion vive
 * en el paquete bootstrap, que conecta ambos slices.
 */
public interface BookReferencePort {

    boolean hasBooks(Long authorId);
}
