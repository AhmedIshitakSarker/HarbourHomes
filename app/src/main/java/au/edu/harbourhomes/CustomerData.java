package au.edu.harbourhomes;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/** Small session model. Only these allowlisted fields can travel between screens. */
public final class CustomerData {
    public static final String[] KEYS = {"name", "phone", "email", "address", "licence", "state",
            "dob", "registration", "category", "type", "suburb", "beds", "minPrice", "maxPrice",
            "minYear", "maxYear", "minArea", "maxArea", "notes", "propertyId"};
    private final Map<String, String> values = new LinkedHashMap<>();
    public boolean consent, research, partners, marketing;

    public CustomerData() {
        for (String key : KEYS) values.put(key, "");
        set("registration", LocalDate.now().toString());
        set("category", "Buy");
        resetFilters();
    }

    public String get(String key) { return values.getOrDefault(key, ""); }

    public void set(String key, String value) {
        if (!values.containsKey(key)) throw new IllegalArgumentException("Unknown customer field");
        values.put(key, value == null ? "" : value);
    }

    public CustomerData copy() {
        CustomerData copy = new CustomerData();
        for (String key : KEYS) copy.set(key, get(key));
        copy.consent = consent;
        copy.research = research;
        copy.partners = partners;
        copy.marketing = marketing;
        return copy;
    }

    public void resetFilters() {
        set("type", "Any");
        set("suburb", "Any");
        set("beds", "Any");
        for (String key : new String[]{"minPrice", "maxPrice", "minYear", "maxYear",
                "minArea", "maxArea", "notes", "propertyId"}) set(key, "");
    }

    public String filterSignature() {
        StringBuilder result = new StringBuilder(get("category"));
        for (String key : new String[]{"type", "suburb", "beds", "minPrice", "maxPrice",
                "minYear", "maxYear", "minArea", "maxArea"}) result.append('|').append(get(key));
        return result.toString();
    }
}
