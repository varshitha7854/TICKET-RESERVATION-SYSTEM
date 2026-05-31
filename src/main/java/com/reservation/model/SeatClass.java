package com.reservation.model;

/** Enum for seat travel class - used to filter seats via Streams. */
public enum SeatClass {
    SLEEPER("Sleeper", 1.0),
    AC_3_TIER("AC 3-Tier", 1.5),
    AC_2_TIER("AC 2-Tier", 2.0),
    AC_FIRST("AC First Class", 3.0);

    private final String label;
    private final double fareMultiplier;

    SeatClass(String label, double fareMultiplier) {
        this.label = label;
        this.fareMultiplier = fareMultiplier;
    }

    public String getLabel() { return label; }
    public double getFareMultiplier() { return fareMultiplier; }

    public boolean isAC() { return this != SLEEPER; }
}
