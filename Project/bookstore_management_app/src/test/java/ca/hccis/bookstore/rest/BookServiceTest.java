package ca.hccis.bookstore.rest;

import ca.hccis.bookstore.jpa.entity.Book;
import ca.hccis.bookstore.repositories.BookRepository;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the Book REST service - Sprint 4.
 *
 * The repository is a Mockito mock so no database is needed; the validator
 * is the real one so the entity constraints are what is being tested.
 *
 * @author KP
 * @since 2026-12-04
 */
@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository repo;

    private BookService service;

    /**
     * Build the service with the mocked repository and a real validator.
     *
     * @author KP
     * @since 2026-12-04
     */
    @BeforeEach
    void setUp() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        service = new BookService(repo, validator);
    }

    /**
     * A valid post is saved, comes back 201 with the id the database assigned,
     * and gets a createdDateTime stamped by the service.
     *
     * @author KP
     * @since 2026-12-04
     */
    @Test
    @DisplayName("create - valid book is saved and returns 201 with id")
    void create_validBook_returnsCreated() {
        Book input = new Book();
        input.setBookName("Dune");
        input.setAuthor("Frank Herbert");
        input.setGenre("Science Fiction");
        input.setPrice(new BigDecimal("12.99"));
        input.setDateReleased("1965");
        input.setAmountSold(3);
        input.setInventoryAmount(10);

        //The mock stands in for the database assigning an id
        when(repo.save(any(Book.class))).thenAnswer(invocation -> {
            Book saved = invocation.getArgument(0);
            saved.setId(42);
            return saved;
        });

        ResponseEntity<?> response = service.create(input);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        Book body = (Book) response.getBody();
        assertNotNull(body);
        assertEquals(42, body.getId());
        assertNotNull(body.getCreatedDateTime(), "service should stamp createdDateTime");
        assertEquals("/api/BookService/v1/books/42", response.getHeaders().getLocation().getPath());
        verify(repo).save(any(Book.class));
    }

    /**
     * A post with invalid values is rejected with 400, the body names the
     * fields that failed, and nothing is saved.
     *
     * @author KP
     * @since 2026-12-04
     */
    @Test
    @DisplayName("create - invalid book returns 400 with field messages and is not saved")
    void create_invalidBook_returnsBadRequest() {
        Book input = new Book();
        input.setBookName("");                       //NotBlank
        input.setAuthor("Frank Herbert");
        input.setGenre("Science Fiction");
        input.setPrice(new BigDecimal("-1.00"));     //DecimalMin 0.00
        input.setDateReleased("65");                 //Pattern \d{4}

        ResponseEntity<?> response = service.create(input);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        @SuppressWarnings("unchecked")
        Map<String, String> errors = (Map<String, String>) response.getBody();
        assertNotNull(errors);
        assertTrue(errors.containsKey("bookName"), "title error expected");
        assertTrue(errors.containsKey("price"), "price error expected");
        assertTrue(errors.containsKey("dateReleased"), "year error expected");
        verify(repo, never()).save(any(Book.class));
    }
}
