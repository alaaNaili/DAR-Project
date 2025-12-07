package common;

import common.models.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * ParkingManager - Classe centrale gérant toute la logique métier
 * Partagée par les serveurs RMI et CORBA
 */
public class ParkingManager {

    // Collections thread-safe
    private final ConcurrentHashMap<String, ParkingSpot> parkingSpots;
    private final ConcurrentHashMap<String, Reservation> reservations;
    private final ConcurrentHashMap<String, Car> carHistory;
    private final ConcurrentHashMap<String, User> users;
    private final ConcurrentHashMap<String, Payment> payments;
    private final List<ClientObserver> observers;

    // Configuration
    private static final double HOURLY_RATE = 5.0; // 5€ par heure
    private static final int RESERVATION_VALIDITY_MINUTES = 15;
    private static final int MAX_LEVELS = 5;
    private static final int SPOTS_PER_LEVEL = 20;

    // Admin credentials
    private final Map<String, String> adminCredentials;

    public ParkingManager() {
        this.parkingSpots = new ConcurrentHashMap<>();
        this.reservations = new ConcurrentHashMap<>();
        this.carHistory = new ConcurrentHashMap<>();
        this.users = new ConcurrentHashMap<>();
        this.payments = new ConcurrentHashMap<>();
        this.observers = new CopyOnWriteArrayList<>();
        this.adminCredentials = new HashMap<>();

        initializeParkingSpots();
        initializeAdminCredentials();
        startReservationExpiryChecker();
    }

    // ============= INITIALIZATION =============

    private void initializeParkingSpots() {
        for (int level = 1; level <= MAX_LEVELS; level++) {
            for (int spot = 1; spot <= SPOTS_PER_LEVEL; spot++) {
                String spotId = String.format("L%d-S%02d", level, spot);
                parkingSpots.put(spotId, new ParkingSpot(spotId, level));
            }
        }
        System.out.println("✅ Initialized " + parkingSpots.size() + " parking spots");
    }

    private void initializeAdminCredentials() {
        adminCredentials.put("admin", "admin123");
        adminCredentials.put("manager", "manager123");
    }

    // ============= PARKING OPERATIONS =============

    public List<ParkingSpot> getAvailableSpots() {
        return parkingSpots.values().stream()
                .filter(ParkingSpot::isAvailable)
                .collect(Collectors.toList());
    }

    public List<ParkingSpot> getAvailableSpotsByLevel(int level) {
        return parkingSpots.values().stream()
                .filter(spot -> spot.getLevel() == level && spot.isAvailable())
                .collect(Collectors.toList());
    }

    public ParkingSpot getSpotById(String spotId) {
        return parkingSpots.get(spotId);
    }

    public Map<String, ParkingSpot> getAllSpots() {
        return new HashMap<>(parkingSpots);
    }

    // ============= RESERVATION OPERATIONS =============

    public synchronized boolean reserveSpot(String spotId, String userId) {
        ParkingSpot spot = parkingSpots.get(spotId);

        if (spot == null) {
            System.out.println("❌ Spot not found: " + spotId);
            return false;
        }

        if (!spot.isAvailable()) {
            System.out.println("❌ Spot not available: " + spotId);
            return false;
        }

        // Vérifier si l'utilisateur a déjà une réservation active
        boolean hasActiveReservation = reservations.values().stream()
                .anyMatch(r -> r.getUserId().equals(userId) && r.isValid());

        if (hasActiveReservation) {
            System.out.println("❌ User already has an active reservation");
            return false;
        }

        // Créer la réservation
        Reservation reservation = new Reservation(userId, spotId,
                RESERVATION_VALIDITY_MINUTES);
        reservations.put(reservation.getReservationId(), reservation);

        // Marquer le spot comme réservé
        spot.reserve();

        // Notifier les clients
        notifyClients("SPOT_RESERVED:" + spotId);

        System.out.println("✅ Reservation created: " + reservation.getReservationId());
        return true;
    }

    public synchronized boolean cancelReservation(String reservationId) {
        Reservation reservation = reservations.get(reservationId);

        if (reservation == null) {
            System.out.println("❌ Reservation not found: " + reservationId);
            return false;
        }

        if (!reservation.isValid()) {
            System.out.println("❌ Reservation is not valid");
            return false;
        }

        // Annuler la réservation
        reservation.cancel();

        // Libérer le spot
        ParkingSpot spot = parkingSpots.get(reservation.getSpotId());
        if (spot != null) {
            spot.release();
        }

        // Notifier les clients
        notifyClients("RESERVATION_CANCELLED:" + reservation.getSpotId());

        System.out.println("✅ Reservation cancelled: " + reservationId);
        return true;
    }

    public Reservation getReservation(String reservationId) {
        return reservations.get(reservationId);
    }

    public List<Reservation> getUserReservations(String userId) {
        return reservations.values().stream()
                .filter(r -> r.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    // ============= CAR ENTRY/EXIT =============

    public synchronized boolean checkIn(String licensePlate, String spotId) {
        ParkingSpot spot = parkingSpots.get(spotId);

        if (spot == null) {
            System.out.println("❌ Spot not found: " + spotId);
            return false;
        }

        if (spot.getStatus() == SpotStatus.OCCUPIED) {
            System.out.println("❌ Spot already occupied: " + spotId);
            return false;
        }

        // Vérifier la réservation
        Reservation reservation = findReservationByPlateOrSpot(licensePlate, spotId);
        if (reservation != null && reservation.isValid()) {
            reservation.complete();
        }

        // Occuper le spot
        spot.occupy(licensePlate);

        // Créer l'entrée historique
        Car car = new Car(licensePlate, spotId);
        carHistory.put(licensePlate + "_" + System.currentTimeMillis(), car);

        // Notifier les clients
        notifyClients("CAR_CHECKED_IN:" + spotId + ":" + licensePlate);

        System.out.println("✅ Car checked in: " + licensePlate + " at " + spotId);
        return true;
    }

    public synchronized double checkOut(String spotId) {
        ParkingSpot spot = parkingSpots.get(spotId);

        if (spot == null || spot.getStatus() != SpotStatus.OCCUPIED) {
            System.out.println("❌ Invalid checkout: " + spotId);
            return -1;
        }

        String licensePlate = spot.getLicensePlate();

        // Trouver l'entrée de la voiture
        Car car = findActiveCarByLicensePlate(licensePlate, spotId);

        if (car == null) {
            System.out.println("❌ Car record not found");
            return -1;
        }

        // Calculer la durée et les frais
        long durationMinutes = car.calculateParkingDuration();
        double fee = calculateFee(durationMinutes);

        car.setExitTime(LocalDateTime.now());
        car.setFee(fee);

        // Libérer le spot
        spot.release();

        // Notifier les clients
        notifyClients("CAR_CHECKED_OUT:" + spotId + ":" + licensePlate);

        System.out.println("✅ Car checked out: " + licensePlate +
                " Duration: " + durationMinutes + "min Fee: " + fee + "€");
        return fee;
    }

    // ============= PAYMENT =============

    public double calculateFee(long durationMinutes) {
        double hours = durationMinutes / 60.0;
        double fee = Math.ceil(hours) * HOURLY_RATE;
        return Math.max(fee, HOURLY_RATE); // Minimum 1 hour
    }

    public synchronized boolean processPayment(String userId, double amount) {
        Payment payment = new Payment(userId, amount);
        boolean success = payment.processPayment();

        if (success) {
            payments.put(payment.getPaymentId(), payment);
            System.out.println("✅ Payment processed: " + payment.getPaymentId());
        }

        return success;
    }

    // ============= ADMIN OPERATIONS =============

    public boolean authenticate(String username, String password) {
        String storedPassword = adminCredentials.get(username);
        boolean authenticated = storedPassword != null &&
                storedPassword.equals(password);
        System.out.println(authenticated ? "✅ Admin authenticated" :
                "❌ Authentication failed");
        return authenticated;
    }

    public Statistics getStatistics() {
        Statistics stats = new Statistics();
        stats.calculate(new ArrayList<>(parkingSpots.values()),
                new ArrayList<>(payments.values()));
        return stats;
    }

    public synchronized boolean manualOverride(String spotId, String action) {
        ParkingSpot spot = parkingSpots.get(spotId);

        if (spot == null) {
            System.out.println("❌ Spot not found: " + spotId);
            return false;
        }

        switch (action.toUpperCase()) {
            case "OPEN":
            case "RELEASE":
                spot.release();
                notifyClients("SPOT_RELEASED:" + spotId);
                break;
            case "CLOSE":
            case "MAINTENANCE":
                spot.setStatus(SpotStatus.MAINTENANCE);
                notifyClients("SPOT_MAINTENANCE:" + spotId);
                break;
            default:
                System.out.println("❌ Unknown action: " + action);
                return false;
        }

        System.out.println("✅ Manual override: " + spotId + " - " + action);
        return true;
    }

    public List<Car> searchCarHistory(String licensePlate) {
        return carHistory.values().stream()
                .filter(car -> car.getLicensePlate().equalsIgnoreCase(licensePlate))
                .collect(Collectors.toList());
    }

    public String exportDailyReport(String date) {
        StringBuilder report = new StringBuilder();
        report.append("=== DAILY PARKING REPORT ===\n");
        report.append("Date: ").append(date).append("\n\n");

        Statistics stats = getStatistics();
        report.append("Total Parked Today: ").append(stats.getTotalParked()).append("\n");
        report.append("Available Spots: ").append(stats.getAvailableSpots()).append("\n");
        report.append("Occupied Spots: ").append(stats.getOccupiedSpots()).append("\n");
        report.append("Daily Revenue: ").append(stats.getDailyRevenue()).append("€\n\n");

        report.append("Occupancy by Level:\n");
        stats.getLevelOccupancy().forEach((level, count) ->
                report.append("  Level ").append(level).append(": ")
                        .append(count).append(" cars\n"));

        System.out.println("✅ Report generated");
        return report.toString();
    }

    // ============= OBSERVER PATTERN =============

    public void registerObserver(ClientObserver observer) {
        observers.add(observer);
        System.out.println("✅ Observer registered");
    }

    public void removeObserver(ClientObserver observer) {
        observers.remove(observer);
        System.out.println("✅ Observer removed");
    }

    public void notifyClients(String event) {
        for (ClientObserver observer : observers) {
            try {
                observer.update(event);
            } catch (Exception e) {
                System.err.println("Error notifying observer: " + e.getMessage());
            }
        }
    }

    // ============= HELPER METHODS =============

    private Reservation findReservationByPlateOrSpot(String licensePlate,
                                                     String spotId) {
        return reservations.values().stream()
                .filter(r -> r.getSpotId().equals(spotId) && r.isValid())
                .findFirst()
                .orElse(null);
    }

    private Car findActiveCarByLicensePlate(String licensePlate, String spotId) {
        return carHistory.values().stream()
                .filter(car -> car.getLicensePlate().equals(licensePlate) &&
                        car.getSpotId().equals(spotId) &&
                        car.getExitTime() == null)
                .findFirst()
                .orElse(null);
    }

    // ============= BACKGROUND TASKS =============

    private void startReservationExpiryChecker() {
        ScheduledExecutorService executor = Executors.newScheduledThreadPool(1);
        executor.scheduleAtFixedRate(() -> {
            List<Reservation> expiredReservations = reservations.values().stream()
                    .filter(r -> r.getStatus() == ReservationStatus.ACTIVE &&
                            !r.isValid())
                    .collect(Collectors.toList());

            for (Reservation reservation : expiredReservations) {
                reservation.expire();
                ParkingSpot spot = parkingSpots.get(reservation.getSpotId());
                if (spot != null && spot.getStatus() == SpotStatus.RESERVED) {
                    spot.release();
                    notifyClients("RESERVATION_EXPIRED:" + reservation.getSpotId());
                }
            }

            if (!expiredReservations.isEmpty()) {
                System.out.println("🔔 Expired " + expiredReservations.size() +
                        " reservations");
            }
        }, 1, 1, TimeUnit.MINUTES);
    }
}