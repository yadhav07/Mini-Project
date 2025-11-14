import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Main {
    static class Bus {
        private String busId;
        private String origin;
        private String destination;
        private String departureTime;
        private String arrivalTime;
        public String getBusId() { return busId; }
        public void setBusId(String busId) { this.busId = busId; }
        public String getOrigin() { return origin; }
        public void setOrigin(String origin) { this.origin = origin; }
        public String getDestination() { return destination; }
        public void setDestination(String destination) { this.destination = destination; }
        public String getDepartureTime() { return departureTime; }
        public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }
        public String getArrivalTime() { return arrivalTime; }
        public void setArrivalTime(String arrivalTime) { this.arrivalTime = arrivalTime; }


        public String toString() {
            return String.format("ID: %-7s | From: %-18s | To: %-18s | Departs: %-9s | Arrives: %s",
                    busId, origin, destination, departureTime, arrivalTime);
        }
    }

    private static void displayBuses(List<Bus> buses, String header) {
        if (buses.isEmpty()) {
            System.out.println("No buses found for the specified criteria.");
        } else {
            System.out.println(header);
            buses.forEach(System.out::println);
        }
    }


    private static String convertTo24HourFormat(String time12h) {
        try {
            String formattedTime = time12h.toUpperCase()
                    .replace("AM", " AM")
                    .replace("PM", " PM")
                    .replace("  ", " "); // Fix double spaces if any

            String[] parts = formattedTime.split("[: ]");
            int hour = Integer.parseInt(parts[0]);
            int minute = Integer.parseInt(parts[1]);
            String ampm = parts[2];

            if (ampm.equals("PM") && hour != 12) {
                hour += 12;
            }
            if (ampm.equals("AM") && hour == 12) {
                hour = 0;
            }
            return String.format("%02d:%02d", hour, minute);
        } catch (Exception e) {
            return "99:99";
        }
    }


    public static void main(String[] args) {

        BusRepository repository = new BusRepository();

        repository.createBusTable();

        List<Bus> allBuses = repository.getAllBuses();

        Scanner scanner = new Scanner(System.in);

        if (allBuses.isEmpty()) {
            System.out.println("No bus data found in the database. Exiting.");
            scanner.close();
            return;
        }

        while (true) {
            System.out.println("\n--- Bus Time Tracking System ---");
            System.out.println("1. Search by Origin & Destination");
            System.out.println("2. Search by Origin");
            System.out.println("3. Search by Destination");
            System.out.println("4. Search by Departure Time (5:30AM - 9PM only)");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1": {
                    System.out.print("Enter origin: ");
                    String origin = scanner.nextLine().trim();
                    System.out.print("Enter destination: ");
                    String destination = scanner.nextLine().trim();

                    if (origin.isEmpty() || destination.isEmpty()) {
                        System.out.println("Error: Both origin and destination are required.");
                        continue;
                    }

                    List<Bus> foundBuses = allBuses.stream()
                            .filter(bus -> bus.getOrigin().equalsIgnoreCase(origin) && bus.getDestination().equalsIgnoreCase(destination))
                            .collect(Collectors.toList());
                    displayBuses(foundBuses, "\n--- Buses for Origin '" + origin + "' and Destination '" + destination + "' ---");
                    break;
                }
                case "2": {
                    System.out.print("Enter origin: ");
                    String origin = scanner.nextLine().trim();

                    if (origin.isEmpty()) {
                        System.out.println("Error: Origin cannot be empty.");
                        continue;
                    }

                    List<Bus> foundBuses = allBuses.stream()
                            .filter(bus -> bus.getOrigin().equalsIgnoreCase(origin))
                            .collect(Collectors.toList());
                    displayBuses(foundBuses, "\n--- Buses from origin '" + origin + "' ---");
                    break;
                }
                case "3": {
                    System.out.print("Enter destination: ");
                    String destination = scanner.nextLine().trim();

                    if (destination.isEmpty()) {
                        System.out.println("Error: Destination cannot be empty.");
                        continue;
                    }

                    List<Bus> foundBuses = allBuses.stream()
                            .filter(bus -> bus.getDestination().equalsIgnoreCase(destination))
                            .collect(Collectors.toList());
                    displayBuses(foundBuses, "\n--- Buses to destination '" + destination + "' ---");
                    break;
                }
                case "4": {
                    System.out.print("Enter departure time (between 05:30 AM and 09:00 PM): ");
                    String timeInput = scanner.nextLine().trim().toUpperCase();

                    if (!timeInput.matches("^(0[1-9]|1[0-2]):[0-5][0-9]\\s*(AM|PM)$")) {
                        System.out.println("Error: Invalid time format. Please use HH:mm AM/PM.");
                        continue;
                    }

                    String time24h = convertTo24HourFormat(timeInput);

                    String startTime = "05:30";
                    String endTime = "21:00";

                    if (time24h.compareTo(startTime) < 0 || time24h.compareTo(endTime) > 0) {
                        System.out.println("Error: Search is only available for times between 05:30 AM and 09:00 PM.");
                        continue;
                    }

                    List<Bus> foundBuses = allBuses.stream()
                            .filter(bus -> convertTo24HourFormat(bus.getDepartureTime()).compareTo(time24h) >= 0)
                            .collect(Collectors.toList());
                    displayBuses(foundBuses, "\n--- Buses departing at or after " + timeInput + " ---");
                    break;
                }


                case "5": {
                    System.out.println("Exiting application. Goodbye!");
                    scanner.close();
                    return;
                }


                default:

                    System.out.println("Invalid choice. Please enter a number from 1 to 5.");
            }
        }
    }
}