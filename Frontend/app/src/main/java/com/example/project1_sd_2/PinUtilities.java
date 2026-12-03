package com.example.project1_sd_2;

import org.json.JSONObject;

//Probably a long time overdue to just put common pin things in one place
public class PinUtilities {


    private PinUtilities(){}

    //The creator in all of these cases is the owner of the pin's Note, or the pin's own "user" object attached
    public static int creatorIdOf(JSONObject pin){
        JSONObject note = pin.optJSONObject("Note");

        if (note != null){
            JSONObject noteUser = firstObject(note, "user", "User");
            if (noteUser != null){
                return noteUser.optInt("id", -1);
            }
        }

        JSONObject pinUser = firstObject(pin, "user", "User");
        if (pinUser != null){
            return pinUser.optInt("id", -1);
        }
        return -1;
    }

    private static JSONObject firstObject(JSONObject parent, String keyA, String keyB){
        JSONObject found = parent.optJSONObject(keyA);
        if (found == null){
            found = parent.optJSONObject(keyB);
        }
        return found;
    }




}
