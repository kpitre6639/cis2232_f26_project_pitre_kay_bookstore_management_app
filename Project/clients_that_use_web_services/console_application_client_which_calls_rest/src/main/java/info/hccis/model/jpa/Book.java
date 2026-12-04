package info.hccis.model.jpa;

import info.hccis.student.util.CisUtility;

/**
 * Client-side copy of the Book entity.
 *
 * Plain object with the same attribute names as the server entity so Gson
 * can convert the JSON in both directions.  No JPA annotations - the client
 * never touches the database.  price is a double here; the server returns
 * its BigDecimal as a plain number in the JSON.
 *
 * @author KP
 * @since 2026-12-04
 */
public class Book {

    private Integer id;
    private String createdDateTime;
    private String bookName;
    private String author;
    private String genre;
    private double price;
    private String dateReleased;
    private Integer amountSold;
    private Integer inventoryAmount;
    private String dateSold;

    /**
     * Ask the user for the values of a book.  The id and createdDateTime are
     * left alone - the server owns those.
     *
     * @author KP
     * @since 2026-12-04
     */
    public void getInformation() {
        bookName = CisUtility.getInputString("Title");
        author = CisUtility.getInputString("Author");
        genre = CisUtility.getInputString("Genre");
        price = CisUtility.getInputDouble("Price");
        dateReleased = CisUtility.getInputString("Year released (yyyy)");
        amountSold = CisUtility.getInputInt("Copies sold");
        inventoryAmount = CisUtility.getInputInt("Inventory");
        dateSold = CisUtility.getInputString("Date sold (yyyy-MM-dd, blank for none)");
    }

    /**
     * Show the book on the console.
     *
     * @author KP
     * @since 2026-12-04
     */
    public void display() {
        CisUtility.display(toString());
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCreatedDateTime() {
        return createdDateTime;
    }

    public void setCreatedDateTime(String createdDateTime) {
        this.createdDateTime = createdDateTime;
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

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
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

    @Override
    public String toString() {
        return "Book{" +
                "id=" + id +
                ", bookName='" + bookName + '\'' +
                ", author='" + author + '\'' +
                ", genre='" + genre + '\'' +
                ", price=" + price +
                ", dateReleased='" + dateReleased + '\'' +
                ", amountSold=" + amountSold +
                ", inventoryAmount=" + inventoryAmount +
                ", dateSold='" + dateSold + '\'' +
                ", createdDateTime='" + createdDateTime + '\'' +
                '}';
    }
}
