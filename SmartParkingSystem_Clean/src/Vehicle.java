import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Vehicle {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final String regNo;
    private final String ownerName;
    private final String vehicleType;
    private final String entryTime;
    private String assignedSlot;

    public Vehicle(String regNo, String ownerName, String vehicleType) {
        this.regNo = regNo.toUpperCase();
        this.ownerName = ownerName;
        this.vehicleType = vehicleType;
        this.entryTime = LocalDateTime.now().format(FORMATTER);
        this.assignedSlot = null;
    }

    public String getRegNo() {
        return regNo;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public String getEntryTime() {
        return entryTime;
    }

    public String getAssignedSlot() {
        return assignedSlot;
    }

    public void setAssignedSlot(String assignedSlot) {
        this.assignedSlot = assignedSlot;
    }

    @Override
    public String toString() {
        String slotInfo = (assignedSlot == null) ? "Waiting" : "Slot " + assignedSlot;
        return regNo + " | " + ownerName + " | " + vehicleType
                + " | Entry: " + entryTime + " | " + slotInfo;
    }
}
