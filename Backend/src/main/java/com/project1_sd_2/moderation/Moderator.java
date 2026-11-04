package com.project1_sd_2.moderation;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;


import com.project1_sd_2.user.*;
import com.project1_sd_2.moderation.moderationTask.*;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 *  Moderator.java will hold the Moderator Table
 *  Will hold:
 *    -
 *    - Current id of entity they are assigned to moderate
 *    - modFilterId? (@JoinColumn) (@OneToMany) (0-many Mods per Filter)
 *
 * @author Isaiah Pridie
 */


@Entity
public class Moderator {

    @Id
    @GeneratedValue(strategy =  GenerationType.IDENTITY)
    private int id;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Transient
    @JsonProperty("UserId")
    private int userId; // makes it easier to format request body

    //    private Integer task;   // Task given my ModQueue
    @OneToOne
    @JoinColumn(name = "task_id")
    private ModeratorTask task;

    // Assigned Filter for moderator(s)
    // TODO: Figure out if this should be subfilter?
        // Can also create a second table (many-to-many) that links a moderator(s) and a subfilter(s) if needed
    @JsonProperty("ModFilterId")
    private int modFilter;
    /*
        0: null
        1:
        2:
        3:
        4:
     */

    // Assume moderator is busy if task is assigned, otherwise task will be null for the moderator
    // Assume open to work when moderator connects to the websocket


    // Getters and Setters

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public User getUser() { return user; }
    public void setUser(User mod) { this.user = mod; }

    public ModeratorTask getTask() { return task; }
    public void setTask(ModeratorTask task) { this.task = task; }

    public int getModFilter() { return modFilter;}
    public void setModFilter(int modFilter) { this.modFilter = modFilter; }


} // end class








// Parts of old class that have not been DIRECTLY replaced:

/*
    // Getters and Setters
    public User getMod() { return user; }
    public void setMod(User user) { this.user = user; }

    public Integer getTask() { return task; }
    public void setTask(Integer task) { this.task = task; }

    public boolean getIsBusy() { return isBusy; }
    public void setIsBusy(boolean busyStatus) { this.isBusy = busyStatus; }

    public boolean getOpenToWork() { return openToWork; }
    public void setOpenToWork(boolean workStatus) { this.openToWork = workStatus; }
 */
