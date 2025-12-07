package common.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Statistics implements Serializable {
    private static final long serialVersionUID = 1L;

    private int totalParked;
    private int availableSpots;
    private int occupiedSpots;
    private double dailyRevenue;
    private java.util.Map<Integer, Integer> levelOccupancy;
    private java.time.LocalDateTime lastUpdated;

    public Statistics() {
        this.levelOccupancy = new java.util.HashMap<>();
        this.lastUpdated = java.time.LocalDateTime.now();
    }

    public void calculate(List<ParkingSpot> spots, List<Payment> payments) {
        totalParked = 0;
        availableSpots = 0;
        occupiedSpots = 0;
        levelOccupancy.clear();

        for (ParkingSpot spot : spots) {
            if (spot.getStatus() == SpotStatus.AVAILABLE) {
                availableSpots++;
            } else if (spot.getStatus() == SpotStatus.OCCUPIED) {
                occupiedSpots++;
                totalParked++;
            }

            levelOccupancy.put(spot.getLevel(),
                    levelOccupancy.getOrDefault(spot.getLevel(), 0) +
                            (spot.getStatus() == SpotStatus.OCCUPIED ? 1 : 0));
        }

        dailyRevenue = payments.stream()
                .filter(p -> p.getStatus() == PaymentStatus.COMPLETED)
                .filter(p -> p.getTimestamp().toLocalDate()
                        .equals(java.time.LocalDateTime.now().toLocalDate()))
                .mapToDouble(Payment::getAmount)
                .sum();

        lastUpdated = java.time.LocalDateTime.now();
    }

    public int getTotalParked() { return totalParked; }
    public int getAvailableSpots() { return availableSpots; }
    public int getOccupiedSpots() { return occupiedSpots; }
    public double getDailyRevenue() { return dailyRevenue; }
    public java.util.Map<Integer, Integer> getLevelOccupancy() {
        return levelOccupancy;
    }
    public java.time.LocalDateTime getLastUpdated() { return lastUpdated; }
}