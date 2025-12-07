package client.test;

import org.omg.CORBA.*;
import org.omg.CosNaming.*;
import ParkingService.*;

import java.util.Scanner;

/**
 * Client de test pour le serveur CORBA
 */
public class TestCORBAClient {

    private ORB orb;
    private IParkingService parkingService;
    private IAdminService adminService;
    private ISecurityGate securityGate;
    private Scanner scanner;

    public TestCORBAClient() {
        scanner = new Scanner(System.in);
    }

    /**
     * Se connecter au serveur CORBA
     */
    public void connect(String[] args) {
        try {
            System.out.println("🔌 Connecting to CORBA server...");

            // Initialiser l'ORB
            orb = ORB.init(args, null);

            // Obtenir le naming service
            org.omg.CORBA.Object objRef =
                    orb.resolve_initial_references("NameService");
            NamingContextExt ncRef = NamingContextExtHelper.narrow(objRef);

            // Récupérer ParkingService
            parkingService = IParkingServiceHelper.narrow(
                    ncRef.resolve_str("ParkingService"));

            // Récupérer AdminService
            adminService = IAdminServiceHelper.narrow(
                    ncRef.resolve_str("AdminService"));

            // Récupérer SecurityGate
            securityGate = ISecurityGateHelper.narrow(
                    ncRef.resolve_str("SecurityGate"));

            System.out.println("✅ Connected successfully to CORBA server!\n");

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
            System.out.println("║    PARKING SYSTEM - CORBA TEST        ║");
            System.out.println("╚════════════════════════════════════════╝");
            System.out.println("1. View Available Spots");
            System.out.println("2. View Available Spots by Level");
            System.out.println("3. Reserve a Spot");
            System.out.println("4. Cancel Reservation");
            System.out.println("5. Check In (Enter Parking)");
            System.out.println("6. Check Out (Exit Parking)");
            System.out.println("7. Calculate Fee");
            System.out.println("8. Admin - View Statistics");
            System.out.println("9. Admin - View All Spots");
            System.out.println("10. Security - Verify Reservation");
            System.out.println("11. Security - Get Spot Info");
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
                    case 9: viewAllSpots(); break;
                    case 10: verifyReservation(); break;
                    case 11: getSpotInfo(); break;
                    case 0:
                        System.out.println("👋 Goodbye!");
                        return;
                    default:
                        System.out.println("❌ Invalid option!");
                }
            } catch (Exception e) {
                System.err.println("❌ Error: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void viewAvailableSpots() {
        System.out.println("\n📋 Available Parking Spots:");
        System.out.println("═══════════════════════════════════════");

        ParkingSpotData[] spots = parkingService.getAvailableSpots();

        if (spots.length == 0) {
            System.out.println("❌ No available spots!");
        } else {
            System.out.println("Total available: " + spots.length);
            System.out.println();

            // Count by level
            int[] countByLevel = new int[6];
            for (ParkingSpotData spot : spots) {
                countByLevel[spot.level]++;
            }

            System.out.println("Distribution by level:");
            for (int level = 1; level <= 5; level++) {
                if (countByLevel[level] > 0) {
                    System.out.println("  Level " + level + ": " + countByLevel[level] + " spots");
                }
            }

            // Show first 10 spots
            System.out.println("\nFirst 10 available spots:");
            int count = 0;
            for (ParkingSpotData spot : spots) {
                if (count >= 10) break;
                System.out.println("  - " + spot.spotId + " (Level " + spot.level + ")");
                count++;
            }
        }
    }

    private void viewAvailableSpotsByLevel() {
        System.out.print("Enter level (1-5): ");
        int level = scanner.nextInt();
        scanner.nextLine();

        System.out.println("\n📋 Available Spots on Level " + level + ":");
        System.out.println("═══════════════════════════════════════");

        ParkingSpotData[] spots = parkingService.getAvailableSpotsByLevel(level);

        if (spots.length == 0) {
            System.out.println("❌ No available spots on this level!");
        } else {
            System.out.println("Total: " + spots.length + " spots\n");
            for (ParkingSpotData spot : spots) {
                System.out.println("  - " + spot.spotId);
            }
        }
    }

    private void reserveSpot() {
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

    private void cancelReservation() {
        System.out.print("Enter Reservation ID: ");
        String reservationId = scanner.nextLine();

        boolean success = parkingService.cancelReservation(reservationId);

        if (success) {
            System.out.println("✅ Reservation cancelled successfully!");
        } else {
            System.out.println("❌ Cancellation failed! Reservation may not exist or already expired.");
        }
    }

    private void checkIn() {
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

    private void checkOut() {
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

    private void calculateFee() {
        System.out.print("Enter duration in minutes: ");
        int duration = scanner.nextInt();
        scanner.nextLine();

        double fee = parkingService.calculateFee(duration);

        System.out.println("💰 Fee for " + duration + " minutes: " + fee + "€");
        System.out.println("   (Rate: 5€/hour, minimum 1 hour)");
    }

    private void viewStatistics() {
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

        StatisticsData stats = adminService.getStatistics();

        System.out.println("Total Parked Today: " + stats.totalParked);
        System.out.println("Available Spots: " + stats.availableSpots);
        System.out.println("Occupied Spots: " + stats.occupiedSpots);
        System.out.println("Daily Revenue: " + stats.dailyRevenue + "€");
    }

    private void viewAllSpots() {
        System.out.print("Enter admin username: ");
        String username = scanner.nextLine();

        System.out.print("Enter admin password: ");
        String password = scanner.nextLine();

        boolean authenticated = adminService.authenticate(username, password);

        if (!authenticated) {
            System.out.println("❌ Authentication failed!");
            return;
        }

        System.out.println("\n📋 ALL PARKING SPOTS:");
        System.out.println("═══════════════════════════════════════");

        ParkingSpotData[] spots = adminService.getAllSpots();

        // Count by status
        int available = 0, occupied = 0, reserved = 0, maintenance = 0;

        for (ParkingSpotData spot : spots) {
            switch (spot.status.value()) {
                case SpotStatus._AVAILABLE: available++; break;
                case SpotStatus._OCCUPIED: occupied++; break;
                case SpotStatus._RESERVED: reserved++; break;
                case SpotStatus._MAINTENANCE: maintenance++; break;
            }
        }

        System.out.println("Total Spots: " + spots.length);
        System.out.println("  Available: " + available);
        System.out.println("  Occupied: " + occupied);
        System.out.println("  Reserved: " + reserved);
        System.out.println("  Maintenance: " + maintenance);

        System.out.print("\nShow details? (y/n): ");
        String response = scanner.nextLine();

        if (response.equalsIgnoreCase("y")) {
            System.out.println("\nSpot Details:");
            for (int i = 0; i < Math.min(20, spots.length); i++) {
                ParkingSpotData spot = spots[i];
                String status = getStatusString(spot.status);
                System.out.println("  " + spot.spotId + " - Level " + spot.level +
                        " - " + status +
                        (spot.licensePlate.isEmpty() ? "" : " (" + spot.licensePlate + ")"));
            }
            if (spots.length > 20) {
                System.out.println("  ... and " + (spots.length - 20) + " more spots");
            }
        }
    }

    private void verifyReservation() {
        System.out.print("Enter License Plate: ");
        String licensePlate = scanner.nextLine();

        System.out.print("Enter Spot ID: ");
        String spotId = scanner.nextLine();

        boolean verified = securityGate.verifyReservation(licensePlate, spotId);

        if (verified) {
            System.out.println("✅ Reservation VERIFIED!");
            System.out.println("   Access granted for " + licensePlate);
        } else {
            System.out.println("❌ Reservation NOT FOUND!");
            System.out.println("   Access denied.");
        }
    }

    private void getSpotInfo() {
        System.out.print("Enter Spot ID: ");
        String spotId = scanner.nextLine();

        ParkingSpotData spot = securityGate.getSpotInfo(spotId);

        if (spot.spotId.isEmpty()) {
            System.out.println("❌ Spot not found!");
        } else {
            System.out.println("\n🅿️ Spot Information:");
            System.out.println("═══════════════════════════════════════");
            System.out.println("Spot ID: " + spot.spotId);
            System.out.println("Level: " + spot.level);
            System.out.println("Status: " + getStatusString(spot.status));
            System.out.println("License Plate: " + (spot.licensePlate.isEmpty() ? "None" : spot.licensePlate));
            System.out.println("Occupied Since: " + (spot.occupiedSince.isEmpty() ? "N/A" : spot.occupiedSince));
        }
    }

    private String getStatusString(SpotStatus status) {
        switch (status.value()) {
            case SpotStatus._AVAILABLE: return "AVAILABLE";
            case SpotStatus._OCCUPIED: return "OCCUPIED";
            case SpotStatus._RESERVED: return "RESERVED";
            case SpotStatus._MAINTENANCE: return "MAINTENANCE";
            case SpotStatus._DISABLED: return "DISABLED";
            default: return "UNKNOWN";
        }
    }

    // ============= MAIN =============

    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║ PARKING SYSTEM - CORBA CLIENT TEST    ║");
        System.out.println("╚════════════════════════════════════════╝\n");

        // Ajouter les paramètres ORB
        String[] orbArgs = {
                "-ORBInitialPort", "1050",
                "-ORBInitialHost", "localhost"
        };

        TestCORBAClient client = new TestCORBAClient();
        client.connect(orbArgs);
        client.showMenu();
    }
}