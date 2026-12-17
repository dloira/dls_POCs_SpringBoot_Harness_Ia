package com.tti.springboot.webapp.springboot_api_rest.book.application;

import com.tti.springboot.webapp.springboot_api_rest.book.application.port.in.BookCommand;
import com.tti.springboot.webapp.springboot_api_rest.book.application.port.out.AuthorExistencePort;
import com.tti.springboot.webapp.springboot_api_rest.book.application.port.out.BookRepositoryPort;
import com.tti.springboot.webapp.springboot_api_rest.book.domain.Book;
import com.tti.springboot.webapp.springboot_api_rest.shared.domain.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    private static final BigDecimal PRICE = new BigDecimal("10.00");

    @Mock
    private BookRepositoryPort bookRepository;

    @Mock
    private AuthorExistencePort authors;

    private BookService service;

    @BeforeEach
    void setUp() {
        service = new BookService(bookRepository, authors);
    }

    @Test
    void findAllReturnsBooksFromRepository() {
        List<Book> books = List.of(new Book(1L, "Don Quijote", "978-1", 1605, PRICE, 2L));
        when(bookRepository.findAll()).thenReturn(books);

        assertThat(service.findAll()).isEqualTo(books);
    }

    @Test
    void findByIdReturnsBookWhenPresent() {
        Book book = new Book(1L, "Don Quijote", "978-1", 1605, PRICE, 2L);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThat(service.findById(1L)).isEqualTo(book);
    }

    @Test
    void findByIdThrowsWhenBookDoesNotExist() {
        when(bookRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(42L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Book with id 42 not found");
    }

    @Test
    void findByAuthorIdDelegatesToRepository() {
        List<Book> books = List.of(new Book(1L, "Titulo", "978-1", 2000, PRICE, 3L));
        when(bookRepository.findByAuthorId(3L)).thenReturn(books);

        assertThat(service.findByAuthorId(3L)).isEqualTo(books);
    }

    @Test
    void createSavesBookWhenAuthorExists() {
        when(authors.exists(2L)).thenReturn(true);
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Book created = service.create(new BookCommand("Titulo", "978-9", 2001, PRICE, 2L));

        ArgumentCaptor<Book> captor = ArgumentCaptor.forClass(Book.class);
        verify(bookRepository).save(captor.capture());
        assertThat(captor.getValue().id()).isNull();
        assertThat(created.authorId()).isEqualTo(2L);
        assertThat(created.publicationYear()).isEqualTo(2001);
    }

    @Test
    void createRejectsBookWhenAuthorDoesNotExist() {
        when(authors.exists(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.create(new BookCommand("Titulo", "978-9", 2001, PRICE, 99L)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Author with id 99 not found");
        verify(bookRepository, never()).save(any());
    }

    @Test
    void updateReplacesExistingBook() {
        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(new Book(1L, "Viejo", "978-1", 1900, PRICE, 2L)));
        when(authors.exists(2L)).thenReturn(true);
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Book updated = service.update(1L, new BookCommand("Nuevo", "978-1", 1901, PRICE, 2L));

        assertThat(updated).isEqualTo(new Book(1L, "Nuevo", "978-1", 1901, PRICE, 2L));
    }

    @Test
    void updateThrowsWhenBookDoesNotExist() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(1L, new BookCommand("T", "I", 2000, PRICE, 2L)))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(bookRepository, never()).save(any());
    }

    @Test
    void updateThrowsWhenNewAuthorDoesNotExist() {
        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(new Book(1L, "Viejo", "978-1", 1900, PRICE, 2L)));
        when(authors.exists(50L)).thenReturn(false);

        assertThatThrownBy(() -> service.update(1L, new BookCommand("T", "I", 2000, PRICE, 50L)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Author with id 50 not found");
        verify(bookRepository, never()).save(any());
    }

    @Test
    void deleteRemovesExistingBook() {
        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(new Book(1L, "T", "I", 2000, PRICE, 2L)));

        service.delete(1L);

        verify(bookRepository).deleteById(1L);
    }

    @Test
    void deleteThrowsWhenBookDoesNotExist() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(1L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(bookRepository, never()).deleteById(any());
    }
}
