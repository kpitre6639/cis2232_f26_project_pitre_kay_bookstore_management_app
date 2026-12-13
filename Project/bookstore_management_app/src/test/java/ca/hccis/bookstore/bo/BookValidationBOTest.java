package ca.hccis.bookstore.bo;

import ca.hccis.bookstore.jpa.entity.Book;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the Sprint 5 business rules in BookValidationBO.
 *
 * "Today" is pinned to 2026-12-13 so the tests do not change meaning as the
 * calendar moves on.
 *
 * @author KP
 * @since 2026-12-13
 */
class BookValidationBOTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 13);

    /**
     * A record that breaks none of the rules produces no messages.
     *
     * @author KP
     * @since 2026-12-13
     */
    @Test
    @DisplayName("validate - release in the past and sale after release passes")
    void validate_validRecord_noMessages() {
        Book book = new Book();
        book.setDateReleased("1965");
        book.setDateSold("2026-09-23");

        ArrayList<String> errors = BookValidationBO.validate(book, TODAY);

        assertTrue(errors.isEmpty(), "expected no business rule messages but got " + errors);
    }

    /**
     * A future release year, a sale before the release, and a future sale
     * date each produce their own message.
     *
     * @author KP
     * @since 2026-12-13
     */
    @Test
    @DisplayName("validate - future year, sale before release and future sale each reported")
    void validate_brokenRules_eachReported() {
        Book book = new Book();
        book.setDateReleased("2030");       //after today
        book.setDateSold("2027-01-15");     //before the release year and after today

        ArrayList<String> errors = BookValidationBO.validate(book, TODAY);

        assertEquals(3, errors.size(), "three rules should fail: " + errors);
        assertTrue(errors.contains(BookValidationBO.MESSAGE_YEAR_FUTURE));
        assertTrue(errors.contains(BookValidationBO.MESSAGE_SOLD_BEFORE_RELEASE));
        assertTrue(errors.contains(BookValidationBO.MESSAGE_SOLD_FUTURE));
    }
}
