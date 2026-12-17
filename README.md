# Hotel Booking System

A console-based hotel room booking application written in Java. The system allows guests to search available rooms, create and cancel bookings, view bookings, and find reservations by guest name. Bookings are stored in a local CSV file so they remain available between runs.

## Features

- View all available rooms and room types
- Search for rooms by check-in and check-out date
- Calculate the full booking cost based on the number of nights
- Create bookings with guest name and phone number
- Cancel bookings by booking number
- View all bookings sorted by check-in date
- Search bookings by guest name
- Save bookings to `bookings.csv`
- Load previously saved bookings automatically
- Validate dates, phone numbers, room availability, and stay length

## Room Types

| Room | Type | Price per night |
|---|---|---:|
| 101 | Single | R650.00 |
| 102 | Single | R650.00 |
| 201 | Double | R950.00 |
| 202 | Double | R950.00 |
| 301 | Suite | R1,800.00 |

## Requirements

- Java Development Kit (JDK) 8 or newer
- A terminal or command prompt

## Getting Started

1. Clone the repository:

   ```bash
   git clone https://github.com/iamkamogelo-27/Hotel-Booking-System-.git
   cd Hotel-Booking-System-
   ```

2. Compile the Java files:

   ```bash
   javac *.java
   ```

3. Run the application:

   ```bash
   java Main
   ```

## Using the Application

Choose an option from the numbered menu:

1. View all rooms
2. Search available rooms by dates
3. Book a room
4. Cancel a booking
5. View all bookings
6. Find bookings by guest name
7. Exit

Dates must use the `yyyy-MM-dd` format. Check-in cannot be in the past or more than 365 days ahead, check-out must occur after check-in, and stays cannot exceed 30 nights.

## Data Persistence

Booking details are saved in `bookings.csv` in the project directory. The file is created automatically after the first booking or cancellation and includes:

- Booking ID
- Guest name
- Guest phone number
- Room number
- Check-in date
- Check-out date
- Next booking ID

## Project Structure

| File | Purpose |
|---|---|
| `Main.java` | Console interface and menu handling |
| `Hotel.java` | Hotel, room, availability, and booking logic |
| `Room.java` | Room details and nightly pricing |
| `Guest.java` | Guest name and phone information |
| `Booking.java` | Booking details, duration, cost, and overlap checks |
| `BookingStorage.java` | CSV loading and saving |

## License

No license has been specified for this project.
