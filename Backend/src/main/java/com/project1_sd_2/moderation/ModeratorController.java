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
     * @return A list of all moderators
     */
    @Operation(summary = "Get a list of all moderators")
    @GetMapping(path = "/moderators/modCheck")
    List<Moderator> getAllModerators(@RequestParam int modId) {
        return modService.listAllMods(modId);
    }


    /**
     * Find and return a moderator by a moderator ID
     * @param id ID of the moderator object wanting to be gotten
     * @return A moderator object with the entered ID
     */
    @Operation(summary = "Find and return a moderator by a moderator ID")
    @GetMapping(path = "/moderators/modId/{id}/modCheck")
    Moderator getModeratorById(@PathVariable int id, @RequestParam int modId) { return modService.getModById(id, modId); }


    /**
     * Find and return a Moderator by a userId
     * @param userId ID of the user object inside the moderator object
     * @return A Moderator object with the entered userId
     */
    @Operation(summary = "Find and return a Moderator by a userId")
    @GetMapping(path = "/moderators/userId/{userId}/modCheck")
    Moderator getModeratorByUserId(@PathVariable int userId, @RequestParam int modId) { return modService.getModByUserId(userId, modId); }


    /**
     * URL: /moderators/access?modId=int
     * Body:
     * {
     *
     * }
     *
     * Create a new moderator
     * @param mod Moderator Request Body from frontend
     * @return A Moderator object
     */
    @Operation(summary = "Create a new moderator")
    @PostMapping(path = "/moderators/modCheck")
    Moderator createMod(@RequestBody Moderator mod, @RequestParam int modId) { return modService.createMod(mod, modId); }


    // Change a Moderator's Assigned Filter
    @PatchMapping(path = "/moderators/patch/modFilter/modCheck")
    void patchFilter(@RequestBody Moderator body, @RequestParam int modId) {
        modService.changeFilter(body, modId);
    }


    // Change a Moderators Task
    @PatchMapping(path = "/moderators/patch/task/modCheck")
    Moderator changeTask(@RequestBody Moderator body, @RequestParam int modId) { return modService.assignTask(body, modId); }


    // Mark a Moderators task as completed (delete/resolve task)
    @DeleteMapping(path = "/moderators/task/mod/{id}/modCheck")
    void finishTask(@PathVariable int id, @RequestParam int modId) { modService.deleteTask(id, modId); }


    // Remove a moderator
    @DeleteMapping(path = "/moderators/mod/{id}/modCheck")
    void deleteModerator(@PathVariable int id, @RequestParam int modId) { modService.removeModerator(id, modId); }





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


//
//    // Create a new mod
//    @Operation(summary = "Create a New Mod - Add a current User to the Mod List to make a mod.")
//    @PostMapping(path = "/moderation/post/mod/{userId}")
//    String createMod(@PathVariable Integer userId) {
//        if (userId == null) { return failure; }
//
//        User user = userRepository.findById(userId).orElse(null);
//        Moderator mod = new Moderator();
//        mod.setMod(user);   // Create Mod in ModTable based off UserId
//
//        mod.setTask(null);          // Currently no task
//        mod.setIsBusy(false);       // Currently not busy with a task
//        mod.setOpenToWork(false);   // Currently not open to work
//
//        moderatorRepository.save(mod);
//
//        return success;
//    }
//
//
//    // Returns true if moderator is busy with another task, else false.
//    @Operation(summary = "Check if a moderator is busy with a task. Return true if busy, else false if free.")
//    @GetMapping(path = "/moderator/busyStatus/{modId}")
//    boolean checkIfBusy(@PathVariable Integer modId) {
//        Moderator mod = moderatorRepository.findById(modId).orElse(null);
//
//        Objects.requireNonNull(mod);    // Allegedly good for checking nulls
//        return mod.getIsBusy();
//    }
//
//
//    // Returns false is moderator is not open to working, else true.
//    @Operation(summary = "Check if a Mod is working. True if working, else false.")
//    @GetMapping(path = "/moderator/openToWork/{modId}")
//    boolean checkIfOpenToWork(@PathVariable Integer modId) {
//        Moderator mod = moderatorRepository.findById(modId).orElse(null);
//
//        Objects.requireNonNull(mod);    // Allegedly good for checking nulls
//        return mod.getOpenToWork();
//    }
//
//

    @Operation(summary = "Check if a user is a mod. Returns true if mod, else false.")
    @GetMapping(path = "/moderator/isMod/{userId}")
    Boolean checkIfMod(@PathVariable Integer userId) {
        if(userId == null) { return null; }

        Moderator mod = moderatorRepository.findById(userId).orElse(null);

        // If User is not in Moderator Table, return false (not a mod)
        if (mod == null) { return false; }
        // else return true (is a mod)
        return true;
    }

//
//
//    // Return the current task assigned to a moderator
//    @Operation(summary = "Return the current task assigned to moderator. Returns ID of a note.")
//    @GetMapping(path = "/moderator/getTask/{modId}")
//    Integer getTask(@PathVariable Integer modId) {
//        if (modId == null) { return null; }
//        Moderator mod = moderatorRepository.findById(modId).orElse(null);
//        Objects.requireNonNull(mod);
//
//        return mod.getTask();
//    }
//
//
//    // Change if moderator is busy with a task or not
//    @Operation(summary = "Change flag indicating if a moderator is busy with task or not.")
//    @PatchMapping(path = "/moderator/changeBusy/{modId}")
//    void toggleIsBusy(@PathVariable Integer modId) {
//        Moderator mod = moderatorRepository.findById(modId).orElse(null);
//        Objects.requireNonNull(mod);
//
//        mod.setIsBusy(!mod.getIsBusy());    // toggle boolean
//        moderatorRepository.save(mod);      // save to database
//
//        assignTask();   // Try to assign a task to available moderators
//    }
//
//
//    @Operation(summary = "Change flag indicating if a Mod is open to work or not.")
//    @PatchMapping(path = "/moderator/changeCanWork/{modId}")
//    void toggleCanWork(@PathVariable Integer modId) {
//        Moderator mod = moderatorRepository.findById(modId).orElse(null);
//        Objects.requireNonNull(mod);
//
//        mod.setOpenToWork(!mod.getOpenToWork());    // toggle boolean
//        moderatorRepository.save(mod);
//
//        assignTask();   // Try to assign a task to available moderators
//    }
//
//
//    @Operation(summary = "Change flag indicating a Mod has completed the task being worked on.")
//    @PatchMapping(path = "/moderator/taskResolved/{modId}")
//    void taskResolved(@PathVariable Integer modId) {
//        Moderator mod = moderatorRepository.findById(modId).orElse(null);
//        Objects.requireNonNull(mod);
//
//        mod.setTask(null);      // Clear task assigned to moderator
//        mod.setIsBusy(false);   // Moderator no longer busy
//        moderatorRepository.save(mod);  // Save status of assigned task
//        assignTask();
//    }
//
//
//    @Operation(summary = "Helper method that checks several status flags of moderators and assigns tasks to moderators accordingly.")
//    // TODO: Discuss with team and verify if this is how we want to operate the modQueue
//    // When a moderator updates their status or the taskQueue is updated, call this method
//    void assignTask() {
//        // Find all moderators that are not busy AND are available to work
//        List<Moderator> modsAvailable = moderatorRepository.findByIsBusyAndOpenToWork(false, true);
//
//        for (Moderator moderator : modsAvailable) { // Iterate through list of available mods
//
//            if (Moderator.modQueue.peek() == null) {break;} // If no more tasks in the queue, stop
//
//            moderator.setTask(Moderator.modQueue.poll());   // Take out top queued task and assign to moderator
//            moderator.setIsBusy(true);    // Set to busy
//            moderatorRepository.save(moderator);            // Save status of moderator to database
//        }   // end for
//    }   // end assignTask()
//

}   // end class


