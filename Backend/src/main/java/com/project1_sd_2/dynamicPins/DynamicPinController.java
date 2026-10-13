package com.project1_sd_2.dynamicPins;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
public class DynamicPinController {

    @Autowired
    DynamicPinRepository dynamicPinRepository;

    private static final String success = "{\"message\":\"success\"}";
    private static final String failureBodyEmpty = "{\"message\":\"failure\", \"Reason\":\"DynamicPin Post Body is empty (null)\"}";
    private static final String failureExpirationTimePastCurrent = "{\"message\":\"failure\", \"Reason\":\"Expiration time is already past current time\"}";
    private static final String failure = "{\"message\":\"failure\"}";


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


    // Create a Dynamic Pin
    @PostMapping(path = "/dynamicPins")
    String createDynamicPin(@RequestBody DynamicPin dPin) {
        if (dPin == null) { return failureBodyEmpty; }  // Body is empty

        LocalDateTime expirationTime = LocalDateTime.now();                 // Get current time
        expirationTime = changeTime(expirationTime, dPin.getDuration());    // Current Time + Duration = Expiration Time
        dPin.setExpirationTime(expirationTime);                             // Save the expiration time
        if (LocalDateTime.now().isAfter(expirationTime)) { return failureExpirationTimePastCurrent; }

        // Call method to post a note here and save rootNote into dynamicPin?
          // Would need to import classes for notes
          // Something like this:
            // Note note;
            // createNote(note);
            // dPin.rootNoteId = note.getId();

        // noteRepository.save(note);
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
        LocalDateTime newExpTime;
        newExpTime = changeTime(dynPin.getExpirationTime(), newDynPin.getDuration());
        if (LocalDateTime.now().isAfter(newExpTime)) { return /*failureExpirationTimePastCurrent*/ null; }

        dynPin.setExpirationTime(newExpTime);   // Save the expiration time
        dynPin.setDynPinName(newDynPin.getDynPinName());
        dynPin.setDynPinLong(newDynPin.getDynPinLong());
        dynPin.setDynPinLat(newDynPin.getDynPinLat());
        dynPin.setRootNoteId(newDynPin.getRootNoteId());
        dynPin.setDuration(newDynPin.getDuration());

        dynamicPinRepository.save(dynPin);
        return dynPin;
    }


    // Delete a Dynamic Pin
    @DeleteMapping(path = "/dynamicPins/{id}")
    void deleteDynamicPin(@PathVariable int id) {

        // TODO: Delete Root Note
        // TODO: Delete Lobbys
            // TODO: Make Lobby
            // TODO: Delete LobbyParticipants
                // TODO: Make LobbyParticipants
            // TODO: Delete Chats
                // TODO: Make Chats

        dynamicPinRepository.deleteById(id);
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
        dynamicPinRepository.save(dynPin);
        return dynPin;
    }


    // Change only rootNoteId
    @PatchMapping(path = "/dynamicPins/{id}/rootNoteId/{rootNoteId}")
    DynamicPin patchDynamicPinRootNoteId(@PathVariable int id, @PathVariable int rootNoteId) {
        DynamicPin dynPin = dynamicPinRepository.findById(id);
        dynPin.setRootNoteId(rootNoteId);

        dynamicPinRepository.save(dynPin);
        return dynPin;
    }


    // Change only Expiration Time
    // Enter as decimal time i.e.  2.75 = 2 - 3/4 hours
    // IMPORTANT: USE OLD EXPIRATION TIME AS A BASE. NEW EXPIRATION TIME IS CHANGING THE OLD EXPIRATION TIME
        // i.e. oldExpirationTime +/- offset
    @PatchMapping(path = "/dynamicPins/{id}/expirationOffset/{expirationOffset}")
    DynamicPin patchDynamicPinExpirationOffset(@PathVariable int id, @PathVariable double expirationOffset) {
        DynamicPin dynPin = dynamicPinRepository.findById(id);

        LocalDateTime newExpTime;
        newExpTime = changeTime(dynPin.getExpirationTime(), expirationOffset);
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
    DynamicPin patchDynamicPinExpirationTime(@PathVariable int id, @PathVariable double expirationTime) {
        DynamicPin dynPin = dynamicPinRepository.findById(id);

        LocalDateTime newExpTime;
        newExpTime = changeTime(dynPin.getExpirationTime(), expirationTime);
        if (LocalDateTime.now().isAfter(newExpTime)) { return null; }
        dynPin.setExpirationTime(newExpTime);

        dynamicPinRepository.save(dynPin);
        return dynPin;
    }


// Helper Methods.  Trying to make duration input easy for frontend
    /**
     * @param baseTime  Time to be modified.
     * @param duration  How much to modify baseTime by.
     * <br>Enter some decimal. Positive to add. Negative to subtract.
     * <br>Whole number is hours. Decimal number is minutes (decimal time)
     * <br>EXAMPLE: 1.25 = 1:15 | 2.5 = 2:30 | 3.75 = 3:45
     * <br>NOTE: Values two digits past the decimal are ignored i.e. ##.##xxx...
     * @return changedTime
     */
    LocalDateTime changeTime(LocalDateTime baseTime, double duration) {
        LocalDateTime changedTime;
        int hours = (int) duration; // get whole number from duration
        double minutes = (duration - hours) * 100;  // Get fractional part
        minutes = minutes * 0.6;    // Change scale from [0:100] to [0:60]

        changedTime = baseTime.plusHours(hours);
        changedTime = baseTime.plusMinutes((int)minutes);

        return changedTime;
    }

}
