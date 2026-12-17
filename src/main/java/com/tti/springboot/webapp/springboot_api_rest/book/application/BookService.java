package com.tti.springboot.webapp.springboot_api_rest.book.application;

import com.tti.springboot.webapp.springboot_api_rest.book.application.port.in.BookCommand;
import com.tti.springboot.webapp.springboot_api_rest.book.application.port.in.BookCommandUseCase;
import com.tti.springboot.webapp.springboot_api_rest.book.application.port.in.BookQueryUseCase;
import com.tti.springboot.webapp.springboot_api_rest.book.application.port.out.AuthorExistencePort;
import com.tti.springboot.webapp.springboot_api_rest.book.application.port.out.BookRepositoryPort;
import com.tti.springboot.webapp.springboot_api_rest.book.domain.Book;
import com.tti.springboot.webapp.springboot_api_rest.shared.domain.exception.ResourceNotFoundException;

import java.util.List;

/**
 * Casos de uso del slice "book". Para validar el autor usa el puerto
 * {@link AuthorExistencePort}, sin importar nada del slice "author".
 */
public class BookService implements BookQueryUseCase, BookCommandUseCase {

    private final BookRepositoryPort bookRepository;
    private final AuthorExistencePort authors;

    public BookService(BookRepositoryPort bookRepository, AuthorExistencePort authors) {
        this.bookRepository = bookRepository;
        this.authors = authors;
    }

    @Override
    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    @Override
    public Book findById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", id));
    }

    @Override
    public List<Book> findByAuthorId(Long authorId) {
        return bookRepository.findByAuthorId(authorId);
    }

    @Override
    public Book create(BookCommand command) {
        ensureAuthorExists(command.authorId());
        return bookRepository.save(toBook(null, command));
    }

    @Override
    public Book update(Long id, BookCommand command) {
        findById(id);
        ensureAuthorExists(command.authorId());
        return bookRepository.save(toBook(id, command));
    }

    @Override
    public void delete(Long id) {
        findById(id);
        bookRepository.deleteById(id);
    }

    private void ensureAuthorExists(Long authorId) {
        if (!authors.exists(authorId)) {
            throw new ResourceNotFoundException("Author", authorId);
        }
    }

    private static Book toBook(Long id, BookCommand command) {
        return new Book(id, command.title(), command.isbn(), command.publicationYear(),
                command.price(), command.authorId());
    }
}
