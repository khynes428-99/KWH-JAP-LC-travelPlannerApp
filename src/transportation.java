import java.io.*;
import java.util.ArrayList;

public class transportation {

    private int id;
    private String provider;
    private String type;
    private String location;
    private double price;
    private String priceUnit;

    private static final String FILE_PATH =
            "data/transportation.csv";

    public transportation(int id, String provider,
                          String type, String location,
                          double price, String priceUnit) {

        this.id = id;
        this.provider = provider;
        this.type = type;
        this.location = location;
        this.price = price;
        this.priceUnit = priceUnit;
    }

    public int getId() {
        return id;
    }

    public String getProvider() {
        return provider;
    }

    public String getType() {
        return type;
    }

    public String getLocation() {
        return location;
    }

    public double getPrice() {
        return price;
    }

    public String getPriceUnit() {
        return priceUnit;
    }

    public static ArrayList<transportation> loadTransportation() {

        ArrayList<transportation> transportationList =
                new ArrayList<>();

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
                String provider = data[1];
                String type = data[2];
                String location = data[3];
                double price = Double.parseDouble(data[4]);
                String priceUnit = data[5];

                transportationList.add(new transportation(
                        id, provider, type, location,
                        price, priceUnit));
            }

        } catch (IOException e) {

            throw new UncheckedIOException(
                    "Error reading transportation data", e);
        }

        return transportationList;
    }
}