package com.tti.springboot.webapp.springboot_api_rest.author.infrastructure.web.dto;

import com.tti.springboot.webapp.springboot_api_rest.author.domain.Author;

public record AuthorResponse(Long id, String name, String nationality) {

    public static AuthorResponse from(Author author) {
        return new AuthorResponse(author.id(), author.name(), author.nationality());
    }
}
