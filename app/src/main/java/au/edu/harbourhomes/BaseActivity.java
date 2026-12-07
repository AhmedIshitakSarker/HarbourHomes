package au.edu.harbourhomes;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import java.util.LinkedHashMap;
import java.util.Map;

/** Shared page chrome and explicit Intent navigation. Every page remains a separate Activity. */
public abstract class BaseActivity extends AppCompatActivity {
    protected CustomerData data;
    protected CustomerData original;
    protected boolean editing;
    protected MaterialButton nextButton, backButton;
    private final Map<String, EditText> inputs = new LinkedHashMap<>();
    private final Map<String, Spinner> spinners = new LinkedHashMap<>();
    private boolean moving;
    private boolean ready;
    protected abstract int step();
    protected abstract int layout();
    protected abstract int title();
    protected abstract int subtitle();
    protected abstract void bind();
    protected abstract void next();

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        // The launcher never trusts ordinary customer extras from another app.
        Bundle extras = state != null ? state : getIntent().getExtras();
        if (extras != null) {
            try {
                data = SessionCipher.open(extras.getByteArray(SessionCipher.EXTRA_DATA));
                original = SessionCipher.open(extras.getByteArray("original"));
                editing = extras.getBoolean("editing", false) && original != null;
            } catch (RuntimeException ignored) { data = null; }
        }
        if (data == null) {
            if (step() != 0) {
                Toast.makeText(this, R.string.session_expired, Toast.LENGTH_LONG).show();
                restart();
                return;
            }
            data = new CustomerData();
        }
        if (step() != 0 && !data.consent) { restart(); return; }

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_flow);
        View root = findViewById(R.id.root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets keyboard = insets.getInsets(WindowInsetsCompat.Type.ime());
            view.setPadding(bars.left, bars.top, bars.right, Math.max(bars.bottom, keyboard.bottom));
            return insets;
        });
        boolean light = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                != Configuration.UI_MODE_NIGHT_YES;
        WindowCompat.getInsetsController(getWindow(), root).setAppearanceLightStatusBars(light);
        WindowCompat.getInsetsController(getWindow(), root).setAppearanceLightNavigationBars(light);
        ViewCompat.setAccessibilityHeading(findViewById(R.id.page_title), true);
        ((TextView) findViewById(R.id.page_title)).setText(title());
        ((TextView) findViewById(R.id.page_subtitle)).setText(subtitle());
        ((TextView) findViewById(R.id.progress_label)).setText(getString(R.string.step, step() + 1));
        ((LinearProgressIndicator) findViewById(R.id.progress)).setProgress(step() + 1);
        getLayoutInflater().inflate(layout(), (ViewGroup) findViewById(R.id.content), true);
        nextButton = findViewById(R.id.next_button);
        backButton = findViewById(R.id.back_button);
        if (editing) {
            nextButton.setText(R.string.save_changes);
            backButton.setText(R.string.cancel);
        } else if (step() == 0) {
            nextButton.setText(R.string.start);
            backButton.setVisibility(View.GONE);
            findViewById(R.id.button_spacer).setVisibility(View.GONE);
        }
        nextButton.setOnClickListener(v -> next());
        backButton.setOnClickListener(v -> back());
        findViewById(R.id.email_fab).setOnClickListener(v -> email());
        View deleteSession = findViewById(R.id.delete_session);
        deleteSession.setVisibility(step() == 0 && !editing ? View.GONE : View.VISIBLE);
        deleteSession.setOnClickListener(v -> confirmDelete());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { back(); }
        });
        bind();
        // Store form state ourselves as ciphertext; do not let views save plain text.
        disableAutomaticState(root);
        ready = true;
        if (state != null) {
            int scroll = state.getInt("scroll", 0);
            findViewById(R.id.scroll).post(() -> ((NestedScrollView) findViewById(R.id.scroll)).scrollTo(0, scroll));
        }
    }

    private void disableAutomaticState(View view) {
        view.setSaveEnabled(false);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) disableAutomaticState(group.getChildAt(i));
        }
    }

    protected void field(int id, String key) {
        EditText edit = findViewById(id);
        edit.setText(data.get(key));
        inputs.put(key, edit);
    }

    protected void spinner(int id, String key, String[] options) {
        Spinner spinner = findViewById(id);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        int selected = 0;
        for (int i = 0; i < options.length; i++) if (options[i].equals(data.get(key))) selected = i;
        spinner.setSelection(selected);
        spinners.put(key, spinner);
    }

    protected void capture() {
        for (Map.Entry<String, EditText> field : inputs.entrySet())
            data.set(field.getKey(), field.getValue().getText().toString().trim());
        for (Map.Entry<String, Spinner> field : spinners.entrySet())
            data.set(field.getKey(), field.getValue().getSelectedItem().toString());
    }

    protected boolean showErrors(Map<String, String> errors) {
        for (EditText edit : inputs.values()) inputBox(edit).setError(null);
        View first = null;
        for (Map.Entry<String, String> error : errors.entrySet()) {
            EditText edit = inputs.get(error.getKey());
            if (edit != null) {
                inputBox(edit).setError(error.getValue());
                if (first == null) first = edit;
            } else {
                Spinner spinner = spinners.get(error.getKey());
                if (spinner != null) {
                    if (spinner.getSelectedView() instanceof TextView)
                        ((TextView) spinner.getSelectedView()).setError(error.getValue());
                    if (first == null) first = spinner;
                }
            }
        }
        if (first != null) {
            first.requestFocus();
            View target = first;
            target.post(() -> target.requestRectangleOnScreen(new Rect(0, 0, target.getWidth(), target.getHeight()), true));
        }
        if (!errors.isEmpty()) snack(R.string.validation_message);
        return errors.isEmpty();
    }

    private TextInputLayout inputBox(EditText edit) {
        ViewParent parent = edit.getParent();
        while (!(parent instanceof TextInputLayout)) parent = parent.getParent();
        return (TextInputLayout) parent;
    }

    protected void advance() {
        go(editing ? 6 : step() + 1, false, null);
        if (editing) Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show();
    }

    protected void back() {
        if (!ready || moving) return;
        capture();
        if (editing) {
            data = original.copy();
            go(6, false, null);
        } else if (step() > 0) go(step() - 1, false, null);
        else finish();
    }

    protected void go(int target, boolean edit, CustomerData snapshot) {
        if (moving) return;
        moving = true;
        Class<?>[] screens = {StartActivity.class, ProfileActivity.class, BirthDateActivity.class,
                CategoryActivity.class, CriteriaActivity.class, ListingsActivity.class, SummaryActivity.class};
        Intent intent = new Intent(this, screens[target]);
        // Explicit component + encrypted extras: personal information stays inside this app.
        intent.putExtra(SessionCipher.EXTRA_DATA, SessionCipher.seal(data));
        intent.putExtra("editing", edit);
        if (snapshot != null) intent.putExtra("original", SessionCipher.seal(snapshot));
        startActivity(intent);
        finish(); // One current Activity prevents stale forms and old data in the back stack.
    }

    @Override protected void onSaveInstanceState(Bundle outState) {
        if (ready) {
            capture();
            outState.putByteArray(SessionCipher.EXTRA_DATA, SessionCipher.seal(data));
            outState.putBoolean("editing", editing);
            if (original != null) outState.putByteArray("original", SessionCipher.seal(original));
            outState.putInt("scroll", findViewById(R.id.scroll).getScrollY());
        }
        super.onSaveInstanceState(outState);
    }

    protected void snack(int message) {
        Snackbar.make(findViewById(R.id.root), message, Snackbar.LENGTH_LONG)
                .setAnchorView(findViewById(R.id.next_button)).show();
    }

    protected void privacyNotice() {
        new MaterialAlertDialogBuilder(this).setTitle(R.string.privacy_heading)
                .setMessage(R.string.privacy_detail).setPositiveButton(R.string.close, null).show();
    }

    protected void confirmDelete() {
        new MaterialAlertDialogBuilder(this).setTitle(R.string.delete_title).setMessage(R.string.delete_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete_confirm, (dialog, which) -> {
                    Toast.makeText(this, R.string.deleted, Toast.LENGTH_SHORT).show();
                    restart();
                }).show();
    }

    private void restart() {
        SessionCipher.clear();
        data = new CustomerData();
        original = null;
        Intent fresh = new Intent(this, StartActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        setIntent(new Intent());
        startActivity(fresh);
        finish();
    }

    protected void openWebsite(String url) { openExternal(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }

    private void email() {
        Intent mail = new Intent(Intent.ACTION_SENDTO,
                Uri.parse("mailto:hello@harbourhomes.example?subject=" +
                        Uri.encode(getString(R.string.email_subject))));
        openExternal(mail);
    }

    private void openExternal(Intent intent) {
        try { startActivity(intent); }
        catch (ActivityNotFoundException | SecurityException e) { snack(R.string.no_handler); }
    }

    protected int dp(int size) { return Math.round(size * getResources().getDisplayMetrics().density); }
}
