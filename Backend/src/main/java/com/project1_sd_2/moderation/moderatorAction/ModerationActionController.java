package com.project1_sd_2.moderation.moderatorAction;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

//import jakarta.servlet.http.HttpSession;


@RestController     // Tell SpringBoot/Hiberation that this is a controller class
public class ModerationActionController {

    // what is point of class
        // Provide methods for moderators to actually moderate
        // Change notes
        // Delete notes
        // Change chats
        // Delete chats
        // Delete users?


    // C        (create)
        // Don't create. Doesn't make sense


    // R        (read)      // L        (list)
        // Read in the Notes
        // Read in the Direct Family of notes
            // The reported note and recursively return list
        // Read overall family of notes starting at the


        // Read in x amount of chats before or after the reported chat
            // Concatenate with current list so it grow. Don't grab all chats at once


    // U        (update)
        // Edit Note String
        // Edit Chat String


    // D        (delete)
        // Delete Note
        // Delete Chat

        // Delete User
        // TODO: update code for checking dependencies for deleting users


    // L        (list)
        // Mixed in with R (read)

    @Autowired
    private ModeratorActionService modActionService;




}
