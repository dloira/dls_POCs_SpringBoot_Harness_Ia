package com.tti.springboot.webapp.springboot_api_rest.book.infrastructure.config;

import com.tti.springboot.webapp.springboot_api_rest.book.application.BookService;
import com.tti.springboot.webapp.springboot_api_rest.book.application.port.out.AuthorExistencePort;
import com.tti.springboot.webapp.springboot_api_rest.book.application.port.out.BookRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cableado del slice "book": crea el servicio y le entrega sus puertos de salida.
 */
@Configuration
public class BookConfig {

    @Bean
    BookService bookService(BookRepositoryPort bookRepository, AuthorExistencePort authors) {
        return new BookService(bookRepository, authors);
    }
}
