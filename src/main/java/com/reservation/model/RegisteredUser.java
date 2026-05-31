package com.reservation.model;

/** Registered user with persistent profile - eligible for loyalty discount. */
public class RegisteredUser extends User {
    private static final long serialVersionUID = 1L;

    private int loyaltyPoints;

    public RegisteredUser(String userId, String name, String email) {
        super(userId, name, email);
        this.loyaltyPoints = 0;
    }

    public int getLoyaltyPoints() { return loyaltyPoints; }
    public void addLoyaltyPoints(int points) { this.loyaltyPoints += points; }

    @Override
    public String getUserType() { return "REGISTERED"; }

    @Override
    public double getDiscountPercent() {
        // Polymorphic: tiered discount based on loyalty points
        if (loyaltyPoints >= 1000) return 15.0;
        if (loyaltyPoints >= 500) return 10.0;
        if (loyaltyPoints >= 100) return 5.0;
        return 0.0;
    }
}
