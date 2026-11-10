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
        return false;
    }

    public boolean isValidWorkingHours() {
        return startHour >= 9 && endHour <= 17;
    }

    public boolean isWithinWorkingHours() {
        return isValidWorkingHours();
    }
}
