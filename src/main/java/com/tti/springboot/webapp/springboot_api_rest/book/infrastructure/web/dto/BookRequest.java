package com.tti.springboot.webapp.springboot_api_rest.book.infrastructure.web.dto;

import com.tti.springboot.webapp.springboot_api_rest.book.application.port.in.BookCommand;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record BookRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 20) String isbn,
        @Min(1450) @Max(2100) int publicationYear,
        @NotNull @DecimalMin("0.00") BigDecimal price,
        @NotNull Long authorId) {

    public BookCommand toCommand() {
        return new BookCommand(title, isbn, publicationYear, price, authorId);
    }
}
