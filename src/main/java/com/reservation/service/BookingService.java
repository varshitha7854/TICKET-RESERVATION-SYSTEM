package com.reservation.service;

import com.reservation.model.Booking;
import com.reservation.model.Seat;
import com.reservation.model.SeatClass;
import com.reservation.model.Train;
import com.reservation.model.User;
import com.reservation.storage.FileStorageService;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Booking service supporting:
 *  - CRUD with file persistence
 *  - Concurrent booking requests (per-train ReentrantLock)
 *  - Dynamic seat allocation via lambdas/predicates
 *  - Stream-based history queries
 */
public class BookingService {

    private final FileStorageService<Booking> storage;
    private final TrainService trainService;
    private final UserService userService;

    private final Map<String, Booking> bookingIndex;          // bookingId -> Booking
    private final Map<String, ReentrantLock> trainLocks;      // per-train lock for concurrency

    public BookingService(TrainService trainService, UserService userService) {
        this.trainService = trainService;
        this.userService = userService;
        this.storage = new FileStorageService<>("bookings.dat");
        this.bookingIndex = new ConcurrentHashMap<>();
        this.trainLocks = new ConcurrentHashMap<>();
        load();
    }

    private void load() {
        for (Booking b : storage.readAll()) {
            bookingIndex.put(b.getBookingId(), b);
        }
    }

    private void persist() {
        storage.writeAll(List.copyOf(bookingIndex.values()));
    }

    private ReentrantLock lockFor(String trainNumber) {
        return trainLocks.computeIfAbsent(trainNumber, k -> new ReentrantLock(true));
    }

    /**
     * Book a seat using dynamic allocation criteria (predicate).
     * Thread-safe per-train via ReentrantLock - allows different trains
     * to be booked in parallel while preventing seat double-booking.
     */
    public Booking book(User user, String trainNumber, Predicate<Seat> criteria) {
        Train train = trainService.findByNumber(trainNumber)
                .orElseThrow(() -> new NoSuchElementException("Train not found: " + trainNumber));

        ReentrantLock lock = lockFor(trainNumber);
        lock.lock();
        try {
            Seat seat = SeatAllocator.allocate(train.getSeats(), criteria)
                    .orElseThrow(() -> new IllegalStateException(
                            "No seat available matching criteria on train " + trainNumber));

            seat.book();
            double fare = computeFare(seat, user);
            Booking booking = new Booking(generateBookingId(), user.getUserId(),
                    trainNumber, seat.getSeatNumber(), seat.getSeatClass(), fare);

            bookingIndex.put(booking.getBookingId(), booking);
            persist();
            trainService.persist();          // seat state changed
            return booking;
        } finally {
            lock.unlock();
        }
    }

    /** Convenience: book by exact seat class. */
    public Booking bookByClass(User user, String trainNumber, SeatClass seatClass) {
        return book(user, trainNumber, SeatAllocator.byClass(seatClass));
    }

    /** Cancel booking - release seat and update record. */
    public synchronized boolean cancel(String bookingId) {
        Booking booking = bookingIndex.get(bookingId);
        if (booking == null || booking.getStatus() == Booking.Status.CANCELLED) {
            return false;
        }
        ReentrantLock lock = lockFor(booking.getTrainNumber());
        lock.lock();
        try {
            trainService.findByNumber(booking.getTrainNumber()).ifPresent(t ->
                    t.getSeats().stream()
                            .filter(s -> s.getSeatNumber().equals(booking.getSeatNumber()))
                            .findFirst()
                            .ifPresent(Seat::release));
            booking.cancel();
            persist();
            trainService.persist();
            return true;
        } finally {
            lock.unlock();
        }
    }

    /** Stream-based: booking history for a user. */
    public List<Booking> historyOf(String userId) {
        return bookingIndex.values().stream()
                .filter(b -> b.getUserId().equals(userId))
                .sorted(Comparator.comparing(Booking::getBookedAt).reversed())
                .collect(Collectors.toList());
    }

    public Optional<Booking> findById(String bookingId) {
        return Optional.ofNullable(bookingIndex.get(bookingId));
    }

    public List<Booking> findAll() {
        return List.copyOf(bookingIndex.values());
    }

    private double computeFare(Seat seat, User user) {
        double base = seat.getBaseFare();
        double discount = base * (user.getDiscountPercent() / 100.0);
        return base - discount;
    }

    private String generateBookingId() {
        return "B-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
    }
}
