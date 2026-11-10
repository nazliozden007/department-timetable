public class Assignment {
    private Session session;
    private TimeSlot timeSlot;
    private Room room;

    public Assignment(Session session, TimeSlot timeSlot, Room room) {
        this.session = session;
        this.timeSlot = timeSlot;
        this.room = room;
    }

    public Session getSession() { return session; }
    public TimeSlot getTimeSlot() { return timeSlot; }
    public Room getRoom() { return room; }
}