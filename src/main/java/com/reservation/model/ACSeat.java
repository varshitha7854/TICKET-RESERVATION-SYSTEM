package com.reservation.model;

public class ACSeat extends Seat {
    private static final long serialVersionUID = 1L;
    private static final double BASE_FARE = 500.0;

    private final SeatClass acClass;

    public ACSeat(String seatNumber, SeatClass acClass) {
        super(seatNumber);
        if (!acClass.isAC()) {
            throw new IllegalArgumentException("AC seat requires an AC class: " + acClass);
        }
        this.acClass = acClass;
    }

    @Override
    public SeatClass getSeatClass() { return acClass; }

    @Override
    public double getBaseFare() { return BASE_FARE * acClass.getFareMultiplier(); }
}
