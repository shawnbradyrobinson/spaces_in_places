
package com.project1_sd_2.rsvPin;

import com.project1_sd_2.pin.PinController;
import com.project1_sd_2.user.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;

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

    // Get all RSVP pins
    @GetMapping
    public List<RSVPin> getAllRSVPins() {
        return rsvPinRepository.findAll();
    }

    // Get a specific RSVP pin
    @GetMapping("/{id}")
    public RSVPin getRSVPin(@PathVariable int id) {
        return findRSVPin(id);
    }

    // Get RSVP pins created by a user
    @GetMapping("/creator/{userId}")
    public List<RSVPin> getPinsByCreator(
            @PathVariable int userId) {

        return rsvPinRepository.findByUser_Id(userId);
    }

    // Get RSVP pins that a user has joined
    @GetMapping("/user/{userId}")
    public List<RSVPin> getJoinedPins(
            @PathVariable int userId) {

        return rsvPinRepository.findByParticipantUserId(userId);
    }

    // Create a new RSVP pin
    @PostMapping
    @Transactional
    public RSVPin createRSVPin(@RequestBody RSVPin rsvPin) {

        if (rsvPin == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "RSVP pin cannot be empty"
            );
        }

        if (rsvPin.getMaxParticipants() < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Maximum participants must be at least 1"
            );
        }

        // Create the normal pin using PinController
        if (pinController.createPin(rsvPin) == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Could not create RSVP pin"
            );
        }

        return rsvPin;
    }

    // Get the list of users who have joined
    @GetMapping("/{pinId}/participants")
    public Set<Integer> getParticipants(
            @PathVariable int pinId) {

        RSVPin pin = findRSVPin(pinId);

        return pin.getParticipantIds();
    }

    // Get the number of available spots
    @GetMapping("/{pinId}/available")
    public int getAvailableSpots(
            @PathVariable int pinId) {

        RSVPin pin = findRSVPin(pinId);

        return pin.getAvailableSpots();
    }

    // Check whether a user has RSVP'd
    @GetMapping("/{pinId}/check/{userId}")
    public boolean checkRSVP(
            @PathVariable int pinId,
            @PathVariable int userId) {

        findRSVPin(pinId);

        return rsvPinRepository.countUserRSVP(
                pinId, userId) > 0;
    }

    // Add a user to an RSVP pin
    @PostMapping("/{pinId}/join/{userId}")
    @Transactional
    public RSVPin joinRSVPin(
            @PathVariable int pinId,
            @PathVariable int userId) {

        RSVPin pin = findRSVPinForUpdate(pinId);

        // Prevent joining expired RSVP pins
        if (pin.getExpirationTime() == null ||
                !pin.getExpirationTime().isAfter(LocalDateTime.now())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "RSVP pin has expired"
            );
        }

        // Make sure the user exists and is active
        userRepository.findById(userId);

        // Prevent duplicate RSVPs
        if (pin.hasParticipant(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User has already joined this RSVP pin"
            );
        }

        // Prevent joining a full RSVP list
        if (pin.isFull()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "RSVP list is full"
            );
        }

        pin.addParticipant(userId);
        pin.setPhoto(null);     // Keep

        return rsvPinRepository.save(pin);
    }

    // Remove a user from an RSVP pin
    @DeleteMapping("/{pinId}/leave/{userId}")
    @Transactional
    public RSVPin leaveRSVPin(
            @PathVariable int pinId,
            @PathVariable int userId) {

        RSVPin pin = findRSVPinForUpdate(pinId);

        // Check if the user is on the RSVP list
        if (!pin.hasParticipant(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User is not on this RSVP list"
            );
        }

        pin.removeParticipant(userId);

        return rsvPinRepository.save(pin);
    }

    // Change the maximum RSVP capacity
    @PatchMapping("/{pinId}/capacity/{maxParticipants}")
    @Transactional
    public RSVPin updateCapacity(
            @PathVariable int pinId,
            @PathVariable int maxParticipants,
            @RequestParam int requesterId) {

        RSVPin pin = findRSVPinForUpdate(pinId);

        // Check if requester is the creator
        // TODO: Replace requesterId with authenticated user
        if (pin.getUser() == null ||
                pin.getUser().getId() != requesterId) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only the creator can change RSVP capacity"
            );
        }

        // Capacity cannot be lower than current signups
        if (!pin.changeCapacity(maxParticipants)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid capacity or too many current participants"
            );
        }

        return rsvPinRepository.save(pin);
    }

    // Helper method to find an RSVP pin
    private RSVPin findRSVPin(int id) {

        return rsvPinRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "RSVP pin not found"
                        )
                );
    }
    // Delete an RSVP pin
    @DeleteMapping("/{id}")
    @Transactional
    public String deleteRSVPin(@PathVariable int id) {

        findRSVPinForUpdate(id);

        return pinController.deletePin(id);
    }

    // Helper method that locks the RSVP pin
    // while changing its participant information
    private RSVPin findRSVPinForUpdate(int id) {

        return rsvPinRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "RSVP pin not found"
                        )
                );
    }
}
