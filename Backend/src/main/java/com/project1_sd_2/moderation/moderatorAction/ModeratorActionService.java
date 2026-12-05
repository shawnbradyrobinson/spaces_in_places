package com.project1_sd_2.moderation.moderatorAction;

import com.project1_sd_2.moderation.Moderator;
import com.project1_sd_2.moderation.ModeratorRepository;
import com.project1_sd_2.moderation.moderationTask.ModeratorTaskRepository;
import com.project1_sd_2.moderation.moderationTask.ModeratorTaskService;
import com.project1_sd_2.notes.Note;
import com.project1_sd_2.notes.NoteController;
import com.project1_sd_2.notes.NoteRepository;
import com.project1_sd_2.pin.dynamicPins.chat.Chat;
import com.project1_sd_2.pin.dynamicPins.chat.ChatController;
import com.project1_sd_2.pin.dynamicPins.chat.ChatRepository;
import com.project1_sd_2.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

@Service
public class ModeratorActionService {

    @Autowired
    private ModeratorTaskRepository taskRepository;

    @Autowired
    private ModeratorTaskService modTaskService;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ModeratorRepository moderatorRepository;

    @Autowired
    private ChatController chatController;

    @Autowired
    private NoteController noteController;



    // Get a single note
    public Note getNote(Integer noteId, Integer modId) {

        // Check Inputs
        checkModId(modId);
        if ( (noteId == null) || (noteId <= 0) ) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get Note. Invalid Note ID. (was 0 or negative)"); }

        Note note = noteRepository.findById((int)noteId);
        if (note == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Get Note. Note does not exist."); }

        return note;
    }


    /**
     * Get list containing the chat and all it's parents
     * @param noteId ID of the reported note
     * @param modId ID of the Mod calling this method
     * @return A list of Notes connecting the Root of the note tree and the reported note
     */
    public List<Note> getTopNoteTree(Integer noteId, Integer modId) {

        // Check inputs
        checkModId(modId);
        if ( (noteId == null) || (noteId <= 0) ) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get Note Tree. Invalid Note ID. (was null, 0, or negative)"); }

        // Get Note
        Note note = noteRepository.findById((int)noteId);
        if (note == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Get Note Tree. Failed to get Note from Note ID. (Note note was null)"); }

        // Create List to fill and return
        List<Note> noteTree = new ArrayList<>();

        // First go up tree
        Stack<Note> noteStack = new Stack<>();  // Use a stack to add objects to list from root down
        Note currentNote = note;    // Create another note for stack. Don't want to lose entered note

        while (currentNote.getParentId() != null) {
            noteStack.push(currentNote);    // Add Parent Note to stack
            int nextNoteId = currentNote.getParentId();     // Get Parent Note ID
            currentNote = noteRepository.findById(nextNoteId);  // Get Parent Note
        }

        noteStack.push(currentNote); // Add the root note to the stack

        while (!noteStack.empty()) {
            noteTree.add(noteStack.pop());  // First element of list is top element in stack (the root)
        }

        return noteTree;
    }


    // Get a single Chat
    public Chat getChat(Integer chatId, Integer modId) {

        // Check Inputs
        checkModId(modId);
        if ( (chatId == null) || (chatId <= 0) ) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get Chat. Invalid Chat ID. (was 0 or negative)"); }

        // Get Chat from Database
        Chat chat = chatRepository.findById((int)chatId);
        if (chat == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Get Chat. Chat does not exist. (was null) "); }

        return chat;
    }


    // Get a list (all) Chats from the lobby of the reported Chat
    public List<Chat> getChats(Integer chatId, Integer modId) {
        checkModId(modId);
        if ( (chatId == null) || (chatId <= 0) ) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get a List of Chats. Invalid Chat ID. (was 0 or negative)"); }
        Chat chat = chatRepository.findById((int)chatId);
        if (chat == null) {throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Get a List of Chats. Chat does not exist. (was null) "); }

        return chatRepository.findAllByLobbyId(chat.getLobbyId());
    }


    // Edit a note
    Note editNote(Integer noteId, String message, Integer modId) {

        // Check Inputs
        if ( (noteId == null) || (noteId <= 0) ) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Edit Note. Invalid Note ID. (was 0 or negative)"); }
        if (message == null || message.isBlank()) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Edit Note. Message is empty or null."); }

        checkModId(modId);

        // Get Note from Database
        Note note = noteRepository.findById((int)noteId);
        if (note == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Edit Note. Note does not exist. (was null) "); }

        // Update Note
        note.setNote(message);

        // Save updated Note to Database
        noteRepository.save(note);
        return note;
    }


    // Edit Chat
    Chat editChat(Integer chatId, String message, Integer modId) {

        // Check Inputs
        checkModId(modId);
        if ( (chatId == null) || (chatId <= 0) ) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Edit Chat. Invalid Chat ID. (was 0 or negative)"); }
        if (message == null || message.isBlank()) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Edit Chat. Message is empty or null."); }

        // Get Chat from Database
        Chat chat = chatRepository.findById((int)chatId);
        if (chat == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Edit Chat. Chat does not exist."); }

        // Update Chat
        chat.setNote(message);

        // Save updated Chat to Database
        chatRepository.save(chat);
        return chat;
    }


    // Delete a Chat
    void deleteChat(Integer chatId, Integer modId) {

        // Check Inputs
        checkModId(modId);
        if ( (chatId == null) || (chatId <= 0) ) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Delete Chat. Invalid Chat ID. (was 0 or negative)"); }

        // Get Chat from Database
        Chat chat = chatRepository.findById((int)chatId);
        if (chat == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Delete Chat. Chat does not exist."); }

        chatController.deleteChat(chatId);
        chatRepository.flush(); // Immediately complete any pending updates for noteRepository in database

        // Update Chat. Ensure it got deleted
        chat = chatRepository.findById((int)chatId);
        if (chat != null) {throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Delete Chat. ChatController.deleteChat returned failure." ); }
    }


    // Delete a Note
    void deleteNote(Integer noteId, Integer modId) {

        // Check Inputs
        checkModId(modId);
        if ( (noteId == null) || (noteId <= 0) ) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Delete Note. Invalid Note ID. (was 0 or negative)"); }

        // Get Note from Database
        Note note = noteRepository.findById((int)noteId);
        if (note == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Delete Note. Note does not exist."); }

        noteController.deleteNote(noteId);  // Delete note
        noteRepository.flush(); // Immediately complete any pending updates for noteRepository in database

        // Update Note. Ensure it got deleted
        note = noteRepository.findById((int)noteId);
        if (note != null) {throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Delete Note. NoteController.deleteNote returned failure." ); }
    }




    // Extra method. Likely to not be used anyway :(
//    /**
//     *
//     * @param noteId ID of the reported note
//     * @param modId ID of the Mod calling this method
//     * @return Return a list of Notes connecting the Root Note and Reported Note, AND ALL Notes in subtree starting at the Reported Note
//     */
//    public List<Note> getNoteTree(Integer noteId, int modId) {
//
//        // Get Top of Note Tree
//        List<Note> noteTree = getTopNoteTree(noteId, modId);
//
//        // Get Bottom of Note Tree
//
//        List<Note> childNoteTree = getChildNoteTree(noteId);
    ////        int childNoteId = noteId;
    ////        while ( (noteRepository.findFirstByParentId(childNoteId) != null)
//
//        return noteTree;
//    }

    // Helper Methods

    // Totally not duplicate code
    // Check if entered moderator ID exists inside the Moderator Table
    private void checkModId(Integer modId) {

        if ((modId == null) || (modId < 0)) { throw new ResponseStatusException(HttpStatus.FORBIDDEN, "ACCESS DENIED\nREASON: Entered ID Does Not Have Moderator Privileges");}

        boolean modExists = moderatorRepository.existsById(modId);  // True if mod exists, else false

        if (modExists) { }  // nop
        else { throw new ResponseStatusException(HttpStatus.FORBIDDEN, "ACCESS DENIED\nREASON: Entered ID Does Not Have Moderator Privileges"); }
    }

}
