package au.edu.harbourhomes;

import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class PropertyRepositoryTest {
    @Test public void separatesRentalAndSalePrices() {
        CustomerData d = new CustomerData();
        assertEquals(12, PropertyRepository.matching(d).size());
        for (Property p : PropertyRepository.matching(d)) assertFalse(p.rental);
        d.set("category", "Rent");
        assertEquals(12, PropertyRepository.matching(d).size());
        for (Property p : PropertyRepository.matching(d)) assertTrue(p.rental);
    }
    @Test public void sellShowsSaleComparables() {
        CustomerData d = new CustomerData(); d.set("category", "Sell");
        for (Property p : PropertyRepository.matching(d)) assertFalse(p.rental);
    }
    @Test public void combinesAllRelevantFiltersAndIncludesBoundaries() {
        CustomerData d = new CustomerData();
        d.set("type", "House"); d.set("suburb", "Parramatta"); d.set("beds", "3");
        d.set("minPrice", "850000"); d.set("maxPrice", "850000");
        d.set("minYear", "1998"); d.set("maxYear", "1998");
        d.set("minArea", "450"); d.set("maxArea", "450");
        List<Property> results = PropertyRepository.matching(d);
        assertEquals(1, results.size()); assertEquals("p-0-0-0", results.get(0).id);
    }
    @Test public void supportsEmptyResultsAndInvalidInputWithoutCrashing() {
        CustomerData d = new CustomerData(); d.set("maxPrice", "1");
        assertTrue(PropertyRepository.matching(d).isEmpty());
        d.set("maxPrice", "not a number");
        assertTrue(PropertyRepository.matching(d).isEmpty());
    }
    @Test public void exactBedroomsExcludeLandFromAnyType() {
        CustomerData d = new CustomerData(); d.set("beds", "2");
        assertEquals(2, PropertyRepository.matching(d).size());
        for (Property p : PropertyRepository.matching(d)) assertEquals(2, p.bedrooms);
    }
    @Test public void landIgnoresBedroomAndYearFilters() {
        CustomerData d = new CustomerData(); d.set("type", "Land");
        d.set("beds", "4+"); d.set("minYear", "2025");
        assertEquals(4, PropertyRepository.matching(d).size());
    }
    @Test public void stalePropertySelectionIsRejectedAfterFilterChanges() {
        CustomerData d = new CustomerData(); d.set("propertyId", "p-0-0-0");
        assertTrue(PropertyRepository.selectedMatches(d));
        d.set("category", "Rent");
        assertFalse(PropertyRepository.selectedMatches(d));
    }
    @Test public void notesDoNotChangeMatchingAndResetClearsSelection() {
        CustomerData d = new CustomerData(); d.set("notes", "Need a garden"); d.set("propertyId", "p-0-0-0");
        assertEquals(12, PropertyRepository.matching(d).size());
        d.resetFilters(); assertEquals("", d.get("propertyId"));
    }
}
