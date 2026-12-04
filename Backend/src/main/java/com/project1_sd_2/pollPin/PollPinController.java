package com.project1_sd_2.pollPin;

import com.project1_sd_2.pin.PinController;
import com.project1_sd_2.user.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Handles requests involving poll pins.
 */
@RestController
@RequestMapping("/pollpins")
public class PollPinController {

    @Autowired
    private PollPinRepository pollPinRepository;

    @Autowired
    private PinController pinController;

    @Autowired
    private UserRepository userRepository;

    // Get all poll pins
    @GetMapping
    public List<PollPin> getAllPollPins() {
        return pollPinRepository.findAll();
    }

    // Get a specific poll pin
    @GetMapping("/{id}")
    public PollPin getPollPin(@PathVariable int id) {
        return findPollPin(id);
    }

    // Create a new poll pin
    @PostMapping
    @Transactional
    public PollPin createPollPin(@RequestBody PollPin pollPin) {

        if (pollPin == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Poll pin cannot be empty"
            );
        }

        if (pollPin.getQuestion() == null ||
                pollPin.getQuestion().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Poll question cannot be empty"
            );
        }

        if (pollPin.getOptions() == null ||
                pollPin.getOptions().size() < 2 ||
                pollPin.getOptions().size() > 4) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Poll must contain 2 to 4 options"
            );
        }

        if (pollPin.getDuration() == null ||
                !Double.isFinite(pollPin.getDuration()) ||
                pollPin.getDuration() <= 0 ||
                pollPin.getDuration() % 1 != 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Duration must be in whole hours"
            );
        }

        // TODO: Check for duplicate and empty options

        // Create the normal pin using PinController
        if (pinController.createPin(pollPin) == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Could not create poll pin"
            );
        }

        return pollPin;
    }

    // Get the results of a poll
    @GetMapping("/{id}/results")
    @Transactional(readOnly = true)
    public Map<String, Object> getPollResults(
            @PathVariable int id,
            @RequestParam int userId) {

        PollPin pollPin = findPollPin(id);

        Map<String, Object> results = new HashMap<>();
        List<Map<String, Object>> options = new ArrayList<>();

        for (int i = 0; i < pollPin.getOptions().size(); i++) {

            Map<String, Object> option = new HashMap<>();

            option.put("id", i);
            option.put("label", pollPin.getOptions().get(i));
            option.put("votes", pollPin.getOptionVotes(i));

            options.add(option);
        }

        results.put("Question", pollPin.getQuestion());
        results.put("Options", options);
        results.put("totalVotes", pollPin.getTotalVotes());
        results.put("myVote", pollPin.getUserVote(userId));
        results.put("closed", pollPin.isClosed());

        return results;
    }

    // Vote on a poll option
    @PostMapping("/{id}/vote/{userId}/{optionId}")
    @Transactional
    public PollPin vote(
            @PathVariable int id,
            @PathVariable int userId,
            @PathVariable int optionId) {

        PollPin pollPin = pollPinRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Poll pin not found"
                ));

        // Make sure the user exists
        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
            );
        }

        // Prevent the creator from voting
        if (pollPin.getUser() != null &&
                pollPin.getUser().getId() == userId) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Cannot vote on your own poll"
            );
        }

        // TODO: Separate invalid options, duplicate votes,
        // and expired polls into specific error responses

        if (!pollPin.addVote(userId, optionId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Could not add vote"
            );
        }

        return pollPinRepository.save(pollPin);
    }

    // TODO: Extend the expiration time of a poll
    // PATCH /pollpins/{id}/duration/{hours}

    // TODO: Get all polls created by a specific user

    // Helper method to find a poll pin
    private PollPin findPollPin(int id) {

        return pollPinRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Poll pin not found"
                ));
    }
}