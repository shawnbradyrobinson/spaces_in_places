package com.project1_sd_2.moderation;

import com.project1_sd_2.moderation.moderationTask.ModeratorTask;
import com.project1_sd_2.moderation.moderationTask.ModeratorTaskController;
import com.project1_sd_2.moderation.moderationTask.ModeratorTaskRepository;
import com.project1_sd_2.moderation.moderationTask.ModeratorTaskService;
import com.project1_sd_2.notes.NoteRepository;
import com.project1_sd_2.pin.dynamicPins.chat.ChatRepository;
import com.project1_sd_2.user.User;
import com.project1_sd_2.user.UserController;
import com.project1_sd_2.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ModeratorService {

    @Autowired
    private ModeratorRepository moderatorRepository;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ModeratorTaskService modTaskService;

    @Autowired
    private ModeratorTaskController modTaskController;

    @Autowired
    private ModeratorTaskRepository modTaskRepository;


    /**
     * Create a new Moderator
     * Pull in a User from the User Table
     * @param mod Moderator request body as an input for creating a new mod
     * @param modId Moderator ID input to confirm a Moderator called the method
     * @return The new Moderator object
     */
    public Moderator createMod(Moderator mod, Integer modId) {

        // Check inputs
        checkModId(modId);

        // Check request body
        if (mod == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Create Mod Failed. Empty or incorrect request body for Mod Post. (was null) "); }
        if (mod.getUserId() < 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Create Mod Failed. Empty or incorrect User ID field entered. (was 0) "); }

        // Check user
        User user = userRepository.findById(mod.getUserId());
        if (user == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Create Mod Failed. A User does not exist for entered User ID. (User was null) "); }

        // Check filter
        if (mod.getModFilter() == 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Create Mod Failed. Empty or incorrect ModFilter ID field entered. (was 0) "); }
        // TODO: check if filter actually exists

        mod.setTask(null);  // No task assigned
        mod.setUser(user);  // Lock in user

        // Update and save user type status
        user.setUserType('M');
        userRepository.save(user);

        moderatorRepository.save(mod);
        return mod;
    }


    /**
     * Get a list of all current Moderators
     * @return A list of all Moderators
     */
    public List<Moderator> listAllMods(Integer modId) {
        checkModId(modId);  // Check input
        return moderatorRepository.findAll();
    }


    /**
     * Find and return a Moderator by a modId
     * @param id ID of the Moderator object wanting to get
     * @param modId ID of the Moderator calling this method
     * @return A Moderator object with the entered ID
     */
    public Moderator getModById(Integer id, Integer modId) {

        // Check inputs
        checkModId(modId);
        checkModId(id);

        // Get Moderator
        Moderator mod = moderatorRepository.findById((int)id);
        if (mod == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "A Moderator does not exist for entered Mod ID (Mod was null) "); }

        return mod;
    }


    /**
     * Find and return a Moderator by a userId
     * @param userId ID of the User object inside the Moderator object
     * @param modId ID of the Moderator calling this method
     * @return A Moderator object with the entered userId
     */
    public Moderator getModByUserId(Integer userId, Integer modId) {

        // Check inputs
        checkModId(modId);
        if ( (userId == null) || (userId < 0) ) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect User ID field entered (was 0) "); }

        // Get mod
        Moderator mod = moderatorRepository.findByUser_id(userId);
        if (mod == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "A Moderator does not exist for entered User ID (User was null) "); }

        return mod;
    }


    /**
     * Change the assigned filter of a Moderator
     * @param body Request Body holding necessary fields to change filter of a Moderator
     * @param modId ID of the Moderator calling this method
     */
    public void changeFilter(Moderator body, Integer modId) {

        // Check inputs
        checkModId(modId);
        if (body == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect request body (was null) "); }
        if (body.getModFilter() == 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect ModFilter ID field entered (was 0) "); }
        if (body.getId() == 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect Mod ID field entered (was 0) "); }

        // Find and Check if Mod exists
        Moderator mod = moderatorRepository.findById(body.getId());
        if (mod == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "A Moderator does not exist for entered Mod ID (Mod was null) "); }

        if (mod.getModFilter() == body.getModFilter()) { return; }  // If changing it to the same filter, prevent an extra DB access and return

        mod.setModFilter(body.getModFilter());  // assign new filter
        moderatorRepository.save(mod);
    }


    /**
     *
     * @param modId ID of the moderator calling this method and being assigned a task
     * @return New Moderator object after assigning a task
     */
    public Moderator assignTask(Integer modId) {

        // Check inputs
        checkModId(modId);

        // Grab mod from Database
        Moderator mod = moderatorRepository.findById((int)modId);
        if (mod == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Assign Moderator a Task Failed. Moderator Does Not Exist for Entered Mod ID (Mod object from database was null) "); }

        // Check if mod already has a task
        if (mod.getTask() != null) { throw new ResponseStatusException(HttpStatus.CONFLICT, "Assign Moderator a Task Failed. Moderator is Already Assigned a Task. "); }

        // Grab oldest queued task with mod's filterId
        ModeratorTask task = modTaskService.getNextTask(mod.getModFilter());
        if (task == null) { return mod; }   // If no task exist, return mod without assignment

        // Change Task Status to ASSIGNED
        task.setTaskStatus(ModeratorTask.TaskStatus.ASSIGNED);
        modTaskRepository.save(task);

        // Assign the task to the moderator
        mod.setTask(task);
        moderatorRepository.save(mod);

        return mod;
    }


    // Delete task from ModeratorTask Table
    @Transactional
    public void deleteTask(Integer modId) {

        // Check Inputs
        checkModId(modId);

        // Get Mod
        Moderator mod = moderatorRepository.findById((int)modId);
        if (mod == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Complete Task. Moderator does not exist for the Mod ID entered. (was null) "); }

        // Get Task
        ModeratorTask task = mod.getTask();
        if (task == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Complete Task. Moderator does not have an assigned task. (was null) "); }
        int taskId = task.getId();
        if (taskId <= 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Complete Task. Task of Moderator has an invalid Task ID. (was 0 or negative) " ); }

        // Remove Relationship      Not doing so causes SpringBoot/Hibernate to bitch and moan in the form of exceptions
        mod.setTask(null);
        moderatorRepository.save(mod);

        // Delete Task
        modTaskService.deleteTask(taskId);

        mod.setTask(null);  // Unassign task from moderator
        moderatorRepository.save(mod);
    }


    // Remove a Moderator from the Moderator Table
    @Transactional
    public void removeModerator(Integer id, Integer modId) {

        // Check inputs
        checkModId(modId);
        if ( (id == null) || (id <= 0) ) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Remove Moderator. ID of Moderator to be removed is invalid. (was 0 or negative) "); }

        Moderator mod = moderatorRepository.findById((int)id);
        if (mod == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Remove Moderator. Moderator does not exist for the Mod ID entered. (was null) "); }

        User user = mod.getUser();
        if (user == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Remove Moderator. User does not exist for the Moderator entered. (was null) "); }

        // Remove relationship with User Table
        mod.setUser(null);

        // Check if moderator is assigned to a task
        ModeratorTask task = mod.getTask();
        if (task != null) {
            // Unassign and requeue task
            task.setTaskStatus(ModeratorTask.TaskStatus.QUEUED);
            modTaskRepository.save(task);
        }

        moderatorRepository.deleteById(id); // Delete moderator

        // Change user back to a normal user
        user.setUserType('U');
        userRepository.save(user);
    }

//    // Extremely unsafe method. Comment out after done.
//    // Use for putting first mod into moderator table (for testing)
//    Moderator createOriginalMod(Moderator mod) {
//
//        // Check request body
//        if (mod == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect request body for Mod Post (was null) "); }
//        if (mod.getUserId() == 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect User ID field entered (was 0) "); }
//
//        // Check user
//        User user = userRepository.findById(mod.getUserId());
//        if (user == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "A User does not exist for entered User ID (User was null) "); }
//
//        // Check filter
//        if (mod.getModFilter() == 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect ModFilter ID field entered (was 0) "); }
//        // TODO: check if filter actually exists
//
//        mod.setTask(null);  // No task assigned
//        mod.setUser(user);  // Lock in user
//
//        // Update and save user type status
//        user.setUserType('M');
//        userRepository.save(user);
//
//        moderatorRepository.save(mod);
//        return mod;
//    }







    // Helper Methods

    // Check if entered moderator ID exists inside the Moderator Table
    private void checkModId(Integer modId) {
        if ((modId == null) || (modId < 0)) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "CheckModId Failed. Empty Moderator ID field. (was null or negative) "); }
        boolean modExists = moderatorRepository.existsById((int)modId);  // True if mod exists, else false
        if (modExists) {
            return;
        } else {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "ACCESS DENIED\nREASON: Entered ID Does Not Have Moderator Privileges");
        }
    }

}
