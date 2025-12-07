package server.rmi.interfaces;

import common.models.*;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface ISecurityGateRMI extends Remote {

    /**
     * Vérifier si une voiture a une réservation
     */
    boolean verifyReservation(String licensePlate, String spotId) throws RemoteException;

    /**
     * Obtenir les informations d'une place
     */
    ParkingSpot getSpotInfo(String spotId) throws RemoteException;
}