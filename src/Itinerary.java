import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Locale;
import java.util.UUID;

public class Itinerary {

    private static final Path FILE_PATH = Path.of("data", "itineraries.csv");

    private final String id = UUID.randomUUID().toString();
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

    private static String csv(String value) {
        if (value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
