package server.rmi.interfaces;

import common.models.*;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface IAdminServiceRMI extends Remote {

    /**
     * Authentification admin
     */
    boolean authenticate(String username, String password) throws RemoteException;

    /**
     * Obtenir les statistiques du parking
     */
    Statistics getStatistics() throws RemoteException;

    /**
     * Override manuel d'une place
     */
    boolean manualOverride(String spotId, String action) throws RemoteException;

    /**
     * Exporter le rapport journalier
     */
    String exportReport(String date) throws RemoteException;

    /**
     * Rechercher l'historique d'une voiture
     */
    List<Car> searchCarHistory(String licensePlate) throws RemoteException;

    /**
     * Obtenir toutes les places (disponibles et occupées)
     */
    java.util.Map<String, ParkingSpot> getAllSpots() throws RemoteException;
}