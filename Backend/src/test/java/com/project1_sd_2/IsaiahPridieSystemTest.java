package com.project1_sd_2;

import com.project1_sd_2.notes.Note;
import com.project1_sd_2.notes.NoteRepository;
import com.project1_sd_2.user.UserRepository;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;	// SBv3
//import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.beans.factory.annotation.Autowired;
import static org.junit.jupiter.api.Assertions.*;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Base64;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.TimeUnit;

import com.project1_sd_2.pin.dynamicPins.DynamicPinService;
import com.project1_sd_2.user.UserRepository;



@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@RunWith(SpringRunner.class)
public class IsaiahPridieSystemTest {

    @Autowired
    private DynamicPinService dynamicPinService;

    @LocalServerPort
    int port;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private UserRepository testUserRepository;

    @Before
    public void setUp() {
        RestAssured.port = port;
        RestAssured.baseURI = "http://localhost";
    }

    static int pinId = 0;  // Use the same created pin throughout all tests. Delete after testing
    static int noteId = 0; // Use the same create note throughout all moderation tests.
    static List<Note> noteList = new ArrayList<>();
    static int lobbyId = 0;
    static int chatId = 0;
    private int moderationRootNoteId = 0;
    private int moderationFilterId = 1;
    private final int moderationModId = 1;
    private int testModId = 0;
    private final int testModUserId = 89;
    private final int privilegedUserId = 90;

    // Test Methods:


    // region DynamicPinTest
    @Test   // Single Test
    public void dynamicPinPostTest() throws JSONException {
        String json = """
            {
                "PinName":  "Test Dynamic Pin",
                "Pin_Long": "-91.6656",
                "Pin_Lat":  "41.98",
                "Duration": "1.25",
                "Note": {
                    "note": "Testing Dynamic Pin Note (Post Method)",
                    "user": { "id": "89" }
                },
                "Lobby":{
                    "Capacity":   "500",
                    "Title":      "Lobby SystemTest for Dynamic Pin",
                    "InviteOnly": false
                }
            }
            """;

        // Send Post Request
        Response response = RestAssured.given().
            header("Content-Type", "application/json").
            body(json).         // Supply json object
            when().
            post("/dynamicPins");   // Post Method and endpoint url

        // Check Status Code
        int statusCode = response.getStatusCode();
        assertEquals(200, statusCode);
        String returnString = response.getBody().asString();

        // Calculate Expected Expiration Time.
        JSONObject inputObj = new JSONObject(json); // Inside the try block b/c it complains about potential unhandled exceptions
        LocalDateTime expectedExpirationTime = dynamicPinService.changeTime(LocalDateTime.now(), inputObj.getDouble("Duration"));

        // Check Response Body
        JSONObject returnObj = new JSONObject(returnString);
        pinId = returnObj.getInt("id"); // Get Pin ID to delete created pin
        if (pinId == 0) { throw new JSONException("Pin ID is 0"); }
        JSONObject returnNoteObj = returnObj.getJSONObject("Note");
        noteId = returnNoteObj.getInt("id");
        JSONObject returnUserObj = returnNoteObj.getJSONObject("user");
        JSONObject returnLobbyObj = returnObj.getJSONObject("Lobby");
        assertEquals("Test Dynamic Pin", returnObj.get("PinName"));     // Pin Name
        assertEquals(-91.6656, returnObj.getDouble("Pin_Long"));               // Pin Longitude
        assertEquals(41.98, returnObj.getDouble("Pin_Lat"));             // Pin Latitude
        assertTrue  (inTimeRange(10, 10, expectedExpirationTime, LocalDateTime.parse(returnObj.getString("expirationTime"))));   // Pin Expiration Time
        assertEquals("Testing Dynamic Pin Note (Post Method)", returnNoteObj.get("note"));  // Pin Note
        assertEquals(89, returnUserObj.getInt("id"));              // User ID
        assertEquals(500, returnLobbyObj.getInt("Capacity"));           // Lobby Capacity
        assertEquals("Lobby SystemTest for Dynamic Pin", returnLobbyObj.get("Title"));  // Lobby
        assertEquals(false, returnLobbyObj.getBoolean("InviteOnly"));       // Lobby InviteOnly Flag

        System.out.println("Dynamic Pin Creation Passed");

        getPinByIdTest();
        getPinsByUserIdTest();

        pinPatchTitleTest();
        pinPatchLongitudeTest();
        pinPatchLatitudeTest();

        pinPatchNoteTest();
        pinPatchLikeTest();
        pinPatchDislikeTest();

        pinPatchExpirationTime1Test();
        pinPatchExpirationTime2Test();

        PinDelete();
    }
// endregion DynamicPinTest

        // region PatchDynamicPinTest
    // Test Patch method for altering a Pin Name
    public void pinPatchTitleTest() throws JSONException {
        String newPinName = "Test Dynamic Pin [PATCHED]";

        Response response = RestAssured.given().
            when().
            patch("/pins/{id}/pinName/{pinName}", pinId, newPinName);

        assertEquals(200, response.getStatusCode());

        JSONObject json = new JSONObject(response.getBody().asString());
        String responseString = json.getString("PinName");

        assertEquals(newPinName, responseString);   // Check new Pin Name

        System.out.println("Patch Pin Name Passed");
    }

    // Test Patch method for altering a Pin Longitude
    public void pinPatchLongitudeTest() throws JSONException {
        double newLongitude = -91.596893;

        Response response = RestAssured.given().
            when().
            patch("/pins/{id}/pinLong/{pinLong}", pinId, newLongitude);

        assertEquals(200, response.getStatusCode());

        JSONObject json = new JSONObject(response.getBody().asString());
        assertEquals(newLongitude, json.getDouble("Pin_Long"), 0.00001);  // Check new Longitude

        System.out.println("Patch Pin Longitude Passed");

    }

    // Test Patch method for altering a Pin Latitude
    public void pinPatchLatitudeTest() throws JSONException {
        double newLatitude = 42.033279;

        Response response = RestAssured.given().
                when().
                patch("/pins/{id}/pinLat/{pinLat}", pinId, newLatitude);

        assertEquals(200, response.getStatusCode());

        JSONObject json = new JSONObject(response.getBody().asString());
        assertEquals(newLatitude, json.getDouble("Pin_Lat"), 0.00001);  // Check new Latitude

        System.out.println("Patch Pin Latitude Passed");
    }

    // Test Patch method for altering a Pin Note
    public void pinPatchNoteTest() throws JSONException {
        String newNote = "Testing Dynamic Pin Note (Post Method) [PATCHED]";

        Response response = RestAssured.given().
                contentType("text/plain").
                body(newNote).
                when().
                patch("/notes/edit_note/{id}", noteId);

        assertEquals(200, response.getStatusCode());

        JSONObject json = new JSONObject(response.getBody().asString());
        assertEquals(newNote, json.getString("note")); // Check new Note

        System.out.println("Patch Note text Passed");
    }

    // Test Patch method for liking a Note
    public void pinPatchLikeTest() throws JSONException {

        Response response = RestAssured.given().
                when().
                patch("/notes/like/{id}", noteId);

        assertEquals(200, response.getStatusCode());

        JSONObject json = new JSONObject(response.getBody().asString());
        assertEquals(1, json.getInt("likeCount")); // Check Like Count

        System.out.println("Patch Note Like Count Passed");
    }

    // Test Patch method for disliking a Note
    public void pinPatchDislikeTest() throws JSONException {

        Response response = RestAssured.given().
                when().
                patch("/notes/dislike/{id}", noteId);

        assertEquals(200, response.getStatusCode());

        JSONObject json = new JSONObject(response.getBody().asString());
        assertEquals(1, json.getInt("dislikeCount")); // Check Dislike Count

        System.out.println("Patch Note Dislike Count Passed");
    }

    // Test Patch method for changing expiration time based on existing expiration time
    public void pinPatchExpirationTime1Test() throws JSONException {
        double offset = 0.75;

        Response getResponse = RestAssured.given().
                when().
                get("/pins/" + pinId);

        assertEquals(200, getResponse.getStatusCode());

        JSONObject getObj = new JSONObject(getResponse.getBody().asString());
        LocalDateTime oldExpirationTime = LocalDateTime.parse(getObj.getString("expirationTime"));
        LocalDateTime expectedExpirationTime = dynamicPinService.changeTime(oldExpirationTime, offset);

        Response response = RestAssured.given().
                when().
                patch("/pins/{id}/currentTime/offset/{offset}", pinId, offset);

        assertEquals(200, response.getStatusCode());

        JSONObject returnObj = new JSONObject(response.getBody().asString());
        LocalDateTime realExpirationTime = LocalDateTime.parse(returnObj.getString("expirationTime"));
        assertEquals(pinId, returnObj.getInt("id"));
        assertEquals(expectedExpirationTime, realExpirationTime);

        System.out.println("Patch Pin Current Expiration Time Passed");
    }

    // Test Patch method for changing expiration time based on current local time
    public void pinPatchExpirationTime2Test() throws JSONException {
        double offset = 2.5;

        Response response = RestAssured.given().
                when().
                patch("/pins/{id}/localTime/offset/{offset}", pinId, offset);

        assertEquals(200, response.getStatusCode());

        LocalDateTime expectedExpirationTime = dynamicPinService.changeTime(LocalDateTime.now(), offset);

        JSONObject returnObj = new JSONObject(response.getBody().asString());
        LocalDateTime realExpirationTime = LocalDateTime.parse(returnObj.getString("expirationTime"));

        assertEquals(pinId, returnObj.getInt("id"));
        assertTrue(inTimeRange(10, 10, expectedExpirationTime, realExpirationTime));

        System.out.println("Patch Pin Local Expiration Time Passed");
    }
    // endregion PatchDynamicPinTest

        // region GetPinTests
    // Test Get method for retrieving a specific Pin
    public void getPinByIdTest() throws JSONException {

        Response response = RestAssured.given().
                when().
                get("/pins/" + pinId);

        assertEquals(200, response.getStatusCode());

        JSONObject returnObj = new JSONObject(response.getBody().asString());

        assertEquals(pinId, returnObj.getInt("id"));
        assertEquals("Test Dynamic Pin", returnObj.getString("PinName"));
        assertEquals(-91.6656, returnObj.getDouble("Pin_Long"), 0.00001);
        assertEquals(41.98, returnObj.getDouble("Pin_Lat"), 0.00001);

        System.out.println("Get Specific Pin Passed");
    }

    // Test Get method for retrieving Pins belonging to a User
    public void getPinsByUserIdTest() throws JSONException {
        int userId = 89;

        Response response = RestAssured.given().
                when().
                get("/pins/userId/" + userId);

        assertEquals(200, response.getStatusCode());

        JSONArray returnArray = new JSONArray(response.getBody().asString());
        boolean pinFound = false;

        for (int i = 0; i < returnArray.length(); i++) {
            JSONObject returnObj = returnArray.getJSONObject(i);
            JSONObject returnNoteObj = returnObj.getJSONObject("Note");
            JSONObject returnUserObj = returnNoteObj.getJSONObject("user");
            assertEquals(userId, returnUserObj.getInt("id"));
            if (returnObj.getInt("id") == pinId) { pinFound = true; }
        }

        assertTrue(pinFound);
        System.out.println("Get Pins By User ID Passed");
    }
    // endregion GetPinTests

        // region GetLivePinsTest
    public void getAllNonExpiredPinsTest() throws JSONException {

        LocalDateTime currentTime = LocalDateTime.now();

        Response response = RestAssured.given()
                .when()
                .get("/pins/live");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONArray returnArray = new JSONArray(returnString);

        for (int i = 0; i < returnArray.length(); i++) {

            JSONObject returnObj = returnArray.getJSONObject(i);
            LocalDateTime expirationTime = LocalDateTime.parse(returnObj.getString("expirationTime"));

            assertTrue(expirationTime.isAfter(currentTime));
        }

        System.out.println("Get All Non-Expired Pins Passed");
    }
        // endregion GetLivePinsTest

        // region PostNormalPinTest
    // Test Post method for creating a normal Pin
    @Test
    public void pinPostTest() throws JSONException {
        String json = """
        {
            "PinName": "Test Normal Pin",
            "Pin_Long": "-91.6656",
            "Pin_Lat": "41.98",
            "Duration": "1.25",
            "Note": {
                "note": "Testing Normal Pin Note (Post Method)",
                "user": { "id": "89" }
            }
        }
        """;

        Response response = RestAssured.given().
                header("Content-Type", "application/json").
                body(json).
                when().
                post("/pins");

        assertEquals(200, response.getStatusCode());

        JSONObject inputObj = new JSONObject(json);
        LocalDateTime expectedExpirationTime = dynamicPinService.changeTime(
                LocalDateTime.now(), inputObj.getDouble("Duration"));

        JSONObject returnObj = new JSONObject(response.getBody().asString());
        pinId = returnObj.getInt("id");
        if (pinId == 0) { throw new JSONException("Pin ID is 0"); }

        JSONObject returnNoteObj = returnObj.getJSONObject("Note");
        JSONObject returnUserObj = returnNoteObj.getJSONObject("user");

        assertEquals("Test Normal Pin", returnObj.getString("PinName"));
        assertEquals(-91.6656, returnObj.getDouble("Pin_Long"), 0.00001);
        assertEquals(41.98, returnObj.getDouble("Pin_Lat"), 0.00001);
        assertTrue(inTimeRange(10, 10, expectedExpirationTime,
                LocalDateTime.parse(returnObj.getString("expirationTime"))));
        assertEquals("Testing Normal Pin Note (Post Method)", returnNoteObj.getString("note"));
        assertEquals(89, returnUserObj.getInt("id"));

        System.out.println("Normal Pin Creation Passed");

        PinDelete();
    }
    // endregion PostNormalPinTest

        // region DeletePinTest
    // Test Delete method for Deleting a Pin
    public void PinDelete() throws JSONException {
        Response response = RestAssured.given().
                when().
                delete("/pins/" + pinId);

        assertEquals(200, response.getStatusCode());

        JSONObject json = new JSONObject(response.getBody().asString());
        assertEquals("success", json.getString("message"));

        System.out.println("Delete Pin Passed");
    }
    // endregion DeletePinTest



    // region Note Test
    /*
     *      1 + 2 + 4 = 7 notes (perfect (small) tree)
     */
    @Test
    public void noteTest() throws JSONException {
        String json =
        """
        {
            "user": { "id": 89 },
            "note": "TEST NOTE - 0"
        }
        """;

        // Send Post Request
        Response response = RestAssured.given().
                header("Content-Type", "application/json").
                body(json).
                when().
                post("/notes");

        assertEquals(200, response.getStatusCode());

        // May or may not fail depending on concurrency bug. I don't care to change how note works just to avoid using this
        Note firstNote = noteRepository.findFirstByOrderByIdDesc();

        // Check Results
        assertEquals("TEST NOTE - 0", firstNote.getNote());
        assertEquals(0, firstNote.getLikeCount());
        assertEquals(0, firstNote.getDislikeCount());
        assertFalse(firstNote.getIsFlagged());
        assertNull(firstNote.getParentId());

        System.out.println("Root Note Creation Passed");
        noteList.add(firstNote);

        // Generate Child Note Tree for Root Note
        int i;
        for (i = 1; i < 7; i++) {   // Create 6 child notes (+2 layers) to test notes and tree structure/methods
            String string = "TEST NOTE - " + i;
            int parentId = noteList.get((i - 1) / 2).getId();
            createNote(89, parentId, string, i);
        }

        // Test Methods
        getNumRepliesTest_0();
        getNumRepliesTest_1();
        getNumRepliesTest_2();

        getNoteTest();
        getNumberOfNotesTest();

        likeNoteTest();
        dislikeNoteTest();
        updateNoteTest();

        deleteNoteTest();
    }
// endregion Note Test

        // region GetNumDirectRepliesTest
    // Test Get Number of Replies (children) of Root.
    private void getNumRepliesTest_0() {
        int id = noteList.get(0).getId();

        Response response = RestAssured.given().
                when().
                get("/notes/numReplies/" + id);

        assertEquals(200, response.getStatusCode());
        assertEquals("2", response.getBody().asString());
        System.out.println("Get Number of Replies Passed For Root Note");
    }

    // Test Get Number of Replies (children) of a Child beneath Root.
    private void getNumRepliesTest_1() {
        int id = noteList.get(1).getId();

        Response response = RestAssured.given().
                when().
                get("/notes/numReplies/" + id);

        assertEquals(200, response.getStatusCode());
        assertEquals("2", response.getBody().asString());

        System.out.println("Get Number of Replies Passed For a Child of Root Note");
    }

    // Test Get Number of Replies (children) of A Childless Note.
    private void getNumRepliesTest_2() {
        int id = noteList.get(3).getId();

        Response response = RestAssured.given().
                when().
                get("/notes/numReplies/" + id);

        assertEquals(200, response.getStatusCode());
        assertEquals("0", response.getBody().asString());

        System.out.println("Get Number of Replies Passed For a Child of Root Note");
    }
    // endregion GetNumDirectRepliesTest

        // region GetSingleNoteTest
    // Test Getting a single note
    private void getNoteTest() throws JSONException {
        int id = noteList.get(1).getId();

        Response response = RestAssured.given().
                when().
                get("/notes/" + id);

        assertEquals(200, response.getStatusCode());

        JSONObject returnObj = new JSONObject(response.getBody().asString());
        assertEquals(id, returnObj.getInt("id"));
        assertEquals("TEST NOTE - 1", returnObj.getString("note"));
        assertEquals(noteList.get(0).getId(), returnObj.getInt("parentId"));

        System.out.println("Get Note Passed");
    }
    // endregion GetSingleNoteTest

        // region GetSpecificNumNotesTest
    // Get Specific Number of Notes Test (Single note to test limits)
    private void getNumberOfNotesTest() throws JSONException {
        int id = noteList.get(0).getId();

        Response response = RestAssured.given().
                when().
                get("/notes/" + id + "/many?numWanted=1");

        assertEquals(200, response.getStatusCode());

        JSONArray returnArray = new JSONArray(response.getBody().asString());
        assertEquals(1, returnArray.length());
        assertEquals(id, returnArray.getJSONObject(0).getInt("parentId"));

        System.out.println("Get Specific Number of Notes Passed");
    }
    // endregion GetSpecificNumNotesTest

        // region PatchNoteTest
    // PatchNoteLikeTest
    private void likeNoteTest() throws JSONException {
        int id = noteList.get(0).getId();

        Response response = RestAssured.given().
                when().
                patch("/notes/like/" + id);

        assertEquals(200, response.getStatusCode());

        JSONObject returnObj = new JSONObject(response.getBody().asString());
        assertEquals(id, returnObj.getInt("id"));
        assertEquals(1, returnObj.getInt("likeCount"));

        System.out.println("Like Note Passed");
    }

    // PatchNoteDislikeTest
    private void dislikeNoteTest() throws JSONException {
        int id = noteList.get(0).getId();

        Response response = RestAssured.given().
                when().
                patch("/notes/dislike/" + id);

        assertEquals(200, response.getStatusCode());

        JSONObject returnObj = new JSONObject(response.getBody().asString());
        assertEquals(id, returnObj.getInt("id"));
        assertEquals(1, returnObj.getInt("dislikeCount"));

        System.out.println("Dislike Note Passed");
    }

    // PatchNote
    private void updateNoteTest() throws JSONException {
        int id = noteList.get(0).getId();
        String message = "TEST NOTE - EDITED";

        Response response = RestAssured.given().
                header("Content-Type", "text/plain").
                body(message).
                when().
                patch("/notes/edit_note/" + id);

        assertEquals(200, response.getStatusCode());

        JSONObject returnObj = new JSONObject(response.getBody().asString());
        assertEquals(id, returnObj.getInt("id"));
        assertEquals(message, returnObj.getString("note"));

        System.out.println("Update Note Passed");
    }
    // endregion PatchNoteTest

        // region DeleteNotesTest
    private void deleteNoteTest() throws JSONException {
        int id = noteList.get(0).getId();

        Response response = RestAssured.given().
                when().
                delete("/notes/" + id);

        assertEquals(200, response.getStatusCode());
        JSONObject returnObj = new JSONObject(response.getBody().asString());
        assertEquals("success", returnObj.getString("message"));

        for (Note note : noteList) {    // Make sure all created notes are gone from the database
            assertNull(noteRepository.findById(note.getId()));
        }

        noteList.clear();
        System.out.println("Delete Note Tree Passed");
    }
    // endregion DeleteNotesTest



    // region PostGamePinTest
    @Test
    public void gamePinPostTest() throws JSONException {
        String json = """
        {
            "PinName": "Test Game Pin",
            "Pin_Long": "-91.6656",
            "Pin_Lat": "41.98",
            "Duration": "1.25",
            "GameSelect": "Hangman",
            "GameData": "Computer",
            "Replayable": true,
            "Note": {
                "note": "Testing Game Pin Note (Post Method)",
                "user": { "id": "89" }
            },
            "Lobby": {
                "Capacity": "500",
                "Title": "Lobby SystemTest for Game Pin",
                "InviteOnly": false
            }
        }
        """;

        // Send Post Request
        Response response = RestAssured.given().
                header("Content-Type", "application/json").
                body(json).
                when().
                post("/gamePins");

        assertEquals(200, response.getStatusCode());

        // Calculate Expected Expiration Time
        JSONObject inputObj = new JSONObject(json);
        LocalDateTime expectedExpirationTime = dynamicPinService.changeTime(LocalDateTime.now(), inputObj.getDouble("Duration"));

        // Check Response Body
        JSONObject returnObj = new JSONObject(response.getBody().asString());

        pinId = returnObj.getInt("id");
        if (pinId == 0) { throw new JSONException("Pin ID is 0"); }

        JSONObject returnNoteObj = returnObj.getJSONObject("Note");
        JSONObject returnUserObj = returnNoteObj.getJSONObject("user");
        JSONObject returnLobbyObj = returnObj.getJSONObject("Lobby");

        noteId = returnNoteObj.getInt("id");

        assertEquals("Test Game Pin", returnObj.getString("PinName"));
        assertEquals(-91.6656, returnObj.getDouble("Pin_Long"), 0.00001);
        assertEquals(41.98, returnObj.getDouble("Pin_Lat"), 0.00001);
        assertTrue(inTimeRange(10, 10, expectedExpirationTime, LocalDateTime.parse(returnObj.getString("expirationTime"))));
        assertEquals("Hangman", returnObj.getString("GameSelect"));
        assertEquals("Testing Game Pin Note (Post Method)", returnNoteObj.getString("note"));
        assertEquals(89, returnUserObj.getInt("id"));
        assertEquals(500, returnLobbyObj.getInt("Capacity"));
        assertEquals("Lobby SystemTest for Game Pin", returnLobbyObj.getString("Title"));
        assertFalse(returnLobbyObj.getBoolean("InviteOnly"));

        System.out.println("Game Pin Creation Passed");

        // Get Game Pin Tests
        getAllGamePinsTest();
        getGameStringDataTest("Computer");
        getGameReplayabilityTest(true);

        // Verify Default Statistics
        getGameWinCountTest(0);
        getGameLoseCountTest(0);
        getGameRageQuitCountTest(0);

        // Patch Game Pin Statistics
        gamePinPatchWinTest();
        gamePinPatchLoseTest();
        gamePinPatchRageQuitTest();

        // Verify Updated Statistics
        getGameWinCountTest(1);
        getGameLoseCountTest(1);
        getGameRageQuitCountTest(1);

        gamePinFlagTest();  // Flag Game Pin

//        gamePinPutTest();   // Put Game Pin
//        gamePinNonReplayableTest(); // Test Non-Replayable Game

        PinDelete();    // Delete Game Pin

    }
// endregion PostGamePinTest

    // region NonReplayableGamePinTest
@Test
public void gamePinNonReplayablePostTest() throws JSONException {
    String json = """
        {
            "PinName": "Test Non-Replayable Game Pin",
            "Pin_Long": "-91.6656",
            "Pin_Lat": "41.98",
            "Duration": "1.25",
            "GameSelect": "Hangman",
            "GameData": "Computer",
            "Replayable": false,
            "Note": {
                "note": "Testing Non-Replayable Game Pin",
                "user": { "id": "89" }
            },
            "Lobby": {
                "Capacity": "500",
                "Title": "Non-Replayable Game Pin Lobby",
                "InviteOnly": false
            }
        }
        """;

        // Send Post Request
        Response response = RestAssured.given().
                header("Content-Type", "application/json").
                body(json).
                when().
                post("/gamePins");

        assertEquals(200, response.getStatusCode());

        JSONObject returnObj = new JSONObject(response.getBody().asString());

        pinId = returnObj.getInt("id");
        if (pinId == 0) { throw new JSONException("Pin ID is 0"); }

        // Verify Replayability
        getGameReplayabilityTest(false);

        // Verify Default Statistics
        getGameWinCountTest(0);
        getGameLoseCountTest(0);
        getGameRageQuitCountTest(0);

        // Record First Win
        gamePinPatchWinTest();

        // Verify First Win Was Recorded
        getGameWinCountTest(1);
        getGameLoseCountTest(0);
        getGameRageQuitCountTest(0);

        // Attempt to Record Additional Statistics
        gamePinPatchWinTest();
        gamePinPatchLoseTest();
        gamePinPatchRageQuitTest();

        // Verify Statistics Did Not Change
        getGameWinCountTest(1);
        getGameLoseCountTest(0);
        getGameRageQuitCountTest(0);

        System.out.println("Non-Replayable Game Pin Passed");

        PinDelete();
    }
    // endregion NonReplayableGamePinTest

        // region GetGamePinTests
    // Test Getting All Game Pins
    private void getAllGamePinsTest() throws JSONException {

        Response response = RestAssured.given().
                when().
                get("/gamePins");

        assertEquals(200, response.getStatusCode());

        JSONArray returnArray = new JSONArray(response.getBody().asString());
        boolean pinFound = false;

        for (int i = 0; i < returnArray.length(); i++) {
            JSONObject returnObj = returnArray.getJSONObject(i);

            if (returnObj.getInt("id") == pinId) { pinFound = true; }
        }

        assertTrue(pinFound);
        System.out.println("Get All Game Pins Passed");
    }

    // Test Getting Game String Data
    private void getGameStringDataTest(String expectedData) {

        Response response = RestAssured.given().
                when().
                get("/gamePins/stringData/" + pinId);

        assertEquals(200, response.getStatusCode());
        assertEquals(expectedData, response.getBody().asString());

        System.out.println("Get Game String Data Passed");
    }

    // Test Getting Game Replayability
    private void getGameReplayabilityTest(boolean expectedReplayability) {

        Response response = RestAssured.given().
                when().
                get("/gamePins/replayable/" + pinId);

        assertEquals(200, response.getStatusCode());
        assertEquals(String.valueOf(expectedReplayability), response.getBody().asString());

        System.out.println("Get Game Replayability Passed");
    }

    // Test Getting Game Win Count
    private void getGameWinCountTest(int expectedWins) {

        Response response = RestAssured.given().
                when().
                get("/gamePins/wins/" + pinId);

        assertEquals(200, response.getStatusCode());
        assertEquals(String.valueOf(expectedWins), response.getBody().asString());

        System.out.println("Get Game Win Count Passed");
    }

    // Test Getting Game Lose Count
    private void getGameLoseCountTest(int expectedLoses) {

        Response response = RestAssured.given().
                when().
                get("/gamePins/losses/" + pinId);

        assertEquals(200, response.getStatusCode());
        assertEquals(String.valueOf(expectedLoses), response.getBody().asString());

        System.out.println("Get Game Lose Count Passed");
    }


    // Test Getting Game Rage Quit Count
    private void getGameRageQuitCountTest(int expectedRageQuits) {

        Response response = RestAssured.given().
                when().
                get("/gamePins/rageQuits/" + pinId);

        assertEquals(200, response.getStatusCode());
        assertEquals(String.valueOf(expectedRageQuits), response.getBody().asString());

        System.out.println("Get Game Rage Quit Count Passed");
    }

    // endregion GetGamePinTests

        // region PatchGamePinTests

    // Test Patch method for incrementing Win Count
    private void gamePinPatchWinTest() {
        int userId = 89;

        Response response = RestAssured.given().
                when().
                patch("/gamePins/wins/{pinId}/users/{userId}", pinId, userId);

        assertEquals(200, response.getStatusCode());

        System.out.println("Patch Game Win Count Request Passed");
    }


    // Test Patch method for incrementing Lose Count
    private void gamePinPatchLoseTest() {
        int userId = 89;

        Response response = RestAssured.given().
                when().
                patch("/gamePins/losses/{pinId}/users/{userId}", pinId, userId);

        assertEquals(200, response.getStatusCode());

        System.out.println("Patch Game Lose Count Request Passed");
    }


    // Test Patch method for incrementing Rage Quit Count
    private void gamePinPatchRageQuitTest() {
        int userId = 89;

        Response response = RestAssured.given().
                when().
                patch("/gamePins/rageQuits/{pinId}/users/{userId}", pinId, userId);

        assertEquals(200, response.getStatusCode());

        System.out.println("Patch Game Rage Quit Count Request Passed");
    }

    // endregion PatchGamePinTests

        // region FlagGamePinTest

    // Test Patch method for flagging a Game Pin. Should respond with http status code 501: NOT IMPLEMENTED
    private void gamePinFlagTest() {

        Response response = RestAssured.given().
                when().
                patch("/gamePins/flag/" + pinId);

        assertEquals(501, response.getStatusCode());

        System.out.println("Flag Game Pin Passed (Not Implemented)");
    }

    // endregion FlagGamePinTest

        // region NonReplayableGamePinTest

    // Test Game Pin Statistics When Replayability is False
    private void gamePinNonReplayableTest() {

        getGameReplayabilityTest(false);

        // Attempt to Modify Statistics Again
        gamePinPatchWinTest();
        gamePinPatchLoseTest();
        gamePinPatchRageQuitTest();

        // Verify Statistics Did Not Change
        getGameWinCountTest(1);
        getGameLoseCountTest(1);
        getGameRageQuitCountTest(1);

        System.out.println("Non-Replayable Game Pin Passed");
    }

    // endregion NonReplayableGamePinTest



    // region LobbyTest

    // Create DynamicPin For Lobby
    @Test
    public void lobbyTest() throws JSONException {
        String json = """
        {
            "PinName": "Test Pin for Lobby",
            "Pin_Long": "-91.6656",
            "Pin_Lat": "41.98",
            "Duration": "1.25",
            "Note": {
                "note": "Testing Lobby",
                "user": { "id": "89" }
            },
            "Lobby": {
                "Capacity": "500",
                "Title": "Test Lobby",
                "InviteOnly": false
            }
        }
        """;

        // Create Dynamic Pin and Lobby
        Response response = RestAssured.given().
                header("Content-Type", "application/json").
                body(json).
                when().
                post("/dynamicPins");

        assertEquals(200, response.getStatusCode());

        JSONObject returnObj = new JSONObject(response.getBody().asString());
        JSONObject returnLobbyObj = returnObj.getJSONObject("Lobby");

        pinId = returnObj.getInt("id");
        lobbyId = returnLobbyObj.getInt("id");

        assertTrue(pinId > 0);
        assertTrue(lobbyId > 0);

        assertEquals(500, returnLobbyObj.getInt("Capacity"));
        assertEquals("Test Lobby", returnLobbyObj.getString("Title"));
        assertFalse(returnLobbyObj.getBoolean("InviteOnly"));

        System.out.println("Lobby Creation Passed");

        // Get Lobby Tests
        getLobbyByIdTest();
        getAllLobbiesTest();
        getLobbyParticipantCountTest(0);
        getLobbyCapacityTest(500);
        getLobbyTitleTest("Test Lobby");
        getLobbyInviteOnlyTest(false);
        getLobbyDynamicPinTest();

        // Patch Lobby Tests
        lobbyPatchCapacityTest(250, 250);
        lobbyPatchTitleTest();
        lobbyPatchInviteOnlyTest();

        // Verify Patched Values
        getLobbyCapacityTest(250);
        getLobbyTitleTest("Test Lobby [PATCHED]");
        getLobbyInviteOnlyTest(true);

        // Test Negative Capacity
        lobbyPatchCapacityTest(-100, 100);
        getLobbyCapacityTest(100);

        // Delete Dynamic Pin and Lobby
        PinDelete();
        lobbyDeleteTest();
    }
// endregion LobbyTest

        // region GetLobbyTests
    // Test Getting a Specific Lobby
    private void getLobbyByIdTest() throws JSONException {

        Response response = RestAssured.given().
                when().
                get("/lobby/" + lobbyId);

        assertEquals(200, response.getStatusCode());

        JSONObject returnObj = new JSONObject(response.getBody().asString());

        assertEquals(lobbyId, returnObj.getInt("id"));
        assertEquals("Test Lobby", returnObj.getString("Title"));
        assertEquals(500, returnObj.getInt("Capacity"));
        assertFalse(returnObj.getBoolean("InviteOnly"));

        System.out.println("Get Specific Lobby Passed");
    }

    // Test Getting All Lobbies
    private void getAllLobbiesTest() throws JSONException {

        Response response = RestAssured.given().
                when().
                get("/lobby");

        assertEquals(200, response.getStatusCode());

        JSONArray returnArray = new JSONArray(response.getBody().asString());
        boolean lobbyFound = false;

        for (int i = 0; i < returnArray.length(); i++) {
            JSONObject returnObj = returnArray.getJSONObject(i);

            if (returnObj.getInt("id") == lobbyId) { lobbyFound = true; }
        }

        assertTrue(lobbyFound);

        System.out.println("Get All Lobbies Passed");
    }

    // Test Getting Lobby Participant Count
    private void getLobbyParticipantCountTest(int expectedCount) {

        Response response = RestAssured.given().
                when().
                get("/lobby/" + lobbyId + "/participantCount");

        assertEquals(200, response.getStatusCode());
        assertEquals(String.valueOf(expectedCount),
                response.getBody().asString());

        System.out.println("Get Lobby Participant Count Passed");
    }

    // Test Getting Lobby Capacity
    private void getLobbyCapacityTest(int expectedCapacity) {

        Response response = RestAssured.given().
                when().
                get("/lobby/" + lobbyId + "/participantCap");

        assertEquals(200, response.getStatusCode());
        assertEquals(String.valueOf(expectedCapacity),
                response.getBody().asString());

        System.out.println("Get Lobby Capacity Passed");
    }

    // Test Getting Lobby Title
    private void getLobbyTitleTest(String expectedTitle) {

        Response response = RestAssured.given().
                when().
                get("/lobby/" + lobbyId + "/title");

        assertEquals(200, response.getStatusCode());
        assertEquals(expectedTitle, response.getBody().asString());

        System.out.println("Get Lobby Title Passed");
    }

    // Test Getting Lobby Invite Only Status
    private void getLobbyInviteOnlyTest(boolean expectedInviteOnly) {

        Response response = RestAssured.given().
                when().
                get("/lobby/" + lobbyId + "/inviteOnly");

        assertEquals(200, response.getStatusCode());
        assertEquals(String.valueOf(expectedInviteOnly), response.getBody().asString());

        System.out.println("Get Lobby Invite Only Passed");
    }


    // Test Getting the Dynamic Pin Associated with a Lobby
    private void getLobbyDynamicPinTest() throws JSONException {

        Response response = RestAssured.given().
                when().
                get("/lobby/" + lobbyId + "/dynamicPin");

        assertEquals(200, response.getStatusCode());

        JSONObject returnObj = new JSONObject(response.getBody().asString());

        assertEquals(pinId, returnObj.getInt("id"));
        assertEquals("Test Pin for Lobby", returnObj.getString("PinName"));

        System.out.println("Get Lobby Dynamic Pin Passed");
    }
    // endregion GetLobbyTests

        // region PatchLobbyTests
    // Test Patch method for changing Lobby Capacity
    private void lobbyPatchCapacityTest(int newCapacity, int expectedCapacity)
            throws JSONException {

        Response response = RestAssured.given().
                when().
                patch("/lobby/{lobbyId}/capacity/{newCap}",
                        lobbyId, newCapacity);

        assertEquals(200, response.getStatusCode());

        JSONObject returnObj = new JSONObject(response.getBody().asString());

        assertEquals(lobbyId, returnObj.getInt("id"));
        assertEquals(expectedCapacity, returnObj.getInt("Capacity"));

        System.out.println("Patch Lobby Capacity Passed");
    }

    // Test Patch method for changing Lobby Title
    private void lobbyPatchTitleTest() throws JSONException {
        String newTitle = "Test Lobby [PATCHED]";

        Response response = RestAssured.given().
                when().
                patch("/lobby/{lobbyId}/title/{title}",
                        lobbyId, newTitle);

        assertEquals(200, response.getStatusCode());

        JSONObject returnObj = new JSONObject(response.getBody().asString());

        assertEquals(lobbyId, returnObj.getInt("id"));
        assertEquals(newTitle, returnObj.getString("Title"));

        System.out.println("Patch Lobby Title Passed");
    }

    // Test Patch method for changing Lobby Invite Only Status
    private void lobbyPatchInviteOnlyTest() throws JSONException {
        boolean newInviteOnly = true;

        Response response = RestAssured.given().
                when().
                patch("/lobby/{lobbyId}/inviteOnly/{InviteOnly}",
                        lobbyId, newInviteOnly);

        assertEquals(200, response.getStatusCode());

        JSONObject returnObj = new JSONObject(response.getBody().asString());

        assertEquals(lobbyId, returnObj.getInt("id"));
        assertEquals(newInviteOnly, returnObj.getBoolean("InviteOnly"));

        System.out.println("Patch Lobby Invite Only Passed");
    }

    // endregion PatchLobbyTests

        // region DeleteLobbyTest
    // Verify Lobby Was Deleted by PinDelete()
    private void lobbyDeleteTest() {

        Response response = RestAssured.given().
                when().
                get("/lobby/" + lobbyId);

        assertEquals(404, response.getStatusCode());

        System.out.println("Delete Lobby Passed");
    }

    // endregion DeleteLobbyTest



    // region ChatSystemTest
    @Test   // Test Chats, LobbyParticipants, and Websocket
    public void chatSystemTest() throws Exception {

        createDynamicPin();

        lobbyParticipantPostTest();
        lobbyParticipantGetCountTest();
        lobbyParticipantGetUsersTest();

        chatPostTest();
        chatGetTest();
        chatPatchNoteTest();
//        chatPatchFlagTest();
        chatDeleteTest();

        webSocketTest();

        lobbyParticipantDeleteTest();

        PinDelete();
    }
    // endregion ChatSystemTest

        // region LobbyParticipantsTest
            // region lobbyParticipantPostTest
    public void lobbyParticipantPostTest() throws JSONException {

        JSONObject inputObj = new JSONObject();
        inputObj.put("LobbyId", lobbyId);
        inputObj.put("UserId", 89);

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(inputObj.toString())
                .when()
                .post("/lobbyParticipants");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals("success", returnObj.getString("message"));
    }
    // endregion lobbyParticipantPostTest

            // region lobbyParticipantGetCountTest
    public void lobbyParticipantGetCountTest() {

        Response response = RestAssured.given()
                .when()
                .get("/lobbyParticipants/count/lobby/" + lobbyId);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();

        assertEquals(1, Integer.parseInt(returnString));
    }
    // endregion lobbyParticipantGetCountTest

            // region lobbyParticipantGetUsersTest
    public void lobbyParticipantGetUsersTest() throws JSONException {

        Response response = RestAssured.given()
                .when()
                .get("/lobbyParticipants/users/lobby/" + lobbyId);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONArray returnArray = new JSONArray(returnString);

        assertEquals(1, returnArray.length());

        JSONObject returnObj = returnArray.getJSONObject(0);

        assertTrue(returnObj.getInt("id") > 0);
        assertEquals(89, returnObj.getInt("UserId"));
        assertEquals(lobbyId, returnObj.getInt("LobbyId"));
    }
    // endregion lobbyParticipantGetUsersTest

            // region lobbyParticipantDeleteTest
    public void lobbyParticipantDeleteTest() throws JSONException {

        Response response = RestAssured.given()
                .when()
                .delete("/lobbyParticipants/users/89");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals("success", returnObj.getString("message"));

        response = RestAssured.given()
                .when()
                .get("/lobbyParticipants/count/lobby/" + lobbyId);

        assertEquals(200, response.getStatusCode());
        assertEquals(0, Integer.parseInt(response.getBody().asString()));
    }
    // endregion lobbyParticipantDeleteTest
    // endregion LobbyParticipantsTest

        // region ChatsTest

            // region ChatPostTest
    public void chatPostTest() throws JSONException {

        JSONObject inputObj = new JSONObject();
        inputObj.put("LobbyId", lobbyId);
        inputObj.put("UserId", 89);
        inputObj.put("Note", "Testing Chat Creation.");

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(inputObj.toString())
                .when()
                .post("/chats");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        chatId = returnObj.getInt("id");

        assertTrue(chatId > 0);
        assertEquals(lobbyId, returnObj.getInt("LobbyId"));
        assertEquals(89, returnObj.getInt("UserId"));
        assertEquals("Testing Chat Creation.", returnObj.getString("Note"));
        assertFalse(returnObj.getBoolean("isFlagged"));
    }
    // endregion ChatPostTest

            // region ChatGetTest
    public void chatGetTest() throws JSONException {

        JSONObject inputObj = new JSONObject();
        inputObj.put("id", chatId);

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(inputObj.toString())
                .when()
                .get("/chats/choose");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONArray returnArray = new JSONArray(returnString);

        assertEquals(1, returnArray.length());

        JSONObject returnObj = returnArray.getJSONObject(0);

        assertEquals(chatId, returnObj.getInt("id"));
        assertEquals(lobbyId, returnObj.getInt("LobbyId"));
        assertEquals(89, returnObj.getInt("UserId"));
        assertEquals("Testing Chat Creation.", returnObj.getString("Note"));
    }
    // endregion ChatGetTest

            // region chatPatchNoteTest
    public void chatPatchNoteTest() {

        String newNote = "Testing Chat Note PATCH.";

        Response response = RestAssured.given()
                .header("Content-Type", "text/plain")
                .body(newNote)
                .when()
                .patch("/chats/note/" + chatId);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();

        assertEquals(newNote, returnString);
    }
    // endregion chatPatchNoteTest

            // region chatPatchFlagTest
//    public void chatPatchFlagTest() throws JSONException {
//
//        Response response = RestAssured.given()
//                .when()
//                .patch("/chats/flag/" + chatId);
//
//        assertEquals(200, response.getStatusCode());
//
//        JSONObject inputObj = new JSONObject();
//        inputObj.put("id", chatId);
//
//        response = RestAssured.given()
//                .header("Content-Type", "application/json")
//                .body(inputObj.toString())
//                .when()
//                .get("/chats/choose");
//
//        assertEquals(200, response.getStatusCode());
//
//        String returnString = response.getBody().asString();
//        JSONArray returnArray = new JSONArray(returnString);
//        JSONObject returnObj = returnArray.getJSONObject(0);
//
//        assertFalse(returnObj.getBoolean("isFlagged"));
//    }
    // endregion chatPatchFlagTest

            // region chatDeleteTest
    public void chatDeleteTest() throws JSONException {

        Response response = RestAssured.given()
                .when()
                .delete("/chats/" + chatId);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals("success", returnObj.getString("message"));
    }
        // endregion chatDeleteTest

    // endregion ChatsTest

        // region WebsocketTest
    public void webSocketTest() throws Exception {

        BlockingQueue<String> messages = new LinkedBlockingQueue<>();
        CompletableFuture<Integer> closed = new CompletableFuture<>();

        WebSocket socket = HttpClient.newHttpClient()
                .newWebSocketBuilder()
                .buildAsync(
                        URI.create("ws://localhost:" + port
                                + "/ws/chats/" + lobbyId + "/89"),

                        new WebSocket.Listener() {

                            StringBuilder received = new StringBuilder();

                            @Override
                            public CompletionStage<?> onText(
                                    WebSocket webSocket,
                                    CharSequence data,
                                    boolean last) {

                                received.append(data);

                                if (last) {
                                    messages.add(received.toString());
                                    received.setLength(0);
                                }

                                webSocket.request(1);
                                return null;
                            }

                            @Override
                            public CompletionStage<?> onClose(
                                    WebSocket webSocket,
                                    int statusCode,
                                    String reason) {

                                closed.complete(statusCode);
                                return null;
                            }
                        }
                ).get(5, TimeUnit.SECONDS);


        // Test OnOpen

        String returnString = messages.poll(5, TimeUnit.SECONDS);

        assertNotNull(returnString);
        assertTrue(returnString.startsWith("Welcome to "));


        // Test OnMessage

        String message = "Testing WebSocket Message.";

        socket.sendText(message, true).get(5, TimeUnit.SECONDS);

        returnString = messages.poll(5, TimeUnit.SECONDS);

        assertNotNull(returnString);
        assertTrue(returnString.endsWith(": " + message));


        // Test OnClose

        socket.sendClose(1000, "").get(5, TimeUnit.SECONDS);

        assertEquals(1000, closed.get(5, TimeUnit.SECONDS).intValue());
    }
    // endregion WebsocketTest



    //region moderatorTaskSystemTest
    /**
     * Tests the creation, retrieval, assignment, unassignment, and deletion
     * of ModeratorTasks.
     * <br>Creates and flags multiple Notes and Chats to verify that:
     * <ul>
     *     <li>ModeratorTasks are created for flagged objects.</li>
     *     <li>Flagging an object multiple times does not create duplicate tasks.</li>
     *     <li>Queued tasks are retrieved in chronological order.</li>
     *     <li>Assigned tasks are excluded from the queue.</li>
     *     <li>Unassigned tasks are returned to the queue.</li>
     *     <li>Tasks are deleted when their associated objects are deleted.</li>
     * </ul>
     * @throws JSONException If an error occurs while processing JSON objects.
     */
    @Test
    public void moderatorTaskSystemTest() throws JSONException {

        findAvailableModerationFilter();
        createModerationPin();
        int[] chatIds = new int[2];
        int[] taskIds = new int[4];

        try {

            lobbyParticipantPostTest();

            // Create Objects to be Moderated
            int replyNoteId = createModerationNote(moderationRootNoteId, "Moderation Task Reply");

            chatIds[0] = createModerationChat("Moderation Task Chat 1");
            chatIds[1] = createModerationChat("Moderation Task Chat 2");

            // Flag Objects
            flagNoteTest(moderationRootNoteId);
            flagChatTest(chatIds[0]);
            flagNoteTest(replyNoteId);
            flagChatTest(chatIds[1]);

            // Verify ModeratorTasks were Created
            taskIds[0] = moderatorTaskCreationTest("NOTE", moderationRootNoteId);
            taskIds[1] = moderatorTaskCreationTest("CHAT", chatIds[0]);
            taskIds[2] = moderatorTaskCreationTest("NOTE", replyNoteId);
            taskIds[3] = moderatorTaskCreationTest("CHAT", chatIds[1]);

            // Test Duplicate Flags
            flagNoteTest(moderationRootNoteId);
            flagChatTest(chatIds[0]);

            assertEquals(taskIds[0], moderatorTaskCreationTest("NOTE", moderationRootNoteId));
            assertEquals(taskIds[1], moderatorTaskCreationTest("CHAT", chatIds[0]));

            // Get and Assign the Oldest Task
            int firstTaskId = moderatorTaskGetNextTest(taskIds);
            moderatorTaskAssignTest(firstTaskId);

            // Get and Assign Remaining Tasks
            for (int i = 1; i < taskIds.length; i++) {

                int nextTaskId = moderatorTaskGetNextTest(taskIds);
                moderatorTaskAssignTest(nextTaskId);
            }

            // No Queued Tasks Should Remain
            moderatorTaskEmptyQueueTest();

            // Unassign First Task
            moderatorTaskUnassignTest(firstTaskId);
            assertEquals(firstTaskId,moderatorTaskGetNextTest(taskIds));

        } finally { // Cleanup
            cleanupModerationTest(chatIds);
        }

        // Verify Associated Tasks Were Deleted
        moderatorTaskDeletedTest(taskIds);
        System.out.println("ModeratorTask SystemTest Passed");
    }
        //endregion moderatorTaskSystemTest

        //region moderatorTaskCreationTest
    public int moderatorTaskCreationTest(String objectType, int objectId)
            throws JSONException {

        JSONArray returnArray = getAllModeratorTasks();

        int taskId = 0;
        int count = 0;

        for (int i = 0; i < returnArray.length(); i++) {

            JSONObject returnObj = returnArray.getJSONObject(i);

            if (returnObj.getString("ObjectType").equals(objectType)
                    && returnObj.getInt("ObjectId") == objectId) {

                assertEquals(moderationFilterId, returnObj.getInt("FilterId"));
                assertEquals("QUEUED", returnObj.getString("Status"));
                assertFalse(returnObj.isNull("TimeStamp"));

                taskId = returnObj.getInt("id");
                count++;
            }
        }

        assertEquals(1, count);
        assertTrue(taskId > 0);

        return taskId;
    }
        //endregion moderatorTaskCreationTest

        //region moderatorTaskGetTest
    public JSONObject moderatorTaskGetTest(int taskId)
            throws JSONException {

        Response response = RestAssured.given()
                .when()
                .get("/moderatorTasks/taskId/" + taskId);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals(taskId, returnObj.getInt("id"));

        return returnObj;
    }
        //endregion moderatorTaskGetTest

        //region moderatorTaskGetNextTest
    public int moderatorTaskGetNextTest(int[] taskIds)
            throws JSONException {

        Response response = RestAssured.given()
                .when()
                .get("/moderatorTasks/nextTask/" + moderationFilterId);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        int nextTaskId = returnObj.getInt("id");

        assertEquals(moderationFilterId, returnObj.getInt("FilterId"));
        assertEquals("QUEUED", returnObj.getString("Status"));

        LocalDateTime nextTime = LocalDateTime.parse(returnObj.getString("TimeStamp"));

        boolean taskFound = false;

        for (int i = 0; i < taskIds.length; i++) {

            JSONObject taskObj = moderatorTaskGetTest(taskIds[i]);
            if (taskIds[i] == nextTaskId) { taskFound = true; }

            if (taskObj.getString("Status").equals("QUEUED")) {

                LocalDateTime taskTime = LocalDateTime.parse(taskObj.getString("TimeStamp"));

                // No queued task should be older than the next task
                assertFalse(taskTime.isBefore(nextTime));
            }
        }

        assertTrue(taskFound);

        System.out.println("Get Next ModeratorTask Passed");
        return nextTaskId;
    }
        //endregion moderatorTaskGetNextTest

        //region moderatorTaskAssignTest
    public void moderatorTaskAssignTest(int taskId)
            throws JSONException {

        Response response = RestAssured.given()
                .when()
                .patch("/moderatorTasks/assign/taskId/" + taskId);

        assertEquals(200, response.getStatusCode());

        JSONObject returnObj = moderatorTaskGetTest(taskId);

        assertEquals("ASSIGNED", returnObj.getString("Status"));

        System.out.println("Assign ModeratorTask Passed");
    }
        //endregion moderatorTaskAssignTest

        //region moderatorTaskUnassignTest
    public void moderatorTaskUnassignTest(int taskId)
            throws JSONException {

        Response response = RestAssured.given()
                .when()
                .patch("/moderatorTasks/unassign/taskId/" + taskId);

        assertEquals(200, response.getStatusCode());

        JSONObject returnObj = moderatorTaskGetTest(taskId);

        assertEquals("QUEUED", returnObj.getString("Status"));

        System.out.println("Unassign ModeratorTask Passed");
    }
        //endregion moderatorTaskUnassignTest

        //region moderatorTaskEmptyQueueTest
    public void moderatorTaskEmptyQueueTest() {

        Response response = RestAssured.given()
                .when()
                .get("/moderatorTasks/nextTask/" + moderationFilterId);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();

        assertTrue(returnString.isBlank());

        System.out.println("Empty ModeratorTask Queue Passed");
    }
        //endregion moderatorTaskEmptyQueueTest

        //region moderatorTaskDeletedTest
    public void moderatorTaskDeletedTest(int[] taskIds) throws JSONException {

        JSONArray returnArray = getAllModeratorTasks();

        for (int i = 0; i < returnArray.length(); i++) {

            JSONObject returnObj = returnArray.getJSONObject(i);

            for (int j = 0; j < taskIds.length; j++) {
                assertNotEquals(taskIds[j], returnObj.getInt("id"));
            }
        }

        System.out.println("ModeratorTask Deletion Passed");
    }
        //endregion moderatorTaskDeletedTest



    //region moderatorActionSystemTest
    /**
     * Tests the ability of a Moderator to retrieve and modify flagged
     * Notes and Chats.
     * <br>Creates multiple objects and verifies that:
     * <ul>
     *     <li>A Moderator can retrieve individual Notes and Chats.</li>
     *     <li>A Moderator can retrieve the associated Note tree.</li>
     *     <li>A Moderator can retrieve all Chats within the associated Lobby.</li>
     *     <li>A Moderator can modify the contents of Notes and Chats.</li>
     *     <li>Modifications are successfully saved to the database.</li>
     *     <li>Associated ModeratorTasks are removed during cleanup.</li>
     *     <li>A Moderator can delete flagged Notes and Chats.</li>
     * </ul>
     * @throws JSONException If an error occurs while processing JSON objects.
     */
    @Test
    public void moderatorActionSystemTest() throws JSONException {

        // Verify Moderator access before creating test objects
        getAllModeratorTasks();

        moderationFilterId = 1;

        createModerationPin();

        int[] chatIds = new int[2];
        int[] taskIds = new int[2];

        try {

            lobbyParticipantPostTest();

            // Create Objects to be Moderated
            int replyNoteId = createModerationNote(moderationRootNoteId, "Moderator Action Reply");

            // Chat Testing Check:

            System.out.println("Expected Parent ID: " + moderationRootNoteId);
            System.out.println("Actual Parent ID: "
                    + noteRepository.findById(replyNoteId).getParentId());

            // End Chat Testing Check

            chatIds[0] = createModerationChat("Moderator Action Chat 1");
            chatIds[1] = createModerationChat("Moderator Action Chat 2");

            // Flag Objects
            flagNoteTest(replyNoteId);
            flagChatTest(chatIds[0]);

            taskIds[0] = moderatorTaskCreationTest("NOTE", replyNoteId);
            taskIds[1] = moderatorTaskCreationTest("CHAT", chatIds[0]);

            // Test GET Methods
            moderatorActionGetNoteTest(replyNoteId, "Moderator Action Reply");
            moderatorActionGetNoteTreeTest(replyNoteId);
            moderatorActionGetChatTest(chatIds[0], "Moderator Action Chat 1");
            moderatorActionGetChatsTest(chatIds[0], chatIds[1]);

            // Test PATCH Methods
            moderatorActionPatchNoteTest(replyNoteId);
            moderatorActionPatchChatTest(chatIds[0]);

            // Test DELETE Methods
            moderatorActionDeleteNoteTest(replyNoteId);
            moderatorActionDeleteChatTest(chatIds[0]);

        } finally { // Cleanup
            cleanupModerationTest(chatIds);
        }

        moderatorTaskDeletedTest(taskIds);

        System.out.println("ModeratorAction SystemTest Passed");
    }
        //endregion moderatorActionSystemTest

        //region moderatorActionGetNoteTest
    public void moderatorActionGetNoteTest(int noteId, String expectedNote) throws JSONException {

        Response response = RestAssured.given()
                .queryParam("modId", moderationModId)
                .when()
                .get("/moderators/notes/" + noteId + "/modCheck");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals(noteId, returnObj.getInt("id"));
        assertEquals(expectedNote, returnObj.getString("note"));

        System.out.println("Moderator Get Note Passed");
    }
        //endregion moderatorActionGetNoteTest

        //region moderatorActionGetNoteTreeTest
    public void moderatorActionGetNoteTreeTest(int replyNoteId) throws JSONException {

        Response response = RestAssured.given()
                .queryParam("modId", moderationModId)
                .when()
                .get("/moderators/noteTree/top/" + replyNoteId + "/modCheck");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONArray returnArray = new JSONArray(returnString);

        System.out.println(returnArray.toString(4));    // MR CHAT

        assertTrue(returnArray.length() > 0);

        JSONObject returnObj = returnArray.getJSONObject(returnArray.length() - 1);

        assertEquals(replyNoteId, returnObj.getInt("id"));

        assertEquals(2, returnArray.length());
        assertEquals(moderationRootNoteId, returnArray.getJSONObject(0).getInt("id"));

        System.out.println("Moderator Get Note Tree Passed");
    }
        //endregion moderatorActionGetNoteTreeTest

        //region moderatorActionGetChatTest
    public void moderatorActionGetChatTest(int chatId, String expectedNote) throws JSONException {

        Response response = RestAssured.given()
                .queryParam("modId", moderationModId)
                .when()
                .get("/moderators/chats/" + chatId + "/modCheck");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals(chatId, returnObj.getInt("id"));
        assertEquals(expectedNote, returnObj.getString("Note"));
        assertEquals(lobbyId, returnObj.getInt("LobbyId"));

        System.out.println("Moderator Get Chat Passed");
    }
        //endregion moderatorActionGetChatTest

        //region moderatorActionGetChatsTest
    public void moderatorActionGetChatsTest(int chatId, int secondChatId) throws JSONException {

        Response response = RestAssured.given()
                .queryParam("modId", moderationModId)
                .when()
                .get("/moderators/chats/all/" + chatId + "/modCheck");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONArray returnArray = new JSONArray(returnString);

        assertEquals(2, returnArray.length());

        boolean firstFound = false;
        boolean secondFound = false;

        for (int i = 0; i < returnArray.length(); i++) {

            JSONObject returnObj = returnArray.getJSONObject(i);

            assertEquals(lobbyId, returnObj.getInt("LobbyId"));

            if (returnObj.getInt("id") == chatId) { firstFound = true; }
            if (returnObj.getInt("id") == secondChatId) { secondFound = true; }
        }

        assertTrue(firstFound);
        assertTrue(secondFound);

        System.out.println("Moderator Get All Chats Passed");
    }
        //endregion moderatorActionGetChatsTest

        //region moderatorActionPatchNoteTest
    public void moderatorActionPatchNoteTest(int noteId) throws JSONException {

        String newNote = "Note Edited by Moderator";

        Response response = RestAssured.given()
                .header("Content-Type", "text/plain")
                .queryParam("modId", moderationModId)
                .body(newNote)
                .when()
                .patch("/moderators/notes/" + noteId + "/modCheck");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals(noteId, returnObj.getInt("id"));
        assertEquals(newNote, returnObj.getString("note"));

        // Verify the change was saved
        moderatorActionGetNoteTest(noteId, newNote);

        System.out.println("Moderator Patch Note Passed");
    }
        //endregion moderatorActionPatchNoteTest

        //region moderatorActionPatchChatTest
    public void moderatorActionPatchChatTest(int chatId) throws JSONException {

        String newNote = "Chat Edited by Moderator";

        Response response = RestAssured.given()
                .header("Content-Type", "text/plain")
                .queryParam("modId", moderationModId)
                .body(newNote)
                .when()
                .patch("/moderators/chats/" + chatId + "/modCheck");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals(chatId, returnObj.getInt("id"));
        assertEquals(newNote, returnObj.getString("Note"));

        // Verify the change was saved
        moderatorActionGetChatTest(chatId, newNote);

        System.out.println("Moderator Patch Chat Passed");
    }
        //endregion moderatorActionPatchChatTest

        //region moderatorActionDeleteNoteTest
    public void moderatorActionDeleteNoteTest(int noteId) {

        Response response = RestAssured.given()
                .queryParam("modId", moderationModId)
                .when()
                .delete("/moderators/notes/" + noteId + "/modCheck");

        System.out.println(response.getBody().asString());  // MR CHAT

        assertEquals(200, response.getStatusCode());

        response = RestAssured.given()
                .queryParam("modId", moderationModId)
                .when()
                .get("/moderators/notes/" + noteId + "/modCheck");

        assertEquals(404, response.getStatusCode());

        System.out.println("Moderator Delete Note Passed");
    }
        //endregion moderatorActionDeleteNoteTest

        //region moderatorActionDeleteChatTest
    public void moderatorActionDeleteChatTest(int chatId) {

        Response response = RestAssured.given()
                .queryParam("modId", moderationModId)
                .when()
                .delete("/moderators/chats/" + chatId + "/modCheck");

        assertEquals(200, response.getStatusCode());

        response = RestAssured.given()
                .queryParam("modId", moderationModId)
                .when()
                .get("/moderators/chats/" + chatId + "/modCheck");

        assertEquals(404, response.getStatusCode());

        System.out.println("Moderator Delete Chat Passed");
    }
        //endregion moderatorActionDeleteChatTest



    //region moderatorSystemTest
    /**
     * Tests the creation, retrieval, modification, and deletion
     * of Moderators.
     * <br>Additionally tests the assignment and resolution of
     * ModeratorTasks through the ModeratorController.
     * <ul>
     *     <li>Creating a Moderator and updating User privileges.</li>
     *     <li>Retrieving Moderators by Moderator ID and User ID.</li>
     *     <li>Retrieving all Moderators.</li>
     *     <li>Changing a Moderator's assigned Filter.</li>
     *     <li>Assigning the oldest available ModeratorTask.</li>
     *     <li>Preventing multiple Tasks from being assigned to a Moderator.</li>
     *     <li>Resolving and deleting assigned Tasks.</li>
     *     <li>Returning assigned Tasks to the queue upon Moderator deletion.</li>
     *     <li>Restoring User privileges upon Moderator deletion.</li>
     * </ul>
     * @throws JSONException If an error occurs while processing JSON objects.
     */
    @Test
    public void moderatorSystemTest() throws JSONException {

        testModId = 0;

        // Verify User is not already a Moderator
        moderatorIsModTest(testModUserId, false);
        moderatorUserTypeTest(testModUserId, "U");


        // Find a Filter without queued Tasks
        findAvailableModerationFilter();

        // Create DynamicPin for generating Tasks
        createModerationPin();

        int[] taskIds = new int[2];

        try {

            // ModeratorCreation
            // Create Moderator with a different Filter initially
            int initialFilterId = 1;

            if (moderationFilterId == 1) { initialFilterId = 2; }

            moderatorPostTest(initialFilterId);

            moderatorGetByIdTest();
            moderatorGetByUserIdTest();
            moderatorGetAllTest();


            // ModeratorPatchFilter
            moderatorPatchFilterTest(moderationFilterId);
            moderatorPatchFilterTest(moderationFilterId);   // Patch to same Filter


            // ModeratorEmptyQueue
            moderatorAssignTaskTest(0); // No Tasks have been created yet
            moderatorResolveEmptyTaskTest();         // Attempt to resolve a nonexistent Task


            // CreateModeratorTasks
            int replyNoteId = createModerationNote(moderationRootNoteId,"Moderator SystemTest Reply");

            // Flag both Notes
            flagNoteTest(moderationRootNoteId);
            flagNoteTest(replyNoteId);

            // Retrieve their ModeratorTask IDs
            taskIds[0] = moderatorTaskCreationTest("NOTE", moderationRootNoteId);
            taskIds[1] = moderatorTaskCreationTest("NOTE", replyNoteId);

            assertNotEquals(taskIds[0], taskIds[1]);


            // ModeratorAssignTask
            // Determine the oldest Task
            int firstTaskId = moderatorTaskGetNextTest(taskIds);
            moderatorAssignTaskTest(firstTaskId);           // Assign oldest Task to Moderator
            moderatorAssignDuplicateTaskTest(firstTaskId);  // Attempt to assign another Task


            // ModeratorResolveTask
            // Resolve first Task
            moderatorResolveTaskTest(firstTaskId);

            // Determine ID of remaining Task
            int secondTaskId;

            if (firstTaskId == taskIds[0]) {
                secondTaskId = taskIds[1];
            } else {
                secondTaskId = taskIds[0];
            }

            moderatorAssignTaskTest(secondTaskId);  // Assign remaining Task


            // ModeratorDeletion
            // Delete Moderator while still assigned to a Task
            moderatorDeleteTest();

            // Verify assigned Task was returned to the Queue
            JSONObject returnObj = moderatorTaskGetTest(secondTaskId);

            assertEquals("QUEUED", returnObj.getString("Status"));

            // Verify the requeued Task is available again
            int[] remainingTaskIds = {secondTaskId};

            assertEquals(secondTaskId, moderatorTaskGetNextTest(remainingTaskIds));

        } finally {

            // Remove Moderator if test failed before deletion
            if (testModId > 0) {
                moderatorDeleteTest();
            }

            // Delete Pin, Notes, Lobby, and associated Tasks
            PinDelete();
        }

        // Verify remaining ModeratorTasks were deleted
        moderatorTaskDeletedTest(taskIds);

        System.out.println("Moderator SystemTest Passed");
    }
    //endregion moderatorSystemTest

        //region moderatorPostTest
    public void moderatorPostTest(int filterId) throws JSONException {

        JSONObject inputObj = new JSONObject();
        inputObj.put("UserId", testModUserId);
        inputObj.put("ModFilterId", filterId);

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .queryParam("modId", moderationModId)
                .body(inputObj.toString())
                .when()
                .post("/moderators/modCheck");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        testModId = returnObj.getInt("id");

        assertTrue(testModId > 0);
        assertEquals(filterId, returnObj.getInt("ModFilterId"));
        assertTrue(returnObj.isNull("task"));

        JSONObject userObj = returnObj.getJSONObject("user");

        assertEquals(testModUserId, userObj.getInt("id"));
        assertEquals("M", userObj.getString("userType"));

        moderatorIsModTest(testModUserId, true);
        moderatorUserTypeTest(testModUserId, "M");

        System.out.println("Post Moderator Passed");
    }
        //endregion moderatorPostTest

        //region moderatorUserTypeTest
    public void moderatorUserTypeTest(int userId, String expectedType) throws JSONException {

        Response response = RestAssured.given()
                .when()
                .get("/users/" + userId);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals(userId, returnObj.getInt("id"));
        assertEquals(expectedType, returnObj.getString("userType"));

        System.out.println("Moderator UserType Passed");
    }
        //endregion moderatorUserTypeTest

        //region moderatorGetByIdTest
    public JSONObject moderatorGetByIdTest() throws JSONException {

        Response response = RestAssured.given()
                .queryParam("modId", moderationModId)
                .when()
                .get("/moderators/modId/" + testModId + "/modCheck");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals(testModId, returnObj.getInt("id"));

        JSONObject userObj = returnObj.getJSONObject("user");

        assertEquals(testModUserId, userObj.getInt("id"));
        assertEquals("M", userObj.getString("userType"));

        System.out.println("Get Moderator By ID Passed");
        return returnObj;
    }
        //endregion moderatorGetByIdTest

        //region moderatorGetByUserIdTest
    public void moderatorGetByUserIdTest() throws JSONException {

        Response response = RestAssured.given()
                .queryParam("modId", moderationModId)
                .when()
                .get("/moderators/userId/" + testModUserId + "/modCheck");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals(testModId, returnObj.getInt("id"));

        JSONObject userObj = returnObj.getJSONObject("user");

        assertEquals(testModUserId, userObj.getInt("id"));
        assertEquals("M", userObj.getString("userType"));

        System.out.println("Get Moderator By User ID Passed");
    }
        //endregion moderatorGetByUserIdTest

        //region moderatorGetAllTest
    public void moderatorGetAllTest() throws JSONException {

        Response response = RestAssured.given()
                .queryParam("modId", moderationModId)
                .when()
                .get("/moderators/modCheck");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONArray returnArray = new JSONArray(returnString);

        boolean found = false;

        for (int i = 0; i < returnArray.length(); i++) {

            JSONObject returnObj = returnArray.getJSONObject(i);

            if (returnObj.getInt("id") == testModId) {

                JSONObject userObj = returnObj.getJSONObject("user");

                assertEquals(testModUserId, userObj.getInt("id"));
                assertEquals("M", userObj.getString("userType"));

                found = true;
            }
        }

        assertTrue(found);

        System.out.println("Get All Moderators Passed");
    }
        //endregion moderatorGetAllTest

        //region moderatorPatchFilterTest
    public void moderatorPatchFilterTest(int newFilterId) throws JSONException {

        JSONObject inputObj = new JSONObject();
        inputObj.put("id", testModId);
        inputObj.put("ModFilterId", newFilterId);

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .queryParam("modId", moderationModId)
                .body(inputObj.toString())
                .when()
                .patch("/moderators/patch/modFilter/modCheck");

        assertEquals(200, response.getStatusCode());

        JSONObject returnObj = moderatorGetByIdTest();

        assertEquals(newFilterId, returnObj.getInt("ModFilterId"));

        System.out.println("Patch Moderator Filter Passed");
    }
        //endregion moderatorPatchFilterTest

        //region moderatorAssignTaskTest
    public void moderatorAssignTaskTest(int expectedTaskId) throws JSONException {

        Response response = RestAssured.given()
                .when()
                .patch("/moderators/assignTask/mod/" + testModId);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals(testModId, returnObj.getInt("id"));

        if (expectedTaskId == 0) {

            assertTrue(returnObj.isNull("task"));

        } else {

            JSONObject taskObj = returnObj.getJSONObject("task");

            assertEquals(expectedTaskId, taskObj.getInt("id"));
            assertEquals(moderationFilterId, taskObj.getInt("FilterId"));
            assertEquals("ASSIGNED", taskObj.getString("Status"));

            // Verify ModeratorTask was updated in the database
            JSONObject savedTaskObj = moderatorTaskGetTest(expectedTaskId);

            assertEquals("ASSIGNED", savedTaskObj.getString("Status"));
        }

        // Verify the Moderator's assigned Task was saved
        JSONObject savedModObj = moderatorGetByIdTest();

        if (expectedTaskId == 0) {
            assertTrue(savedModObj.isNull("task"));
        } else {
            assertEquals(expectedTaskId, savedModObj.getJSONObject("task").getInt("id"));
        }

        System.out.println("Moderator Assign Task Passed");
    }
        //endregion moderatorAssignTaskTest

        //region moderatorAssignDuplicateTaskTest
    public void moderatorAssignDuplicateTaskTest(int expectedTaskId) throws JSONException {

        Response response = RestAssured.given()
                .when()
                .patch("/moderators/assignTask/mod/" + testModId);

        assertEquals(409, response.getStatusCode());

        // Verify the Moderator retained their original Task
        JSONObject returnObj = moderatorGetByIdTest();
        JSONObject taskObj = returnObj.getJSONObject("task");

        assertEquals(expectedTaskId, taskObj.getInt("id"));
        assertEquals("ASSIGNED", taskObj.getString("Status"));

        System.out.println("Moderator Duplicate Assignment Passed");
    }
        //endregion moderatorAssignDuplicateTaskTest

        //region moderatorResolveTaskTest
    public void moderatorResolveTaskTest(int taskId) throws JSONException {

        Response response = RestAssured.given()
                .when()
                .delete("/moderators/resolveTask/mod/" + testModId);

        assertEquals(200, response.getStatusCode());

        // Verify Moderator no longer has a Task
        JSONObject returnObj = moderatorGetByIdTest();

        assertTrue(returnObj.isNull("task"));

        // Verify Task was deleted from the ModeratorTask table
        int[] taskIds = {taskId};

        moderatorTaskDeletedTest(taskIds);

        System.out.println("Moderator Resolve Task Passed");
    }
        //endregion moderatorResolveTaskTest

        //region moderatorResolveEmptyTaskTest
    public void moderatorResolveEmptyTaskTest() {

        Response response = RestAssured.given()
                .when()
                .delete("/moderators/resolveTask/mod/" + testModId);

        assertEquals(404, response.getStatusCode());

        System.out.println("Moderator Resolve Empty Task Passed");
    }
        //endregion moderatorResolveEmptyTaskTest

        //region moderatorDeleteTest
    public void moderatorDeleteTest() throws JSONException {

        int deletedModId = testModId;

        Response response = RestAssured.given()
                .queryParam("modId", moderationModId)
                .when()
                .delete("/moderators/mod/" + deletedModId + "/modCheck");

        assertEquals(200, response.getStatusCode());

        testModId = 0;

        moderatorIsModTest(testModUserId, false);   // Verify User is no longer a Moderator
        moderatorUserTypeTest(testModUserId, "U");  // Verify UserType was restored

        // Verify Moderator no longer exists by Moderator ID
        response = RestAssured.given()
                .queryParam("modId", moderationModId)
                .when()
                .get("/moderators/modId/" + deletedModId + "/modCheck");

        assertEquals(403, response.getStatusCode());

        // Verify Moderator no longer exists by User ID
        response = RestAssured.given()
                .queryParam("modId", moderationModId)
                .when()
                .get("/moderators/userId/" + testModUserId + "/modCheck");

        assertEquals(404, response.getStatusCode());

        // Verify deleted Moderator no longer has privileges
        response = RestAssured.given()
                .queryParam("modId", deletedModId)
                .when()
                .get("/moderators/modCheck");

        assertEquals(403, response.getStatusCode());

        System.out.println("Delete Moderator Passed");
    }
        //endregion moderatorDeleteTest



    //region userSystemTest
    /**
     * Tests the functionality of LoginController, SignUpController,
     * and UserController.
     * <ul>
     *     <li>Creating Users and preventing duplicate account information.</li>
     *     <li>Successful and unsuccessful User login attempts.</li>
     *     <li>Retrieving Users by ID, email, and as a complete list.</li>
     *     <li>Updating User information and login credentials.</li>
     *     <li>Preventing unauthorized changes to User privileges.</li>
     *     <li>Updating and deleting Users as a Moderator.</li>
     *     <li>Preventing banned and deleted Users from logging in.</li>
     *     <li>Soft deletion and hard deletion of Users.</li>
     * </ul>
     * @throws JSONException If an error occurs while processing JSON objects.
     */
    @Test
    public void userSystemTest() throws JSONException {

        int userTestId = 0;
        int secondUserTestId = 0;
        int bannedUserTestId = 0;

        String uniqueId = String.valueOf(System.currentTimeMillis());

        String name = "SystemTestUser_" + uniqueId;
        String password = "TestPassword";
        String email = "SystemTest_" + uniqueId + "@example.com";

        String secondName = "SecondTestUser_" + uniqueId;
        String secondEmail = "SecondTest_" + uniqueId + "@example.com";

        String bannedName = "BannedTestUser_" + uniqueId;
        String bannedEmail = "BannedTest_" + uniqueId + "@example.com";


        // Verify Privileged User
        JSONObject modObj = userGetByIdTest(privilegedUserId);

        assertTrue(modObj.getString("userType").equals("M")
                || modObj.getString("userType").equals("A"));

        try {

            //region Signup
            userTestId = userSignupTest(name, password, email);
            secondUserTestId = userSignupTest(secondName, password, secondEmail);
            bannedUserTestId = userSignupTest(bannedName, password, bannedEmail);

            userSignupDuplicateTest(name, "Duplicate_" + email, "UserNameTaken");
            userSignupDuplicateTest("Duplicate_" + name, email, "EmailTaken");


            // Login
            userLoginTest(userTestId, name, password);
            userLoginFailureTest(name, "IncorrectPassword");
            userLoginFailureTest("Nonexistent_" + name, password);


            // GetUsers
            userGetByIdTest(userTestId);
            userGetByEmailTest(email);

            int[] userIds = {
                    userTestId,
                    secondUserTestId,
                    bannedUserTestId
            };

            userGetAllTest(userIds);


            // UpdateUser
            String newName = "Updated_" + name;
            String newPassword = "UpdatedPassword";
            String newEmail = "Updated_" + email;

            userUpdateTest(userTestId, newName, newPassword, newEmail);

            // Verify old credentials no longer work
            userLoginFailureTest(name, password);
            userLoginFailureTest(newName, password);

            // Duplicate Username
            userUpdateDuplicateTest(userTestId, secondName, newPassword, newEmail);

            // Duplicate Email
            userUpdateDuplicateTest(userTestId, newName, newPassword, secondEmail);

            // Verify failed updates did not modify User
            JSONObject returnObj = userGetByIdTest(userTestId);

            assertEquals(newName, returnObj.getString("name"));
            assertEquals(newEmail, returnObj.getString("email"));

            userLoginTest(userTestId, newName, newPassword);

            // ModeratorPermissions
            userModeratorUpdateDeniedTest(userTestId, secondUserTestId);
            userModeratorDeleteDeniedTest(userTestId, secondUserTestId);


            // ModeratorUpdateUser
            String secondNewName = "ModeratorUpdated_" + secondName;
            userModeratorUpdateTest(secondUserTestId, secondNewName, "U");
            userLoginTest(secondUserTestId, secondNewName, password);


            // BanUser
            userModeratorUpdateTest(bannedUserTestId, bannedName, "B");
            userGetForbiddenTest(bannedUserTestId);
            userLoginFailureTest(bannedName, password);


            // DeleteUser
            userDeleteTest(userTestId, newEmail);
            userLoginFailureTest(newName, newPassword);

            // Hard delete second User
            userModeratorDeleteTest(secondUserTestId, secondEmail);

        } finally {

            cleanupUserTest(userTestId);
            cleanupUserTest(secondUserTestId);
            cleanupUserTest(bannedUserTestId);
        }

        System.out.println("User SystemTest Passed");
    }
    //endregion userSystemTest

        //region userSignupTest
    public int userSignupTest(String name, String password, String email) throws JSONException {

        JSONObject inputObj = createUserJSON(name, password, email);

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(inputObj.toString())
                .when()
                .post("/users/signup");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals("success", returnObj.getString("message"));

        returnObj = userGetByEmailTest(email);

        assertEquals(name, returnObj.getString("name"));
        assertEquals(email, returnObj.getString("email"));
        assertEquals("U", returnObj.getString("userType"));

        System.out.println("User Signup Passed");
        return returnObj.getInt("id");
    }
        //endregion userSignupTest

        //region userSignupDuplicateTest
    public void userSignupDuplicateTest(String name, String email, String expectedReason) throws JSONException {

        JSONObject inputObj = createUserJSON( name, "TestPassword", email);

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(inputObj.toString())
                .when()
                .post("/users/signup");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals("failure", returnObj.getString("message"));
        assertEquals(expectedReason, returnObj.getString("reason"));

        System.out.println("Duplicate User Signup Passed: " + expectedReason);
    }
        //endregion userSignupDuplicateTest

        //region userLoginTest
    public void userLoginTest(int userId, String name, String password) throws JSONException {

        JSONObject inputObj = new JSONObject();

        inputObj.put("name", name);
        inputObj.put("password", password);

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(inputObj.toString())
                .when()
                .get("/user/login");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals(userId, returnObj.getInt("id"));
        assertEquals(name, returnObj.getString("name"));
        assertEquals("U", returnObj.getString("userType"));

        System.out.println("User Login Passed");
    }
        //endregion userLoginTest

        //region userLoginFailureTest
    public void userLoginFailureTest(String name, String password) throws JSONException {

        JSONObject inputObj = new JSONObject();

        inputObj.put("name", name);
        inputObj.put("password", password);

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(inputObj.toString())
                .when()
                .get("/user/login");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();

        assertTrue(returnString.isBlank());

        System.out.println("Failed User Login Passed");
    }
        //endregion userLoginFailureTest

        //region userGetAllTest
    public void userGetAllTest(int[] userIds) throws JSONException {

        Response response = RestAssured.given()
                .when()
                .get("/users");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONArray returnArray = new JSONArray(returnString);

        for (int i = 0; i < userIds.length; i++) {

            boolean found = false;

            for (int j = 0; j < returnArray.length(); j++) {

                JSONObject returnObj = returnArray.getJSONObject(j);

                if (returnObj.getInt("id") == userIds[i]) {
                    found = true;
                    break;
                }
            }

            assertTrue(found);
        }

        System.out.println("Get All Users Passed");
    }
        //endregion userGetAllTest

        //region userGetForbiddenTest
    public void userGetForbiddenTest(int userId) {

        Response response = RestAssured.given()
                .when()
                .get("/users/" + userId);

        assertEquals(403, response.getStatusCode());

        System.out.println("Get Forbidden User Passed");
    }
        //endregion userGetForbiddenTest

        //region userUpdateTest
    public void userUpdateTest(int userId, String name, String password, String email) throws JSONException {

        JSONObject inputObj = createUserJSON(name, password, email);

        // Attempt to change User privileges
        inputObj.put("userType", "A");

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(inputObj.toString())
                .when()
                .put("/users/" + userId);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals(userId, returnObj.getInt("id"));
        assertEquals(name, returnObj.getString("name"));
        assertEquals(email, returnObj.getString("email"));
        assertEquals("U", returnObj.getString("userType"));

        // Verify changes were saved
        returnObj = userGetByIdTest(userId);

        assertEquals(name, returnObj.getString("name"));
        assertEquals(email, returnObj.getString("email"));
        assertEquals("U", returnObj.getString("userType"));

        userLoginTest(userId, name, password);

        System.out.println("Update User Passed");
    }
        //endregion userUpdateTest

        //region userUpdateDuplicateTest
    public void userUpdateDuplicateTest(int userId, String name, String password, String email) throws JSONException {

        JSONObject inputObj = createUserJSON(name, password, email);

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(inputObj.toString())
                .when()
                .put("/users/" + userId);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();

        assertTrue(returnString.isBlank());

        System.out.println("Update User Duplicate Information Passed");
    }
        //endregion userUpdateDuplicateTest

        //region userModeratorUpdateTest
    public void userModeratorUpdateTest(int userId, String newName, String newUserType) throws JSONException {

        JSONObject originalUser = userGetByIdTest(userId);
        JSONObject inputObj = new JSONObject();

        inputObj.put("name", newName);
        inputObj.put("userType", newUserType);

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(inputObj.toString())
                .when()
                .put("/mods/" + privilegedUserId + "/users/" + userId);

        if (newUserType.equals("B") || newUserType.equals("D")) {

            assertEquals(403, response.getStatusCode());

        } else {

            assertEquals(200, response.getStatusCode());

            String returnString = response.getBody().asString();
            JSONObject returnObj = new JSONObject(returnString);

            assertEquals(userId, returnObj.getInt("id"));
            assertEquals(newName, returnObj.getString("name"));
            assertEquals(newUserType, returnObj.getString("userType"));
        }

        // Verify changes were saved
        JSONObject returnObj = userGetByEmailTest(originalUser.getString("email"));

        assertEquals(userId, returnObj.getInt("id"));
        assertEquals(newName, returnObj.getString("name"));
        assertEquals(newUserType, returnObj.getString("userType"));

        assertEquals(originalUser.getString("email"), returnObj.getString("email"));

        System.out.println("Moderator Update User Passed");
    }
        //endregion userModeratorUpdateTest

        //region userModeratorUpdateDeniedTest
    public void userModeratorUpdateDeniedTest(int modId, int userId) throws JSONException {

        JSONObject originalUser = userGetByIdTest(userId);

        JSONObject inputObj = new JSONObject();
        inputObj.put("name", "Unauthorized Name Change");
        inputObj.put("userType", "A");

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(inputObj.toString())
                .when()
                .put("/mods/" + modId + "/users/" + userId);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        assertTrue(returnString.isBlank());

        JSONObject returnObj = userGetByIdTest(userId);

        assertEquals(originalUser.getString("name"), returnObj.getString("name"));
        assertEquals(originalUser.getString("userType"), returnObj.getString("userType"));

        System.out.println("Moderator Update Access Denied Passed");
    }
        //endregion userModeratorUpdateDeniedTest

        //region userDeleteTest
    public void userDeleteTest(int userId, String email) throws JSONException {

        Response response = RestAssured.given()
                .when()
                .delete("/users/" + userId);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals("success", returnObj.getString("message"));

        // Verify soft deletion
        returnObj = userGetByEmailTest(email);

        assertEquals(userId, returnObj.getInt("id"));
        assertEquals("[deleted]", returnObj.getString("name"));
        assertEquals("D", returnObj.getString("userType"));
        assertTrue(returnObj.isNull("password"));

        userGetForbiddenTest(userId);

        System.out.println("Delete User Passed");
    }
        //endregion userDeleteTest

        //region userModeratorDeleteTest
    public void userModeratorDeleteTest(int userId, String email) throws JSONException {

        Response response = RestAssured.given()
                .when()
                .delete("/mods/" + privilegedUserId + "/users/" + userId);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals("success", returnObj.getString("message"));

        // Verify User no longer exists by ID

        response = RestAssured.given()
                .when()
                .get("/users/" + userId);

        assertEquals(404, response.getStatusCode());

        // Verify User no longer exists by email
        response = RestAssured.given()
                .when()
                .get("/users/email/" + email);

        assertEquals(200, response.getStatusCode());

        returnString = response.getBody().asString();

        assertTrue(returnString.isBlank());

        System.out.println("Moderator Delete User Passed");
    }
        //endregion userModeratorDeleteTest

        //region userModeratorDeleteDeniedTest
    public void userModeratorDeleteDeniedTest(int modId, int userId) throws JSONException {

        Response response = RestAssured.given()
                .when()
                .delete("/mods/" + modId + "/users/" + userId);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals("failure", returnObj.getString("message"));
        assertEquals("AccessDenied", returnObj.getString("reason"));

        userGetByIdTest(userId);

        System.out.println("Moderator Delete Access Denied Passed");
    }
        //endregion userModeratorDeleteDeniedTest

        //region cleanupUserTest
    public void cleanupUserTest(int userId) {

        if (userId <= 0) { return; }

        if (testUserRepository.findUserById(userId) != null) {
            testUserRepository.deleteById(userId);
        }
    }
        //endregion cleanupUserTest



// Photo

    //region photoSystemTest
    /**
     * Tests the functionality of PhotoController, PhotoService,
     * PhotoRepository, and the Photo entity.
     * <ul>
     *     <li>Creating multiple Photos belonging to different Users.</li>
     *     <li>Retrieving Photos by Photo ID and User ID.</li>
     *     <li>Retrieving all Photos from the database.</li>
     *     <li>Verifying that stored Photo Data matches the original data.</li>
     *     <li>Preventing the creation of invalid Photos.</li>
     *     <li>Handling invalid Photo IDs and User IDs.</li>
     *     <li>Deleting individual Photos.</li>
     *     <li>Deleting all Photos belonging to a specific User.</li>
     *     <li>Ensuring deletion does not affect another User's Photos.</li>
     * </ul>
     * @throws JSONException If an error occurs while processing JSON objects.
     */
    @Test
    public void photoSystemTest() throws JSONException {

        int firstUserId = 0;
        int secondUserId = 0;

        String uniqueId = String.valueOf(System.currentTimeMillis());

        String password = "TestPassword";

        byte[] photoData1 = {1, 2, 3, 4, 5};
        byte[] photoData2 = {6, 7, 8, 9, 10};
        byte[] photoData3 = {11, 12, 13, 14, 15};
        byte[] photoData4 = {16, 17, 18, 19, 20};

        try {

            // CreatePhotoUsers
            firstUserId = userSignupTest("PhotoTestUser1_" + uniqueId, password,
                    "PhotoTest1_" + uniqueId + "@example.com");
            secondUserId = userSignupTest("PhotoTestUser2_" + uniqueId, password,
                    "PhotoTest2_" + uniqueId + "@example.com");

            // Verify Users initially have no Photos
            assertEquals(0, photoGetByUserTest(firstUserId).length());
            assertEquals(0, photoGetByUserTest(secondUserId).length());


            // CreatePhotos
            // Create three Photos owned by the first User
            int photoId1 = photoPostTest(firstUserId, photoData1);
            int photoId2 = photoPostTest(firstUserId, photoData2);
            int photoId3 = photoPostTest(firstUserId, photoData3);

            // Create one Photo owned by the second User
            int photoId4 = photoPostTest(secondUserId, photoData4);

            // Verify IDs are distinct
            assertNotEquals(photoId1, photoId2);
            assertNotEquals(photoId1, photoId3);
            assertNotEquals(photoId1, photoId4);

            assertNotEquals(photoId2, photoId3);
            assertNotEquals(photoId2, photoId4);

            assertNotEquals(photoId3, photoId4);


            //region GetPhotos
            photoGetByIdTest(photoId1, firstUserId, photoData1);
            photoGetByIdTest(photoId2, firstUserId, photoData2);
            photoGetByIdTest(photoId3, firstUserId, photoData3);
            photoGetByIdTest(photoId4, secondUserId, photoData4);

            // Verify Photos belonging to first User
            int[] firstUserPhotos = { photoId1, photoId2, photoId3 };

            photoVerifyUserPhotosTest(firstUserId, firstUserPhotos);

            // Verify Photos belonging to second User
            int[] secondUserPhotos = {photoId4};
            photoVerifyUserPhotosTest(secondUserId, secondUserPhotos);

            // Verify all created Photos exist
            int[] allPhotos = { photoId1, photoId2, photoId3, photoId4 };

            photoGetAllTest(allPhotos);


            // InvalidPhotoRequests
            photoPostInvalidDataTest(firstUserId);
            photoPostInvalidUserTest();

            photoGetInvalidIdTest();
            photoGetInvalidUserTest();

            photoDeleteInvalidIdTest();
            photoDeleteInvalidUserTest();

            // Verify failed requests did not modify Photos
            photoVerifyUserPhotosTest(firstUserId, firstUserPhotos);
            photoVerifyUserPhotosTest(secondUserId, secondUserPhotos);


            // DeleteIndividualPhoto
            photoDeleteByIdTest(photoId1);

            // Verify other Photos were not deleted
            int[] remainingFirstUserPhotos = { photoId2, photoId3 };

            photoVerifyUserPhotosTest(firstUserId, remainingFirstUserPhotos);
            photoVerifyUserPhotosTest(secondUserId, secondUserPhotos);


            // DeletePhotosByUser
            // Delete remaining Photos belonging to first User
            photoDeleteByUserTest(firstUserId);

            // Verify individually that all three were deleted
            photoVerifyDeletedTest(firstUserPhotos);

            // Verify second User's Photo was unaffected
            photoVerifyUserPhotosTest(secondUserId, secondUserPhotos);

            photoGetByIdTest(photoId4, secondUserId, photoData4);

            // Delete second User's Photo
            photoDeleteByUserTest(secondUserId);
            photoVerifyDeletedTest(secondUserPhotos);


        } finally {

            // Cleanup Photos before deleting Users
            if (firstUserId > 0) {

                photoDeleteByUserTest(firstUserId);
                cleanupUserTest(firstUserId);
            }

            if (secondUserId > 0) {

                photoDeleteByUserTest(secondUserId);
                cleanupUserTest(secondUserId);
            }
        }

        System.out.println("Photo SystemTest Passed");
    }
    //endregion photoSystemTest

        //region photoGetByUserTest
    public JSONArray photoGetByUserTest(int userId)
            throws JSONException {

        Response response = RestAssured.given()
                .when()
                .get("/photos/users/" + userId);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONArray returnArray = new JSONArray(returnString);

        for (int i = 0; i < returnArray.length(); i++) {

            JSONObject returnObj = returnArray.getJSONObject(i);

            assertTrue(returnObj.getInt("id") > 0);

            JSONObject userObj = returnObj.getJSONObject("User");

            assertEquals(userId, userObj.getInt("id"));
            assertFalse(returnObj.getString("Data").isBlank());
        }

        System.out.println("Get Photos By User Passed");
        return returnArray;
    }
        //endregion photoGetByUserTest

        //region photoPostTest
    public int photoPostTest(int userId, byte[] photoData) throws JSONException {

        JSONObject inputObj = createPhotoJSON(userId, photoData);

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(inputObj.toString())
                .when()
                .post("/photos");

        assertEquals(200, response.getStatusCode());

        // Retrieve newly created Photo
        JSONArray returnArray = photoGetByUserTest(userId);
        String expectedData = Base64.getEncoder().encodeToString(photoData);

        int photoId = 0;
        int count = 0;

        for (int i = 0; i < returnArray.length(); i++) {

            JSONObject returnObj = returnArray.getJSONObject(i);

            if (returnObj.getString("Data").equals(expectedData)) {

                photoId = returnObj.getInt("id");
                count++;
            }
        }

        assertTrue(photoId > 0);
        assertEquals(1, count);

        System.out.println("Post Photo Passed");
        return photoId;
    }
        //endregion photoPostTest

        //region photoGetByIdTest
    public void photoGetByIdTest(int photoId, int userId, byte[] photoData) throws JSONException {

        Response response = RestAssured.given()
                .when()
                .get("/photos/" + photoId);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals(photoId, returnObj.getInt("id"));

        JSONObject userObj = returnObj.getJSONObject("User");

        assertEquals(userId, userObj.getInt("id"));

        byte[] returnData = Base64.getDecoder().decode(returnObj.getString("Data"));

        assertArrayEquals(photoData, returnData);

        System.out.println("Get Photo By ID Passed");
    }
        //endregion photoGetByIdTest

        //region photoVerifyUserPhotosTest
    public void photoVerifyUserPhotosTest(int userId, int[] photoIds) throws JSONException {

        JSONArray returnArray = photoGetByUserTest(userId);

        assertEquals(photoIds.length, returnArray.length());

        for (int i = 0; i < photoIds.length; i++) {

            boolean found = false;

            for (int j = 0; j < returnArray.length(); j++) {

                JSONObject returnObj = returnArray.getJSONObject(j);

                if (returnObj.getInt("id") == photoIds[i]) {

                    found = true;
                    break;
                }
            }

            assertTrue(found);
        }

        System.out.println("Verify User Photos Passed");
    }
        //endregion photoVerifyUserPhotosTest

        //region photoGetAllTest
    public void photoGetAllTest(int[] photoIds) throws JSONException {

        Response response = RestAssured.given()
                .when()
                .get("/photos");

        assertEquals(200, response.getStatusCode(), response.getBody().asString());
        String returnString = response.getBody().asString();
        JSONArray returnArray = new JSONArray(returnString);

        for (int i = 0; i < photoIds.length; i++) {

            boolean found = false;

            for (int j = 0; j < returnArray.length(); j++) {

                JSONObject returnObj = returnArray.getJSONObject(j);

                if (returnObj.getInt("id") == photoIds[i]) {

                    found = true;
                    break;
                }
            }

            assertTrue(found);
        }

        System.out.println("Get All Photos Passed");
    }
        //endregion photoGetAllTest

        //region photoDeleteByIdTest
    public void photoDeleteByIdTest(int photoId) {

        Response response = RestAssured.given()
                .when()
                .delete("/photos/" + photoId);

        assertEquals(200, response.getStatusCode());

        // Verify Photo no longer exists

        response = RestAssured.given()
                .when()
                .get("/photos/" + photoId);

        assertEquals(404, response.getStatusCode());

        System.out.println("Delete Photo By ID Passed");
    }
        //endregion photoDeleteByIdTest

        //region photoDeleteByUserTest
    public void photoDeleteByUserTest(int userId) throws JSONException {

        Response response = RestAssured.given()
                .when()
                .delete("/photos/users/" + userId);

        assertEquals(200, response.getStatusCode());

        // Verify User no longer owns any Photos

        JSONArray returnArray = photoGetByUserTest(userId);

        assertEquals(0, returnArray.length());

        System.out.println("Delete Photos By User Passed");
    }
        //endregion photoDeleteByUserTest

        //region photoVerifyDeletedTest
    public void photoVerifyDeletedTest(int[] photoIds) {

        for (int i = 0; i < photoIds.length; i++) {

            Response response = RestAssured.given()
                    .when()
                    .get("/photos/" + photoIds[i]);

            assertEquals(404, response.getStatusCode());
        }

        System.out.println("Verify Deleted Photos Passed");
    }
        //endregion photoVerifyDeletedTest

        //region photoPostInvalidDataTest
    public void photoPostInvalidDataTest(int userId) throws JSONException {

        // Attempt to store an empty byte array
        byte[] photoData = {};
        JSONObject inputObj = createPhotoJSON(userId, photoData);

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(inputObj.toString())
                .when()
                .post("/photos");

        assertEquals(400, response.getStatusCode());

        // Attempt to store null Photo Data
        inputObj.put("Data", JSONObject.NULL);

        response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(inputObj.toString())
                .when()
                .post("/photos");

        assertEquals(400, response.getStatusCode());

        System.out.println("Post Invalid Photo Data Passed");
    }
        //endregion photoPostInvalidDataTest

        //region photoPostInvalidUserTest
    public void photoPostInvalidUserTest() throws JSONException {

        byte[] photoData = {1, 2, 3};

        // Attempt to store Photo with User ID of 0
        JSONObject inputObj = createPhotoJSON(0, photoData);

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(inputObj.toString())
                .when()
                .post("/photos");

        assertEquals(400, response.getStatusCode());

        // Attempt to store Photo with null User
        inputObj.put("User", JSONObject.NULL);

        response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(inputObj.toString())
                .when()
                .post("/photos");

        assertEquals(400, response.getStatusCode());

        System.out.println("Post Photo With Invalid User Passed");
    }
        //endregion photoPostInvalidUserTest

        //region photoGetInvalidIdTest
    public void photoGetInvalidIdTest() {

        Response response = RestAssured.given()
                .when()
                .get("/photos/0");

        assertEquals(400, response.getStatusCode());

        response = RestAssured.given()
                .when()
                .get("/photos/-1");

        assertEquals(400, response.getStatusCode());

        System.out.println("Get Invalid Photo ID Passed");
    }
        //endregion photoGetInvalidIdTest

        //region photoGetInvalidUserTest
    public void photoGetInvalidUserTest() {

        Response response = RestAssured.given()
                .when()
                .get("/photos/users/0");

        assertEquals(400, response.getStatusCode());

        response = RestAssured.given()
                .when()
                .get("/photos/users/-1");

        assertEquals(400, response.getStatusCode());

        System.out.println("Get Photos With Invalid User ID Passed");
    }
        //endregion photoGetInvalidUserTest

        //region photoDeleteInvalidIdTest
    public void photoDeleteInvalidIdTest() {

        Response response = RestAssured.given()
                .when()
                .delete("/photos/0");

        assertEquals(400, response.getStatusCode());

        response = RestAssured.given()
                .when()
                .delete("/photos/-1");

        assertEquals(400, response.getStatusCode());

        System.out.println("Delete Invalid Photo ID Passed");
    }
        //endregion photoDeleteInvalidIdTest

        //region photoDeleteInvalidUserTest
    public void photoDeleteInvalidUserTest() {

        Response response = RestAssured.given()
                .when()
                .delete("/photos/users/0");

        assertEquals(400, response.getStatusCode());

        response = RestAssured.given()
                .when()
                .delete("/photos/users/-1");

        assertEquals(400, response.getStatusCode());

        System.out.println("Delete Photos With Invalid User ID Passed");
    }
        //endregion photoDeleteInvalidUserTest



    //region pinPhotoSystemTest
    /**
     * Tests the attachment, replacement, removal, and retrieval
     * of Photos belonging to Static Pins.
     * Also verifies that invalid requests and attempts to attach
     * Photos to non-Static Pins are rejected.
     *
     * @throws JSONException If an error occurs while processing JSON.
     */
    @Test
    public void pinPhotoSystemTest() throws JSONException {

        int userId = 0;
        int staticPinId = 0;
        int dynamicPinId = 0;

        String uniqueId = String.valueOf(System.currentTimeMillis());

        byte[] photoData1 = {1, 2, 3, 4, 5};
        byte[] photoData2 = {6, 7, 8, 9, 10};

        try {

            // Create Test User
            userId = userSignupTest("PinPhotoTest_" + uniqueId,
                    "TestPassword",
                    "PinPhotoTest_" + uniqueId + "@example.com");

            // Create Pins
            staticPinId = createPinForPhotoTest(userId, false);
            dynamicPinId = createPinForPhotoTest(userId, true);

            // Create Photos
            int photoId1 = photoPostTest(userId, photoData1);
            int photoId2 = photoPostTest(userId, photoData2);

            // Verify Pins Initially Have No Photos
            pinGetPhotoTest(staticPinId, null, null);
            pinGetPhotoTest(dynamicPinId, null, null);

            // Attach Photo
            pinPatchPhotoTest(staticPinId, photoId1, photoData1);
            pinGetPhotoTest(staticPinId, photoId1, photoData1);

            // Replace Photo
            pinPatchPhotoTest(staticPinId, photoId2, photoData2);
            pinGetPhotoTest(staticPinId, photoId2, photoData2);

            // Verify Original Photo Still Exists
            photoGetByIdTest(photoId1, userId, photoData1);

            // Test Invalid Requests
            pinPatchInvalidPinIdTest(photoId1);
            pinPatchInvalidPhotoIdTest(staticPinId);
            pinPatchNonStaticPhotoTest(dynamicPinId, photoId1);

            // Verify Invalid Requests Did Not Modify Either Pin
            pinGetPhotoTest(staticPinId, photoId2, photoData2);
            pinGetPhotoTest(dynamicPinId, null, null);

            // Remove Photo
            pinRemovePhotoTest(staticPinId);
            pinGetPhotoTest(staticPinId, null, null);

            // Verify Removing Photo From Pin Does Not Delete Photo
            photoGetByIdTest(photoId1, userId, photoData1);
            photoGetByIdTest(photoId2, userId, photoData2);

        } finally {

            // Delete Pins Before Deleting Photos
            if (staticPinId > 0) {
                pinId = staticPinId;
                PinDelete();
            }

            if (dynamicPinId > 0) {
                pinId = dynamicPinId;
                PinDelete();
            }

            if (userId > 0) {
                photoDeleteByUserTest(userId);
                cleanupUserTest(userId);
            }
        }

        System.out.println("Pin Photo SystemTest Passed");
    }
    //endregion pinPhotoSystemTest

        //region pinPatchPhotoTest
    public void pinPatchPhotoTest(int pinId, int photoId, byte[] photoData) throws JSONException {

        Response response = RestAssured.given()
                .when()
                .patch("/pins/{pinId}/photo/{photoId}", pinId, photoId);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals(pinId, returnObj.getInt("id"));
        assertFalse(returnObj.isNull("Photo"));

        JSONObject photoObj = returnObj.getJSONObject("Photo");
        assertEquals(photoId, photoObj.getInt("id"));

        byte[] returnData = Base64.getDecoder().decode(photoObj.getString("Data"));
        assertArrayEquals(photoData, returnData);

        System.out.println("Patch Pin Photo Passed");
    }
        //endregion pinPatchPhotoTest

        //region pinGetPhotoTest
    public void pinGetPhotoTest(int pinId, Integer expectedPhotoId, byte[] expectedData) throws JSONException {

        Response response = RestAssured.given()
                .when()
                .get("/pins/" + pinId);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals(pinId, returnObj.getInt("id"));

        if (expectedPhotoId == null) {

            assertTrue(returnObj.isNull("Photo"));

        } else {

            assertFalse(returnObj.isNull("Photo"));

            JSONObject photoObj = returnObj.getJSONObject("Photo");
            assertEquals((int) expectedPhotoId, photoObj.getInt("id"));

            byte[] returnData = Base64.getDecoder().decode(photoObj.getString("Data"));
            assertArrayEquals(expectedData, returnData);
        }

        System.out.println("Get Pin Photo Passed");
    }
        //endregion pinGetPhotoTest

        //region pinRemovePhotoTest
    public void pinRemovePhotoTest(int pinId) throws JSONException {

        Response response = RestAssured.given()
                .when()
                .patch("/pins/{pinId}/photo", pinId);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals(pinId, returnObj.getInt("id"));
        assertTrue(returnObj.isNull("Photo"));

        System.out.println("Remove Pin Photo Passed");
    }
        //endregion pinRemovePhotoTest

        //region pinPatchInvalidPinIdTest
    public void pinPatchInvalidPinIdTest(int photoId) {

        // Pin ID of 0
        Response response = RestAssured.given()
                .when()
                .patch("/pins/{pinId}/photo/{photoId}", 0, photoId);

        assertEquals(400, response.getStatusCode());

        // Negative Pin ID
        response = RestAssured.given()
                .when()
                .patch("/pins/{pinId}/photo/{photoId}", -1, photoId);

        assertEquals(400, response.getStatusCode());

        // Nonexistent Pin ID
        response = RestAssured.given()
                .when()
                .patch("/pins/{pinId}/photo/{photoId}",
                        Integer.MAX_VALUE, photoId);

        assertEquals(404, response.getStatusCode());

        System.out.println("Patch Photo With Invalid Pin ID Passed");
    }
        //endregion pinPatchInvalidPinIdTest

        //region pinPatchInvalidPhotoIdTest
    public void pinPatchInvalidPhotoIdTest(int pinId) {

        // Photo ID of 0
        Response response = RestAssured.given()
                .when()
                .patch("/pins/{pinId}/photo/{photoId}", pinId, 0);

        assertEquals(400, response.getStatusCode());

        // Negative Photo ID
        response = RestAssured.given()
                .when()
                .patch("/pins/{pinId}/photo/{photoId}", pinId, -1);

        assertEquals(400, response.getStatusCode());

        // Nonexistent Photo ID
        response = RestAssured.given()
                .when()
                .patch("/pins/{pinId}/photo/{photoId}", pinId, Integer.MAX_VALUE);

        assertEquals(404, response.getStatusCode());

        System.out.println("Patch Invalid Photo ID Passed");
    }
        //endregion pinPatchInvalidPhotoIdTest

        //region pinPatchNonStaticPhotoTest
    public void pinPatchNonStaticPhotoTest(int pinId, int photoId) {

        Response response = RestAssured.given()
                .when()
                .patch("/pins/{pinId}/photo/{photoId}", pinId, photoId);

        assertEquals(405, response.getStatusCode());

        System.out.println("Patch Non-Static Pin Photo Denied Passed");
    }
        //endregion pinPatchNonStaticPhotoTest



    // Helper Methods

    // region Notes QuickCreate
    // Quickly Create Notes
    private Note createNote(int userId, Integer parentId, String text, int num) throws JSONException {
        Note note = new Note();

        note.setUser(userRepository.findById(userId));
        note.setNote(text);
        note.setIsFlagged(false);
        note.setLikeCount(0);
        note.setDislikeCount(0);
        note.setParentId(parentId);

        noteRepository.save(note);
        noteList.add(note); // Add note to list
        System.out.println("Note Creation " + num + " Passed");

        return note;
    }
    // endregion Notes QuickCreate


    // region MarginOfErrorChecker
    /**
     * Helper Method to return a boolean specifying if the Real Time is within a set range of the Expected Time.
     * @param lowBoundOffset Number of Seconds to subtract the expected time by to get a lower bound.
     * @param highBoundOffset Number of Seconds to add the expected time by to get a higher bound.
     * @param expectedTime The base expected time.
     * @param realTime The rea; time.
     * @return Return TRUE if real time is within expected time bounds
     */
    private boolean inTimeRange(long lowBoundOffset, long highBoundOffset, LocalDateTime expectedTime, LocalDateTime realTime) {
        LocalDateTime bound;

        // Check Lower Bound
        bound = expectedTime.minusSeconds(lowBoundOffset);
        if (realTime.isBefore(bound)) { return false; }

        // Check Higher Bound
        bound = expectedTime.plusSeconds(highBoundOffset);
        if (realTime.isAfter(bound)) { return false; }

        return true;
    }
    // endregion MarginOfErrorChecker


    // region DynamicPin QuickCreate
    // Helper Method to quickly create a dynamicPin
    public void createDynamicPin() throws JSONException {

        String json = """
            {
                "PinName": "Chat SystemTest Pin",
                "Pin_Long": "-91.6656",
                "Pin_Lat": "41.98",
                "Duration": "1.25",
                "Note": {
                    "note": "Testing Chat and LobbyParticipants",
                    "user": {
                        "id": "89"
                    }
                },
                "Lobby": {
                    "Capacity": "500",
                    "Title": "Chat SystemTest Lobby",
                    "InviteOnly": false
                }
            }
            """;

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(json)
                .when()
                .post("/dynamicPins");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        pinId = returnObj.getInt("id");

        JSONObject returnLobbyObj = returnObj.getJSONObject("Lobby");
        lobbyId = returnLobbyObj.getInt("id");

        assertTrue(pinId > 0);
        assertTrue(lobbyId > 0);
    }
    // endregion DynamicPin QuickCreate

    //region createPinForPhotoTest
    public int createPinForPhotoTest(int userId, boolean dynamic) throws JSONException {

        String json = """
            {
                "PinName": "Pin Photo SystemTest",
                "Pin_Long": "-91.6656",
                "Pin_Lat": "41.98",
                "Duration": "1.25",
                "Note": {
                    "note": "Testing Pin Photos",
                    "user": {
                        "id": %d
                    }
                }
            }
            """.formatted(userId);

        JSONObject inputObj = new JSONObject(json);

        String endpoint = "/pins";

        if (dynamic) {

            JSONObject lobbyObj = new JSONObject();

            lobbyObj.put("Capacity", 500);
            lobbyObj.put("Title", "Pin Photo SystemTest Lobby");
            lobbyObj.put("InviteOnly", false);
            inputObj.put("Lobby", lobbyObj);

            endpoint = "/dynamicPins";
        }

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(inputObj.toString())
                .when()
                .post(endpoint);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);
        int newPinId = returnObj.getInt("id");

        assertTrue(newPinId > 0);
        return newPinId;
    }
    //endregion createPinForPhotoTest


    //region Moderation_DynamicPin QuickCreate
    public void createModerationPin() throws JSONException {

        String json = """
            {
                "PinName": "Moderation SystemTest Pin",
                "Pin_Long": -91.6656,
                "Pin_Lat": 41.98,
                "Duration": 1.25,
                "FilterId": %d,
                "Note": {
                    "note": "Moderation SystemTest Root Note",
                    "user": {
                        "id": 89
                    }
                },
                "Lobby": {
                    "Capacity": 500,
                    "Title": "Moderation SystemTest Lobby",
                    "InviteOnly": false
                }
            }
            """.formatted(moderationFilterId);

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(json)
                .when()
                .post("/dynamicPins");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        pinId = returnObj.getInt("id");
        lobbyId = returnObj.getJSONObject("Lobby").getInt("id");
        moderationRootNoteId = returnObj.getJSONObject("Note").getInt("id");

        assertTrue(pinId > 0);
        assertTrue(lobbyId > 0);
        assertTrue(moderationRootNoteId > 0);
        assertEquals(moderationFilterId, returnObj.getInt("FilterId"));

        System.out.println("Create Moderation Pin Passed");
    }
    //endregion Moderation_DynamicPin QuickCreate

    // region Moderation_Note QuickCreate
    public int createModerationNote(int parentId, String note)
            throws JSONException {

        JSONObject userObj = new JSONObject();
        userObj.put("id", 89);

        JSONObject inputObj = new JSONObject();
        inputObj.put("user", userObj);
        inputObj.put("parentId", parentId);
        inputObj.put("note", note);

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(inputObj.toString())
                .when()
                .post("/notes");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals("success", returnObj.getString("message"));

        // Retrieve the newly created Note
        response = RestAssured.given()
                .queryParam("numWanted", 100)
                .when()
                .get("/notes/" + parentId + "/many");

        assertEquals(200, response.getStatusCode());

        returnString = response.getBody().asString();
        JSONArray returnArray = new JSONArray(returnString);

        for (int i = 0; i < returnArray.length(); i++) {

            returnObj = returnArray.getJSONObject(i);
            if (returnObj.getString("note").equals(note)) { return returnObj.getInt("id"); }
        }

        fail("Failed to Find Newly Created Note");
        return 0;
    }
    // endregion Moderation_Note QuickCreate

    // region Moderation_Chat QuickCreate
    public int createModerationChat(String note) throws JSONException {

        JSONObject inputObj = new JSONObject();
        inputObj.put("LobbyId", lobbyId);
        inputObj.put("UserId", 89);
        inputObj.put("Note", note);

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(inputObj.toString())
                .when()
                .post("/chats");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals(lobbyId, returnObj.getInt("LobbyId"));
        assertEquals(89, returnObj.getInt("UserId"));
        assertEquals(note, returnObj.getString("Note"));
        assertTrue(returnObj.getInt("id") > 0);

        return returnObj.getInt("id");
    }
    // endregion Moderation_Chat QuickCreate

    // region Moderation - flagNoteTest
    public void flagNoteTest(int noteId) throws JSONException {

        Response response = RestAssured.given()
                .when()
                .patch("/notes/flag/" + noteId);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals("success", returnObj.getString("message"));

        System.out.println("Flag Note Passed");
    }
    // endregion Moderation - flagNoteTest

    // region Moderation -flagChatTest
    public void flagChatTest(int chatId) {

        Response response = RestAssured.given()
                .when()
                .patch("/chats/flag/" + chatId);

        assertEquals(200, response.getStatusCode());

        System.out.println("Flag Chat Passed");
    }
    // endregion Moderation - flagChatTest

    // region Moderation - getAllModeratorTasks
    public JSONArray getAllModeratorTasks() throws JSONException {

        Response response = RestAssured.given()
                .queryParam("modId", moderationModId)
                .when()
                .get("/moderatorTasks/modCheck");

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();

        return new JSONArray(returnString);
    }
    // endregion Moderation - getAllModeratorTasks

    // region Moderation - findAvailableModerationFilter
    public void findAvailableModerationFilter() throws JSONException {

        JSONArray returnArray = getAllModeratorTasks();

        for (int filterId = 1; filterId <= 4; filterId++) {

            boolean available = true;

            for (int i = 0; i < returnArray.length(); i++) {

                JSONObject returnObj = returnArray.getJSONObject(i);

                if (returnObj.getInt("FilterId") == filterId
                        && returnObj.getString("Status").equals("QUEUED")) {

                    available = false;
                    break;
                }
            }

            if (available) {
                moderationFilterId = filterId;
                return;
            }
        }

        fail("No Filter Without Queued Tasks Available for SystemTest");
    }
    // endregion Moderation - findAvailableModerationFilter

    //region moderatorIsModTest
    public void moderatorIsModTest(int userId, boolean expected) {

        Response response = RestAssured.given()
                .when()
                .get("/moderators/isMod/" + userId);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();

        assertEquals(String.valueOf(expected), returnString);

        System.out.println("Check If User Is Moderator Passed");
    }
//endregion moderatorIsModTest

    // region cleanupModerationTest
    public void cleanupModerationTest(int[] chatIds)
            throws JSONException {

        for (int i = 0; i < chatIds.length; i++) {

            if (chatIds[i] <= 0) { continue; }

            // Check if the Chat has already been deleted
            Response response = RestAssured.given()
                    .queryParam("modId", moderationModId)
                    .when()
                    .get("/moderators/chats/" + chatIds[i] + "/modCheck");

            if (response.getStatusCode() == 404) { continue; }

            assertEquals(200, response.getStatusCode());

            response = RestAssured.given()
                    .when()
                    .delete("/chats/" + chatIds[i]);

            assertEquals(200, response.getStatusCode());

            String returnString = response.getBody().asString();
            JSONObject returnObj = new JSONObject(returnString);

            assertEquals("success", returnObj.getString("message"));
        }

        PinDelete();

        System.out.println("Moderation Test Cleanup Passed");
    }
    // endregion cleanupModerationTest


    //region createUserJSON
    public JSONObject createUserJSON(String name, String password, String email) throws JSONException {

        JSONObject inputObj = new JSONObject();

        inputObj.put("name", name);
        inputObj.put("password", password);
        inputObj.put("email", email);

        return inputObj;
    }
    //endregion createUserJSON

    //region userGetByIdTest
    public JSONObject userGetByIdTest(int userId) throws JSONException {

        Response response = RestAssured.given()
                .when()
                .get("/users/" + userId);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals(userId, returnObj.getInt("id"));

        System.out.println("Get User By ID Passed");
        return returnObj;
    }
    //endregion userGetByIdTest

    //region userGetByEmailTest
    public JSONObject userGetByEmailTest(String email) throws JSONException {

        Response response = RestAssured.given()
                .when()
                .get("/users/email/" + email);

        assertEquals(200, response.getStatusCode());

        String returnString = response.getBody().asString();
        JSONObject returnObj = new JSONObject(returnString);

        assertEquals(email, returnObj.getString("email"));
        assertTrue(returnObj.getInt("id") > 0);

        System.out.println("Get User By Email Passed");
        return returnObj;
    }
    //endregion userGetByEmailTest


    //region createPhotoJSON
    public JSONObject createPhotoJSON(int userId, byte[] photoData) throws JSONException {

        JSONObject userObj = new JSONObject();
        userObj.put("id", userId);

        JSONObject inputObj = new JSONObject();

        inputObj.put("User", userObj);
        inputObj.put("Data", Base64.getEncoder().encodeToString(photoData));

        return inputObj;
    }
    //endregion createPhotoJSON






}
