
public abstract class Person {

    private String name;
    private String phone;

    // Constructor
    public Person(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    // Getter methods
    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    // Abstract method
    public abstract void displayDetails();
}
