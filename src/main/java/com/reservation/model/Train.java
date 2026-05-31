package com.reservation.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Train entity - aggregates seats and supports Stream-based filtering
 * by seat class and arbitrary predicates (functional programming).
 */
public class Train implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String trainNumber;
    private final String trainName;
    private final String source;
    private final String destination;
    private final LocalDate journeyDate;
    private final List<Seat> seats;

    public Train(String trainNumber, String trainName, String source,
                 String destination, LocalDate journeyDate, List<Seat> seats) {
        this.trainNumber = trainNumber;
        this.trainName = trainName;
        this.source = source;
        this.destination = destination;
        this.journeyDate = journeyDate;
        this.seats = new ArrayList<>(seats);
    }

    public String getTrainNumber() { return trainNumber; }
    public String getTrainName() { return trainName; }
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public LocalDate getJourneyDate() { return journeyDate; }
    public List<Seat> getSeats() { return seats; }

    /** Stream-based filter: seats by class. */
    public List<Seat> getSeatsByClass(SeatClass seatClass) {
        return seats.stream()
                .filter(s -> s.getSeatClass() == seatClass)
                .collect(Collectors.toList());
    }

    /** Stream-based filter: only available seats. */
    public List<Seat> getAvailableSeats() {
        return seats.stream()
                .filter(Seat::isAvailable)
                .collect(Collectors.toList());
    }

    /** Functional: apply any predicate to seats (dynamic allocation logic). */
    public List<Seat> filterSeats(Predicate<Seat> predicate) {
        return seats.stream().filter(predicate).collect(Collectors.toList());
    }

    /** Count availability per seat class using Streams. */
    public long countAvailable(SeatClass seatClass) {
        return seats.stream()
                .filter(s -> s.getSeatClass() == seatClass && s.isAvailable())
                .count();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Train)) return false;
        Train t = (Train) o;
        return Objects.equals(trainNumber, t.trainNumber)
                && Objects.equals(journeyDate, t.journeyDate);
    }

    @Override
    public int hashCode() { return Objects.hash(trainNumber, journeyDate); }

    @Override
    public String toString() {
        return String.format("Train %s (%s): %s -> %s on %s | %d seats",
                trainNumber, trainName, source, destination, journeyDate, seats.size());
    }
}
