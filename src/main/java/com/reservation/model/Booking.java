package com.reservation.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/** Booking record - immutable view linking a user, train and seat. */
public class Booking implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Status { CONFIRMED, CANCELLED }

    private final String bookingId;
    private final String userId;
    private final String trainNumber;
    private final String seatNumber;
    private final SeatClass seatClass;
    private final double fare;
    private final LocalDateTime bookedAt;
    private Status status;

    public Booking(String bookingId, String userId, String trainNumber,
                   String seatNumber, SeatClass seatClass, double fare) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.trainNumber = trainNumber;
        this.seatNumber = seatNumber;
        this.seatClass = seatClass;
        this.fare = fare;
        this.bookedAt = LocalDateTime.now();
        this.status = Status.CONFIRMED;
    }

    public String getBookingId() { return bookingId; }
    public String getUserId() { return userId; }
    public String getTrainNumber() { return trainNumber; }
    public String getSeatNumber() { return seatNumber; }
    public SeatClass getSeatClass() { return seatClass; }
    public double getFare() { return fare; }
    public LocalDateTime getBookedAt() { return bookedAt; }
    public Status getStatus() { return status; }

    public void cancel() { this.status = Status.CANCELLED; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Booking)) return false;
        return Objects.equals(bookingId, ((Booking) o).bookingId);
    }

    @Override
    public int hashCode() { return Objects.hash(bookingId); }

    @Override
    public String toString() {
        return String.format("Booking %s | User=%s | Train=%s | Seat=%s (%s) | Fare=%.2f | %s | %s",
                bookingId, userId, trainNumber, seatNumber, seatClass.getLabel(),
                fare, status, bookedAt);
    }
}
