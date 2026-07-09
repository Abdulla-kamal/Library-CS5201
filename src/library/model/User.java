package library.model;

/**
 * A system user: a librarian/admin who logs into the application.
 * Extends {@link Person} and adds authentication + role fields.
 */
public class User extends Person {

    /** Role constants — keeps role strings in one place. */
    public static final String ROLE_ADMIN      = "ADMIN";
    public static final String ROLE_LIBRARIAN  = "LIBRARIAN";

    private String username;
    private String password;     // SHA-256 hex (never plain text)
    private String role;

    public User() { super(); }

    public User(int id, String name, String email, String phone,
                String username, String password, String role) {
        super(id, name, email, phone);
        this.username = username;
        this.password = password;
        this.role     = role;
    }

    public String getUsername()                 { return username; }
    public void   setUsername(String username)   { this.username = username; }

    public String getPassword()                 { return password; }
    public void   setPassword(String password)  { this.password = password; }

    public String getRole()                 { return role; }
    public void   setRole(String role)      { this.role = role; }

    public boolean isAdmin() { return ROLE_ADMIN.equals(role); }

    /** Polymorphism: richer description than a plain Member. */
    @Override
    public String describe() {
        return "User '%s' (%s) : %s".formatted(getUsername(), getRole(), getName());
    }

    @Override
    public String toString() {
        return "User{id=%d, username='%s', role='%s'}".formatted(
                getId(), getUsername(), getRole());
    }
}
