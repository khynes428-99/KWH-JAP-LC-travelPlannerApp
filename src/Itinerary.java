import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Locale;
import java.util.UUID;
import java.util.List;

public class Itinerary {

    private static final Path FILE_PATH = Path.of("data", "itineraries.csv");

    private final String id;
    private final String username;
    private final String destination;
    private final String flightId;
    private final String hotelId;
    private final String transportationId;
    private final String eventNameAndDate;
    private final int hotelNights;
    private final int transportationUnits;
    private final double totalCost;

    public Itinerary(String username, String destination, String flightId,
                     String hotelId, String transportationId,
                     String eventNameAndDate, int hotelNights,
                     int transportationUnits, double totalCost) {
        this.username = username;
        this.destination = destination;
        this.flightId = flightId;
        this.hotelId = hotelId;
        this.transportationId = transportationId;
        this.eventNameAndDate = eventNameAndDate;
        this.hotelNights = hotelNights;
        this.transportationUnits = transportationUnits;
        this.totalCost = totalCost;
        this.id = UUID.randomUUID().toString();
    }

    public Itinerary(String id, String username, String destination,
                 String flightId, String hotelId,
                 String transportationId, String eventNameAndDate,
                 int hotelNights, int transportationUnits,
                 double totalCost) {

    this.id = id;
    this.username = username;
    this.destination = destination;
    this.flightId = flightId;
    this.hotelId = hotelId;
    this.transportationId = transportationId;
    this.eventNameAndDate = eventNameAndDate;
    this.hotelNights = hotelNights;
    this.transportationUnits = transportationUnits;
    this.totalCost = totalCost;
}

    public static void saveItinerary(Itinerary itinerary) throws IOException {
        Files.createDirectories(FILE_PATH.getParent());
        boolean newFile = !Files.exists(FILE_PATH) || Files.size(FILE_PATH) == 0;

        try (BufferedWriter writer = Files.newBufferedWriter(FILE_PATH,
                StandardCharsets.UTF_8, StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {

            if (newFile) {
                writer.write("id,username,destination,flightId,hotelId,"
                        + "transportationId,eventNameAndDate,hotelNights,"
                        + "transportationUnits,totalCost");
                writer.newLine();
            }

            writer.write(String.join(",",
                    csv(itinerary.id),
                    csv(itinerary.username),
                    csv(itinerary.destination),
                    csv(itinerary.flightId),
                    csv(itinerary.hotelId),
                    csv(itinerary.transportationId),
                    csv(itinerary.eventNameAndDate),
                    String.valueOf(itinerary.hotelNights),
                    String.valueOf(itinerary.transportationUnits),
                    String.format(Locale.ROOT, "%.2f", itinerary.totalCost)));
            writer.newLine();
        }
    }
public static ArrayList<Itinerary> loadItineraries(String username)
        throws IOException {

    ArrayList<Itinerary> itineraries = new ArrayList<>();

    if (!Files.exists(FILE_PATH)) {
        return itineraries;
    }

    List<List<String>> rows = readCsv();

    // Skip the CSV header
    for (int i = 1; i < rows.size(); i++) {

        List<String> data = rows.get(i);

        if (data.size() != 10) {
            continue;
        }

        if (data.get(1).equals(username)) {

            Itinerary itinerary = new Itinerary(
                    data.get(0),
                    data.get(1),
                    data.get(2),
                    data.get(3),
                    data.get(4),
                    data.get(5),
                    data.get(6),
                    Integer.parseInt(data.get(7)),
                    Integer.parseInt(data.get(8)),
                    Double.parseDouble(data.get(9))
            );

            itineraries.add(itinerary);
        }
    }

    return itineraries;
}

public static void deleteItinerary(String id, String username)
        throws IOException {

    List<List<String>> rows = readCsv();

    if (rows.isEmpty()) {
        throw new IOException("No itineraries found.");
    }

    boolean found = false;

    try (BufferedWriter writer = Files.newBufferedWriter(
            FILE_PATH, StandardCharsets.UTF_8,
            StandardOpenOption.TRUNCATE_EXISTING)) {

        for (int i = 0; i < rows.size(); i++) {

            List<String> data = rows.get(i);

            if (i > 0 && data.size() == 10
                    && data.get(0).equals(id)
                    && data.get(1).equals(username)) {

                found = true;
                continue;
            }

            writer.write(String.join(",",
                    data.stream().map(Itinerary::csv).toList()));

            writer.newLine();
        }
    }

    if (!found) {
        throw new IOException("Itinerary not found.");
    }
}

public static void updateItinerary(Itinerary updated)
        throws IOException {

    List<List<String>> rows = readCsv();

    if (rows.isEmpty()) {
        throw new IOException("No itineraries found.");
    }

    boolean found = false;
    StringBuilder content = new StringBuilder();

    for (int i = 0; i < rows.size(); i++) {
        List<String> data = rows.get(i);

        // Find the itinerary belonging to this user
        if (i > 0 && data.size() == 10
                && data.get(0).equals(updated.id)
                && data.get(1).equals(updated.username)) {

            found = true;

            // Replace the old information with the updated information
            List<String> newData = new ArrayList<>();
            newData.add(updated.id);
            newData.add(updated.username);
            newData.add(updated.destination);
            newData.add(updated.flightId);
            newData.add(updated.hotelId);
            newData.add(updated.transportationId);
            newData.add(updated.eventNameAndDate);
            newData.add(String.valueOf(updated.hotelNights));
            newData.add(String.valueOf(updated.transportationUnits));
            newData.add(String.format(Locale.ROOT, "%.2f",
                    updated.totalCost));

            appendCsvRow(content, newData);

        } else {
            appendCsvRow(content, data);
        }
    }

    if (!found) {
        throw new IOException("Itinerary not found.");
    }

    Files.writeString(FILE_PATH, content.toString(),
            StandardCharsets.UTF_8,
            StandardOpenOption.TRUNCATE_EXISTING,
            StandardOpenOption.WRITE);
}

// Helper method to write a CSV row
private static void appendCsvRow(StringBuilder content,
                                 List<String> data) {

    for (int i = 0; i < data.size(); i++) {
        if (i > 0) {
            content.append(",");
        }

        content.append(csv(data.get(i)));
    }

    content.append(System.lineSeparator());
}


private static List<List<String>> readCsv() throws IOException {

    List<List<String>> rows = new ArrayList<>();

    String content = Files.readString(FILE_PATH, StandardCharsets.UTF_8);

    List<String> row = new ArrayList<>();
    StringBuilder field = new StringBuilder();

    boolean quoted = false;

    for (int i = 0; i < content.length(); i++) {

        char ch = content.charAt(i);

        if (ch == '"') {

            if (quoted && i + 1 < content.length()
                    && content.charAt(i + 1) == '"') {

                field.append('"');
                i++;

            } else {
                quoted = !quoted;
            }

        } else if (ch == ',' && !quoted) {

            row.add(field.toString());
            field.setLength(0);

        } else if ((ch == '\n' || ch == '\r') && !quoted) {

            if (ch == '\r' && i + 1 < content.length()
                    && content.charAt(i + 1) == '\n') {
                i++;
            }

            row.add(field.toString());
            rows.add(row);

            row = new ArrayList<>();
            field.setLength(0);

        } else {
            field.append(ch);
        }
    }

    if (quoted) {
        throw new IOException("Invalid CSV: unclosed quotation mark.");
    }

    if (field.length() > 0 || !row.isEmpty()) {
        row.add(field.toString());
        rows.add(row);
    }

    return rows;
}

    private static String csv(String value) {
        if (value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
    public String getId() {
    return id;
}

public String getUsername() {
    return username;
}

public String getDestination() {
    return destination;
}

public String getFlightId() {
    return flightId;
}

public String getHotelId() {
    return hotelId;
}

public String getTransportationId() {
    return transportationId;
}

public String getEventNameAndDate() {
    return eventNameAndDate;
}

public int getHotelNights() {
    return hotelNights;
}

public int getTransportationUnits() {
    return transportationUnits;
}

public double getTotalCost() {
    return totalCost;
}
}
