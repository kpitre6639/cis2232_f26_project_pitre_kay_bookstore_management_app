package ca.hccis.bookstore.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * One book as returned by the Open Library search API - Assignment 4.
 *
 * Holds the attributes pulled out of one element of the "docs" array in the
 * JSON response. Several of them are arrays in the JSON (authors, publishers,
 * ISBNs, subjects, languages), so they are lists here. Not a database entity -
 * nothing from a lookup is stored until the user chooses to add it.
 *
 * @author KP
 * @since 2026-12-06
 */
public class BookLookupResult {

    private String key;
    private String title;
    private List<String> authors = new ArrayList<>();
    private Integer firstPublishYear;
    private List<String> publishers = new ArrayList<>();
    private List<String> isbns = new ArrayList<>();
    private List<String> subjects = new ArrayList<>();
    private List<String> languages = new ArrayList<>();
    private Integer editionCount;
    private Integer pagesMedian;
    private Integer coverId;

    /**
     * Authors as one display string.
     *
     * @return the authors joined with commas, or empty when none were returned
     * @author KP
     * @since 2026-12-06
     */
    public String getAuthorsDisplay() {
        return String.join(", ", authors);
    }

    /**
     * First author only - what the Add Book form needs for its author field.
     *
     * @return the first author, or empty when none were returned
     * @author KP
     * @since 2026-12-06
     */
    public String getFirstAuthor() {
        return authors.isEmpty() ? "" : authors.get(0);
    }

    /**
     * First ISBN only, for display.
     *
     * @return the first ISBN, or empty when none were returned
     * @author KP
     * @since 2026-12-06
     */
    public String getFirstIsbn() {
        return isbns.isEmpty() ? "" : isbns.get(0);
    }

    /**
     * Address of a medium cover image, built from the cover id.
     *
     * @return the cover URL, or null when Open Library has no cover
     * @author KP
     * @since 2026-12-06
     */
    public String getCoverUrl() {
        return coverId == null ? null : "https://covers.openlibrary.org/b/id/" + coverId + "-M.jpg";
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<String> getAuthors() {
        return authors;
    }

    public void setAuthors(List<String> authors) {
        this.authors = authors;
    }

    public Integer getFirstPublishYear() {
        return firstPublishYear;
    }

    public void setFirstPublishYear(Integer firstPublishYear) {
        this.firstPublishYear = firstPublishYear;
    }

    public List<String> getPublishers() {
        return publishers;
    }

    public void setPublishers(List<String> publishers) {
        this.publishers = publishers;
    }

    public List<String> getIsbns() {
        return isbns;
    }

    public void setIsbns(List<String> isbns) {
        this.isbns = isbns;
    }

    public List<String> getSubjects() {
        return subjects;
    }

    public void setSubjects(List<String> subjects) {
        this.subjects = subjects;
    }

    public List<String> getLanguages() {
        return languages;
    }

    public void setLanguages(List<String> languages) {
        this.languages = languages;
    }

    public Integer getEditionCount() {
        return editionCount;
    }

    public void setEditionCount(Integer editionCount) {
        this.editionCount = editionCount;
    }

    public Integer getPagesMedian() {
        return pagesMedian;
    }

    public void setPagesMedian(Integer pagesMedian) {
        this.pagesMedian = pagesMedian;
    }

    public Integer getCoverId() {
        return coverId;
    }

    public void setCoverId(Integer coverId) {
        this.coverId = coverId;
    }

    @Override
    public String toString() {
        return "BookLookupResult{" +
                "title='" + title + '\'' +
                ", authors=" + authors +
                ", firstPublishYear=" + firstPublishYear +
                ", publishers=" + publishers.size() +
                ", isbns=" + isbns.size() +
                ", subjects=" + subjects.size() +
                ", editionCount=" + editionCount +
                ", pagesMedian=" + pagesMedian +
                '}';
    }
}
