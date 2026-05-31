package com.reservation.ui;

import com.reservation.model.*;
import com.reservation.service.BookingService;
import com.reservation.service.SeatAllocator;
import com.reservation.service.TrainService;
import com.reservation.service.UserService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

/** Console-based menu UI for the reservation system. */
public class ConsoleUI {

    private final Scanner scanner = new Scanner(System.in);
    private final UserService userService;
    private final TrainService trainService;
    private final BookingService bookingService;

    private User currentUser;

    public ConsoleUI(UserService userService, TrainService trainService,
                     BookingService bookingService) {
        this.userService = userService;
        this.trainService = trainService;
        this.bookingService = bookingService;
    }

    public void run() {
        printBanner();
        loginOrRegister();
        boolean running = true;
        while (running) {
            running = mainMenu();
        }
        System.out.println("Goodbye, " + currentUser.getName() + "!");
    }

    private void printBanner() {
        System.out.println("============================================");
        System.out.println("   TRAIN TICKET RESERVATION SYSTEM (Java)   ");
        System.out.println("============================================");
    }

    private void loginOrRegister() {
        while (currentUser == null) {
            System.out.println("\n1. Login (registered)");
            System.out.println("2. Register new account");
            System.out.println("3. Continue as guest");
            System.out.print("Choose: ");
            String c = scanner.nextLine().trim();
            switch (c) {
                case "1": login(); break;
                case "2": register(); break;
                case "3": guest(); break;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private void login() {
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        Optional<User> u = userService.findByEmail(email);
        if (u.isPresent()) {
            currentUser = u.get();
            System.out.println("Welcome back, " + currentUser.getName() + "!");
        } else {
            System.out.println("No account with that email.");
        }
    }

    private void register() {
        System.out.print("Name : ");
        String name = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        try {
            currentUser = userService.register(name, email);
            System.out.println("Registered. Your ID: " + currentUser.getUserId());
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void guest() {
        System.out.print("Guest name : ");
        String name = scanner.nextLine().trim();
        System.out.print("Guest email: ");
        String email = scanner.nextLine().trim();
        currentUser = new GuestUser("G-" + System.currentTimeMillis(), name, email);
        System.out.println("Continuing as guest (no booking history will be saved to profile).");
    }

    private boolean mainMenu() {
        System.out.println("\n--- MAIN MENU (" + currentUser.getName() + ") ---");
        System.out.println("1. Search trains");
        System.out.println("2. List all trains");
        System.out.println("3. Show seats by class");
        System.out.println("4. Book a ticket");
        System.out.println("5. Cancel a booking");
        System.out.println("6. My booking history");
        System.out.println("7. Concurrent booking demo (performance)");
        System.out.println("0. Exit");
        System.out.print("Choose: ");
        String c = scanner.nextLine().trim();
        switch (c) {
            case "1": searchTrains(); return true;
            case "2": listTrains(); return true;
            case "3": showSeatsByClass(); return true;
            case "4": bookTicket(); return true;
            case "5": cancelBooking(); return true;
            case "6": myHistory(); return true;
            case "7": concurrentDemo(); return true;
            case "0": return false;
            default:  System.out.println("Invalid choice."); return true;
        }
    }

    private void searchTrains() {
        System.out.print("Source     : ");
        String src = scanner.nextLine().trim();
        System.out.print("Destination: ");
        String dst = scanner.nextLine().trim();
        System.out.print("Date (YYYY-MM-DD): ");
        LocalDate date;
        try {
            date = LocalDate.parse(scanner.nextLine().trim());
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date.");
            return;
        }
        List<Train> results = trainService.searchTrains(src, dst, date);
        if (results.isEmpty()) {
            System.out.println("No trains found.");
        } else {
            results.forEach(t -> {
                System.out.println(t);
                printAvailability(t);
            });
        }
    }

    private void listTrains() {
        List<Train> trains = trainService.findAll();
        if (trains.isEmpty()) {
            System.out.println("No trains available.");
            return;
        }
        trains.forEach(t -> {
            System.out.println(t);
            printAvailability(t);
        });
    }

    private void printAvailability(Train t) {
        for (SeatClass sc : SeatClass.values()) {
            long avail = t.countAvailable(sc);
            if (avail > 0) {
                System.out.printf("    %-15s : %d available%n", sc.getLabel(), avail);
            }
        }
    }

    private void showSeatsByClass() {
        System.out.print("Train number: ");
        String trainNo = scanner.nextLine().trim();
        Optional<Train> ot = trainService.findByNumber(trainNo);
        if (ot.isEmpty()) { System.out.println("Train not found."); return; }
        SeatClass sc = readSeatClass();
        if (sc == null) return;
        List<Seat> seats = ot.get().getSeatsByClass(sc);
        if (seats.isEmpty()) { System.out.println("No seats in that class."); return; }
        seats.forEach(System.out::println);
    }

    private SeatClass readSeatClass() {
        System.out.println("Choose class:");
        SeatClass[] values = SeatClass.values();
        for (int i = 0; i < values.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, values[i].getLabel());
        }
        System.out.print("Choice: ");
        try {
            int idx = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (idx < 0 || idx >= values.length) throw new NumberFormatException();
            return values[idx];
        } catch (NumberFormatException e) {
            System.out.println("Invalid class.");
            return null;
        }
    }

    private void bookTicket() {
        System.out.print("Train number: ");
        String trainNo = scanner.nextLine().trim();
        if (trainService.findByNumber(trainNo).isEmpty()) {
            System.out.println("Train not found."); return;
        }
        SeatClass sc = readSeatClass();
        if (sc == null) return;
        try {
            // Dynamic predicate: by class. Could be combined with other criteria.
            Predicate<Seat> criteria = SeatAllocator.byClass(sc);
            Booking b = bookingService.book(currentUser, trainNo, criteria);
            System.out.println("Booking confirmed:");
            System.out.println("  " + b);
            if (currentUser instanceof RegisteredUser) {
                ((RegisteredUser) currentUser).addLoyaltyPoints(10);
                userService.update(currentUser);
            }
        } catch (RuntimeException ex) {
            System.out.println("Booking failed: " + ex.getMessage());
        }
    }

    private void cancelBooking() {
        System.out.print("Booking ID: ");
        String id = scanner.nextLine().trim();
        boolean ok = bookingService.cancel(id);
        System.out.println(ok ? "Booking cancelled." : "Could not cancel (not found or already cancelled).");
    }

    private void myHistory() {
        List<Booking> hist = bookingService.historyOf(currentUser.getUserId());
        if (hist.isEmpty()) {
            System.out.println("No bookings yet.");
            return;
        }
        hist.forEach(System.out::println);
    }

    /**
     * Demo: simulate N concurrent booking attempts to highlight thread safety
     * and the speed of predicate-based seat allocation.
     */
    private void concurrentDemo() {
        System.out.print("Train number for demo: ");
        String trainNo = scanner.nextLine().trim();
        if (trainService.findByNumber(trainNo).isEmpty()) {
            System.out.println("Train not found."); return;
        }
        System.out.print("How many parallel booking requests? ");
        int n;
        try { n = Integer.parseInt(scanner.nextLine().trim()); }
        catch (NumberFormatException e) { System.out.println("Invalid number."); return; }

        ExecutorService pool = Executors.newFixedThreadPool(Math.min(n, 16));
        long start = System.nanoTime();
        for (int i = 0; i < n; i++) {
            final int idx = i;
            pool.submit(() -> {
                try {
                    Predicate<Seat> any = s -> true;
                    Booking b = bookingService.book(currentUser, trainNo, any);
                    System.out.printf("[req-%d] OK  %s%n", idx, b.getSeatNumber());
                } catch (RuntimeException ex) {
                    System.out.printf("[req-%d] FAIL %s%n", idx, ex.getMessage());
                }
            });
        }
        pool.shutdown();
        try { pool.awaitTermination(30, TimeUnit.SECONDS); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.println("Completed " + n + " concurrent requests in " + ms + " ms.");
    }
}
