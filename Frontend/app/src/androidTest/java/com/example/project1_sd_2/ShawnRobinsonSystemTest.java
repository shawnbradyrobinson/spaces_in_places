package com.example.project1_sd_2;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isChecked;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isNotChecked;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Intent;
import android.os.SystemClock;
import android.provider.ContactsContract;
import androidx.test.espresso.intent.Intents;
import androidx.test.rule.GrantPermissionRule;

import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;

import androidx.fragment.app.Fragment;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Overlay;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.jar.Manifest;

@RunWith(AndroidJUnit4.class)
@LargeTest
public class ShawnRobinsonSystemTest {
    private static final String TEST_USERNAME = "espressoTester";
    private static final int TEST_USER_ID = 1;

    private static final int SERVER_WAIT = 3000;

    private static final int ANIM_WAIT = 600;

    private static final int[] FILTER_IDS = {
            R.id.filter_checkbox_sports,
            R.id.filter_checkbox_school,
            R.id.filter_checkbox_hobbies,
            R.id.filter_checkbox_social
    };

    @Rule(order = 0)
    public GrantPermissionRule permissionRule = GrantPermissionRule.grant(android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION);

    @Rule(order = 1)
    public ActivityScenarioRule<MapActivity> rule = new ActivityScenarioRule<>(mapIntent());

    private static Intent mapIntent(){
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), MapActivity.class);
        intent.putExtra("user_name", TEST_USERNAME);
        intent.putExtra("user_id", TEST_USER_ID);
        return intent;
    }

    @Before
    public void setUp(){
        Intents.init();
    }

    @After
    public void tearDown(){
        Intents.release();
    }

    @Test
    public void logOutTest(){
        onView(withId(R.id.map_act_user_profile_options)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));

        onView(withId(R.id.user_profile_toggle_button)).perform(click());

        onView(withId(R.id.map_act_user_profile_options)).check(matches(isDisplayed()));

        onView(withId(R.id.map_act_user_profile_username)).check(matches(withText(TEST_USERNAME)));

        onView(withId(R.id.map_act_logout_button)).perform(click());
        intended(hasComponent(MainActivity.class.getName()));

    }

    @Test
    public void filterCheckboxTest(){
        onView(withId(R.id.filter_toggle_button)).perform(click());
        onView(withId(R.id.filter_options)).check(matches(isDisplayed()));
        onView(withId(R.id.filter_toggle_button)).check(matches(withText("Filters ^")));

        // all filters start checked
        for (int id : FILTER_IDS) {
            onView(withId(id)).check(matches(isChecked()));
        }

        // turn off Sports and Social
        onView(withId(R.id.filter_checkbox_sports)).perform(click());
        onView(withId(R.id.filter_checkbox_social)).perform(click());

        // collapse
        onView(withId(R.id.filter_toggle_button)).perform(click());
        SystemClock.sleep(ANIM_WAIT);
        onView(withId(R.id.filter_options))
                .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
        onView(withId(R.id.filter_toggle_button)).check(matches(withText("Filters v")));

        // reopen: the choices are still there
        onView(withId(R.id.filter_toggle_button)).perform(click());
        onView(withId(R.id.filter_checkbox_sports)).check(matches(isNotChecked()));
        onView(withId(R.id.filter_checkbox_school)).check(matches(isChecked()));
        onView(withId(R.id.filter_checkbox_hobbies)).check(matches(isChecked()));
        onView(withId(R.id.filter_checkbox_social)).check(matches(isNotChecked()));
    }

    @Test
    public void pinPresentationTest() throws Exception{
        SystemClock.sleep(SERVER_WAIT);

        List<String> expectedNames = getPinNamesFromServer();
        assertTrue("no pins returned", !expectedNames.isEmpty());

        List<String> drawnNames = new ArrayList<>();
        for (Marker m : getPinMarkers()){
            drawnNames.add(m.getTitle());
        }

        Collections.sort(expectedNames);
        Collections.sort(drawnNames);
        assertEquals("pins correctly GET", expectedNames, drawnNames);
    }

    // ===================== helpers =====================

    /** All pin markers on the map (not the temporary "Selected Location" marker). */
    private List<Marker> getPinMarkers() {
        List<Marker> markers = new ArrayList<>();
        rule.getScenario().onActivity(activity -> {
            MapView map = activity.findViewById(R.id.map_view);
            for (Overlay o : map.getOverlays()) {
                if (o instanceof Marker && !"Selected Location".equals(((Marker) o).getTitle())) {
                    markers.add((Marker) o);
                }
            }
        });
        return markers;
    }

    private boolean selectedLocationMarkerExists() {
        AtomicBoolean found = new AtomicBoolean(false);
        rule.getScenario().onActivity(activity -> {
            MapView map = activity.findViewById(R.id.map_view);
            for (Overlay o : map.getOverlays()) {
                if (o instanceof Marker && "Selected Location".equals(((Marker) o).getTitle())) {
                    found.set(true);
                }
            }
        });
        return found.get();
    }

    private int filterIdOf(Marker m) {
        Object related = m.getRelatedObject();
        return (related instanceof JSONObject) ? ((JSONObject) related).optInt("FilterId", -1) : -1;
    }

    private void assertDialogShowing(String tag) {
        AtomicBoolean shown = new AtomicBoolean(false);
        rule.getScenario().onActivity(activity -> {
            Fragment f = activity.getSupportFragmentManager().findFragmentByTag(tag);
            shown.set(f != null && f.isAdded());
        });
        assertTrue(tag + " should be showing", shown.get());
    }

    /** Calls GET /pins directly and returns the names of pins that have valid coordinates. */
    private List<String> getPinNamesFromServer() throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(ApiConfig.BASE_URL + "/pins").openConnection();
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);

        StringBuilder body = new StringBuilder();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = in.readLine()) != null) {
                body.append(line);
            }
        } finally {
            conn.disconnect();
        }

        JSONArray pins = new JSONArray(body.toString());
        List<String> names = new ArrayList<>();
        for (int i = 0; i < pins.length(); i++) {
            JSONObject pin = pins.optJSONObject(i);
            if (pin == null) continue;
            double lat = pin.optDouble("Pin_Lat", Double.NaN);
            double lng = pin.optDouble("Pin_Long", Double.NaN);
            if (Double.isNaN(lat) || Double.isNaN(lng)) continue; // MapActivity skips these too
            names.add(pin.optString("PinName", "Pin"));
        }
        return names;
    }






}
