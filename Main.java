import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Scanner;

/**
 * Hotel Room Booking System: a console program with a simple menu.
 */
public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final int MAX_NIGHTS = 30;          // longest stay allowed
    private static final int MAX_DAYS_AHEAD = 365;     // how far ahead a stay may start

    public static void main(String[] args) {
        Hotel hotel = new Hotel("Sunrise Hotel");

        // Sample rooms so the program has something to show
        hotel.addRoom(new Room(101, "Single", 650.00));
        hotel.addRoom(new Room(102, "Single", 650.00));
        hotel.addRoom(new Room(201, "Double", 950.00));
        hotel.addRoom(new Room(202, "Double", 950.00));
        hotel.addRoom(new Room(301, "Suite", 1800.00));

        System.out.println("Welcome to the " + hotel.getName() + " booking system!");
        hotel.loadSavedBookings();      // bring back bookings from earlier runs

        boolean running = true;
        while (running) {               // keeps the menu going until the user exits
            showMenu();
            int choice = readInt("Choose an option: ");

            switch (choice) {
                case 1:
                    hotel.showAllRooms();
                    break;
                case 2:
                    handleSearch(hotel);
                    break;
                case 3:
                    handleBooking(hotel);
                    break;
                case 4:
                    handleCancellation(hotel);
                    break;
                case 5:
                    hotel.showBookings();
                    break;
                case 6:
                    String name = readText("Enter the guest name to search for: ");
                    hotel.findBookingsByGuest(name);
                    break;
                case 7:
                    System.out.println("Thank you for using the booking system. Goodbye!");
                    running = false;    // ends the loop
                    break;
                default:
                    System.out.println("Invalid option. Please choose a number from 1 to 7.");
            }
        }
    }

    private static void showMenu() {
        System.out.println("\n===== MENU =====");
        System.out.println("1. View all rooms");
        System.out.println("2. Search available rooms by dates");
        System.out.println("3. Book a room");
        System.out.println("4. Cancel a booking");
        System.out.println("5. View all bookings");
        System.out.println("6. Find bookings by guest name");
        System.out.println("7. Exit");
    }

    // Ask for dates, then list the rooms that are free
    private static void handleSearch(Hotel hotel) {
        LocalDate[] stay = readStay();
        if (stay == null) {
            return;     // the user cancelled
        }
        hotel.showAvailableRooms(stay[0], stay[1]);
    }

    // Collects the dates and guest details, then asks the hotel to make the booking
    private static void handleBooking(Hotel hotel) {
        LocalDate[] stay = readStay();
        if (stay == null) {
            return;
        }
        LocalDate checkIn = stay[0];
        LocalDate checkOut = stay[1];

        if (!hotel.showAvailableRooms(checkIn, checkOut)) {
            return;     // nothing is free for those dates
        }

        int roomNumber = readInt("Enter the room number to book: ");
        if (!hotel.isRoomBookable(roomNumber, checkIn, checkOut)) {
            return;     // stop early with a clear message
        }

        String name = readName("Guest name: ");
        String phone = readPhone("Guest phone number: ");

        Booking booking = hotel.bookRoom(new Guest(name, phone), roomNumber, checkIn, checkOut);
        if (booking != null) {
            System.out.println("\nBooking confirmed!");
            System.out.println(booking);
        }
    }

    private static void handleCancellation(Hotel hotel) {
        hotel.showBookings();
        int bookingId = readInt("Enter the booking number to cancel: ");

        if (hotel.cancelBooking(bookingId)) {
            System.out.println("Booking #" + bookingId + " has been cancelled.");
        }
    }

    // Asks for check-in and check-out dates and checks them. Returns null if the user cancels.
    private static LocalDate[] readStay() {
        while (true) {
            LocalDate checkIn = readDate("Check-in date (yyyy-MM-dd, press Enter to cancel): ");
            if (checkIn == null) {
                return null;
            }
            if (checkIn.isBefore(LocalDate.now())) {
                System.out.println("The check-in date cannot be in the past.");
                continue;
            }
            if (checkIn.isAfter(LocalDate.now().plusDays(MAX_DAYS_AHEAD))) {
                System.out.println("Bookings can only be made up to " + MAX_DAYS_AHEAD + " days ahead.");
                continue;
            }

            LocalDate checkOut = readDate("Check-out date (yyyy-MM-dd, press Enter to cancel): ");
            if (checkOut == null) {
                return null;
            }
            if (!checkOut.isAfter(checkIn)) {
                System.out.println("The check-out date must be after the check-in date.");
                continue;
            }
            if (ChronoUnit.DAYS.between(checkIn, checkOut) > MAX_NIGHTS) {
                System.out.println("The longest stay allowed is " + MAX_NIGHTS + " nights.");
                continue;
            }

            return new LocalDate[] { checkIn, checkOut };
        }
    }

    // Keeps asking until the user types a valid date like 2027-01-15. Enter alone returns null.
    private static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = readLine();
            if (line.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(line);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use the format yyyy-MM-dd, for example 2027-01-15.");
            }
        }
    }

    // Keeps asking until the user types a whole number (no crash on bad input)
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = readLine();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // Keeps asking until the user types something that is not empty
    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = readLine();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("This field cannot be empty.");
        }
    }

    // Reads one line. If the input has run out (for example in an online compiler), exit politely.
    private static String readLine() {
        if (!scanner.hasNextLine()) {
            System.out.println("\nNo more input. Goodbye!");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    // Guest name: not empty, commas removed and extra spaces collapsed ("Ben,  Jones" -> "Ben Jones")
    private static String readName(String prompt) {
        while (true) {
            String name = readText(prompt).replace(",", " ").replaceAll("\\s+", " ").trim();
            if (!name.isEmpty()) {
                return name;
            }
            System.out.println("Please enter a valid name.");
        }
    }

    // Phone number: 7 to 15 digits, with an optional + at the start. Spaces and dashes are ignored.
    private static String readPhone(String prompt) {
        while (true) {
            String phone = readText(prompt).replace(" ", "").replace("-", "");
            if (phone.matches("\\+?[0-9]{7,15}")) {
                return phone;
            }
            System.out.println("Please enter a valid phone number (7 to 15 digits, for example 0821234567).");
        }
    }
}
