/**
 * A hotel room with a number, a type and a price.
 * Whether it is free depends on the dates, so the Hotel checks that using the bookings.
 */
public class Room {
    private int roomNumber;
    private String type;          // Single, Double or Suite
    private double pricePerNight;

    public Room(int roomNumber, String type, double pricePerNight) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.pricePerNight = pricePerNight;
    }

    public int getRoomNumber() { return roomNumber; }
    public String getType() { return type; }
    public double getPricePerNight() { return pricePerNight; }

    @Override
    public String toString() {
        return String.format("Room %d | %-6s | R%.2f per night", roomNumber, type, pricePerNight);
    }
}
