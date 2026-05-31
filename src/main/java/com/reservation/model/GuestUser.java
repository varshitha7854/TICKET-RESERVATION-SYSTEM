package com.reservation.model;

/** Transient guest user - no discount, no persisted history. */
public class GuestUser extends User {
    private static final long serialVersionUID = 1L;

    public GuestUser(String userId, String name, String email) {
        super(userId, name, email);
    }

    @Override
    public String getUserType() { return "GUEST"; }

    @Override
    public double getDiscountPercent() { return 0.0; }
}
