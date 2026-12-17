import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * A booking links one guest to one room between a check-in and a check-out date.
 */
public class Booking {
    private int id;
    private Guest guest;
    private Room room;
    private LocalDate checkIn;
    private LocalDate checkOut;

    public Booking(int id, Guest guest, Room room, LocalDate checkIn, LocalDate checkOut) {
        this.id = id;
        this.guest = guest;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
    }

    public int getId() { return id; }
    public Guest getGuest() { return guest; }
    public Room getRoom() { return room; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }

    // Number of nights between check-in and check-out
    public long getNights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    // Total cost = price per night x number of nights
    public double getTotalCost() {
        return room.getPricePerNight() * getNights();
    }

    // True if this booking clashes with the given dates.
    // Check-out day is free, so a new guest may check in on the day another one leaves.
    public boolean overlaps(LocalDate otherCheckIn, LocalDate otherCheckOut) {
        return otherCheckIn.isBefore(checkOut) && otherCheckOut.isAfter(checkIn);
    }

    @Override
    public String toString() {
        return String.format("Booking #%d | %s | Room %d (%s) | %s to %s (%d night(s)) | Total: R%.2f",
                id, guest, room.getRoomNumber(), room.getType(),
                checkIn, checkOut, getNights(), getTotalCost());
    }
}
