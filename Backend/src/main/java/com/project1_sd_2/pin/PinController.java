
package com.project1_sd_2.pin;

import java.time.LocalDateTime;
import java.util.List;
import java.lang.String;

import com.project1_sd_2.notes.Note;
import com.project1_sd_2.notes.NoteController;
import com.project1_sd_2.notes.NoteRepository;
import com.project1_sd_2.pin.dynamicPins.DynamicPin;
import com.project1_sd_2.pin.dynamicPins.DynamicPinController;
import com.project1_sd_2.pin.dynamicPins.gamePin.GamePin;
import com.project1_sd_2.pin.dynamicPins.gamePin.GamePinController;
import com.project1_sd_2.user.User;
import com.project1_sd_2.savedPins.SavedPinNotificationService;
import com.project1_sd_2.notes.Note;
import com.project1_sd_2.notes.NoteController;
import com.project1_sd_2.notes.NoteRepository;
//import com.project1_sd_2.pin.dynamicPins.DynamicPin;
import com.project1_sd_2.user.User;

// Subfilter imports
import com.project1_sd_2.subfilter.SubFilter;
import com.project1_sd_2.subfilter.SubFilterRepository;

import com.project1_sd_2.user.photos.Photo;
import com.project1_sd_2.user.photos.PhotoRepository;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.web.bind.annotation.*;


/**
 * Handles requests involving pins.
 * @author Marian Eluszkiewicz
 * @author Isaiah Pridie
 */
@RestController
public class PinController {

    @Autowired
    private PinRepository pinRepository;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private NoteController noteController;

    @Autowired
    private DynamicPinController dynamicPinController;

    @Autowired
    private GamePinController gamePinController;

    @Autowired
    private SubFilterRepository subFilterRepository;

    @Autowired
    private SavedPinNotificationService savedPinNotificationService;


    //  private static final String success = "{\"message\":\"success\"}";
    //  private static final String failureBodyEmpty = "{\"message\":\"failure\", \"Reason\":\"DynamicPin Post Body is empty (null)\"}";
    //  private static final String failureExpirationTimePastCurrent = "{\"message\":\"failure\", \"Reason\":\"Expiration time is already past current time\"}";
    //  private static final String failureNoteBodyEmpty = "{\"message\":\"failure\", \"Reason\":\"Note Body is empty (null)\"}";
    //  private static final String failureUserBodyEmpty = "{\"message\":\"failure\", \"Reason\":\"User Body is empty (null)\"}";
    //  private static final String failureLobbyBodyEmpty = "{\"message\":\"failure\", \"Reason\":\"Lobby Body is empty (null)\"}";
    //  private static final String failureFromNotePost = "{\"message\":\"failure\", \"Reason\":\"Note Post Request returned failure\"}";
    //  private static final String failureFromLobbyPost = "{\"message\":\"failure\", \"Reason\":\"Lobby Post Request returned failure\"}";
    //  private static final String failureFromNoteDelete = "{\"message\":\"failure\", \"Reason\":\"Note Delete returned failure\"}";
    //  private static final String failure = "{\"message\":\"failure\"}";
    //  private static final String failure = "{\"message\":\"failure\"}";

    private static final String failureFromPinDelete = "{\"message\":\"failure\", \"Reason\":\"The entered pin ID does not belong to a pin\"}";
    private static final String success = "{\"message\":\"success\"}";


    private static final LocalDateTime MAX_TIME = LocalDateTime.of(9999, 12, 31, 23, 59, 59);
    @Autowired
    private PhotoRepository photoRepository;

    /**
     * Get ALL pins.
     * <br> Works for all pin types.
     * @return A list of Pin objects
     */
    @Operation(summary = "Get ALL pins")
    @GetMapping(path = "/pins")
    List<Pin> getAllPins() {
        return pinRepository.findAll();
    }


    /**
     * Get ALL non-expired pins
     * @return A list of pins that are not expired
     */
    @Operation(summary = "Get ALL non-expired pins")
    @GetMapping(path = "/pins/live")
    List<Pin> getAllNonExpiredPins() {
        return pinRepository.findByExpirationTimeAfter(LocalDateTime.now());
    }


    /**
     * Get a specific pin.
     * <br> Works for all pin types.
     * @param id Pin ID of the pin to retrieve
     * @return Pin
     */
    @Operation(summary = "Get a specific pin")
    @GetMapping(path = "/pins/{id}")
    Pin getPinById(@PathVariable int id) {
        return pinRepository.findById(id);
    }

    /**
     * Get a Pin(s) by userID.
     * <br> Works for all pin types.
     * @param userId The ID
     * @return List of Pin Objects. Returns null if no pin exists
     */
    @Operation(summary = "Get a Pin(s) by userID")
    @GetMapping(path = "/pins/userId/{userId}")
    List<Pin> getPinsByUserId(@PathVariable int userId) {
        return pinRepository.findByUser_Id(userId);
    }

    /**
     * <br>Create New Pin
     * <br>Syntax of Body Response:
     * <br>     {                               <ul>
     *              "PinName":   "String",
     * <br>         "Pin_Long":  Double,
     * <br>         "Pin_Lat":   Double,
     * <br>         "Duration":  Double,
     * <br>         "filterId":  int,           // [1:4]
     * <br>         "subFilter": int,
     * <br>         "Note":
     * <br>         {
     *                  "note":  "String",
     * <br>             "user": { "id": int }
     * <br>         },                          </ul>
     *              "Photo": { "photoData": byteArray }
     * <br>     }                               </ul>
     * @param pin JSON Request body for a Pin
     * @return A new Pin
     */
    @Operation(summary = "Create New Pin")
    @Transactional
    @PostMapping(path = "/pins")
    public Pin createPin(@RequestBody Pin pin) {

        if (pin == null) { return /*failureBodyEmpty*/ null; }

        LocalDateTime expirationTime = changeTime(LocalDateTime.now(), pin.getDuration());
        if (LocalDateTime.now().isAfter(expirationTime)) { return /*failureExpirationTimePastCurrent*/ null; }

        Note note = pin.getNote();
        if (note == null) { return /*failureNoteBodyEmpty*/ null; }
        User user = note.getUser();
        if (user == null) { return /*failureUserBodyEmpty*/ null; }

        // Attach subfilter if the frontend provided one
        if (pin.getSubFilterId() != null) {
            pin.setSubFilter(findSubFilter(
                    pin.getSubFilterId(),
                    pin.getFilterId()
            ));
        }

        String noteString = noteController.createNote(note);
        if (!noteString.equals(success)) { return /*noteString*/ null; }

        pin.setExpirationTime(expirationTime);
        pin.setNote(note);
        pin.setUser(note.getUser());

        pinRepository.save(pin);
        return /*success*/ pin;
    }

    /**
     * Update Pin
     * @param id Pin ID of the pin to be changed
     * @param request The new pin body
     * @return pin containing the new/changed values
     */
    @Operation(summary = "Update Pin")
    @Transactional
    @PutMapping(path = "/pins/{id}")
    Pin updatePin(@PathVariable int id, @RequestBody Pin request) {

        Pin pin = pinRepository.findById(id);
        if (pin == null) { return null; }
        if (request == null) { return null; }

        // pin.setExpirationTime(request.getExpirationTime());
        // IMPORTANT: USE OLD EXPIRATION TIME AS A BASE. NEW EXPIRATION TIME IS CHANGING THE OLD EXPIRATION TIME
        LocalDateTime newExpTime = changeTime(pin.getExpirationTime(), request.getDuration());
        if (LocalDateTime.now().isAfter(newExpTime)) { return /*failureExpirationTimePastCurrent*/ null; }

        // Update subfilter if a valid id is provided
        if (request.getSubFilterId() != null) {
            pin.setSubFilter(findSubFilter(
                    request.getSubFilterId(),
                    pin.getFilterId()
            ));
        }

        pin.setExpirationTime(newExpTime);
        pin.setPinName(request.getPinName());
        pin.setPinLong(request.getPinLong());
        pin.setPinLat(request.getPinLat());
        pin.setDuration(request.getDuration());

        pinRepository.save(pin);
        return pin;
    }

    /**
     * Delete Pin
     * Deletes a pin AND all notes created inside that pin.
     * @param id Pin ID of the pin to delete
     * @return Success or Failure string
     */
    @Transactional
    @Operation(summary = "Delete Pin")
    @DeleteMapping(path = "/pins/{id}")
    // @Transactional
    public String deletePin(@PathVariable int id) {

        Pin pin = pinRepository.findById(id);
        if (pin == null) { return failureFromPinDelete; }

        // Archive saved copies before deleting the original pin
        savedPinNotificationService.archiveDeletedPin(id);

        // https://www.w3schools.com/java/ref_keyword_instanceof.asp
        // If pin is actually a Dynamic Pin, make sure it goes to correct delete method
        if (pin instanceof DynamicPin) {
            if (pin instanceof GamePin) {
                return gamePinController.deleteGamePin(id); // Return String
            } else {
                return dynamicPinController.deleteDynamicPin(id);
            }
        }
        // Get Note
        Note note = noteRepository.findById(pin.getNote().getId());

        // Deletion order matters. Cannot delete an object that is held by another object. Delete top object (pin) first

        // Delete Pin
        pinRepository.deleteById(id);
        pinRepository.flush();

        // Delete Note
        String noteString;
        noteString = noteController.deleteNote(note.getId());
        if (!noteString.equals(success))
            {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Could not delete pin note"
                );
            }

        return success;
    }

    /**
     * Change Pin Title
     * @param id Pin ID of the pin to be changed
     * @param pinName The new name of the pin
     * @return pin containing the new pin name
     */
    @Operation(summary = "Change Pin Title")
    @PatchMapping(path = "/pins/{id}/pinName/{pinName}")
    Pin patchPinName(@PathVariable int id, @PathVariable String pinName) {
        Pin pin = pinRepository.findById(id);
        if (pin == null) { return null; }

        pin.setPinName(pinName);
        pinRepository.save(pin);
        return pin;
    }

    /**
     * Change Pin Longitude
     * @param id Pin ID of the pin to be changed
     * @param pinLong The new Pin Longitude
     * @return pin containing new Longitude
     */
    @Operation(summary = "Change Pin Longitude")
    @PatchMapping(path = "/pins/{id}/pinLong/{pinLong}")
    Pin patchPinLong(@PathVariable int id, @PathVariable double pinLong) {
        Pin pin = pinRepository.findById(id);
        if (pin == null) { return null; }

        pin.setPinLong(pinLong);
        pinRepository.save(pin);
        return pin;
    }

    /**
     * Change Pin Latitude
     * @param id Pin ID of the pin to be changed
     * @param pinLat The new Pin Latitude
     * @return pin containing new latitude
     */
    @Operation(summary = "Change Pin Latitude")
    @PatchMapping(path = "/pins/{id}/pinLat/{pinLat}")
    Pin patchPinLat(@PathVariable int id, @PathVariable double pinLat) {
        Pin pin = pinRepository.findById(id);
        if (pin == null) { return null; }

        pin.setPinLat(pinLat);
        pinRepository.save(pin);
        return pin;
    }

    /**
     * Change Expiration Time
     * <br>Enter as decimal time i.e. 2.75 = 2 - 3/4 hours
     * <br>Sets a new expiration time based off of CURRENT EXPIRATION TIME + offset
     * @param id Pin ID of the pin to be changed
     * @param offset Offset is the time to be added to the original expiration time
     * @return pin holding new expiration time
     */
    @Operation(summary = "Change Expiration Time")
    @PatchMapping(path = "/pins/{id}/currentTime/offset/{offset}")
    Pin patchPinExp_CurrentPlusOffset(@PathVariable int id, @PathVariable Double offset) {
        Pin pin = pinRepository.findById(id);
        if (pin == null) { return null; }

        LocalDateTime newExpTime = changeTime(pin.getExpirationTime(), offset);
        if (LocalDateTime.now().isAfter(newExpTime)) { return null; }
        pin.setExpirationTime(newExpTime);

        pinRepository.save(pin);
        return pin;
    }

    /**
     * Change Expiration Time
     * <br>Enter as decimal time i.e.  2.75 = 2 - 3/4 hours
     * <br>Sets a new expiration time based off of CURRENT EXPIRATION TIME + offset
     * @param id Pin ID of the pin to be changed
     * @param offset Offset is the time to be added to the current local time
     * @return pin holding new expiration time
     */
    @Operation(summary = "Change Expiration Time")
    @PatchMapping(path = "/pins/{id}/localTime/offset/{offset}")
    Pin patchPinExp_LocalPlusOffset(@PathVariable int id, @PathVariable Double offset) {
        Pin pin = pinRepository.findById(id);
        if (pin == null) { return null; }

        LocalDateTime newExpTime = changeTime(LocalDateTime.now(), offset);
        if (LocalDateTime.now().isAfter(newExpTime)) { return null; }
        pin.setExpirationTime(newExpTime);

        pinRepository.save(pin);
        return pin;
    }

    /**
     * Patch/Change Photo on a Pin
     * Can also be used to remove the photo
     * @param pinId ID of the Pin to change the Photo of.
     * @param photoId ID of the new Photo
     * @return Updated Pin
     */
    @Operation(summary = "Change Photo on a Static Pin")
    @PatchMapping(path = {"/pins/{pinId}/photo/{photoId}", "/pins/{pinId}/photo"})
    Pin patchPinPhoto(@PathVariable int pinId, @PathVariable(required = false) Integer photoId) {

        // check inputs
        if (pinId <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed To Patch Static Pin Photo. Pin ID invalid (was negative or 0). "); }
        Pin pin = pinRepository.findById(pinId);
        if (pin == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Patch Static Pin Photo. Pin Not Found in Database (pin was null). "); }
        if (pin.getClass() != Pin.class) {  // Alternative to instanceof. Need this because all other pins extend off of Pin.
            throw new ResponseStatusException(HttpStatus.METHOD_NOT_ALLOWED, "Failed to Patch Statuc Pin Photo. Only Static Pins can have Photos (Pin was not Static Pin). ");
        }

        // If user is removing Photo from Pin
        if (photoId == null) {
            pin.setPhoto(null);
        } else { // If user is changing Photo on Pin
            if (photoId <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Patch Static Pin Photo. Photo ID invalid (was negative or 0). "); }
            Photo photo = photoRepository.findById((int)photoId);
            if (photo == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Patch Static Pin Photo. Photo Not Found in Database (photo was null). "); }

            pin.setPhoto(photo);
        }

        pinRepository.save(pin);
        return pin;
    }


    // Helper method for finding and validating subfilters
    private SubFilter findSubFilter(Integer subFilterId, int filterId) {

        SubFilter subFilter = subFilterRepository.findById(subFilterId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Subfilter not found"
                ));

        if (subFilter.getBaseId() != filterId) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Subfilter does not belong to this filter"
            );
        }

        return subFilter;
    }

    // Helper Methods

    // 9999, 12, 31, 23, 59, 59);

    /**
     * <br>Enter some decimal. Positive to add. Negative to subtract.
     * <br>Whole number is hours. Decimal number is minutes (decimal time)
     * <br>EXAMPLE: 1.25 = 1:15 | 2.5 = 2:30 | 3.75 = 3:45
     * <br>NOTE: Value is rounded to nearest hundredth* i.e.
     * @param baseTime Time to be modified.
     * @param duration How much to modify baseTime by.
     * @return changedTime
     */
    @Operation(summary = "Changes time format from decimal to LocalDateTime (hours --> year:month:day:hour:minute:second) (i.e. 3.5 = 0000:00:00:03:30:00)")
    // This method is purposefully longer than needed to make it easier to understand
    LocalDateTime changeTime(LocalDateTime baseTime, Double duration) {

        if (duration == null) {
            return MAX_TIME;
        }

        // Convert duration into computable LocalDateTime format
        LocalDateTime changedTime;
        int hours = (int) (double) duration;
        double minutes = ((duration - hours) * 100);
        minutes *= 0.6;
        minutes += (hours * 60);
        minutes = Math.round(minutes);

        // Add duration to baseTime
        changedTime = baseTime.plusMinutes((int) minutes);

        // Ensure new time is at or below MAX_TIME
        if (changedTime.isAfter(MAX_TIME)) { return MAX_TIME; }

        return changedTime;
    }

} // end PinController
