package com.project1_sd_2;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.parsing.Parser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:systemtest;MODE=MySQL;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
                "spring.jpa.hibernate.ddl-auto=create-drop"
        }
)
public class MarianSystemTest {

    @LocalServerPort
    private int port;

    @BeforeEach
    public void setup() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
        RestAssured.registerParser("text/plain", Parser.JSON);
    }
    // HELPER METHODS

    private int createUser() {
        String name = "Test" + UUID.randomUUID()
                .toString().substring(0, 8);

        String email = name + "@example.com";

        Map<String, Object> user = Map.of(
                "name", name,
                "email", email,
                "password", "TestPassword123"
        );

        given()
                .contentType(ContentType.JSON)
                .body(user)
                .when()
                .post("/users/signup")
                .then()
                .statusCode(200)
                .body("message", equalTo("success"));

        return given()
                .when()
                .get("/users/email/{email}", email)
                .then()
                .statusCode(200)
                .body("name", equalTo(name))
                .extract().path("id");
    }

    private Map<String, Object> pinBody(int userId) {

        Map<String, Object> note = Map.of(
                "note", "System test activity",
                "user", Map.of("id", userId)
        );

        Map<String, Object> pin = new HashMap<>();

        pin.put("PinName", "Basketball");
        pin.put("Pin_Long", -93.65);
        pin.put("Pin_Lat", 42.03);
        pin.put("Duration", 2.0);
        pin.put("FilterId", 0);
        pin.put("Note", note);

        return pin;
    }

    private int createPin(int userId) {

        return given()
                .contentType(ContentType.JSON)
                .body(pinBody(userId))
                .when()
                .post("/pins")
                .then()
                .statusCode(200)
                .body("PinName", equalTo("Basketball"))
                .extract().path("id");
    }

    private int createRSVPin(int userId, int capacity) {

        Map<String, Object> pin = pinBody(userId);
        pin.put("maxParticipants", capacity);

        return given()
                .contentType(ContentType.JSON)
                .body(pin)
                .when()
                .post("/rsvpins")
                .then()
                .statusCode(200)
                .body("maxParticipants", equalTo(capacity))
                .extract().path("id");
    }

    // TEST 1: CREATE AND RETRIEVE PIN

    @Test
    public void testCreateAndRetrievePin() {

        int userId = createUser();
        int pinId = createPin(userId);

        // Check that the pin was stored correctly
        given()
                .when()
                .get("/pins/{id}", pinId)
                .then()
                .statusCode(200)
                .body("id", equalTo(pinId))
                .body("PinName", equalTo("Basketball"))
                .body("Pin_Long", equalTo(-93.65f))
                .body("Pin_Lat", equalTo(42.03f))
                .body("User.id", equalTo(userId))
                .body("Note.note",
                        equalTo("System test activity"));

        // Check that the pin appears under its creator
        given()
                .when()
                .get("/pins/userId/{userId}", userId)
                .then()
                .statusCode(200)
                .body("id", hasItem(pinId));
    }

    // TEST 2: UPDATE AND DELETE PIN

    @Test
    public void testUpdateAndDeletePin() {

        int userId = createUser();
        int pinId = createPin(userId);

        Map<String, Object> updatedPin = Map.of(
                "PinName", "Football",
                "Pin_Long", -93.70,
                "Pin_Lat", 42.05,
                "Duration", 1.0
        );

        // Update the pin
        given()
                .contentType(ContentType.JSON)
                .body(updatedPin)
                .when()
                .put("/pins/{id}", pinId)
                .then()
                .statusCode(200)
                .body("PinName", equalTo("Football"));

        // Verify that the changes were saved
        given()
                .when()
                .get("/pins/{id}", pinId)
                .then()
                .statusCode(200)
                .body("PinName", equalTo("Football"))
                .body("Pin_Long", equalTo(-93.70f))
                .body("Pin_Lat", equalTo(42.05f));

        // Delete the pin
        given()
                .when()
                .delete("/pins/{id}", pinId)
                .then()
                .statusCode(200)
                .body("message", equalTo("success"));

        // Verify that the deleted pin is no longer listed
        given()
                .when()
                .get("/pins/userId/{userId}", userId)
                .then()
                .statusCode(200)
                .body("id", not(hasItem(pinId)));
    }

    // TEST 3: SAVE PIN AND PREVENT DUPLICATES

    @Test
    public void testSavePinAndPreventDuplicates() {

        int creatorId = createUser();
        int userId = createUser();
        int pinId = createPin(creatorId);

        String path = "/saved-pins/users/"
                + userId + "/pins/" + pinId;

        // Save the pin
        given()
                .when()
                .post(path)
                .then()
                .statusCode(200)
                .body("pinId", equalTo(pinId))
                .body("pinName", equalTo("Basketball"))
                .body("expired", equalTo(false));

        // Attempt to save the same pin again
        given()
                .when()
                .post(path)
                .then()
                .statusCode(200)
                .body("pinId", equalTo(pinId));

        // Verify that only one saved pin exists
        given()
                .when()
                .get("/saved-pins/users/{id}", userId)
                .then()
                .statusCode(200)
                .body("size()", equalTo(1))
                .body("[0].pinId", equalTo(pinId))
                .body("[0].pinName", equalTo("Basketball"));
    }

    // TEST 4: UPDATE SAVED PIN PREFERENCES

    @Test
    public void testUpdateSavedPinPreferences() {

        int creatorId = createUser();
        int userId = createUser();
        int pinId = createPin(creatorId);

        String path = "/saved-pins/users/"
                + userId + "/pins/" + pinId;

        // Save a pin
        given()
                .when()
                .post(path)
                .then()
                .statusCode(200);

        // Change notification preferences
        given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "muted", true,
                        "notifyReplies", false
                ))
                .when()
                .patch(path)
                .then()
                .statusCode(200)
                .body("muted", equalTo(true))
                .body("notifyReplies", equalTo(false));

        // Verify that preferences were stored
        given()
                .when()
                .get("/saved-pins/users/{id}", userId)
                .then()
                .statusCode(200)
                .body("[0].pinId", equalTo(pinId))
                .body("[0].muted", equalTo(true))
                .body("[0].notifyReplies", equalTo(false));

        // Change preferences back
        given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "muted", false,
                        "notifyReplies", true
                ))
                .when()
                .patch(path)
                .then()
                .statusCode(200);

        // Verify the second update
        given()
                .when()
                .get("/saved-pins/users/{id}", userId)
                .then()
                .statusCode(200)
                .body("[0].muted", equalTo(false))
                .body("[0].notifyReplies", equalTo(true));
    }

    // TEST 5: SUBFILTER CRUDL

    @Test
    public void testSubFilterCRUDL() {

        // Create a subfilter
        int subFilterId = given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "name", "Basketball",
                        "baseId", 0
                ))
                .when()
                .post("/subFilter")
                .then()
                .statusCode(201)
                .body("name", equalTo("Basketball"))
                .extract().path("id");

        // Retrieve the subfilter
        given()
                .when()
                .get("/subFilter/id/{id}", subFilterId)
                .then()
                .statusCode(200)
                .body("name", equalTo("Basketball"))
                .body("baseId", equalTo(0));

        // Update the subfilter
        given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "name", "Football",
                        "baseId", 1
                ))
                .when()
                .put("/subFilter/{id}", subFilterId)
                .then()
                .statusCode(200)
                .body("name", equalTo("Football"))
                .body("baseId", equalTo(1));

        // Verify the updated main filter relationship
        given()
                .when()
                .get("/subFilter/1")
                .then()
                .statusCode(200)
                .body("id", hasItem(subFilterId));

        // Verify removal from the old main filter
        given()
                .when()
                .get("/subFilter/0")
                .then()
                .statusCode(200)
                .body("id", not(hasItem(subFilterId)));

        // Delete the subfilter
        given()
                .when()
                .delete("/subFilter/{id}", subFilterId)
                .then()
                .statusCode(204);

        // Verify deletion
        given()
                .when()
                .get("/subFilter/id/{id}", subFilterId)
                .then()
                .statusCode(404);
    }

    // TEST 6: SUBFILTER VALIDATION

    @Test
    public void testInvalidSubFilter() {

        // Create a valid subfilter
        int subFilterId = given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "name", "Soccer",
                        "baseId", 0
                ))
                .when()
                .post("/subFilter")
                .then()
                .statusCode(201)
                .extract().path("id");

        // Attempt to assign an invalid main filter
        given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "name", "Invalid",
                        "baseId", 9
                ))
                .when()
                .put("/subFilter/{id}", subFilterId)
                .then()
                .statusCode(400);

        // Attempt to assign an empty name
        given()
                .contentType(ContentType.JSON)
                .body(Map.of("name", ""))
                .when()
                .patch("/subFilter/{id}", subFilterId)
                .then()
                .statusCode(400);

        // Verify that neither invalid update was saved
        given()
                .when()
                .get("/subFilter/id/{id}", subFilterId)
                .then()
                .statusCode(200)
                .body("name", equalTo("Soccer"))
                .body("baseId", equalTo(0));
    }

    // TEST 7: JOIN AND LEAVE RSVP PIN

    @Test
    public void testJoinAndLeaveRSVPin() {

        int creatorId = createUser();
        int userId = createUser();
        int pinId = createRSVPin(creatorId, 3);

        // Join the RSVP list
        given()
                .when()
                .post("/rsvpins/{pinId}/join/{userId}",
                        pinId, userId)
                .then()
                .statusCode(200)
                .body("currentParticipants", equalTo(1))
                .body("availableSpots", equalTo(2));

        // Verify that the user is on the list
        given()
                .when()
                .get("/rsvpins/{id}/participants", pinId)
                .then()
                .statusCode(200)
                .body("$", hasItem(userId));

        // Verify RSVP status
        given()
                .when()
                .get("/rsvpins/{pinId}/check/{userId}",
                        pinId, userId)
                .then()
                .statusCode(200)
                .body(equalTo("true"));

        // Leave the RSVP list
        given()
                .when()
                .delete("/rsvpins/{pinId}/leave/{userId}",
                        pinId, userId)
                .then()
                .statusCode(200)
                .body("currentParticipants", equalTo(0))
                .body("availableSpots", equalTo(3));

        // Verify that the user was removed
        given()
                .when()
                .get("/rsvpins/{id}/participants", pinId)
                .then()
                .statusCode(200)
                .body("$", not(hasItem(userId)));

        // Verify that the RSVP status changed
        given()
                .when()
                .get("/rsvpins/{pinId}/check/{userId}",
                        pinId, userId)
                .then()
                .statusCode(200)
                .body(equalTo("false"));
    }

    // TEST 8: RSVP CAPACITY AND DUPLICATE PREVENTION

    @Test
    public void testRSVPinCapacity() {

        int creatorId = createUser();
        int firstUser = createUser();
        int secondUser = createUser();

        int pinId = createRSVPin(creatorId, 1);

        // Fill the RSVP list
        given()
                .when()
                .post("/rsvpins/{pinId}/join/{userId}",
                        pinId, firstUser)
                .then()
                .statusCode(200)
                .body("currentParticipants", equalTo(1))
                .body("availableSpots", equalTo(0))
                .body("full", equalTo(true));

        // Reject duplicate RSVP
        given()
                .when()
                .post("/rsvpins/{pinId}/join/{userId}",
                        pinId, firstUser)
                .then()
                .statusCode(409);

        // Reject another user because the list is full
        given()
                .when()
                .post("/rsvpins/{pinId}/join/{userId}",
                        pinId, secondUser)
                .then()
                .statusCode(409);

        // Verify that rejected requests changed nothing
        given()
                .when()
                .get("/rsvpins/{id}", pinId)
                .then()
                .statusCode(200)
                .body("currentParticipants", equalTo(1))
                .body("participantIds", hasItem(firstUser))
                .body("participantIds",
                        not(hasItem(secondUser)));

        // Increase the capacity as the creator
        given()
                .queryParam("requesterId", creatorId)
                .when()
                .patch("/rsvpins/{id}/capacity/2", pinId)
                .then()
                .statusCode(200)
                .body("maxParticipants", equalTo(2))
                .body("availableSpots", equalTo(1));

        // The second user can now join
        given()
                .when()
                .post("/rsvpins/{pinId}/join/{userId}",
                        pinId, secondUser)
                .then()
                .statusCode(200)
                .body("currentParticipants", equalTo(2))
                .body("availableSpots", equalTo(0));
    }
}
