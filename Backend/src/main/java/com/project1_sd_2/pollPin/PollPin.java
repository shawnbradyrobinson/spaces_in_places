package com.project1_sd_2.pollPin;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.project1_sd_2.pin.Pin;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

/**
 * Allows users to vote on a list of options.
 */
@Entity
@Table(name = "poll_pins")
public class PollPin extends Pin {

    @JsonProperty("Question")
    @Column(nullable = false, updatable = false)
    private String question;

    // Stores the available poll options
    @JsonProperty("Options")
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "poll_pin_options",
            joinColumns = @JoinColumn(name = "poll_pin_id")
    )
    @OrderColumn(name = "option_id")
    @Column(name = "option_label")
    private List<String> options = new ArrayList<>();

    // Stores user IDs and the option they voted for
    @JsonIgnore
    @ElementCollection
    @CollectionTable(
            name = "poll_pin_votes",
            joinColumns = @JoinColumn(name = "poll_pin_id"),
            uniqueConstraints = @UniqueConstraint(
                    columnNames = {"poll_pin_id", "user_id"}
            )
    )
    @MapKeyColumn(name = "user_id")
    @Column(name = "option_id")
    private Map<Integer, Integer> votes = new HashMap<>();

    // Getters and Setters

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }

    // Check if the poll has expired
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public boolean isClosed() {
        return getExpirationTime() == null ||
                !getExpirationTime().isAfter(LocalDateTime.now());
    }

    // Check if a user has already voted
    public boolean hasVoted(int userId) {
        return votes.containsKey(userId);
    }

    // Add a vote to the poll
    public boolean addVote(int userId, int optionId) {

        if (hasVoted(userId) || isClosed()) {
            return false;
        }

        if (optionId < 0 || optionId >= options.size()) {
            return false;
        }

        votes.put(userId, optionId);
        return true;
    }

    // Get the option a specific user voted for
    public int getUserVote(int userId) {
        return votes.getOrDefault(userId, -1);
    }

    // Get the total number of votes
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public int getTotalVotes() {
        return votes.size();
    }

    // Count the votes for a specific option
    public int getOptionVotes(int optionId) {

        int count = 0;

        for (int vote : votes.values()) {
            if (vote == optionId) {
                count++;
            }
        }

        return count;
    }
}
