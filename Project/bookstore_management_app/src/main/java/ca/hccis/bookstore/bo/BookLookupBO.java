package ca.hccis.bookstore.bo;

import ca.hccis.bookstore.entity.BookLookup;
import ca.hccis.bookstore.entity.BookLookupResult;
import ca.hccis.bookstore.util.CisUtilityNetwork;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Business logic for the Book Lookup - Assignment 4.
 *
 * Calls the Open Library search API (free, no key) and turns its JSON into
 * BookLookupResult objects. The response is nested: a top-level object with
 * numFound and a "docs" array, where each doc holds plain values
 * (title, first_publish_year, edition_count, number_of_pages_median, cover_i)
 * and arrays (author_name, publisher, isbn, subject, language).
 *
 * API reference: https://openlibrary.org/dev/docs/api/search
 *
 * @author KP
 * @since 2026-12-06
 */
public class BookLookupBO {

    private static final Logger LOGGER = LoggerFactory.getLogger(BookLookupBO.class);

    /** Base address of the search service. */
    public static final String API_URL = "https://openlibrary.org/search.json";

    /** How many results to ask for - enough to choose from, small enough to read. */
    public static final int RESULT_LIMIT = 10;

    /** Connection attempts before giving up - Open Library is busy on weekends. */
    public static final int MAX_ATTEMPTS = 3;

    /** Fields requested - keeps the response small and the parsing explicit. */
    private static final String FIELDS = "key,title,author_name,first_publish_year,publisher,isbn,subject,"
            + "language,edition_count,number_of_pages_median,cover_i";

    /** Message keys for the view. */
    public static final String ERROR_EMPTY_SEARCH = "error.message.lookup.empty";
    public static final String ERROR_NO_RESPONSE = "error.message.lookup.no.response";
    public static final String ERROR_NO_RESULTS = "error.message.lookup.no.results";

    /**
     * Search Open Library for the text entered and fill the lookup with what
     * came back.
     *
     * @param lookup the lookup with its searchText set; results, numFound and
     *               errorKey are set here
     * @return the same lookup, for chaining
     * @author KP
     * @since 2026-12-06
     */
    public static BookLookup search(BookLookup lookup) {

        //Nothing to search for - say so rather than calling the API with nothing
        if (lookup.getSearchText() == null || lookup.getSearchText().isBlank()) {
            lookup.setErrorKey(ERROR_EMPTY_SEARCH);
            return lookup;
        }

        String url = buildUrl(lookup.getSearchText());

        //Open Library drops new connections when it is busy and answers at
        //once on the next try; a few attempts turn most stalls into a result
        String json = null;
        for (int attempt = 1; attempt <= MAX_ATTEMPTS && json == null; attempt++) {
            if (attempt > 1) {
                LOGGER.warn("Book lookup: attempt {} of {}", attempt, MAX_ATTEMPTS);
            }
            json = CisUtilityNetwork.connectToApi(url);
        }

        //The utility returns null on any connection problem
        if (json == null) {
            LOGGER.error("Book lookup: no response from {}", API_URL);
            lookup.setErrorKey(ERROR_NO_RESPONSE);
            return lookup;
        }

        lookup.setNumFound(parseNumFound(json));
        lookup.setResults(parseResults(json));
        if (lookup.getResults().isEmpty()) {
            lookup.setErrorKey(ERROR_NO_RESULTS);
        }

        LOGGER.info("Book lookup for '{}' found {} (showing {})",
                lookup.getSearchText(), lookup.getNumFound(), lookup.getResults().size());
        return lookup;
    }

    /**
     * Build the request address. The search text is URL encoded so spaces
     * and punctuation survive the trip.
     *
     * @param searchText what the user typed
     * @return the full URL to call
     * @author KP
     * @since 2026-12-06
     */
    public static String buildUrl(String searchText) {
        //URLEncoder with a Charset is the non-deprecated form
        String encoded = URLEncoder.encode(searchText.trim(), StandardCharsets.UTF_8);
        return API_URL + "?q=" + encoded + "&limit=" + RESULT_LIMIT + "&fields=" + FIELDS;
    }

    /**
     * Total matches Open Library reports, which is usually more than returned.
     *
     * @param json the raw response
     * @return numFound, or 0 when absent
     * @author KP
     * @since 2026-12-06
     */
    public static int parseNumFound(String json) {
        JSONObject root = new JSONObject(json);
        return root.optInt("numFound", 0);
    }

    /**
     * Turn the "docs" array of the response into result objects.
     *
     * Every attribute is read with the opt* methods because Open Library
     * leaves a field out entirely when it has no value for that book.
     *
     * @param json the raw response
     * @return one result per doc, in the order returned
     * @author KP
     * @since 2026-12-06
     */
    public static List<BookLookupResult> parseResults(String json) {
        List<BookLookupResult> results = new ArrayList<>();

        JSONObject root = new JSONObject(json);
        JSONArray docs = root.optJSONArray("docs");
        if (docs == null) {
            return results;
        }

        //Walk the array - each element is one book (a "work" in Open Library terms)
        for (int i = 0; i < docs.length(); i++) {
            JSONObject doc = docs.getJSONObject(i);
            BookLookupResult result = new BookLookupResult();

            result.setKey(doc.optString("key", ""));
            result.setTitle(doc.optString("title", ""));
            result.setFirstPublishYear(doc.has("first_publish_year") ? doc.getInt("first_publish_year") : null);
            result.setEditionCount(doc.has("edition_count") ? doc.getInt("edition_count") : null);
            result.setPagesMedian(doc.has("number_of_pages_median") ? doc.getInt("number_of_pages_median") : null);
            result.setCoverId(doc.has("cover_i") ? doc.getInt("cover_i") : null);

            //The array attributes - each becomes a list of strings
            result.setAuthors(toList(doc.optJSONArray("author_name"), Integer.MAX_VALUE));
            result.setPublishers(toList(doc.optJSONArray("publisher"), 5));
            result.setIsbns(toList(doc.optJSONArray("isbn"), 5));
            result.setSubjects(toList(doc.optJSONArray("subject"), 8));
            result.setLanguages(toList(doc.optJSONArray("language"), 5));

            results.add(result);
        }
        return results;
    }

    /**
     * Copy a JSON array of strings into a list, keeping at most max entries.
     * Some books carry hundreds of ISBNs and subjects; the page needs a few.
     *
     * @param array the JSON array, or null when the field was absent
     * @param max   the most entries to keep
     * @return the strings, empty when the array was null
     * @author KP
     * @since 2026-12-06
     */
    private static List<String> toList(JSONArray array, int max) {
        List<String> list = new ArrayList<>();
        if (array == null) {
            return list;
        }
        for (int i = 0; i < array.length() && i < max; i++) {
            list.add(array.getString(i));
        }
        return list;
    }
}
