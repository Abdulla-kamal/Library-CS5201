package library.service;

import library.exception.BusinessRuleException;
import library.exception.DatabaseException;
import library.model.User;
import library.repository.UserRepository;
import library.util.FileLogger;
import library.util.PasswordHasher;
import library.util.StringUtil;
import library.util.Validator;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Business logic for admin user management.
 */
public class UserService {

    private final UserRepository repo = new UserRepository();

    /** Admin feature: list librarian accounts only. */
    public List<User> listLibrarians() {
        return repo.findAll().stream()
                .filter(u -> User.ROLE_LIBRARIAN.equals(u.getRole()))
                .sorted((a, b) -> a.getUsername().compareToIgnoreCase(b.getUsername()))
                .collect(Collectors.toList());
    }

    /** Admin feature: create a new librarian login account. */
    public int addLibrarian(String username, String password, String fullName,
                            String email, String phone) {
        String cleanUsername = username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
        String cleanPassword = password == null ? "" : password.trim();
        String cleanName = fullName == null ? "" : fullName.trim();
        String cleanEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        String cleanPhone = phone == null ? "" : phone.trim();

        Validator.requireUsername(cleanUsername);
        Validator.requirePassword(cleanPassword);
        Validator.requireNonBlank(cleanName, "Full name");
        Validator.requireEmail(cleanEmail);
        Validator.requirePhone(cleanPhone);

        if (repo.findByUsername(cleanUsername).isPresent()) {
            throw new BusinessRuleException("Username '" + cleanUsername + "' already exists.");
        }

        String normalisedName = StringUtil.toTitleCase(cleanName);
        String normalisedPhone = StringUtil.toLibyanMobileFormat(cleanPhone);
        User user = new User(0, normalisedName, cleanEmail, normalisedPhone,
                cleanUsername, PasswordHasher.hash(cleanPassword), User.ROLE_LIBRARIAN);

        Integer id = repo.save(user);
        if (id == null) {
            throw new DatabaseException("Insert returned no id");
        }

        FileLogger.log("Librarian added: " + cleanUsername);
        return id;
    }
}
