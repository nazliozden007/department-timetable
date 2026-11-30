import java.util.ArrayList;
import java.util.List;

public class Room {
    private String id;
    private String type;
    private int capacity;
    private List<TimeSlot> unavailableSlots;

    public Room(String id, String type, int capacity) {
        this.id = id;
        this.type = type;
        this.capacity = capacity;
        this.unavailableSlots = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getType() { return type; }
    public int getCapacity() { return capacity; }

    public boolean isAvailable(TimeSlot slot) {
        if (slot == null) {
            return false;
        }
        for (TimeSlot u : unavailableSlots) {
            if (u != null && u.overlapsWith(slot)) {
                return false;
            }
        }
        return true;
    }

    public boolean hasCapacityFor(Session s) {
        return capacity >= s.getExpectedStudents();
    }

    public boolean matchesType(Session s) {
        return type.equalsIgnoreCase(s.getRequiredRoomType());
    }

    public boolean isSuitableFor(Session s) {
        return hasCapacityFor(s) && matchesType(s);
    }
}