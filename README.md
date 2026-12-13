# Book Store Management App

CIS-2232 Advanced Object Oriented Programming · Fall 2026 · Holland College

Base colour: **Burgundy** (`#800020`)

---

## Development team

| Role | Name | Responsibility |
|---|---|---|
| BA / Business Client | Joseph L | Defines the topic, the fields captured, and the report requirements. Approves and tests the finished application. |
| Developer | Kay Pitre | Builds the application. Owns this repository and all code commits. |
| Project Manager / QA | Jose Villanueva | Tracks milestones, verifies setup and basic functionality, reports when progress stalls. |

---

## Project topic and data design (Sprint 1)

### Description

A web application for a small independent bookstore dealing in both new and vintage titles. It records what the store has sold and answers questions for two kinds of user.

**A customer** browsing the store searches by genre or author, sees which titles are selling well, and checks what a given number of copies would cost. Older titles carry a premium, so what a customer pays depends partly on when the book was first released.

**The store owner** looks at which titles sold best on a given day, month or year, and at what income those sales produced, to judge how the store is performing and what to reorder.

Both views read the same single table.

---

### What a record represents

**One record is the sales of one title on one date.**

The same title appears more than once if it sold on more than one date. A record holds the title's details, the copies that sold on that date, the price they sold at, and the inventory remaining afterwards.

This is what makes the reporting possible — because each record is tied to a single date, records can be grouped by day, month or year to answer which title sold best in a period and what income the store earned.

Two consequences:

- **The application records sales; it does not process them.** There is no till. Sales are entered as records after the fact, and working out what a customer owes is a *quote* — calculated and displayed, never stored.
- **A title's current inventory is the `inventoryAmount` on its most recent record.** Earlier records hold inventory as it stood at the time, which gives a stock history for free.

---

### Fields captured

One database table, `Book`, holding the fields specified by the BA.

| Field | Type | Description |
|---|---|---|
| `id` | int | Primary key. Auto-incremented row identifier |
| `createdDateTime` | varchar(20) | When the row was saved (`yyyy-MM-dd hh:mm:ss`) |
| `bookName` | varchar(100) | Name of the book. Repeats across records for the same title |
| `author` | varchar(50) | Author of the book |
| `genre` | varchar(30) | Comedy, horror, romance, etc. |
| `price` | decimal(7,2) | Price of one copy at the time of this sale |
| `dateReleased` | varchar(10) | Year the title was first released (`yyyy`). Drives the premium |
| `amountSold` | int | Copies of this title sold on this date |
| `inventoryAmount` | int | Copies remaining in inventory after this sale |
| `dateSold` | varchar(10) | Date these copies sold (`yyyy-MM-dd`) |

---

### Calculations

Specified by the BA.

#### Cost

Implemented and unit tested in Assignment 2. Not part of Assignment 1.

```
cost = quantity × price × vintage multiplier
```

| `dateReleased` | Multiplier |
|---|---|
| Before 1950 | 1.50 — a 50% premium |
| 1970 through 1989 | 1.20 — a 20% premium |
| All other years | 1.00 — no premium |

Used two ways from the same logic:

- **Against a record**, where quantity is the record's `amountSold`, giving the income those sales produced
- **Against a customer's request**, where quantity is the number of copies they want, giving a price quote

Applying the premium to the unit price or to the line total gives the same result.

> **Open with the BA:** the original topic document gave two different answers for the 50% band — pre-1970 in the description, before the 1950s in the calculation section. **Pre-1950** is used here, pending confirmation. The boundary years are constants in `BookBO` so the change is a single line if the answer differs.

#### Income reports

Built later in the project, as reports over many records.

| Report | Rule |
|---|---|
| Average income per day | Total sales for the year ÷ 365 |
| Average income per month | Total sales for the year ÷ 12 |
| Average income per year | Total of all years ÷ number of distinct years on record |

Total sales for a year is the sum of `amountSold × price × multiplier` across every record whose `dateSold` falls in that year.

---

## Income report (Sprint 2)

Choose a year from a drop-down of the years that have sales on record, and optionally a genre. The report returns every sales record for that year (and genre, if chosen) and shows, for the period: total income, average income per day (total ÷ 365), average income per month (total ÷ 12), and the average income per year across all years on record (sum of all years ÷ number of distinct years). Income for a record is `amountSold × price × vintage multiplier`, the same calculation as the customer cost quote.

The results page shows the four figures, a table of the records that produced them (date sold, title, genre, copies, unit price, income), and a bar chart of income by month for the chosen year. The same results are written to a file in `c:\cis2232\` named `IncomeReport` followed by the date and time, one record per line, with the four summary figures at the end.

---

## Book maintenance (Sprint 3)

Full create, read, update and delete on the `Book` table using **Spring Data JPA** and **Spring Validation**, under **Books** in the navigation.

| URL | Does |
|---|---|
| `/book` | Lists every record with Edit and Delete beside each row |
| `/book/add` | Empty form to add a record |
| `/book/edit/{id}` | The same form loaded with an existing record |
| `/book/submit` | Handles both add and edit; validates before saving |
| `/book/delete/{id}` | Deletes the record and returns to the list |

| Class | Purpose |
|---|---|
| `ca.hccis.bookstore.repositories.BookRepository` | `extends CrudRepository<Book, Integer>` - no body, Spring generates it |
| `ca.hccis.bookstore.controllers.BookController` | Repository injected by constructor; one form serves add and edit |
| `ca.hccis.bookstore.jpa.entity.Book` | Validation constraints with the messages the user sees |

**Validation** runs on add and edit through `@Valid` on the submit mapping. Title, author, genre and year released are required; year released must be four digits; price, copies sold and inventory cannot be negative; date sold, when given, must be `yyyy-MM-dd`. A failed submit returns the form with the message beside each field and saves nothing.

---

## Web service API (Sprint 4)

A REST API exposes the `Book` data as JSON, following the class example's path standard `/api/{Service}/v1/{resource}`. Swagger documents it, GraphQL offers the same data by query, and one copy of the get-all is secured with OAuth (Google JWT).

| Method | URL | Response codes |
|---|---|---|
| GET | `/api/BookService/v1/books` | 200 list, 204 when empty |
| GET | `/api/BookService/v1/books/{id}` | 200 book, 404 unknown id |
| POST | `/api/BookService/v1/books` | 201 created (Location header), **400 with field messages when values are invalid** |
| PUT | `/api/BookService/v1/books/{id}` | 200 updated, 400 invalid, 404 unknown id |
| DELETE | `/api/BookService/v1/books/{id}` | 204 deleted, 404 unknown id |
| GET | `/apisecure/BookService/v1/books` | 200 list with a valid Google JWT in `Authorization: Bearer`, **401 without one**, 403 if the email is not allowed |

A post with bad values answers `400` and a body naming each field, for example `{"bookName":"Title is required.","price":"Price cannot be negative."}`. The service defaults `createdDateTime` for the caller and ignores any `id` on a post.

| Class | Purpose |
|---|---|
| `ca.hccis.bookstore.rest.BookService` | The REST service; validates with the entity constraints and returns standard codes |
| `ca.hccis.bookstore.rest.BookServiceSecure` | Get-all under `/apisecure`, locked by `SecurityConfig` and `SecurityHelper` (JWT + email check) |
| `ca.hccis.bookstore.graphql.BookGraphQLController` | GraphQL queries `books`, `bookById`, `findByTitleOrAuthor`; mutations `createBook`, `updateBook`, `deleteBook` |
| `ca.hccis.bookstore.graphql.BookInput` | GraphQL input type, mirrors `resources/graphql/book.graphqls` |

**Swagger** - `http://localhost:8080/swagger-ui/index.html` (spec at `/v3/api-docs`). The Authorize button takes a Google JWT for the secured service.

**GraphiQL** - `http://localhost:8080/graphiql?path=/graphql`. Try `{ books { id bookName author price } }`.

**Client** - `Project/clients_that_use_web_services/console_application_client_which_calls_rest` is a console application that calls the service: view (GET), add (POST), update (PUT), delete (DELETE). Run the web application first. An add with bad values prints the 400 and the field messages from the service.

**Unit tests** - four added in this sprint (six in total after Sprint 5) in `src/test/java`: `rest.BookServiceTest` (valid post returns 201 with id and a stamped `createdDateTime`; invalid post returns 400 with field messages and saves nothing - repository mocked with Mockito, real validator) and `bo.BookBOTest` (the vintage premium calculation, pre-1950 and modern). Run with `mvn test`.

**OAuth** - `SecurityConfig` makes everything under `/apisecure/**` require a JWT verified against Google's JWKS; `SecurityHelper` then checks the `email` claim. Postman: get a Google ID token, send it as `Authorization: Bearer <token>` to `/apisecure/BookService/v1/books`. No token gives 401.

---

## Book Lookup - external API (Assignment 4)

**Book Lookup** on the main menu calls the [Open Library search API](https://openlibrary.org/dev/docs/api/search) (free, no key) and shows what it knows about a title, author or ISBN. Approved by the instructor Dec 2026.

| URL | Does |
|---|---|
| `/booklookup` | The search form |
| `/booklookup/submit` | Calls `https://openlibrary.org/search.json?q=…&limit=10&fields=…` and shows the results |
| `/book/add?bookName=…&author=…&dateReleased=…` | **Add to inventory** on a result opens the existing Add Book form pre-filled with the title, first author and first publish year; the user adds genre, price and counts and saves as usual |

| Class | Purpose |
|---|---|
| `ca.hccis.bookstore.controllers.BookLookupController` | GET shows the form, POST `/submit` calls the BO and returns the same view (class example pattern) |
| `ca.hccis.bookstore.bo.BookLookupBO` | Builds the URL (search text URL-encoded with `URLEncoder` + `StandardCharsets.UTF_8`), calls `CisUtilityNetwork.connectToApi`, parses the JSON |
| `ca.hccis.bookstore.entity.BookLookup` | Input (`searchText`) and output (`numFound`, `results`, `errorKey`) on one object |
| `ca.hccis.bookstore.entity.BookLookupResult` | One book: title, authors, first publish year, publishers, ISBNs, subjects, languages, edition count, median pages, cover id |
| `ca.hccis.bookstore.util.CisUtilityNetwork` | Class utility; modified to send a `User-Agent` (Open Library requires one) and to read from the opened connection |

**The JSON is nested.** The response is an object with `numFound` and a `docs` array; each doc mixes plain values (`title`, `first_publish_year`, `edition_count`, `number_of_pages_median`, `cover_i`) with arrays (`author_name`, `publisher`, `isbn`, `subject`, `language`). `BookLookupBO.parseResults` walks the array with `org.json`, reads every field with `opt*` because Open Library omits a field it has no value for, and caps the long arrays (some titles carry hundreds of ISBNs). Every attribute is displayed on the page: cover image (built from `cover_i`), title with a link to the Open Library page, authors, year, publishers, ISBN, editions, pages, languages, subjects.

Errors are message keys resolved on the page (EN/FR): empty search, no response from the API, no results.

---

## Project finalization (Sprint 5)

Work Item 8. Everything reviewed end to end on Dec 13; the pieces below are the Sprint 5 additions.

**Business validation** - rules Spring Validation cannot express, in `ca.hccis.bookstore.bo.BookValidationBO` (class example pattern: a static `validate` returning a list of messages):

| Rule | Message |
|---|---|
| Year released cannot be later than this year | Year released cannot be in the future. |
| A sale cannot predate the title's release | Date sold cannot be before the year the title was released. |
| A sale cannot be dated after today | Date sold cannot be in the future. |

The rules run in `BookController.submit` alongside the annotation constraints and show as a list above the form; they also run in the REST `POST` and `PUT`, which answer `400` with `businessRule1..n` in the body, so the API refuses what the form refuses.

**Search by a field other than id** - delivered in Sprint 3: `BookRepository.findByBookNameContainingIgnoreCaseOrAuthorContainingIgnoreCase` behind the search box on the list page.

**Unit tests** - six in total: `rest.BookServiceTest` (2, API), `bo.BookBOTest` (2, the premium calculation), `bo.BookValidationBOTest` (2, the business rules with a pinned "today"). `mvn test`.

**Formatting** - list page: striped table, currency-formatted price, right-aligned numbers, Edit/Delete per row, search with Clear. Add/edit form: labelled fields, field-level validation messages, business-rule list.

**Commenting standards** - `BookController` (the main business controller) carries a class Javadoc, a Javadoc on every method with `@param`, `@return`, `@author`, `@since`, `@modifiedby` where changed, and inline comments on each logical block, per the CIS Programming Standards.

**Old code removed** - the pirate translator starter example (`PirateController`, `Translate`, `pirate/translate.html` and its menu link) was never part of the bookstore scope and is gone. The About page now lists the project team instead of the starter's placeholder rows.

### Video demonstration ###
[Click here to view the project demonstration](https://hollandcollege-my.sharepoint.com/:v:/r/personal/kpitre6639_hollandcollege_com/_layouts/15/stream.aspx?id=%2Fpersonal%2Fkpitre6639_hollandcollege_com%2FDocuments%2FHolland%20College%20Courses%2FYear%202%2FCIS2232%20Java%2Fcis2232_s5_demo_pitre_kay.mp4&nav=eyJyZWZlcnJhbEluZm8iOnsicmVmZXJyYWxBcHAiOiJPbmVEcml2ZUZvckJ1c2luZXNzIiwicmVmZXJyYWxBcHBQbGF0Zm9ybSI6IldlYiIsInJlZmVycmFsTW9kZSI6InZpZXciLCJyZWZlcnJhbFZpZXciOiJNeUZpbGVzTGlua0NvcHkifX0&share=cQrvU6F7FgdCTYetA22VE5DVEgUD_0FjRFq36ztKG8zSpujFaA) (OneDrive, People in Holland College; ~11 minutes, narrated)

---

## Repository structure

```
Assignments/
  cis2232_a1_pitre_kay/          Assignment 1 - file I/O console application
  cis2232_a2_pitre_kay/          Assignment 2 - unit testing, TDD
  cis2232_a3_pitre_kay/          Assignment 3 - two threads, console and JOptionPane
Project/
  Documentation/                 Project topic document from the BA
  bookstore_management_app/      Spring Boot MVC web application + REST / GraphQL API + Book Lookup (A4)
  clients_that_use_web_services/ Console client that calls the REST API (Sprint 4)
```

---

## Assignment 1 — file I/O console application

Console application that adds and views books, storing them as JSON.

- Menu: `A) Add`, `V) View`, `X) eXit`
- Data file: `c:\cis2232\data_pitre_kay.json`
- The `c:\cis2232` folder is created by the program if it does not exist
- One JSON object per line, so entries survive a restart

Run `ca.hccis.bookstore.Controller`.

---

## Assignment 2 — unit testing, test driven development

The cost calculation, built test-first and unit tested. No user interface — the assignment exercises the method through tests only.

| Class | Purpose |
|---|---|
| `ca.hccis.bookstore.entity.Book` | The entity. Fields only, no I/O |
| `ca.hccis.bookstore.bo.BookBO` | `calculate(Book)` and `calculate(Book, int)`, plus `getVintageMultiplier(String)` |
| `ca.hccis.bookstore.bo.BookBOTest` | 11 tests |

The calculation sits in a business object rather than on the entity because entity classes are generated from the database later in the project, which would discard a custom method.

**Three tests were written by hand following a test driven development approach** — each written and run against the `NO_COST` sentinel before any logic existed, then just enough logic added to pass, then all tests re-run after refactoring. Each of those three carries a Javadoc note saying so.

**Eight further tests were AI generated** from this README and the entity class, then reviewed and run. They cover the band boundaries at 1950, 1970 and 1989, the quote overload, zero copies sold, an unreadable release year and a null record.

Run: `mvn test` from `Assignments/cis2232_a2_pitre_kay`, or run `BookBOTest` in the IDE.

---

## Web application

Spring Boot MVC with Thymeleaf, running on MySQL.

| Setting | Value |
|---|---|
| Application name | `bookstore_management_app` |
| Port | `8080` |
| Database | `cis2232_bookstore` |

### Running it

1. Start **Apache** and **MySQL** in XAMPP
2. Run `Project/bookstore_management_app/src/main/resources/db/mysql/createDatabase.sql`
   — it drops and rebuilds the database, so it is safe to re-run at any time
3. Start the application and open **http://localhost:8080**

---

## Technology

Java 25 · Spring Boot · Spring Data JPA · Spring Validation · Spring Web (REST) · springdoc OpenAPI (Swagger) · Spring for GraphQL · Spring Security OAuth2 resource server · JUnit 5 + Mockito · Thymeleaf · MySQL · Maven · JUnit Jupiter 6.1.3 · Gson (Assignment 1)
