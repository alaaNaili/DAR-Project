package server.corba.impl;

import common.ParkingManager;
import common.models.*;
import org.omg.CORBA.*;
import org.omg.CosNaming.*;
import org.omg.PortableServer.*;
import ParkingService.*;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Implémentation du serveur CORBA
 */
public class ParkingServerCORBA {

    private ParkingManager manager;
    private ORB orb;

    /**
     * Constructeur par défaut
     */
    public ParkingServerCORBA() {
        this.manager = new ParkingManager();
    }

    /**
     * Constructeur avec ParkingManager partagé
     */
    public ParkingServerCORBA(ParkingManager sharedManager) {
        this.manager = sharedManager;
    }

    /**
     * Démarrer le serveur CORBA
     */
    public void start(String[] args) throws Exception {
        // Initialiser l'ORB
        orb = ORB.init(args, null);

        // Créer les servants
        ParkingServiceImpl parkingServant = new ParkingServiceImpl(manager);
        AdminServiceImpl adminServant = new AdminServiceImpl(manager);
        SecurityGateImpl securityServant = new SecurityGateImpl(manager);

        // Activer le POA
        POA rootPOA = POAHelper.narrow(
                orb.resolve_initial_references("RootPOA"));
        rootPOA.the_POAManager().activate();

        // Enregistrer les services dans le naming service
        org.omg.CORBA.Object objRef =
                orb.resolve_initial_references("NameService");
        NamingContextExt ncRef = NamingContextExtHelper.narrow(objRef);

        // Enregistrer ParkingService
        org.omg.CORBA.Object ref1 = rootPOA.servant_to_reference(parkingServant);
        IParkingService parkingRef = IParkingServiceHelper.narrow(ref1);
        NameComponent[] path1 = ncRef.to_name("ParkingService");
        ncRef.rebind(path1, parkingRef);

        // Enregistrer AdminService
        org.omg.CORBA.Object ref2 = rootPOA.servant_to_reference(adminServant);
        IAdminService adminRef = IAdminServiceHelper.narrow(ref2);
        NameComponent[] path2 = ncRef.to_name("AdminService");
        ncRef.rebind(path2, adminRef);

        // Enregistrer SecurityGate
        org.omg.CORBA.Object ref3 = rootPOA.servant_to_reference(securityServant);
        ISecurityGate securityRef = ISecurityGateHelper.narrow(ref3);
        NameComponent[] path3 = ncRef.to_name("SecurityGate");
        ncRef.rebind(path3, securityRef);

        System.out.println("✅ CORBA Server registered in Naming Service");

        // Lancer l'ORB
        orb.run();
    }

    // ============= PARKING SERVICE IMPLEMENTATION =============

    class ParkingServiceImpl extends IParkingServicePOA {

        private ParkingManager manager;
        private DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

        public ParkingServiceImpl(ParkingManager manager) {
            this.manager = manager;
        }

        @Override
        public ParkingSpotData[] getAvailableSpots() {
            System.out.println("📞 CORBA Call: getAvailableSpots()");
            List<ParkingSpot> spots = manager.getAvailableSpots();
            return convertSpotsToIDL(spots);
        }

        @Override
        public ParkingSpotData[] getAvailableSpotsByLevel(int level) {
            System.out.println("📞 CORBA Call: getAvailableSpotsByLevel(" + level + ")");
            List<ParkingSpot> spots = manager.getAvailableSpotsByLevel(level);
            return convertSpotsToIDL(spots);
        }

        @Override
        public boolean reserveSpot(String spotId, String userId) {
            System.out.println("📞 CORBA Call: reserveSpot(" + spotId + ", " + userId + ")");
            return manager.reserveSpot(spotId, userId);
        }

        @Override
        public boolean cancelReservation(String reservationId) {
            System.out.println("📞 CORBA Call: cancelReservation(" + reservationId + ")");
            return manager.cancelReservation(reservationId);
        }

        @Override
        public double calculateFee(int durationMinutes) {
            System.out.println("📞 CORBA Call: calculateFee(" + durationMinutes + ")");
            return manager.calculateFee(durationMinutes);
        }

        @Override
        public ReservationData[] getUserReservations(String userId) {
            System.out.println("📞 CORBA Call: getUserReservations(" + userId + ")");
            List<Reservation> reservations = manager.getUserReservations(userId);
            return convertReservationsToIDL(reservations);
        }

        @Override
        public boolean checkIn(String licensePlate, String spotId) {
            System.out.println("📞 CORBA Call: checkIn(" + licensePlate + ", " + spotId + ")");
            return manager.checkIn(licensePlate, spotId);
        }

        @Override
        public double checkOut(String spotId) {
            System.out.println("📞 CORBA Call: checkOut(" + spotId + ")");
            return manager.checkOut(spotId);
        }

        @Override
        public boolean processPayment(String userId, double amount) {
            System.out.println("📞 CORBA Call: processPayment(" + userId + ", " + amount + "€)");
            return manager.processPayment(userId, amount);
        }

        // Conversion Java -> IDL
        private ParkingSpotData[] convertSpotsToIDL(List<ParkingSpot> spots) {
            ParkingSpotData[] result = new ParkingSpotData[spots.size()];
            for (int i = 0; i < spots.size(); i++) {
                ParkingSpot spot = spots.get(i);
                result[i] = new ParkingSpotData();
                result[i].spotId = spot.getSpotId();
                result[i].level = spot.getLevel();
                result[i].status = convertStatus(spot.getStatus());
                result[i].licensePlate = spot.getLicensePlate() != null ?
                        spot.getLicensePlate() : "";
                result[i].occupiedSince = spot.getOccupiedSince() != null ?
                        spot.getOccupiedSince().format(formatter) : "";
            }
            return result;
        }

        private ReservationData[] convertReservationsToIDL(List<Reservation> reservations) {
            ReservationData[] result = new ReservationData[reservations.size()];
            for (int i = 0; i < reservations.size(); i++) {
                Reservation res = reservations.get(i);
                result[i] = new ReservationData();
                result[i].reservationId = res.getReservationId();
                result[i].userId = res.getUserId();
                result[i].spotId = res.getSpotId();
                result[i].reservationTime = res.getReservationTime().format(formatter);
                result[i].expiryTime = res.getExpiryTime().format(formatter);
                result[i].status = convertReservationStatus(res.getStatus());
            }
            return result;
        }

        private ParkingService.SpotStatus convertStatus(common.models.SpotStatus status) {
            switch (status) {
                case AVAILABLE: return ParkingService.SpotStatus.AVAILABLE;
                case OCCUPIED: return ParkingService.SpotStatus.OCCUPIED;
                case RESERVED: return ParkingService.SpotStatus.RESERVED;
                case MAINTENANCE: return ParkingService.SpotStatus.MAINTENANCE;
                case DISABLED: return ParkingService.SpotStatus.DISABLED;
                default: return ParkingService.SpotStatus.AVAILABLE;
            }
        }

        private ParkingService.ReservationStatus convertReservationStatus(
                common.models.ReservationStatus status) {
            switch (status) {
                case ACTIVE: return ParkingService.ReservationStatus.ACTIVE;
                case COMPLETED: return ParkingService.ReservationStatus.COMPLETED;
                case CANCELLED: return ParkingService.ReservationStatus.CANCELLED;
                case EXPIRED: return ParkingService.ReservationStatus.EXPIRED;
                default: return ParkingService.ReservationStatus.ACTIVE;
            }
        }
    }

    // ============= ADMIN SERVICE IMPLEMENTATION =============

    class AdminServiceImpl extends IAdminServicePOA {

        private ParkingManager manager;
        private DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

        public AdminServiceImpl(ParkingManager manager) {
            this.manager = manager;
        }

        @Override
        public boolean authenticate(String username, String password) {
            System.out.println("📞 CORBA Call: authenticate(" + username + ")");
            return manager.authenticate(username, password);
        }

        @Override
        public StatisticsData getStatistics() {
            System.out.println("📞 CORBA Call: getStatistics()");
            Statistics stats = manager.getStatistics();

            StatisticsData data = new StatisticsData();
            data.totalParked = stats.getTotalParked();
            data.availableSpots = stats.getAvailableSpots();
            data.occupiedSpots = stats.getOccupiedSpots();
            data.dailyRevenue = stats.getDailyRevenue();

            return data;
        }

        @Override
        public boolean manualOverride(String spotId, String action) {
            System.out.println("📞 CORBA Call: manualOverride(" + spotId + ", " + action + ")");
            return manager.manualOverride(spotId, action);
        }

        @Override
        public String exportReport(String date) {
            System.out.println("📞 CORBA Call: exportReport(" + date + ")");
            return manager.exportDailyReport(date);
        }

        @Override
        public CarData[] searchCarHistory(String licensePlate) {
            System.out.println("📞 CORBA Call: searchCarHistory(" + licensePlate + ")");
            List<Car> cars = manager.searchCarHistory(licensePlate);
            return convertCarsToIDL(cars);
        }

        @Override
        public ParkingSpotData[] getAllSpots() {
            System.out.println("📞 CORBA Call: getAllSpots()");
            List<ParkingSpot> spots = manager.getAllSpots().values().stream()
                    .collect(java.util.stream.Collectors.toList());
            return convertSpotsToIDL(spots);
        }

        private CarData[] convertCarsToIDL(List<Car> cars) {
            CarData[] result = new CarData[cars.size()];
            for (int i = 0; i < cars.size(); i++) {
                Car car = cars.get(i);
                result[i] = new CarData();
                result[i].licensePlate = car.getLicensePlate();
                result[i].spotId = car.getSpotId();
                result[i].entryTime = car.getEntryTime().format(formatter);
                result[i].exitTime = car.getExitTime() != null ?
                        car.getExitTime().format(formatter) : "";
                result[i].fee = car.getFee();
            }
            return result;
        }

        private ParkingSpotData[] convertSpotsToIDL(List<ParkingSpot> spots) {
            ParkingSpotData[] result = new ParkingSpotData[spots.size()];
            for (int i = 0; i < spots.size(); i++) {
                ParkingSpot spot = spots.get(i);
                result[i] = new ParkingSpotData();
                result[i].spotId = spot.getSpotId();
                result[i].level = spot.getLevel();
                result[i].status = convertStatus(spot.getStatus());
                result[i].licensePlate = spot.getLicensePlate() != null ?
                        spot.getLicensePlate() : "";
                result[i].occupiedSince = spot.getOccupiedSince() != null ?
                        spot.getOccupiedSince().format(formatter) : "";
            }
            return result;
        }

        private ParkingService.SpotStatus convertStatus(common.models.SpotStatus status) {
            switch (status) {
                case AVAILABLE: return ParkingService.SpotStatus.AVAILABLE;
                case OCCUPIED: return ParkingService.SpotStatus.OCCUPIED;
                case RESERVED: return ParkingService.SpotStatus.RESERVED;
                case MAINTENANCE: return ParkingService.SpotStatus.MAINTENANCE;
                case DISABLED: return ParkingService.SpotStatus.DISABLED;
                default: return ParkingService.SpotStatus.AVAILABLE;
            }
        }
    }

    // ============= SECURITY GATE IMPLEMENTATION =============

    class SecurityGateImpl extends ISecurityGatePOA {

        private ParkingManager manager;
        private DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

        public SecurityGateImpl(ParkingManager manager) {
            this.manager = manager;
        }

        @Override
        public boolean verifyReservation(String licensePlate, String spotId) {
            System.out.println("📞 CORBA Call: verifyReservation(" +
                    licensePlate + ", " + spotId + ")");
            ParkingSpot spot = manager.getSpotById(spotId);
            return spot != null && spot.getStatus() == common.models.SpotStatus.RESERVED;
        }

        @Override
        public ParkingSpotData getSpotInfo(String spotId) {
            System.out.println("📞 CORBA Call: getSpotInfo(" + spotId + ")");
            ParkingSpot spot = manager.getSpotById(spotId);

            if (spot == null) {
                return new ParkingSpotData("", 0,
                        ParkingService.SpotStatus.AVAILABLE, "", "");
            }

            ParkingSpotData data = new ParkingSpotData();
            data.spotId = spot.getSpotId();
            data.level = spot.getLevel();
            data.status = convertStatus(spot.getStatus());
            data.licensePlate = spot.getLicensePlate() != null ?
                    spot.getLicensePlate() : "";
            data.occupiedSince = spot.getOccupiedSince() != null ?
                    spot.getOccupiedSince().format(formatter) : "";

            return data;
        }

        private ParkingService.SpotStatus convertStatus(common.models.SpotStatus status) {
            switch (status) {
                case AVAILABLE: return ParkingService.SpotStatus.AVAILABLE;
                case OCCUPIED: return ParkingService.SpotStatus.OCCUPIED;
                case RESERVED: return ParkingService.SpotStatus.RESERVED;
                case MAINTENANCE: return ParkingService.SpotStatus.MAINTENANCE;
                case DISABLED: return ParkingService.SpotStatus.DISABLED;
                default: return ParkingService.SpotStatus.AVAILABLE;
            }
        }
    }

    // ============= MAIN - POINT D'ENTRÉE =============

    public static void main(String[] args) {
        try {
            System.out.println("🚀 Starting CORBA Parking Server...");

            ParkingServerCORBA server = new ParkingServerCORBA();
            server.start(args);

        } catch (Exception e) {
            System.err.println("❌ CORBA Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}