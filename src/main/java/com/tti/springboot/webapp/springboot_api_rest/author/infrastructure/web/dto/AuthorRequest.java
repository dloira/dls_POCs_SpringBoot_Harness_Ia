package com.tti.springboot.webapp.springboot_api_rest.author.infrastructure.web.dto;

import com.tti.springboot.webapp.springboot_api_rest.author.application.port.in.AuthorCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthorRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 60) String nationality) {

    public AuthorCommand toCommand() {
        return new AuthorCommand(name, nationality);
    }
}
