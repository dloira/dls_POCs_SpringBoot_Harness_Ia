package com.tti.springboot.webapp.springboot_api_rest.bootstrap.integration;

import com.tti.springboot.webapp.springboot_api_rest.author.application.port.in.AuthorQueryUseCase;
import com.tti.springboot.webapp.springboot_api_rest.book.application.port.out.AuthorExistencePort;
import org.springframework.stereotype.Component;

/**
 * Conecta el slice "book" con el slice "author".
 * Implementa el puerto de salida de "book" usando el puerto de entrada de "author".
 * Vive en bootstrap porque es el unico paquete autorizado a conocer ambos slices.
 */
@Component
class AuthorExistenceAdapter implements AuthorExistencePort {

    private final AuthorQueryUseCase authors;

    AuthorExistenceAdapter(AuthorQueryUseCase authors) {
        this.authors = authors;
    }

    @Override
    public boolean exists(Long authorId) {
        return authors.exists(authorId);
    }
}
