package com.tti.springboot.webapp.springboot_api_rest.author.infrastructure.web;

import com.tti.springboot.webapp.springboot_api_rest.author.application.port.in.AuthorCommandUseCase;
import com.tti.springboot.webapp.springboot_api_rest.author.application.port.in.AuthorQueryUseCase;
import com.tti.springboot.webapp.springboot_api_rest.author.infrastructure.web.dto.AuthorRequest;
import com.tti.springboot.webapp.springboot_api_rest.author.infrastructure.web.dto.AuthorResponse;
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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

/**
 * Adaptador de entrada HTTP para los autores. Solo traduce peticiones a casos de uso.
 */
@RestController
@RequestMapping("/api/v1/authors")
public class AuthorController {

    private final AuthorQueryUseCase queryUseCase;
    private final AuthorCommandUseCase commandUseCase;

    public AuthorController(AuthorQueryUseCase queryUseCase, AuthorCommandUseCase commandUseCase) {
        this.queryUseCase = queryUseCase;
        this.commandUseCase = commandUseCase;
    }

    @GetMapping
    public List<AuthorResponse> findAll() {
        return queryUseCase.findAll().stream().map(AuthorResponse::from).toList();
    }

    @GetMapping("/{id}")
    public AuthorResponse findById(@PathVariable Long id) {
        return AuthorResponse.from(queryUseCase.findById(id));
    }

    @PostMapping
    public ResponseEntity<AuthorResponse> create(@Valid @RequestBody AuthorRequest request) {
        AuthorResponse created = AuthorResponse.from(commandUseCase.create(request.toCommand()));
        return ResponseEntity
                .created(ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}").buildAndExpand(created.id()).toUri())
                .body(created);
    }

    @PutMapping("/{id}")
    public AuthorResponse update(@PathVariable Long id, @Valid @RequestBody AuthorRequest request) {
        return AuthorResponse.from(commandUseCase.update(id, request.toCommand()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        commandUseCase.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
