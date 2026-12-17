package com.tti.springboot.webapp.springboot_api_rest.author.application.port.out;

import com.tti.springboot.webapp.springboot_api_rest.author.domain.Author;

import java.util.List;
import java.util.Optional;

/** Puerto de salida: persistencia de autores (implementado por un adaptador). */
public interface AuthorRepositoryPort {

    List<Author> findAll();

    Optional<Author> findById(Long id);

    /** Inserta si el id es nulo (asignando uno nuevo) o reemplaza si ya existe. */
    Author save(Author author);

    void deleteById(Long id);
}
