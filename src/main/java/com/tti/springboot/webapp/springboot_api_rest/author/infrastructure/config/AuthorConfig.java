package com.tti.springboot.webapp.springboot_api_rest.author.infrastructure.config;

import com.tti.springboot.webapp.springboot_api_rest.author.application.AuthorService;
import com.tti.springboot.webapp.springboot_api_rest.author.application.port.out.AuthorRepositoryPort;
import com.tti.springboot.webapp.springboot_api_rest.author.application.port.out.BookReferencePort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cableado del slice "author": crea el servicio y le entrega sus puertos de salida.
 */
@Configuration
public class AuthorConfig {

    @Bean
    AuthorService authorService(AuthorRepositoryPort authorRepository, BookReferencePort bookReferences) {
        return new AuthorService(authorRepository, bookReferences);
    }
}
