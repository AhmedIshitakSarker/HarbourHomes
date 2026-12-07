package au.edu.harbourhomes;

import android.content.res.ColorStateList;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ListingsActivity extends BaseActivity {
    private final Map<String, MaterialButton> buttons = new LinkedHashMap<>();
    private final Map<String, MaterialCardView> cards = new LinkedHashMap<>();
    @Override protected int step() { return 5; }
    @Override protected int layout() { return R.layout.screen_listings; }
    @Override protected int title() { return R.string.listings_title; }
    @Override protected int subtitle() { return R.string.listings_subtitle; }
    @Override protected void bind() {
        nextButton.setText(R.string.review);
        List<Property> matches = PropertyRepository.matching(data);
        if (!PropertyRepository.selectedMatches(data)) data.set("propertyId", "");
        ((TextView) findViewById(R.id.result_count)).setText(getResources().getQuantityString(R.plurals.results_count, matches.size(), matches.size()));
        findViewById(R.id.change_filters).setOnClickListener(v -> go(4, editing, original));
        LinearLayout chart = findViewById(R.id.chart_container);
        for (String type : new String[]{"House", "Unit / apartment", "Land"}) {
            int count = 0;
            for (Property p : matches) if (p.type.equals(type)) count++;
            TextView label = new TextView(this);
            label.setText(getString(R.string.chart_label, type, count));
            label.setTextSize(14);
            label.setTextColor(ContextCompat.getColor(this, R.color.ink));
            chart.addView(label);
            ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            bar.setMax(Math.max(1, matches.size()));
            bar.setProgress(count);
            bar.setProgressTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.primary)));
            bar.setProgressBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.soft)));
            bar.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(12));
            params.bottomMargin = dp(12);
            chart.addView(bar, params);
        }
        LinearLayout list = findViewById(R.id.listing_container);
        if (matches.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(getString(R.string.empty_results, getString(R.string.empty_title), getString(R.string.empty_body)));
            empty.setTextSize(18);
            empty.setPadding(dp(16), dp(24), dp(16), dp(24));
            empty.setTextColor(ContextCompat.getColor(this, R.color.ink));
            list.addView(empty);
        }
        for (Property property : matches) {
            MaterialCardView card = (MaterialCardView) getLayoutInflater().inflate(R.layout.item_property, list, false);
            int illustration = property.type.equals("House") ? R.drawable.scene_house
                    : property.type.equals("Land") ? R.drawable.scene_land : R.drawable.scene_unit;
            ImageView image = card.findViewById(R.id.property_image);
            image.setImageResource(illustration);
            image.setContentDescription("Illustration of " + property.type.toLowerCase(java.util.Locale.ROOT));
            ((TextView) card.findViewById(R.id.property_price)).setText(property.priceLabel());
            ((TextView) card.findViewById(R.id.property_title)).setText(property.title);
            ((TextView) card.findViewById(R.id.property_address)).setText(getString(R.string.property_location, property.address, property.suburb));
            ((TextView) card.findViewById(R.id.property_details)).setText(property.details());
            ((TextView) card.findViewById(R.id.property_description)).setText(property.description);
            MaterialButton select = card.findViewById(R.id.select_property);
            select.setContentDescription("Select " + property.type + " at " + property.address + ", " + property.suburb);
            select.setOnClickListener(v -> {
                data.set("propertyId", property.id);
                updateSelection();
                select.announceForAccessibility(getString(R.string.selected_property));
            });
            buttons.put(property.id, select);
            cards.put(property.id, card);
            list.addView(card);
        }
        updateSelection();
    }
    private void updateSelection() {
        for (String id : buttons.keySet()) {
            boolean selected = id.equals(data.get("propertyId"));
            buttons.get(id).setText(selected ? R.string.selected_property : R.string.select_property);
            buttons.get(id).setSelected(selected);
            cards.get(id).setStrokeWidth(dp(selected ? 3 : 1));
            cards.get(id).setStrokeColor(ContextCompat.getColor(this, selected ? R.color.primary : R.color.outline));
        }
    }
    @Override protected void next() {
        if (!PropertyRepository.selectedMatches(data)) { snack(R.string.choose_property); return; }
        go(6, false, null);
    }
}
