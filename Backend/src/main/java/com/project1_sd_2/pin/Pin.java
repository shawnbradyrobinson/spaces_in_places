
package com.project1_sd_2.pin;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.project1_sd_2.notes.*;
import com.project1_sd_2.user.*;
import com.project1_sd_2.subfilter.SubFilter;
import com.project1_sd_2.user.photos.Photo;
import jakarta.persistence.*;

import java.time.LocalDateTime;

//  Website talking about how joining tables and inheritance work
//  https://www.baeldung.com/hibernate-inheritance

/**
 * Represents a pin placed on the map.
 * @author Marian Eluszkiewicz
 * @author Isaiah Pridie
 */
// DO NOT TOUCH THE INHERITANCE
@Entity
@Inheritance(strategy = InheritanceType.JOINED) // All pins stored in Pin table, Extra pin functionality stored in table extension
@Table(name = "pins")
public class Pin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // Table Columns:
    @JsonProperty("PinName")
    private String pinName;

    @JsonProperty("Pin_Long")
    private double pinLong;

    @JsonProperty("Pin_Lat")
    private double pinLat;

    private LocalDateTime expirationTime;

//    @JsonProperty("UserId")
//    private int userId;

//    @JsonProperty("NoteParentId")
//    private int noteParentId;

    //future feature
    @JsonProperty("FilterId")
    private int filterId;

    @Transient  // Don't make a column for this in the database
    @JsonProperty("Duration")
    private Double duration;

    // NEW: Many pins can use the same subfilter
    @ManyToOne
    @JoinColumn(name = "sub_filter_id")
    @JsonIgnore
    private SubFilter subFilter;

    // NEW: Receives subFilterId from frontend requests
    @Transient
    @JsonIgnore
    private Integer requestedSubFilterId;

    // Replace userId by joining table to user table
    @ManyToOne      // Many pins to one user
    @JoinColumn(name = "user_id")
    @JsonIgnoreProperties({"password", "email", "userType"})    // On request, (hopefully) don't show these fields
    @JsonProperty("User")
    private User user;

    // Replace NoteParentId by joining table to notes table
    @OneToOne       // One pin to one note
    @JoinColumn(name = "note_id")
    @JsonProperty("Note")
    private Note note;


    // Each* Pin has a photo
    @OneToOne
    @JoinColumn(name = "photo_id")
    @JsonProperty("Photo")
    private Photo photo;

    // Getters and Setters:

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public String getPinName() {
        return pinName;
    }
    public void setPinName(String pinName) {
        this.pinName = pinName;
    }

    public double getPinLong() {
        return pinLong;
    }
    public void setPinLong(double pinLong) {
        this.pinLong = pinLong;
    }

    public double getPinLat() {
        return pinLat;
    }
    public void setPinLat(double pinLat) {
        this.pinLat = pinLat;
    }

    public LocalDateTime getExpirationTime() { return expirationTime; }
    public void setExpirationTime(LocalDateTime expirationTime) { this.expirationTime = expirationTime; }

    public Double getDuration() { return duration; }
    public void setDuration(Double duration) { this.duration = duration; }

//    public int getUserId() { return userId; }
//    public void setUserId(int userId) { this.userId = userId; }

//    public int getNoteParentId() { return noteParentId; }
//    public void setNoteParentId(int noteParentId) { this.noteParentId = noteParentId; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Note getNote() { return note; }
    public void setNote(Note note) { this.note = note; }

    public int getFilterId() {
        return filterId;
    }
    public void setFilterId(int filterId) {
        this.filterId = filterId;
    }

//  subfilter needs
    @JsonProperty("subFilterId")
    public Integer getSubFilterId() {
        if (subFilter != null) {
            return subFilter.getId();
        }
        return requestedSubFilterId;
    }
    @JsonProperty("subFilterId")
    public void setSubFilterId(Integer subFilterId) {
        this.requestedSubFilterId = subFilterId;
    }
    @JsonIgnore
    public SubFilter getSubFilter() {
        return subFilter;
    }
    @JsonIgnore
    public void setSubFilter(SubFilter subFilter) {
        this.subFilter = subFilter;
    }

    // Photos
    public Photo getPhoto() { return photo; }
    public void setPhoto(Photo photo) { this.photo = photo; }
}
