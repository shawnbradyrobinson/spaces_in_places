package com.project1_sd_2.savedPins;

import com.project1_sd_2.pin.Pin;
import com.project1_sd_2.pin.PinRepository;
import com.project1_sd_2.user.User;
import com.project1_sd_2.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Saved Pins Controller.
 * Allows the frontend to bookmark, list, edit and remove activities.
 * Expired/deleted pins remain visible in history until the user removes them.
 */
@RestController
@RequestMapping("/saved-pins")
public class SavedPinController {
    private final SavedPinRepository savedPins;
    private final PinRepository pins;
    private final UserRepository users;

    public SavedPinController(SavedPinRepository savedPins, PinRepository pins,
                              UserRepository users) {
        this.savedPins = savedPins;
        this.pins = pins;
        this.users = users;
    }

    // JSON returned to the Android frontend; no entire User entity is exposed
    public record SavedPinView(int pinId, String pinName, Double latitude,
                               Double longitude, Integer filterId,
                               LocalDateTime expirationTime, LocalDateTime savedAt,
                               boolean muted, boolean notifyReplies,
                               boolean expired, boolean archived) {}

    // PATCH body: {"muted":true,"notifyReplies":false}
    public record Preferences(Boolean muted, Boolean notifyReplies) {}

    private boolean expired(SavedPin saved) {
        LocalDateTime time = saved.getPin() != null
                ? saved.getPin().getExpirationTime() : saved.getExpirationSnapshot();
        return saved.isArchived() || (time != null && !time.isAfter(LocalDateTime.now()));
    }

    // Convert saved pin to a small response for the frontend
    private SavedPinView view(SavedPin saved) {
        Pin pin = saved.getPin();
        return new SavedPinView(
                saved.getOriginalPinId(),
                pin == null ? saved.getPinNameSnapshot() : pin.getPinName(),
                pin == null ? saved.getLatitudeSnapshot() : pin.getPinLat(),
                pin == null ? saved.getLongitudeSnapshot() : pin.getPinLong(),
                pin == null ? saved.getFilterIdSnapshot() : pin.getFilterId(),
                pin == null ? saved.getExpirationSnapshot() : pin.getExpirationTime(),
                saved.getSavedAt(), saved.isMuted(), saved.isNotifyReplies(),
                expired(saved), saved.isArchived());
    }

    /*
     * LIST: Show active saved pins on the user's Saved Pins page.
     * FRONTEND: GET /saved-pins/users/{userId}
     */
    @GetMapping("/users/{userId}")
    @Transactional(readOnly = true)
    public List<SavedPinView> list(@PathVariable int userId) {
        return savedPins.findByUser_IdOrderBySavedAtDesc(userId).stream()
                .filter(s -> !expired(s)).map(this::view).toList();
    }

    /*
     * HISTORY: Show expired and deleted activities that were previously saved.
     * FRONTEND: GET /saved-pins/users/{userId}/history
     * Previous note/reply content is NOT retained by this endpoint.
     */
    @GetMapping("/users/{userId}/history")
    @Transactional(readOnly = true)
    public List<SavedPinView> history(@PathVariable int userId) {
        return savedPins.findByUser_IdOrderBySavedAtDesc(userId).stream()
                .filter(this::expired).map(this::view).toList();
    }

    /*
     * SAVE: Bookmark an existing activity from the homepage.
     * FRONTEND: POST /saved-pins/users/{userId}/pins/{pinId}
     * No request body is needed. Repeated saves return the same record.
     */
    @PostMapping("/users/{userId}/pins/{pinId}")
    @Transactional
    public SavedPinView save(@PathVariable int userId, @PathVariable int pinId) {
        SavedPin existing = savedPins.findByUser_IdAndOriginalPinId(userId, pinId)
                .orElse(null);
        if (existing != null) return view(existing);

        // This project's UserRepository returns User directly, not Optional<User>
        User user = users.findById(userId);
        if (user == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        Pin pin = pins.findById(pinId);
        if (pin == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pin not found");
        if (pin.getExpirationTime() != null && !pin.getExpirationTime().isAfter(LocalDateTime.now()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pin has expired");

        SavedPin saved = new SavedPin();
        saved.setUser(user);
        saved.setPin(pin);
        return view(savedPins.save(saved));
    }

    /*
     * EDIT: Change reply notification settings for one saved pin.
     * FRONTEND: PATCH /saved-pins/users/{userId}/pins/{pinId}
     */
    @PatchMapping("/users/{userId}/pins/{pinId}")
    @Transactional
    public SavedPinView edit(@PathVariable int userId, @PathVariable int pinId,
                             @RequestBody Preferences prefs) {
        SavedPin saved = savedPins.findByUser_IdAndOriginalPinId(userId, pinId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Saved pin not found"));
        if (prefs.muted() != null) saved.setMuted(prefs.muted());
        if (prefs.notifyReplies() != null) saved.setNotifyReplies(prefs.notifyReplies());
        return view(saved);
    }
    // READ: Get an individual saved pin
    @GetMapping("/users/{userId}/pins/{pinId}")
    @Transactional(readOnly = true)
    public SavedPinView getSavedPin(
            @PathVariable int userId,
            @PathVariable int pinId) {

        SavedPin saved = savedPins
                .findByUser_IdAndOriginalPinId(userId, pinId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Saved pin not found"
                ));

        return view(saved);
    }

    // DELETE: Remove a saved pin
    @DeleteMapping("/users/{userId}/pins/{pinId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void deleteSavedPin(
            @PathVariable int userId,
            @PathVariable int pinId) {

        SavedPin saved = savedPins
                .findByUser_IdAndOriginalPinId(userId, pinId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Saved pin not found"
                ));

        savedPins.delete(saved);
    }
}
    
     // DELETE: Unsave an activity; does not delete the original pin.