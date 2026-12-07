package au.edu.harbourhomes;

import android.app.DatePickerDialog;
import android.widget.TextView;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

public final class BirthDateActivity extends BaseActivity {
    @Override protected int step() { return 2; }
    @Override protected int layout() { return R.layout.screen_birth_date; }
    @Override protected int title() { return R.string.dob_title; }
    @Override protected int subtitle() { return R.string.dob_subtitle; }
    @Override protected void bind() {
        display();
        findViewById(R.id.pick_date).setOnClickListener(v -> {
            LocalDate selected = data.get("dob").isEmpty() ? LocalDate.now().minusYears(25) : LocalDate.parse(data.get("dob"));
            DatePickerDialog picker = new DatePickerDialog(this, (view, year, month, day) -> {
                data.set("dob", LocalDate.of(year, month + 1, day).toString());
                display();
            }, selected.getYear(), selected.getMonthValue() - 1, selected.getDayOfMonth());
            picker.getDatePicker().setMaxDate(System.currentTimeMillis());
            picker.getDatePicker().setMinDate(LocalDate.now().minusYears(130).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli());
            picker.show();
        });
    }
    private void display() {
        int age = Validation.age(data.get("dob"), LocalDate.now());
        ((TextView) findViewById(R.id.birth_value)).setText(age < 0 ? getString(R.string.date_required)
                : getString(R.string.dob_value, formatted(data.get("dob"))));
        ((TextView) findViewById(R.id.age_value)).setText(age < 0 ? "" : getResources().getQuantityString(R.plurals.age_value, age, age));
        ((TextView) findViewById(R.id.registration_value)).setText(getString(R.string.registration_value, formatted(data.get("registration"))));
    }
    static String formatted(String iso) {
        try { return LocalDate.parse(iso).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)); }
        catch (java.time.format.DateTimeParseException e) { return iso; }
    }
    @Override protected void next() {
        if (Validation.age(data.get("dob"), LocalDate.now()) < 0) { snack(R.string.date_required); return; }
        advance();
    }
}
