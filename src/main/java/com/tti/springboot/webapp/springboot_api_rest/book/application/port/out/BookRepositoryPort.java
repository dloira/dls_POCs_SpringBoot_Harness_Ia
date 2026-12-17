package com.tti.springboot.webapp.springboot_api_rest.book.application.port.out;

import com.tti.springboot.webapp.springboot_api_rest.book.domain.Book;

import java.util.List;
import java.util.Optional;

/** Puerto de salida: persistencia de libros (implementado por un adaptador). */
public interface BookRepositoryPort {

    List<Book> findAll();

    Optional<Book> findById(Long id);

    List<Book> findByAuthorId(Long authorId);

    boolean existsByAuthorId(Long authorId);

    /** Inserta si el id es nulo (asignando uno nuevo) o reemplaza si ya existe. */
    Book save(Book book);

    void deleteById(Long id);
}
