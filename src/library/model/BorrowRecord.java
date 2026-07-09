package library.model;

import java.time.LocalDate;

/**
 * One borrowing transaction: a member borrows one book on a date and is
 * expected to return it by the due date.
 *
 * Status is stored as a String so the value survives a round-trip through
 * the DB and CSV without an enum mapping layer (keeps the project small).
 */
public class BorrowRecord {

    public static final String STATUS_BORROWED = "BORROWED";
    public static final String STATUS_RETURNED = "RETURNED";

    private int       id;
    private int       memberId;
    private int       bookId;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;   // null until returned
    private String    status;

    // Convenience fields used by the UI/report layer (filled via JOIN).
    private String    memberName;
    private String    bookTitle;

    public BorrowRecord() { }

    public BorrowRecord(int id, int memberId, int bookId,
                        LocalDate borrowDate, LocalDate dueDate,
                        LocalDate returnDate, String status) {
        this.id         = id;
        this.memberId   = memberId;
        this.bookId     = bookId;
        this.borrowDate = borrowDate;
        this.dueDate    = dueDate;
        this.returnDate = returnDate;
        this.status     = status;
    }

    public int getId()              { return id; }
    public void setId(int id)       { this.id = id; }

    public int getMemberId()                { return memberId; }
    public void   setMemberId(int memberId) { this.memberId = memberId; }

    public int getBookId()              { return bookId; }
    public void setBookId(int bookId)   { this.bookId = bookId; }

    public LocalDate getBorrowDate()                       { return borrowDate; }
    public void      setBorrowDate(LocalDate borrowDate)   { this.borrowDate = borrowDate; }

    public LocalDate getDueDate()                       { return dueDate; }
    public void      setDueDate(LocalDate dueDate)       { this.dueDate = dueDate; }

    public LocalDate getReturnDate()                       { return returnDate; }
    public void      setReturnDate(LocalDate returnDate)   { this.returnDate = returnDate; }

    public String getStatus()                { return status; }
    public void   setStatus(String status)   { this.status = status; }

    public String getMemberName()                  { return memberName; }
    public void   setMemberName(String memberName) { this.memberName = memberName; }

    public String getBookTitle()                { return bookTitle; }
    public void   setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    /** True when borrowed and past the due date. */
    public boolean isOverdue() {
        return STATUS_BORROWED.equals(status)
                && dueDate != null
                && LocalDate.now().isAfter(dueDate);
    }

    @Override
    public String toString() {
        return "BorrowRecord{id=%d, member=%s, book=%s, %s -> %s, status=%s}".formatted(
                id, memberName, bookTitle, borrowDate, dueDate, status);
    }
}
