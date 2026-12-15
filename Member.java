
public class Member extends Person {

    private int memberId;

    // Constructor
    public Member(int memberId, String name, String phone) {
        super(name, phone);
        this.memberId = memberId;
    }

    // Getter
    public int getMemberId() {
        return memberId;
    }

    // Overriding the parent method
    @Override
    public void displayDetails() {
        System.out.println("Member ID: " + memberId);
        System.out.println("Name: " + getName());
        System.out.println("Phone: " + getPhone());
    }
}
