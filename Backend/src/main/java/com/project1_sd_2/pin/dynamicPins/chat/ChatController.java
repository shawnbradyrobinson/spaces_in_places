package com.project1_sd_2.pin.dynamicPins.chat;

import com.project1_sd_2.moderation.moderationTask.ModeratorTask;
import com.project1_sd_2.moderation.moderationTask.ModeratorTaskController;
import com.project1_sd_2.moderation.moderationTask.ModeratorTaskRepository;
import com.project1_sd_2.moderation.moderationTask.ModeratorTaskService;
import com.project1_sd_2.pin.dynamicPins.DynamicPin;
import com.project1_sd_2.pin.dynamicPins.DynamicPinRepository;
import com.project1_sd_2.pin.dynamicPins.lobby.Lobby;
import com.project1_sd_2.pin.dynamicPins.lobby.LobbyRepository;
import com.project1_sd_2.pin.dynamicPins.lobbyParticipant.LobbyParticipant;
import com.project1_sd_2.pin.dynamicPins.lobbyParticipant.LobbyParticipantRepository;
import com.project1_sd_2.user.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

/**
 * Class used to control functionality of chats
 * 
 * @author Isaiah Pridie
 */

@RestController
public class ChatController {

    @Autowired
    ChatRepository chatRepository;

    @Autowired
    LobbyRepository lobbyRepository;

    private static final String success = "{\"message\":\"success\"}";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LobbyParticipantRepository lobbyParticipantRepository;

    @Autowired
    private DynamicPinRepository dynamicPinRepository;

    @Autowired
    private ModeratorTaskRepository modTaskRepository;

    @Autowired
    private ModeratorTaskController modTaskController;

    @Autowired
    private ModeratorTaskService modTaskService;


    /**
     * Get ALL Chats
     * @return A list of Chats from all Lobbies
     */
    @Operation(summary = "Get ALL Chats")
    @GetMapping(path = "/chats")
    List<Chat> getAllChats() {
        return chatRepository.findAll();
    }


    /**
     * Get All Chats with a specified Sub-String in it
     * @param keyword Keyword is a substring to look for in the notes. Think of as argument for CTRL + F
     * @return A list of Chat(s) that contains this keyword
     */
    @Operation(summary = "Get All Chats with a specified Sub-String in it")
    @GetMapping(path = "/chats/keyword/{keyword}")
    List<Chat> getChatsByNote(@PathVariable String keyword) {
        return chatRepository.findAllByNoteContainingIgnoreCase(keyword);
    }


    /**
     * Create a new Chat.
     * <br>Request Body Syntax:
     * <br>     {                                           <ul>
     *              "LobbyId": int,
     * <br>         "UserId":  int,
     * <br>         "Note":    "String"
     * </ul>    }
     *
     * @param chat Request Body sent from Frontend to create a new chat
     * @return A new Chat
     */
    @Operation(summary = "Create a new Chat.")
    @PostMapping(path = "/chats")
    Chat newChat(@RequestBody Chat chat) {

        // Check if chat even exists
        if (chat == null) { return null; }
        if (chat.getId() != 0) { return null; }
        if (chat.getNote() == null) { return null; }

        // Check inputs
        if (chat.getUserId() == 0) { return null; }
        if (chat.getLobbyId() == 0) { return null; }

        // Check if lobby object even exists
        Lobby lobby = lobbyRepository.findById(chat.getLobbyId());
        if (lobby == null) { return null; }

        // Check if user is in the correct Lobby  (Check for user in Lobby Participant table
        if (userRepository.findById(chat.getUserId()) == null) { return null; }
        LobbyParticipant participant = lobbyParticipantRepository.findFirstByUser_Id(chat.getUserId());
        if (participant == null) { return null; }
        if (participant.getLobby().getId() != chat.getLobbyId()) { return null; }   // if the two IDs do not match

        chat.setIsFlagged(false);   // By default, a chat is (intuitively) not flagged for moderation
        chatRepository.save(chat);
        return chat;
    }


    /**
     * Flag a chat as needing to be moderated.
     * <br>This method sets the "isFlagged" variable to true.
     * @param chatId ID of the Chat needing to be flagged
     */
    @Operation(summary = "Flag a chat as needing to be moderated.")
    @PatchMapping(path = "/chats/flag/{chatId}")
    void flagChat(@PathVariable int chatId) {
        if (chatId > 0) {   // Check chatId is valid
            Chat chat = chatRepository.findById(chatId);
            if (chat != null) { // Check Chat is valid
                chat.setIsFlagged(true);
                chatRepository.save(chat);

                chatFlagHandler(chatId);    // Call method directly below me to handle the flag
            }
        } // end initial if statement
    } // end method


    /**
     * Flag a chat as needing to be moderated.
     * @param chatId ID of the Chat needing to be flagged.
     */
    @Operation(summary = "Flag a chat as needing to be moderated.")
//    @PatchMapping(path = "/chats/unFlag/{chatId}")
    void chatFlagHandler(@PathVariable int chatId) {
        if (chatId != 0) {   // Check chatId is valid
            Chat chat = chatRepository.findById(chatId);
            if (chat != null) { // Check Chat is valid

                // Check if a moderator task already exists for this object
                ModeratorTask taskCheck;
                taskCheck = modTaskRepository.findByObjectTypeAndObjectId(ModeratorTask.ObjectType.CHAT, chatId);
                if (taskCheck != null) { return; }   // A report task has already been created


                // Make post to Moderator Task Table
                ModeratorTask task = new ModeratorTask();

                // Set Filter ID:
                    // Get Dynamic Pin
                    int lobbyId = chat.getLobbyId();    // Get Lobby ID
                    if (lobbyId <= 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Flagging a Chat Failed. Lobby ID of Chat does not exist. (was 0 or negative) ") ;}
                    DynamicPin dynPin = dynamicPinRepository.findByLobby_Id(lobbyId);
                    if (dynPin == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Flagging a Chat Failed. DynamicPin of Chat does not exist. (was null) "); }
                    int filterId = dynPin.getFilterId();
                    if (filterId <= 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Flagging a Chat Failed. FilterID of DynamicPin of Chat does not exist. (was 0 or negative) "); }

                task.setFilterId(filterId);

                // Set Object Type (chat)
                task.setObjectType(ModeratorTask.ObjectType.CHAT);

                // Set Object ID
                task.setObjectId(chatId);

                // Set default fields and save to task repository
                modTaskService.postMethod(task);

            chat.setIsFlagged(false);
            chatRepository.save(chat);
            }
        } // end initial if statement
    } // end method


    /**
     * Patch a Chat note.
     * @param chatId ID of the chat needing to be changed
     * @return The updated Chat
     */
    @Operation(summary = "Patch a Chat note.")
    @PatchMapping(path = "/chats/note/{chatId}")
    String patchNoteChat(@PathVariable int chatId, @RequestBody String newNote){
        if (chatId == 0) { return null; }
        if (newNote == null) { newNote = ""; }  // Make the note blank

        Chat chat = chatRepository.findById(chatId);
        if (chat == null) { return null; }

        chat.setNote(newNote);
        chatRepository.save(chat);
        return newNote;
    }


    /**
     * Change the Lobby a chat is in.
     * <br>Not helpful currently. May be in the future if merging pins/lobbies can be a future feature or somehow useful.
     * @param chatId ID of the chat being moved.
     * @param newLobbyId ID of the lobby the chat is being moved to.
     * @return An updated Chat object.
     */
    @Operation(summary = "Change the Lobby a chat is in.")
    @PatchMapping(path = "/chats/{chatId}/newLobby/{newLobbyId}")
    Chat changeChatLobby(@PathVariable int chatId, @PathVariable int newLobbyId) {

        // Check if IDs are passed in correctly
        if (newLobbyId == 0) { return null; }
        if (chatId == 0) { return null; }

        // Check if Objects referenced by given IDs exist
        Chat chat = chatRepository.findById(chatId);
        if (chat == null) { return null; }
        Lobby lobby = lobbyRepository.findById(newLobbyId);
        if (lobby == null) { return null; }

        chat.setLobbyId(newLobbyId);
        chatRepository.save(chat);
        return chat;
    }


    /**
     * Delete a Chat.
     * @param chatId ID of the chat to be deleted
     * @return A string saying "success" OR a string saying "failure" and why it failed.
     */
    @Operation(summary = "Delete a Chat.")
    @DeleteMapping(path = "/chats/{chatId}")
    public String deleteChat(@PathVariable int chatId) {    // Needs to be public so service classes can call it
        if (chatId <= 0) {
//          return failureChatIdDNE;
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Delete Chat. Chat ID is not recognized. (was 0 or negative) " );
        }

        Chat chat = chatRepository.findById(chatId);
        if (chat == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Delete Chat. No Existing Chat has the entered Chat ID. (was null) " );
        }

        // Check if chat to be deleted is in the moderation queue
        ModeratorTask task = modTaskRepository.findByObjectTypeAndObjectId(ModeratorTask.ObjectType.CHAT, chatId);
        if (task != null) { // If there is a task for it inside the queue
            modTaskService.deleteTask(task.getId());
        }

        chatRepository.deleteById(chatId);

        return success;
    }


    // The methods below might not work?
        // An undisclosed resource tipped me off that Android Volley doesn't reliably
        // support Request Bodies for GET and DELETE like it does for POST methods


    // TODO: For deletes - Check dependencies first! Specifically in the context of moderation
        // TEMPORARY (or permanent?) FIX: CONTINUOUSLY CHECK TASKS WHEN MODERATING

    /**
     * Dynamic Get Chat(s)
     *<br> My excuse for having this:
     *     A potential consequence of have ALL chats from ALL lobbies in ONE table is difficulty finding
     *     a specific chat. This method, as inefficient as it looks, should help resolve this issue.
     *<br>
     *<br> Frontend enters 1, 2, 3, or 4 values for the fields listed below in the table.
     *<br> This method finds a Chat(s) fitting the fields and returns it to the frontend.
     *     Each field has an assigned number. If a field is not null (zero), it is used to search.
     *     Fields used have their number added to a sum such that no combination will have the same sum.
     *     This allows the sum to be used in a switch-case and return the correct Chat(s). There are 4
     *     fields that can be used. 2^4 is 16, thus 16 combinations exist. However, if the id field is
     *     null, the other fields are "Don't Care". This cuts the combinations down to 16/2 + 1.
     *<br>
     *<br> Reminder: You only have to provide at least one of the fields below. Example: If you want to get a Chat by
     *     its ID, only write " { "id": int } " and NOTHING else. Do NOT write " { "id": int, "LobbyId": "null", ...} "
     *<br> Request Body Syntax:
     *<br>      {                                           <pre>
     *          "id":      int
     *          "LobbyId": int,
     *          "UserId":  int,
     *          "Note":    "String"
     *</pre>     }
     *<br>
     *<br> Assigned numbers are as followed:
     *<br> id: 1,  userId: 3,  lobbyId: 5,  keyword: 7
     *<br>
     *<br> Return Table:
     *<br>  | id | userId | lobbyId | keyword || sum | Search By:
     *<br>  |__0_|___0___|____0____|_____0____||__0___| null
     *<br>  |__0_|___0___|____0____|_____1____||__7___| Sub-String (In a Chat)
     *<br>  |__0_|___0___|____1____|_____0____||__5___| Lobby
     *<br>  |__0_|___0___|____1____|_____1____||__12__| Lobby + Sub-String
     *<br>  |__0_|___1___|____0____|_____0____||__3___| User
     *<br>  |__0_|___1___|____0____|_____1____||__10__| User + Sub-String
     *<br>  |__0_|___1___|____1____|_____0____||__8___| User + Lobby
     *<br>  |__0_|___1___|____1____|_____1____||__15__| User + Lobby + Sub-String
     *<br>  |__1_|___0___|____0____|_____0____||__1___| Chat ID
     * @param chat A Request Body for a Chat Object. All inputs (except one) are optional.
     * @return A Chat(s) meeting the input variable filters
     */
    @Operation(summary = "Get method returning a list of chat(s). Variable inputs used to filter which chats to get.")
    @GetMapping(path = "/chats/choose")
    List<Chat> getChosenChats(@RequestBody Chat chat) {
        int sum = 0;
        int id = chat.getId();              // id = 1
        int userId = chat.getUserId();      // userId = 3
        int lobbyId = chat.getLobbyId();    // lobbyId = 5
        String keyword = chat.getNote();        // keyword = 7

        if (userId != 0) { sum += 3; }
        if (lobbyId != 0) { sum += 5; }
        if (keyword != null) { sum += 7; }

        // Case Switch to choose correct return
        if (id != 0) { return swGet(1, chat); } // If one of the filled out fields was an ID
        else { return swGet(sum, chat); }
    }


    /**
     * Same exact logic as the method above except for mass DELETES instead of mass GETS
     * @param chat Object
     */
    @Operation(summary = "Delete method delete potentially several chat(s). Variable inputs used to filter which chats to delete. i.e. delete by ID, Lobby, User, etc.")
    @DeleteMapping(path = "/chats/choose")
    void deleteChosenChats(@RequestBody Chat chat) {
        int sum = 0;
        int id = chat.getId();              // id = 1
        int userId = chat.getUserId();      // userId = 3
        int lobbyId = chat.getLobbyId();    // lobbyId = 5
        String keyword = chat.getNote();        // keyword = 7

        if (userId != 0) { sum += 3; }
        if (lobbyId != 0) { sum += 5; }
        if ( (keyword != null) && (!keyword.isBlank()) ) { sum += 7; } // If a keyword is not null nor a bunch of white space, delete

        // Case Switch to choose correct option
        if (id != 0) { swDel(1, chat); }
        else { swDel(sum, chat); }
    }

    // Helper Methods

    /**
     * Used in Dynamic Get Method
     * <br>SHUT UP! IT'S BEAUTIFUL!!
     * @param sum Value used as the argument for the switch statement
     * @param chat Chat Object passed from frontend into method
     * @return A List of Chats that meet the input criteria/filters
     */
    @Operation(summary = "Helper method for Get Method with filtered input/output. Fetches correct list of Chats.")
    private List<Chat> swGet(int sum, Chat chat) {

        int id = chat.getId();
        int userId = chat.getUserId();
        int lobbyId = chat.getLobbyId();
        String keyword = chat.getNote();

            switch (sum) {
                case 1:  return chatRepository.findAllById(id);
                case 7:  return chatRepository.findAllByNoteContainingIgnoreCase(keyword);
                case 5:  return chatRepository.findAllByLobbyId(lobbyId);
                case 12: return chatRepository.findAllByLobbyIdAndNoteContainingIgnoreCase(lobbyId, keyword);
                case 3:  return chatRepository.findAllByUserId(userId);
                case 10: return chatRepository.findAllByUserIdAndNoteContainingIgnoreCase(userId, keyword);
                case 8:  return chatRepository.findAllByUserIdAndLobbyId(userId, lobbyId);
                case 15: return chatRepository.findAllByUserIdAndLobbyIdAndNoteContainingIgnoreCase(userId, lobbyId, keyword);
                default: return null;
            } // end switch

    } // end helper method


    /**
     * Used in Dynamic Delete Method
     * @param sum Value used as the argument for the switch statement
     * @param chat Chat Object passed from frontend into method
     */
    @Operation(summary = "Helper method for Delete Method with filtered input. Deletes correct list of Chats.")
    private void swDel(int sum, Chat chat) {

        int id = chat.getId();
        int userId = chat.getUserId();
        int lobbyId = chat.getLobbyId();
        String keyword = chat.getNote();

        switch (sum) {
            case 1:
                chatRepository.deleteAllById(id);
                break;
            case 7:
                chatRepository.deleteAllByNoteContainingIgnoreCase(keyword);
                break;
            case 5:
                chatRepository.deleteAllByLobbyId(lobbyId);
                break;
            case 12:
                chatRepository.deleteAllByLobbyIdAndNoteContainingIgnoreCase(lobbyId, keyword);
                break;
            case 3:
                chatRepository.deleteAllByUserId(userId);
                break;
            case 10:
                chatRepository.deleteAllByUserIdAndNoteContainingIgnoreCase(userId, keyword);
                break;
            case 8:
                chatRepository.deleteAllByUserIdAndLobbyId(userId, lobbyId);
                break;
            case 15:
                chatRepository.deleteAllByUserIdAndLobbyIdAndNoteContainingIgnoreCase(userId, lobbyId, keyword);
                break;
        }
    } // end helper method

} // end class