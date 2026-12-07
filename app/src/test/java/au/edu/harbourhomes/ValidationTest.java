package au.edu.harbourhomes;

import org.junit.Test;
import java.time.LocalDate;
import static org.junit.Assert.*;

public class ValidationTest {
    private CustomerData profile() {
        CustomerData d = new CustomerData();
        d.set("name", "Alex Demo"); d.set("phone", "+61 412 345 678");
        d.set("email", "alex@example.com"); d.set("state", "NSW");
        return d;
    }
    @Test public void optionalIdentityDetailsAreNotRequired() { assertTrue(Validation.profile(profile()).isEmpty()); }
    @Test public void rejectsMissingNameInvalidEmailAndPhone() {
        CustomerData d = profile(); d.set("name", " "); d.set("email", "alex@"); d.set("phone", "123");
        assertEquals(3, Validation.profile(d).size());
    }
    @Test public void rejectsAlphabeticPhoneEvenWhenEnoughDigits() {
        CustomerData d = profile(); d.set("phone", "0412345678abc");
        assertTrue(Validation.profile(d).containsKey("phone"));
    }
    @Test public void requiresStateSelection() {
        CustomerData d = profile(); d.set("state", "Choose a state");
        assertTrue(Validation.profile(d).containsKey("state"));
    }
    @Test public void computesAgeBeforeAndOnBirthday() {
        assertEquals(25, Validation.age("2000-12-08", LocalDate.of(2026, 12, 7)));
        assertEquals(26, Validation.age("2000-12-08", LocalDate.of(2026, 12, 8)));
    }
    @Test public void handlesLeapDayAndInvalidDates() {
        assertEquals(24, Validation.age("2000-02-29", LocalDate.of(2025, 2, 28)));
        assertEquals(25, Validation.age("2000-02-29", LocalDate.of(2025, 3, 1)));
        assertEquals(-1, Validation.age("2001-02-29", LocalDate.of(2026, 1, 1)));
        assertEquals(-1, Validation.age("2027-01-01", LocalDate.of(2026, 1, 1)));
    }
    @Test public void rejectsReversedRangesAndOverflow() {
        CustomerData d = new CustomerData();
        d.set("minPrice", "900000"); d.set("maxPrice", "500000");
        d.set("maxArea", "99999999999999999999999999");
        assertTrue(Validation.criteria(d, 2026).containsKey("maxPrice"));
        assertTrue(Validation.criteria(d, 2026).containsKey("maxArea"));
    }
    @Test public void rejectsFutureBuildYear() {
        CustomerData d = new CustomerData(); d.set("maxYear", "2027");
        assertTrue(Validation.criteria(d, 2026).containsKey("maxYear"));
    }
    @Test public void landIgnoresIrrelevantBuildingYear() {
        CustomerData d = new CustomerData(); d.set("type", "Land"); d.set("minYear", "3000");
        assertTrue(Validation.criteria(d, 2026).isEmpty());
    }
    @Test public void editSnapshotDoesNotChangeWithDraft() {
        CustomerData original = profile(); CustomerData draft = original.copy();
        draft.set("name", "Changed");
        assertEquals("Alex Demo", original.get("name"));
    }
}
