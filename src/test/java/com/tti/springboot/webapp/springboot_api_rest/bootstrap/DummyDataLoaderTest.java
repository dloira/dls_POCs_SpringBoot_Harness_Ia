package com.tti.springboot.webapp.springboot_api_rest.bootstrap;

import com.tti.springboot.webapp.springboot_api_rest.author.application.port.in.AuthorCommand;
import com.tti.springboot.webapp.springboot_api_rest.author.application.port.in.AuthorCommandUseCase;
import com.tti.springboot.webapp.springboot_api_rest.book.application.port.in.BookCommand;
import com.tti.springboot.webapp.springboot_api_rest.book.application.port.in.BookCommandUseCase;
import com.tti.springboot.webapp.springboot_api_rest.author.domain.Author;
import com.tti.springboot.webapp.springboot_api_rest.book.domain.Book;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DummyDataLoaderTest {

    @Mock
    private AuthorCommandUseCase authors;

    @Mock
    private BookCommandUseCase books;

    @Test
    void runCreatesDummyAuthorsAndBooks() {
        AtomicLong ids = new AtomicLong();
        when(authors.create(any(AuthorCommand.class))).thenAnswer(invocation -> {
            AuthorCommand command = invocation.getArgument(0);
            return new Author(ids.incrementAndGet(), command.name(), command.nationality());
        });

        new DummyDataLoader(authors, books).run();

        verify(authors, times(3)).create(any(AuthorCommand.class));
        verify(books, times(4)).create(any(BookCommand.class));
    }

    @Test
    void dummyBooksReferenceTheAuthorsCreatedFirst() {
        AtomicLong ids = new AtomicLong();
        when(authors.create(any(AuthorCommand.class))).thenAnswer(invocation -> {
            AuthorCommand command = invocation.getArgument(0);
            return new Author(ids.incrementAndGet(), command.name(), command.nationality());
        });

        new DummyDataLoader(authors, books).run();

        ArgumentCaptor<BookCommand> captor = ArgumentCaptor.forClass(BookCommand.class);
        verify(books, times(4)).create(captor.capture());
        assertThat(captor.getAllValues()).allSatisfy(command -> {
            assertThat(command.authorId()).isBetween(1L, 3L);
            assertThat(command.price()).isNotNull();
        });
    }
}
