package au.edu.harbourhomes;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.SystemClock;
import android.view.View;
import android.widget.DatePicker;
import androidx.core.widget.NestedScrollView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import org.hamcrest.Matcher;
import org.junit.Assume;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.Matchers.*;

/** Opt-in evidence capture. Does not change production code or run during normal test runs. */
@RunWith(AndroidJUnit4.class)
public class AssessmentScreenshotsTest {
    private File output;
    private final StringBuilder index = new StringBuilder("filename\tcaptured_utc\n");

    private void shot(String name) throws Exception {
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        SystemClock.sleep(500);
        Bitmap bitmap = InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot();
        if (bitmap == null) throw new IllegalStateException("Screenshot unavailable: " + name);
        File file = new File(output, name + ".png");
        try (FileOutputStream stream = new FileOutputStream(file)) {
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream))
                throw new IllegalStateException("PNG encoding failed");
        } finally { bitmap.recycle(); }
        index.append(file.getName()).append('\t').append(Instant.now()).append('\n');
        try (FileOutputStream stream = new FileOutputStream(new File(output, "capture-times.tsv"))) {
            stream.write(index.toString().getBytes(StandardCharsets.UTF_8));
        }
        System.out.println("CAPTURED " + file.getName());
    }

    private void next() { onView(withId(R.id.next_button)).perform(click()); }
    private void field(int id, String value) {
        onView(withId(id)).perform(scrollTo(), replaceText(value), closeSoftKeyboard());
    }
    private void choose(int id, String option) {
        onView(withId(id)).perform(scrollTo(), click());
        onData(allOf(is(instanceOf(String.class)), is(option))).perform(click());
    }
    private void scroll(final boolean top) {
        onView(withId(R.id.scroll)).perform(new ViewAction() {
            public Matcher<View> getConstraints() { return isAssignableFrom(NestedScrollView.class); }
            public String getDescription() { return "Scroll screenshot viewport"; }
            public void perform(UiController ui, View view) {
                NestedScrollView scroller = (NestedScrollView) view;
                scroller.scrollTo(0, top ? 0 : scroller.getScrollY() + (int)(scroller.getHeight() * 0.65));
                ui.loopMainThreadUntilIdle();
            }
        });
    }
    private void pages(String prefix, int count) throws Exception {
        scroll(true);
        for (int i = 1; i <= count; i++) {
            shot(prefix + "_" + i);
            if (i < count) scroll(false);
        }
    }
    private void edit(int label) { onView(withText(label)).perform(scrollTo(), click()); }

    @Test public void captureAssessmentJourney() throws Exception {
        Assume.assumeTrue("Explicit screenshot request required",
                "true".equals(InstrumentationRegistry.getArguments().getString("captureScreenshots")));
        String runName = InstrumentationRegistry.getArguments().getString("captureRun", "assessment");
        if (!runName.matches("[a-zA-Z0-9_-]+")) throw new IllegalArgumentException("Invalid captureRun");
        output = new File(ApplicationProvider.getApplicationContext().getExternalFilesDir(null),
                "assessment-screenshots/" + runName);
        if (!output.mkdirs() && !output.isDirectory()) throw new IllegalStateException("Cannot create screenshot directory");

        SessionCipher.clear();
        try (ActivityScenario<StartActivity> ignored = ActivityScenario.launch(
                new Intent(ApplicationProvider.getApplicationContext(), StartActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK))) {
            onView(withId(R.id.next_button)).check(matches(not(isEnabled())));
            pages("01_Welcome_No_Consent", 2);
            onView(withId(R.id.privacy_notice)).perform(scrollTo(), click());
            shot("02_Privacy_Policy");
            onView(withText(R.string.close)).perform(click());
            onView(withId(R.id.consent)).perform(scrollTo(), click());
            onView(withId(R.id.next_button)).check(matches(isEnabled()));
            pages("03_Consent_Enabled_Optional_Choices", 2);
            next();

            next();
            onView(withText("Enter a customer name.")).check(matches(isDisplayed()));
            shot("04_Empty_Profile_Error");
            field(R.id.customer_name, "Alex Demo");
            field(R.id.phone, "123");
            field(R.id.customer_email, "alex@example.com");
            choose(R.id.state, "NSW");
            next();
            shot("05_Invalid_Phone_Error");
            field(R.id.phone, "0412345678");
            field(R.id.customer_email, "wrong-email");
            next();
            shot("06_Invalid_Email_Error");
            field(R.id.customer_email, "alex@example.com");
            field(R.id.address, "10 Example Street");
            field(R.id.licence, "TEST1234");
            next();
            onView(withId(R.id.back_button)).perform(click());
            pages("07_Completed_Profile", 2);
            onView(withId(R.id.state)).perform(scrollTo(), click());
            shot("08_State_Dropdown");
            onData(allOf(is(instanceOf(String.class)), is("NSW"))).perform(click());
            next();

            next();
            shot("09_Birth_Date_Required_Error");
            onView(withId(R.id.pick_date)).perform(click());
            onView(isAssignableFrom(DatePicker.class)).perform(new ViewAction() {
                public Matcher<View> getConstraints() { return isAssignableFrom(DatePicker.class); }
                public String getDescription() { return "Choose 1 January 2000 on the date picker"; }
                public void perform(UiController ui, View view) {
                    ((DatePicker)view).updateDate(2000, 0, 1);
                    ui.loopMainThreadUntilIdle();
                }
            });
            shot("10_Birth_Date_Calendar");
            onView(withId(android.R.id.button1)).perform(click());
            shot("11_Auto_Age_Registration_Date");
            next();

            onView(withId(R.id.category_buy)).perform(scrollTo(), click());
            pages("12_Buy_Sell_Rent_Vision", 2);
            next();
            choose(R.id.property_type, "House");
            choose(R.id.suburb, "Parramatta");
            choose(R.id.bedrooms, "3");
            field(R.id.min_price, "900000");
            field(R.id.max_price, "800000");
            next();
            shot("13_Invalid_Price_Range");
            field(R.id.min_price, "800000");
            field(R.id.max_price, "900000");
            field(R.id.min_year, "1990");
            field(R.id.max_year, "2020");
            field(R.id.min_area, "400");
            field(R.id.max_area, "500");
            field(R.id.notes, "Prefer a garden and a quiet street.");
            next();
            onView(withId(R.id.back_button)).perform(click());
            pages("14_Completed_Criteria", 3);
            next();

            onView(withId(R.id.result_count)).check(matches(withText("1 matching property")));
            pages("15_Filtered_Listings_Chart_Details", 3);
            next();
            shot("16_Property_Selection_Required");
            onView(withId(R.id.select_property)).perform(scrollTo(), click());
            shot("17_Property_Selected");
            next();
            pages("18_Summary_All_Sections", 6);

            edit(R.string.edit_profile);
            shot("19_Edit_Profile_Existing_Data");
            field(R.id.customer_name, "Alex Updated");
            next();
            onView(withText(containsString("Name: Alex Updated"))).check(matches(isDisplayed()));
            shot("20_Edit_Saved_Summary");

            edit(R.string.edit_criteria);
            field(R.id.max_price, "1");
            field(R.id.min_price, "");
            next();
            onView(withId(R.id.result_count)).check(matches(withText("0 matching properties")));
            shot("21_No_Matching_Properties");
            onView(withId(R.id.back_button)).perform(click());
            onView(withText(containsString("Name: Alex Updated"))).check(matches(isDisplayed()));
            shot("22_Cancel_Restores_Summary");
            next();
            shot("23_Finish_Feedback");
            SystemClock.sleep(4500); // Let the Snackbar stop covering the Delete button.

            // Save only the fictional entered session to return to Summary for manual external-link captures.
            final CustomerData[] captured = new CustomerData[1];
            onView(withId(R.id.root)).perform(new ViewAction() {
                public Matcher<View> getConstraints() { return isDisplayed(); }
                public String getDescription() { return "Keep entered fictional session for external-link screenshots"; }
                public void perform(UiController ui, View view) {
                    android.content.Context context = view.getContext();
                    while (context instanceof android.content.ContextWrapper && !(context instanceof BaseActivity))
                        context = ((android.content.ContextWrapper)context).getBaseContext();
                    captured[0] = ((BaseActivity)context).data.copy();
                }
            });
            onView(withId(R.id.delete_session)).perform(scrollTo(), click());
            onView(withText(R.string.delete_confirm)).check(matches(isDisplayed()));
            shot("24_Delete_Confirmation");
            onView(withText(R.string.delete_confirm)).perform(click());
            onView(withId(R.id.next_button)).check(matches(not(isEnabled())));
            shot("25_Deleted_Session_Reset");
            onView(withId(R.id.consent)).perform(scrollTo(), click());
            next();
            onView(withId(R.id.customer_name)).check(matches(withText("")));
            shot("26_Deleted_Profile_Empty");

            Intent summary = new Intent(ApplicationProvider.getApplicationContext(), SummaryActivity.class)
                    .putExtra(SessionCipher.EXTRA_DATA, SessionCipher.seal(captured[0]))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            ApplicationProvider.getApplicationContext().startActivity(summary);
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            onView(withId(R.id.link_nsw)).perform(scrollTo());
            shot("27_External_Link_Buttons");
            int[] links = {R.id.link_nsw, R.id.link_austrac, R.id.link_ses, R.id.link_service_nsw, R.id.link_fair_trading};
            String[] names = {"28_NSW_Government_Browser", "29_AUSTRAC_Browser", "30_SES_Browser", "31_Service_NSW_Browser", "32_Fair_Trading_Browser"};
            for (int i = 0; i < links.length; i++) {
                onView(withId(links[i])).perform(scrollTo(), click());
                SystemClock.sleep(7000);
                shot(names[i]);
                ApplicationProvider.getApplicationContext().startActivity(summary);
                InstrumentationRegistry.getInstrumentation().waitForIdleSync();
                onView(withId(R.id.page_title)).check(matches(withText(R.string.summary_title)));
            }
            onView(withId(R.id.email_fab)).perform(click());
            SystemClock.sleep(5000);
            shot("33_Email_App_Result");
        }
    }
}
