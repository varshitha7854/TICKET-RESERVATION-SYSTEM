package com.reservation.model;

public class SleeperSeat extends Seat {
    private static final long serialVersionUID = 1L;
    private static final double BASE_FARE = 250.0;

    public SleeperSeat(String seatNumber) { super(seatNumber); }

    @Override
    public SeatClass getSeatClass() { return SeatClass.SLEEPER; }

    @Override
    public double getBaseFare() { return BASE_FARE; }
}
