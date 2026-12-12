package org.nonprofit.core.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Someone who can sign in to the system. The password is never kept as
 * typed: only its SHA-256 hash is stored, and {@link #checkPassword} hashes
 * the attempt and compares the two.
 *
 * Users are created and changed through {@link UserService}; the setters are
 * package-private so screens cannot skip its checks.
 */
public class User {
    private final String username;
    private String fullName;
    private Role role;
    private String passwordHash;

    User(String username, String fullName, String password, Role role) {
        this.username = username;
        this.fullName = fullName;
        this.role = role;
        this.passwordHash = hash(password);
    }

    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public Role getRole() { return role; }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    /** True if {@code attempt} is this user's password. */
    public boolean checkPassword(String attempt) {
        return attempt != null && passwordHash.equals(hash(attempt));
    }

    void setFullName(String fullName) { this.fullName = fullName; }
    void setRole(Role role) { this.role = role; }
    void setPassword(String password) { this.passwordHash = hash(password); }

    private static String hash(String password) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is missing from this Java installation", e);
        }
    }

    @Override
    public String toString() {
        return username + " (" + fullName + ", " + role + ")";
    }
}
