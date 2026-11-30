public class TimeSlot {
    private String day;
    private int startHour;
    private int endHour;

    public TimeSlot(String day, int startHour, int endHour) {
        this.day = day;
        this.startHour = startHour;
        this.endHour = endHour;
    }

    public String getDay() { return day; }
    public int getStartHour() { return startHour; }
    public int getEndHour() { return endHour; }

    public boolean overlapsWith(TimeSlot other) {
        if (other == null) {
            return false;
        }
        return day.equalsIgnoreCase(other.day)
                && startHour < other.endHour
                && other.startHour < endHour;
    }

    public boolean isValidWorkingHours() {
        return startHour >= 9 && endHour <= 17 && startHour < endHour;
    }

    public boolean isWithinWorkingHours() {
        return isValidWorkingHours();
    }

    @Override
    public String toString() {
        return day + " " + startHour + ":00-" + endHour + ":00";
    }
}
