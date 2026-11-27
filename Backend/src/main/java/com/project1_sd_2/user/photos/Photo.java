package com.project1_sd_2.user.photos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.project1_sd_2.user.User;
import jakarta.persistence.*;

/**
 * This set of classes (Photo) is made so users can store multiple photos each.
 * If we want only one photo per user, it should be straightforward to implement such logic.
 * @author Isaiah Pridie
 */

@Entity
public class Photo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Lob    // Long Object
    @JsonProperty("Data")
    private byte[] photoData;   // Array of data. Not string; string is specifically for text

    // Join User Column
    @ManyToOne  // Many Photos to one User
    @JoinColumn(name = "user_id")
    @JsonIgnoreProperties({"password", "email", "userType"})    // On request, (hopefully) don't show these fields
    @JsonProperty("User")
    private User user;


    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public byte[] getPhotoData() { return photoData; }
    public void setPhotoData(byte[] photoData) { this.photoData = photoData; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
