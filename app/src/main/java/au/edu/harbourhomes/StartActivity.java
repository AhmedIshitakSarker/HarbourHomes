package au.edu.harbourhomes;

import android.view.View;
import com.google.android.material.checkbox.MaterialCheckBox;

public final class StartActivity extends BaseActivity {
    @Override protected int step() { return 0; }
    @Override protected int layout() { return R.layout.screen_start; }
    @Override protected int title() { return R.string.start_title; }
    @Override protected int subtitle() { return R.string.start_subtitle; }

    @Override protected void bind() {
        check(R.id.consent).setChecked(data.consent);
        check(R.id.research).setChecked(data.research);
        check(R.id.partners).setChecked(data.partners);
        check(R.id.marketing).setChecked(data.marketing);
        nextButton.setEnabled(editing || data.consent);
        check(R.id.consent).setOnCheckedChangeListener((button, checked) -> nextButton.setEnabled(editing || checked));
        findViewById(R.id.privacy_notice).setOnClickListener(v -> privacyNotice());
        findViewById(R.id.privacy_edit_note).setVisibility(editing ? View.VISIBLE : View.GONE);
    }

    private MaterialCheckBox check(int id) { return findViewById(id); }

    @Override protected void capture() {
        data.consent = check(R.id.consent).isChecked();
        data.research = check(R.id.research).isChecked();
        data.partners = check(R.id.partners).isChecked();
        data.marketing = check(R.id.marketing).isChecked();
    }

    @Override protected void next() {
        capture();
        if (!data.consent) {
            if (editing) confirmDelete(); else snack(R.string.consent_required);
            return;
        }
        advance();
    }
}
