package com.project1_sd_2.moderation.moderationTask;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import java.time.LocalDateTime;

// Examples of using enums in Spring Boot:
// https://medium.com/@AlexanderObregon/mapping-enums-in-jpa-entities-with-spring-boot-projects-aef402a5faeb

/**
 * This table will take the place of the moderation queue.
 * Each entry will be an object that needs to looked at by a moderator
 * @author Isaiah Pridie
 */

@Entity
public class ModeratorTask {

    @Id
    @GeneratedValue(strategy =  GenerationType.IDENTITY)
    private int id;

    @JsonProperty("FilterId")
    int filterId;

    @JsonProperty("ObjectType")
    @Enumerated(EnumType.STRING)    // enum
    private ObjectType objectType;

    @JsonProperty("ObjectId")
    private int objectId;

    @JsonProperty("Status")
    @Enumerated(EnumType.STRING)    // enum
    private TaskStatus status;

    @JsonProperty("TimeStamp")
    private LocalDateTime timeStamp;

    // For future use? --> Priority functionality
//    @JsonProperty("Priority")
//    private int priority;


    public enum TaskStatus {
        QUEUED,
        ASSIGNED
    }

    public enum ObjectType {
        NOTE,
        CHAT
    }

    // Getters and Setters:

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getFilterId() { return filterId; }
    public void setFilterId(int filterId) { this.filterId = filterId; }

    public ObjectType getObjectType() { return objectType; }
    public void setObjectType(ObjectType objectType) { this.objectType = objectType; }


    public int getObjectId() { return objectId; }
    public void setObjectId(int objectId) { this.objectId = objectId; }

    public TaskStatus getStatus() { return status; }
    public void setTaskStatus(TaskStatus status) { this.status = status; }

    public LocalDateTime getTimeStamp() { return timeStamp; }
    public void setTimeStamp(LocalDateTime timeStamp) { this.timeStamp = timeStamp; }

}
