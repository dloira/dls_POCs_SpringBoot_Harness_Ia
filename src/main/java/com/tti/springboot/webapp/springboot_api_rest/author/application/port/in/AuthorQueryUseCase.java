package com.tti.springboot.webapp.springboot_api_rest.author.application.port.in;

import com.tti.springboot.webapp.springboot_api_rest.author.domain.Author;

import java.util.List;

/** Puerto de entrada: consultas sobre autores. */
public interface AuthorQueryUseCase {

    List<Author> findAll();

    Author findById(Long id);

    boolean exists(Long id);
}
