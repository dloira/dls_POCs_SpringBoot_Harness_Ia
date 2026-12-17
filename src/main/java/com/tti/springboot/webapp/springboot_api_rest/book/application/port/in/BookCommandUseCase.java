package com.tti.springboot.webapp.springboot_api_rest.book.application.port.in;

import com.tti.springboot.webapp.springboot_api_rest.book.domain.Book;

/** Puerto de entrada: comandos que modifican libros. */
public interface BookCommandUseCase {

    Book create(BookCommand command);

    Book update(Long id, BookCommand command);

    void delete(Long id);
}
