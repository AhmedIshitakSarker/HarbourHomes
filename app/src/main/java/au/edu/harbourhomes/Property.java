package au.edu.harbourhomes;

import java.text.NumberFormat;
import java.util.Locale;

public final class Property {
    public final String id, title, type, suburb, address, description;
    public final boolean rental;
    public final int price, bedrooms, year, area, width, depth;

    public Property(String id, String title, String type, String suburb, String address,
                    boolean rental, int price, int bedrooms, int year, int width, int depth, String description) {
        this.id = id; this.title = title; this.type = type; this.suburb = suburb; this.address = address;
        this.rental = rental; this.price = price; this.bedrooms = bedrooms; this.year = year;
        this.width = width; this.depth = depth; this.area = width * depth; this.description = description;
    }

    public String priceLabel() {
        return NumberFormat.getCurrencyInstance(new Locale("en", "AU"))
                .format(price).replace(".00", "") + (rental ? " / week" : "");
    }

    public String details() {
        String building = type.equals("Land") ? "Vacant land" : bedrooms + " bedrooms · Built " + year;
        return type + " · " + building + "\n" + area + " m² · " + width + " × " + depth + " m";
    }
}
