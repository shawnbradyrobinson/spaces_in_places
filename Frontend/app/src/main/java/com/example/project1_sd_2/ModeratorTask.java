package com.example.project1_sd_2;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * This is the front end equivalent to the backend class
 */

public class ModeratorTask {
    //the id of the ModeratorTask
    private int taskId;
    //the id of the filter the object is under
    private int filterId;
    //whether it's a note or chat
    private ObjectType type;
    //the id of the reported note/chat
    private int objectId;
    //the time the object was reported
    private String timeStamp;
    //the reason for reporting, logged by the user
    //private String reason;
    //similar situation with the users who posted and reported the note/chat

    public enum ObjectType {
        NOTE,
        CHAT
    }

    public ModeratorTask(JSONObject task) throws JSONException {
        taskId = (int) task.get("Id");
        filterId = (int) task.get("FilterId");
        type = (ObjectType) task.get("ObjectType");
        objectId = (int) task.get("ObjectId");
        timeStamp = task.get("TimeStamp").toString();
        //commented because our table does not currently support this
        //reason = task.get("Reason").toString();

    }
    public void setTaskId(int taskId){ this.taskId = taskId; }
    public int getTaskId() { return taskId; }

    public void setFilterId(int filterId){ this.filterId = filterId; }
    public int getFilterId() { return filterId; }

    public void setObjectType(ObjectType objectType) { this.type = objectType; }
    public ObjectType getObjectType() {return type;}
    public static String objTypeAsString(ObjectType type) {
        if (type == ObjectType.NOTE) return "Note";
        if (type == ObjectType.CHAT) return "Chat";
        return "Null object type";
    }

    public void setObjectId(int objectId) {this.objectId = objectId;}
    public int getObjectId() {return objectId;}

    //might want to find a DateTime object of some sort
    public void setTimeStamp(String timeStamp) {this.timeStamp = timeStamp; }
    public String getTimeStamp() {return timeStamp;}

    //public void setReason(String reason) {this.reason = reason;}
    //public String getReason() {return reason;}

}
