package common.models;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.Duration;

/**
 * Représente une voiture dans le parking
 */
public class Car implements Serializable {
    private static final long serialVersionUID = 1L;

    private String licensePlate;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private String spotId;
    private double fee;

    /**
     * Constructeur
     */
    public Car(String licensePlate, String spotId) {
        this.licensePlate = licensePlate;
        this.spotId = spotId;
        this.entryTime = LocalDateTime.now();
    }

    /**
     * Calcule la durée de stationnement en minutes
     */
    public long calculateParkingDuration() {
        if (exitTime == null) {
            return Duration.between(entryTime, LocalDateTime.now()).toMinutes();
        }
        return Duration.between(entryTime, exitTime).toMinutes();
    }

    // ========== GETTERS ET SETTERS ==========

    public String getLicensePlate() {
        return licensePlate;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public void setExitTime(LocalDateTime exitTime) {
        this.exitTime = exitTime;
    }

    public String getSpotId() {
        return spotId;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }

    @Override
    public String toString() {
        return "Car{" +
                "licensePlate='" + licensePlate + '\'' +
                ", spotId='" + spotId + '\'' +
                ", entryTime=" + entryTime +
                ", duration=" + calculateParkingDuration() + " min" +
                '}';
    }
}