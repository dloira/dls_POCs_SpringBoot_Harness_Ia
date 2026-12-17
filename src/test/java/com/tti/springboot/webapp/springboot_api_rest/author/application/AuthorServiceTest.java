package com.tti.springboot.webapp.springboot_api_rest.author.application;

import com.tti.springboot.webapp.springboot_api_rest.author.application.port.in.AuthorCommand;
import com.tti.springboot.webapp.springboot_api_rest.author.application.port.out.AuthorRepositoryPort;
import com.tti.springboot.webapp.springboot_api_rest.author.application.port.out.BookReferencePort;
import com.tti.springboot.webapp.springboot_api_rest.author.domain.Author;
import com.tti.springboot.webapp.springboot_api_rest.shared.domain.exception.BusinessRuleViolationException;
import com.tti.springboot.webapp.springboot_api_rest.shared.domain.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthorServiceTest {

    @Mock
    private AuthorRepositoryPort authorRepository;

    @Mock
    private BookReferencePort bookReferences;

    private AuthorService service;

    @BeforeEach
    void setUp() {
        service = new AuthorService(authorRepository, bookReferences);
    }

    @Test
    void findAllReturnsAuthorsFromRepository() {
        List<Author> authors = List.of(new Author(1L, "Miguel de Cervantes", "Española"));
        when(authorRepository.findAll()).thenReturn(authors);

        assertThat(service.findAll()).isEqualTo(authors);
    }

    @Test
    void findByIdReturnsAuthorWhenPresent() {
        Author author = new Author(1L, "Miguel de Cervantes", "Española");
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));

        assertThat(service.findById(1L)).isEqualTo(author);
    }

    @Test
    void findByIdThrowsWhenAuthorDoesNotExist() {
        when(authorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Author with id 99 not found");
    }

    @Test
    void existsReturnsTrueWhenAuthorIsPresent() {
        when(authorRepository.findById(1L))
                .thenReturn(Optional.of(new Author(1L, "Name", "Nationality")));

        assertThat(service.exists(1L)).isTrue();
    }

    @Test
    void existsReturnsFalseWhenAuthorIsMissing() {
        when(authorRepository.findById(1L)).thenReturn(Optional.empty());

        assertThat(service.exists(1L)).isFalse();
    }

    @Test
    void createSavesNewAuthorWithoutId() {
        when(authorRepository.save(any(Author.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Author created = service.create(new AuthorCommand("Isabel Allende", "Chilena"));

        ArgumentCaptor<Author> captor = ArgumentCaptor.forClass(Author.class);
        verify(authorRepository).save(captor.capture());
        assertThat(captor.getValue().id()).isNull();
        assertThat(captor.getValue().name()).isEqualTo("Isabel Allende");
        assertThat(created.nationality()).isEqualTo("Chilena");
    }

    @Test
    void updateReplacesExistingAuthor() {
        when(authorRepository.findById(1L))
                .thenReturn(Optional.of(new Author(1L, "Old name", "Old nationality")));
        when(authorRepository.save(any(Author.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Author updated = service.update(1L, new AuthorCommand("New name", "New nationality"));

        assertThat(updated).isEqualTo(new Author(1L, "New name", "New nationality"));
    }

    @Test
    void updateThrowsWhenAuthorDoesNotExistAndDoesNotSave() {
        when(authorRepository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(7L, new AuthorCommand("Name", "Nationality")))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(authorRepository, never()).save(any());
    }

    @Test
    void deleteRemovesAuthorWithoutBooks() {
        when(authorRepository.findById(1L))
                .thenReturn(Optional.of(new Author(1L, "Name", "Nationality")));
        when(bookReferences.hasBooks(1L)).thenReturn(false);

        service.delete(1L);

        verify(authorRepository).deleteById(1L);
    }

    @Test
    void deleteRejectsAuthorThatStillHasBooks() {
        when(authorRepository.findById(1L))
                .thenReturn(Optional.of(new Author(1L, "Name", "Nationality")));
        when(bookReferences.hasBooks(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.delete(1L))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("has books");
        verify(authorRepository, never()).deleteById(any());
    }

    @Test
    void deleteThrowsWhenAuthorDoesNotExist() {
        when(authorRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(5L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(authorRepository, never()).deleteById(any());
    }
}
