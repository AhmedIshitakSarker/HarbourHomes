package au.edu.harbourhomes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class PropertyRepository {
    private PropertyRepository() {}

    /** Deterministic, fictional inventory. No remote service or personal data is used. */
    public static List<Property> all() {
        List<Property> items = new ArrayList<>();
        String[] suburbs = {"Parramatta", "Newcastle", "Penrith", "Wollongong"};
        for (int s = 0; s < suburbs.length; s++) {
            for (int type = 0; type < 3; type++) {
                for (int tenure = 0; tenure < 2; tenure++) {
                    boolean rental = tenure == 1;
                    String kind = Validation.TYPES[type + 1];
                    int beds = type == 2 ? 0 : (type == 0 ? 3 + s % 2 : 1 + s % 2);
                    int price = rental ? (type == 0 ? 650 : type == 1 ? 420 : 250) + 50 * s
                            : (type == 0 ? 850000 : type == 1 ? 520000 : 390000) + 75000 * s;
                    int width = type == 0 ? 15 : type == 1 ? 8 : 20;
                    int depth = type == 0 ? 30 + 2 * s : type == 1 ? 9 + s : 35 + 5 * s;
                    items.add(new Property("p-" + s + "-" + type + "-" + tenure,
                            type == 0 ? "The garden residence" : type == 1 ? "The light-filled apartment" : "Room to imagine",
                            kind, suburbs[s], (12 + s * 8 + type) + " Example Avenue",
                            rental, price, beds, type == 2 ? 0 : 1998 + s * 6 + type * 3, width, depth,
                            type == 0 ? "Space to grow, a sheltered garden and a welcoming family layout."
                            : type == 1 ? "A bright, easy-care home with a practical layout and room to unwind."
                            : "An open parcel for your next idea. Sample dimensions are illustrative."));
                }
            }
        }
        return Collections.unmodifiableList(items);
    }

    public static List<Property> matching(CustomerData d) {
        List<Property> matches = new ArrayList<>();
        if (!Validation.criteria(d, java.time.LocalDate.now().getYear()).isEmpty()) return matches;
        for (Property p : all()) {
            if (p.rental != d.get("category").equals("Rent")) continue;
            if (!d.get("type").equals("Any") && !d.get("type").equals(p.type)) continue;
            if (!d.get("suburb").equals("Any") && !d.get("suburb").equals(p.suburb)) continue;
            if (!between(p.price, d.get("minPrice"), d.get("maxPrice"))) continue;
            if (!between(p.area, d.get("minArea"), d.get("maxArea"))) continue;
            if (!p.type.equals("Land")) {
                String beds = d.get("beds");
                if (beds.equals("4+") && p.bedrooms < 4) continue;
                if (!beds.equals("Any") && !beds.equals("4+") && p.bedrooms != Integer.parseInt(beds)) continue;
                if (!between(p.year, d.get("minYear"), d.get("maxYear"))) continue;
            } else if (!d.get("type").equals("Land") &&
                    (!d.get("beds").equals("Any") || !d.get("minYear").isEmpty() || !d.get("maxYear").isEmpty())) continue;
            matches.add(p);
        }
        return matches;
    }

    private static boolean between(long value, String min, String max) {
        return (min.isEmpty() || value >= Long.parseLong(min)) &&
                (max.isEmpty() || value <= Long.parseLong(max));
    }

    public static Property find(String id) {
        for (Property p : all()) if (p.id.equals(id)) return p;
        return null;
    }

    public static boolean selectedMatches(CustomerData data) {
        for (Property p : matching(data)) if (p.id.equals(data.get("propertyId"))) return true;
        return false;
    }
}
