package com.project1_sd_2.moderation.moderatorAction;

import com.project1_sd_2.notes.Note;
import com.project1_sd_2.pin.dynamicPins.chat.Chat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//import jakarta.servlet.http.HttpSession;
//COMMENT FROM SHAWN FOR CI-CD TESTING PURPOSES 

/**
 * 
 * BLAH BLAH BLAH NEW COMMENT FROM SHAWN FOR CI-CD PUSHING FEEL FREE TO DELETE 
 * 
 * 
 * 
 */

/**
 * 
 * 
 * 
 * 
 * big test big test big test 
 * 
 * 
 * 
 * 
 */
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


    // L        (list)
        // Mixed in with R (read)

    @Autowired
    private ModeratorActionService modActionService;


    /**
     * Get a single note for a moderator to review
     * @param noteId ID of the Note being retrieved
     * @param modId ID of the Moderator requesting the Note
     * @return Note object
     */
    @GetMapping(path ="/moderators/notes/{noteId}/modCheck")
    Note getNote(@PathVariable int noteId, @RequestParam int modId) {
        return modActionService.getNote(noteId, modId);
    }


    /**
     * Return a list of Notes connecting the Root Note and Reported Note
     * @param noteId ID of the Reported Note
     * @param modId ID of the Moderator Requesting the list of Notes
     * @return A list of Notes connecting the Root Note and Reported Note
     */
    @GetMapping(path ="/moderators/noteTree/top/{noteId}/modCheck")
    List<Note> GetTopNoteTree (@PathVariable Integer noteId, @RequestParam Integer modId) { return modActionService.getTopNoteTree(noteId, modId); }



//    /**
//     * Return a list of Notes connecting the Root Note and Reported Note, AND ALL Notes in subtree starting at the Reported Note
//     * @param noteId ID of the Reported Note
//     * @param modId ID of the Moderator Requesting the list of Notes
//     * @return A list of Notes connecting the Root Note and Reported Note AND entire subtree of Notes starting the Reported Note
//     */
//    @GetMapping(path ="/moderators/noteTree/{noteId}/modCheck")
//    List<Note> GetNoteTree (@PathVariable Integer noteId, @RequestParam Integer modId) { return modActionService.getNoteTree(noteId, modId); }


    /**
     * Get a Chat for a moderator to review
     * @param chatId ID of the Chat being retrieved
     * @param modId ID of the Moderator requesting the Chat
     * @return Chat object
     */
    @GetMapping(path ="/moderators/chats/{chatId}/modCheck")
    Chat getChat(@PathVariable Integer chatId, @RequestParam Integer modId) { return modActionService.getChat(chatId, modId); }


    /**
     * Get a list of Chats
     * @param chatId ID of reported Chat
     * @param modId ID of the moderator requesting the Chats
     * @return A list of Chat objects. Pull list from all Chats sent in the same lobby as the reported Chat
     */
    @GetMapping(path = "/moderators/chats/all/{chatId}/modCheck")
    List<Chat> getChats(@PathVariable Integer chatId, @RequestParam Integer modId) { return modActionService.getChats(chatId, modId); }


    /**
     * ID of the Note being edited
     * @param noteId ID of the Note being edited
     * @param message Replacement text
     * @param modId Updated Note
     * @return Updated Note
     */
    @PatchMapping(path = "/moderators/notes/{noteId}/modCheck")
    Note editNote(@PathVariable Integer noteId, @RequestBody String message, @RequestParam Integer modId) {
        return modActionService.editNote(noteId, message, modId);
    }


    /**
     * Edit the message of a Chat
     * @param chatId ID of the Chat being edited
     * @param message Replacement message
     * @param modId ID of the Moderator
     * @return Updated Chat
     */
    @PatchMapping(path = "/moderators/chats/{chatId}/modCheck")
    Chat editChat(@PathVariable Integer chatId, @RequestBody String message, @RequestParam Integer modId) {
        return modActionService.editChat(chatId, message, modId);
    }


    /**
     * Delete a Chat
     * @param chatId ID of the Chat to be deleted
     * @param modId ID of the Mod calling this method
     */
    @DeleteMapping(path = "/moderators/chats/{chatId}/modCheck")
    void deleteChat(@PathVariable Integer chatId, @RequestParam Integer modId) { modActionService.deleteChat(chatId, modId); }


    /**
     * Delete a Note
     * @param noteId ID of the Note to be deleted
     * @param modId ID of the Mod calling this method
     */
    @DeleteMapping(path = "/moderators/notes/{noteId}/modCheck")
    void deleteNote(@PathVariable Integer noteId, @RequestParam Integer modId) { modActionService.deleteNote(noteId, modId); }

}
