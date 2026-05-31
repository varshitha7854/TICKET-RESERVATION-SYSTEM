package com.reservation.service;

import com.reservation.model.Seat;
import com.reservation.model.SeatClass;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Dynamic seat allocation using lambdas & predicates.
 * Uses Stream short-circuiting (findFirst) to avoid full iteration -
 * this is the optimization that reduces booking time vs traditional
 * iterative scan-and-mark approaches.
 */
public final class SeatAllocator {

    private SeatAllocator() {}

    /** Allocate first seat matching the given predicate. Stream short-circuits. */
    public static Optional<Seat> allocate(List<Seat> seats, Predicate<Seat> criteria) {
        return seats.stream()
                .filter(Seat::isAvailable)
                .filter(criteria)
                .findFirst();
    }

    /** Predicate factory: seats of an exact class. */
    public static Predicate<Seat> byClass(SeatClass seatClass) {
        return s -> s.getSeatClass() == seatClass;
    }

    /** Predicate factory: any AC class. */
    public static Predicate<Seat> anyAC() {
        return s -> s.getSeatClass().isAC();
    }

    /** Predicate factory: cheapest available seat (combine with sorting). */
    public static Optional<Seat> allocateCheapest(List<Seat> seats, SeatClass seatClass) {
        return seats.stream()
                .filter(Seat::isAvailable)
                .filter(byClass(seatClass))
                .min(Comparator.comparingDouble(Seat::getBaseFare));
    }
}
