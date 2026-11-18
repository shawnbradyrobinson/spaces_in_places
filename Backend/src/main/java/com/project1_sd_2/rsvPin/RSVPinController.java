
package com.project1_sd_2.rsvPin;

import com.project1_sd_2.pin.PinController;
import com.project1_sd_2.user.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

/**
 * Handles requests involving RSVP pins.
 */
@RestController
@RequestMapping("/rsvpins")
public class RSVPinController {

    @Autowired
    private RSVPinRepository rsvPinRepository;

    @Autowired
    private PinController pinController;

    @Autowired
    private UserRepository userRepository;

    // Get all RSVP pins.
    @GetMapping
    public List<RSVPin> getAllRSVPins() {
        return rsvPinRepository.findAll();
    }

    // Get a specific RSVP pin.
    @GetMapping("/{id}")
    public RSVPin getRSVPin(@PathVariable int id) {
        return findRSVPin(id);
    }

    // Create a new RSVP pin.
    @PostMapping
    @Transactional
    public RSVPin createRSVPin(@RequestBody RSVPin rsvPin) {

        if (rsvPin == null ||
                rsvPin.getMaxParticipants() < 1) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "maxParticipants must be at least 1"
            );
        }

        // Create the normal pin information first.
        // This uses the existing PinController.
        if (pinController.createPin(rsvPin) == null) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Could not create the pin."
            );
        }

        return rsvPin;
    }

    // Get all users signed up for an RSVP pin.
    @GetMapping("/{pinId}/participants")
    public Set<Integer> getParticipants(
            @PathVariable int pinId) {

        return findRSVPin(pinId).getParticipantIds();
    }

    // Add a user to an RSVP pin.
    @PostMapping("/{pinId}/join/{userId}")
    @Transactional
    public RSVPin joinRSVPin(
            @PathVariable int pinId,
            @PathVariable int userId) {

        RSVPin pin = findRSVPin(pinId);

        // Check if the user exists.
        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "User not found"
            );
        }

        // Check if user already joined.
        if (pin.getParticipantIds().contains(userId)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "User already joined this RSVP pin"
            );
        }

        // Check if the RSVP list is full.
        if (pin.isFull()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "RSVP list is full"
            );
        }

        pin.addParticipant(userId);

        return rsvPinRepository.save(pin);
    }

    // Helper method to find an RSVP pin.
    private RSVPin findRSVPin(int id) {

        return rsvPinRepository.findById(id)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "RSVPin not found"
                )
            );
    }

    // TODO: Add a DELETE request for users who want to leave an RSVP list.

    // TODO: Add a PATCH request that allows the creator to change the RSVP capacity.

    // TODO: Make sure only the creator can edit their RSVP pin.

    // TODO: Handle simultaneous RSVP requests the participant limit cannot be exceeded.

    // TODO: Test deletion with the normal PinController and database.
}
