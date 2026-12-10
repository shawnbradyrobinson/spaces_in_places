package com.project1_sd_2.pollPin;

import com.project1_sd_2.pin.PinController;
import com.project1_sd_2.user.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.Locale;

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

    private static final LocalDateTime MAX_TIME =
            LocalDateTime.of(9999, 12, 31, 23, 59, 59);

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

    // Get polls created by a specific user
    @GetMapping("/creator/{userId}")
    public List<PollPin> getPollsByCreator(
            @PathVariable int userId) {

        return pollPinRepository.findByUser_Id(userId);
    }

    // Get all polls that have not expired
    @GetMapping("/live")
    public List<PollPin> getLivePolls() {

        return pollPinRepository.findByExpirationTimeAfter(
                LocalDateTime.now()
        );
    }

    // Create a new poll pin
    @PostMapping
    @Transactional
    public PollPin createPollPin(@RequestBody PollPin pollPin) {

        if (pollPin == null || pollPin.getId() != 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid poll pin"
            );
        }

        // Validate question
        if (pollPin.getQuestion() == null ||
                pollPin.getQuestion().isBlank() ||
                pollPin.getQuestion().length() > 255) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid poll question"
            );
        }

        pollPin.setQuestion(pollPin.getQuestion().trim());

        // Validate number of options
        if (pollPin.getOptions() == null ||
                pollPin.getOptions().size() < 2 ||
                pollPin.getOptions().size() > 4) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Poll must contain 2 to 4 options"
            );
        }

        // Check for duplicate and empty options
        Set<String> seenOptions = new HashSet<>();
        List<String> cleanedOptions = new ArrayList<>();

        for (String option : pollPin.getOptions()) {

            if (option == null || option.isBlank()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Poll options cannot be empty"
                );
            }

            String cleanedOption = option.trim();

            if (cleanedOption.length() > 255) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Poll option is too long"
                );
            }

            if (!seenOptions.add(
                    cleanedOption.toLowerCase(Locale.ROOT))) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Poll options cannot be duplicated"
                );
            }

            cleanedOptions.add(cleanedOption);
        }

        pollPin.setOptions(cleanedOptions);

        // Validate poll duration
        validateDuration(pollPin.getDuration());

        // Make sure the poll has a creator
        if (pollPin.getNote() == null ||
                pollPin.getNote().getUser() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Poll must have a creator"
            );
        }


        pollPin.setPhoto(null); // Added by Isaiah. Make sure Poll Pin cannot have a photo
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

        // Validate requesting user
        userRepository.findById(userId);

        Map<String, Object> results = new HashMap<>();
        List<Map<String, Object>> options = new ArrayList<>();

        // Build anonymous results for every option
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

        PollPin pollPin = findPollPinForUpdate(id);

        // Make sure the user exists and is active
        userRepository.findById(userId);

        // Prevent the creator from voting
        if (pollPin.getUser() != null &&
                pollPin.getUser().getId() == userId) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Cannot vote on your own poll"
            );
        }

        // Prevent voting on expired polls
        if (pollPin.isClosed()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Poll is closed"
            );
        }

        // Prevent duplicate votes
        if (pollPin.hasVoted(userId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User has already voted"
            );
        }

        // Make sure the selected option exists
        if (optionId < 0 ||
                optionId >= pollPin.getOptions().size()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid poll option"
            );
        }

        // Add the vote
        if (!pollPin.addVote(userId, optionId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Could not add vote"
            );
        }

        return pollPinRepository.save(pollPin);
    }

    // Extend the duration of a poll
    @PatchMapping("/{id}/duration/{hours}")
    @Transactional
    public PollPin extendDuration(
            @PathVariable int id,
            @PathVariable Double hours) {

        validateDuration(hours);

        PollPin pollPin = findPollPinForUpdate(id);

        if (pollPin.getExpirationTime() == null) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Poll has no expiration time"
            );
        }

        // Add hours to the existing expiration time
        LocalDateTime newExpiration =
                pollPin.getExpirationTime()
                        .plusHours(hours.longValue());

        // Prevent expiration from exceeding the maximum time
        if (newExpiration.isAfter(MAX_TIME)) {
            newExpiration = MAX_TIME;
        }

        // Make sure the new expiration is in the future
        if (!newExpiration.isAfter(LocalDateTime.now())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "New expiration must be in the future"
            );
        }

        pollPin.setExpirationTime(newExpiration);

        return pollPinRepository.save(pollPin);
    }

    // Delete a poll pin
    @DeleteMapping("/{id}")
    @Transactional
    public String deletePollPin(@PathVariable int id) {

        findPollPinForUpdate(id);

        return pinController.deletePin(id);
    }

    // Validate that duration is positive and in whole hours
    private void validateDuration(Double hours) {

        if (hours == null ||
                !Double.isFinite(hours) ||
                hours <= 0 ||
                hours % 1 != 0 ||
                hours > Integer.MAX_VALUE / 60) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Duration must be in positive whole hours"
            );
        }
    }

    // Helper method to find a poll pin
    private PollPin findPollPin(int id) {

        return pollPinRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Poll pin not found"
                ));
    }

    // Helper method that locks the poll while
    // changing votes or expiration time
    private PollPin findPollPinForUpdate(int id) {

        return pollPinRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Poll pin not found"
                ));
    }
}