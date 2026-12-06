import java.util.ArrayList;


import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Events {
    
    private String eventName;
    private String location;
    private String date;
    private String category;
    private double price;
    private String description;

    public Events(String eventName, String location, String date,
        String category, double price, String description){

            this.eventName = eventName;
            this.location = location;
            this.date = date;
            this.category = category;
            this.price = price;
            this.description = description;
        }

    public String getEventName() {
        return eventName;
    }

    public String getLocation() {
        return location;
    }

    public String getdate() {
        return date;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public String getDescription() {
        return description;
    }

public static ArrayList<Events> loadEvents() {

    ArrayList<Events> events = new ArrayList<>();

    try (BufferedReader reader =
            new BufferedReader(new FileReader("data/events.csv"))) {

        System.out.println("CSV file opened successfully!");

        String line;

        reader.readLine();

        while ((line = reader.readLine()) != null) {

            System.out.println("Reading: " + line);

            String[] data = line.split(",", -1);

            System.out.println("Columns found: " + data.length);

            if (data.length == 6) {

                Events event = new Events(
                    data[0].trim(),
                    data[1].trim(),
                    data[2].trim(),
                    data[3].trim(),
                    Double.parseDouble(data[4].trim()),
                    data[5].trim()
                );

                events.add(event);
            }
        }

        System.out.println("Total events loaded: " + events.size());

    } catch (IOException | NumberFormatException e) {
        System.out.println("Error loading events: " + e.getMessage());
    }

    return events;
}

}