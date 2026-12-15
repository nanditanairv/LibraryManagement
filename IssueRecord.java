
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class IssueRecord {

    private Book book;
    private Member member;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private boolean returned;

    // Constructor
    public IssueRecord(Book book, Member member) {

        this.book = book;
        this.member = member;
        this.issueDate = LocalDate.now();
        this.dueDate = issueDate.plusDays(14);
        this.returned = false;
    }

    // Getter methods
    public Book getBook() {
        return book;
    }

    public Member getMember() {
        return member;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public boolean isReturned() {
        return returned;
    }

    // Return book
    public double returnBook() {

        if (returned) {
            throw new IllegalStateException(
                "Book has already been returned!"
            );
        }

        returnDate = LocalDate.now();
        returned = true;

        book.setAvailable(true);

        long overdueDays = ChronoUnit.DAYS.between(
            dueDate, returnDate
        );

        if (overdueDays > 0) {
            return overdueDays * 5.0;
        }

        return 0.0;
    }

    // Display issue details
    public void displayRecord() {

        System.out.println("Book: " + book.getTitle());
        System.out.println("Member: " + member.getName());
        System.out.println("Issue Date: " + issueDate);
        System.out.println("Due Date: " + dueDate);

        if (returned) {
            System.out.println("Return Date: " + returnDate);
        } else {
            System.out.println("Status: Not Returned");
        }
    }
}
