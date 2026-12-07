package au.edu.harbourhomes;

import android.content.Intent;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.Matchers.containsString;

@RunWith(AndroidJUnit4.class)
public class ProfileStateTest {
    private CustomerData profile() {
        CustomerData d = new CustomerData();
        d.consent = true;
        d.set("name", "Alex Demo");
        d.set("phone", "0412345678");
        d.set("email", "alex@example.com");
        d.set("state", "NSW");
        d.set("dob", "2000-02-29");
        d.set("propertyId", "p-0-0-0");
        return d;
    }

    private Intent intent(CustomerData data) {
        return new Intent(ApplicationProvider.getApplicationContext(), ProfileActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK)
                .putExtra(SessionCipher.EXTRA_DATA, SessionCipher.seal(data));
    }

    @Test public void unsavedInputSurvivesActivityRecreation() {
        try (ActivityScenario<ProfileActivity> scenario = ActivityScenario.launch(intent(profile()))) {
            onView(withId(R.id.customer_name)).perform(scrollTo(), replaceText("Draft Name"), closeSoftKeyboard());
            onView(withId(R.id.customer_email)).perform(scrollTo(), replaceText("unfinished@"), closeSoftKeyboard());
            scenario.recreate();
            onView(withId(R.id.customer_name)).check(matches(withText("Draft Name")));
            onView(withId(R.id.customer_email)).check(matches(withText("unfinished@")));
        }
    }

    @Test public void cancellingEditRestoresOriginalSummary() {
        CustomerData data = profile();
        Intent edit = intent(data).putExtra("editing", true)
                .putExtra("original", SessionCipher.seal(data));
        try (ActivityScenario<ProfileActivity> ignored = ActivityScenario.launch(edit)) {
            onView(withId(R.id.customer_name)).perform(scrollTo(), replaceText("Discarded Name"), closeSoftKeyboard());
            onView(withId(R.id.back_button)).perform(click());
            onView(withText(containsString("Name: Alex Demo"))).check(matches(isDisplayed()));
        }
    }
}
