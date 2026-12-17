package com.tti.springboot.webapp.springboot_api_rest.book.application.port.in;

import com.tti.springboot.webapp.springboot_api_rest.book.domain.Book;

import java.util.List;

/** Puerto de entrada: consultas sobre libros. */
public interface BookQueryUseCase {

    List<Book> findAll();

    Book findById(Long id);

    List<Book> findByAuthorId(Long authorId);
}
