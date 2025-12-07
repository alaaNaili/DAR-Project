package common.models;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Représente une réservation de place de parking
 */
public class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;

    private String reservationId;
    private String userId;
    private String spotId;
    private LocalDateTime reservationTime;
    private LocalDateTime expiryTime;
    private ReservationStatus status;

    /**
     * Constructeur
     * @param userId ID de l'utilisateur
     * @param spotId ID de la place
     * @param validityMinutes Durée de validité en minutes
     */
    public Reservation(String userId, String spotId, int validityMinutes) {
        this.reservationId = UUID.randomUUID().toString();
        this.userId = userId;
        this.spotId = spotId;
        this.reservationTime = LocalDateTime.now();
        this.expiryTime = reservationTime.plusMinutes(validityMinutes);
        this.status = ReservationStatus.ACTIVE;
    }

    /**
     * Vérifie si la réservation est encore valide
     */
    public boolean isValid() {
        return status == ReservationStatus.ACTIVE &&
                LocalDateTime.now().isBefore(expiryTime);
    }

    /**
     * Annule la réservation
     */
    public void cancel() {
        this.status = ReservationStatus.CANCELLED;
    }

    /**
     * Complète la réservation
     */
    public void complete() {
        this.status = ReservationStatus.COMPLETED;
    }

    /**
     * Expire la réservation
     */
    public void expire() {
        this.status = ReservationStatus.EXPIRED;
    }

    // ========== GETTERS ==========

    public String getReservationId() {
        return reservationId;
    }

    public String getUserId() {
        return userId;
    }

    public String getSpotId() {
        return spotId;
    }

    public LocalDateTime getReservationTime() {
        return reservationTime;
    }

    public LocalDateTime getExpiryTime() {
        return expiryTime;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "Reservation{" +
                "reservationId='" + reservationId + '\'' +
                ", userId='" + userId + '\'' +
                ", spotId='" + spotId + '\'' +
                ", status=" + status +
                ", expiresAt=" + expiryTime +
                '}';
    }
}