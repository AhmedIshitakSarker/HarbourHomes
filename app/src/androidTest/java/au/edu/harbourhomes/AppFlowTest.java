package au.edu.harbourhomes;

import android.content.Intent;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.Matchers.*;

@RunWith(AndroidJUnit4.class)
public class AppFlowTest {
    private ActivityScenario<StartActivity> launch() {
        SessionCipher.clear();
        return ActivityScenario.launch(new Intent(ApplicationProvider.getApplicationContext(), StartActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
    }
    private void chooseSpinner(int id, String option) {
        onView(withId(id)).perform(scrollTo(), click());
        onData(allOf(is(instanceOf(String.class)), is(option))).perform(click());
    }

    @Test public void completeJourneyEditAndDelete() {
        try (ActivityScenario<StartActivity> ignored = launch()) {
            onView(withId(R.id.next_button)).check(matches(not(isEnabled())));
            onView(withId(R.id.consent)).perform(scrollTo(), click());
            onView(withId(R.id.next_button)).perform(click());
            onView(withId(R.id.next_button)).perform(click());
            onView(withText("Enter a customer name.")).check(matches(isDisplayed()));
            onView(withId(R.id.customer_name)).perform(scrollTo(), replaceText("Alex Demo"), closeSoftKeyboard());
            onView(withId(R.id.phone)).perform(scrollTo(), replaceText("0412345678"), closeSoftKeyboard());
            onView(withId(R.id.customer_email)).perform(scrollTo(), replaceText("alex@example.com"), closeSoftKeyboard());
            chooseSpinner(R.id.state, "NSW");
            onView(withId(R.id.next_button)).perform(click());
            onView(withId(R.id.pick_date)).perform(click());
            onView(withId(android.R.id.button1)).perform(click());
            onView(withId(R.id.age_value)).check(matches(withText(containsString("25"))));
            onView(withId(R.id.next_button)).perform(click());
            onView(withId(R.id.category_buy)).perform(scrollTo(), click());
            onView(withId(R.id.next_button)).perform(click());
            chooseSpinner(R.id.property_type, "House");
            chooseSpinner(R.id.suburb, "Parramatta");
            onView(withId(R.id.next_button)).perform(click());
            onView(withId(R.id.result_count)).check(matches(withText("1 matching property")));
            onView(withId(R.id.select_property)).perform(scrollTo(), click());
            onView(withId(R.id.next_button)).perform(click());
            onView(withText(R.string.edit_profile)).perform(scrollTo(), click());
            onView(withId(R.id.customer_name)).check(matches(withText("Alex Demo")));
            onView(withId(R.id.customer_name)).perform(replaceText("Alex Updated"), closeSoftKeyboard());
            onView(withId(R.id.next_button)).perform(click());
            onView(withText(containsString("Name: Alex Updated"))).check(matches(isDisplayed()));
            onView(withId(R.id.delete_session)).perform(scrollTo(), click());
            onView(withText(R.string.delete_confirm)).perform(click());
            onView(withId(R.id.next_button)).check(matches(not(isEnabled())));
            onView(withId(R.id.consent)).perform(scrollTo(), click());
            onView(withId(R.id.next_button)).perform(click());
            onView(withId(R.id.customer_name)).check(matches(withText("")));
        }
    }

    @Test public void consentSurvivesRecreationWithoutPlainSavedFields() {
        try (ActivityScenario<StartActivity> scenario = launch()) {
            onView(withId(R.id.consent)).perform(scrollTo(), click());
            onView(withId(R.id.research)).perform(scrollTo(), click());
            scenario.recreate();
            onView(withId(R.id.consent)).check(matches(isChecked()));
            onView(withId(R.id.research)).check(matches(isChecked()));
            onView(withId(R.id.next_button)).check(matches(isEnabled()));
        }
    }
}
