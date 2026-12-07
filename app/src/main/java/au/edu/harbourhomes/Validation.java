package au.edu.harbourhomes;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Validation {
    public static final String[] STATES = {"Choose a state", "NSW", "VIC", "QLD", "WA", "SA", "TAS", "ACT", "NT"};
    public static final String[] TYPES = {"Any", "House", "Unit / apartment", "Land"};
    public static final String[] SUBURBS = {"Any", "Parramatta", "Newcastle", "Penrith", "Wollongong"};
    public static final String[] BEDS = {"Any", "1", "2", "3", "4+"};

    private Validation() {}

    public static Map<String, String> profile(CustomerData d) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (d.get("name").trim().isEmpty()) errors.put("name", "Enter a customer name.");
        String phone = d.get("phone").trim();
        String digits = phone.replaceAll("[^0-9]", "");
        if (!phone.matches("\\+?[0-9 ()-]+") || digits.length() < 8 || digits.length() > 15)
            errors.put("phone", "Enter a phone number with 8–15 digits.");
        if (!d.get("email").matches("^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)+$"))
            errors.put("email", "Enter an email such as alex@example.com.");
        if (!Arrays.asList(STATES).subList(1, STATES.length).contains(d.get("state")))
            errors.put("state", "Choose a state of registration.");
        String licence = d.get("licence");
        if (!licence.isEmpty() && !licence.matches("[A-Za-z0-9 -]{4,20}"))
            errors.put("licence", "Use 4–20 letters, digits, spaces or hyphens.");
        return errors;
    }

    public static int age(String date, LocalDate today) {
        try {
            LocalDate birth = LocalDate.parse(date);
            if (birth.isAfter(today) || birth.isBefore(today.minusYears(130))) return -1;
            return Period.between(birth, today).getYears();
        } catch (DateTimeParseException e) { return -1; }
    }

    public static Map<String, String> criteria(CustomerData d, int currentYear) {
        Map<String, String> errors = new LinkedHashMap<>();
        range(errors, d, "minPrice", "maxPrice", 0, 999999999L, "price");
        range(errors, d, "minArea", "maxArea", 0, 9999999L, "area");
        if (!d.get("type").equals("Land"))
            range(errors, d, "minYear", "maxYear", 1800, currentYear, "year");
        if (!Arrays.asList(TYPES).contains(d.get("type"))) errors.put("type", "Choose a property type.");
        if (!Arrays.asList(SUBURBS).contains(d.get("suburb"))) errors.put("suburb", "Choose a suburb.");
        if (!Arrays.asList(BEDS).contains(d.get("beds"))) errors.put("beds", "Choose a bedroom count.");
        return errors;
    }

    private static void range(Map<String, String> errors, CustomerData d,
                              String minKey, String maxKey, long floor, long ceiling, String label) {
        Long min = number(errors, minKey, d.get(minKey), floor, ceiling, label);
        Long max = number(errors, maxKey, d.get(maxKey), floor, ceiling, label);
        if (min != null && max != null && min > max)
            errors.put(maxKey, "Maximum " + label + " must be at least the minimum.");
    }

    private static Long number(Map<String, String> errors, String key, String value,
                               long floor, long ceiling, String label) {
        if (value.isEmpty()) return null;
        try {
            if (!value.matches("[0-9]+")) throw new NumberFormatException();
            long number = Long.parseLong(value);
            if (number < floor || number > ceiling) throw new NumberFormatException();
            return number;
        } catch (NumberFormatException e) {
            errors.put(key, "Enter a " + label + " from " + floor + " to " + ceiling + ".");
            return null;
        }
    }
}
