package com.tti.springboot.webapp.springboot_api_rest.book.infrastructure.web;

import com.tti.springboot.webapp.springboot_api_rest.book.application.port.in.BookCommandUseCase;
import com.tti.springboot.webapp.springboot_api_rest.book.application.port.in.BookQueryUseCase;
import com.tti.springboot.webapp.springboot_api_rest.book.infrastructure.web.dto.BookRequest;
import com.tti.springboot.webapp.springboot_api_rest.book.infrastructure.web.dto.BookResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

/**
 * Adaptador de entrada HTTP para los libros. Solo traduce peticiones a casos de uso.
 */
@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private final BookQueryUseCase queryUseCase;
    private final BookCommandUseCase commandUseCase;

    public BookController(BookQueryUseCase queryUseCase, BookCommandUseCase commandUseCase) {
        this.queryUseCase = queryUseCase;
        this.commandUseCase = commandUseCase;
    }

    @GetMapping
    public List<BookResponse> findAll(@RequestParam(required = false) Long authorId) {
        var books = authorId == null ? queryUseCase.findAll() : queryUseCase.findByAuthorId(authorId);
        return books.stream().map(BookResponse::from).toList();
    }

    @GetMapping("/{id}")
    public BookResponse findById(@PathVariable Long id) {
        return BookResponse.from(queryUseCase.findById(id));
    }

    @PostMapping
    public ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest request) {
        BookResponse created = BookResponse.from(commandUseCase.create(request.toCommand()));
        return ResponseEntity
                .created(ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}").buildAndExpand(created.id()).toUri())
                .body(created);
    }

    @PutMapping("/{id}")
    public BookResponse update(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        return BookResponse.from(commandUseCase.update(id, request.toCommand()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        commandUseCase.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
