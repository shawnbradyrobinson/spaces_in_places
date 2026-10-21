
package com.project1_sd_2.savedPins;

import com.project1_sd_2.pin.Pin;
import com.project1_sd_2.user.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Represents a pin that a user has saved from the homepage.
 *
 * Saved pins are stored separately from normal pins.
 * This allows multiple users to save the same pin without
 * creating duplicate pins in the original pins table.
 *
 * Also stores notification preferences for each saved pin.
 */
@Entity
@Table(name = "saved_pins",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"user_id", "pin_id"}
    )
)
public class SavedPin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Many saved pins can belong to one user
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Many users can save the same original pin
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pin_id", nullable = false)
    private Pin pin;

    // Whether notifications are muted for this saved pin
    @Column(nullable = false)
    private boolean muted = false;

    // Whether the user wants notifications for replies
    @Column(nullable = false)
    private boolean notifyReplies = true;

    // Time the user saved this pin
    @Column(nullable = false)
    private LocalDateTime savedAt = LocalDateTime.now();

    // TODO: Add filter notification preferences
    // TODO: Add option for nearby pin notifications

    // Getters and Setters

    public Integer getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Pin getPin() {
        return pin;
    }

    public void setPin(Pin pin) {
        this.pin = pin;
    }

    public boolean isMuted() {
        return muted;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
    }

    public boolean isNotifyReplies() {
        return notifyReplies;
    }

    public void setNotifyReplies(boolean notifyReplies) {
        this.notifyReplies = notifyReplies;
    }

    public LocalDateTime getSavedAt() {
        return savedAt;
    }

    // TODO: Figure out if expired pins should stay saved after they are deleted from the original pins table to tell user it expired
}
