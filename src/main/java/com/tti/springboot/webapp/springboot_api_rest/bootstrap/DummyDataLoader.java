package com.tti.springboot.webapp.springboot_api_rest.bootstrap;

import com.tti.springboot.webapp.springboot_api_rest.author.application.port.in.AuthorCommand;
import com.tti.springboot.webapp.springboot_api_rest.author.application.port.in.AuthorCommandUseCase;
import com.tti.springboot.webapp.springboot_api_rest.book.application.port.in.BookCommand;
import com.tti.springboot.webapp.springboot_api_rest.book.application.port.in.BookCommandUseCase;
import com.tti.springboot.webapp.springboot_api_rest.author.domain.Author;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Carga datos de ejemplo al arrancar. Se usan los casos de uso (no los repositorios),
 * de forma que los datos pasen por las mismas reglas de negocio que cualquier peticion.
 * Desactivable con {@code app.dummy-data.enabled=false}.
 */
@Component
@ConditionalOnProperty(name = "app.dummy-data.enabled", havingValue = "true", matchIfMissing = true)
public class DummyDataLoader implements CommandLineRunner {

    private final AuthorCommandUseCase authors;
    private final BookCommandUseCase books;

    public DummyDataLoader(AuthorCommandUseCase authors, BookCommandUseCase books) {
        this.authors = authors;
        this.books = books;
    }

    @Override
    public void run(String... args) {
        Author marquez = authors.create(new AuthorCommand("Gabriel García Márquez", "Colombiana"));
        Author cervantes = authors.create(new AuthorCommand("Miguel de Cervantes", "Española"));
        Author allende = authors.create(new AuthorCommand("Isabel Allende", "Chilena"));

        books.create(new BookCommand("Cien años de soledad", "978-0000000001", 1967,
                new BigDecimal("18.50"), marquez.id()));
        books.create(new BookCommand("El amor en los tiempos del cólera", "978-0000000002", 1985,
                new BigDecimal("16.90"), marquez.id()));
        books.create(new BookCommand("Don Quijote de la Mancha", "978-0000000003", 1605,
                new BigDecimal("12.00"), cervantes.id()));
        books.create(new BookCommand("La casa de los espíritus", "978-0000000004", 1982,
                new BigDecimal("15.75"), allende.id()));
    }
}
