package ca.hccis.bookstore.controllers;

import ca.hccis.bookstore.bo.BookLookupBO;
import ca.hccis.bookstore.entity.BookLookup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller for the Book Lookup page - Assignment 4.
 *
 * Reached from Book Lookup on the main menu. The user types a title, author
 * or ISBN; the page calls the Open Library search API through BookLookupBO
 * and shows what came back, with an Add to Inventory link on each result
 * that pre-fills the Add Book form.
 *
 * Follows the class example ExternalApiController: a GET to show the form,
 * a POST to /submit that calls the API and returns the same view.
 *
 * @author KP
 * @since 2026-12-06
 */
@Controller
@RequestMapping("/booklookup")
public class BookLookupController {

    private static final Logger LOGGER = LoggerFactory.getLogger(BookLookupController.class);
    private static final String VIEW = "booklookup/lookup";
    private static final String ATTR_LOOKUP = "bookLookup";

    /**
     * Show the empty lookup form.
     *
     * @param model the model for the view
     * @return the lookup view
     * @author KP
     * @since 2026-12-06
     */
    @RequestMapping("")
    public String home(Model model) {
        model.addAttribute(ATTR_LOOKUP, new BookLookup());
        return VIEW;
    }

    /**
     * Call the API with the text entered and show the results.
     *
     * @param model      the model for the view
     * @param bookLookup the form values (searchText)
     * @return the lookup view with results or an error message
     * @author KP
     * @since 2026-12-06
     */
    @RequestMapping("/submit")
    public String submit(Model model, @ModelAttribute(ATTR_LOOKUP) BookLookup bookLookup) {

        LOGGER.info("Book lookup requested for '{}'", bookLookup.getSearchText());

        //The BO does the call and the parsing; the controller only routes
        BookLookupBO.search(bookLookup);

        model.addAttribute(ATTR_LOOKUP, bookLookup);
        return VIEW;
    }
}
