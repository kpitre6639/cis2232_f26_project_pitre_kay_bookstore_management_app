package ca.hccis.bookstore.rest;

import ca.hccis.bookstore.bo.BookValidationBO;
import ca.hccis.bookstore.jpa.entity.Book;
import ca.hccis.bookstore.repositories.BookRepository;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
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

import java.net.URI;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

/**
 * REST service that exposes the Book data as JSON.
 *
 * Path follows the class example: /api/{ServiceName}/v1/{resource}.
 * Response codes follow the HTTP standard: 200 for a found record or list,
 * 201 when a record is created, 204 when there is nothing to return,
 * 400 when the body fails validation, 404 when the id does not exist.
 *
 * @author KP
 * @since 2026-12-04
 */
@RestController
@OpenAPIDefinition(info =
@Info(title = "Book Service", version = "1", description = "Services to work with bookstore sales data"))
//Gives Swagger UI an Authorize button so the secured service can be tried with a JWT
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
@RequestMapping("/api/BookService/v1/books")
public class BookService {

    private static final Logger LOGGER = LoggerFactory.getLogger(BookService.class);
    private static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    private final BookRepository repo;
    private final Validator validator;

    /**
     * Repository and validator arrive by constructor injection.
     *
     * The validator is injected (rather than using @Valid on the body) so the
     * service can default createdDateTime before the constraints are checked -
     * a caller of the API should not have to supply a created timestamp.
     *
     * @param repo      Spring Data repository for Book
     * @param validator Jakarta bean validator
     * @author KP
     * @since 2026-12-04
     */
    @Autowired
    public BookService(BookRepository repo, Validator validator) {
        this.repo = repo;
        this.validator = validator;
    }

    /**
     * Get all books.
     *
     * @return 200 with the list, or 204 when the table is empty
     * @author KP
     * @since 2026-12-04
     */
    @Operation(summary = "Get all books")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Books returned"),
            @ApiResponse(responseCode = "204", description = "No books on file")})
    @GetMapping
    public ResponseEntity<List<Book>> getAll() {

        //CrudRepository returns an Iterable - copy it into a List for the body
        List<Book> books = new ArrayList<>();
        repo.findAll().forEach(books::add);

        if (books.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        LOGGER.info("REST getAll returned {} books", books.size());
        return ResponseEntity.ok(books);
    }

    /**
     * Get one book by id.
     *
     * @param id the book id
     * @return 200 with the book, or 404 when the id does not exist
     * @author KP
     * @since 2026-12-04
     */
    @Operation(summary = "Get one book by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book returned"),
            @ApiResponse(responseCode = "404", description = "No book with that id")})
    @GetMapping("/{id}")
    public ResponseEntity<Book> getById(@PathVariable Integer id) {

        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Delete one book by id.
     *
     * @param id the book id
     * @return 204 when deleted, or 404 when the id does not exist
     * @author KP
     * @since 2026-12-04
     */
    @Operation(summary = "Delete a book by id")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Book deleted"),
            @ApiResponse(responseCode = "404", description = "No book with that id")})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {

        //Check first so a missing id is reported instead of silently ignored
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repo.deleteById(id);
        LOGGER.info("REST deleted book {}", id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Add a book.
     *
     * The id is ignored (the database assigns it) and createdDateTime is set
     * here when the caller leaves it out.  The body is then validated against
     * the constraints on the entity; any failure returns 400 with the field
     * names and messages so the caller knows what to fix.
     *
     * @param book the book from the JSON body
     * @return 201 with the saved book and a Location header, or 400 with the
     *         validation messages
     * @author KP
     * @since 2026-12-04
     */
    @Operation(summary = "Add a book")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Book created"),
            @ApiResponse(responseCode = "400", description = "Invalid values - body lists the fields")})
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Book book) {

        //Never trust an id on a post - the database assigns it
        book.setId(null);
        defaultCreatedDateTime(book);

        Map<String, String> errors = validate(book);
        if (!errors.isEmpty()) {
            LOGGER.info("REST create rejected: {}", errors);
            return ResponseEntity.badRequest().body(errors);
        }

        Book saved = repo.save(book);
        LOGGER.info("REST created book {}", saved.getId());

        //201 Created with the address of the new resource
        return ResponseEntity.created(URI.create("/api/BookService/v1/books/" + saved.getId())).body(saved);
    }

    /**
     * Update a book.
     *
     * @param id   the book id from the path
     * @param book the new values from the JSON body
     * @return 200 with the saved book, 400 with validation messages, or 404
     *         when the id does not exist
     * @author KP
     * @since 2026-12-04
     */
    @Operation(summary = "Update a book")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book updated"),
            @ApiResponse(responseCode = "400", description = "Invalid values - body lists the fields"),
            @ApiResponse(responseCode = "404", description = "No book with that id")})
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Integer id, @RequestBody Book book) {

        Optional<Book> existing = repo.findById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        //The path decides which row changes; keep the original created stamp
        book.setId(id);
        if (book.getCreatedDateTime() == null || book.getCreatedDateTime().isBlank()) {
            book.setCreatedDateTime(existing.get().getCreatedDateTime());
        }

        Map<String, String> errors = validate(book);
        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(errors);
        }

        return ResponseEntity.ok(repo.save(book));
    }

    /**
     * Set createdDateTime to now when the caller did not supply one.
     *
     * @param book the book to default
     * @author KP
     * @since 2026-12-04
     */
    private void defaultCreatedDateTime(Book book) {
        if (book.getCreatedDateTime() == null || book.getCreatedDateTime().isBlank()) {
            book.setCreatedDateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern(DATE_TIME_FORMAT)));
        }
    }

    /**
     * Run the entity constraints and collect the failures by field name.
     *
     * @param book the book to validate
     * @return field name to message, empty when the book is valid
     * @author KP
     * @since 2026-12-04
     */
    private Map<String, String> validate(Book book) {
        Set<ConstraintViolation<Book>> violations = validator.validate(book);

        //TreeMap so the fields come back in a predictable order
        Map<String, String> errors = new TreeMap<>();
        for (ConstraintViolation<Book> violation : violations) {
            errors.put(violation.getPropertyPath().toString(), violation.getMessage());
        }

        //KP 2026-12-13 Sprint 5 - the business rules apply to the API too, so
        //a client cannot post what the form would refuse
        int ruleNumber = 1;
        for (String message : BookValidationBO.validate(book)) {
            errors.put("businessRule" + ruleNumber++, message);
        }
        return errors;
    }
}
