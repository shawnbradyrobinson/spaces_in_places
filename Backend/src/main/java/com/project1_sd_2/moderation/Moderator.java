package com.project1_sd_2.moderation;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;


import com.project1_sd_2.user.User;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 *  Moderator.java will hold the Moderator Table
 *  Will hold:
 *    - modId
 *    - userId (@JoinColumn) (@OneToOne)
 *    - Current id of entity they are assigned to moderate
 *    - filterId? (@JoinColumn) (@OneToMany) (0-many Mods per Filter)
 *
 * @author Isaiah Pridie
 */


@Entity
public class Moderator {
    @Id
    private Integer userId;

    @OneToOne
    @MapsId // Maps column from another table to key of this table
    @JoinColumn(name = "user_id")
    private User user;

    // Rest of columns
    private Integer task;   // Task given my ModQueue
    private boolean busyStatus; // Used for scheduling a task.  0 if busy, 1 if free
    private boolean workStatus; // Used for scheduling a task. 0 if not working, 1 if working

    //ModQueue
    public static Queue<Integer> modQueue = new ArrayDeque<>();

    // Getters and Setters
    public User getMod() { return user; }
    public void setMod(User user) { this.user = user; }

    public Integer getTask() { return task; }
    public void setTask(Integer task) { this.task = task; }

    public boolean getBusyStatus() { return busyStatus; }
    public void setBusyStatus(boolean busyStatus) { this.busyStatus = busyStatus; }

    public boolean getWorkStatus() { return workStatus; }
    public void setWorkStatus(boolean workStatus) { this.workStatus = workStatus; }

}





// Ignore Below
// Keeping notes:

/*
 * This class is responsible for the Queue that contains flagged posts, pins, etc.
 * The Queue assigns the next entity requested to be reviewed to the next available moderator.
 *      ⤷ This may be changed slightly; next available moderator assigned to that entity's filter
 * @ author Isaiah Pridie. Unless the code is bad. Then it was Marian Eluszkiewicz
 */


/*
    List[0] --> Queue_0
    List[1] --> Queue_1
    List[2] --> Queue_2
      ...         ...
    List[n] --> Queue_n

    To access a specific queue:
        modQueue.get(index_of_queue)            // get index to a specific queue

    Operations:
        // Let "index" = "modQueue.get(y)"
        index.peek()    // Look at front value of the queue index y
        index.add(x)    // Add x to the queue at index y
        index.poll()    // remove + return front of queue at index y    // Like a pop()
        index.contains(x)   // search for x in queue at index y
        index.remove(x) // Find and remove x from queue at index y

    From another class:
        ModQueue.modQueue.get(index).queueOp
 */

//List<Queue<Integer>> modQueue = new ArrayList<>();