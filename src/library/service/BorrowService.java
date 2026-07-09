package library.service;

import library.exception.*;
import library.model.Book;
import library.model.BorrowRecord;
import library.model.Member;
import library.repository.BookRepository;
import library.repository.BorrowRepository;
import library.repository.MemberRepository;
import library.util.FileLogger;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Business logic for borrowing and returning books.
 *
 * Streams demonstrated: filter, sorted, map, collect, count.
 */
public class BorrowService {

    private final BorrowRepository borrowRepo = new BorrowRepository();
    private final BookRepository   bookRepo   = new BookRepository();
    private final MemberRepository memberRepo = new MemberRepository();

    /** Standard loan period in days. */
    private static final int LOAN_DAYS = 14;

    // ── Borrow ───────────────────────────────────────────────────────────────

    /**
     * Borrow a book for a member.
     *
     * Business rules:
     *   1. Member must exist.
     *   2. Book must exist and have available copies.
     *   3. Member must not already have the same book on loan.
     */
    public int borrowBook(int memberId, int bookId) {
        Member member = memberRepo.findById(memberId)
                .orElseThrow(() -> new NotFoundException("Member not found: id=" + memberId));
        Book book = bookRepo.findById(bookId)
                .orElseThrow(() -> new NotFoundException("Book not found: id=" + bookId));

        if (!book.isAvailable()) {
            throw new BusinessRuleException(
                    "'" + book.getTitle() + "' has no available copies.");
        }

        // Prevent double-borrow of the same book
        List<BorrowRecord> active = borrowRepo.findActiveByMember(memberId);
        boolean alreadyBorrowed = active.stream()
                .anyMatch(r -> r.getBookId() == bookId);
        if (alreadyBorrowed) {
            throw new BusinessRuleException(
                    member.getName() + " already has '" + book.getTitle() + "' on loan.");
        }

        LocalDate today = LocalDate.now();
        LocalDate due   = today.plusDays(LOAN_DAYS);

        int id = borrowRepo.borrow(memberId, bookId,
                Date.valueOf(today), Date.valueOf(due));

        // Advanced String: build a descriptive log line
        FileLogger.log("Book borrowed: '" + book.getTitle()
                + "' by " + member.getName()
                + ", due " + due);
        return id;
    }

    // ── Return ───────────────────────────────────────────────────────────────

    /** Return a borrowed book. */
    public void returnBook(int borrowId) {
        BorrowRecord record = borrowRepo.findById(borrowId)
                .orElseThrow(() -> new NotFoundException("Borrow record not found: id=" + borrowId));

        if (BorrowRecord.STATUS_RETURNED.equals(record.getStatus())) {
            throw new BusinessRuleException("This book has already been returned.");
        }

        boolean ok = borrowRepo.returnBook(borrowId);
        if (!ok) throw new DatabaseException("Return failed for record " + borrowId);

        FileLogger.log("Book returned: borrow_id=" + borrowId
                + " ('" + record.getBookTitle() + "')");
    }

    // ── Queries ──────────────────────────────────────────────────────────────

    /** All active (unreturned) loans, sorted by due date. */
    public List<BorrowRecord> listActiveLoans() {
        return borrowRepo.findActive().stream()
                .sorted((a, b) -> a.getDueDate().compareTo(b.getDueDate()))
                .collect(Collectors.toList());
    }

    /** Full borrow/return history, newest first. */
    public List<BorrowRecord> listHistory() {
        return borrowRepo.findAllHistory();
    }

    /**
     * Stream filter: return only overdue loans.
     * Demonstrates filter() + sorted() + collect().
     */
    public List<BorrowRecord> listOverdue() {
        return borrowRepo.findActive().stream()
                .filter(BorrowRecord::isOverdue)
                .sorted((a, b) -> a.getDueDate().compareTo(b.getDueDate()))
                .collect(Collectors.toList());
    }

    /**
     * Stream aggregation: count active loans per member.
     * Demonstrates collect(Collectors.groupingBy) with counting.
     */
    public String getActiveLoansSummary() {
        return borrowRepo.findActive().stream()
                .collect(Collectors.groupingBy(
                        BorrowRecord::getMemberName, Collectors.counting()))
                .entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .map(e -> "  %s: %d active loan(s)".formatted(e.getKey(), e.getValue()))
                .collect(Collectors.joining("\n"));
    }

    /**
     * Stream aggregation: count total borrowed vs returned per book title.
     * Demonstrates Collectors.partitioningBy.
     */
    public String getBorrowStatsByStatus() {
        List<BorrowRecord> all = borrowRepo.findAllHistory();
        long totalBorrowed = all.size();
        long totalReturned = all.stream()
                .filter(r -> BorrowRecord.STATUS_RETURNED.equals(r.getStatus()))
                .count();
        long stillOut = totalBorrowed - totalReturned;

        return "Total borrow transactions: %d%nCurrently borrowed: %d%nReturned: %d"
                .formatted(totalBorrowed, stillOut, totalReturned);
    }
}