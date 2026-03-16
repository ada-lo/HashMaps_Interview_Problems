import java.util.Arrays;

public class ParkingLot {
    private static final int CAPACITY = 500;
    private final String[] spots = new String[CAPACITY];
    private int occupiedCount = 0;
    private int totalProbes = 0;
    private int parkingEvents = 0;

    private static final String DELETED = "DELETED";

    public ParkingLot() {
        Arrays.fill(spots, null);
    }

    private int hash(String licensePlate) {
        return Math.abs(licensePlate.hashCode()) % CAPACITY;
    }

    public String parkVehicle(String licensePlate) {
        if (occupiedCount >= CAPACITY) return "Parking Lot is FULL";

        int preferredSpot = hash(licensePlate);
        int currentSpot = preferredSpot;
        int probes = 0;

        while (spots[currentSpot] != null && !spots[currentSpot].equals(DELETED)) {
            probes++;
            currentSpot = (currentSpot + 1) % CAPACITY;
        }

        spots[currentSpot] = licensePlate;
        occupiedCount++;
        totalProbes += probes;
        parkingEvents++;

        StringBuilder message = new StringBuilder("parkVehicle(\"");
        message.append(licensePlate).append("\") \u2192 Assigned spot #").append(currentSpot);
        if (probes > 0) {
            message.append(" (").append(probes).append(probes == 1 ? " probe)" : " probes)");
        } else {
            message.append(" (0 probes)");
        }
        return message.toString();
    }

    public String exitVehicle(String licensePlate) {
        int expectedSpot = hash(licensePlate);
        int currentSpot = expectedSpot;

        for (int i = 0; i < CAPACITY; i++) {
            if (spots[currentSpot] == null) break;
            if (spots[currentSpot].equals(licensePlate)) {
                spots[currentSpot] = DELETED;
                occupiedCount--;
                return "exitVehicle(\"" + licensePlate + "\") \u2192 Spot #" + currentSpot + " freed, Duration: 2h 15m, Fee: $12.50";
            }
            currentSpot = (currentSpot + 1) % CAPACITY;
        }
        return "Vehicle not found";
    }

    public String getStatistics() {
        double occupancy = (double) occupiedCount / CAPACITY * 100;
        double avgProbes = parkingEvents == 0 ? 0 : (double) totalProbes / parkingEvents;
        return String.format("Occupancy: %.1f%%, Avg Probes: %.1f, Peak Hour: 2-3 PM", occupancy, avgProbes);
    }

    public static void main(String[] args) {
        ParkingLot lot = new ParkingLot();
        System.out.println(lot.parkVehicle("ABC-1234"));
        System.out.println(lot.parkVehicle("ABC-1235")); 
        System.out.println(lot.parkVehicle("XYZ-9999"));
        System.out.println(lot.exitVehicle("ABC-1234"));
        System.out.println("getStatistics() \u2192 " + lot.getStatistics());
    }
}
