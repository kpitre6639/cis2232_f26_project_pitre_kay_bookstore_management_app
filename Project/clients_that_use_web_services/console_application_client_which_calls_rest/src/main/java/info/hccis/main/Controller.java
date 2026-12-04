package info.hccis.main;

import com.google.gson.Gson;
import info.hccis.model.jpa.Book;
import info.hccis.student.util.CisUtility;
import info.hccis.student.util.UtilityRest;
import org.json.JSONArray;

import java.util.HashMap;

/**
 * Console client that calls the Book REST service - Sprint 4.
 *
 * Run the bookstore web application first (port 8080), then run this.  Each
 * menu option maps to one service: view = GET all, add = POST, update = PUT,
 * delete = DELETE.  An add with bad values shows the 400 and the field
 * messages the service returned.
 *
 * @author KP
 * @since 2026-12-04
 */
public class Controller {

    final public static String MENU = "\nBookstore REST client\n"
            + "A) Add\n"
            + "U) Update\n"
            + "V) View all\n"
            + "D) Delete\n"
            + "X) eXit";
    private static final String URL_STRING = "http://localhost:8080/api/BookService/v1/books";

    /**
     * Show the menu until the user exits.  All input goes through CisUtility
     * so there is a single Scanner on System.in.
     *
     * @param args not used
     * @author KP
     * @since 2026-12-04
     */
    public static void main(String[] args) {
        boolean endProgram = false;
        do {
            String choice = CisUtility.getInputString(MENU);
            Book book;
            switch (choice.toUpperCase()) {
                case "A":
                    book = create();
                    System.out.println("Url=" + URL_STRING);
                    Book added = (Book) UtilityRest.addUsingRest(URL_STRING, book);
                    if (added != null) {
                        System.out.println("Added new book: " + added);
                    }
                    break;
                case "U":
                    book = update();
                    if (book != null) {
                        String url = URL_STRING + "/" + book.getId();
                        System.out.println("Url=" + url);
                        Book updated = UtilityRest.updateUsingRest(url, book);
                        if (updated != null) {
                            updated.display();
                        }
                    }
                    break;
                case "D":
                    int id = CisUtility.getInputInt("Enter id to delete");
                    UtilityRest.deleteUsingRest(URL_STRING, id);
                    break;
                case "V":
                    view(false);
                    break;
                case "X":
                    endProgram = true;
                    break;
                default:
                    System.out.println("INVALID OPTION");
            }
        } while (!endProgram);
    }

    /**
     * Build a book from user input.
     *
     * @return the book to send
     * @author KP
     * @since 2026-12-04
     */
    public static Book create() {
        Book book = new Book();
        book.getInformation();
        return book;
    }

    /**
     * Pick a book from the list and take new values for it.
     *
     * @return the book to send, or null when the id was not in the list
     * @author KP
     * @since 2026-12-04
     */
    public static Book update() {
        System.out.println("Here are the books");
        HashMap<Integer, Book> map = view(true);
        int idToUpdate = CisUtility.getInputInt("Which id?");

        Book book = map.get(idToUpdate);
        if (book == null) {
            System.out.println("No book with id " + idToUpdate);
            return null;
        }
        book.getInformation();
        return book;
    }

    /**
     * Call the get-all service and show what came back.
     *
     * @param condensed true for one line per book, false for the full toString
     * @return the books keyed by id, so update can find one
     * @author KP
     * @since 2026-12-04
     */
    public static HashMap<Integer, Book> view(boolean condensed) {
        String jsonReturned = UtilityRest.getJsonFromRest(URL_STRING);

        //**************************************************************
        //The service returns a json array; turn each element back into
        //a Book with Gson.
        //**************************************************************
        HashMap<Integer, Book> booksMap = new HashMap<>();
        if (jsonReturned != null && !jsonReturned.isEmpty()) {
            JSONArray jsonArray = new JSONArray(jsonReturned);
            System.out.println("Here are the rows");
            Gson gson = new Gson();
            for (int currentIndex = 0; currentIndex < jsonArray.length(); currentIndex++) {
                Book current = gson.fromJson(jsonArray.getJSONObject(currentIndex).toString(), Book.class);
                booksMap.put(current.getId(), current);
                if (condensed) {
                    System.out.println(current.getId() + " " + current.getBookName() + " by " + current.getAuthor());
                } else {
                    System.out.println(current);
                }
            }
        } else {
            System.out.println("No books returned");
        }
        return booksMap;
    }
}
