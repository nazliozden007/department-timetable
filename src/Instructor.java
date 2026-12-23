import java.util.ArrayList;
import java.util.List;

public class Instructor {
    private String id;
    private String name;
    private List<TimeSlot> unavailableSlots;
    private List<TimeSlot> preferredSlots;

    public Instructor(String id, String name) {
        this.id = id;
        this.name = name;
        this.unavailableSlots = new ArrayList<>();
        this.preferredSlots = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getName() { return name; }

    public void addUnavailableSlot(TimeSlot slot) { unavailableSlots.add(slot); }
    public void addPreferredSlot(TimeSlot slot) { preferredSlots.add(slot); }

    public boolean isAvailable(TimeSlot slot) {
        for (TimeSlot u : unavailableSlots) {
            if (u.overlapsWith(slot)) {
                return false;
            }
        }
        return true;
    }

    /** An instructor without preferences accepts every slot. */
    public boolean prefers(TimeSlot slot) {
        if (preferredSlots.isEmpty()) {
            return true;
        }
        for (TimeSlot p : preferredSlots) {
            if (slot.isInside(p)) {
                return true;
            }
        }
        return false;
    }
}
