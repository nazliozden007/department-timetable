import java.util.ArrayList;
import java.util.List;

public class Instructor {
    private String id;
    private String name;
    private List<String> unavailableSlots = new ArrayList<>();

    public Instructor(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public boolean isAvailable(String slot) {
        return !unavailableSlots.contains(slot);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
