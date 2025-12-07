package client.test;

import common.models.*;
import server.rmi.interfaces.*;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;
import java.util.Scanner;

/**
 * Client de test pour le serveur RMI
 */
public class TestRMIClient {

    private IParkingServiceRMI parkingService;
    private IAdminServiceRMI adminService;
    private Scanner scanner;

    public TestRMIClient() {
        scanner = new Scanner(System.in);
    }

    /**
     * Se connecter au serveur RMI
     */
    public void connect(String host) {
        try {
            System.out.println("🔌 Connecting to RMI server at " + host + "...");

            Registry registry = LocateRegistry.getRegistry(host, 1099);

            parkingService = (IParkingServiceRMI) registry.lookup("ParkingService");
            adminService = (IAdminServiceRMI) registry.lookup("AdminService");

            System.out.println("✅ Connected successfully to RMI server!\n");

        } catch (Exception e) {
            System.err.println("❌ Connection failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Menu principal
     */
    public void showMenu() {
        while (true) {
            System.out.println("\n╔════════════════════════════════════════╗");
            System.out.println("║     PARKING SYSTEM - RMI TEST         ║");
            System.out.println("╚════════════════════════════════════════╝");
            System.out.println("1. View Available Spots");
            System.out.println("2. View Available Spots by Level");
            System.out.println("3. Reserve a Spot");
            System.out.println("4. Cancel Reservation");
            System.out.println("5. Check In (Enter Parking)");
            System.out.println("6. Check Out (Exit Parking)");
            System.out.println("7. Calculate Fee");
            System.out.println("8. Admin - View Statistics");
            System.out.println("9. Admin - Search Car History");
            System.out.println("0. Exit");
            System.out.print("\nChoose an option: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            try {
                switch (choice) {
                    case 1: viewAvailableSpots(); break;
                    case 2: viewAvailableSpotsByLevel(); break;
                    case 3: reserveSpot(); break;
                    case 4: cancelReservation(); break;
                    case 5: checkIn(); break;
                    case 6: checkOut(); break;
                    case 7: calculateFee(); break;
                    case 8: viewStatistics(); break;
                    case 9: searchCarHistory(); break;
                    case 0:
                        System.out.println("👋 Goodbye!");
                        return;
                    default:
                        System.out.println("❌ Invalid option!");
                }
            } catch (Exception e) {
                System.err.println("❌ Error: " + e.getMessage());
            }
        }
    }

    private void viewAvailableSpots() throws Exception {
        System.out.println("\n📋 Available Parking Spots:");
        System.out.println("═══════════════════════════════════════");

        List<ParkingSpot> spots = parkingService.getAvailableSpots();

        if (spots.isEmpty()) {
            System.out.println("❌ No available spots!");
        } else {
            System.out.println("Total available: " + spots.size());
            System.out.println();

            // Group by level
            for (int level = 1; level <= 5; level++) {
                int finalLevel = level;
                long count = spots.stream()
                        .filter(s -> s.getLevel() == finalLevel)
                        .count();
                if (count > 0) {
                    System.out.println("Level " + level + ": " + count + " spots");
                }
            }

            // Show first 10 spots
            System.out.println("\nFirst 10 available spots:");
            spots.stream()
                    .limit(10)
                    .forEach(spot -> System.out.println("  - " + spot.getSpotId() +
                            " (Level " + spot.getLevel() + ")"));
        }
    }

    private void viewAvailableSpotsByLevel() throws Exception {
        System.out.print("Enter level (1-5): ");
        int level = scanner.nextInt();
        scanner.nextLine();

        System.out.println("\n📋 Available Spots on Level " + level + ":");
        System.out.println("═══════════════════════════════════════");

        List<ParkingSpot> spots = parkingService.getAvailableSpotsByLevel(level);

        if (spots.isEmpty()) {
            System.out.println("❌ No available spots on this level!");
        } else {
            System.out.println("Total: " + spots.size() + " spots\n");
            spots.forEach(spot -> System.out.println("  - " + spot.getSpotId()));
        }
    }

    private void reserveSpot() throws Exception {
        System.out.print("Enter Spot ID (e.g., L1-S01): ");
        String spotId = scanner.nextLine();

        System.out.print("Enter User ID: ");
        String userId = scanner.nextLine();

        boolean success = parkingService.reserveSpot(spotId, userId);

        if (success) {
            System.out.println("✅ Spot " + spotId + " reserved successfully!");
            System.out.println("   Reservation is valid for 15 minutes.");
        } else {
            System.out.println("❌ Reservation failed! Spot may be occupied or you already have an active reservation.");
        }
    }

    private void cancelReservation() throws Exception {
        System.out.print("Enter Reservation ID: ");
        String reservationId = scanner.nextLine();

        boolean success = parkingService.cancelReservation(reservationId);

        if (success) {
            System.out.println("✅ Reservation cancelled successfully!");
        } else {
            System.out.println("❌ Cancellation failed! Reservation may not exist or already expired.");
        }
    }

    private void checkIn() throws Exception {
        System.out.print("Enter License Plate: ");
        String licensePlate = scanner.nextLine();

        System.out.print("Enter Spot ID (e.g., L1-S01): ");
        String spotId = scanner.nextLine();

        boolean success = parkingService.checkIn(licensePlate, spotId);

        if (success) {
            System.out.println("✅ Check-in successful!");
            System.out.println("   Car " + licensePlate + " parked at " + spotId);
        } else {
            System.out.println("❌ Check-in failed! Spot may be occupied or invalid.");
        }
    }

    private void checkOut() throws Exception {
        System.out.print("Enter Spot ID (e.g., L1-S01): ");
        String spotId = scanner.nextLine();

        double fee = parkingService.checkOut(spotId);

        if (fee >= 0) {
            System.out.println("✅ Check-out successful!");
            System.out.println("   Total fee: " + fee + "€");

            System.out.print("\nProcess payment? (y/n): ");
            String response = scanner.nextLine();

            if (response.equalsIgnoreCase("y")) {
                System.out.print("Enter User ID: ");
                String userId = scanner.nextLine();

                boolean paid = parkingService.processPayment(userId, fee);
                if (paid) {
                    System.out.println("✅ Payment processed successfully!");
                } else {
                    System.out.println("❌ Payment failed!");
                }
            }
        } else {
            System.out.println("❌ Check-out failed! Spot may be empty or invalid.");
        }
    }

    private void calculateFee() throws Exception {
        System.out.print("Enter duration in minutes: ");
        long duration = scanner.nextLong();
        scanner.nextLine();

        double fee = parkingService.calculateFee(duration);

        System.out.println("💰 Fee for " + duration + " minutes: " + fee + "€");
        System.out.println("   (Rate: 5€/hour, minimum 1 hour)");
    }

    private void viewStatistics() throws Exception {
        System.out.print("Enter admin username: ");
        String username = scanner.nextLine();

        System.out.print("Enter admin password: ");
        String password = scanner.nextLine();

        boolean authenticated = adminService.authenticate(username, password);

        if (!authenticated) {
            System.out.println("❌ Authentication failed!");
            return;
        }

        System.out.println("\n📊 PARKING STATISTICS:");
        System.out.println("═══════════════════════════════════════");

        Statistics stats = adminService.getStatistics();

        System.out.println("Total Parked Today: " + stats.getTotalParked());
        System.out.println("Available Spots: " + stats.getAvailableSpots());
        System.out.println("Occupied Spots: " + stats.getOccupiedSpots());
        System.out.println("Daily Revenue: " + stats.getDailyRevenue() + "€");

        System.out.println("\nOccupancy by Level:");
        stats.getLevelOccupancy().forEach((level, count) ->
                System.out.println("  Level " + level + ": " + count + " cars"));
    }

    private void searchCarHistory() throws Exception {
        System.out.print("Enter admin username: ");
        String username = scanner.nextLine();

        System.out.print("Enter admin password: ");
        String password = scanner.nextLine();

        boolean authenticated = adminService.authenticate(username, password);

        if (!authenticated) {
            System.out.println("❌ Authentication failed!");
            return;
        }

        System.out.print("Enter License Plate: ");
        String licensePlate = scanner.nextLine();

        List<Car> history = adminService.searchCarHistory(licensePlate);

        if (history.isEmpty()) {
            System.out.println("❌ No history found for " + licensePlate);
        } else {
            System.out.println("\n🚗 History for " + licensePlate + ":");
            System.out.println("═══════════════════════════════════════");

            for (Car car : history) {
                System.out.println("Spot: " + car.getSpotId());
                System.out.println("Entry: " + car.getEntryTime());
                System.out.println("Duration: " + car.calculateParkingDuration() + " min");
                System.out.println("Fee: " + car.getFee() + "€");
                System.out.println("───────────────────────────────────────");
            }
        }
    }

    // ============= MAIN =============

    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║  PARKING SYSTEM - RMI CLIENT TEST     ║");
        System.out.println("╚════════════════════════════════════════╝\n");

        TestRMIClient client = new TestRMIClient();
        client.connect("localhost");
        client.showMenu();
    }
}