package src;

public class Room {
    private String roomId;
    private String roomType; // "Classroom" veya "Lab"
    private int capacity;

    public Room(String roomId, String roomType, int capacity) {
        this.roomId = roomId;
        this.roomType = roomType;
        this.capacity = capacity;
    }

    public String getRoomId() { return roomId; }
    public String getRoomType() { return roomType; }
    public int getCapacity() { return capacity; }
}