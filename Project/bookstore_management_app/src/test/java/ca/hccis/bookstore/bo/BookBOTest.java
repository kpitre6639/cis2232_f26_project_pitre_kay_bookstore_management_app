package ca.hccis.bookstore.bo;

import ca.hccis.bookstore.jpa.entity.Book;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for the BookBO calculation - Sprint 4.
 *
 * Two tests on the calculation the project requires: the vintage premium on
 * the cost of a sale.  The full boundary set lives in Assignment 2; these two
 * cover the premium path and the no-premium path through the project copy.
 *
 * @author KP
 * @since 2026-12-04
 */
class BookBOTest {

    private static final double DELTA = 0.001;

    /**
     * A title released before 1950 carries the 50% premium:
     * 2 copies x $10.00 x 1.50 = $30.00.
     *
     * @author KP
     * @since 2026-12-04
     */
    @Test
    @DisplayName("calculate - pre-1950 release carries the 50% premium")
    void calculate_pre1950_appliesHighPremium() {
        Book book = new Book();
        book.setPrice(new BigDecimal("10.00"));
        book.setDateReleased("1949");
        book.setAmountSold(2);

        assertEquals(30.00, BookBO.calculate(book), DELTA);
    }

    /**
     * A current title carries no premium: 3 copies x $12.99 = $38.97.
     *
     * @author KP
     * @since 2026-12-04
     */
    @Test
    @DisplayName("calculate - modern release has no premium")
    void calculate_modernRelease_noPremium() {
        Book book = new Book();
        book.setPrice(new BigDecimal("12.99"));
        book.setDateReleased("2020");
        book.setAmountSold(3);

        assertEquals(38.97, BookBO.calculate(book), DELTA);
    }
}
