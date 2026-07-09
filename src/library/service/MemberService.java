package library.service;

import library.exception.*;
import library.model.Member;
import library.repository.MemberRepository;
import library.util.FileLogger;
import library.util.StringUtil;
import library.util.Validator;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Business logic for members.
 *
 * Streams demonstrated: filter, sorted, map, collect.
 */
public class MemberService {

    private final MemberRepository repo = new MemberRepository();

    /** List all members sorted by name. */
    public List<Member> listAll() {
        return repo.findAll().stream()
                .sorted((a, b) -> a.getName().compareToIgnoreCase(b.getName()))
                .collect(Collectors.toList());
    }

    /** Stream-filter members whose name contains the given text. */
    public List<Member> searchByName(String query) {
        String lower = query.toLowerCase();
        return repo.findAll().stream()
                .filter(m -> m.getName().toLowerCase().contains(lower))
                .sorted((a, b) -> a.getName().compareToIgnoreCase(b.getName()))
                .collect(Collectors.toList());
    }

    /** Get member by id or throw. */
    public Member getById(int id) {
        return repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Member not found with id " + id));
    }

    /**
     * Add a new member after validating email (Regex) and phone (Regex).
     * Advanced String: uses StringUtil.toTitleCase and StringUtil.maskPhone.
     */
    public int addMember(String name, String email, String phone) {
        String cleanName = name == null ? "" : name.trim();
        String cleanEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        String cleanPhone = phone == null ? "" : phone.trim();

        Validator.requireNonBlank(cleanName, "Name");
        Validator.requireEmail(cleanEmail);     // Regex validation
        Validator.requirePhone(cleanPhone);     // Regex validation

        // Check duplicate email
        if (repo.findByEmail(cleanEmail).isPresent()) {
            throw new BusinessRuleException("A member with email '" + cleanEmail + "' already exists.");
        }

        // Advanced String: normalise name and phone format
        String normalisedName = StringUtil.toTitleCase(cleanName);
        String normalisedPhone = StringUtil.toLibyanMobileFormat(cleanPhone);
        Member member = new Member(0, normalisedName, cleanEmail, normalisedPhone);
        Integer id = repo.save(member);
        if (id == null) throw new DatabaseException("Insert returned no id");

        // Log with masked phone (Advanced String: substring / masking)
        FileLogger.log("Member added: " + normalisedName
                + " (" + StringUtil.maskPhone(normalisedPhone) + ")");
        return id;
    }

    /** Update an existing member. */
    public void updateMember(int id, String name, String email, String phone) {
        String cleanName = name == null ? "" : name.trim();
        String cleanEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        String cleanPhone = phone == null ? "" : phone.trim();

        Validator.requireNonBlank(cleanName, "Name");
        Validator.requireEmail(cleanEmail);
        Validator.requirePhone(cleanPhone);

        // Check duplicate email (exclude current member)
        Optional<Member> dup = repo.findByEmail(cleanEmail);
        if (dup.isPresent() && dup.get().getId() != id) {
            throw new BusinessRuleException("Another member already uses email '" + cleanEmail + "'.");
        }

        Member member = new Member(id, StringUtil.toTitleCase(cleanName), cleanEmail,
                StringUtil.toLibyanMobileFormat(cleanPhone));
        if (!repo.update(member))
            throw new NotFoundException("Member not found with id " + id);
        FileLogger.log("Member updated: id=" + id);
    }

    /** Delete a member by id. */
    public void deleteMember(int id) {
        if (!repo.deleteById(id))
            throw new NotFoundException("Member not found with id " + id);
        FileLogger.log("Member deleted: id=" + id);
    }
}
