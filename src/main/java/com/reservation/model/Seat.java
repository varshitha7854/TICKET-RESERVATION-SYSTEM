package com.reservation.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Abstract Seat - INHERITANCE root for SleeperSeat / ACSeat.
 * Encapsulates seat number, availability state.
 */
public abstract class Seat implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String seatNumber;
    private boolean booked;

    protected Seat(String seatNumber) {
        this.seatNumber = seatNumber;
        this.booked = false;
    }

    public String getSeatNumber() { return seatNumber; }
    public boolean isBooked() { return booked; }
    public boolean isAvailable() { return !booked; }

    public void book() { this.booked = true; }
    public void release() { this.booked = false; }

    /** Polymorphic - each concrete seat reports its class. */
    public abstract SeatClass getSeatClass();

    /** Polymorphic - base fare per seat class. */
    public abstract double getBaseFare();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Seat)) return false;
        return Objects.equals(seatNumber, ((Seat) o).seatNumber);
    }

    @Override
    public int hashCode() { return Objects.hash(seatNumber); }

    @Override
    public String toString() {
        return String.format("%s[%s, %s]", getSeatClass().getLabel(),
                seatNumber, booked ? "BOOKED" : "AVAILABLE");
    }
}
