package com.tti.springboot.webapp.springboot_api_rest.author.application.port.in;

import com.tti.springboot.webapp.springboot_api_rest.author.domain.Author;

/** Puerto de entrada: comandos que modifican autores. */
public interface AuthorCommandUseCase {

    Author create(AuthorCommand command);

    Author update(Long id, AuthorCommand command);

    void delete(Long id);
}
