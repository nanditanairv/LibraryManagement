
import java.util.ArrayList;

public class Library {

    private ArrayList<Book> books;
    private ArrayList<Member> members;
    private ArrayList<IssueRecord> records;

    // Constructor
    public Library() {
        books = new ArrayList<>();
        members = new ArrayList<>();
        records = new ArrayList<>();
    }

    // Add book
    public void addBook(Book book) {

        for (Book b : books) {
            if (b.getBookId() == book.getBookId()) {
                throw new IllegalArgumentException(
                    "Book ID already exists!"
                );
            }
        }

        books.add(book);
    }

    // Display all books
    public ArrayList<Book> getBooks() {
        return books;
    }

    // Register member
    public void registerMember(Member member) {

        for (Member m : members) {
            if (m.getMemberId() == member.getMemberId()) {
                throw new IllegalArgumentException(
                    "Member ID already exists!"
                );
            }
        }

        members.add(member);
    }

    // Display all members
    public ArrayList<Member> getMembers() {
        return members;
    }

    // Search book
    public Book searchBook(int bookId) {

        for (Book b : books) {
            if (b.getBookId() == bookId) {
                return b;
            }
        }

        return null;
    }

    // Search member
    public Member searchMember(int memberId) {

        for (Member m : members) {
            if (m.getMemberId() == memberId) {
                return m;
            }
        }

        return null;
    }

    // Issue book
    public void issueBook(int bookId, int memberId) {

        Book book = searchBook(bookId);
        Member member = searchMember(memberId);

        if (book == null) {
            throw new IllegalArgumentException(
                "Book not found!"
            );
        }

        if (member == null) {
            throw new IllegalArgumentException(
                "Member not found!"
            );
        }

        if (!book.isAvailable()) {
            throw new IllegalArgumentException(
                "Book is already issued!"
            );
        }

        book.setAvailable(false);

        IssueRecord record = new IssueRecord(book, member);

        records.add(record);
    }

    // Return book
    public double returnBook(int bookId) {

        for (IssueRecord r : records) {

            if (r.getBook().getBookId() == bookId
                    && !r.isReturned()) {

                return r.returnBook();
            }
        }

        throw new IllegalArgumentException(
            "No active issue record found!"
        );
    }

    // Display issue records
    public ArrayList<IssueRecord> getRecords() {
        return records;
    }
}
