package ca.hccis.bookstore.graphql;

import ca.hccis.bookstore.jpa.entity.Book;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Input type for the GraphQL createBook / updateBook mutations.
 *
 * Mirrors the BookInput type in book.graphqls.  Kept separate from the JPA
 * entity so the schema can leave id and createdDateTime out - the server
 * owns those.  price arrives as a Double (GraphQL Float) and is converted to
 * the entity's BigDecimal in toEntity().
 *
 * @author KP
 * @since 2026-12-04
 */
public class BookInput {
    private String bookName;
    private String author;
    private String genre;
    private Double price;
    private String dateReleased;
    private Integer amountSold;
    private Integer inventoryAmount;
    private String dateSold;

    /**
     * Copy the input values onto a new Book entity.
     *
     * @return a Book with no id and no createdDateTime - the caller sets those
     * @author KP
     * @since 2026-12-04
     */
    public Book toEntity() {
        Book book = new Book();
        book.setBookName(bookName);
        book.setAuthor(author);
        book.setGenre(genre);
        //GraphQL Float -> BigDecimal, two decimals like the price column
        book.setPrice(price == null ? null : BigDecimal.valueOf(price).setScale(2, RoundingMode.HALF_UP));
        book.setDateReleased(dateReleased);
        book.setAmountSold(amountSold);
        book.setInventoryAmount(inventoryAmount);
        book.setDateSold(dateSold);
        return book;
    }

    public String getBookName() {
        return bookName;
    }

    public void setBookName(String bookName) {
        this.bookName = bookName;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getDateReleased() {
        return dateReleased;
    }

    public void setDateReleased(String dateReleased) {
        this.dateReleased = dateReleased;
    }

    public Integer getAmountSold() {
        return amountSold;
    }

    public void setAmountSold(Integer amountSold) {
        this.amountSold = amountSold;
    }

    public Integer getInventoryAmount() {
        return inventoryAmount;
    }

    public void setInventoryAmount(Integer inventoryAmount) {
        this.inventoryAmount = inventoryAmount;
    }

    public String getDateSold() {
        return dateSold;
    }

    public void setDateSold(String dateSold) {
        this.dateSold = dateSold;
    }
}
