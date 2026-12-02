import java.io.*;
import java.util.ArrayList;

public class Flight {

    private int id;
    private String airline;
    private String departure;
    private String destination;
    private String date;
    private String departureTime;
    private String arrivalTime;
    private double price;

    private static final String FILE_PATH = "data/flights.csv";

    // Constructor
    public Flight(int id, String airline, String departure,
                  String destination, String date,
                  String departureTime, String arrivalTime,
                  double price) {

        this.id = id;
        this.airline = airline;
        this.departure = departure;
        this.destination = destination;
        this.date = date;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.price = price;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getAirline() {
        return airline;
    }

    public String getDeparture() {
        return departure;
    }

    public String getDestination() {
        return destination;
    }

    public String getDate() {
        return date;
    }

    public String getDepartureTime() {
        return departureTime;
    }

    public String getArrivalTime() {
        return arrivalTime;
    }

    public double getPrice() {
        return price;
    }

    // Load flights from CSV
    public static ArrayList<Flight> loadFlights() {

        ArrayList<Flight> flights = new ArrayList<>();

        try (BufferedReader reader =
                new BufferedReader(new FileReader(FILE_PATH))) {

            String line;

            reader.readLine(); // Skip CSV header

            while ((line = reader.readLine()) != null) {

                if (line.isBlank()) {
                    continue;
                }

                String[] data = line.split(",");

                int id = Integer.parseInt(data[0]);
                String airline = data[1];
                String departure = data[2];
                String destination = data[3];
                String date = data[4];
                String departureTime = data[5];
                String arrivalTime = data[6];
                double price = Double.parseDouble(data[7]);

                flights.add(new Flight(id, airline, departure,
                        destination, date, departureTime,
                        arrivalTime, price));
            }

        } catch (IOException e) {
            throw new UncheckedIOException(
                "Error reading flights", e);
        }

        return flights;
    }
}