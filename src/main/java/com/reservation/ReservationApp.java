package com.reservation;

import com.reservation.service.BookingService;
import com.reservation.service.TrainService;
import com.reservation.service.UserService;
import com.reservation.ui.ConsoleUI;

/** Application entry point - wires services together and starts the console UI. */
public class ReservationApp {

    public static void main(String[] args) {
        UserService userService = new UserService();
        TrainService trainService = new TrainService();
        BookingService bookingService = new BookingService(trainService, userService);

        ConsoleUI ui = new ConsoleUI(userService, trainService, bookingService);
        ui.run();
    }
}
