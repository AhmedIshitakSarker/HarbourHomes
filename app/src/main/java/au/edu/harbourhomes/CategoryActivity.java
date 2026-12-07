package au.edu.harbourhomes;

import android.widget.RadioGroup;

public final class CategoryActivity extends BaseActivity {
    @Override protected int step() { return 3; }
    @Override protected int layout() { return R.layout.screen_category; }
    @Override protected int title() { return R.string.category_title; }
    @Override protected int subtitle() { return R.string.category_subtitle; }
    @Override protected void bind() {
        ((RadioGroup) findViewById(R.id.category_group)).check(data.get("category").equals("Rent")
                ? R.id.category_rent : data.get("category").equals("Sell") ? R.id.category_sell : R.id.category_buy);
    }
    @Override protected void capture() {
        int selected = ((RadioGroup) findViewById(R.id.category_group)).getCheckedRadioButtonId();
        String category = selected == R.id.category_rent ? "Rent" : selected == R.id.category_sell ? "Sell" : "Buy";
        if (!category.equals(data.get("category"))) {
            // Purchase prices and weekly rent are different units; do not reuse an old budget.
            data.set("minPrice", ""); data.set("maxPrice", ""); data.set("propertyId", "");
        }
        data.set("category", category);
    }
    @Override protected void next() {
        capture();
        go(4, editing, original);
    }
}
