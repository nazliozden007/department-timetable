import java.util.ArrayList;
import java.util.List;

public class TimeSlot {
    public static final String[] DAYS = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};

    private String day;
    private int startHour;
    private int endHour;

    public TimeSlot(String day, int startHour, int endHour) {
        this.day = normalizeDay(day);
        this.startHour = startHour;
        this.endHour = endHour;
    }

    /** Returns "Monday" for "monday"; unknown names are returned unchanged. */
    private static String normalizeDay(String day) {
        for (String d : DAYS) {
            if (d.equalsIgnoreCase(day.trim())) {
                return d;
            }
        }
        return day.trim();
    }

    public String getDay() { return day; }
    public int getStartHour() { return startHour; }
    public int getEndHour() { return endHour; }

    public int getDayIndex() {
        for (int i = 0; i < DAYS.length; i++) {
            if (DAYS[i].equals(day)) {
                return i;
            }
        }
        return -1;
    }

    public boolean overlapsWith(TimeSlot other) {
        return other != null && day.equals(other.day)
                && startHour < other.endHour && other.startHour < endHour;
    }

    /** True if this slot lies completely inside the other slot. */
    public boolean isInside(TimeSlot other) {
        return day.equals(other.day) && startHour >= other.startHour && endHour <= other.endHour;
    }

    public boolean isValidWorkingHours() {
        return getDayIndex() >= 0 && startHour >= 9 && endHour <= 17 && startHour < endHour;
    }

    /** Parses one slot written as "Monday 09:00-12:00"; returns null if it is invalid. */
    public static TimeSlot parse(String text) {
        String[] p = text.trim().split("\\s+|-");
        if (p.length != 3) {
            return null;
        }
        int start = parseHour(p[1]);
        int end = parseHour(p[2]);
        TimeSlot slot = new TimeSlot(p[0], start, end);
        return slot.isValidWorkingHours() ? slot : null;
    }

    /** Parses "HH:00" or "HH". Only full hours are accepted; returns -1 otherwise. */
    public static int parseHour(String text) {
        String t = text.trim();
        if (t.endsWith(":00")) {
            t = t.substring(0, t.length() - 3);
        }
        try {
            return Integer.parseInt(t);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** Parses a list separated by ';'. Invalid parts are reported in errors. */
    public static List<TimeSlot> parseList(String text, List<String> errors) {
        List<TimeSlot> result = new ArrayList<>();
        for (String part : text.split(";")) {
            if (part.isBlank()) {
                continue;
            }
            TimeSlot slot = parse(part);
            if (slot == null) {
                errors.add(part.trim());
            } else {
                result.add(slot);
            }
        }
        return result;
    }

    @Override
    public String toString() {
        return String.format("%s %02d:00-%02d:00", day, startHour, endHour);
    }
}
