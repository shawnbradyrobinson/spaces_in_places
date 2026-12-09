package com.example.project1_sd_2;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBackUnconditionally;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.longClick;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isChecked;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isNotChecked;
import static androidx.test.espresso.matcher.ViewMatchers.isNotEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

//import static org.hamcrest.CoreMatchers.allOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Intent;
import android.os.SystemClock;
import android.provider.ContactsContract;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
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

import androidx.test.core.app.ActivityScenario;
import androidx.lifecycle.Lifecycle;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.isNotEnabled;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.anyOf;

import java.util.LinkedHashSet;
import java.util.Set;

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

    // 7. Game Pin button opens the Create Game Pin dialog at the tapped location
    @Test
    public void tapMap_thenGamePinOpensGamePinDialog() {
        SystemClock.sleep(SERVER_WAIT);
        onView(withId(R.id.map_view)).perform(click());
        SystemClock.sleep(1000);
        assertTrue(selectedLocationMarkerExists());

        onView(withId(R.id.map_act_add_pin_button)).perform(click());
        SystemClock.sleep(ANIM_WAIT);
        onView(withId(R.id.map_act_game_pin_sub_button)).perform(click());

        assertDialogShowing("CreateGamePinDialogFragment");
    }

    // 8. Long-pressing the map does NOT drop a marker (only a single tap does)
    @Test
    public void longPressMap_doesNotSelectLocation() {
        SystemClock.sleep(SERVER_WAIT);
        onView(withId(R.id.map_view)).perform(longClick());
        SystemClock.sleep(1000);
        assertFalse("Long press should not create a Selected Location marker",
                selectedLocationMarkerExists());
    }



    // id of a hangman game pin that exists on your backend and has a word
    // (check GET /pins for a pin with "GameSelect" set and use its "id")
    private static final int HANGMAN_PIN_ID = 124;
    private static final int MISSING_PIN_ID = 999999;

    // ---------------------------------------------------------------------
    // H1. Opening Hangman without a pin id / user id closes it right away
    // ---------------------------------------------------------------------
    @Test
    public void hangman_withoutExtras_closesImmediately() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), HangmanActivity.class);
        try (ActivityScenario<HangmanActivity> scenario = ActivityScenario.launch(intent)) {
            assertClosed(scenario);
        }
    }

    // ---------------------------------------------------------------------
    // H2. The word is loaded from the backend: title from the extra,
    //     one blank per letter, and 0 / 6 wrong guesses
    // ---------------------------------------------------------------------
    @Test
    public void hangman_loadsWordFromBackend_andShowsBlanks() throws Exception {
        String word = getHangmanWordFromServer(HANGMAN_PIN_ID);

        try (ActivityScenario<HangmanActivity> scenario = ActivityScenario.launch(hangmanIntent(HANGMAN_PIN_ID))) {
            SystemClock.sleep(SERVER_WAIT);

            onView(withId(R.id.hangman_title)).check(matches(withText("Test Hangman")));
            onView(withId(R.id.hangman_word)).check(matches(withText(blanksFor(word))));
            onView(withId(R.id.hangman_status)).check(matches(withText("Wrong guesses: 0 / 6")));
            onView(keyFor('A')).check(matches(isEnabled()));
        }
    }

    // ---------------------------------------------------------------------
    // H3. A right guess reveals the letter, a wrong guess raises the count,
    //     and both keys get disabled
    // ---------------------------------------------------------------------
    @Test
    public void hangman_rightAndWrongGuesses_updateWordAndCount() throws Exception {
        String word = getHangmanWordFromServer(HANGMAN_PIN_ID);
        char right = word.charAt(0);
        char wrong = wrongLetters(word).get(0);

        try (ActivityScenario<HangmanActivity> scenario = ActivityScenario.launch(hangmanIntent(HANGMAN_PIN_ID))) {
            SystemClock.sleep(SERVER_WAIT);

            onView(keyFor(right)).perform(click());
            onView(withId(R.id.hangman_word)).check(matches(withText(revealed(word, right))));
            onView(keyFor(right)).check(matches(isNotEnabled()));
            onView(withId(R.id.hangman_status)).check(matches(withText("Wrong guesses: 0 / 6")));

            onView(keyFor(wrong)).perform(click());
            onView(withId(R.id.hangman_status)).check(matches(withText("Wrong guesses: 1 / 6")));
            onView(keyFor(wrong)).check(matches(isNotEnabled()));
        }
    }

    // ---------------------------------------------------------------------
    // H4. Guessing every letter wins: full word shown, "You got it!",
    //     keyboard locked, and Done closes the game
    // ---------------------------------------------------------------------
    @Test
    public void hangman_guessingAllLetters_winsAndDoneCloses() throws Exception {
        String word = getHangmanWordFromServer(HANGMAN_PIN_ID);

        try (ActivityScenario<HangmanActivity> scenario = ActivityScenario.launch(hangmanIntent(HANGMAN_PIN_ID))) {
            SystemClock.sleep(SERVER_WAIT);

            for (char c : distinctLetters(word)) {
                onView(keyFor(c)).perform(click());
            }

            onView(withId(R.id.hangman_status)).check(matches(withText("You got it!")));
            onView(withId(R.id.hangman_word)).check(matches(withText(spaced(word))));
            onView(keyFor(wrongLetters(word).get(0))).check(matches(isNotEnabled()));
            onView(withId(R.id.hangman_done_button)).check(matches(isDisplayed())).perform(click());

            assertClosed(scenario);
        }
    }

    // ---------------------------------------------------------------------
    // H5. Six wrong guesses lose: word is revealed, loss message shown,
    //     keyboard locked
    // ---------------------------------------------------------------------
    @Test
    public void hangman_sixWrongGuesses_losesAndRevealsWord() throws Exception {
        String word = getHangmanWordFromServer(HANGMAN_PIN_ID);
        List<Character> wrong = wrongLetters(word);
        assertTrue("Word uses too many letters to lose with 6 wrong guesses", wrong.size() >= 7);

        try (ActivityScenario<HangmanActivity> scenario = ActivityScenario.launch(hangmanIntent(HANGMAN_PIN_ID))) {
            SystemClock.sleep(SERVER_WAIT);

            for (int i = 0; i < 6; i++) {
                onView(keyFor(wrong.get(i))).perform(click());
            }

            onView(withId(R.id.hangman_status))
                    .check(matches(withText("Out of guesses! Better luck next time")));
            onView(withId(R.id.hangman_word)).check(matches(withText(spaced(word))));
            onView(keyFor(wrong.get(6))).check(matches(isNotEnabled()));
            onView(withId(R.id.hangman_done_button)).check(matches(isDisplayed()));
        }
    }

    // ---------------------------------------------------------------------
    // H6. Back in the middle of a game asks first: "Keep playing" stays,
    //     "Leave" closes the game
    // ---------------------------------------------------------------------
    @Test
    public void hangman_backMidGame_asksBeforeLeaving() throws Exception {
        String word = getHangmanWordFromServer(HANGMAN_PIN_ID);

        try (ActivityScenario<HangmanActivity> scenario = ActivityScenario.launch(hangmanIntent(HANGMAN_PIN_ID))) {
            SystemClock.sleep(SERVER_WAIT);
            onView(keyFor(word.charAt(0))).perform(click()); // game has started

            pressBackUnconditionally();
            onView(withText("Leave the game?")).check(matches(isDisplayed()));
            onView(withText("Keep playing")).perform(click());
            assertEquals(Lifecycle.State.RESUMED, scenario.getState());

            pressBackUnconditionally();
            onView(withText("Leave")).perform(click());
            assertClosed(scenario);
        }
    }

    // ---------------------------------------------------------------------
    // H7. A pin with no word on the backend shows an error message and the
    //     Done button, with the keyboard locked
    // ---------------------------------------------------------------------
    @Test
    public void hangman_missingWord_showsErrorAndDone() {
        try (ActivityScenario<HangmanActivity> scenario = ActivityScenario.launch(hangmanIntent(MISSING_PIN_ID))) {
            SystemClock.sleep(SERVER_WAIT);

            onView(withId(R.id.hangman_status)).check(matches(anyOf(
                    withText("Couldn't load!!!!"),
                    withText("This game doesn't have a playable word."))));
            onView(withId(R.id.hangman_done_button)).check(matches(isDisplayed()));
            onView(keyFor('A')).check(matches(isNotEnabled()));

            // nothing started, so back just leaves without asking
            pressBackUnconditionally();
            assertClosed(scenario);
        }
    }

    // ===================== hangman helpers =====================

    private static Intent hangmanIntent(int pinId) {
        Intent i = new Intent(ApplicationProvider.getApplicationContext(), HangmanActivity.class);
        i.putExtra(HangmanActivity.EXTRA_PIN_ID, pinId);
        i.putExtra(HangmanActivity.EXTRA_USER_ID, TEST_USER_ID);
        i.putExtra(HangmanActivity.EXTRA_TITLE, "Test Hangman");
        return i;
    }

    /** The on-screen keyboard button for a letter. */
    private static org.hamcrest.Matcher<android.view.View> keyFor(char letter) {
        return allOf(withText(String.valueOf(letter)), isDescendantOfA(withId(R.id.hangman_keyboard)));
    }

    /** Gets the word straight from the backend, cleaned the same way HangmanActivity does. */
    private String getHangmanWordFromServer(int pinId) throws Exception {
        HttpURLConnection conn = (HttpURLConnection)
                new URL(ApiConfig.BASE_URL + "/gamePins/stringData/" + pinId).openConnection();
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);
        StringBuilder body = new StringBuilder();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = in.readLine()) != null) body.append(line);
        } finally {
            conn.disconnect();
        }
        String word = body.toString().replace("\"", "").trim().toUpperCase();
        assertTrue("Pin " + pinId + " has no playable word: '" + word + "'", word.matches("[A-Z]{1,30}"));
        return word;
    }

    private static Set<Character> distinctLetters(String word) {
        Set<Character> letters = new LinkedHashSet<>();
        for (char c : word.toCharArray()) letters.add(c);
        return letters;
    }

    private static List<Character> wrongLetters(String word) {
        List<Character> wrong = new ArrayList<>();
        for (char c = 'A'; c <= 'Z'; c++) {
            if (word.indexOf(c) < 0) wrong.add(c);
        }
        return wrong;
    }

    /** "CAT" -> "C A T" */
    private static String spaced(String word) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < word.length(); i++) {
            sb.append(word.charAt(i));
            if (i < word.length() - 1) sb.append(' ');
        }
        return sb.toString();
    }

    /** "CAT" -> "_ _ _" */
    private static String blanksFor(String word) {
        return spaced(word.replaceAll(".", "_"));
    }

    /** "CAT" with 'C' guessed -> "C _ _" */
    private static String revealed(String word, char guessed) {
        StringBuilder masked = new StringBuilder();
        for (char c : word.toCharArray()) masked.append(c == guessed ? c : '_');
        return spaced(masked.toString());
    }


    /** Waits up to 15 s for the activity to close, then checks that it did. */
    private static void assertClosed(ActivityScenario<?> scenario) {
        long end = SystemClock.uptimeMillis() + 15000;
        while (scenario.getState() != Lifecycle.State.DESTROYED && SystemClock.uptimeMillis() < end) {
            SystemClock.sleep(100);
        }
        assertEquals(Lifecycle.State.DESTROYED, scenario.getState());
    }

    // >>> CHANGE THESE to the real ids from your admin row layout <<<
    private static final int ROW_DELETE_ID = R.id.admin_row_delete;
    private static final int ROW_EDIT_ID   = R.id.admin_row_edit;

    private static final int TAB_USERS = 0;
    private static final int TAB_PINS = 1;
    private static final int TAB_SUBFILTERS = 2;

    // ---------------------------------------------------------------------
    // A1. Users tab (the default) lists every user on the server,
    //     sorted by id, and hides the "Loading..." status
    // ---------------------------------------------------------------------
    @Test
    public void admin_usersTab_showsEveryUserFromServer() throws Exception {
        List<JSONObject> users = sortedById(new JSONArray(http("GET", ApiConfig.BASE_URL + "/users", null)));

        try (ActivityScenario<AdminActivity> scenario = ActivityScenario.launch(adminIntent())) {
            SystemClock.sleep(SERVER_WAIT);

            assertEquals("Rows should match GET /users", users.size(), adminRowCount(scenario));
            if (users.isEmpty()) {
                onView(withId(R.id.admin_status)).check(matches(withText("Nothing here ... total ghost town.")));
            } else {
                onView(withId(R.id.admin_status)).check(matches(
                        androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility(
                                androidx.test.espresso.matcher.ViewMatchers.Visibility.GONE)));
                String firstName = users.get(0).optString("name", "fallbacknoname");
                scrollToRowWithText(firstName);
            }
        }
    }

    // ---------------------------------------------------------------------
    // A2. Pins tab lists every pin on the server and marks dynamic pins
    //     with " !!DYNAMIC"
    // ---------------------------------------------------------------------
    @Test
    public void admin_pinsTab_showsPinsAndMarksDynamic() throws Exception {
        JSONArray pins = new JSONArray(http("GET", ApiConfig.BASE_URL + "/pins", null));
        assertTrue("Backend has no pins - add one before running this test", pins.length() > 0);

        // prefer a dynamic pin so the " !!DYNAMIC" label gets checked
        JSONObject chosen = pins.getJSONObject(0);
        for (int i = 0; i < pins.length(); i++) {
            JSONObject p = pins.optJSONObject(i);
            if (p != null && p.optJSONObject("Lobby") != null) { chosen = p; break; }
        }
        String expectedLabel = chosen.optString("PinName", "fallback_noname")
                + (chosen.optJSONObject("Lobby") != null ? " !!DYNAMIC" : "");

        try (ActivityScenario<AdminActivity> scenario = ActivityScenario.launch(adminIntent())) {
            SystemClock.sleep(SERVER_WAIT);
            selectAdminTab(TAB_PINS);
            SystemClock.sleep(SERVER_WAIT);

            assertEquals("Rows should match GET /pins", pins.length(), adminRowCount(scenario));
            scrollToRowWithText(expectedLabel);
        }
    }

    // ---------------------------------------------------------------------
    // A3. Sub Filters tab shows "name >> BaseFilter", and tapping the
    //     tab again reloads the list
    // ---------------------------------------------------------------------
    @Test
    public void admin_subfiltersTab_showsBaseFilterAndRefreshes() throws Exception {
        String name = uniqueName();
        int id = createThrowawaySubfilter(name);
        try (ActivityScenario<AdminActivity> scenario = ActivityScenario.launch(adminIntent())) {
            SystemClock.sleep(SERVER_WAIT);
            selectAdminTab(TAB_SUBFILTERS);
            SystemClock.sleep(SERVER_WAIT);

            int expectedRows = new JSONArray(http("GET", ApiConfig.BASE_URL + "/subFilter/all", null)).length();
            assertEquals("Rows should match GET /subFilter/all", expectedRows, adminRowCount(scenario));
            scrollToRowWithText(name + " >> Sports");   // created with baseId 0 = Sports

            // tap the same tab again = refresh; the row is still there afterwards
            selectAdminTab(TAB_SUBFILTERS);
            SystemClock.sleep(SERVER_WAIT);
            scrollToRowWithText(name + " >> Sports");
        } finally {
            deleteSubfilterQuietly(id);
        }
    }

    // ---------------------------------------------------------------------
    // A4. Renaming a sub filter saves the new name on the server and
    //     the list shows it
    // ---------------------------------------------------------------------
    @Test
    public void admin_renameSubfilter_updatesServerAndList() throws Exception {
        String oldName = uniqueName();
        String newName = oldName + "X";
        int id = createThrowawaySubfilter(oldName);
        try (ActivityScenario<AdminActivity> scenario = ActivityScenario.launch(adminIntent())) {
            SystemClock.sleep(SERVER_WAIT);
            selectAdminTab(TAB_SUBFILTERS);
            SystemClock.sleep(SERVER_WAIT);

            clickRowButton(oldName, ROW_EDIT_ID);
            SystemClock.sleep(500);
            onView(withText("Rename subfilter")).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).check(matches(isDisplayed()));
            onView(androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom(android.widget.EditText.class))
                    .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                    .check(matches(withText(oldName)))
                    .perform(androidx.test.espresso.action.ViewActions.replaceText(newName));
            onView(withText("Save")).perform(click());
            SystemClock.sleep(SERVER_WAIT);

            assertEquals("Server should have the new name", id, findSubfilterId(newName));
            scrollToRowWithText(newName + " >> Sports");
        } finally {
            deleteSubfilterQuietly(id);
        }
    }

    // ---------------------------------------------------------------------
    // A5. Delete asks for confirmation, and Cancel keeps the item
    // ---------------------------------------------------------------------
    @Test
    public void admin_deleteThenCancel_keepsSubfilter() throws Exception {
        String name = uniqueName();
        int id = createThrowawaySubfilter(name);
        try (ActivityScenario<AdminActivity> scenario = ActivityScenario.launch(adminIntent())) {
            SystemClock.sleep(SERVER_WAIT);
            selectAdminTab(TAB_SUBFILTERS);
            SystemClock.sleep(SERVER_WAIT);

            clickRowButton(name, ROW_DELETE_ID);
            onView(withText("HEY!!!")).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).check(matches(isDisplayed()));
            onView(androidx.test.espresso.matcher.ViewMatchers.withSubstring(
                    "Really delete Sub Filter \"" + name + "\" (id " + id + ")")).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                    .check(matches(isDisplayed()));
            onView(withText("Cancel")).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).perform(click());
            SystemClock.sleep(SERVER_WAIT);

            assertEquals("Cancel must not delete", id, findSubfilterId(name));
            scrollToRowWithText(name);
        } finally {
            deleteSubfilterQuietly(id);
        }
    }

    // ---------------------------------------------------------------------
    // A6. Confirming delete removes the item from the server and the list
    // ---------------------------------------------------------------------
    @Test
    public void admin_deleteConfirmed_removesSubfilter() throws Exception {
        String name = uniqueName();
        int id = createThrowawaySubfilter(name);
        try (ActivityScenario<AdminActivity> scenario = ActivityScenario.launch(adminIntent())) {
            SystemClock.sleep(SERVER_WAIT);
            selectAdminTab(TAB_SUBFILTERS);
            SystemClock.sleep(SERVER_WAIT);

            clickRowButton(name, ROW_DELETE_ID);

            onView(withText("oh yeah, I'm sure")).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).perform(click());
            SystemClock.sleep(SERVER_WAIT);

            assertEquals("Sub filter should be gone from the server", -1, findSubfilterId(name));
            onView(androidx.test.espresso.matcher.ViewMatchers.withSubstring(name))
                    .check(androidx.test.espresso.assertion.ViewAssertions.doesNotExist());
        } finally {
            deleteSubfilterQuietly(id);   // only does something if the test failed early
        }
    }

    // ---------------------------------------------------------------------
// A7. The Go Back button closes the admin screen
// ---------------------------------------------------------------------
    @Test
    public void admin_goBack_closesScreen() {
        try (ActivityScenario<AdminActivity> scenario = ActivityScenario.launch(adminIntent())) {
            SystemClock.sleep(SERVER_WAIT);
            onView(withId(R.id.admin_goback_button)).perform(click());
            assertClosed(scenario);
        }
    }

// ===================== admin helpers =====================

    private static Intent adminIntent() {
        return new Intent(ApplicationProvider.getApplicationContext(), AdminActivity.class);
    }

    private static String uniqueName() {
        return "Espresso" + (System.currentTimeMillis() % 1000000);
    }

    /** Selects a tab of admin_tabs (selecting the current tab again = reselect). */
    private static void selectAdminTab(final int index) {
        onView(withId(R.id.admin_tabs)).perform(new androidx.test.espresso.ViewAction() {
            @Override
            public org.hamcrest.Matcher<android.view.View> getConstraints() {
                return androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom(
                        com.google.android.material.tabs.TabLayout.class);
            }
            @Override
            public String getDescription() {
                return "select tab " + index;
            }
            @Override
            public void perform(androidx.test.espresso.UiController uiController, android.view.View view) {
                com.google.android.material.tabs.TabLayout tabs = (com.google.android.material.tabs.TabLayout) view;
                tabs.getTabAt(index).select();
                uiController.loopMainThreadUntilIdle();
            }
        });
    }

    /** Scrolls the admin list to the row containing this text (fails if there is none). */
    private static void scrollToRowWithText(String text) {
        onView(withId(R.id.admin_list)).perform(
                androidx.test.espresso.contrib.RecyclerViewActions.scrollTo(
                        androidx.test.espresso.matcher.ViewMatchers.hasDescendant(
                                androidx.test.espresso.matcher.ViewMatchers.withSubstring(text))));
    }

    /** Clicks the button with buttonId inside the row containing rowText. */
    private static void clickRowButton(String rowText, final int buttonId) {
        onView(withId(R.id.admin_list)).perform(
                androidx.test.espresso.contrib.RecyclerViewActions.actionOnItem(
                        androidx.test.espresso.matcher.ViewMatchers.hasDescendant(
                                androidx.test.espresso.matcher.ViewMatchers.withSubstring(rowText)),
                        new androidx.test.espresso.ViewAction() {
                            @Override
                            public org.hamcrest.Matcher<android.view.View> getConstraints() {
                                return androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom(android.view.View.class);
                            }
                            @Override
                            public String getDescription() {
                                return "click child view " + buttonId;
                            }
                            @Override
                            public void perform(androidx.test.espresso.UiController uiController, android.view.View row) {
                                android.view.View button = row.findViewById(buttonId);
                                assertTrue("Row has no view with that id - check ROW_DELETE_ID / ROW_EDIT_ID",
                                        button != null);
                                button.performClick();
                                uiController.loopMainThreadUntilIdle();
                            }
                        }));
    }

    private static int adminRowCount(ActivityScenario<AdminActivity> scenario) {
        final int[] count = {-1};
        scenario.onActivity(activity -> {
            androidx.recyclerview.widget.RecyclerView list = activity.findViewById(R.id.admin_list);
            count[0] = list.getAdapter().getItemCount();
        });
        return count[0];
    }

    private static List<JSONObject> sortedById(JSONArray array) {
        List<JSONObject> items = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject o = array.optJSONObject(i);
            if (o != null) items.add(o);
        }
        java.util.Collections.sort(items, (a, b) -> Integer.compare(a.optInt("id"), b.optInt("id")));
        return items;
    }

    /** POSTs a new sub filter (baseId 0 = Sports) and returns its id. */
    private static int createThrowawaySubfilter(String name) throws Exception {
        JSONObject body = new JSONObject();
        body.put("name", name);
        body.put("baseId", 0);
        http("POST", ApiConfig.BASE_URL + "/subFilter", body.toString());
        int id = findSubfilterId(name);
        assertTrue("Couldn't create test sub filter '" + name + "' with POST /subFilter", id != -1);
        return id;
    }

    /** id of the sub filter with this exact name, or -1 if there is none. */
    private static int findSubfilterId(String name) throws Exception {
        JSONArray all = new JSONArray(http("GET", ApiConfig.BASE_URL + "/subFilter/all", null));
        for (int i = 0; i < all.length(); i++) {
            JSONObject o = all.optJSONObject(i);
            if (o != null && name.equals(o.optString("name"))) return o.optInt("id", -1);
        }
        return -1;
    }

    private static void deleteSubfilterQuietly(int id) {
        if (id == -1) return;
        try {
            if (findSubfilterIdById(id)) http("DELETE", ApiConfig.BASE_URL + "/subFilter/" + id, null);
        } catch (Exception ignored) { }
    }

    private static boolean findSubfilterIdById(int id) throws Exception {
        JSONArray all = new JSONArray(http("GET", ApiConfig.BASE_URL + "/subFilter/all", null));
        for (int i = 0; i < all.length(); i++) {
            JSONObject o = all.optJSONObject(i);
            if (o != null && o.optInt("id", -1) == id) return true;
        }
        return false;
    }

    /**
     * Small HTTP helper for setting up and checking data. Fails on HTTP 400+.
     * Retries up to 3 times when it can't even connect (nothing was sent, so retrying is safe).
     */
    private static String http(String method, String url, String jsonBody) throws Exception {
        for (int attempt = 1; ; attempt++) {
            try {
                return httpOnce(method, url, jsonBody);
            } catch (java.net.ConnectException | java.net.SocketTimeoutException e) {
                boolean connectFailed = e instanceof java.net.ConnectException
                        || (e.getMessage() != null && e.getMessage().contains("failed to connect"));
                if (!connectFailed || attempt >= 3) throw e;
                SystemClock.sleep(1000);
            }
        }
    }

    private static String httpOnce(String method, String url, String jsonBody) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod(method);
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);
        if (jsonBody != null) {
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            try (java.io.OutputStream out = conn.getOutputStream()) {
                out.write(jsonBody.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            }
        }
        int code = conn.getResponseCode();
        java.io.InputStream stream = code < 400 ? conn.getInputStream() : conn.getErrorStream();
        StringBuilder body = new StringBuilder();
        if (stream != null) {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(stream))) {
                String line;
                while ((line = in.readLine()) != null) body.append(line);
            }
        }
        conn.disconnect();
        if (code >= 400) {
            throw new AssertionError(method + " " + url + " -> HTTP " + code + " " + body);
        }
        return body.toString();
    }

    // ---------------------------------------------------------------------
// A8. Each row shows "#id", and the edit pencil only appears on
//     the Sub Filters tab (delete is always there)
// ---------------------------------------------------------------------
    @Test
    public void admin_rows_showIdAndPencilOnlyOnSubfilters() throws Exception {
        List<JSONObject> users = sortedById(new JSONArray(http("GET", ApiConfig.BASE_URL + "/users", null)));
        assertTrue("Backend has no users", !users.isEmpty());
        JSONObject firstUser = users.get(0);

        String name = uniqueName();
        int id = createThrowawaySubfilter(name);
        try (ActivityScenario<AdminActivity> scenario = ActivityScenario.launch(adminIntent())) {
            SystemClock.sleep(SERVER_WAIT);

            // Users tab: no pencil
            checkRow(firstUser.optString("name"), "#" + firstUser.optInt("id"), false);

            // Sub Filters tab: pencil shown
            selectAdminTab(TAB_SUBFILTERS);
            SystemClock.sleep(SERVER_WAIT);
            checkRow(name, "#" + id, true);
        } finally {
            deleteSubfilterQuietly(id);
        }
    }

    /** Checks the row containing rowText: its id text, pencil visibility, and that delete is shown. */
    private static void checkRow(String rowText, final String expectedId, final boolean pencilVisible) {
        onView(withId(R.id.admin_list)).perform(
                androidx.test.espresso.contrib.RecyclerViewActions.actionOnItem(
                        androidx.test.espresso.matcher.ViewMatchers.hasDescendant(
                                androidx.test.espresso.matcher.ViewMatchers.withSubstring(rowText)),
                        new androidx.test.espresso.ViewAction() {
                            @Override
                            public org.hamcrest.Matcher<android.view.View> getConstraints() {
                                return androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom(android.view.View.class);
                            }
                            @Override
                            public String getDescription() {
                                return "check admin row";
                            }
                            @Override
                            public void perform(androidx.test.espresso.UiController ui, android.view.View row) {
                                android.widget.TextView idView = row.findViewById(R.id.admin_row_id);
                                assertEquals(expectedId, idView.getText().toString());
                                assertEquals(pencilVisible ? android.view.View.VISIBLE : android.view.View.GONE,
                                        row.findViewById(R.id.admin_row_edit).getVisibility());
                                assertEquals(android.view.View.VISIBLE,
                                        row.findViewById(R.id.admin_row_delete).getVisibility());
                            }
                        }));
    }

    // >>> CHANGE THIS to a test user's id (its photos get wiped!) <<<
    private static final int PHOTO_USER_ID = 11;
    private static final int NO_SUCH_USER_ID = 999999;

    // ---------------------------------------------------------------------
    // P1. Opening the library without a user id closes it right away
    // ---------------------------------------------------------------------
    @Test
    public void photoLibrary_withoutUserId_closes() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), PhotoLibraryActivity.class);
        try (ActivityScenario<PhotoLibraryActivity> scenario = ActivityScenario.launch(intent)) {
            assertClosed(scenario);
        }
    }

    // ---------------------------------------------------------------------
    // P2. Photos stored on the server show up in the grid
    // ---------------------------------------------------------------------
    @Test
    public void photoLibrary_showsPhotosFromServer() throws Exception {
        clearServerPhotos(PHOTO_USER_ID);
        try {
            uploadToServer(PHOTO_USER_ID, makeJpeg(android.graphics.Color.RED));
            uploadToServer(PHOTO_USER_ID, makeJpeg(android.graphics.Color.BLUE));
            assertEquals(2, serverPhotos(PHOTO_USER_ID).size());

            try (ActivityScenario<PhotoLibraryActivity> scenario = ActivityScenario.launch(photoIntent(PHOTO_USER_ID))) {
                waitUntil("grid should show the 2 server photos", () -> photoGridCount(scenario) == 2);

                onView(withId(R.id.photo_lib_title)).check(matches(withText("PHOTO LIBRARY")));
                onView(withId(R.id.photo_lib_status)).check(matches(
                        androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility(
                                androidx.test.espresso.matcher.ViewMatchers.Visibility.GONE)));
                onView(withId(R.id.photo_lib_add_button)).check(matches(
                        androidx.test.espresso.matcher.ViewMatchers.isEnabled()));
            }
        } finally {
            clearServerPhotos(PHOTO_USER_ID);
        }
    }

    // ---------------------------------------------------------------------
    // P3. Picking an image (photo picker is stubbed) shrinks it, uploads it,
    //     and it appears in the grid and on the server
    // ---------------------------------------------------------------------
    @Test
    public void photoLibrary_addPhoto_uploadsPickedImage() throws Exception {
        clearServerPhotos(PHOTO_USER_ID);
        try {
            // a real JPEG file the "picker" will hand back
            java.io.File file = new java.io.File(
                    ApplicationProvider.getApplicationContext().getCacheDir(), "espresso_pick.jpg");
            try (java.io.FileOutputStream out = new java.io.FileOutputStream(file)) {
                out.write(makeJpeg(android.graphics.Color.GREEN));
            }
            Intent pickedResult = new Intent().setData(android.net.Uri.fromFile(file));

            // answer the photo picker instead of opening the real one
            androidx.test.espresso.intent.Intents.intending(org.hamcrest.Matchers.anyOf(
                            androidx.test.espresso.intent.matcher.IntentMatchers.hasAction("android.provider.action.PICK_IMAGES"),
                            androidx.test.espresso.intent.matcher.IntentMatchers.hasAction("androidx.activity.result.contract.action.PICK_IMAGES"),
                            androidx.test.espresso.intent.matcher.IntentMatchers.hasAction(Intent.ACTION_OPEN_DOCUMENT),
                            androidx.test.espresso.intent.matcher.IntentMatchers.hasAction(Intent.ACTION_GET_CONTENT)))
                    .respondWith(new android.app.Instrumentation.ActivityResult(android.app.Activity.RESULT_OK, pickedResult));

            try (ActivityScenario<PhotoLibraryActivity> scenario = ActivityScenario.launch(photoIntent(PHOTO_USER_ID))) {
                waitUntil("empty library should finish loading", () -> isAddEnabled(scenario));
                onView(withId(R.id.photo_lib_status))
                        .check(matches(withText("NO PHOTOS YET, ADD ONE ALREADY!")));

                onView(withId(R.id.photo_lib_add_button)).perform(click());

                waitUntil("picked photo should appear in the grid", () -> photoGridCount(scenario) == 1);
                assertEquals("picked photo should be on the server", 1, serverPhotos(PHOTO_USER_ID).size());
            }
        } finally {
            clearServerPhotos(PHOTO_USER_ID);
        }
    }

    // ---------------------------------------------------------------------
    // P4. Tapping a photo opens the viewer; Close keeps it, Delete removes it
    //     from the grid and the server
    // ---------------------------------------------------------------------
    @Test
    public void photoLibrary_viewer_closeKeeps_deleteRemoves() throws Exception {
        clearServerPhotos(PHOTO_USER_ID);
        try {
            uploadToServer(PHOTO_USER_ID, makeJpeg(android.graphics.Color.RED));

            try (ActivityScenario<PhotoLibraryActivity> scenario = ActivityScenario.launch(photoIntent(PHOTO_USER_ID))) {
                waitUntil("grid should show 1 photo", () -> photoGridCount(scenario) == 1);

                // open and close the viewer: nothing changes
                tapPhoto(0);
                onView(withText("Close"))
                        .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                        .perform(click());
                SystemClock.sleep(500);
                assertEquals(1, photoGridCount(scenario));
                assertEquals(1, serverPhotos(PHOTO_USER_ID).size());

                // open again and delete
                tapPhoto(0);
                onView(withText("Delete"))
                        .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                        .perform(click());

                waitUntil("grid should be empty after delete", () -> photoGridCount(scenario) == 0);
                assertEquals("photo should be gone from the server", 0, serverPhotos(PHOTO_USER_ID).size());
                onView(withId(R.id.photo_lib_status))
                        .check(matches(withText("NO PHOTOS YET, ADD ONE ALREADY!")));
            }
        } finally {
            clearServerPhotos(PHOTO_USER_ID);
        }
    }

    // ---------------------------------------------------------------------
    // P5. "Black and White" replaces the photo with a gray copy:
    //     the original is deleted and the new one has no color
    // ---------------------------------------------------------------------
    @Test
    public void photoLibrary_blackAndWhite_replacesWithGrayCopy() throws Exception {
        clearServerPhotos(PHOTO_USER_ID);
        try {
            uploadToServer(PHOTO_USER_ID, makeJpeg(android.graphics.Color.RED));
            final String originalId = String.valueOf(serverPhotos(PHOTO_USER_ID).get(0).id);

            try (ActivityScenario<PhotoLibraryActivity> scenario = ActivityScenario.launch(photoIntent(PHOTO_USER_ID))) {
                waitUntil("grid should show 1 photo", () -> photoGridCount(scenario) == 1);

                tapPhoto(0);
                onView(withText("Black and White"))
                        .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                        .perform(click());

                // server ends up with exactly one photo, and it is not the original
                waitUntil("original should be replaced by a new photo", () -> {
                    List<PhotoObject> now = serverPhotos(PHOTO_USER_ID);
                    return now.size() == 1 && !String.valueOf(now.get(0).id).equals(originalId);
                });
                waitUntil("grid should show the 1 replaced photo", () -> photoGridCount(scenario) == 1
                        && isAddEnabled(scenario));

                // the new photo is gray: red, green and blue are (almost) equal
                PhotoObject replaced = serverPhotos(PHOTO_USER_ID).get(0);
                android.graphics.Bitmap bmp = ImageUtilities.decodeBytes(replaced.data, ImageUtilities.MAX_SIDE);
                assertTrue("new photo should decode", bmp != null);
                int px = bmp.getPixel(bmp.getWidth() / 2, bmp.getHeight() / 2);
                int r = android.graphics.Color.red(px), g = android.graphics.Color.green(px), b = android.graphics.Color.blue(px);
                assertTrue("pixel should be gray but was r=" + r + " g=" + g + " b=" + b,
                        Math.abs(r - g) <= 10 && Math.abs(g - b) <= 10);
            }
        } finally {
            clearServerPhotos(PHOTO_USER_ID);
        }
    }

    // ---------------------------------------------------------------------
    // P6. A user the server can't load photos for: loading ends, a message
    //     is shown, and the add button is usable again
    // ---------------------------------------------------------------------
    @Test
    public void photoLibrary_unknownUser_stopsLoadingAndShowsMessage() throws Exception {
        try (ActivityScenario<PhotoLibraryActivity> scenario = ActivityScenario.launch(photoIntent(NO_SUCH_USER_ID))) {
            waitUntil("loading should finish", () -> isAddEnabled(scenario));

            assertEquals(0, photoGridCount(scenario));
            onView(withId(R.id.photo_lib_status)).check(matches(isDisplayed()));
            onView(withId(R.id.photo_lib_status)).check(matches(org.hamcrest.Matchers.not(
                    androidx.test.espresso.matcher.ViewMatchers.withSubstring("Cooking fresh photos"))));
        }
    }

    // ---------------------------------------------------------------------
    // P7. The back button closes the library
    // ---------------------------------------------------------------------
    @Test
    public void photoLibrary_backButton_closes() throws Exception {
        try (ActivityScenario<PhotoLibraryActivity> scenario = ActivityScenario.launch(photoIntent(PHOTO_USER_ID))) {
            waitUntil("library should finish loading", () -> isAddEnabled(scenario));
            onView(withId(R.id.photo_lib_back_button)).perform(click());
            assertClosed(scenario);
        }
    }

    // ===================== photo helpers =====================

    private static Intent photoIntent(int userId) {
        Intent i = new Intent(ApplicationProvider.getApplicationContext(), PhotoLibraryActivity.class);
        i.putExtra(PhotoLibraryActivity.EXTRA_USER_ID, userId);
        return i;
    }

    /** A small solid-color JPEG made with the app's own ImageUtilities. */
    private static byte[] makeJpeg(int color) {
        android.graphics.Bitmap bmp = android.graphics.Bitmap.createBitmap(200, 200, android.graphics.Bitmap.Config.ARGB_8888);
        bmp.eraseColor(color);
        byte[] jpeg = ImageUtilities.toJPEG(bmp);
        bmp.recycle();
        return jpeg;
    }

    private static void tapPhoto(int position) {
        onView(withId(R.id.photo_lib_grid)).perform(
                androidx.test.espresso.contrib.RecyclerViewActions.actionOnItemAtPosition(position, click()));
        SystemClock.sleep(500); // let the viewer dialog open
    }

    private static int photoGridCount(ActivityScenario<PhotoLibraryActivity> scenario) {
        final int[] count = {-1};
        scenario.onActivity(activity -> {
            androidx.recyclerview.widget.RecyclerView grid = activity.findViewById(R.id.photo_lib_grid);
            count[0] = grid.getAdapter().getItemCount();
        });
        return count[0];
    }

    /** The add button is enabled only when the screen isn't busy loading/uploading. */
    private static boolean isAddEnabled(ActivityScenario<PhotoLibraryActivity> scenario) {
        final boolean[] enabled = {false};
        scenario.onActivity(activity -> enabled[0] = activity.findViewById(R.id.photo_lib_add_button).isEnabled());
        return enabled[0];
    }

    /** Polls a condition for up to 20 s (network + image work is slow on emulators). */
    private static void waitUntil(String what, java.util.concurrent.Callable<Boolean> condition) throws Exception {
        long end = SystemClock.uptimeMillis() + 20000;
        while (SystemClock.uptimeMillis() < end) {
            if (condition.call()) return;
            SystemClock.sleep(250);
        }
        assertTrue("Timed out: " + what, condition.call());
    }

    // --- server access through the app's own PhotoControls (waits for the callback) ---

    private static List<PhotoObject> serverPhotos(int userId) throws Exception {
        final java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
        final JSONArray[] result = {null};
        final String[] error = {null};
        PhotoControls.list(ApplicationProvider.getApplicationContext(), userId, new PhotoControls.Callback<JSONArray>() {
            @Override public void onSuccess(JSONArray array) { result[0] = array; done.countDown(); }
            @Override public void onError(String message) { error[0] = message; done.countDown(); }
        });
        assertTrue("PhotoControls.list timed out", done.await(15, java.util.concurrent.TimeUnit.SECONDS));
        if (error[0] != null) throw new AssertionError("PhotoControls.list failed: " + error[0]);
        return PhotoControls.parse(result[0]);
    }

    private static void uploadToServer(int userId, byte[] jpeg) throws Exception {
        final java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
        final String[] error = {null};
        PhotoControls.upload(ApplicationProvider.getApplicationContext(), userId, jpeg, new PhotoControls.Callback<Void>() {
            @Override public void onSuccess(Void v) { done.countDown(); }
            @Override public void onError(String message) { error[0] = message; done.countDown(); }
        });
        assertTrue("PhotoControls.upload timed out", done.await(15, java.util.concurrent.TimeUnit.SECONDS));
        if (error[0] != null) throw new AssertionError("PhotoControls.upload failed: " + error[0]);
    }

    /** Deletes every photo of this (TEST!) user so each test starts from an empty library. */
    private static void clearServerPhotos(int userId) throws Exception {
        for (PhotoObject p : serverPhotos(userId)) {
            final java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
            PhotoControls.delete(ApplicationProvider.getApplicationContext(), p.id, new PhotoControls.Callback<Void>() {
                @Override public void onSuccess(Void v) { done.countDown(); }
                @Override public void onError(String message) { done.countDown(); }
            });
            done.await(15, java.util.concurrent.TimeUnit.SECONDS);
        }
    }

    // =====================================================================
    // =====================================================================
    //  RSVP PIN INFO WINDOW (RsvpinInfoWindow)
    // =====================================================================
    // =====================================================================

    // The RSVP pin is looked up on the backend (first one with a free spot), see rsvpPinId()
    // the guest who RSVPs (must be a real user on the backend)
    private static final int RSVP_GUEST_ID = TEST_USER_ID;
    // host id is only compared inside the window, it is never sent to the server
    private static final int RSVP_HOST_ID = 424242;
    private static final String RSVP_URL = ApiConfig.BASE_URL + "/rsvpins";
    private static final String RSVP_TITLE = "Espresso RSVP";
    private static final String RSVP_DESCRIPTION = "rsvp description";

    private Marker rsvpMarker;
    private RsvpinInfoWindow rsvpWindow;

    // ---------------------------------------------------------------------
    // R1. Guest view: title, description, spots and buttons are shown;
    //     RSVP puts the guest on the list, Decline takes them off again
    // ---------------------------------------------------------------------
    @Test
    public void rsvp_guest_rsvpThenDecline_updatesButtonsAndServer() throws Exception {
        leaveQuietly(rsvpPinId(), RSVP_GUEST_ID);
        final int spots = spotsOnServer(rsvpPinId());
        assertTrue("RSVP pin " + rsvpPinId() + " is full - free a spot first", spots > 0);
        try {
            SystemClock.sleep(SERVER_WAIT);
            openRsvpWindow(rsvpPinJson(rsvpPinId(), RSVP_HOST_ID), RSVP_GUEST_ID);
            waitForText(R.id.rsvp_pin_spots_text, spotsLabel(spots));

            onView(withId(R.id.rsvp_pin_title_text)).check(matches(withText(RSVP_TITLE)));
            onView(withId(R.id.rsvp_pin_description_text)).check(matches(withText(RSVP_DESCRIPTION)));
            onView(withId(R.id.rsvp_pin_guest_group)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));
            onView(withId(R.id.rsvp_pin_host_group)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
            onView(withId(R.id.rsvp_pin_deleteIcon)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
            onView(withId(R.id.rsvp_pin_rsvp_button)).check(matches(withText("RSVP")));
            onView(withId(R.id.rsvp_pin_rsvp_button)).check(matches(isEnabled()));
            onView(withId(R.id.rsvp_pin_decline_button)).check(matches(isNotEnabled()));

            // RSVP
            onView(withId(R.id.rsvp_pin_rsvp_button)).perform(forceClick());
            waitForText(R.id.rsvp_pin_rsvp_button, "You're going");
            onView(withId(R.id.rsvp_pin_rsvp_button)).check(matches(isNotEnabled()));
            onView(withId(R.id.rsvp_pin_decline_button)).check(matches(isEnabled()));
            assertTrue("server should have the guest on the list", attendingOnServer(rsvpPinId(), RSVP_GUEST_ID));
            waitForText(R.id.rsvp_pin_spots_text, spotsLabel(spots - 1));

            // Decline
            onView(withId(R.id.rsvp_pin_decline_button)).perform(forceClick());
            waitForText(R.id.rsvp_pin_rsvp_button, "RSVP");
            onView(withId(R.id.rsvp_pin_decline_button)).check(matches(isNotEnabled()));
            assertFalse("server should have removed the guest", attendingOnServer(rsvpPinId(), RSVP_GUEST_ID));
            waitForText(R.id.rsvp_pin_spots_text, spotsLabel(spots));
        } finally {
            leaveQuietly(rsvpPinId(), RSVP_GUEST_ID);
        }
    }

    // ---------------------------------------------------------------------
    // R2. A guest who is already on the list sees "You're going" when the
    //     window opens
    // ---------------------------------------------------------------------
    @Test
    public void rsvp_guestAlreadyAttending_showsYoureGoing() throws Exception {
        leaveQuietly(rsvpPinId(), RSVP_GUEST_ID);
        assertTrue("RSVP pin " + rsvpPinId() + " is full - free a spot first", spotsOnServer(rsvpPinId()) > 0);
        http("POST", RSVP_URL + "/" + rsvpPinId() + "/join/" + RSVP_GUEST_ID, "");
        try {
            SystemClock.sleep(SERVER_WAIT);
            openRsvpWindow(rsvpPinJson(rsvpPinId(), RSVP_HOST_ID), RSVP_GUEST_ID);

            waitForText(R.id.rsvp_pin_rsvp_button, "You're going");
            onView(withId(R.id.rsvp_pin_rsvp_button)).check(matches(isNotEnabled()));
            onView(withId(R.id.rsvp_pin_decline_button)).check(matches(isEnabled()));
        } finally {
            leaveQuietly(rsvpPinId(), RSVP_GUEST_ID);
        }
    }

    // ---------------------------------------------------------------------
    // R3. If the guest joined somewhere else after the window opened, RSVP
    //     gets HTTP 409 and the window re-syncs to "You're going"
    // ---------------------------------------------------------------------
    @Test
    public void rsvp_joinConflict_resyncsWithServer() throws Exception {
        leaveQuietly(rsvpPinId(), RSVP_GUEST_ID);
        final int spots = spotsOnServer(rsvpPinId());
        assertTrue("RSVP pin " + rsvpPinId() + " is full - free a spot first", spots > 0);
        try {
            SystemClock.sleep(SERVER_WAIT);
            openRsvpWindow(rsvpPinJson(rsvpPinId(), RSVP_HOST_ID), RSVP_GUEST_ID);
            waitForText(R.id.rsvp_pin_spots_text, spotsLabel(spots));
            onView(withId(R.id.rsvp_pin_rsvp_button)).check(matches(withText("RSVP")));

            // join behind the window's back, then press RSVP -> 409
            http("POST", RSVP_URL + "/" + rsvpPinId() + "/join/" + RSVP_GUEST_ID, "");
            onView(withId(R.id.rsvp_pin_rsvp_button)).perform(forceClick());

            waitForText(R.id.rsvp_pin_rsvp_button, "You're going");
            waitForText(R.id.rsvp_pin_spots_text, spotsLabel(spots - 1));

            // leave behind the window's back, then press Decline: either way it ends on "RSVP"
            leaveQuietly(rsvpPinId(), RSVP_GUEST_ID);
            onView(withId(R.id.rsvp_pin_decline_button)).perform(forceClick());
            waitForText(R.id.rsvp_pin_rsvp_button, "RSVP");
        } finally {
            leaveQuietly(rsvpPinId(), RSVP_GUEST_ID);
        }
    }

    // ---------------------------------------------------------------------
    // R4. Host view: host controls and delete icon are shown, guest buttons
    //     are hidden, and Attendees lists the people on the server's list
    // ---------------------------------------------------------------------
    @Test
    public void rsvp_host_seesHostControls_andAttendeeList() throws Exception {
        leaveQuietly(rsvpPinId(), RSVP_GUEST_ID);
        assertTrue("RSVP pin " + rsvpPinId() + " is full - free a spot first", spotsOnServer(rsvpPinId()) > 0);
        http("POST", RSVP_URL + "/" + rsvpPinId() + "/join/" + RSVP_GUEST_ID, "");
        try {
            int attendees = new JSONArray(http("GET", RSVP_URL + "/" + rsvpPinId() + "/participants", null)).length();
            String guestName = userNameOnServer(RSVP_GUEST_ID);
            final int spots = spotsOnServer(rsvpPinId());

            SystemClock.sleep(SERVER_WAIT);
            openRsvpWindow(rsvpPinJson(rsvpPinId(), RSVP_HOST_ID), RSVP_HOST_ID);
            waitForText(R.id.rsvp_pin_spots_text, spotsLabel(spots));

            onView(withId(R.id.rsvp_pin_host_group)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));
            onView(withId(R.id.rsvp_pin_guest_group)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
            onView(withId(R.id.rsvp_pin_deleteIcon)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));

            onView(withId(R.id.rsvp_pin_attendees_button)).perform(forceClick());
            SystemClock.sleep(SERVER_WAIT); // participants + users requests

            onView(withText("Attendees (" + attendees + ")"))
                    .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                    .check(matches(isDisplayed()));
            onView(withText(guestName))
                    .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                    .check(matches(isDisplayed()));
            onView(withText("Close"))
                    .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                    .perform(click());
        } finally {
            leaveQuietly(rsvpPinId(), RSVP_GUEST_ID);
        }
    }

    // ---------------------------------------------------------------------
    // R5. Host delete removes the pin from the server and the map
    //     (creator given on the pin itself instead of its note)
    // ---------------------------------------------------------------------
    @Test
    public void rsvp_hostDelete_removesPinFromServerAndMap() throws Exception {
        String name = "EspressoDel" + (System.currentTimeMillis() % 1000000);
        int pinId = createThrowawayPin(name);
        try {
            JSONObject pin = new JSONObject()
                    .put("id", pinId)
                    .put("PinName", name)
                    .put("Note", new JSONObject().put("note", RSVP_DESCRIPTION))
                    .put("user", new JSONObject().put("id", RSVP_HOST_ID));

            SystemClock.sleep(SERVER_WAIT);
            openRsvpWindow(pin, RSVP_HOST_ID);
            onView(withId(R.id.rsvp_pin_deleteIcon)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));

            onView(withId(R.id.rsvp_pin_deleteIcon)).perform(forceClick());

            waitUntil("marker should be removed from the map", () -> !rsvpMarkerOnMap());
            waitUntil("info window should close", () -> !rsvpWindowOpen());
            assertFalse("pin should be gone from the server", pinExistsOnServer(pinId));
        } finally {
            deletePinQuietly(pinId);
        }
    }

    // ---------------------------------------------------------------------
    // R6. Cancel closes the info window
    // ---------------------------------------------------------------------
    @Test
    public void rsvp_cancel_closesWindow() throws Exception {
        SystemClock.sleep(SERVER_WAIT);
        openRsvpWindow(rsvpPinJson(rsvpPinId(), RSVP_HOST_ID), RSVP_GUEST_ID);
        assertTrue(rsvpWindowOpen());

        onView(withId(R.id.rsvp_pin_cancel_button)).perform(forceClick());
        waitUntil("info window should close", () -> !rsvpWindowOpen());
    }

    // ---------------------------------------------------------------------
    // R7. A pin without an id: no server calls, buttons do nothing,
    //     window stays open and no attendee dialog appears
    // ---------------------------------------------------------------------
    @Test
    public void rsvp_pinWithoutId_buttonsDoNothing() throws Exception {
        SystemClock.sleep(SERVER_WAIT);
        openRsvpWindow(rsvpPinJson(-1, RSVP_HOST_ID), RSVP_GUEST_ID);

        onView(withId(R.id.rsvp_pin_rsvp_button)).perform(forceClick());
        onView(withId(R.id.rsvp_pin_decline_button)).perform(forceClick());
        onView(withId(R.id.rsvp_pin_attendees_button)).perform(forceClick());
        onView(withId(R.id.rsvp_pin_deleteIcon)).perform(forceClick());
        SystemClock.sleep(1000);

        assertTrue("window should still be open", rsvpWindowOpen());
        assertTrue("marker should still be on the map", rsvpMarkerOnMap());
        onView(withId(R.id.rsvp_pin_rsvp_button)).check(matches(withText("RSVP")));
        onView(androidx.test.espresso.matcher.ViewMatchers.withSubstring("Attendees ("))
                .check(androidx.test.espresso.assertion.ViewAssertions.doesNotExist());
    }

    // ===================== rsvp helpers =====================

    /** Puts a marker with this pin at the map centre and opens an RsvpinInfoWindow on it. */
    private void openRsvpWindow(final JSONObject pin, final int viewerId) {
        rule.getScenario().onActivity(activity -> {
            MapView map = activity.findViewById(R.id.map_view);
            org.osmdroid.views.overlay.infowindow.InfoWindow.closeAllInfoWindowsOn(map);
            org.osmdroid.api.IGeoPoint c = map.getMapCenter();
            Marker m = new Marker(map);
            m.setPosition(new org.osmdroid.util.GeoPoint(c.getLatitude(), c.getLongitude()));
            m.setTitle(pin.optString("PinName", "Pin"));
            m.setRelatedObject(pin);
            RsvpinInfoWindow w = new RsvpinInfoWindow(map, viewerId);
            m.setInfoWindow(w);
            map.getOverlays().add(m);
            m.showInfoWindow();
            map.invalidate();
            rsvpMarker = m;
            rsvpWindow = w;
        });
        SystemClock.sleep(ANIM_WAIT);
    }

    private boolean rsvpWindowOpen() {
        AtomicBoolean open = new AtomicBoolean(false);
        rule.getScenario().onActivity(activity -> open.set(rsvpWindow != null && rsvpWindow.isOpen()));
        return open.get();
    }

    private boolean rsvpMarkerOnMap() {
        AtomicBoolean found = new AtomicBoolean(false);
        rule.getScenario().onActivity(activity -> {
            MapView map = activity.findViewById(R.id.map_view);
            found.set(map.getOverlays().contains(rsvpMarker));
        });
        return found.get();
    }

    private static JSONObject rsvpPinJson(int pinId, int creatorId) throws Exception {
        JSONObject note = new JSONObject()
                .put("note", RSVP_DESCRIPTION)
                .put("user", new JSONObject().put("id", creatorId));
        JSONObject pin = new JSONObject()
                .put("PinName", RSVP_TITLE)
                .put("Note", note);
        if (pinId != -1) pin.put("id", pinId);
        return pin;
    }

    private static String spotsLabel(int spots) {
        return spots == 0 ? "Full" : "Spots left: " + spots;
    }

    private static int spotsOnServer(int pinId) throws Exception {
        return Integer.parseInt(http("GET", RSVP_URL + "/" + pinId + "/available", null).trim());
    }

    private static boolean attendingOnServer(int pinId, int userId) throws Exception {
        return "true".equalsIgnoreCase(
                http("GET", RSVP_URL + "/" + pinId + "/check/" + userId, null).replace("\"", "").trim());
    }

    private static void leaveQuietly(int pinId, int userId) {
        try {
            http("DELETE", RSVP_URL + "/" + pinId + "/leave/" + userId, null);
        } catch (Throwable ignored) { }   // fine if they weren't on the list
    }

    /** The name the attendee dialog shows for this user (same fallback as RsvpinInfoWindow). */
    private static String userNameOnServer(int userId) throws Exception {
        JSONArray users = new JSONArray(http("GET", ApiConfig.BASE_URL + "/users", null));
        for (int i = 0; i < users.length(); i++) {
            JSONObject u = users.optJSONObject(i);
            if (u != null && u.optInt("id", -1) == userId) {
                String name = u.optString("name", "");
                return name.isEmpty() ? "User #" + userId : name;
            }
        }
        return "User #" + userId;
    }

    /** Text of a TextView/Button anywhere in the map activity (info windows live inside the MapView). */
    private String viewText(final int id) {
        final String[] text = {null};
        rule.getScenario().onActivity(activity -> {
            android.view.View v = activity.findViewById(id);
            if (v instanceof android.widget.TextView) {
                text[0] = ((android.widget.TextView) v).getText().toString();
            }
        });
        return text[0];
    }

    private void waitForText(final int id, final String expected) throws Exception {
        waitUntil("view should show '" + expected + "' but shows '" + viewText(id) + "'",
                () -> expected.equals(viewText(id)));
    }

    /** Clicks a view by calling performClick(), so it works even if the view is partly off screen. */
    private static androidx.test.espresso.ViewAction forceClick() {
        return new androidx.test.espresso.ViewAction() {
            @Override
            public org.hamcrest.Matcher<android.view.View> getConstraints() {
                return androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom(android.view.View.class);
            }
            @Override
            public String getDescription() {
                return "performClick()";
            }
            @Override
            public void perform(androidx.test.espresso.UiController uiController, android.view.View view) {
                view.performClick();
                uiController.loopMainThreadUntilIdle();
            }
        };
    }

    // ---------- pin helpers (shared with the Add Pin tests) ----------

    private static final double TEST_PIN_LAT = 42.0267;
    private static final double TEST_PIN_LNG = -93.6465;

    /** POSTs a plain pin like AddPinDialogFragment does and returns its id. */
    private static int createThrowawayPin(String name) throws Exception {
        JSONObject note = new JSONObject()
                .put("note", "espresso")
                .put("user", new JSONObject().put("id", TEST_USER_ID));
        JSONObject body = new JSONObject()
                .put("PinName", name)
                .put("Pin_Lat", TEST_PIN_LAT)
                .put("Pin_Long", TEST_PIN_LNG)
                .put("FilterId", 0)
                .put("Note", note)
                .put("Duration", 100.0);
        http("POST", ApiConfig.BASE_URL + "/pins", body.toString());
        int id = findPinIdByName(name);
        assertTrue("Couldn't create test pin '" + name + "' with POST /pins", id != -1);
        return id;
    }

    /** The pin with this exact name from GET /pins, or null. */
    private static JSONObject findPinByName(String name) throws Exception {
        JSONArray pins = new JSONArray(http("GET", ApiConfig.BASE_URL + "/pins", null));
        for (int i = 0; i < pins.length(); i++) {
            JSONObject p = pins.optJSONObject(i);
            if (p != null && name.equals(p.optString("PinName"))) return p;
        }
        return null;
    }

    private static int findPinIdByName(String name) throws Exception {
        JSONObject p = findPinByName(name);
        return p == null ? -1 : p.optInt("id", -1);
    }

    private static boolean pinExistsOnServer(int id) throws Exception {
        JSONArray pins = new JSONArray(http("GET", ApiConfig.BASE_URL + "/pins", null));
        for (int i = 0; i < pins.length(); i++) {
            JSONObject p = pins.optJSONObject(i);
            if (p != null && p.optInt("id", -1) == id) return true;
        }
        return false;
    }

    private static void deletePinQuietly(int id) {
        if (id == -1) return;
        try {
            if (pinExistsOnServer(id)) http("DELETE", ApiConfig.BASE_URL + "/pins/" + id, null);
        } catch (Throwable ignored) { }
    }

    // =====================================================================
    // =====================================================================
    //  CREATE PIN DIALOG (AddPinDialogFragment)
    // =====================================================================
    // =====================================================================

    private static final String ADD_PIN_TAG = "AddPinDialogFragment";
    private static final int BASE_SPORTS = 0;
    private static final int BASE_SCHOOL = 1;

    // ---------------------------------------------------------------------
    // D1. Cancel closes the dialog without saving anything
    // ---------------------------------------------------------------------
    @Test
    public void addPin_cancel_dismissesDialog() throws Exception {
        java.util.concurrent.atomic.AtomicReference<String> saved = showAddPinDialog();
        assertDialogShowing(ADD_PIN_TAG);

        onView(withId(R.id.add_pin_cancel_button))
                .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .perform(forceClick());

        waitUntil("dialog should close", () -> !fragmentShowing(ADD_PIN_TAG));
        assertEquals("listener must not be called", null, saved.get());
    }

    // ---------------------------------------------------------------------
    // D2. Create with no category, then with no title: dialog stays open
    //     and nothing is saved
    // ---------------------------------------------------------------------
    @Test
    public void addPin_missingCategoryOrTitle_staysOpen() throws Exception {
        java.util.concurrent.atomic.AtomicReference<String> saved = showAddPinDialog();

        // no category picked
        onView(withId(R.id.create_pin_pin_title))
                .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .perform(androidx.test.espresso.action.ViewActions.replaceText("No category"));
        clickCreate();
        SystemClock.sleep(1000);
        assertDialogShowing(ADD_PIN_TAG);

        // category picked but title blank (spaces only)
        selectBaseFilter(BASE_SPORTS);
        onView(withId(R.id.create_pin_pin_title))
                .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .perform(androidx.test.espresso.action.ViewActions.replaceText("   "));
        clickCreate();
        SystemClock.sleep(1000);
        assertDialogShowing(ADD_PIN_TAG);

        assertEquals("listener must not be called", null, saved.get());
        onView(withId(R.id.add_pin_create_button))
                .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .check(matches(isEnabled()));
    }

    // ---------------------------------------------------------------------
    // D3. Picking a category shows the subfilter section with up to 3 chips
    //     from the server; switching category reloads them
    // ---------------------------------------------------------------------
    @Test
    public void addPin_pickCategory_loadsSubfilterChips() throws Exception {
        final int sportsChips = Math.min(3, subfiltersOnServer(BASE_SPORTS).length());
        final int schoolChips = Math.min(3, subfiltersOnServer(BASE_SCHOOL).length());

        showAddPinDialog();
        selectBaseFilter(BASE_SPORTS);
        SystemClock.sleep(SERVER_WAIT);
        waitUntil("Sports should show " + sportsChips + " chips", () -> addPinChipCount() == sportsChips);

        onView(withId(R.id.subfilter_label))
                .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));
        onView(withId(R.id.subfilter_chip_group))
                .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));
        onView(withId(R.id.subfilter_custom_input))
                .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));

        selectBaseFilter(BASE_SCHOOL);
        SystemClock.sleep(SERVER_WAIT);
        waitUntil("School should show " + schoolChips + " chips", () -> addPinChipCount() == schoolChips);
    }

    // ---------------------------------------------------------------------
    // D4. A plain pin is saved on the server with its title, description,
    //     category and location; the listener gets called and the dialog closes
    // ---------------------------------------------------------------------
    @Test
    public void addPin_createPlainPin_savesToServer() throws Exception {
        String name = "EspressoPin" + (System.currentTimeMillis() % 1000000);
        int pinId = -1;
        try {
            java.util.concurrent.atomic.AtomicReference<String> saved = showAddPinDialog();
            selectBaseFilter(BASE_SPORTS);
            typeInDialog(R.id.create_pin_pin_title, name);
            typeInDialog(R.id.create_pin_description_for_note, "made by espresso");
            clickCreate();

            waitUntil("dialog should close after saving", () -> !fragmentShowing(ADD_PIN_TAG));
            assertEquals(name + "|" + TEST_PIN_LAT + "|" + TEST_PIN_LNG, saved.get());

            JSONObject pin = findPinByName(name);
            assertTrue("pin should be on the server", pin != null);
            pinId = pin.optInt("id", -1);
            assertEquals(BASE_SPORTS, pin.optInt("FilterId", -1));
            assertEquals(TEST_PIN_LAT, pin.optDouble("Pin_Lat"), 0.0001);
            assertEquals(TEST_PIN_LNG, pin.optDouble("Pin_Long"), 0.0001);
            JSONObject note = pin.optJSONObject("Note");
            if (note != null) {
                assertEquals("made by espresso", note.optString("note"));
            }
        } finally {
            deletePinQuietly(pinId != -1 ? pinId : findPinIdByName(name));
        }
    }

    // ---------------------------------------------------------------------
    // D5. Typing a new subfilter creates it on the server first, then the pin
    // ---------------------------------------------------------------------
    @Test
    public void addPin_withNewSubfilter_createsSubfilterAndPin() throws Exception {
        String name = "EspressoPin" + (System.currentTimeMillis() % 1000000);
        String subName = uniqueName();
        try {
            java.util.concurrent.atomic.AtomicReference<String> saved = showAddPinDialog();
            selectBaseFilter(BASE_SPORTS);
            SystemClock.sleep(SERVER_WAIT);
            typeInDialog(R.id.create_pin_pin_title, name);
            typeInDialog(R.id.subfilter_custom_input, subName);
            clickCreate();

            waitUntil("dialog should close after saving", () -> !fragmentShowing(ADD_PIN_TAG));
            assertTrue("listener should be called", saved.get() != null);
            assertTrue("new subfilter should be on the server", findSubfilterId(subName) != -1);
            assertTrue("pin should be on the server", findPinIdByName(name) != -1);
        } finally {
            deletePinQuietly(findPinIdByName(name));
            deleteSubfilterQuietly(findSubfilterId(subName));
        }
    }

    // ---------------------------------------------------------------------
    // D6. Picking an existing subfilter chip and saving creates the pin
    // ---------------------------------------------------------------------
    @Test
    public void addPin_withExistingChip_createsPin() throws Exception {
        String name = "EspressoPin" + (System.currentTimeMillis() % 1000000);
        int throwawaySub = -1;
        if (subfiltersOnServer(BASE_SPORTS).length() == 0) {
            throwawaySub = createThrowawaySubfilter(uniqueName());   // make sure there is a chip
        }
        try {
            java.util.concurrent.atomic.AtomicReference<String> saved = showAddPinDialog();
            selectBaseFilter(BASE_SPORTS);
            SystemClock.sleep(SERVER_WAIT);
            waitUntil("chips should load", () -> addPinChipCount() > 0);

            onView(withId(R.id.subfilter_chip_group))
                    .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                    .perform(clickChildAt(0));
            typeInDialog(R.id.create_pin_pin_title, name);
            clickCreate();

            waitUntil("dialog should close after saving", () -> !fragmentShowing(ADD_PIN_TAG));
            assertTrue("listener should be called", saved.get() != null);
            assertTrue("pin should be on the server", findPinIdByName(name) != -1);
        } finally {
            deletePinQuietly(findPinIdByName(name));
            deleteSubfilterQuietly(throwawaySub);
        }
    }

    // ===================== add pin helpers =====================

    /**
     * Shows a fresh AddPinDialogFragment on the map, fully expanded, and returns a holder that
     * gets "title|lat|lng" when the dialog's save listener is called.
     */
    private java.util.concurrent.atomic.AtomicReference<String> showAddPinDialog() {
        final java.util.concurrent.atomic.AtomicReference<String> saved =
                new java.util.concurrent.atomic.AtomicReference<>(null);
        SystemClock.sleep(SERVER_WAIT); // let the map finish its first load
        rule.getScenario().onActivity(activity -> {
            AddPinDialogFragment f = AddPinDialogFragment.newInstance(TEST_PIN_LAT, TEST_PIN_LNG, TEST_USER_ID);
            f.show(activity.getSupportFragmentManager(), ADD_PIN_TAG);
            activity.getSupportFragmentManager().executePendingTransactions();
            // set after onAttach so it replaces the activity as listener
            f.setOnPinSaveListener((title, lat, lng) -> saved.set(title + "|" + lat + "|" + lng));
            if (f.getDialog() instanceof com.google.android.material.bottomsheet.BottomSheetDialog) {
                ((com.google.android.material.bottomsheet.BottomSheetDialog) f.getDialog()).getBehavior()
                        .setState(com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED);
            }
        });
        SystemClock.sleep(ANIM_WAIT);
        return saved;
    }

    private boolean fragmentShowing(String tag) {
        AtomicBoolean shown = new AtomicBoolean(false);
        rule.getScenario().onActivity(activity -> {
            Fragment f = activity.getSupportFragmentManager().findFragmentByTag(tag);
            shown.set(f != null && f.isAdded());
        });
        return shown.get();
    }

    private int addPinChipCount() {
        final int[] count = {-1};
        rule.getScenario().onActivity(activity -> {
            Fragment f = activity.getSupportFragmentManager().findFragmentByTag(ADD_PIN_TAG);
            if (f != null && f.getView() != null) {
                android.view.ViewGroup chips = f.getView().findViewById(R.id.subfilter_chip_group);
                count[0] = chips.getChildCount();
            }
        });
        return count[0];
    }

    private static void typeInDialog(int fieldId, String text) {
        onView(withId(fieldId))
                .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .perform(androidx.test.espresso.action.ViewActions.replaceText(text));
    }

    private static void clickCreate() {
        onView(withId(R.id.add_pin_create_button))
                .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .perform(forceClick());
    }

    /** Picks the category radio button at this index (0 = Sports, 1 = School, ...). */
    private static void selectBaseFilter(int index) {
        onView(withId(R.id.create_pin_base_filter_radio_group))
                .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .perform(clickChildAt(index));
    }

    /** Clicks the child at this index of a ViewGroup (radio button in a RadioGroup, chip in a ChipGroup). */
    private static androidx.test.espresso.ViewAction clickChildAt(final int index) {
        return new androidx.test.espresso.ViewAction() {
            @Override
            public org.hamcrest.Matcher<android.view.View> getConstraints() {
                return androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom(android.view.ViewGroup.class);
            }
            @Override
            public String getDescription() {
                return "click child " + index;
            }
            @Override
            public void perform(androidx.test.espresso.UiController uiController, android.view.View view) {
                android.view.View child = ((android.view.ViewGroup) view).getChildAt(index);
                assertTrue("No child at index " + index, child != null);
                child.performClick();
                uiController.loopMainThreadUntilIdle();
            }
        };
    }

    private static JSONArray subfiltersOnServer(int baseId) throws Exception {
        return new JSONArray(http("GET", ApiConfig.BASE_URL + "/subFilter/" + baseId, null));
    }

    // =====================================================================
    //  Finding test pins on the backend
    // =====================================================================

    private static Integer rsvpPinCache = null;
    private static Integer openPollPinCache = null;

    /** Ids of every pin from GET /pins. */
    private static List<Integer> allPinIds() throws Exception {
        JSONArray pins = new JSONArray(http("GET", ApiConfig.BASE_URL + "/pins", null));
        List<Integer> ids = new ArrayList<>();
        for (int i = 0; i < pins.length(); i++) {
            JSONObject p = pins.optJSONObject(i);
            if (p != null && p.optInt("id", -1) != -1) ids.add(p.optInt("id"));
        }
        return ids;
    }

    /** First pin that /rsvpins knows about and that has at least one free spot. */
    private static int rsvpPinId() throws Exception {
        if (rsvpPinCache != null) return rsvpPinCache;
        for (int id : allPinIds()) {
            try {
                int spots = Integer.parseInt(http("GET", RSVP_URL + "/" + id + "/available", null).trim());
                if (spots > 0) {
                    rsvpPinCache = id;
                    return id;
                }
            } catch (Throwable notAnRsvpPin) { }
        }
        throw new AssertionError("No RSVP pin with a free spot on the backend - create one in the app first");
    }

    /** First pin that /pollpins knows about and that is still open for voting. */
    // poll pin made for testing; tried first, the search below is the fallback
    private static final int POLL_PIN_HINT = 380;

    private static int openPollPinId() throws Exception {
        if (openPollPinCache != null) return openPollPinCache;

        String hintError;
        try {
            PollResults r = readPollResults(POLL_PIN_HINT);
            if (r.closed) {
                http("PATCH", PollControls.POLL_URL + "/" + POLL_PIN_HINT + "/duration/72.0", "");
                r = readPollResults(POLL_PIN_HINT);
            }
            if (!r.closed && !r.optionIds.isEmpty()) {
                openPollPinCache = POLL_PIN_HINT;
                return POLL_PIN_HINT;
            }
            hintError = "closed=" + r.closed + ", options=" + r.optionIds.size();
        } catch (Throwable e) {
            hintError = e.getMessage();
        }
        android.util.Log.w("ShawnRobinsonSystemTest",
                "Poll pin " + POLL_PIN_HINT + " not usable (" + hintError + "), searching all pins");

        List<Integer> pinIds = allPinIds();
        List<Integer> closedPolls = new ArrayList<>();
        String firstError = null;
        for (int id : pinIds) {
            try {
                PollResults r = readPollResults(id);
                if (r.optionIds.isEmpty()) continue;
                if (!r.closed) {
                    openPollPinCache = id;
                    return id;
                }
                closedPolls.add(id);
            } catch (Throwable notAPollPin) {
                if (firstError == null) firstError = "pin " + id + ": " + notAPollPin.getMessage();
            }
        }

        // only closed polls: try to reopen one by extending it 3 days
        for (int id : closedPolls) {
            try {
                http("PATCH", PollControls.POLL_URL + "/" + id + "/duration/72.0", "");
                if (!readPollResults(id).closed) {
                    openPollPinCache = id;
                    return id;
                }
            } catch (Throwable stillClosed) { }
        }

        if (!closedPolls.isEmpty()) {
            throw new AssertionError("Found " + closedPolls.size() + " poll pin(s) " + closedPolls
                    + " but all are closed and extending didn't reopen them - create a new poll in the app");
        }
        throw new AssertionError("None of the " + pinIds.size() + " pins answered GET /pollpins/{id}/results"
                + " - create a poll in the app. First error: " + firstError);
    }

    private static PollResults readPollResults(int pinId) throws Exception {
        return PollResults.fromJson(new JSONObject(
                http("GET", PollControls.POLL_URL + "/" + pinId + "/results?userId=" + TEST_USER_ID, null)));
    }

    /** A real user who hasn't voted on this poll yet (voting can't be undone, so each run uses one up). */
    private static int userWhoHasNotVoted(int pollPinId) throws Exception {
        JSONArray users = new JSONArray(http("GET", ApiConfig.BASE_URL + "/users", null));
        for (int i = 0; i < users.length(); i++) {
            JSONObject u = users.optJSONObject(i);
            if (u == null) continue;
            int uid = u.optInt("id", -1);
            if (uid == -1) continue;
            PollAnswer<PollResults> a = pollResults(pollPinId, uid);
            if (a.ok && a.result.myVote == -1) return uid;
        }
        throw new AssertionError("Every user has already voted on poll " + pollPinId + " - make a new poll or user");
    }

    // =====================================================================
    // =====================================================================
    //  POLL CONTROLS (PollControls)
    // =====================================================================
    // =====================================================================

    // ---------------------------------------------------------------------
    // C1. getResults on an open poll returns matching lists and a total
    //     that adds up
    // ---------------------------------------------------------------------
    @Test
    public void pollControls_getResults_returnsConsistentResults() throws Exception {
        PollAnswer<PollResults> a = pollResults(openPollPinId(), TEST_USER_ID);
        assertTrue("getResults failed: " + a.error, a.ok);

        PollResults r = a.result;
        assertFalse("poll should be open", r.closed);
        assertEquals(r.optionIds.size(), r.labels.size());
        assertEquals(r.optionIds.size(), r.votes.size());
        int sum = 0;
        for (int v : r.votes) sum += v;
        assertEquals("totalVotes should be the sum of the option votes", sum, r.totalVotes);
    }

    // ---------------------------------------------------------------------
    // C2. getResults on a pin that isn't a poll reports an error
    // ---------------------------------------------------------------------
    @Test
    public void pollControls_getResults_unknownPin_reportsError() throws Exception {
        PollAnswer<PollResults> a = pollResults(999999, TEST_USER_ID);
        assertFalse("unknown poll should fail", a.ok);
        assertEquals("poll not found", a.error);
    }

    // ---------------------------------------------------------------------
    // C3. Voting adds one vote to the chosen option and records it as mine;
    //     voting a second time is refused
    // ---------------------------------------------------------------------
    @Test
    public void pollControls_vote_countsOnceThenRefuses() throws Exception {
        final int pinId = openPollPinId();
        final int voter = userWhoHasNotVoted(pinId);

        PollResults before = pollResults(pinId, voter).result;
        final int option = before.optionIds.get(0);

        PollAnswer<PollResults> first = new PollAnswer<>();
        PollControls.vote(ApplicationProvider.getApplicationContext(), pinId, voter, option, first);
        first.await();
        assertTrue("vote failed: " + first.error, first.ok);
        assertEquals("my vote should be recorded", option, first.result.myVote);
        assertEquals(before.totalVotes + 1, first.result.totalVotes);
        assertEquals(before.votes.get(0) + 1, (int) first.result.votes.get(0));

        PollAnswer<PollResults> second = new PollAnswer<>();
        PollControls.vote(ApplicationProvider.getApplicationContext(), pinId, voter, option, second);
        second.await();
        assertFalse("second vote should be refused", second.ok);
        assertEquals("already voted or poll is closed", second.error);
    }

    // ---------------------------------------------------------------------
    // C4. extendDuration works on a real poll and fails on an unknown one
    // ---------------------------------------------------------------------
    @Test
    public void pollControls_extendDuration_okAndUnknownPin() throws Exception {
        PollAnswer<Void> ok = new PollAnswer<>();
        PollControls.extendDuration(ApplicationProvider.getApplicationContext(), openPollPinId(), 1.0, ok);
        ok.await();
        assertTrue("extend failed: " + ok.error, ok.ok);

        PollAnswer<Void> bad = new PollAnswer<>();
        PollControls.extendDuration(ApplicationProvider.getApplicationContext(), 999999, 1.0, bad);
        bad.await();
        assertFalse("extending an unknown poll should fail", bad.ok);
        assertTrue("should give an error message", bad.error != null && !bad.error.isEmpty());
    }

    // ---------------------------------------------------------------------
    // C5. Sample-data mode (unused while SAMPLE_DATA is false): 4 options,
    //     10 votes, and a vote counts only once per user
    // ---------------------------------------------------------------------
    @Test
    public void pollControls_sampleData_countsVoteOnce() throws Exception {
        java.lang.reflect.Method sampleResults =
                PollControls.class.getDeclaredMethod("sampleResults", int.class, int.class);
        java.lang.reflect.Method applySampleVote =
                PollControls.class.getDeclaredMethod("applySampleVote", int.class, int.class, int.class);
        sampleResults.setAccessible(true);
        applySampleVote.setAccessible(true);

        int pinId = -(int) (System.currentTimeMillis() % 100000) - 1;   // fresh sample poll each run
        PollResults r = (PollResults) sampleResults.invoke(null, pinId, 5);
        assertEquals(4, r.labels.size());
        assertEquals("Pizza", r.labels.get(0));
        assertEquals(10, r.totalVotes);
        assertEquals(-1, r.myVote);
        assertFalse(r.closed);

        applySampleVote.invoke(null, pinId, 5, 3);
        applySampleVote.invoke(null, pinId, 5, 0);   // second vote is ignored
        r = (PollResults) sampleResults.invoke(null, pinId, 5);
        assertEquals(3, r.myVote);
        assertEquals(11, r.totalVotes);
        assertEquals(1, (int) r.votes.get(3));
        assertEquals(5, (int) r.votes.get(0));
    }

    // ---------------------------------------------------------------------
    // C6. Error messages for each HTTP status
    // ---------------------------------------------------------------------
    @Test
    public void pollControls_describe_givesMessagePerStatus() throws Exception {
        java.lang.reflect.Method describe =
                PollControls.class.getDeclaredMethod("describe", com.android.volley.VolleyError.class);
        describe.setAccessible(true);

        assertEquals("already voted or poll is closed", describe.invoke(null, volleyError(409)));
        assertEquals("Not allowed", describe.invoke(null, volleyError(403)));
        assertEquals("poll not found", describe.invoke(null, volleyError(404)));
        assertEquals("Request failed 500", describe.invoke(null, volleyError(500)));
        assertEquals("Request failed -1", describe.invoke(null, new com.android.volley.VolleyError("no network")));
    }

    // ===================== poll controls helpers =====================

    /** Collects one PollControls callback so the test thread can wait for it. */
    private static class PollAnswer<T> implements PollControls.Callback<T> {
        final java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
        volatile T result;
        volatile String error;
        volatile boolean ok;

        @Override public void onSuccess(T r) { result = r; ok = true; done.countDown(); }
        @Override public void OnError(String message) { error = message; done.countDown(); }

        PollAnswer<T> await() throws InterruptedException {
            assertTrue("PollControls call timed out", done.await(15, java.util.concurrent.TimeUnit.SECONDS));
            return this;
        }
    }

    private static PollAnswer<PollResults> pollResults(int pinId, int userId) throws Exception {
        PollAnswer<PollResults> a = new PollAnswer<>();
        PollControls.getResults(ApplicationProvider.getApplicationContext(), pinId, userId, a);
        return a.await();
    }

    @SuppressWarnings("deprecation")
    private static com.android.volley.VolleyError volleyError(int status) {
        return new com.android.volley.VolleyError(new com.android.volley.NetworkResponse(
                status, new byte[0], new java.util.HashMap<String, String>(), false, 0));
    }

    // =====================================================================
    // =====================================================================
    //  POLL PIN INFO WINDOW (PollPinInfoWindow)
    // =====================================================================
    // =====================================================================

    private static final String POLL_TITLE = "Espresso Poll";
    private static final int POLL_OTHER_AUTHOR_ID = 424242;   // only compared locally

    private Marker pollMarker;
    private PollPinInfoWindow pollWindow;

    // ---------------------------------------------------------------------
    // W1. Non-author: question shown, no edit/delete icons, vote summary
    //     and button label match the server, main button opens the poll dialog
    // ---------------------------------------------------------------------
    @Test
    public void pollWindow_nonAuthor_showsSummaryAndOpensPollDialog() throws Exception {
        final int pinId = openPollPinId();
        PollResults server = pollResults(pinId, TEST_USER_ID).result;
        String summary = server.totalVotes + "vote(s)" + (server.closed ? " - closed" : "");
        String label = (server.myVote == -1 && !server.closed) ? "Vote" : "View results";

        SystemClock.sleep(SERVER_WAIT);
        openPollWindow(pollPinJson(pinId, POLL_OTHER_AUTHOR_ID), TEST_USER_ID);

        onView(withId(R.id.poll_pin_question_text)).check(matches(withText(POLL_TITLE)));
        onView(withId(R.id.poll_pin_editIcon)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
        onView(withId(R.id.poll_pin_deleteIcon)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));

        waitForText(R.id.poll_pin_summary_text, summary);
        waitForText(R.id.poll_pin_main_button, label);
        onView(withId(R.id.poll_pin_main_button)).check(matches(isEnabled()));

        onView(withId(R.id.poll_pin_main_button)).perform(forceClick());
        waitUntil("poll dialog should open", () -> fragmentShowing("PollDialogFragment"));
        waitUntil("info window should close", () -> !pollWindowOpen());
    }

    // ---------------------------------------------------------------------
    // W2. Author: edit + delete icons shown, button says "View results";
    //     the edit icon opens "Extend poll by..." and picking an option closes it
    // ---------------------------------------------------------------------
    @Test
    public void pollWindow_author_extendDialogWorks() throws Exception {
        final int pinId = openPollPinId();

        SystemClock.sleep(SERVER_WAIT);
        openPollWindow(pollPinJson(pinId, TEST_USER_ID), TEST_USER_ID);

        onView(withId(R.id.poll_pin_editIcon)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));
        onView(withId(R.id.poll_pin_deleteIcon)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));
        waitUntil("main button should enable", () -> viewEnabled(R.id.poll_pin_main_button));
        onView(withId(R.id.poll_pin_main_button)).check(matches(withText("View results")));

        onView(withId(R.id.poll_pin_editIcon)).perform(forceClick());
        onView(withText("Extend poll by..."))
                .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .check(matches(isDisplayed()));
        onView(withText("+1 hour"))
                .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .perform(click());
        SystemClock.sleep(SERVER_WAIT);
        onView(withText("Extend poll by..."))
                .check(androidx.test.espresso.assertion.ViewAssertions.doesNotExist());

        // Cancel in the extend dialog also just closes it
        onView(withId(R.id.poll_pin_editIcon)).perform(forceClick());
        onView(withText("Cancel"))
                .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .perform(click());
        SystemClock.sleep(ANIM_WAIT);
        assertTrue("info window should still be open", pollWindowOpen());
    }

    // ---------------------------------------------------------------------
    // W3. A pin the poll server doesn't know: "Couldn't load votes",
    //     button still usable, Cancel closes the window
    // ---------------------------------------------------------------------
    @Test
    public void pollWindow_unknownPoll_showsLoadErrorAndCancelCloses() throws Exception {
        SystemClock.sleep(SERVER_WAIT);
        openPollWindow(pollPinJson(999999, POLL_OTHER_AUTHOR_ID), TEST_USER_ID);

        waitForText(R.id.poll_pin_summary_text, "Couldn't load votes");
        onView(withId(R.id.poll_pin_main_button)).check(matches(isEnabled()));
        onView(withId(R.id.poll_pin_main_button)).check(matches(withText("Vote")));

        onView(withId(R.id.poll_pin_cancel_button)).perform(forceClick());
        waitUntil("info window should close", () -> !pollWindowOpen());
    }

    // ---------------------------------------------------------------------
    // W4. A pin without an id: delete does nothing, the main button closes
    //     the window without opening the poll dialog
    // ---------------------------------------------------------------------
    @Test
    public void pollWindow_pinWithoutId_noDialog() throws Exception {
        SystemClock.sleep(SERVER_WAIT);
        openPollWindow(pollPinJson(-1, TEST_USER_ID), TEST_USER_ID);

        onView(withId(R.id.poll_pin_deleteIcon)).perform(forceClick());
        SystemClock.sleep(1000);
        assertTrue("delete should do nothing", pollWindowOpen());
        assertTrue(pollMarkerOnMap());

        onView(withId(R.id.poll_pin_main_button)).perform(forceClick());
        waitUntil("info window should close", () -> !pollWindowOpen());
        SystemClock.sleep(ANIM_WAIT);
        assertFalse("no poll dialog without a pin id", fragmentShowing("PollDialogFragment"));
    }

    // ---------------------------------------------------------------------
    // W5. Author delete removes the pin from the server and the map
    // ---------------------------------------------------------------------
    @Test
    public void pollWindow_authorDelete_removesPin() throws Exception {
        String name = "EspressoPollDel" + (System.currentTimeMillis() % 1000000);
        int pinId = createThrowawayPin(name);
        try {
            SystemClock.sleep(SERVER_WAIT);
            openPollWindow(pollPinJson(pinId, TEST_USER_ID), TEST_USER_ID);

            onView(withId(R.id.poll_pin_deleteIcon)).perform(forceClick());

            waitUntil("marker should be removed from the map", () -> !pollMarkerOnMap());
            waitUntil("info window should close", () -> !pollWindowOpen());
            assertFalse("pin should be gone from the server", pinExistsOnServer(pinId));
        } finally {
            deletePinQuietly(pinId);
        }
    }

    // ===================== poll window helpers =====================

    private void openPollWindow(final JSONObject pin, final int viewerId) {
        rule.getScenario().onActivity(activity -> {
            MapView map = activity.findViewById(R.id.map_view);
            org.osmdroid.views.overlay.infowindow.InfoWindow.closeAllInfoWindowsOn(map);
            org.osmdroid.api.IGeoPoint c = map.getMapCenter();
            Marker m = new Marker(map);
            m.setPosition(new org.osmdroid.util.GeoPoint(c.getLatitude(), c.getLongitude()));
            m.setTitle(pin.optString("PinName", "Pin"));
            m.setRelatedObject(pin);
            PollPinInfoWindow w = new PollPinInfoWindow(map, viewerId);
            m.setInfoWindow(w);
            map.getOverlays().add(m);
            m.showInfoWindow();
            map.invalidate();
            pollMarker = m;
            pollWindow = w;
        });
        SystemClock.sleep(ANIM_WAIT);
    }

    private boolean pollWindowOpen() {
        AtomicBoolean open = new AtomicBoolean(false);
        rule.getScenario().onActivity(activity -> open.set(pollWindow != null && pollWindow.isOpen()));
        return open.get();
    }

    private boolean pollMarkerOnMap() {
        AtomicBoolean found = new AtomicBoolean(false);
        rule.getScenario().onActivity(activity -> {
            MapView map = activity.findViewById(R.id.map_view);
            found.set(map.getOverlays().contains(pollMarker));
        });
        return found.get();
    }

    private boolean viewEnabled(final int id) {
        AtomicBoolean enabled = new AtomicBoolean(false);
        rule.getScenario().onActivity(activity -> {
            android.view.View v = activity.findViewById(id);
            enabled.set(v != null && v.isEnabled());
        });
        return enabled.get();
    }

    /** Pin JSON with only a name (so the question falls back to PinName) and a creator in its note. */
    private static JSONObject pollPinJson(int pinId, int creatorId) throws Exception {
        JSONObject note = new JSONObject()
                .put("note", "poll")
                .put("user", new JSONObject().put("id", creatorId));
        JSONObject pin = new JSONObject()
                .put("PinName", POLL_TITLE)
                .put("Note", note);
        if (pinId != -1) pin.put("id", pinId);
        return pin;
    }

    // =====================================================================
    // =====================================================================
    //  NOTES SCREEN (AddNoteActivity)
    // =====================================================================
    // =====================================================================

    // ---------------------------------------------------------------------
    // N1. GET shows note 1 from the server (or "GET Error" if there is none)
    // ---------------------------------------------------------------------
    @Test
    public void addNote_get_showsNoteOne() throws Exception {
        String serverBody = null;
        try {
            serverBody = http("GET", ApiConfig.BASE_URL + "/notes/1", null);
        } catch (Throwable noNoteOne) { }

        try (ActivityScenario<AddNoteActivity> scenario = ActivityScenario.launch(AddNoteActivity.class)) {
            onView(withId(R.id.getNoteButton)).perform(forceClick());

            if (serverBody != null && !serverBody.trim().isEmpty()) {
                final String expected = new JSONObject(serverBody).toString();
                waitUntil("note 1 should be shown", () -> expected.equals(noteScreenText(scenario, R.id.getNoteText)));
                assertEquals(android.view.View.INVISIBLE, noteScreenVisibility(scenario, R.id.notesErrBox));
            } else {
                waitUntil("GET error should be shown",
                        () -> "GET Error".equals(noteScreenText(scenario, R.id.notesErrBox)));
            }
        }
    }

    // ---------------------------------------------------------------------
    // N2. POST with a user id and text creates the note
    // ---------------------------------------------------------------------
    @Test
    public void addNote_post_createsNote() throws Exception {
        final String text = "Espresso note " + System.currentTimeMillis();
        try (ActivityScenario<AddNoteActivity> scenario = ActivityScenario.launch(AddNoteActivity.class)) {
            onView(withId(R.id.noteIdText)).perform(setTextForce(String.valueOf(TEST_USER_ID)));
            onView(withId(R.id.createNoteText)).perform(setTextForce(text));
            onView(withId(R.id.postNoteButton)).perform(forceClick());

            waitUntil("post should finish", () -> {
                String t = noteScreenText(scenario, R.id.notesErrBox);
                return "New note created".equals(t) || "POST Error".equals(t);
            });
            onView(withId(R.id.notesErrBox)).check(matches(withText("New note created")));
            onView(withId(R.id.notesErrBox)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));
        } finally {
            int made = findNoteIdByText(text);
            if (made == -1) made = probeForNewNote(text);
            deleteNoteQuietly(made);
        }
    }

    // ---------------------------------------------------------------------
    // N3. PATCH changes the text of a note on the server
    // ---------------------------------------------------------------------
    @Test
    public void addNote_update_changesNoteText() throws Exception {
        final int id = createNoteOnServer("Espresso before " + System.currentTimeMillis());
        final String newText = "Espresso after " + System.currentTimeMillis();
        try (ActivityScenario<AddNoteActivity> scenario = ActivityScenario.launch(AddNoteActivity.class)) {
            onView(withId(R.id.updateIdText)).perform(setTextForce(String.valueOf(id)));
            onView(withId(R.id.updateNoteText)).perform(setTextForce(newText));
            onView(withId(R.id.updateNoteButton)).perform(forceClick());

            waitUntil("update should finish", () -> {
                String t = noteScreenText(scenario, R.id.notesErrBox);
                return "Note Updated.".equals(t) || "PATCH Error".equals(t);
            });
            onView(withId(R.id.notesErrBox)).check(matches(withText("Note Updated.")));
            // NOTE: right now the backend stores the whole JSON body the app sends
            // ({"id":..,"note":..}) as the note text, so only check the new text made it in.
            String stored = new JSONObject(http("GET", ApiConfig.BASE_URL + "/notes/" + id, null)).optString("note");
            assertTrue("note should contain the new text but was: " + stored, stored.contains(newText));
        } finally {
            deleteNoteQuietly(id);
        }
    }

    // ---------------------------------------------------------------------
    // N4. DELETE removes the note from the server
    // ---------------------------------------------------------------------
    @Test
    public void addNote_delete_removesNote() throws Exception {
        final int id = createNoteOnServer("Espresso delete " + System.currentTimeMillis());
        try (ActivityScenario<AddNoteActivity> scenario = ActivityScenario.launch(AddNoteActivity.class)) {
            onView(withId(R.id.deleteIdText)).perform(setTextForce(String.valueOf(id)));
            onView(withId(R.id.deleteNoteButton)).perform(forceClick());

            waitUntil("note should be gone from the server", () -> !noteExists(id));
            // the reply may not be JSON, so the screen shows either the reply or "DELETE Error"
            waitUntil("delete result should be shown",
                    () -> noteScreenVisibility(scenario, R.id.notesErrBox) == android.view.View.VISIBLE);
        } finally {
            deleteNoteQuietly(id);
        }
    }

    // ---------------------------------------------------------------------
    // N5. Bad ids make POST, PATCH and DELETE show their error messages
    // ---------------------------------------------------------------------
    @Test
    public void addNote_badIds_showErrors() throws Exception {
        try (ActivityScenario<AddNoteActivity> scenario = ActivityScenario.launch(AddNoteActivity.class)) {
            onView(withId(R.id.noteIdText)).perform(setTextForce("abc"));
            onView(withId(R.id.createNoteText)).perform(setTextForce("bad user"));
            onView(withId(R.id.postNoteButton)).perform(forceClick());
            waitUntil("POST should fail", () -> "POST Error".equals(noteScreenText(scenario, R.id.notesErrBox)));

            onView(withId(R.id.updateIdText)).perform(setTextForce("abc"));
            onView(withId(R.id.updateNoteText)).perform(setTextForce("x"));
            onView(withId(R.id.updateNoteButton)).perform(forceClick());
            waitUntil("PATCH should fail", () -> "PATCH Error".equals(noteScreenText(scenario, R.id.notesErrBox)));

            onView(withId(R.id.deleteIdText)).perform(setTextForce("abc"));
            onView(withId(R.id.deleteNoteButton)).perform(forceClick());
            waitUntil("DELETE should fail", () -> "DELETE Error".equals(noteScreenText(scenario, R.id.notesErrBox)));
        }
    }

    // ===================== notes helpers =====================

    private static String noteScreenText(ActivityScenario<AddNoteActivity> scenario, final int id) {
        final String[] text = {null};
        scenario.onActivity(activity -> {
            android.view.View v = activity.findViewById(id);
            if (v instanceof android.widget.TextView) text[0] = ((android.widget.TextView) v).getText().toString();
        });
        return text[0];
    }

    private static int noteScreenVisibility(ActivityScenario<AddNoteActivity> scenario, final int id) {
        final int[] vis = {-1};
        scenario.onActivity(activity -> vis[0] = activity.findViewById(id).getVisibility());
        return vis[0];
    }

    /** Sets an EditText's text even if it is scrolled off screen. */
    private static androidx.test.espresso.ViewAction setTextForce(final String text) {
        return new androidx.test.espresso.ViewAction() {
            @Override
            public org.hamcrest.Matcher<android.view.View> getConstraints() {
                return androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom(android.widget.EditText.class);
            }
            @Override
            public String getDescription() {
                return "set text to '" + text + "'";
            }
            @Override
            public void perform(androidx.test.espresso.UiController uiController, android.view.View view) {
                ((android.widget.EditText) view).setText(text);
                uiController.loopMainThreadUntilIdle();
            }
        };
    }

    /** POSTs a note for TEST_USER_ID and returns its id. */
    private static int createNoteOnServer(String text) throws Exception {
        JSONObject body = new JSONObject()
                .put("note", text)
                .put("user", new JSONObject().put("id", TEST_USER_ID));
        String reply = http("POST", ApiConfig.BASE_URL + "/notes", body.toString());

        // POST only answers {"message":"success"}, so find the new note ourselves
        int id = findNoteIdByText(text);                 // works if GET /notes lists every note
        if (id == -1) id = probeForNewNote(text);        // otherwise look just past the newest known id
        assertTrue("Couldn't find the note POST /notes just made (reply was " + reply + ")", id != -1);
        return id;
    }

    /**
     * New ids come after every id that already exists, so start at the highest pin / note id
     * that GET /pins shows and check GET /notes/{id} upward until the note with this text turns up.
     */
    private static int probeForNewNote(String text) throws Exception {
        int start = 1;
        JSONArray pins = new JSONArray(http("GET", ApiConfig.BASE_URL + "/pins", null));
        for (int i = 0; i < pins.length(); i++) {
            JSONObject p = pins.optJSONObject(i);
            if (p == null) continue;
            start = Math.max(start, p.optInt("id", 0));
            JSONObject note = p.optJSONObject("Note");
            if (note != null) start = Math.max(start, note.optInt("id", 0));
        }
        for (int id = Math.max(1, start - 20); id <= start + 400; id++) {
            try {
                JSONObject n = new JSONObject(http("GET", ApiConfig.BASE_URL + "/notes/" + id, null));
                if (text.equals(n.optString("note"))) return id;
            } catch (Throwable noNoteHere) { }
        }
        return -1;
    }

    private static boolean noteExists(int id) {
        try {
            String body = http("GET", ApiConfig.BASE_URL + "/notes/" + id, null);
            return !body.trim().isEmpty() && new JSONObject(body).optInt("id", -1) == id;
        } catch (Throwable gone) {
            return false;
        }
    }

    /** Id of the note with exactly this text from GET /notes, or -1 (also -1 if that endpoint doesn't exist). */
    private static int findNoteIdByText(String text) {
        try {
            JSONArray notes = new JSONArray(http("GET", ApiConfig.BASE_URL + "/notes", null));
            for (int i = 0; i < notes.length(); i++) {
                JSONObject n = notes.optJSONObject(i);
                if (n != null && text.equals(n.optString("note"))) return n.optInt("id", -1);
            }
        } catch (Throwable ignored) { }
        return -1;
    }

    private static void deleteNoteQuietly(int id) {
        if (id == -1) return;
        try {
            if (noteExists(id)) http("DELETE", ApiConfig.BASE_URL + "/notes/" + id, null);
        } catch (Throwable ignored) { }
    }

    // =====================================================================
    // =====================================================================
    //  CREATE DIALOGS (poll / RSVP / dynamic / game)
    // =====================================================================
    // =====================================================================

    // ---------------------------------------------------------------------
    // CP1. Poll: Cancel closes the dialog
    // ---------------------------------------------------------------------
    @Test
    public void createPoll_cancel_dismisses() throws Exception {
        showSheet(CreatePollPinDialogFragment.newInstance(TEST_PIN_LAT, TEST_PIN_LNG, TEST_USER_ID), "CreatePollPinDialogFragment");
        assertDialogShowing("CreatePollPinDialogFragment");
        clickInDialog(R.id.poll_cancel_button);
        waitUntil("poll dialog should close", () -> !fragmentShowing("CreatePollPinDialogFragment"));
    }

    // ---------------------------------------------------------------------
    // CP2. Poll: 4 duration chips with "24 hours" picked; "Add option" shows
    //      options 3 and 4 and then hides itself
    // ---------------------------------------------------------------------
    @Test
    public void createPoll_durationChipsAndAddOption() throws Exception {
        showSheet(CreatePollPinDialogFragment.newInstance(TEST_PIN_LAT, TEST_PIN_LNG, TEST_USER_ID), "CreatePollPinDialogFragment");

        final String[] checkedLabel = {null};
        final int[] chipCount = {-1};
        inSheet("CreatePollPinDialogFragment", view -> {
            com.google.android.material.chip.ChipGroup chips = view.findViewById(R.id.poll_duration_chip_group);
            chipCount[0] = chips.getChildCount();
            for (int i = 0; i < chips.getChildCount(); i++) {
                com.google.android.material.chip.Chip c = (com.google.android.material.chip.Chip) chips.getChildAt(i);
                if (c.isChecked()) checkedLabel[0] = c.getText().toString();
            }
        });
        assertEquals(4, chipCount[0]);
        assertEquals("24 hours", checkedLabel[0]);

        clickInDialog(R.id.poll_add_option_button);
        onView(withId(R.id.poll_option_3)).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));
        onView(withId(R.id.poll_add_option_button)).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));

        clickInDialog(R.id.poll_add_option_button);
        onView(withId(R.id.poll_option_4)).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));
        onView(withId(R.id.poll_add_option_button)).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));

        // pressing it again (it's hidden, but click it anyway) changes nothing
        clickInDialog(R.id.poll_add_option_button);
        assertDialogShowing("CreatePollPinDialogFragment");
    }

    // ---------------------------------------------------------------------
    // CP3. Poll: no question, fewer than 2 options, or duplicate options
    //      (any case) are refused - dialog stays open, nothing saved
    // ---------------------------------------------------------------------
    @Test
    public void createPoll_invalidInput_staysOpen() throws Exception {
        String question = "EspressoPollBad" + (System.currentTimeMillis() % 1000000);
        try {
            java.util.concurrent.atomic.AtomicReference<String> saved =
                    showSheet(CreatePollPinDialogFragment.newInstance(TEST_PIN_LAT, TEST_PIN_LNG, TEST_USER_ID), "CreatePollPinDialogFragment");

            // no question
            fillInDialog(R.id.poll_option_1, "Yes");
            fillInDialog(R.id.poll_option_2, "No");
            clickInDialog(R.id.poll_create_button);

            // only one option
            fillInDialog(R.id.poll_question_input, question);
            fillInDialog(R.id.poll_option_2, "");
            clickInDialog(R.id.poll_create_button);

            // duplicate options, different case
            fillInDialog(R.id.poll_option_2, "yes");
            clickInDialog(R.id.poll_create_button);

            SystemClock.sleep(SERVER_WAIT);
            assertDialogShowing("CreatePollPinDialogFragment");
            assertEquals("listener must not be called", null, saved.get());
            assertEquals("no pin should be created", -1, findPinIdByName(question));
        } finally {
            deletePinQuietly(findPinIdByName(question));
        }
    }

    // ---------------------------------------------------------------------
    // CP4. Poll: a question with 3 options (and the "1 hour" chip) is saved
    //      as an open poll with those options
    // ---------------------------------------------------------------------
    @Test
    public void createPoll_valid_createsOpenPoll() throws Exception {
        String question = "EspressoPoll" + (System.currentTimeMillis() % 1000000);
        try {
            java.util.concurrent.atomic.AtomicReference<String> saved =
                    showSheet(CreatePollPinDialogFragment.newInstance(TEST_PIN_LAT, TEST_PIN_LNG, TEST_USER_ID), "CreatePollPinDialogFragment");

            fillInDialog(R.id.poll_question_input, question);
            fillInDialog(R.id.poll_option_1, "Red");
            fillInDialog(R.id.poll_option_2, "Blue");
            clickInDialog(R.id.poll_add_option_button);
            fillInDialog(R.id.poll_option_3, "Green");
            onView(withId(R.id.poll_duration_chip_group))
                    .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                    .perform(clickChildAt(0));   // "1 hour"
            clickInDialog(R.id.poll_create_button);

            waitUntil("poll dialog should close after saving", () -> !fragmentShowing("CreatePollPinDialogFragment"));
            assertEquals(question + "|" + TEST_PIN_LAT + "|" + TEST_PIN_LNG, saved.get());

            int pinId = findPinIdByName(question);
            assertTrue("poll pin should be on the server", pinId != -1);
            PollResults r = readPollResults(pinId);
            assertFalse("new poll should be open", r.closed);
            assertEquals(3, r.labels.size());
            assertTrue("options should be Red/Blue/Green but were " + r.labels,
                    r.labels.containsAll(java.util.Arrays.asList("Red", "Blue", "Green")));
        } finally {
            deletePinQuietly(findPinIdByName(question));
        }
    }

    // ---------------------------------------------------------------------
    // CR1. RSVP: Cancel closes the dialog
    // ---------------------------------------------------------------------
    @Test
    public void createRsvp_cancel_dismisses() throws Exception {
        showSheet(CreateRsvpinDialogFragment.newInstance(TEST_PIN_LAT, TEST_PIN_LNG, TEST_USER_ID), "CreateRsvpinDialogFragment");
        assertDialogShowing("CreateRsvpinDialogFragment");
        clickInDialog(R.id.create_rsvp_cancel_button);
        waitUntil("RSVP dialog should close", () -> !fragmentShowing("CreateRsvpinDialogFragment"));
    }

    // ---------------------------------------------------------------------
    // CR2. RSVP: no title, max 0, or a max that isn't a number is refused
    // ---------------------------------------------------------------------
    @Test
    public void createRsvp_invalidInput_staysOpen() throws Exception {
        String title = "EspressoRsvpBad" + (System.currentTimeMillis() % 1000000);
        try {
            java.util.concurrent.atomic.AtomicReference<String> saved =
                    showSheet(CreateRsvpinDialogFragment.newInstance(TEST_PIN_LAT, TEST_PIN_LNG, TEST_USER_ID), "CreateRsvpinDialogFragment");

            fillInDialog(R.id.create_rsvp_max, "5");
            clickInDialog(R.id.create_rsvp_create_button);          // no title

            fillInDialog(R.id.create_rsvp_title, title);
            fillInDialog(R.id.create_rsvp_max, "0");
            clickInDialog(R.id.create_rsvp_create_button);          // max 0

            fillInDialog(R.id.create_rsvp_max, "lots");
            clickInDialog(R.id.create_rsvp_create_button);          // not a number

            SystemClock.sleep(SERVER_WAIT);
            assertDialogShowing("CreateRsvpinDialogFragment");
            assertEquals("listener must not be called", null, saved.get());
            assertEquals("no pin should be created", -1, findPinIdByName(title));
        } finally {
            deletePinQuietly(findPinIdByName(title));
        }
    }

    // ---------------------------------------------------------------------
    // CR3. RSVP: a valid form creates an RSVP pin with that many free spots
    // ---------------------------------------------------------------------
    @Test
    public void createRsvp_valid_createsPinWithSpots() throws Exception {
        String title = "EspressoRsvp" + (System.currentTimeMillis() % 1000000);
        try {
            java.util.concurrent.atomic.AtomicReference<String> saved =
                    showSheet(CreateRsvpinDialogFragment.newInstance(TEST_PIN_LAT, TEST_PIN_LNG, TEST_USER_ID), "CreateRsvpinDialogFragment");

            fillInDialog(R.id.create_rsvp_title, title);
            fillInDialog(R.id.create_rsvp_description, "made by espresso");
            fillInDialog(R.id.create_rsvp_max, "5");
            clickInDialog(R.id.create_rsvp_create_button);

            waitUntil("RSVP dialog should close after saving", () -> !fragmentShowing("CreateRsvpinDialogFragment"));
            assertEquals(title + "|" + TEST_PIN_LAT + "|" + TEST_PIN_LNG, saved.get());

            int pinId = findPinIdByName(title);
            assertTrue("RSVP pin should be on the server", pinId != -1);
            assertEquals("new RSVP pin should have 5 free spots", 5, spotsOnServer(pinId));
        } finally {
            deletePinQuietly(findPinIdByName(title));
        }
    }

    // ---------------------------------------------------------------------
    // CD1. Dynamic: Cancel closes the dialog
    // ---------------------------------------------------------------------
    @Test
    public void createDynamic_cancel_dismisses() throws Exception {
        showSheet(CreateDynamicPinDialogFragment.newInstance(TEST_PIN_LAT, TEST_PIN_LNG, TEST_USER_ID), "CreateDynamicPinDialogFragment");
        assertDialogShowing("CreateDynamicPinDialogFragment");
        clickInDialog(R.id.create_dynamic_pin_cancel_button);
        waitUntil("dynamic dialog should close", () -> !fragmentShowing("CreateDynamicPinDialogFragment"));
    }

    // ---------------------------------------------------------------------
    // CD2. Dynamic: a filled-in form creates a pin with a lobby
    //      (the listener gets "hardcode_name", which is what the code sends)
    // ---------------------------------------------------------------------
    @Test
    public void createDynamic_valid_createsPinWithLobby() throws Exception {
        String title = "EspressoDyn" + (System.currentTimeMillis() % 1000000);
        try {
            java.util.concurrent.atomic.AtomicReference<String> saved =
                    showSheet(CreateDynamicPinDialogFragment.newInstance(TEST_PIN_LAT, TEST_PIN_LNG, TEST_USER_ID), "CreateDynamicPinDialogFragment");

            fillInDialog(R.id.create_dynamic_pin_title, title);
            fillInDialog(R.id.create_dynamic_pin_description, "made by espresso");
            fillInDialog(R.id.create_dynamic_pin_duration, "2");
            fillInDialog(R.id.create_dynamic_pin_max_capacity, "4");
            clickInDialog(R.id.create_dynamic_pin_invite_toggle);
            onView(withId(R.id.create_dynamic_pin_base_filter_radio_group))
                    .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                    .perform(clickChildAt(BASE_SPORTS));
            clickInDialog(R.id.create_dynamic_pin_create_button);

            waitUntil("dynamic dialog should close after saving", () -> !fragmentShowing("CreateDynamicPinDialogFragment"));
            assertEquals("hardcode_name|" + TEST_PIN_LAT + "|" + TEST_PIN_LNG, saved.get());

            JSONObject pin = findPinByName(title);
            assertTrue("dynamic pin should be on the server", pin != null);
            assertTrue("dynamic pin should have a Lobby", pin.optJSONObject("Lobby") != null);
        } finally {
            deletePinQuietly(findPinIdByName(title));
        }
    }

    // ---------------------------------------------------------------------
    // CG1. Game: Cancel closes the dialog
    // ---------------------------------------------------------------------
    @Test
    public void createGame_cancel_dismisses() throws Exception {
        showSheet(CreateGamePinDialogFragment.newInstance(TEST_PIN_LAT, TEST_PIN_LNG, TEST_USER_ID), "CreateGamePinDialogFragment");
        assertDialogShowing("CreateGamePinDialogFragment");
        clickInDialog(R.id.create_game_cancel_button);
        waitUntil("game dialog should close", () -> !fragmentShowing("CreateGamePinDialogFragment"));
    }

    // ---------------------------------------------------------------------
    // CG2. Game: one chip per game type, Hangman picked and its word box
    //      shown; un-picking and re-picking the chip keeps Hangman's section
    // ---------------------------------------------------------------------
    @Test
    public void createGame_gameChips_showHangmanSection() throws Exception {
        showSheet(CreateGamePinDialogFragment.newInstance(TEST_PIN_LAT, TEST_PIN_LNG, TEST_USER_ID), "CreateGamePinDialogFragment");

        final int[] chipCount = {-1};
        final String[] checkedLabel = {null};
        inSheet("CreateGamePinDialogFragment", view -> {
            com.google.android.material.chip.ChipGroup chips = view.findViewById(R.id.game_type_chip_group);
            chipCount[0] = chips.getChildCount();
            for (int i = 0; i < chips.getChildCount(); i++) {
                com.google.android.material.chip.Chip c = (com.google.android.material.chip.Chip) chips.getChildAt(i);
                if (c.isChecked()) checkedLabel[0] = c.getText().toString();
            }
        });
        assertEquals(GameType.values().length, chipCount[0]);
        assertEquals(GameType.HANGMAN.label, checkedLabel[0]);
        onView(withId(R.id.hangman_section)).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));

        int hangmanIndex = java.util.Arrays.asList(GameType.values()).indexOf(GameType.HANGMAN);
        onView(withId(R.id.game_type_chip_group)).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .perform(clickChildAt(hangmanIndex));   // un-pick (empty selection is ignored)
        onView(withId(R.id.game_type_chip_group)).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .perform(clickChildAt(hangmanIndex));   // pick again
        onView(withId(R.id.hangman_section)).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));
    }

    // ---------------------------------------------------------------------
    // CG3. Game: a Hangman pin is saved with the word in upper case and is
    //      playable from the backend
    // ---------------------------------------------------------------------
    @Test
    public void createGame_hangman_savesUppercaseWord() throws Exception {
        String title = "EspressoGame" + (System.currentTimeMillis() % 1000000);
        try {
            java.util.concurrent.atomic.AtomicReference<String> saved =
                    showSheet(CreateGamePinDialogFragment.newInstance(TEST_PIN_LAT, TEST_PIN_LNG, TEST_USER_ID), "CreateGamePinDialogFragment");

            fillInDialog(R.id.create_game_pin_title, title);
            fillInDialog(R.id.create_game_pin_description, "made by espresso");
            fillInDialog(R.id.hangman_word_input, "  espresso ");
            clickInDialog(R.id.create_game_replayable);
            clickInDialog(R.id.create_game_create_button);

            waitUntil("game dialog should close after saving", () -> !fragmentShowing("CreateGamePinDialogFragment"));
            assertEquals(title + "|" + TEST_PIN_LAT + "|" + TEST_PIN_LNG, saved.get());

            JSONObject pin = findPinByName(title);
            assertTrue("game pin should be on the server", pin != null);
            assertEquals(String.valueOf(GameType.HANGMAN.key), pin.optString("GameSelect"));
            assertEquals("ESPRESSO", getHangmanWordFromServer(pin.optInt("id")));
        } finally {
            deletePinQuietly(findPinIdByName(title));
        }
    }

    // ===================== create dialog helpers =====================

    /**
     * Shows a bottom-sheet dialog on the map, fully expanded, and returns a holder that gets
     * "title|lat|lng" when its save listener fires. Uses the dialog's own setter when it has one.
     */
    private java.util.concurrent.atomic.AtomicReference<String> showSheet(
            final androidx.fragment.app.DialogFragment f, final String tag) {
        final java.util.concurrent.atomic.AtomicReference<String> saved =
                new java.util.concurrent.atomic.AtomicReference<>(null);
        SystemClock.sleep(SERVER_WAIT); // let the map finish its first load
        rule.getScenario().onActivity(activity -> {
            f.show(activity.getSupportFragmentManager(), tag);
            activity.getSupportFragmentManager().executePendingTransactions();

            // set after onAttach so it replaces the activity as listener
            AddPinDialogFragment.OnPinSaveListener l = (title, lat, lng) -> saved.set(title + "|" + lat + "|" + lng);
            if (f instanceof CreateRsvpinDialogFragment) {
                ((CreateRsvpinDialogFragment) f).setOnRsvpinSaveListener(l);
            } else if (f instanceof CreateDynamicPinDialogFragment) {
                ((CreateDynamicPinDialogFragment) f).setOnDynamicPinSaveListener(l);
            } else if (f instanceof CreateGamePinDialogFragment) {
                ((CreateGamePinDialogFragment) f).setOnGamePinSaveListener(l);
            } else {
                try {   // CreatePollPinDialogFragment has no setter
                    java.lang.reflect.Field field = f.getClass().getDeclaredField("listener");
                    field.setAccessible(true);
                    field.set(f, l);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }

            if (f.getDialog() instanceof com.google.android.material.bottomsheet.BottomSheetDialog) {
                ((com.google.android.material.bottomsheet.BottomSheetDialog) f.getDialog()).getBehavior()
                        .setState(com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED);
            }
        });
        SystemClock.sleep(ANIM_WAIT);
        return saved;
    }

    private interface SheetCheck {
        void check(android.view.View sheetView);
    }

    /** Runs a check on the main thread against the dialog fragment's view. */
    private void inSheet(final String tag, final SheetCheck check) {
        rule.getScenario().onActivity(activity -> {
            Fragment f = activity.getSupportFragmentManager().findFragmentByTag(tag);
            assertTrue(tag + " has no view", f != null && f.getView() != null);
            check.check(f.getView());
        });
    }

    private static void fillInDialog(int fieldId, String text) {
        onView(withId(fieldId))
                .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .perform(setTextForce(text));
    }

    private static void clickInDialog(int viewId) {
        onView(withId(viewId))
                .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .perform(forceClick());
    }

    // =====================================================================
    // =====================================================================
    //  GAME PIN INFO WINDOW (GamePinInfoWindow)
    // =====================================================================
    // =====================================================================

    private static final String GAME_TITLE = "Espresso Game";
    private static final String GAME_DESCRIPTION = "game description";
    private static final int GAME_OTHER_CREATOR_ID = 424242;   // only compared locally

    private Marker gameMarker;
    private GamePinInfoWindow gameWindow;

    // ---------------------------------------------------------------------
    // G1. Guesser: title/description shown, no stats/edit/delete, the play
    //     button says "Play <game>" and opens Hangman for this pin
    // ---------------------------------------------------------------------
    @Test
    public void gameWindow_guesser_playOpensHangman() throws Exception {
        // answer the Hangman launch instead of really opening it
        Intents.intending(hasComponent(HangmanActivity.class.getName()))
                .respondWith(new android.app.Instrumentation.ActivityResult(android.app.Activity.RESULT_OK, null));

        SystemClock.sleep(SERVER_WAIT);
        openGameWindow(gamePinJson(HANGMAN_PIN_ID, GAME_OTHER_CREATOR_ID, "Note", GameType.HANGMAN.key), TEST_USER_ID);

        onView(withId(R.id.game_pin_title_text)).check(matches(withText(GAME_TITLE)));
        onView(withId(R.id.game_pin_description_text)).check(matches(withText(GAME_DESCRIPTION)));
        onView(withId(R.id.game_pin_stats_text)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
        onView(withId(R.id.game_pin_editIcon)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
        onView(withId(R.id.game_pin_deleteIcon)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
        onView(withId(R.id.game_pin_join)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));
        onView(withId(R.id.game_pin_join)).check(matches(withText("Play " + GameType.HANGMAN.label)));

        onView(withId(R.id.game_pin_join)).perform(forceClick());

        intended(allOf(
                hasComponent(HangmanActivity.class.getName()),
                androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra(HangmanActivity.EXTRA_PIN_ID, HANGMAN_PIN_ID),
                androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra(HangmanActivity.EXTRA_USER_ID, TEST_USER_ID),
                androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra(HangmanActivity.EXTRA_TITLE, GAME_TITLE)));
        waitUntil("info window should close", () -> !gameWindowOpen());
    }

    // ---------------------------------------------------------------------
    // G2. Creator (owner under note's "User"): stats show the server's
    //     wins/losses/quits, play hidden; edit opens the edit dialog
    // ---------------------------------------------------------------------
    @Test
    public void gameWindow_creator_showsStatsAndEditOpensDialog() throws Exception {
        String expectedStats = "Wins: " + gameCount("wins", HANGMAN_PIN_ID)
                + "   Losses: " + gameCount("loses", HANGMAN_PIN_ID)
                + "   Quits: " + gameCount("rageQuits", HANGMAN_PIN_ID);

        SystemClock.sleep(SERVER_WAIT);
        openGameWindow(gamePinJson(HANGMAN_PIN_ID, TEST_USER_ID, "User", GameType.HANGMAN.key), TEST_USER_ID);

        onView(withId(R.id.game_pin_join)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
        onView(withId(R.id.game_pin_editIcon)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));
        onView(withId(R.id.game_pin_deleteIcon)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));
        onView(withId(R.id.game_pin_stats_text)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));
        waitForText(R.id.game_pin_stats_text, expectedStats);

        onView(withId(R.id.game_pin_editIcon)).perform(forceClick());
        waitUntil("edit dialog should open", () -> fragmentShowing("EditPinDialogFragment"));
        waitUntil("info window should close", () -> !gameWindowOpen());
    }

    // ---------------------------------------------------------------------
    // G3. A pin with no id, no game and no note: shown to a guesser, play
    //     and delete do nothing, edit just closes the window (no dialog)
    // ---------------------------------------------------------------------
    @Test
    public void gameWindow_incompletePin_buttonsDoNothing() throws Exception {
        SystemClock.sleep(SERVER_WAIT);
        openGameWindow(new JSONObject().put("PinName", GAME_TITLE), TEST_USER_ID);

        onView(withId(R.id.game_pin_description_text)).check(matches(withText("")));
        onView(withId(R.id.game_pin_join)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));

        onView(withId(R.id.game_pin_join)).perform(forceClick());
        onView(withId(R.id.game_pin_deleteIcon)).perform(forceClick());
        SystemClock.sleep(1000);
        assertTrue("play/delete should do nothing", gameWindowOpen());
        assertTrue(gameMarkerOnMap());

        onView(withId(R.id.game_pin_editIcon)).perform(forceClick());
        waitUntil("info window should close", () -> !gameWindowOpen());
        SystemClock.sleep(ANIM_WAIT);
        assertFalse("no edit dialog without a pin id", fragmentShowing("EditPinDialogFragment"));
    }

    // ---------------------------------------------------------------------
    // G4. Creator delete removes the pin from the server and the map
    // ---------------------------------------------------------------------
    @Test
    public void gameWindow_creatorDelete_removesPin() throws Exception {
        String name = "EspressoGameDel" + (System.currentTimeMillis() % 1000000);
        int pinId = createThrowawayPin(name);
        try {
            SystemClock.sleep(SERVER_WAIT);
            openGameWindow(gamePinJson(pinId, TEST_USER_ID, "Note", GameType.HANGMAN.key), TEST_USER_ID);

            onView(withId(R.id.game_pin_deleteIcon)).perform(forceClick());

            waitUntil("marker should be removed from the map", () -> !gameMarkerOnMap());
            waitUntil("info window should close", () -> !gameWindowOpen());
            assertFalse("pin should be gone from the server", pinExistsOnServer(pinId));
        } finally {
            deletePinQuietly(pinId);
        }
    }

    // ===================== game window helpers =====================

    private void openGameWindow(final JSONObject pin, final int viewerId) {
        rule.getScenario().onActivity(activity -> {
            MapView map = activity.findViewById(R.id.map_view);
            org.osmdroid.views.overlay.infowindow.InfoWindow.closeAllInfoWindowsOn(map);
            org.osmdroid.api.IGeoPoint c = map.getMapCenter();
            Marker m = new Marker(map);
            m.setPosition(new org.osmdroid.util.GeoPoint(c.getLatitude(), c.getLongitude()));
            m.setTitle(pin.optString("PinName", "Pin"));
            m.setRelatedObject(pin);
            GamePinInfoWindow w = new GamePinInfoWindow(map, viewerId);
            m.setInfoWindow(w);
            map.getOverlays().add(m);
            m.showInfoWindow();
            map.invalidate();
            gameMarker = m;
            gameWindow = w;
        });
        SystemClock.sleep(ANIM_WAIT);
    }

    private boolean gameWindowOpen() {
        AtomicBoolean open = new AtomicBoolean(false);
        rule.getScenario().onActivity(activity -> open.set(gameWindow != null && gameWindow.isOpen()));
        return open.get();
    }

    private boolean gameMarkerOnMap() {
        AtomicBoolean found = new AtomicBoolean(false);
        rule.getScenario().onActivity(activity -> {
            MapView map = activity.findViewById(R.id.map_view);
            found.set(map.getOverlays().contains(gameMarker));
        });
        return found.get();
    }

    /**
     * Game pin JSON. ownerKey is "Note" to put the creator under Note.user,
     * or "User" to put it under Note.User (both spellings are accepted).
     */
    private static JSONObject gamePinJson(int pinId, int creatorId, String ownerKey, Object gameKey) throws Exception {
        JSONObject note = new JSONObject().put("note", GAME_DESCRIPTION);
        note.put("User".equals(ownerKey) ? "User" : "user", new JSONObject().put("id", creatorId));
        JSONObject pin = new JSONObject()
                .put("PinName", GAME_TITLE)
                .put("Note", note)
                .put("GameSelect", gameKey);
        if (pinId != -1) pin.put("id", pinId);
        return pin;
    }

    /** wins / loses / rageQuits count for a game pin, 0 if the server doesn't give a number. */
    private static int gameCount(String path, int pinId) {
        try {
            return Integer.parseInt(http("GET", ApiConfig.BASE_URL + "/gamePins/" + path + "/" + pinId, null).trim());
        } catch (Throwable e) {
            return 0;
        }
    }
}