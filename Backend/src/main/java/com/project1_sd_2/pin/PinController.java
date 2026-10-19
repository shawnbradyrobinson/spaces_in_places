package com.project1_sd_2.pin;

import java.time.LocalDateTime;
import java.util.List;

import com.project1_sd_2.notes.Note;
import com.project1_sd_2.notes.NoteController;
import com.project1_sd_2.notes.NoteRepository;
import com.project1_sd_2.pin.dynamicPins.DynamicPin;
import com.project1_sd_2.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * Handles requests involving pins.
 */
@RestController
public class PinController {

    @Autowired
    PinRepository pinRepository;

    @Autowired
    NoteRepository noteRepository;

    @Autowired
    NoteController noteController;

//    private static final String success = "{\"message\":\"success\"}";
    private static final String failureBodyEmpty = "{\"message\":\"failure\", \"Reason\":\"DynamicPin Post Body is empty (null)\"}";
    private static final String failureExpirationTimePastCurrent = "{\"message\":\"failure\", \"Reason\":\"Expiration time is already past current time\"}";
    private static final String failureNoteBodyEmpty = "{\"message\":\"failure\", \"Reason\":\"Note Body is empty (null)\"}";
    private static final String failureUserBodyEmpty = "{\"message\":\"failure\", \"Reason\":\"User Body is empty (null)\"}";
    private static final String failureLobbyBodyEmpty = "{\"message\":\"failure\", \"Reason\":\"Lobby Body is empty (null)\"}";
    private static final String failureFromNotePost = "{\"message\":\"failure\", \"Reason\":\"Note Post Request returned failure\"}";
    private static final String failureFromLobbyPost = "{\"message\":\"failure\", \"Reason\":\"Lobby Post Request returned failure\"}";
    private static final String failureFromNoteDelete = "{\"message\":\"failure\", \"Reason\":\"Note Delete returned failure\"}";
//    private static final String failure = "{\"message\":\"failure\"}";

    private static final String success = "{\"message\":\"success\"}";
    private static final String failure = "{\"message\":\"failure\"}";

    // Get all pins
    @GetMapping(path = "/pins")
    List<Pin> getAllPins() {
        return pinRepository.findAll();
    }


    // Get a specific pin
    @GetMapping(path = "/pins/{id}")
    Pin getPinById(@PathVariable int id) {
        return pinRepository.findById(id);
    }


    // Get a pin by userId
    @GetMapping(path = "/pins/userId{userId}")
    List<Pin> getPinsByUserId(@PathVariable int userId) {
        return pinRepository.findByUserId(userId);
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
     * @param pin Above is the required JSON body for the RequestBody dPin parameter
     * @return returns a dynamicPin
     */
    // Create a Dynamic Pin
    // Create a pin
    @PostMapping(path = "/pins")
    Pin createPin(@RequestBody Pin pin) {

        // Old Code
//        if (pin == null) {
//            return null;
//        }
//
//        pinRepository.save(pin);
//
//        return pin;

        // New Code
        if (pin == null) { return /*failureBodyEmpty*/ null; }  // Body is empty

        LocalDateTime expirationTime = changeTime(LocalDateTime.now(), pin.getDuration());
        if (LocalDateTime.now().isAfter(expirationTime)) { return /*failureExpirationTimePastCurrent*/ null; }

        Note note = pin.getNote(); // get note out of dPin object.
        if (note == null) { return /*failureNoteBodyEmpty*/ null; }
        User user = note.getUser(); // Get user object out of note
        if (user == null) { return /*failureUserBodyEmpty*/ null; }

        String noteString = noteController.createNote(note);    // createNote returns a success or failure string
        if (!noteString.equals(success)) { return /*noteString*/ null; }

        pin.setExpirationTime(expirationTime);
        pin.setNote(note);
        pin.setUser(note.getUser());

        pinRepository.save(pin);
        return /*success*/ pin;
    }


    // Update a pin
    @PutMapping(path = "/pins/{id}")
    Pin updatePin(@PathVariable int id, @RequestBody Pin request) {

        Pin pin = pinRepository.findById(id);

        // Old Code
//        if (pin == null) {
//            return null;
//        }
//
//        pin.setPinName(request.getPinName());
//        pin.setPinLong(request.getPinLong());
//        pin.setPinLat(request.getPinLat());
//        pin.setUserId(request.getUserId());
//        pin.setNoteParentId(request.getNoteParentId());
//        pin.setFilterId(request.getFilterId());
//
//        pinRepository.save(pin);
//
//        return pinRepository.findById(id);

        // New Code
        if (pin == null) { return null; }

        // pin.setExpirationTime(request.getExpirationTime());
        // IMPORTANT: USE OLD EXPIRATION TIME AS A BASE. NEW EXPIRATION TIME IS CHANGING THE OLD EXPIRATION TIME
        LocalDateTime newExpTime = changeTime(pin.getExpirationTime(), request.getDuration());
        if (LocalDateTime.now().isAfter(newExpTime)) { return /*failureExpirationTimePastCurrent*/ null; }

        pin.setExpirationTime(newExpTime);   // Save the expiration time
        pin.setPinName(request.getPinName());
        pin.setPinLong(request.getPinLong());
        pin.setPinLat(request.getPinLat());
        pin.setDuration(request.getDuration());

        pinRepository.save(pin);
        return pin;
    }


    // Delete a pin
    @DeleteMapping(path = "/pins/{id}")
    String deletePin(@PathVariable int id) {

        Pin pin = pinRepository.findById(id);

        // Old Code
//        if (pin == null) {
//            return failure;
//        }
//
//        pinRepository.deleteById(id);
//
//        return success;

        // New Code
        // Delete Note
        String noteString;
        Note note = noteRepository.findById(pin.getNote().getId());
        noteString = noteController.deleteNote(note.getId());   // Use Delete Note method to delete notes recursively
        if (!noteString.equals(success)) { return failureFromNoteDelete; }

        // Delete Pin
        pinRepository.deleteById(id);
        return success;
    }


    // New Code
    // Change only Title (pinName)
    @PatchMapping(path = "/pins/{id}/pinName/{pinName}")
    Pin patchPinName(@PathVariable int id, @PathVariable String pinName) {
        Pin pin  = pinRepository.findById(id);
        pin.setPinName(pinName);

        pinRepository.save(pin);
        return pin;
    }


    // Change only Longitude (pinLong)
    @PatchMapping(path = "/pins/{id}/pinLong/{pinLong}")
    Pin patchPinLong(@PathVariable int id, @PathVariable double pinLong) {
        Pin pin = pinRepository.findById(id);
        pin.setPinLong(pinLong);

        pinRepository.save(pin);
        return pin;
    }


    // Change only Latitude (pinLat)
    @PatchMapping(path = "/pins/{id}/pinLat/{pinLat}")
    Pin patchPinLat(@PathVariable int id, @PathVariable double pinLat) {
        Pin pin = pinRepository.findById(id);
        pin.setPinLat(pinLat);

        pinRepository.save(pin);
        return pin;
    }


    // Change only Expiration Time
    // Enter as decimal time i.e.  2.75 = 2 - 3/4 hours
    // IMPORTANT: USE OLD EXPIRATION TIME AS A BASE. NEW EXPIRATION TIME IS CHANGING THE OLD EXPIRATION TIME
    // i.e. oldExpirationTime +/- offset
    @PatchMapping(path = "/pins/{id}/expirationOffset/{expirationOffset}")
    Pin pathPinExpirationOffset(@PathVariable int id, @PathVariable Double expirationOffset) {
        Pin pin = pinRepository.findById(id);

        LocalDateTime newExpTime = changeTime(pin.getExpirationTime(), expirationOffset);
        if (LocalDateTime.now().isAfter(newExpTime)) { return null; }
        pin.setExpirationTime(newExpTime);

        pinRepository.save(pin);
        return pin;
    }


    // Change only Expiration Time
    // Enter as decimal time i.e.  2.75 = 2 - 3/4 hours
    // IMPORTANT: SETS A NEW EXPIRATION TIME BASED OFF CURRENT TIME. DOES NOT USE OLD EXPIRATION TIME
    // i.e. currentLocalTime +/- offset
    @PatchMapping(path = "/pins/{id}/expirationTime/{expirationTime}")
    Pin patchPinExpirationTime(@PathVariable int id, @PathVariable Double expirationTime) {
        Pin pin = pinRepository.findById(id);

        LocalDateTime newExpTime = changeTime(LocalDateTime.now(), expirationTime);
        if (LocalDateTime.now().isAfter(newExpTime)) { return null; }
        pin.setExpirationTime(newExpTime);

        pinRepository.save(pin);
        return pin;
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