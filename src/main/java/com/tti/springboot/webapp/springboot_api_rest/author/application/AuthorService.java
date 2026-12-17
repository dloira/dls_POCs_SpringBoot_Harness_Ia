package com.tti.springboot.webapp.springboot_api_rest.author.application;

import com.tti.springboot.webapp.springboot_api_rest.author.application.port.in.AuthorCommand;
import com.tti.springboot.webapp.springboot_api_rest.author.application.port.in.AuthorCommandUseCase;
import com.tti.springboot.webapp.springboot_api_rest.author.application.port.in.AuthorQueryUseCase;
import com.tti.springboot.webapp.springboot_api_rest.author.application.port.out.AuthorRepositoryPort;
import com.tti.springboot.webapp.springboot_api_rest.author.application.port.out.BookReferencePort;
import com.tti.springboot.webapp.springboot_api_rest.author.domain.Author;
import com.tti.springboot.webapp.springboot_api_rest.shared.domain.exception.BusinessRuleViolationException;
import com.tti.springboot.webapp.springboot_api_rest.shared.domain.exception.ResourceNotFoundException;

import java.util.List;

/**
 * Casos de uso del slice "author". Solo conoce sus propios puertos: nunca importa
 * clases del slice "book".
 */
public class AuthorService implements AuthorQueryUseCase, AuthorCommandUseCase {

    private final AuthorRepositoryPort authorRepository;
    private final BookReferencePort bookReferences;

    public AuthorService(AuthorRepositoryPort authorRepository, BookReferencePort bookReferences) {
        this.authorRepository = authorRepository;
        this.bookReferences = bookReferences;
    }

    @Override
    public List<Author> findAll() {
        return authorRepository.findAll();
    }

    @Override
    public Author findById(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author", id));
    }

    @Override
    public boolean exists(Long id) {
        return authorRepository.findById(id).isPresent();
    }

    @Override
    public Author create(AuthorCommand command) {
        return authorRepository.save(new Author(null, command.name(), command.nationality()));
    }

    @Override
    public Author update(Long id, AuthorCommand command) {
        findById(id);
        return authorRepository.save(new Author(id, command.name(), command.nationality()));
    }

    @Override
    public void delete(Long id) {
        findById(id);
        if (bookReferences.hasBooks(id)) {
            throw new BusinessRuleViolationException(
                    "Author with id " + id + " has books and cannot be deleted");
        }
        authorRepository.deleteById(id);
    }
}
