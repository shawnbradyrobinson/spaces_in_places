package com.project1_sd_2.pin.dynamicPins;

import java.time.LocalDateTime;
import java.util.List;
import com.project1_sd_2.notes.*;
import com.project1_sd_2.user.*;
import com.project1_sd_2.pin.dynamicPins.lobby.*;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/**
 * Class Used for controlling functionality of a Dynamic Pin
 * @author Isaiah Pridie
 */

@RestController
public class DynamicPinController {
    // No inheritance here
        // Most methods for dynamic pins can already use the methods in PinController.java
        // Inherited methods would use pinRepository instead of dynamicPinRepository --> problems

    @Autowired
    private DynamicPinRepository dynamicPinRepository;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private NoteController noteController;

    @Autowired
    private LobbyRepository lobbyRepository;

    @Autowired
    private LobbyController lobbyController;


    private static final String failureBodyEmpty = "{\"message\":\"failure\", \"Reason\":\"DynamicPin Post Body is empty (null)\"}";
    private static final String failureExpirationTimePastCurrent = "{\"message\":\"failure\", \"Reason\":\"Expiration time is already past current time\"}";
    private static final String failureNoteBodyEmpty = "{\"message\":\"failure\", \"Reason\":\"Note Body is empty (null)\"}";
    private static final String failureUserBodyEmpty = "{\"message\":\"failure\", \"Reason\":\"User Body is empty (null)\"}";
    private static final String failureLobbyBodyEmpty = "{\"message\":\"failure\", \"Reason\":\"Lobby Body is empty (null)\"}";
    private static final String failureFromNotePost = "{\"message\":\"failure\", \"Reason\":\"Note Post Request returned failure\"}";
    private static final String failureFromLobbyPost = "{\"message\":\"failure\", \"Reason\":\"Lobby Post Request returned failure\"}";
    private static final String failure = "{\"message\":\"failure\"}";
    private static final String failureFromNoteDelete = "{\"message\":\"failure\", \"Reason\":\"Note Delete returned failure\"}";
    private static final String failureFromPinDelete = "{\"message\":\"failure\", \"Reason\":\"The entered pin ID does not belong to a pin\"}";
    private static final String success = "{\"message\":\"success\"}";
    private static final String failureFromPinDelete_NoteDNE = "{\"message\":\"failure\", \"Reason\":\"The Note to delete does not exist\"}";
    private static final String failureFromPinDelete_LobbyDNE = "{\"message\":\"failure\", \"Reason\":\"The Lobby to delete does not exist\"}";



    private static final LocalDateTime MAX_TIME = LocalDateTime.of(9999, 12, 31, 23, 59, 59);


    // TODO: Look into creating GET methods with optional variable parameters to get all or one type of Pin
    /**
     * Get ALL dynamic pins.
     * @return A list of DynamicPin objects
     */
    @GetMapping(path = "/dynamicPins")
    List<DynamicPin> getAllPins() {
        return dynamicPinRepository.findAll();
    }


    /**
     * <br>Create New Dynamic Pin
     * <br>Syntax of Body Response:
     * <br>     {                                   <ul>
     *              "PinName:    "String",
     * <br>         "Pin_Long":  Double,
     * <br>         "Pin_Lat":   Double,
     * <br>         "Duration":  Double,
     * <br>         "Note": {                       <ul>
     *                  "note":     "String",
     * <br>             "user": { "id": "int" }
     * </ul>        }
     * <br>         "Lobby": {                      <ul>
     *                  "Capacity":    "int",
     * <br>             "Title":       "String",
     * <br>             "InviteOnly":  "Boolean"
     * </ul>        }
     * </ul>    }
     * @param dPin JSON Request body for a DynamicPin
     * @return returns a dynamicPin
     */
    @Operation(summary = "Create a dynamic Pin")
    @Transactional
    @PostMapping(path = "/dynamicPins")
    DynamicPin createDynamicPin(@RequestBody DynamicPin dPin) {

        if (dPin == null) { return null; }  // failureBodyEmpty

        // Get and check duration
        LocalDateTime expirationTime = changeTime(LocalDateTime.now(), dPin.getDuration());
        if (LocalDateTime.now().isAfter(expirationTime)) { return null; }   // failureExpirationTimePastCurrent

        // Pull sub objects out of Pin Object
        Note note = dPin.getNote(); // Grab Note
        if (note == null) { return null; }  // failureNoteBodyEmpty
        User user = note.getUser(); // Grab User
        if (user == null) { return  null; } // failureUserBodyEmpty
        Lobby lobby = dPin.getLobby();  // Grab Lobby
        if (lobby == null) { return null; } // failureLobbyBodyEmpty

        // Put Received Note Object into new Note
        String noteString = noteController.createNote(note);    // createNote returns a success or failure string
        if (!noteString.equals(success)) { return null; }   // Return failure string from Note Post (noteString)

        user = note.getUser();  // Update user object

        // Assign Names for Pin and Lobby if not provided
        // Default Dynamic Pin title = Name + Dynamic Pin   i.e. Isaiah's Dynamic Pin
        if (dPin.getPinName() == null) { dPin.setPinName(user.getName() + "'s Dynamic Pin"); }

        // Default Lobby title = Name + Lobby   i.e.   Isaiah's Lobby
        if (lobby.getTitle() == null) { lobby.setTitle(user.getName() + "'s Lobby"); }

        // Put Received Lobby Object into new Lobby
        String lobbyString = lobbyController.createLobby(lobby);    // createLobby returns a success or failure string
        if (!lobbyString.equals(success)) { return null; }  // Return failure string from Lobby Post (lobbyString)

        dPin.setExpirationTime(expirationTime);
        dPin.setNote(note);
        dPin.setUser(note.getUser());
        dPin.setLobby(lobby);
        // lobby.setDynamicPin(dPin);   // Response is infinite recursion between the lobby and the dynamic pin //TODO: FIX ME

        dynamicPinRepository.save(dPin);
        return /*success*/ dPin;
    }// end post


    /**
     * Update Dynamic Pin
     * @param id Pin ID of the pin to be changed
     * @param newDynPin The new pin body
     * @return pin containing the new/changed values
     */
    @Operation(summary = "Update a Dynamic Pin")
    @Transactional
    @PutMapping(path = "/dynamicPins/{id}")
    DynamicPin updateDynamicPin(@PathVariable int id, @RequestBody DynamicPin newDynPin) {
        DynamicPin dynPin = dynamicPinRepository.findById(id);
        if (dynPin == null) { return null; }

        // dynPin.setExpirationTime(newDynPin.getExpirationTime());
        // IMPORTANT: USE OLD EXPIRATION TIME AS A BASE. NEW EXPIRATION TIME IS CHANGING THE OLD EXPIRATION TIME
        LocalDateTime newExpTime = changeTime(dynPin.getExpirationTime(), newDynPin.getDuration());
        if (LocalDateTime.now().isAfter(newExpTime)) { return /*failureExpirationTimePastCurrent*/ null; }

        dynPin.setExpirationTime(newExpTime);   // Save the expiration time
        dynPin.setPinName(newDynPin.getPinName());
        dynPin.setPinLong(newDynPin.getPinLong());
        dynPin.setPinLat(newDynPin.getPinLat());
        dynPin.setDuration(newDynPin.getDuration());
        // TODO: ? --> Lobby

        dynamicPinRepository.save(dynPin);
        return dynPin;
    }


    /**
     * Delete Dynamic Pin.
     * <br>Deletes a pin AND all notes created inside that pin.
     * <br>Note: This method is not reachable by frontend.
     * <br>  ↳ Frontend calls delete in PinController. If DynamicPin, call this method.
     * @param id Pin ID of the pin to delete
     * @return Success or Failure string
     */
    @Operation(summary = "Delete a Dynamic Pin - also removes users from and deletes the pin's activity")
    @Transactional
    public String deleteDynamicPin(@PathVariable int id) {

        // Get Dynamic Pin
        DynamicPin dPin = dynamicPinRepository.findById(id);
        if (dPin == null) { return failureFromPinDelete; }

        // Get Note
        Note note = noteRepository.findById(dPin.getNote().getId());
        if (note == null) { return failureFromPinDelete_NoteDNE; }

        // Get Lobby
        Lobby lobby = lobbyRepository.findById(dPin.getLobby().getId());
        if (lobby == null) { return failureFromPinDelete_LobbyDNE; }

        // Detach the relationship so SpringBoot/Hiberate doesn't bitch and moan (throw exceptions)
        lobby.setDynamicPin(null);
        dPin.setLobby(null);

        // Delete the DynamicPin
        dynamicPinRepository.delete(dPin);
        dynamicPinRepository.flush();

        // Delete Note
        String noteString;
        noteString = noteController.deleteNote(note.getId());   // Use Delete Note method to delete notes recursively
        if (!noteString.equals(success)) { return noteString; }

        // Delete Lobby
        String lobbyString;
        lobbyString = lobbyController.deleteLobby(lobby.getId());
        if (!lobbyString.equals(success)) { return lobbyString; }

        return success;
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
            return MAX_TIME;
        }

        // Convert duration into computable LocalDateTime format
        LocalDateTime changedTime;
        long hours = (long) (double) duration; // get number of hours from input time     // Cast from Double to double, then double to long int (need in case big time conversion to minutes)
        double minutes = ( (duration - hours) * 100);  // Get decimal part of duration (minutes)
        minutes *= 0.6;    // Change scale from [0:100] to [0:60]
        minutes += (hours * 60);    // Get total time in minutes
        minutes = Math.round(minutes);

        // Add duration to baseTime
        changedTime = baseTime.plusMinutes((long)minutes);

        // Ensure new time is at or below MAX_TIME
        if (changedTime.isAfter(MAX_TIME)) { return MAX_TIME; }

        return changedTime;
    }   // end changeTime

}
