import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

/**
 * Saves bookings to a CSV file and loads them again, so they are kept between runs.
 * The first line stores the next booking number (nextId,5) so numbers are never reused.
 * Each booking line looks like: id,guestName,phone,roomNumber,checkIn,checkOut
 */
public class BookingStorage {
    private String fileName;
    private int savedNextId = 1;     // next booking number saved in the file

    public BookingStorage(String fileName) {
        this.fileName = fileName;
    }

    public int getSavedNextId() { return savedNextId; }

    public void save(ArrayList<Booking> bookings, int nextId) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writer.println("nextId," + nextId);
            for (Booking b : bookings) {
                writer.println(b.getId() + ","
                        + clean(b.getGuest().getName()) + ","
                        + clean(b.getGuest().getPhone()) + ","
                        + b.getRoom().getRoomNumber() + ","
                        + b.getCheckIn() + ","
                        + b.getCheckOut());
            }
        } catch (IOException | SecurityException e) {
            System.out.println("Warning: bookings could not be saved (" + e.getMessage() + ").");
        }
    }

    // Reads the saved bookings. Lines that cannot be understood are skipped.
    public ArrayList<Booking> load(ArrayList<Room> rooms) {
        ArrayList<Booking> loaded = new ArrayList<>();
        File file = new File(fileName);
        if (!file.exists()) {
            return loaded;       // first run: nothing saved yet
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                if (line.startsWith("nextId,")) {      // the counter line
                    try {
                        savedNextId = Integer.parseInt(line.substring(7).trim());
                    } catch (NumberFormatException e) {
                        // ignore a damaged counter; Hotel works it out from the bookings
                    }
                    continue;
                }
                Booking booking = parseLine(line, rooms);
                if (booking != null) {
                    loaded.add(booking);
                } else {
                    System.out.println("Skipped a saved booking that could not be read.");
                }
            }
        } catch (IOException | SecurityException e) {
            System.out.println("Warning: saved bookings could not be loaded (" + e.getMessage() + ").");
        }
        return loaded;
    }

    private Booking parseLine(String line, ArrayList<Room> rooms) {
        String[] parts = line.split(",", -1);
        if (parts.length != 6) {
            return null;
        }
        try {
            int id = Integer.parseInt(parts[0]);
            int roomNumber = Integer.parseInt(parts[3]);
            LocalDate checkIn = LocalDate.parse(parts[4]);
            LocalDate checkOut = LocalDate.parse(parts[5]);

            for (Room room : rooms) {
                if (room.getRoomNumber() == roomNumber) {
                    return new Booking(id, new Guest(parts[1], parts[2]), room, checkIn, checkOut);
                }
            }
            return null;         // the room no longer exists
        } catch (NumberFormatException | DateTimeParseException e) {
            return null;
        }
    }

    // Commas would break the CSV format, so replace them with spaces
    private String clean(String text) {
        return text.replace(",", " ");
    }
}
