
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
 * General Saved Pins Controller
 *
 * Handles saving pins from the homepage and displaying
 * them on the user's Saved Pins page.
 *
 * Also handles notification preferences and saved pin history.
 *
 * TODO: Connect remaining notification features to WebSocket
 */
@RestController
@RequestMapping("/saved-pins")
public class SavedPinController {

    private final SavedPinRepository savedPins;
    private final PinRepository pins;
    private final UserRepository users;

    public SavedPinController(
            SavedPinRepository savedPins,
            PinRepository pins,
            UserRepository users) {

        this.savedPins = savedPins;
        this.pins = pins;
        this.users = users;
    }

    /*
     * Information returned to the frontend.
     *
     * Includes the original pin information along with
     * the user's saved pin notification settings.
     */
    public record SavedPinView(
            int pinId,
            String pinName,
            double latitude,
            double longitude,
            int filterId,
            LocalDateTime expirationTime,
            LocalDateTime savedAt,
            boolean muted,
            boolean notifyReplies,
            boolean expired
    ) {}

    // Information sent by frontend when changing settings
    public record Preferences(
            Boolean muted,
            Boolean notifyReplies
    ) {}

    /*
     * Convert a SavedPin database object into a response.
     *
     * This prevents sending the entire User and Pin
     * objects back to the frontend.
     */
    private SavedPinView view(SavedPin saved) {

        Pin pin = saved.getPin();
        LocalDateTime expires = pin.getExpirationTime();

        return new SavedPinView(
                pin.getId(),
                pin.getPinName(),
                pin.getPinLat(),
                pin.getPinLong(),
                pin.getFilterId(),
                expires,
                saved.getSavedAt(),
                saved.isMuted(),
                saved.isNotifyReplies(),
                expires != null &&
                    expires.isBefore(LocalDateTime.now())
        );
    }

    /*
     * LIST: Get all saved pins belonging to a user.
     *
     * FRONTEND:
     * GET /saved-pins/users/{userId}
     *
     * Returns a list of saved pins.
     */
    @GetMapping("/users/{userId}")
    @Transactional(readOnly = true)
    public List<SavedPinView> list(@PathVariable int userId) {

        return savedPins.findByUser_IdOrderBySavedAtDesc(userId)
                .stream()
                .map(this::view)
                .toList();
    }

    /*
     * SAVE: Add an existing pin to a user's Saved Pins page.
     *
     * FRONTEND:
     * POST /saved-pins/users/{userId}/pins/{pinId}
     *
     * The pin must already exist in the pins table.
     * If the pin is already saved, return the existing entry.
     */
    @PostMapping("/users/{userId}/pins/{pinId}")
    @Transactional
    public SavedPinView save(
            @PathVariable int userId,
            @PathVariable int pinId) {

        return savedPins.findByUser_IdAndPin_Id(userId, pinId)
                .map(this::view)
                .orElseGet(() -> {

                    User user = users.findById(userId);

                    if (user == null) {
                        throw new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        );
                    }

                    Pin pin = pins.findById(pinId);

                    if (pin == null) {
                        throw new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Pin not found"
                        );
                    }

                    SavedPin saved = new SavedPin();
                    saved.setUser(user);
                    saved.setPin(pin);

                    // TODO: Check if pin has already expired
                    // Not sure if expired pins should be saveable

                    return view(savedPins.save(saved));
                });
    }

    /*
     * HISTORY: Get expired saved pins.
     *
     * FRONTEND:
     * GET /saved-pins/users/{userId}/history
     *
     * Currently only returns expired pins that
     * still exist in the database.
     */
    @GetMapping("/users/{userId}/history")
    @Transactional(readOnly = true)
    public List<SavedPinView> history(@PathVariable int userId) {

        // TODO: Include previous replies and notes
        // TODO: Keep deleted pins in history somehow

        return savedPins.findByUser_IdOrderBySavedAtDesc(userId)
                .stream()
                .filter(s ->
                    s.getPin().getExpirationTime() != null &&
                    s.getPin().getExpirationTime()
                        .isBefore(LocalDateTime.now()))
                .map(this::view)
                .toList();
    }

    /*
     * EDIT: Change notification preferences for a saved pin.
     *
     * FRONTEND:
     * PATCH /saved-pins/users/{userId}/pins/{pinId}
     *
     * Example JSON body:
     * {
     *     "muted": true,
     *     "notifyReplies": false
     * }
     */
    @PatchMapping("/users/{userId}/pins/{pinId}")
    @Transactional
    public SavedPinView edit(
            @PathVariable int userId,
            @PathVariable int pinId,
            @RequestBody Preferences prefs) {

        SavedPin saved = savedPins
                .findByUser_IdAndPin_Id(userId, pinId)
                .orElseThrow(() ->
                    new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Saved pin not found"
                    ));

        if (prefs.muted() != null) {
            saved.setMuted(prefs.muted());
        }

        if (prefs.notifyReplies() != null) {
            saved.setNotifyReplies(prefs.notifyReplies());
        }

        // TODO: Add filter-based notification settings
        // TODO: Add individual note muting

        return view(saved);
    }

    /*
     * DELETE: Remove a pin from the user's Saved Pins page.
     *
     * FRONTEND:
     * DELETE /saved-pins/users/{userId}/pins/{pinId}
     *
     * Only deletes the saved pin entry.
     * Does NOT delete the original pin from the map.
     */
    @DeleteMapping("/users/{userId}/pins/{pinId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void remove(
            @PathVariable int userId,
            @PathVariable int pinId) {

        savedPins.findByUser_IdAndPin_Id(userId, pinId)
                .ifPresent(savedPins::delete);
    }
}
