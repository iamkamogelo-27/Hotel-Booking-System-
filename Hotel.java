import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

/**
 * The hotel keeps track of all rooms and bookings and contains the main logic.
 */
public class Hotel {
    private String name;
    private ArrayList<Room> rooms = new ArrayList<>();
    private ArrayList<Booking> bookings = new ArrayList<>();
    private int nextBookingId = 1;
    private BookingStorage storage = new BookingStorage("bookings.csv");

    public Hotel(String name) {
        this.name = name;
    }

    public String getName() { return name; }

    public void addRoom(Room room) {
        rooms.add(room);
    }

    // Loads bookings saved in an earlier run. Call this after the rooms have been added.
    public void loadSavedBookings() {
        bookings = storage.load(rooms);
        nextBookingId = Math.max(1, storage.getSavedNextId());
        for (Booking booking : bookings) {
            if (booking.getId() >= nextBookingId) {
                nextBookingId = booking.getId() + 1;    // keep booking numbers unique
            }
        }
        if (!bookings.isEmpty()) {
            System.out.println(bookings.size() + " saved booking(s) loaded.");
        }
    }

    // Print every room with its type and price
    public void showAllRooms() {
        System.out.println("\n--- All rooms ---");
        for (Room room : rooms) {
            System.out.println(room);
        }
    }

    // A room is free if none of its bookings overlap with the requested dates
    private boolean isRoomFree(Room room, LocalDate checkIn, LocalDate checkOut) {
        for (Booking booking : bookings) {
            if (booking.getRoom() == room && booking.overlaps(checkIn, checkOut)) {
                return false;
            }
        }
        return true;
    }

    // Print the rooms that are free for the dates. Returns true if there is at least one.
    public boolean showAvailableRooms(LocalDate checkIn, LocalDate checkOut) {
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        System.out.println("\n--- Rooms available from " + checkIn + " to " + checkOut
                + " (" + nights + " night(s)) ---");

        boolean found = false;
        for (Room room : rooms) {
            if (isRoomFree(room, checkIn, checkOut)) {
                System.out.printf("%s | Total: R%.2f%n", room, room.getPricePerNight() * nights);
                found = true;
            }
        }
        if (!found) {
            System.out.println("Sorry, no rooms are available for those dates.");
        }
        return found;
    }

    // Look up a room by its number. Returns null if it does not exist.
    private Room findRoom(int roomNumber) {
        for (Room room : rooms) {
            if (room.getRoomNumber() == roomNumber) {
                return room;
            }
        }
        return null;
    }

    // Look up a booking by its id. Returns null if it does not exist.
    private Booking findBooking(int bookingId) {
        for (Booking booking : bookings) {
            if (booking.getId() == bookingId) {
                return booking;
            }
        }
        return null;
    }

    /**
     * Checks that the room exists and is free for the dates. Prints the reason if it is not.
     */
    public boolean isRoomBookable(int roomNumber, LocalDate checkIn, LocalDate checkOut) {
        Room room = findRoom(roomNumber);

        if (room == null) {
            System.out.println("Room " + roomNumber + " does not exist.");
            return false;
        }
        if (!isRoomFree(room, checkIn, checkOut)) {
            System.out.println("Room " + roomNumber + " is not available for those dates.");
            return false;
        }
        return true;
    }

    /**
     * Try to book a room. Returns the new Booking, or null (after printing why) if it failed.
     */
    public Booking bookRoom(Guest guest, int roomNumber, LocalDate checkIn, LocalDate checkOut) {
        if (!checkOut.isAfter(checkIn)) {
            System.out.println("The check-out date must be after the check-in date.");
            return null;
        }
        if (!isRoomBookable(roomNumber, checkIn, checkOut)) {
            return null;
        }

        Room room = findRoom(roomNumber);
        Booking booking = new Booking(nextBookingId, guest, room, checkIn, checkOut);
        nextBookingId++;
        bookings.add(booking);
        storage.save(bookings, nextBookingId);      // keep the bookings in the file
        return booking;
    }

    /**
     * Cancel a booking, which frees the room for those dates. Returns true if it worked.
     */
    public boolean cancelBooking(int bookingId) {
        Booking booking = findBooking(bookingId);

        if (booking == null) {
            System.out.println("Booking #" + bookingId + " was not found.");
            return false;
        }

        bookings.remove(booking);
        storage.save(bookings, nextBookingId);
        return true;
    }

    // Show all bookings, earliest check-in first
    public void showBookings() {
        System.out.println("\n--- Current bookings ---");
        if (bookings.isEmpty()) {
            System.out.println("There are no bookings yet.");
            return;
        }

        ArrayList<Booking> sorted = new ArrayList<>(bookings);
        sorted.sort((a, b) -> a.getCheckIn().compareTo(b.getCheckIn()));
        for (Booking booking : sorted) {
            System.out.println(booking);
        }
    }

    // Show the bookings whose guest name contains the search text (ignores capitals)
    public void findBookingsByGuest(String searchText) {
        System.out.println("\n--- Bookings matching \"" + searchText + "\" ---");
        boolean found = false;
        for (Booking booking : bookings) {
            if (booking.getGuest().getName().toLowerCase().contains(searchText.toLowerCase())) {
                System.out.println(booking);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No bookings found for that name.");
        }
    }
}
