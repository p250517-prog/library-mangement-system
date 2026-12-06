package library;

import java.io.Serializable;

public class Member implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String memberId;
    private final String name;
    private final String email;
    private final String passwordHash;

    public Member(String memberId, String name, String email, String passwordHash) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }

    @Override
    public String toString() {
        return "Member ID: " + memberId + " | Name: " + name + " | Email: " + email;
    }
}
