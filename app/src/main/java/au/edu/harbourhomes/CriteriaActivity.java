package au.edu.harbourhomes;

import android.view.View;
import android.widget.AdapterView;
import android.widget.Spinner;
import android.widget.TextView;
import java.time.LocalDate;

public final class CriteriaActivity extends BaseActivity {
    @Override protected int step() { return 4; }
    @Override protected int layout() { return R.layout.screen_criteria; }
    @Override protected int title() { return R.string.criteria_title; }
    @Override protected int subtitle() { return R.string.criteria_subtitle; }
    @Override protected void bind() {
        spinner(R.id.property_type, "type", Validation.TYPES);
        spinner(R.id.suburb, "suburb", Validation.SUBURBS);
        spinner(R.id.bedrooms, "beds", Validation.BEDS);
        field(R.id.min_price, "minPrice"); field(R.id.max_price, "maxPrice");
        field(R.id.min_year, "minYear"); field(R.id.max_year, "maxYear");
        field(R.id.min_area, "minArea"); field(R.id.max_area, "maxArea"); field(R.id.notes, "notes");
        ((TextView) findViewById(R.id.budget_label)).setText(data.get("category").equals("Rent")
                ? R.string.budget_rent : data.get("category").equals("Sell") ? R.string.budget_sell : R.string.budget_buy);
        ((Spinner) findViewById(R.id.property_type)).setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { updateLand(); }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
        updateLand();
        findViewById(R.id.reset_filters).setOnClickListener(v -> {
            data.resetFilters();
            go(4, editing, original);
        });
    }
    private void updateLand() {
        boolean land = ((Spinner) findViewById(R.id.property_type)).getSelectedItem().equals("Land");
        for (int id : new int[]{R.id.bedrooms, R.id.min_year_box, R.id.max_year_box}) findViewById(id).setEnabled(!land);
    }
    @Override protected void capture() {
        String before = data.filterSignature();
        super.capture();
        if (!before.equals(data.filterSignature())) data.set("propertyId", "");
    }
    @Override protected void next() {
        capture();
        if (showErrors(Validation.criteria(data, LocalDate.now().getYear()))) go(5, editing, original);
    }
}
