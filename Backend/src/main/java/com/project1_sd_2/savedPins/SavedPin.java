package com.project1_sd_2.savedPins;

import com.project1_sd_2.pin.Pin;
import com.project1_sd_2.user.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents an activity saved by a user from the homepage.
 * Each user can save a pin once; multiple users can save the same pin.
 * A snapshot keeps basic history available if the original pin is deleted.
 */
@Entity
@Table(name = "saved_pins", uniqueConstraints =
        @UniqueConstraint(columnNames = {"user_id", "original_pin_id"}))
public class SavedPin {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // User who saved the activity
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Original pin; set to null when a deleted pin is retained in history
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pin_id")
    private Pin pin;

    // Keep the original ID and basic details even if the pin is deleted
    @Column(name = "original_pin_id", nullable = false)
    private int originalPinId;
    private String pinNameSnapshot;
    private Double latitudeSnapshot;
    private Double longitudeSnapshot;
    private Integer filterIdSnapshot;
    private LocalDateTime expirationSnapshot;

    @Column(nullable = false)
    private boolean archived = false;
    @Column(nullable = false)
    private boolean muted = false;
    @Column(nullable = false)
    private boolean notifyReplies = true;
    @Column(nullable = false)
    private LocalDateTime savedAt = LocalDateTime.now();

    // Save pin information so history still works after deletion
    public void setPin(Pin pin) {
        this.pin = pin;
        if (pin != null) {
            originalPinId = pin.getId();
            pinNameSnapshot = pin.getPinName();
            latitudeSnapshot = pin.getPinLat();
            longitudeSnapshot = pin.getPinLong();
            filterIdSnapshot = pin.getFilterId();
            expirationSnapshot = pin.getExpirationTime();
        }
    }

    public void archive() {
        // Remove the foreign key before the original pin is deleted
        archived = true;
        pin = null;
    }

    public Integer getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Pin getPin() { return pin; }
    public int getOriginalPinId() { return originalPinId; }
    public String getPinNameSnapshot() { return pinNameSnapshot; }
    public Double getLatitudeSnapshot() { return latitudeSnapshot; }
    public Double getLongitudeSnapshot() { return longitudeSnapshot; }
    public Integer getFilterIdSnapshot() { return filterIdSnapshot; }
    public LocalDateTime getExpirationSnapshot() { return expirationSnapshot; }
    public boolean isArchived() { return archived; }
    public boolean isMuted() { return muted; }
    public void setMuted(boolean muted) { this.muted = muted; }
    public boolean isNotifyReplies() { return notifyReplies; }
    public void setNotifyReplies(boolean notifyReplies) { this.notifyReplies = notifyReplies; }
    public LocalDateTime getSavedAt() { return savedAt; }
}