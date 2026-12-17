package com.tti.springboot.webapp.springboot_api_rest.book.application.port.in;

import java.math.BigDecimal;

/** Datos necesarios para crear o actualizar un libro. */
public record BookCommand(String title, String isbn, int publicationYear, BigDecimal price, Long authorId) {
}
