
package com.project1_sd_2.rsvPin;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.project1_sd_2.pin.Pin;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.util.HashSet;
import java.util.Set;

/** A regular map pin with a limited RSVP list. */
@Entity
@Table(name = "rsv_pins")
public class RSVPin extends Pin {

    // Extra columns are stored in rsv_pins.
    // Regular pin fields are inherited from Pin.java.
    @Column(name = "max_participants", nullable = false)
    private int maxParticipants;

    // Stores the IDs of users who RSVP to this pin.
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
    public boolean isFull() {
        return participantIds.size() >= maxParticipants;
    }

    // Add a user to the RSVP list.
    public boolean addParticipant(int userId) {
        if (participantIds.contains(userId) || isFull()) {
            return false;
        }

        return participantIds.add(userId);
    }

    // Remove a user from the RSVP list.
    public boolean removeParticipant(int userId) {
        return participantIds.remove(userId);
    }

    // TODO: Decide if the pin creator should
    // automatically be included in the RSVP list.
}
