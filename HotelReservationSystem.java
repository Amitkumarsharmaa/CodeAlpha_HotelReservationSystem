import java.io.*;
import java.util.*;

public class HotelReservationSystem {

    // === Room Class ===
    static class Room implements Serializable {
        private int roomNumber;
        private String type; // Standard, Deluxe, Suite
        private boolean isAvailable = true;

        public Room(int roomNumber, String type) {
            this.roomNumber = roomNumber;
            this.type = type;
        }

        public int getRoomNumber() { return roomNumber; }
        public String getType() { return type; }
        public boolean isAvailable() { return isAvailable; }
        public void setAvailable(boolean available) { isAvailable = available; }

        @Override
        public String toString() {
            return "Room " + roomNumber + " (" + type + ") - " + (isAvailable ? "Available" : "Booked");
        }
    }

    // === Booking Class ===
    static class Booking implements Serializable {
        private String customerName;
        private int roomNumber;
        private String roomType;
        private String bookingId;

        public Booking(String customerName, int roomNumber, String roomType) {
            this.customerName = customerName;
            this.roomNumber = roomNumber;
            this.roomType = roomType;
            this.bookingId = UUID.randomUUID().toString().substring(0, 8);
        }

        public String getBookingId() { return bookingId; }
        public int getRoomNumber() { return roomNumber; }

        @Override
        public String toString() {
            return "Booking ID: " + bookingId +
                    "\nCustomer: " + customerName +
                    "\nRoom: " + roomNumber + " (" + roomType + ")";
        }
    }

    // === Hotel Manager Class ===
    static class HotelManager {
        private List<Room> rooms;
        private List<Booking> bookings;
        private final String ROOMS_FILE = "rooms.dat";
        private final String BOOKINGS_FILE = "bookings.dat";

        public HotelManager() {
            rooms = loadRooms();
            bookings = loadBookings();
        }

        // --- Room Management ---
        public void showAvailableRooms() {
            System.out.println("\nAvailable Rooms:");
            for (Room room : rooms) {
                if (room.isAvailable()) {
                    System.out.println(room);
                }
            }
        }

        public Room findAvailableRoom(String type) {
            for (Room room : rooms) {
                if (room.getType().equalsIgnoreCase(type) && room.isAvailable()) {
                    return room;
                }
            }
            return null;
        }

        // --- Booking Management ---
        public Booking bookRoom(String customerName, String roomType) {
            Room room = findAvailableRoom(roomType);
            if (room == null) {
                System.out.println(" No available rooms of type: " + roomType);
                return null;
            }
            room.setAvailable(false);
            Booking booking = new Booking(customerName, room.getRoomNumber(), roomType);
            bookings.add(booking);
            saveData();
            System.out.println(" Booking successful!");
            System.out.println(booking);
            return booking;
        }

        public void cancelBooking(String bookingId) {
            Booking found = null;
            for (Booking b : bookings) {
                if (b.getBookingId().equalsIgnoreCase(bookingId)) {
                    found = b;
                    break;
                }
            }
            if (found != null) {
                for (Room room : rooms) {
                    if (room.getRoomNumber() == found.getRoomNumber()) {
                        room.setAvailable(true);
                        break;
                    }
                }
                bookings.remove(found);
                saveData();
                System.out.println(" Booking cancelled successfully.");
            } else {
                System.out.println(" Booking ID not found.");
            }
        }

        public void viewBookings() {
            if (bookings.isEmpty()) {
                System.out.println("No bookings yet.");
                return;
            }
            System.out.println("\n Current Bookings:");
            for (Booking booking : bookings) {
                System.out.println(booking + "\n");
            }
        }

        // --- File I/O ---
        private void saveData() {
            try (ObjectOutputStream oos1 = new ObjectOutputStream(new FileOutputStream(ROOMS_FILE));
                 ObjectOutputStream oos2 = new ObjectOutputStream(new FileOutputStream(BOOKINGS_FILE))) {
                oos1.writeObject(rooms);
                oos2.writeObject(bookings);
            } catch (IOException e) {
                System.out.println("Error saving data.");
            }
        }

        @SuppressWarnings("unchecked")
        private List<Room> loadRooms() {
            File file = new File(ROOMS_FILE);
            if (!file.exists()) {
                return createDefaultRooms();
            }
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                return (List<Room>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                return createDefaultRooms();
            }
        }

        private List<Room> createDefaultRooms() {
            List<Room> defaultRooms = new ArrayList<>();
            for (int i = 1; i <= 5; i++) defaultRooms.add(new Room(i, "Standard"));
            for (int i = 6; i <= 8; i++) defaultRooms.add(new Room(i, "Deluxe"));
            for (int i = 9; i <= 10; i++) defaultRooms.add(new Room(i, "Suite"));
            return defaultRooms;
        }

        @SuppressWarnings("unchecked")
        private List<Booking> loadBookings() {
            File file = new File(BOOKINGS_FILE);
            if (!file.exists()) return new ArrayList<>();
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                return (List<Booking>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                return new ArrayList<>();
            }
        }
    }

    // === Main Application ===
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        HotelManager manager = new HotelManager();

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> manager.showAvailableRooms();
                case "2" -> {
                    System.out.print("Enter your name: ");
                    String name = scanner.nextLine();
                    System.out.print("Room type (Standard/Deluxe/Suite): ");
                    String type = scanner.nextLine();
                    manager.bookRoom(name, type);
                }
                case "3" -> {
                    System.out.print("Enter Booking ID to cancel: ");
                    String id = scanner.nextLine();
                    manager.cancelBooking(id);
                }
                case "4" -> manager.viewBookings();
                case "5" -> simulatePayment(scanner);
                case "0" -> {
                    System.out.println(" Exiting system. Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n===  Hotel Reservation System ===");
        System.out.println("1. View Available Rooms");
        System.out.println("2. Book a Room");
        System.out.println("3. Cancel a Booking");
        System.out.println("4. View All Bookings");
        System.out.println("5. Simulate Payment");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private static void simulatePayment(Scanner scanner) {
        System.out.print("Enter amount to pay: $");
        String amount = scanner.nextLine();
        System.out.println(" Processing payment of $" + amount + "...");
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("Payment successful!");
    }
}
