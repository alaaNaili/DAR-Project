package server.rmi.impl;

import common.ParkingManager;
import common.models.*;
import server.rmi.interfaces.*;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.Map;

/**
 * Implémentation du serveur RMI
 * Délègue toute la logique métier au ParkingManager
 */
public class ParkingServerRMI extends UnicastRemoteObject
        implements IParkingServiceRMI,
        IAdminServiceRMI,
        ISecurityGateRMI {

    private ParkingManager manager;

    /**
     * Constructeur par défaut (crée son propre ParkingManager)
     */
    public ParkingServerRMI() throws RemoteException {
        super();
        this.manager = new ParkingManager();
    }

    /**
     * Constructeur avec ParkingManager partagé (pour architecture hybride)
     */
    public ParkingServerRMI(ParkingManager sharedManager) throws RemoteException {
        super();
        this.manager = sharedManager;
    }

    // ============= IMPLÉMENTATION IParkingServiceRMI =============

    @Override
    public List<ParkingSpot> getAvailableSpots() throws RemoteException {
        System.out.println("📞 RMI Call: getAvailableSpots()");
        return manager.getAvailableSpots();
    }

    @Override
    public List<ParkingSpot> getAvailableSpotsByLevel(int level) throws RemoteException {
        System.out.println("📞 RMI Call: getAvailableSpotsByLevel(" + level + ")");
        return manager.getAvailableSpotsByLevel(level);
    }

    @Override
    public boolean reserveSpot(String spotId, String userId) throws RemoteException {
        System.out.println("📞 RMI Call: reserveSpot(" + spotId + ", " + userId + ")");
        return manager.reserveSpot(spotId, userId);
    }

    @Override
    public boolean cancelReservation(String reservationId) throws RemoteException {
        System.out.println("📞 RMI Call: cancelReservation(" + reservationId + ")");
        return manager.cancelReservation(reservationId);
    }

    @Override
    public double calculateFee(long durationMinutes) throws RemoteException {
        System.out.println("📞 RMI Call: calculateFee(" + durationMinutes + ")");
        return manager.calculateFee(durationMinutes);
    }

    @Override
    public List<Reservation> getUserReservations(String userId) throws RemoteException {
        System.out.println("📞 RMI Call: getUserReservations(" + userId + ")");
        return manager.getUserReservations(userId);
    }

    @Override
    public boolean checkIn(String licensePlate, String spotId) throws RemoteException {
        System.out.println("📞 RMI Call: checkIn(" + licensePlate + ", " + spotId + ")");
        return manager.checkIn(licensePlate, spotId);
    }

    @Override
    public double checkOut(String spotId) throws RemoteException {
        System.out.println("📞 RMI Call: checkOut(" + spotId + ")");
        return manager.checkOut(spotId);
    }

    @Override
    public boolean processPayment(String userId, double amount) throws RemoteException {
        System.out.println("📞 RMI Call: processPayment(" + userId + ", " + amount + "€)");
        return manager.processPayment(userId, amount);
    }

    // ============= IMPLÉMENTATION IAdminServiceRMI =============

    @Override
    public boolean authenticate(String username, String password) throws RemoteException {
        System.out.println("📞 RMI Call: authenticate(" + username + ")");
        return manager.authenticate(username, password);
    }

    @Override
    public Statistics getStatistics() throws RemoteException {
        System.out.println("📞 RMI Call: getStatistics()");
        return manager.getStatistics();
    }

    @Override
    public boolean manualOverride(String spotId, String action) throws RemoteException {
        System.out.println("📞 RMI Call: manualOverride(" + spotId + ", " + action + ")");
        return manager.manualOverride(spotId, action);
    }

    @Override
    public String exportReport(String date) throws RemoteException {
        System.out.println("📞 RMI Call: exportReport(" + date + ")");
        return manager.exportDailyReport(date);
    }

    @Override
    public List<Car> searchCarHistory(String licensePlate) throws RemoteException {
        System.out.println("📞 RMI Call: searchCarHistory(" + licensePlate + ")");
        return manager.searchCarHistory(licensePlate);
    }

    @Override
    public Map<String, ParkingSpot> getAllSpots() throws RemoteException {
        System.out.println("📞 RMI Call: getAllSpots()");
        return manager.getAllSpots();
    }

    // ============= IMPLÉMENTATION ISecurityGateRMI =============

    @Override
    public boolean verifyReservation(String licensePlate, String spotId) throws RemoteException {
        System.out.println("📞 RMI Call: verifyReservation(" + licensePlate + ", " + spotId + ")");
        Reservation reservation = manager.getReservation(spotId);
        return reservation != null && reservation.isValid();
    }

    @Override
    public ParkingSpot getSpotInfo(String spotId) throws RemoteException {
        System.out.println("📞 RMI Call: getSpotInfo(" + spotId + ")");
        return manager.getSpotById(spotId);
    }

    // ============= MÉTHODE DE DÉMARRAGE =============

    /**
     * Méthode pour démarrer le serveur RMI
     */
    public void start() throws Exception {
        // Créer le registre RMI sur le port 1099
        Registry registry = LocateRegistry.createRegistry(1099);

        // Enregistrer les services
        registry.rebind("ParkingService", this);
        registry.rebind("AdminService", this);
        registry.rebind("SecurityGate", this);

        System.out.println("✅ RMI Server started and registered on port 1099");
    }

    // ============= MAIN - POINT D'ENTRÉE =============

    public static void main(String[] args) {
        try {
            System.out.println("🚀 Starting RMI Parking Server...");

            // Créer et démarrer le serveur
            ParkingServerRMI server = new ParkingServerRMI();
            server.start();

            System.out.println("✅ RMI Server is ready and waiting for clients...");
            System.out.println("   Services available:");
            System.out.println("   - ParkingService (user operations)");
            System.out.println("   - AdminService (admin operations)");
            System.out.println("   - SecurityGate (security operations)");
            System.out.println("\nPress Ctrl+C to stop the server");

            // Garder le serveur actif
            Thread.currentThread().join();

        } catch (Exception e) {
            System.err.println("❌ RMI Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}