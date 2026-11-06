package com.project1_sd_2.moderation.moderatorAction;

import com.project1_sd_2.moderation.Moderator;
import com.project1_sd_2.moderation.ModeratorRepository;
import com.project1_sd_2.moderation.moderationTask.ModeratorTaskRepository;
import com.project1_sd_2.moderation.moderationTask.ModeratorTaskService;
import com.project1_sd_2.notes.Note;
import com.project1_sd_2.notes.NoteRepository;
import com.project1_sd_2.pin.dynamicPins.chat.Chat;
import com.project1_sd_2.pin.dynamicPins.chat.ChatRepository;
import com.project1_sd_2.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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




    // Get a single note
    public Note getNote(int noteId, int modId) {

        // Check Inputs
        checkModId(modId);
        if (noteId <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get Note. Invalid Note ID. (was 0 or negative)"); }

        Note note = noteRepository.findById(noteId);
        if (note == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Get Note. Note does not exist."); }

        return note;
    }


    // Get a single Chat
    public Chat getChat(int chatId, int modId) {

        // Check Inputs
        checkModId(modId);
        if (chatId <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get Chat. Invalid Chat ID. (was 0 or negative)"); }

        // Get Chat from Database
        Chat chat = chatRepository.findById(chatId);
        if (chat == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Get Chat. Chat does not exist. (was null) "); }

        return chat;
    }


    // Edit a note
    Note editNote(int noteId, String message, int modId) {

    // Check Inputs
    if (noteId <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Edit Note. Invalid Note ID. (was 0 or negative)"); }
    if (message == null || message.isBlank()) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Edit Note. Message is empty or null."); }

    checkModId(modId);

    // Get Note from Database
    Note note = noteRepository.findById(noteId);
    if (note == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Edit Note. Note does not exist. (was null) "); }

    // Update Note
    note.setNote(message);

    // Save updated Note to Database
    noteRepository.save(note);
    return note;
    }


    // Edit Chat
    Chat editChat(int chatId, String message, int modId) {

        // Check Inputs
        checkModId(modId);
        if (chatId <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Edit Chat. Invalid Chat ID. (was 0 or negative)"); }
        if (message == null || message.isBlank()) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Edit Chat. Message is empty or null."); }

        // Get Chat from Database
        Chat chat = chatRepository.findById(chatId);
        if (chat == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Edit Chat. Chat does not exist."); }

        // Update Chat
        chat.setNote(message);

        // Save updated Chat to Database
        chatRepository.save(chat);
        return chat;
    }




    // TODO: implement other methods






    // Helper Methods

    // Totally not duplicate code
    // Check if entered moderator ID exists inside the Moderator Table
    private void checkModId(int modId) {
        boolean modExists = moderatorRepository.existsById(modId);  // True if mod exists, else false
        if (modExists) {
            return;
        } else {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "ACCESS DENIED\nREASON: Entered ID Does Not Have Moderator Privileges");
        }
    }


}
