package com.reservation.service;

import com.reservation.model.*;
import com.reservation.storage.FileStorageService;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Train CRUD + Stream-based search & filtering.
 * Uses HashMap<trainNumber, Train> for O(1) lookup.
 */
public class TrainService {

    private final FileStorageService<Train> storage;
    private final Map<String, Train> trainIndex;

    public TrainService() {
        this.storage = new FileStorageService<>("trains.dat");
        this.trainIndex = new HashMap<>();
        load();
        if (trainIndex.isEmpty()) {
            seedSampleData();
        }
    }

    private void load() {
        for (Train t : storage.readAll()) {
            trainIndex.put(t.getTrainNumber(), t);
        }
    }

    public synchronized void persist() {
        storage.writeAll(List.copyOf(trainIndex.values()));
    }

    public synchronized void addTrain(Train train) {
        trainIndex.put(train.getTrainNumber(), train);
        persist();
    }

    public Optional<Train> findByNumber(String trainNumber) {
        return Optional.ofNullable(trainIndex.get(trainNumber));
    }

    public List<Train> findAll() {
        return List.copyOf(trainIndex.values());
    }

    /** Stream-based search: find trains by route + date. */
    public List<Train> searchTrains(String source, String destination, LocalDate date) {
        return trainIndex.values().stream()
                .filter(t -> t.getSource().equalsIgnoreCase(source))
                .filter(t -> t.getDestination().equalsIgnoreCase(destination))
                .filter(t -> t.getJourneyDate().equals(date))
                .sorted(Comparator.comparing(Train::getTrainNumber))
                .collect(Collectors.toList());
    }

    /** Functional: search using arbitrary predicate (dynamic search criteria). */
    public List<Train> search(Predicate<Train> predicate) {
        return trainIndex.values().stream()
                .filter(predicate)
                .collect(Collectors.toList());
    }

    /** Seeds a couple of sample trains so the app is usable on first run. */
    private void seedSampleData() {
        LocalDate today = LocalDate.now().plusDays(1);

        List<Seat> seats1 = new ArrayList<>();
        for (int i = 1; i <= 10; i++) seats1.add(new SleeperSeat("S" + i));
        for (int i = 1; i <= 6; i++) seats1.add(new ACSeat("A3-" + i, SeatClass.AC_3_TIER));
        for (int i = 1; i <= 4; i++) seats1.add(new ACSeat("A2-" + i, SeatClass.AC_2_TIER));
        for (int i = 1; i <= 2; i++) seats1.add(new ACSeat("A1-" + i, SeatClass.AC_FIRST));

        Train rajdhani = new Train("12301", "Rajdhani Express",
                "DELHI", "MUMBAI", today, seats1);

        List<Seat> seats2 = new ArrayList<>();
        for (int i = 1; i <= 12; i++) seats2.add(new SleeperSeat("S" + i));
        for (int i = 1; i <= 8; i++) seats2.add(new ACSeat("A3-" + i, SeatClass.AC_3_TIER));
        for (int i = 1; i <= 4; i++) seats2.add(new ACSeat("A2-" + i, SeatClass.AC_2_TIER));

        Train shatabdi = new Train("12002", "Shatabdi Express",
                "DELHI", "MUMBAI", today, seats2);

        List<Seat> seats3 = new ArrayList<>();
        for (int i = 1; i <= 8; i++) seats3.add(new SleeperSeat("S" + i));
        for (int i = 1; i <= 6; i++) seats3.add(new ACSeat("A3-" + i, SeatClass.AC_3_TIER));

        Train duronto = new Train("12259", "Duronto Express",
                "BANGALORE", "CHENNAI", today, seats3);

        addTrain(rajdhani);
        addTrain(shatabdi);
        addTrain(duronto);
    }
}
