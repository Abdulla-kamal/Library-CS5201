package library.service;

import library.exception.*;
import library.model.Book;
import library.repository.BookRepository;
import library.util.FileLogger;
import library.util.StringUtil;
import library.util.Validator;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Business logic for books. Sits between the UI and the repository.
 *
 * Streams requirement demonstrated here:
 *   - filter()  to search / restrict results
 *   - sorted()  to order by title or available copies
 *   - map()     to transform entities for display
 *   - collect() to gather results into lists / strings
 */
public class BookService {

    private final BookRepository repo = new BookRepository();

    /** Return every book, sorted alphabetically by title. */
    public List<Book> listAll() {
        return repo.findAll().stream()
                .sorted((a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()))
                .collect(Collectors.toList());
    }

    /** Free-text search: checks title, author, isbn, category (delegated to SQL LIKE). */
    public List<Book> search(String query) {
        FileLogger.log("Book search: " + query);
        return repo.search(query);
    }

    /**
     * Stream-based in-memory filter: return only books that have at least one
     * available copy, sorted by title. This filter runs on the Java side and
     * demonstrates Stream API usage (filter + sorted + collect).
     */
    public List<Book> listAvailable() {
        return repo.findAll().stream()
                .filter(Book::isAvailable)
                .sorted((a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()))
                .collect(Collectors.toList());
    }

    /**
     * Stream-based category grouping: returns a formatted string listing each
     * category and the count of books in it. Uses collect(Collectors.groupingBy).
     */
    public String getCategorySummary() {
        return repo.findAll().stream()
                .collect(Collectors.groupingBy(Book::getCategory, Collectors.counting()))
                .entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .map(e -> "  %s: %d book(s)".formatted(e.getKey(), e.getValue()))
                .collect(Collectors.joining("\n"));
    }

    /** Find a single book by id; throws if missing. */
    public Book getById(int id) {
        return repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Book not found with id " + id));
    }

    /**
     * Add a new book after validating all fields.
     * Demonstrates: ValidationException, StringUtil.toTitleCase (Advanced String).
     */
    public int addBook(String isbn, String title, String author,
                       String category, int totalCopies) {
        String cleanIsbn = isbn == null ? "" : isbn.trim();
        String cleanTitle = title == null ? "" : title.trim();
        String cleanAuthor = author == null ? "" : author.trim();
        String cleanCategory = category == null ? "" : category.trim();

        // Validation (Regex)
        Validator.requireIsbn(cleanIsbn);
        Validator.requireNonBlank(cleanTitle, "Title");
        Validator.requireNonBlank(cleanAuthor, "Author");
        Validator.requireNonBlank(cleanCategory, "Category");
        Validator.requirePositive(totalCopies, "Total copies");

        // Advanced String: normalise title and author to title case
        String normalisedTitle  = StringUtil.toTitleCase(cleanTitle);
        String normalisedAuthor = StringUtil.toTitleCase(cleanAuthor);

        Book book = new Book(0, cleanIsbn, normalisedTitle, normalisedAuthor,
                             StringUtil.toTitleCase(cleanCategory), totalCopies, totalCopies);
        Integer id = repo.save(book);
        if (id == null) throw new DatabaseException("Insert returned no id");
        FileLogger.log("Book added: " + normalisedTitle + " (" + isbn + ")");
        return id;
    }

    /** Update an existing book. */
    public void updateBook(int id, String isbn, String title, String author,
                           String category, int totalCopies, int available) {
        String cleanIsbn = isbn == null ? "" : isbn.trim();
        String cleanTitle = title == null ? "" : title.trim();
        String cleanAuthor = author == null ? "" : author.trim();
        String cleanCategory = category == null ? "" : category.trim();

        Validator.requireIsbn(cleanIsbn);
        Validator.requireNonBlank(cleanTitle, "Title");
        Validator.requireNonBlank(cleanAuthor, "Author");
        Validator.requireNonBlank(cleanCategory, "Category");
        Validator.requirePositive(totalCopies, "Total copies");
        Validator.requireNonNegative(available, "Available copies");
        Validator.requireAtMost(available, totalCopies, "Available copies", "total copies");

        Book book = new Book(id, cleanIsbn, StringUtil.toTitleCase(cleanTitle),
                             StringUtil.toTitleCase(cleanAuthor), StringUtil.toTitleCase(cleanCategory),
                             totalCopies, available);
        if (!repo.update(book))
            throw new NotFoundException("Book not found with id " + id);
        FileLogger.log("Book updated: id=" + id);
    }

    /** Delete a book by id. */
    public void deleteBook(int id) {
        if (!repo.deleteById(id))
            throw new NotFoundException("Book not found with id " + id);
        FileLogger.log("Book deleted: id=" + id);
    }

    /** Export all books as CSV rows (Sequential DB + Advanced String). */
    public List<String[]> exportCsvRows() {
        return repo.findAll().stream()
                .map(b -> new String[]{
                        String.valueOf(b.getId()),
                        b.getIsbn(),
                        b.getTitle(),
                        b.getAuthor(),
                        b.getCategory(),
                        String.valueOf(b.getTotalCopies()),
                        String.valueOf(b.getAvailable())
                })
                .collect(Collectors.toList());
    }
}
