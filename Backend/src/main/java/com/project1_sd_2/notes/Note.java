package com.project1_sd_2.notes;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import com.project1_sd_2.user.User; // Import User table

/**s
 * Notes Table. Interacts with User Table
 * There may exist many notes to one user.
 * Thus, this is a many-to-one table (Note to User)
 * @author Isaiah Pridie
 * And with much help from springboot_unit2_2_onetomany/Laptops/Laptop.java
 */

@Entity
public class Note {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Table columns:
    private int id;             // Note ID
    private Integer parentId;       // ID of the note that this note is replying to
//    private boolean isRoot;     // True if note is for a Pin i.e. not a response.   False otherwise
    private int likeCount;
    private int dislikeCount;
    private boolean isFlagged;  // True if moderation intervention is requested.   False otherwise
   
    @Lob    // "Large Object"
    private String note;



    /*
     * @ManyToOne:  There (can) exist many notes per user. Thus Note to User is a ManyToOne relationship
     *
     * @JoinColumn(name = "userId"):  Creates a foreign key column called "userId" from the User Table into
     *                                the Note Table. References primary key of the User Table (id).
     */
    @ManyToOne   // Many notes to one User
    @JoinColumn(name = "user_id")
    @JsonIgnoreProperties({"password", "email", "userType"})    // On request, (hopefully) don't show these fields
    private User user;

//    @ManyToOne  // Many notes to one Pin
//    @JoinColumn(name = "pinId")
//    private Pin pin;


    // Getters and Setters:

    public User getUser() { return user; }      // Pull in a user from User Table
    public void setUser(User user) { this.user = user; }

//    public int getPinId() { return pinId; }
//    public void setPinId() { this.pinId = pinId;}

    public int getId() { return id; }
    public void setId(int id) {this.id = id; }

    public Integer getParentId() { return parentId; }
    public void setParentId(Integer parentId) { this.parentId = parentId; }

//    public boolean getIsRoot() { return isRoot; }
//    public void setIsRoot(boolean isRoot) {this.isRoot = isRoot; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public boolean getIsFlagged() { return isFlagged; }
    public void setIsFlagged(boolean isFlagged) { this.isFlagged = isFlagged; }

    public int getLikeCount() { return likeCount; }
    public void setLikeCount(int likeCount) { this.likeCount = likeCount; }

    public int getDislikeCount() { return dislikeCount; }
    public void setDislikeCount(int dislikeCount) { this.dislikeCount = dislikeCount; }

}
