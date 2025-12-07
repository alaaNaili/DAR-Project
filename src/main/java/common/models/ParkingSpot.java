package common.models;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Représente une place de parking
 */
public class ParkingSpot implements Serializable {
    private static final long serialVersionUID = 1L;

    private String spotId;
    private int level;
    private SpotStatus status;
    private String licensePlate;
    private LocalDateTime occupiedSince;
    private String sensorId;

    /**
     * Constructeur
     */
    public ParkingSpot(String spotId, int level) {
        this.spotId = spotId;
        this.level = level;
        this.status = SpotStatus.AVAILABLE;
    }

    /**
     * Vérifie si la place est disponible
     */
    public boolean isAvailable() {
        return status == SpotStatus.AVAILABLE;
    }

    /**
     * Occupe la place avec une voiture
     */
    public void occupy(String licensePlate) {
        this.licensePlate = licensePlate;
        this.status = SpotStatus.OCCUPIED;
        this.occupiedSince = LocalDateTime.now();
    }

    /**
     * Libère la place
     */
    public void release() {
        this.licensePlate = null;
        this.status = SpotStatus.AVAILABLE;
        this.occupiedSince = null;
    }

    /**
     * Réserve la place
     */
    public void reserve() {
        this.status = SpotStatus.RESERVED;
    }

    // ========== GETTERS ET SETTERS ==========

    public String getSpotId() {
        return spotId;
    }

    public int getLevel() {
        return level;
    }

    public SpotStatus getStatus() {
        return status;
    }

    public void setStatus(SpotStatus status) {
        this.status = status;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public LocalDateTime getOccupiedSince() {
        return occupiedSince;
    }

    public String getSensorId() {
        return sensorId;
    }

    public void setSensorId(String sensorId) {
        this.sensorId = sensorId;
    }

    @Override
    public String toString() {
        return "ParkingSpot{" +
                "spotId='" + spotId + '\'' +
                ", level=" + level +
                ", status=" + status +
                ", licensePlate='" + licensePlate + '\'' +
                '}';
    }
}