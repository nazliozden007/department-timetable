import java.util.List;
import java.util.ArrayList;
        
public class Instructor {
    private String id;
    private String name;
    private List<TimeSlot> unavailableSlots;
    private List<String> preferences;

    public Instructor(String id, String name) {
        this.id = id;
        this.name = name;
        this.unavailableSlots = new ArrayList<>();
        this.preferences = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getName() { return name; }

    public boolean isAvailable(TimeSlot slot) {
        return true;
    }

    public boolean prefers(TimeSlot slot) {
        return true;
    }
}