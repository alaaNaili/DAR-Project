package server.rmi.interfaces;

import common.models.*;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface IParkingServiceRMI extends Remote {

    /**
     * Obtenir toutes les places disponibles
     */
    List<ParkingSpot> getAvailableSpots() throws RemoteException;

    /**
     * Obtenir les places disponibles par niveau
     */
    List<ParkingSpot> getAvailableSpotsByLevel(int level) throws RemoteException;

    /**
     * Réserver une place
     */
    boolean reserveSpot(String spotId, String userId) throws RemoteException;

    /**
     * Annuler une réservation
     */
    boolean cancelReservation(String reservationId) throws RemoteException;

    /**
     * Calculer les frais de parking
     */
    double calculateFee(long durationMinutes) throws RemoteException;

    /**
     * Obtenir les réservations d'un utilisateur
     */
    List<Reservation> getUserReservations(String userId) throws RemoteException;

    /**
     * Enregistrer l'entrée d'une voiture
     */
    boolean checkIn(String licensePlate, String spotId) throws RemoteException;

    /**
     * Enregistrer la sortie d'une voiture et calculer les frais
     */
    double checkOut(String spotId) throws RemoteException;

    /**
     * Traiter un paiement
     */
    boolean processPayment(String userId, double amount) throws RemoteException;
}