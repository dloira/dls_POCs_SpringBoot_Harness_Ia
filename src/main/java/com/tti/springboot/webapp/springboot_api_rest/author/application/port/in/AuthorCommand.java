package com.tti.springboot.webapp.springboot_api_rest.author.application.port.in;

/** Datos necesarios para crear o actualizar un autor. */
public record AuthorCommand(String name, String nationality) {
}
