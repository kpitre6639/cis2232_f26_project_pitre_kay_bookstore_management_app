package ca.hccis.bookstore.bo;

import ca.hccis.bookstore.jpa.entity.Book;

import java.time.LocalDate;
import java.time.Year;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

/**
 * Business validation for a Book record - Sprint 5.
 *
 * These are rules Spring Validation cannot express with annotations because
 * they compare one attribute with another or with today's date. They run in
 * BookController.submit after the annotation constraints, and in the REST
 * service before a save, so the form and the API enforce the same rules.
 *
 * Follows the class example SquashMatchValidationBO: a static validate that
 * returns a list of plain-language messages, empty when the record is fine.
 *
 * @author KP
 * @since 2026-12-13
 */
public class BookValidationBO {

    /** Messages are plain text, matching the class example. */
    public static final String MESSAGE_YEAR_FUTURE = "Year released cannot be in the future.";
    public static final String MESSAGE_SOLD_BEFORE_RELEASE = "Date sold cannot be before the year the title was released.";
    public static final String MESSAGE_SOLD_FUTURE = "Date sold cannot be in the future.";

    /**
     * Check the business rules for a book.
     *
     * The attributes are assumed to have passed Spring Validation first, so
     * the year is four digits and date sold, when present, is yyyy-MM-dd.
     * Anything that still fails to parse is left to those constraints and
     * skipped here rather than reported twice.
     *
     * @param book the record to check
     * @return one message per broken rule, empty when none are broken
     * @author KP
     * @since 2026-12-13
     */
    public static ArrayList<String> validate(Book book) {
        return validate(book, LocalDate.now());
    }

    /**
     * Check the business rules against a given "today".
     *
     * Separated from the one-argument version so the unit tests can pin the
     * date instead of depending on when they are run.
     *
     * @param book  the record to check
     * @param today the date to treat as today
     * @return one message per broken rule, empty when none are broken
     * @author KP
     * @since 2026-12-13
     */
    public static ArrayList<String> validate(Book book, LocalDate today) {
        ArrayList<String> errors = new ArrayList<>();

        if (book == null) {
            return errors;
        }

        Integer yearReleased = parseYear(book.getDateReleased());
        LocalDate dateSold = parseDate(book.getDateSold());

        //Rule 1 - a title cannot have been released after today
        if (yearReleased != null && yearReleased > today.getYear()) {
            errors.add(MESSAGE_YEAR_FUTURE);
        }

        //Rule 2 - a sale cannot predate the title's release
        if (yearReleased != null && dateSold != null && dateSold.getYear() < yearReleased) {
            errors.add(MESSAGE_SOLD_BEFORE_RELEASE);
        }

        //Rule 3 - a sale cannot be recorded for a day that has not happened
        if (dateSold != null && dateSold.isAfter(today)) {
            errors.add(MESSAGE_SOLD_FUTURE);
        }

        return errors;
    }

    /**
     * Read the four-digit year held as a String on the entity.
     *
     * @param dateReleased the year as typed
     * @return the year, or null when it is blank or not a whole number
     * @author KP
     * @since 2026-12-13
     */
    private static Integer parseYear(String dateReleased) {
        if (dateReleased == null || dateReleased.isBlank()) {
            return null;
        }
        try {
            return Year.parse(dateReleased.trim()).getValue();
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * Read the yyyy-MM-dd date held as a String on the entity.
     *
     * @param dateSold the date as typed
     * @return the date, or null when it is blank or not a valid date
     * @author KP
     * @since 2026-12-13
     */
    private static LocalDate parseDate(String dateSold) {
        if (dateSold == null || dateSold.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(dateSold.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
