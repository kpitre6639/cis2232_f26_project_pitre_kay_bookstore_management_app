package ca.hccis.bookstore.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Inputs and outputs of one Book Lookup - Assignment 4.
 *
 * Follows the class example (ExternalApiEntity: input and output on one
 * object). The input is the search text typed on the form; the outputs are
 * the total Open Library found, the results shown, and an error message
 * key when the call failed.
 *
 * @author KP
 * @since 2026-12-06
 */
public class BookLookup {

    private String searchText;
    private int numFound;
    private List<BookLookupResult> results = new ArrayList<>();
    private String errorKey;

    public String getSearchText() {
        return searchText;
    }

    public void setSearchText(String searchText) {
        this.searchText = searchText;
    }

    public int getNumFound() {
        return numFound;
    }

    public void setNumFound(int numFound) {
        this.numFound = numFound;
    }

    public List<BookLookupResult> getResults() {
        return results;
    }

    public void setResults(List<BookLookupResult> results) {
        this.results = results;
    }

    public String getErrorKey() {
        return errorKey;
    }

    public void setErrorKey(String errorKey) {
        this.errorKey = errorKey;
    }
}
