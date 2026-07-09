package library.model;

/**
 * A physical book title in the catalogue.
 * Pure data class — persistence is handled by the repository layer.
 */
public class Book {

    private int    id;
    private String isbn;
    private String title;
    private String author;
    private String category;
    private int    totalCopies;
    private int    available;     // decreases on borrow, increases on return

    public Book() { }

    public Book(int id, String isbn, String title, String author,
                String category, int totalCopies, int available) {
        this.id          = id;
        this.isbn        = isbn;
        this.title       = title;
        this.author      = author;
        this.category    = category;
        this.totalCopies = totalCopies;
        this.available   = available;
    }

    public int getId()               { return id; }
    public void setId(int id)        { this.id = id; }

    public String getIsbn()              { return isbn; }
    public void   setIsbn(String isbn)   { this.isbn = isbn; }

    public String getTitle()              { return title; }
    public void   setTitle(String title)  { this.title = title; }

    public String getAuthor()              { return author; }
    public void   setAuthor(String author) { this.author = author; }

    public String getCategory()                { return category; }
    public void   setCategory(String category) { this.category = category; }

    public int getTotalCopies()                    { return totalCopies; }
    public void   setTotalCopies(int totalCopies)  { this.totalCopies = totalCopies; }

    public int getAvailable()                 { return available; }
    public void setAvailable(int available)   { this.available = available; }

    /** True when at least one copy can be borrowed. */
    public boolean isAvailable() { return available > 0; }

    @Override
    public String toString() {
        return "Book{id=%d, isbn='%s', title='%s', author='%s', avail=%d/%d}".formatted(
                id, isbn, title, author, available, totalCopies);
    }
}
