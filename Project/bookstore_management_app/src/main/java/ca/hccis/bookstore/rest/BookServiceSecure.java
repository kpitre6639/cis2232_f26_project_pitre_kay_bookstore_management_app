package ca.hccis.bookstore.rest;

import ca.hccis.bookstore.jpa.entity.Book;
import ca.hccis.bookstore.repositories.BookRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * Secured copy of the get-all service.
 *
 * Everything under /apisecure is locked by SecurityConfig: the request must
 * carry a valid Google JWT (Authorization: Bearer ...), and SecurityHelper then
 * checks the email claim.  Without a token the response is 401; with a token
 * for an email that is not allowed it is 403.  The open version of the same
 * data is in BookService under /api.
 *
 * @author KP
 * @since 2026-12-04
 */
@RestController
@RequestMapping("/apisecure/BookService/v1/books")
public class BookServiceSecure {

    private static final Logger LOGGER = LoggerFactory.getLogger(BookServiceSecure.class);

    private final BookRepository repo;

    /**
     * Repository arrives by constructor injection.
     *
     * @param repo Spring Data repository for Book
     * @author KP
     * @since 2026-12-04
     */
    @Autowired
    public BookServiceSecure(BookRepository repo) {
        this.repo = repo;
    }

    /**
     * Get all books - secured.
     *
     * @param jwt the verified token, supplied by Spring Security
     * @return 200 with the list, or 204 when the table is empty
     * @author KP
     * @since 2026-12-04
     */
    @Operation(summary = "Get all books (requires a Google JWT)",
            security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping
    @PreAuthorize("@securityHelper.hasAllowedEmail(authentication.principal)")
    public ResponseEntity<List<Book>> getAllSecure(@AuthenticationPrincipal Jwt jwt) {

        //Log who called - the email claim has already passed SecurityHelper
        LOGGER.info("Secured getAll called by {}", jwt.getClaimAsString("email"));

        List<Book> books = new ArrayList<>();
        repo.findAll().forEach(books::add);

        if (books.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(books);
    }
}
