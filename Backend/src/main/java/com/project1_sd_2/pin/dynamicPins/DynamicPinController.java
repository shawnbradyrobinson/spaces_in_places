package com.project1_sd_2.pin.dynamicPins;

import java.time.LocalDateTime;
import java.util.List;
import com.project1_sd_2.notes.*;
import com.project1_sd_2.user.*;
import com.project1_sd_2.dynamicPins.lobby.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
public class DynamicPinController {

    @Autowired
    DynamicPinRepository dynamicPinRepository;

    @Autowired      // Get access to the note files
    NoteController noteController;

    @Autowired      // Get access to the lobby files
    LobbyController lobbyController;

    private static final String success = "{\"message\":\"success\"}";
    private static final String failureBodyEmpty = "{\"message\":\"failure\", \"Reason\":\"DynamicPin Post Body is empty (null)\"}";
    private static final String failureExpirationTimePastCurrent = "{\"message\":\"failure\", \"Reason\":\"Expiration time is already past current time\"}";
    private static final String failureNoteBodyEmpty = "{\"message\":\"failure\", \"Reason\":\"Note Body is empty (null)\"}";
    private static final String failureUserBodyEmpty = "{\"message\":\"failure\", \"Reason\":\"User Body is empty (null)\"}";
    private static final String failureLobbyBodyEmpty = "{\"message\":\"failure\", \"Reason\":\"Lobby Body is empty (null)\"}";
    private static final String failureFromNotePost = "{\"message\":\"failure\", \"Reason\":\"Note Post Request returned failure\"}";
    private static final String failureFromLobbyPost = "{\"message\":\"failure\", \"Reason\":\"Lobby Post Request returned failure\"}";
    private static final String failureFromNoteDelete = "{\"message\":\"failure\", \"Reason\":\"Note Delete returned failure\"}";
    private static final String failure = "{\"message\":\"failure\"}";
    @Autowired
    private NoteRepository noteRepository;


    // Get all Dynamic Pins
    @GetMapping(path = "/dynamicPins")
    List<DynamicPin> getAllPins() {
        return dynamicPinRepository.findAll();
    }


    // Get Dynamic Pin by its ID
    @GetMapping(path = "/dynamicPins/{id}")
    DynamicPin getDynamicPin_Id(@PathVariable int id) {
        return dynamicPinRepository.findById(id);
    }


    // Get Dynamic Pin(s) by userId
    // Probably not needed by cool to have (assuming it works)
    @GetMapping(path = "/dynamicPins/userId/{userId}")
    List<DynamicPin> getAllDynamicPin_userId(@PathVariable int userId) {
        return dynamicPinRepository.findByUserId(userId);
    }


    /**
     * Syntax of Body Response:
     *  {
     *      "dynPinName":   "String",
     *      "dynPinLong":   "Double",
     *      "dynPinLat":    "Double",
     *      "duration":  "Double",
     *      "note":
     *      {
     *          "note": "String",
     *          "user": { "id": int}
     *      }
     *  }
     * @param dPin Above is the required JSON body for the RequestBody dPin parameter
     * @return returns a dynamicPin
     */
    // Create a Dynamic Pin
    @PostMapping(path = "/dynamicPins")
    String createDynamicPin(@RequestBody DynamicPin dPin) {
        if (dPin == null) { return failureBodyEmpty; }  // Body is empty

        LocalDateTime expirationTime = changeTime(LocalDateTime.now(), dPin.getDuration());
        if (LocalDateTime.now().isAfter(expirationTime)) { return failureExpirationTimePastCurrent; }

        Note note = dPin.getNote(); // get note out of dPin object.
        if (note == null) { return failureNoteBodyEmpty; }
        User user = note.getUser(); // Get user object out of note
        if (user == null) { return failureUserBodyEmpty; }

        String noteString = noteController.createNote(note);    // createNote returns a success or failure string
        if (!noteString.equals(success)) { return noteString; }

//        Lobby lobby = dPin.getLobby();
//        if (lobby == null) { return failureLobbyBodyEmpty; }
//        String lobbyString = lobbyController.createLobby(lobby);
//        if (!lobbyString.equals(success)) { return lobbyString; }

        // Default title = Name + Dynamic Pin   i.e.   Isaiah's Dynamic Pin
//        if(lobby.getTitle() == null) { lobby.setTitle(dPin.getNote().getUser().getName() + "'s Dynamic Pin"); }

        dPin.setExpirationTime(expirationTime);
        dPin.setNote(note);
        dPin.setUser(note.getUser());
//        dPin.setLobby(lobby);

        dynamicPinRepository.save(dPin);
        return success;
    }


    // Change a DynamicPin
    @PutMapping(path = "/dynamicPins/{id}")
    DynamicPin updateDynamicPin(@PathVariable int id, @RequestBody DynamicPin newDynPin) {
        DynamicPin dynPin = dynamicPinRepository.findById(id);
        if (dynPin == null) { return null; }

        // dynPin.setExpirationTime(newDynPin.getExpirationTime());
        // IMPORTANT: USE OLD EXPIRATION TIME AS A BASE. NEW EXPIRATION TIME IS CHANGING THE OLD EXPIRATION TIME
        LocalDateTime newExpTime = changeTime(dynPin.getExpirationTime(), newDynPin.getDuration());
        if (LocalDateTime.now().isAfter(newExpTime)) { return /*failureExpirationTimePastCurrent*/ null; }

        dynPin.setExpirationTime(newExpTime);   // Save the expiration time
        dynPin.setDynPinName(newDynPin.getDynPinName());
        dynPin.setDynPinLong(newDynPin.getDynPinLong());
        dynPin.setDynPinLat(newDynPin.getDynPinLat());
        dynPin.setDuration(newDynPin.getDuration());

        dynamicPinRepository.save(dynPin);
        return dynPin;
    }


    // Delete a Dynamic Pin
    @DeleteMapping(path = "/dynamicPins/{id}")
    String deleteDynamicPin(@PathVariable int id) {

        String noteString;
        // Delete Note
        DynamicPin dPin = dynamicPinRepository.findById(id);
        Note note = noteRepository.findById(dPin.getNote().getId());
        noteString = noteController.deleteNote(note.getId());   // Use Delete Note method to delete notes recursively
        if (!noteString.equals(success)) { return failureFromNoteDelete; }

        // TODO: Delete Lobby's
            // TODO: Make Lobby
            // TODO: Delete LobbyParticipants
                // TODO: Make LobbyParticipants
            // TODO: Delete Chats
                // TODO: Make Chats

        dynamicPinRepository.deleteById(id);
        return success;
    }


    // Change only Title (pinName)
    @PatchMapping(path = "/dynamicPins/{id}/pinName/{pinName}")
    DynamicPin patchDynamicPinName(@PathVariable int id, @PathVariable String pinName) {
        DynamicPin dynPin = dynamicPinRepository.findById(id);
        dynPin.setDynPinName(pinName);

        dynamicPinRepository.save(dynPin);
        return dynPin;
    }


    // Change only Longitude (pinLong)
    @PatchMapping(path = "/dynamicPins/{id}/pinLong/{pinLong}")
    DynamicPin patchDynamicPinLong(@PathVariable int id, @PathVariable double pinLong) {
        DynamicPin dynPin = dynamicPinRepository.findById(id);
        dynPin.setDynPinLong(pinLong);

        dynamicPinRepository.save(dynPin);
        return dynPin;
    }


    // Change only Latitude (pinLat)
    @PatchMapping(path = "/dynamicPins/{id}/pinLat/{pinLat}")
    DynamicPin patchDynamicPinLat(@PathVariable int id, @PathVariable double pinLat) {
        DynamicPin dynPin = dynamicPinRepository.findById(id);
        dynPin.setDynPinLat(pinLat);

        dynamicPinRepository.save(dynPin);
        return dynPin;
    }


    // Change only Expiration Time
    // Enter as decimal time i.e.  2.75 = 2 - 3/4 hours
    // IMPORTANT: USE OLD EXPIRATION TIME AS A BASE. NEW EXPIRATION TIME IS CHANGING THE OLD EXPIRATION TIME
        // i.e. oldExpirationTime +/- offset
    @PatchMapping(path = "/dynamicPins/{id}/expirationOffset/{expirationOffset}")
    DynamicPin patchDynamicPinExpirationOffset(@PathVariable int id, @PathVariable Double expirationOffset) {
        DynamicPin dynPin = dynamicPinRepository.findById(id);

        LocalDateTime newExpTime = changeTime(dynPin.getExpirationTime(), expirationOffset);
        if (LocalDateTime.now().isAfter(newExpTime)) { return null; }
        dynPin.setExpirationTime(newExpTime);

        dynamicPinRepository.save(dynPin);
        return dynPin;
    }


    // Change only Expiration Time
    // Enter as decimal time i.e.  2.75 = 2 - 3/4 hours
    // IMPORTANT: SETS A NEW EXPIRATION TIME BASED OFF CURRENT TIME. DOES NOT USE OLD EXPIRATION TIME
        // i.e. currentLocalTime +/- offset
    @PatchMapping(path = "/dynamicPins/{id}/expirationTime/{expirationTime}")
    DynamicPin patchDynamicPinExpirationTime(@PathVariable int id, @PathVariable Double expirationTime) {
        DynamicPin dynPin = dynamicPinRepository.findById(id);

        LocalDateTime newExpTime = changeTime(LocalDateTime.now(), expirationTime);
        if (LocalDateTime.now().isAfter(newExpTime)) { return null; }
        dynPin.setExpirationTime(newExpTime);

        dynamicPinRepository.save(dynPin);
        return dynPin;
    }


// Helper Methods.  Trying to make duration input easy for frontend
    /**
     * <br>Enter some decimal. Positive to add. Negative to subtract.
     * <br>Whole number is hours. Decimal number is minutes (decimal time)
     * <br>EXAMPLE: 1.25 = 1:15 | 2.5 = 2:30 | 3.75 = 3:45
     * <br>NOTE: Value is rounded to nearest hundredth* i.e.
     * @param baseTime  Time to be modified.
     * @param duration  How much to modify baseTime by.
     * @return changedTime
     */
    // This method is purposefully longer than needed to make it easier to understand
    LocalDateTime changeTime(LocalDateTime baseTime, Double duration) {

        if (duration == null) { // Set expiration time for the last second of the year 9999. i.e. it doesn't expire
            return LocalDateTime.of(9999, 12, 31, 23, 59, 59);
        }

        LocalDateTime changedTime;
        int hours = (int) (double) duration; // get number of hours from input time     // Cast from Double to double, then double to int
        double minutes = ( (duration - hours) * 100);  // Get decimal part of duration (minutes)
        minutes *= 0.6;    // Change scale from [0:100] to [0:60]
        minutes += (hours * 60);    // Get total time in minutes
        minutes = Math.round(minutes);

        changedTime = baseTime.plusMinutes((int)minutes);

        return changedTime;
    }

}
