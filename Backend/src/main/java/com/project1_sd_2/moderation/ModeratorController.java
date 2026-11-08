package com.project1_sd_2.moderation;

import com.project1_sd_2.moderation.Moderator;
import com.project1_sd_2.user.User;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.project1_sd_2.user.UserRepository;
import org.springframework.web.server.ResponseStatusException;
//import jakarta.servlet.http.HttpSession;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * General Moderator Controller
 * @author Isaiah Pridie
 */

@RestController
public class ModeratorController {

    @Autowired
    ModeratorService modService;

    @Autowired
    private ModeratorRepository moderatorRepository;

    @Autowired
    private UserRepository userRepository;

    private static final String success = "{\"message\":\"success\"}";
    private static final String failure = "{\"message\":\"failure\"}";

    /*
    What is the point of this class?
        - To contain and store a list of moderators
            - i.e. who is a moderator and who is not
            - Is that moderator online/open to work (websocket --> for now ignore in this class)
            - What filter is that moderator assigned to?
            - What task is that moderator handling?


    - C (create)
        - Add a user from the user table to the moderator table
        - Update status inside of User table
        - Set default fields to what they need to be for the very start of a moderator
        - Maybe functionality for each mod to have a second password
            - Extend a method off of login, override method, sign in?
                - Too much work. nvm. lol.

    - R (read)
        - Get information of what task they have (Lots of gets)
            - Choose what they want to see.
            - Implement from ModeratorTask classes

    - U (update)
        - Moderator can choose their own filter (PATCH)
        - Assign a task (PATCH)


    - D (delete)
        - Remove a moderator from the moderator table. Update User table
            - Admin can remove moderator. Moderator can remove themselves.

    - L (list)
        - View how many tasks there are in each filter of moderation queue?
            - Might choose to switch over to help
            - Still cannot choose which item to moderate specifically
                - Don't want mods to pick and choose easy tasks

    - Separate controller and service class for actual moderation
        - Editing notes
        - Removing notes
        - Editing chats
        - Removing chats
        - Removing users
     */


    /**
     * Get a list of all moderators
     * @param modId ID of the Moderator calling this method
     * @return A list of all moderators
     */
    @Operation(summary = "Get a list of all moderators")
    @GetMapping(path = "/moderators/modCheck")
    List<Moderator> getAllModerators(@RequestParam Integer modId) {
        return modService.listAllMods(modId);
    }


    /**
     * Find and return a moderator by a moderator ID
     * @param id ID of the Moderator object wanting to be gotten
     * @param modId ID of the Moderator calling this method
     * @return A moderator object with the entered ID
     */
    @Operation(summary = "Find and return a moderator by a moderator ID")
    @GetMapping(path = "/moderators/modId/{id}/modCheck")
    Moderator getModeratorById(@PathVariable int id, @RequestParam Integer modId) { return modService.getModById(id, modId); }


    /**
     * Find and return a Moderator by a userId
     * @param userId ID of the user object inside the moderator object
     * @return A Moderator object with the entered userId
     */
    @Operation(summary = "Find and return a Moderator by a userId")
    @GetMapping(path = "/moderators/userId/{userId}/modCheck")
    Moderator getModeratorByUserId(@PathVariable int userId, @RequestParam Integer modId) { return modService.getModByUserId(userId, modId); }


    /**
     * URL: /moderators/access?modId=int
     * Body:
     * {
     *
     *
     * }
     *
     * Create a new moderator
     * @param mod Moderator Request Body from frontend
     * @return A Moderator object
     */
    @Operation(summary = "Create a new moderator")
    @PostMapping(path = "/moderators/modCheck")
    Moderator createMod(@RequestBody Moderator mod, @RequestParam Integer modId) { return modService.createMod(mod, modId); }


    // Change a Moderator's Assigned Filter
    @PatchMapping(path = "/moderators/patch/modFilter/modCheck")
    void patchFilter(@RequestBody Moderator body, @RequestParam Integer modId) {
        modService.changeFilter(body, modId);
    }


    // Change a Moderators Task
    @PatchMapping(path = "/moderators/assignTask/mod/{modId}")
    Moderator changeTask(@PathVariable Integer modId) { return modService.assignTask(modId); }


    // Mark a Moderators task as completed (delete/resolve task)
    @DeleteMapping(path = "/moderators/resolveTask/mod/{modId}")
    void finishTask(@PathVariable Integer modId) { modService.deleteTask(modId); }


    // Remove a moderator
    @DeleteMapping(path = "/moderators/mod/{id}/modCheck")
    void deleteModerator(@PathVariable Integer id, @RequestParam Integer modId) { modService.removeModerator(id, modId); }


    // Extremely unsafe method. Comment out after done
    @PostMapping(path = "/moderators/post")
    Moderator createOriginalMod(@RequestBody Moderator mod) {

        // Check request body
        if (mod == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect request body for Mod Post (was null) "); }
        if (mod.getUserId() == 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect User ID field entered (was 0) "); }

        // Check user
        User user = userRepository.findById(mod.getUserId());
        if (user == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "A User does not exist for entered User ID (User was null) "); }

        // Check filter
        if (mod.getModFilter() == 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect ModFilter ID field entered (was 0) "); }
        // TODO: check if filter actually exists

        mod.setTask(null);  // No task assigned
        mod.setUser(user);  // Lock in user

        // Update and save user type status
        user.setUserType('M');
        userRepository.save(user);

        moderatorRepository.save(mod);
        return mod;
    }


    // Quick (inefficient) check to see who is a mod
    @Operation(summary = "Check if a user is a mod. Returns true if mod, else false.")
    @GetMapping(path = "/moderator/isMod/{userId}")
    Boolean checkIfMod(@PathVariable Integer userId) {

        // Check Input
        if( (userId == null) || (userId < 0) ) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to check if User is a Mod. Empty User ID field. (was null or negative) "); }

        // Grab Mod
        Moderator mod = moderatorRepository.findById((int)userId);
        if (mod == null) { return false; }

        return true;
    }


}   // end class


