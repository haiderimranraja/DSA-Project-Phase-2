public class ParkingSlot {

    private final String id;
    private final boolean reserved;
    private boolean occupied;
    private String assignedVehicleRegNo;
    private int usageCount;

    public ParkingSlot(String id, boolean reserved) {
        this.id = id;
        this.reserved = reserved;
        this.occupied = false;
        this.assignedVehicleRegNo = null;
        this.usageCount = 0;
    }

    public String getId() {
        return id;
    }

    public boolean isReserved() {
        return reserved;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public String getAssignedVehicleRegNo() {
        return assignedVehicleRegNo;
    }

    public int getUsageCount() {
        return usageCount;
    }

    public void occupy(String vehicleRegNo) {
        this.occupied = true;
        this.assignedVehicleRegNo = vehicleRegNo;
        this.usageCount++;
    }

    public void vacate() {
        this.occupied = false;
        this.assignedVehicleRegNo = null;
    }

    @Override
    public String toString() {
        String status = occupied ? "Occupied by " + assignedVehicleRegNo : "Vacant";
        String tag = reserved ? " [RESERVED]" : "";
        return id + tag + " - " + status + " (Used " + usageCount + " times)";
    }
}
