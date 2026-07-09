package library.model;

/**
 * Abstract base type for every person in the system (Member, User).
 *
 * OOP demonstrated:
 *   - Abstraction:        abstract class, cannot be instantiated directly.
 *   - Inheritance:        common fields (id, name, email, phone) live here once.
 *   - Encapsulation:      all fields are private and exposed only via getters/setters.
 */
public abstract class Person {

    private int    id;
    private String name;
    private String email;
    private String phone;

    protected Person() { }

    protected Person(int id, String name, String email, String phone) {
        this.id    = id;
        this.name  = name;
        this.email = email;
        this.phone = phone;
    }

    public int getId()                 { return id; }
    public void setId(int id)          { this.id = id; }

    public String getName()            { return name; }
    public void   setName(String name) { this.name = name; }

    public String getEmail()             { return email; }
    public void   setEmail(String email) { this.email = email; }

    public String getPhone()             { return phone; }
    public void   setPhone(String phone) { this.phone = phone; }

    /**
     * Polymorphism: every subclass renders its own identity line.
     * Subclasses are encouraged to override for a richer description.
     */
    public abstract String describe();
}
