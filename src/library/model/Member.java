package library.model;

/**
 * A library member: a customer who can borrow books.
 * Inherits id/name/email/phone from {@link Person} and adds its own behaviour.
 */
public class Member extends Person {

    public Member() { super(); }

    public Member(int id, String name, String email, String phone) {
        super(id, name, email, phone);
    }

    /** Polymorphism: overrides the abstract method from Person. */
    @Override
    public String describe() {
        return "Member #%d : %s  (%s, %s)".formatted(
                getId(), getName(), getEmail(), getPhone());
    }

    @Override
    public String toString() {
        return "Member{id=%d, name='%s', email='%s', phone='%s'}".formatted(
                getId(), getName(), getEmail(), getPhone());
    }
}
