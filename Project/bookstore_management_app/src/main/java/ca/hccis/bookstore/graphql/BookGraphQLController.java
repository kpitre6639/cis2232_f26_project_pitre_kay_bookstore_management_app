package ca.hccis.bookstore.graphql;

import ca.hccis.bookstore.jpa.entity.Book;
import ca.hccis.bookstore.repositories.BookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * GraphQL controller for Book.
 *
 * Method names match the Query and Mutation fields in book.graphqls.  Try it
 * in GraphiQL at /graphiql (enabled in application.properties), for example:
 *
 *   { books { id bookName author price } }
 *   mutation { createBook(input: {bookName: "Dune", author: "Frank Herbert",
 *              genre: "Science Fiction", price: 12.99, dateReleased: "1965"}) { id } }
 *
 * @author KP
 * @since 2026-12-04
 */
@Controller
public class BookGraphQLController {

    private static final Logger LOGGER = LoggerFactory.getLogger(BookGraphQLController.class);
    private static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    private final BookRepository repo;

    /**
     * Repository arrives by constructor injection.
     *
     * @param repo Spring Data repository for Book
     * @author KP
     * @since 2026-12-04
     */
    public BookGraphQLController(BookRepository repo) {
        this.repo = repo;
    }

    /**
     * Query: all books.
     *
     * @return every book on file
     * @author KP
     * @since 2026-12-04
     */
    @QueryMapping
    public List<Book> books() {
        List<Book> all = new ArrayList<>();
        repo.findAll().forEach(all::add);
        return all;
    }

    /**
     * Query: one book by id.
     *
     * @param id the book id
     * @return the book, or null when the id does not exist
     * @author KP
     * @since 2026-12-04
     */
    @QueryMapping
    public Book bookById(@Argument Integer id) {
        return repo.findById(id).orElse(null);
    }

    /**
     * Query: books whose title or author contains the text.
     *
     * @param text the text to look for
     * @return the matching books, empty when none match
     * @author KP
     * @since 2026-12-04
     */
    @QueryMapping
    public List<Book> findByTitleOrAuthor(@Argument String text) {
        return repo.findByBookNameContainingIgnoreCaseOrAuthorContainingIgnoreCase(text, text);
    }

    /**
     * Mutation: add a book.  The server stamps createdDateTime.
     *
     * @param input the new values
     * @return the saved book with its id
     * @author KP
     * @since 2026-12-04
     */
    @MutationMapping
    public Book createBook(@Argument BookInput input) {
        Book book = input.toEntity();
        book.setCreatedDateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern(DATE_TIME_FORMAT)));
        Book saved = repo.save(book);
        LOGGER.info("GraphQL created book {}", saved.getId());
        return saved;
    }

    /**
     * Mutation: update a book.  The original createdDateTime is kept.
     *
     * @param id    the book id
     * @param input the new values
     * @return the saved book
     * @author KP
     * @since 2026-12-04
     */
    @MutationMapping
    public Book updateBook(@Argument Integer id, @Argument BookInput input) {
        Book book = input.toEntity();
        book.setId(id);

        //Carry the created stamp over from the existing row, if there is one
        repo.findById(id).ifPresent(existing -> book.setCreatedDateTime(existing.getCreatedDateTime()));
        if (book.getCreatedDateTime() == null) {
            book.setCreatedDateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern(DATE_TIME_FORMAT)));
        }
        return repo.save(book);
    }

    /**
     * Mutation: delete a book.
     *
     * @param id the book id
     * @return true when a row was deleted, false when the id did not exist
     * @author KP
     * @since 2026-12-04
     */
    @MutationMapping
    public Boolean deleteBook(@Argument Integer id) {
        if (!repo.existsById(id)) {
            return false;
        }
        repo.deleteById(id);
        LOGGER.info("GraphQL deleted book {}", id);
        return true;
    }
}
