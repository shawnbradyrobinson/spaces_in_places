package com.project1_sd_2.moderation.moderationTask;

import com.project1_sd_2.moderation.Moderator;
import com.project1_sd_2.moderation.ModeratorRepository;
import com.project1_sd_2.notes.NoteRepository;
import com.project1_sd_2.pin.dynamicPins.chat.ChatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class ModeratorTaskService {


    @Autowired
    ModeratorTaskRepository taskRepository;

    @Autowired
    NoteRepository noteRepository;

    @Autowired
    ChatRepository chatRepository;

    @Autowired
    ModeratorRepository modRepository;

    // Existing (Hard Coded) filter IDs. Use this to check input filter ID for methods that need it.
    private static final Set<Integer> VALID_FILTERS = Set.of(1,2,3,4,5);

    public ModeratorTask postMethod(ModeratorTask task) {

        // Check input fields
        if (task == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task Object (request body) not found"); }
        if (task.getFilterId() == 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Filter ID is missing from input or not formatted correctly"); }
        checkFilter(task.getFilterId());
        if (task.getObjectType() == null) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Object Type is missing from input or not formatted correctly"); }
        if (task.getObjectId() == 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Object ID field is is missing from input or not formatted correctly"); }

        // Check if inputs exist in database
        if (task.getObjectType() == ModeratorTask.ObjectType.NOTE) {    // Check if Note exists
            if (noteRepository.findById(task.getObjectId()) == null) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The Note ID provided does not exist. Note not found"); }
        } else {
            if (chatRepository.findById(task.getObjectId()) == null) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The Chat ID provided does not exist. Chat not found"); }
        }

        // Check if flagged object is already in the queue table
        // If trying to add an already reported task, give the illusion it worked instead of throwing an exception
            // Future work? Increase priority with the magnitude of reports for an object
                // Would have to implement extra logic to make sure objects with the lowest priority still get moderated.
        ModeratorTask existingTask = taskRepository.findByObjectTypeAndObjectId(task.getObjectType(), task.getObjectId());
        if (existingTask != null) {
            return existingTask;
        }

        task.setTaskStatus(ModeratorTask.TaskStatus.QUEUED);    // set status of task
        task.setTimeStamp(LocalDateTime.now());     // set Time Stamp

        taskRepository.save(task);
        return task;
    }


    // Get all tasks
    List<ModeratorTask> getAll(Integer modId) {

        checkModId(modId); // Check that a Mod is calling this method
        return taskRepository.findAll();
    }

    // Get all Queued Tasks by their Filter ID
    List<ModeratorTask> getAvailableTasksByFilter(int filterId) {
        checkFilter(filterId);
        return taskRepository.findByFilterIdAndStatus(filterId, ModeratorTask.TaskStatus.QUEUED);
    }

    // Get next task in queue (by Filter ID)    (also make sure they are queued and not assigned).
    public ModeratorTask getNextTask(int filterId) {

        // Check input fields
        if (filterId == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Filter ID is missing from input or not formatted correctly");
        }
        checkFilter(filterId);

        ModeratorTask oldestTask = null;
        List<ModeratorTask> tasks;
        tasks = taskRepository.findByFilterIdAndStatus(filterId, ModeratorTask.TaskStatus.QUEUED);

        // Find oldest task within the tasks
        for (ModeratorTask task : tasks) {  // For each task inside of tasks...
            if (oldestTask == null) { oldestTask = task; }  // First iteration

            // Finding and returning task with the oldest time stamp
            if (task.getTimeStamp().isBefore(oldestTask.getTimeStamp())) {
                oldestTask = task;
            }
        }

        return oldestTask;
    }


    // Get Task by its ID
    ModeratorTask getTaskById(int id) {
        if (id == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Task ID is missing from input or not formatted correctly");
        }
        return taskRepository.findById(id);
    }


    // Change the TaskStatus of a task to assign (Part of assigning a task to a moderator).
    void changeTaskStatusToAssigned(int id) {
        if (id == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Task ID is missing from input or not formatted correctly");
        }

        ModeratorTask task = taskRepository.findById(id);
        task.setTaskStatus(ModeratorTask.TaskStatus.ASSIGNED);
        taskRepository.save(task);
    }


    // Change the TaskStatus of a task
    void changeTaskStatusToUnassigned(int id) {
        if (id == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Task ID is missing from input or not formatted correctly");
        }

        ModeratorTask task = taskRepository.findById(id);
        task.setTaskStatus(ModeratorTask.TaskStatus.QUEUED);
        taskRepository.save(task);
    }


    // Delete a Task
    @Transactional
    public void deleteTask(int id) {
        taskRepository.deleteById(id);
    }




    // Helper Methods

    private static void checkFilter(int filterId) {
        if (VALID_FILTERS.contains(filterId)) {  // if filter ID is valid
            return;
        } else { // Throw exception
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Filter ID Entered: " + filterId);

        }
    }

    // Check if entered moderator ID exists inside the Moderator Table
    private void checkModId(Integer modId) {
        if ( (modId == null) || (modId < 0)) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "CheckModId Failed. Empty Moderator ID field. (was null or negative) "); }
        boolean modExists = modRepository.existsById((int)modId);  // True if mod exists, else false
        if (modExists) {
            return;
        } else {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "ACCESS DENIED\nREASON: Entered ID Does Not Have Moderator Privileges");
        }
    }

}
