package com.project1_sd_2.moderation.moderationTask;

/*
Notes to self:
What is the point of these classes?
  - Replace moderation queue
      - Hold Object ID
      - Hold Object Type (note, chat, etc.) --> Keep it open-ended for future additions
      - Hold Filter of Pin that object came from
          - Do this to assign tasks to specific moderators
          - Also have an easy way to add different/new filters (enum)
      - Have a way to express the status of a task
          - Easy way to prevent the same task from being assigned to multiple moderators
      - Have a time stamp to know the exact ordering
          - Queue data structure no longer exists; other means to logically implement queue behavior must be used.
          - Also makes it relatively straight forward to put a task back into 'queue' if the task progress is interrupted

What does this class need to do?
  - C                           (create)
      - Post a new task
  - R                           (read)
      - Get by ID
      - Get next item to moderate
          - Need logic to search by FilterId and TimeStamp and Queued
  - U                           (update)
      - Update Status
  - D                           (delete)
      - Delete completed tasks
  - L                           (list)
      - List by filter ID
      - List by Object type? (might as well have a method to do it in case frontend needs it)
      -

 */

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ModeratorTaskController {

    @Autowired
    ModeratorTaskService taskService;


    /**
     * Get all tasks in Moderation Queue
     * @return A list of all tasks in the Moderation Queue
     */
    @Operation(summary = "Get all tasks in Moderation Queue")
    @GetMapping(path = "/moderatorTasks/modCheck")
    List<ModeratorTask> getAllTasks(@RequestParam Integer modId) {
        return taskService.getAll(modId);
    }


    /**
     * Get Next Task in Queue for a specific filter ID
     * @param filterId The ID of the filter the moderator is open to moderating
     * @return The next task in the moderation queue of a specific filter ID that needs to be moderated
     */
    @Operation(summary = "Get Next Task in Queue for a specific filter ID")
    @GetMapping(path = "/moderatorTasks/nextTask/{filterId}")
    ModeratorTask getNextTask(@PathVariable int filterId) {
        return taskService.getNextTask(filterId);
    }


    /**
     * Get a task by its Task ID
     * @param id ID of the task wanting to get
     * @return The task of the entered ID
     */
    @Operation(summary = "Get a task by its Task ID")
    @GetMapping(path = "/moderatorTasks/taskId/{id}")
    ModeratorTask getTask(@PathVariable int id) {
        return taskService.getTaskById(id);
    }


    /**
     * Get a list of Available (Queued) Tasks by their Filter ID
     * @param filterId Filter ID of Tasks to grab
     * @return A list of Queued Tasks that all have the same Filter ID
     */
    @Operation(summary = "Get a list of tasks by their assigned filter")
    @GetMapping(path = "/moderatorTasks/filter/{filterId}")
    List<ModeratorTask> getTaskByFilter(@PathVariable int filterId) { return taskService.getAvailableTasksByFilter(filterId); }


    /**
     * <br> Create a new task to moderate
     * <br> Handled inside ModeratorTaskService class
     * <br> Format:
     * {
     *      "FilterId":     1,
     *      "ObjectType":   "OBJECT",     // Currently either "NOTE" or "CHAT"
     *      "ObjectId":     15
     * }
     * @param task Moderator Task Request Body. Needs the Object Type, Object ID, and Filter ID
     * @return A complete Moderator Task Object
     */
    @Operation(summary = "Create a new task to moderate")
//    @PostMapping(path = "/moderatorTasks")
    ModeratorTask createTask(@RequestBody ModeratorTask task) {
        task = taskService.postMethod(task);
        return task;
    }


    /**
     * Change the status of a task to assigned (i.e. a moderator is working on this task)
     * @param id ID of the task to be assigned
     */
    @Operation(summary = "Change the status of a task to assigned (i.e. a moderator is working on this task)")
    @PatchMapping(path = "/moderatorTasks/assign/taskId/{id}")
    void changeTaskStatusToAssigned(@PathVariable int id) {
        taskService.changeTaskStatusToAssigned(id);
    }


    /**
     * Change the status of a task to unassigned (i.e. the work session has been interrupted)
     * @param id ID of the task to be unassigned
     */
    @Operation(summary = "Change the status of a task to unassigned (i.e. the work session has been interrupted)")
    @PatchMapping(path = "/moderatorTasks/unassign/taskId/{id}")
    void changeTaskStatusToQueued(@PathVariable int id) {
        taskService.changeTaskStatusToUnassigned(id);
    }


    /**
     * Delete a task by its ID.
     * Currently plan on using this to remove completed tasks from the queue (table)
     * @param id ID of the task to delete
     */
    @Operation(summary = "Delete a task by its ID")
//    @DeleteMapping(path = "/moderatorTasks/taskId/{id}")
    void deleteTask(@PathVariable int id) {
        taskService.deleteTask(id);
    }


}
