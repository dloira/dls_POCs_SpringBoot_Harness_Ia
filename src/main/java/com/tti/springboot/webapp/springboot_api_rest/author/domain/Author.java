package com.tti.springboot.webapp.springboot_api_rest.author.domain;

/**
 * Entidad de dominio: autor de libros. No depende de ningun framework.
 */
public record Author(Long id, String name, String nationality) {

    public Author withId(Long newId) {
        return new Author(newId, name, nationality);
    }
}
