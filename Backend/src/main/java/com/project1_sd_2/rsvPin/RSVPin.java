
package com.project1_sd_2.rsvPin;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.project1_sd_2.pin.Pin;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Represents an RSVP pin placed on the map.
 * Works like a normal Pin but allows users to join an RSVP list.
 */
@Entity
@Table(name = "rsv_pins")
public class RSVPin extends Pin {

    // Maximum number of people allowed to RSVP
    @Column(name = "max_participants", nullable = false)
    private int maxParticipants;

    // Stores the IDs of users who have joined
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "rsv_pin_users",
            joinColumns = @JoinColumn(name = "rsv_pin_id")
    )
    @Column(name = "user_id", nullable = false)
    private Set<Integer> participantIds = new HashSet<>();

    // Getters and Setters

    public int getMaxParticipants() {
        return maxParticipants;
    }

    public void setMaxParticipants(int maxParticipants) {
        this.maxParticipants = maxParticipants;
    }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public Set<Integer> getParticipantIds() {
        return participantIds;
    }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public int getCurrentParticipants() {
        return participantIds.size();
    }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public int getAvailableSpots() {
        return Math.max(0, maxParticipants - participantIds.size());
    }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public boolean isFull() {
        return participantIds.size() >= maxParticipants;
    }

    // Check if a user has already joined
    public boolean hasParticipant(int userId) {
        return participantIds.contains(userId);
    }

    // Add a user to the RSVP list
    public boolean addParticipant(int userId) {

        if (userId <= 0) {
            return false;
        }

        if (hasParticipant(userId) || isFull()) {
            return false;
        }

        return participantIds.add(userId);
    }

    // Remove a user from the RSVP list
    public boolean removeParticipant(int userId) {
        return participantIds.remove(userId);
    }

    // Check if the capacity can be updated
    public boolean canChangeCapacity(int newCapacity) {
        return newCapacity > 0
                && newCapacity >= getCurrentParticipants();
    }

    // Update the maximum number of participants
    public boolean changeCapacity(int newCapacity) {

        if (!canChangeCapacity(newCapacity)) {
            return false;
        }

        setMaxParticipants(newCapacity);
        return true;
    }
}
