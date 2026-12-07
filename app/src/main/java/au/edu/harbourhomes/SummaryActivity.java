package au.edu.harbourhomes;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import java.time.LocalDate;

public final class SummaryActivity extends BaseActivity {
    @Override protected int step() { return 6; }
    @Override protected int layout() { return R.layout.screen_summary; }
    @Override protected int title() { return R.string.summary_title; }
    @Override protected int subtitle() { return R.string.summary_subtitle; }

    @Override protected void bind() {
        nextButton.setText(R.string.finish_label);
        section(R.string.profile_section,
                line("Name", "name") + line("Phone", "phone") + line("Email", "email") +
                line("Address", "address") + line("Licence", "licence") + line("State", "state"),
                R.string.edit_profile, 1);
        section(R.string.dates_section,
                "Birth date: " + BirthDateActivity.formatted(data.get("dob")) + "\nAge: " +
                        Validation.age(data.get("dob"), LocalDate.now()) + " years\nRegistration: " +
                        BirthDateActivity.formatted(data.get("registration")), R.string.edit_dates, 2);
        section(R.string.category_section, data.get("category") +
                (data.get("category").equals("Sell") ? " — comparable homes for sale" : ""), R.string.edit_category, 3);
        boolean land = data.get("type").equals("Land");
        section(R.string.criteria_section, line("Type", "type") + line("Suburb", "suburb") +
                "Price: " + range("minPrice", "maxPrice") + (data.get("category").equals("Rent") ? " AUD / week" : " AUD") +
                "\nBedrooms: " + (land ? "Not applicable to land" : data.get("beds")) +
                "\nYear built: " + (land ? "Not applicable to land" : range("minYear", "maxYear")) +
                "\nArea: " + range("minArea", "maxArea") + " m²\n" + line("Notes", "notes"),
                R.string.edit_criteria, 4);
        Property p = PropertyRepository.find(data.get("propertyId"));
        section(R.string.property_section, p == null ? getString(R.string.not_selected) :
                p.title + "\n" + p.address + ", " + p.suburb + "\n" + p.priceLabel() + "\n" + p.details() +
                        "\n" + p.description, R.string.edit_property, 5);
        section(R.string.privacy_section, "Session consent: " + answer(data.consent) +
                "\nResearch: " + answer(data.research) + "\nPartner services: " + answer(data.partners) +
                "\nAdvertising: " + answer(data.marketing),
                R.string.edit_privacy, 0);
        findViewById(R.id.link_nsw).setOnClickListener(v -> openWebsite("https://www.nsw.gov.au/"));
        findViewById(R.id.link_austrac).setOnClickListener(v -> openWebsite("https://www.austrac.gov.au/"));
        findViewById(R.id.link_ses).setOnClickListener(v -> openWebsite("https://www.ses.nsw.gov.au/"));
        findViewById(R.id.link_service_nsw).setOnClickListener(v -> openWebsite("https://www.service.nsw.gov.au/"));
        findViewById(R.id.link_fair_trading).setOnClickListener(v -> openWebsite("https://www.nsw.gov.au/departments-and-agencies/fair-trading"));
    }

    private String answer(boolean value) { return getString(value ? R.string.yes : R.string.no); }
    private String line(String label, String field) {
        return label + ": " + (data.get(field).isEmpty() ? getString(R.string.not_provided) : data.get(field)) + "\n";
    }
    private String range(String low, String high) {
        return (data.get(low).isEmpty() ? "Any minimum" : data.get(low)) + " – " +
                (data.get(high).isEmpty() ? "any maximum" : data.get(high));
    }

    private void section(int title, String details, int editLabel, int target) {
        LinearLayout sections = findViewById(R.id.summary_sections);
        MaterialCardView card = new MaterialCardView(this);
        card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.surface));
        card.setRadius(dp(20)); card.setCardElevation(0);
        card.setStrokeColor(ContextCompat.getColor(this, R.color.outline)); card.setStrokeWidth(dp(1));
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);
        cardParams.bottomMargin = dp(16);
        sections.addView(card, cardParams);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(20), dp(20), dp(16));
        card.addView(content);
        TextView heading = new TextView(this);
        heading.setText(title); heading.setTextSize(20); heading.setTypeface(null, android.graphics.Typeface.BOLD);
        heading.setTextColor(ContextCompat.getColor(this, R.color.ink));
        androidx.core.view.ViewCompat.setAccessibilityHeading(heading, true);
        content.addView(heading);
        TextView body = new TextView(this);
        body.setText(details.trim()); body.setTextSize(16);
        body.setTextColor(ContextCompat.getColor(this, R.color.muted));
        body.setLineSpacing(dp(4), 1);
        body.setPadding(0, dp(12), 0, dp(12));
        content.addView(body);
        MaterialButton edit = new MaterialButton(this, null, com.google.android.material.R.attr.borderlessButtonStyle);
        edit.setText(editLabel); edit.setTextColor(ContextCompat.getColor(this, R.color.primary));
        edit.setOnClickListener(v -> go(target, true, data.copy()));
        content.addView(edit, new LinearLayout.LayoutParams(-1, -2));
    }
    @Override protected void next() { snack(R.string.finish_message); }
}
