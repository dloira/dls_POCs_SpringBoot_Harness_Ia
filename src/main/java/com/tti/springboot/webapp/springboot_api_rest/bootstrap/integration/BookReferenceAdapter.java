package com.tti.springboot.webapp.springboot_api_rest.bootstrap.integration;

import com.tti.springboot.webapp.springboot_api_rest.author.application.port.out.BookReferencePort;
import com.tti.springboot.webapp.springboot_api_rest.book.application.port.in.BookQueryUseCase;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * Conecta el slice "author" con el slice "book".
 * Implementa el puerto de salida de "author" usando el puerto de entrada de "book".
 *
 * {@code @Lazy} rompe un ciclo de creacion: AuthorService necesita este adaptador,
 * y este adaptador necesita BookService, que a su vez necesita el adaptador de autores.
 */
@Component
class BookReferenceAdapter implements BookReferencePort {

    private final BookQueryUseCase books;

    BookReferenceAdapter(@Lazy BookQueryUseCase books) {
        this.books = books;
    }

    @Override
    public boolean hasBooks(Long authorId) {
        return !books.findByAuthorId(authorId).isEmpty();
    }
}
