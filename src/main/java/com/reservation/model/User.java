package com.reservation.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Abstract base class demonstrating ENCAPSULATION (private fields + getters)
 * and INHERITANCE (extended by RegisteredUser, GuestUser).
 */
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String userId;
    private String name;
    private String email;

    protected User(String userId, String name, String email) {
        this.userId = userId;
        this.name = name;
        this.email = email;
    }

    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }

    /** Polymorphic method - each subclass defines its own user type label. */
    public abstract String getUserType();

    /** Polymorphic method - different discount logic per user type. */
    public abstract double getDiscountPercent();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        return Objects.equals(userId, ((User) o).userId);
    }

    @Override
    public int hashCode() { return Objects.hash(userId); }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) - %s", getUserType(), name, userId, email);
    }
}
