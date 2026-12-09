package com.project1_sd_2.pin.dynamicPins;


import com.project1_sd_2.notes.Note;
import com.project1_sd_2.notes.NoteController;
import com.project1_sd_2.notes.NoteRepository;
import com.project1_sd_2.pin.dynamicPins.gamePin.GamePin;
import com.project1_sd_2.pin.dynamicPins.gamePin.GamePinRepository;
import com.project1_sd_2.pin.dynamicPins.lobby.Lobby;
import com.project1_sd_2.pin.dynamicPins.lobby.LobbyController;
import com.project1_sd_2.pin.dynamicPins.lobby.LobbyRepository;
import com.project1_sd_2.user.User;
import com.project1_sd_2.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service Class for Dynamic Pin and descendents of Dynamic Pin (only Game Pin currently)
 *
 * @author Isaiah Pridie
 */

@Service
public class DynamicPinService {

    @Autowired
    private DynamicPinRepository dynamicPinRepository;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private NoteController noteController;

    @Autowired
    private LobbyRepository lobbyRepository;

    @Autowired
    private LobbyController lobbyController;

    @Autowired
    private GamePinRepository gamePinRepository;


    private static final LocalDateTime MAX_TIME = LocalDateTime.of(9999, 12, 31, 23, 59, 59);
    private static final String success = "{\"message\":\"success\"}";
    @Autowired
    private UserRepository userRepository;


// region DynamicPin

    // Create New DynamicPin
    public DynamicPin postDynamicPin(DynamicPin dPin) {

        checkInputs(dPin, "Create", "Chat");
        postLogic(dPin, "Create", "Chat");

        LocalDateTime expirationTime = changeTime(LocalDateTime.now(), dPin.getDuration()); // Get Duration
        Note note = dPin.getNote();                             // Get Note

        dPin.setExpirationTime(expirationTime);
        dPin.setNote(note);
        dPin.setUser(note.getUser());
        dPin.setLobby(dPin.getLobby());
        dPin.setPhoto(null);

        dynamicPinRepository.save(dPin);
        return dPin;
    } // end post


    // Get All Dynamic Pins
    public List<DynamicPin> getAllDynamicPins() {
        return dynamicPinRepository.findAll();
    }


    // Update a Dynamic Pin
    public DynamicPin putDynamicPin(int id, DynamicPin newDynPin) {
        if (id <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Update Dynamic Pin. Dynamic Pin ID is Invalid. (was negative or 0). " ); }

        DynamicPin dynPin = dynamicPinRepository.findById(id);
        if (dynPin == null) { return null; }

        // dynPin.setExpirationTime(newDynPin.getExpirationTime());
        // IMPORTANT: USE OLD EXPIRATION TIME AS A BASE. NEW EXPIRATION TIME IS CHANGING THE OLD EXPIRATION TIME
        LocalDateTime newExpTime = changeTime(dynPin.getExpirationTime(), newDynPin.getDuration());
        if (LocalDateTime.now().isAfter(newExpTime)) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Update Dynamic Pin. Duration is bad. Current Time is past Expiration Time." ); }

        dynPin.setExpirationTime(newExpTime);   // Save the expiration time
        dynPin.setPinName(newDynPin.getPinName());
        dynPin.setPinLong(newDynPin.getPinLong());
        dynPin.setPinLat(newDynPin.getPinLat());
        dynPin.setDuration(newDynPin.getDuration());

        dynamicPinRepository.save(dynPin);
        return dynPin;
    }


    // Delete A Dynamic Pin
    @Transactional
    public String deleteDynamicPin(int id) {

        // Get Dynamic Pin
        DynamicPin dPin = dynamicPinRepository.findById(id);
        if (dPin == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Update Dynamic Pin.  (was null). " ); }

        checkInputs(dPin, "Delete", "Chat");

        Note note = noteRepository.findById(dPin.getNote().getId());        // Get Note
        Lobby lobby = lobbyRepository.findById(dPin.getLobby().getId());    // Get Lobby

        // Detach the relationship so SpringBoot/Hiberate doesn't complain (throw exceptions)
        lobby.setDynamicPin(null);
        dPin.setLobby(null);

        // Delete the DynamicPin
        dynamicPinRepository.delete(dPin);
        dynamicPinRepository.flush();   // Ensure Changes are updated in Database before deleting anything else

        // Delete Note
        String noteString = noteController.deleteNote(note.getId());   // Use Delete Note method to delete notes recursively
        if (!noteString.equals(success)) { throw new ResponseStatusException(HttpStatus.CONFLICT, "Failed to Delete Dynamic Pin. Deleting Note did not return success. "); }

        // Delete Lobby
        String lobbyString = lobbyController.deleteLobby(lobby.getId());
        if (!lobbyString.equals(success)) { throw new ResponseStatusException(HttpStatus.CONFLICT, "Failed to Delete Dynamic Pin. Deleting Lobby did not return success. "); }

        return success;
    } // end Delete method

// endregion DynamicPin


// region GamePin

    // Create New Game Pin
    public GamePin postGamePin(GamePin gPin) {

        checkInputs(gPin, "Create", "Game");
        if (gPin.getGameSelect() == null) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Create Game Pin. Game Type is missing. (game select was null). "); }

        // Assign correct game data. Switch Case for future games
        switch(gPin.getGameSelect()) {
            case Hangman:
                checkGameData(gPin);
                break;

            default:
                break;
//                gPin.setGameSelect(null);   // If not in use, set to null
        }

        postLogic(gPin, "Create", "Game");

        LocalDateTime expirationTime = changeTime(LocalDateTime.now(), gPin.getDuration()); // Get Duration
        Note note = gPin.getNote();                             // Get Note

        gPin.setExpirationTime(expirationTime);
        gPin.setNote(note);
        gPin.setUser(note.getUser());
        gPin.setLobby(gPin.getLobby());
        gPin.setNumWins(0);     // Default Value
        gPin.setNumLoses(0);    // Default Value
        gPin.setRageQuits(0);   // Default Value
        gPin.setPhoto(null);    // Default Value

        gamePinRepository.save(gPin);
        return gPin;
    } // end post


    // Report a Game
    public void reportGame(int id) {
        if (id <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Report Game. Game Pin ID is Invalid. (was negative or 0). " ); }
        GamePin gPin = gamePinRepository.findById(id);
        if (gPin == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Report Game. Game Pin is Invalid. (Game Pin was null). " ); }

        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Flagging a Game is not yet supported.   ┻━┻ ︵╰(°□°╰)   (╯°□°)╯︵ ┻━┻   ୧(ಠ益ಠ)୨");
        // TODO
        // TODO: Change Moderation Logic to support GamePins
    }


    // Add 1 to Win Count
    public void recordWin(int id) {
        if (id <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to increment Win Count for Game Pin. Game Pin ID is Invalid. (was negative or 0). " ); }
        GamePin gPin = gamePinRepository.findById(id);
        if (gPin == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to increment Win Count for Game Pin. Game Pin is Invalid. (Game Pin was null). " ); }

        gPin.setNumWins(gPin.getNumWins() + 1);
        gamePinRepository.save(gPin);
    }


    // Add 1 to Lose Count
    public void recordLose(int id) {
        if (id <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to increment Lose Count for Game Pin. Game Pin ID is Invalid. (was negative or 0). " ); }
        GamePin gPin = gamePinRepository.findById(id);
        if (gPin == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to increment Lose Count for Game Pin. Game Pin is Invalid. (Game Pin was null). " ); }

        gPin.setNumLoses(gPin.getNumLoses() + 1);
        gamePinRepository.save(gPin);
    }


    // Add 1 to Rage Quit Count
    public void recordRageQuit(int id) {
        if (id <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to increment Rage Quit Count for Game Pin. Game Pin ID is Invalid. (was negative or 0). " ); }
        GamePin gPin = gamePinRepository.findById(id);
        if (gPin == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to increment Rage Quit Count for Game Pin. Game Pin is Invalid. (Game Pin was null). " ); }

        gPin.setRageQuits(gPin.getRageQuits() + 1);
        gamePinRepository.save(gPin);
    }


    // Check if userId is in the Has Played list
    public boolean hasPlayed(int pinId, int userId) {
        if (pinId <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get Game Pin Player Has Played Status. Game Pin ID is Invalid. (was negative or 0). " ); }
        GamePin gPin = gamePinRepository.findById(pinId);
        if (gPin == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Get  Game Pin Player Has Played Status. Game Pin is Invalid. (Game Pin was null). " ); }

        if (userId < 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get Game Pin Player Has Played Status. User ID is Invalid. (was negative). " ); }
        User user = userRepository.findById(userId);
        if (user == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Get Game Pin Player Has Played Status. User is Invalid/Does not exist. (User was null). " ); }

        // Check List for User
        List<Integer> list = gPin.getAlreadyPlayed();
        if (list.contains(userId)) { return true; }
        else { return false ;}
    }


    // Add a player (User) to a hasPlayed list
    public void addToHasPlayedList(int pinId, int userId) {
        if (userId == 0) { return; }    // Do nothing. Parameter not entered

        if (pinId <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to add User to Restricted Player List for Game Pin. Game Pin ID is Invalid. (was negative or 0). " ); }
        GamePin gPin = gamePinRepository.findById(pinId);
        if (gPin == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to add User to Restricted Player List for Game Pin. Game Pin is Invalid. (Game Pin was null). " ); }

        if (userId < 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to add User to Restricted Player List for Game Pin. User ID is Invalid. (was negative). " ); }
        User user = userRepository.findById(userId);
        if (user == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to add User to Restricted Player List for Game Pin. User is Invalid/Does not exist. (User was null). " ); }

//        if (gPin.isReplayable()) { return; }    // Do nothing. Game Pin is replayable

        // Add a player to the list
        List<Integer> list = gPin.getAlreadyPlayed();
        if (list.contains(userId)) { return; }  // Check if player already in list
        list.add(userId);

        gPin.setAlreadyPlayed(list);
        gamePinRepository.save(gPin);
    }


    // Get All Game Pins
    public List<GamePin> getGamePins() { return gamePinRepository.findAll(); }


    // Get Game Pin String Data
    public String getGameStringData(int id) {
        if (id <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get Game Pin String Data. Game Pin ID is Invalid. (was negative or 0). " ); }
        GamePin gPin = gamePinRepository.findById(id);
        if (gPin == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Get Game Pin String Data. Game Pin is Invalid. (Game Pin was null). " ); }
        // if (gPin.getGameSelect() != GamePin.GameSelect.Hangman) { throw new ResponseStatusException(HttpStatus.CONFLICT, "Failed to Get Hangman Word. Game Select of Game Pin is not Hangman. "); }

        return gPin.getGameData();
    }


    // Get Game Pin Win Count
    public int getWinCount(int id) {
        if (id <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get Game Pin Win Count. Game Pin ID is Invalid. (was negative or 0). " ); }
        GamePin gPin = gamePinRepository.findById(id);
        if (gPin == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Get Game Pin Win Count. Game Pin is Invalid. (Game Pin was null). " ); }

        return gPin.getNumWins();
    }


    // Get Game Pin Lose Count
    public int getLoseCount(int id) {
        if (id <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get Game Pin Lose Count. Game Pin ID is Invalid. (was negative or 0). " ); }
        GamePin gPin = gamePinRepository.findById(id);
        if (gPin == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Get Game Pin Lose Count. Game Pin is Invalid. (Game Pin was null). " ); }

        return gPin.getNumLoses();
    }


    // Get Game Pin Rage Quit Count
    public int getRageQuitCount(int id) {
        if (id <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get Game Pin Rage Quit Count. Game Pin ID is Invalid. (was negative or 0). " ); }
        GamePin gPin = gamePinRepository.findById(id);
        if (gPin == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Get Game Pin Rage Quit Count. Game Pin is Invalid. (Game Pin was null). " ); }

        return gPin.getRageQuits();
    }


    // Get Game Pin Replayability Status
    public boolean canBeReplayed(int id) {
        if (id <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get Game Pin Replayability boolean. Game Pin ID is Invalid. (was negative or 0). " ); }
        GamePin gPin = gamePinRepository.findById(id);
        if (gPin == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Get  Game Pin Replayability boolean. Game Pin is Invalid. (Game Pin was null). " ); }

        return gPin.isReplayable();
    }


    // Update a Game Pin
    public GamePin putGamePin(int id, GamePin pin) {
        if (id <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Update Game Pin. Game Pin ID is Invalid. (was negative or 0). " ); }
        GamePin oldPin = gamePinRepository.findById(id);
        if (oldPin == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Update Game Pin.  (was null). " ); }

        // dynPin.setExpirationTime(newDynPin.getExpirationTime());
        // IMPORTANT: USE OLD EXPIRATION TIME AS A BASE. NEW EXPIRATION TIME IS CHANGING THE OLD EXPIRATION TIME
        LocalDateTime newExpTime = changeTime(oldPin.getExpirationTime(), pin.getDuration());
        if (LocalDateTime.now().isAfter(newExpTime)) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Update Game Pin. Duration is bad. Current Time is past Expiration Time." ); }

        oldPin.setExpirationTime(newExpTime);   // Save the expiration time
        oldPin.setPinName(pin.getPinName());
        oldPin.setPinLong(pin.getPinLong());
        oldPin.setPinLat(pin.getPinLat());
        oldPin.setDuration(pin.getDuration());
        // Don't change statistics
        oldPin.setGameData(pin.getGameData());
        oldPin.setReplayable(pin.isReplayable());

        gamePinRepository.save(oldPin);
        return oldPin;
    }


    // Delete A Game Pin
    public String deleteGamePin(int id) {

        // Get Dynamic Pin
        GamePin pin = gamePinRepository.findById(id);
        if (pin == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Delete Game Pin. Game Pin does not exist for the provided Game Pin ID. (was null). " ); }

        checkInputs(pin, "Delete", "Game");

        Note note = noteRepository.findById(pin.getNote().getId());        // Get Note
        Lobby lobby = lobbyRepository.findById(pin.getLobby().getId());    // Get Lobby

        // Detach the relationship so SpringBoot/Hiberate doesn't complain (throw exceptions)
        lobby.setDynamicPin(null);
        pin.setLobby(null);

        // Delete the DynamicPin
        gamePinRepository.delete(pin);
        gamePinRepository.flush();   // Ensure Changes are updated in Database before deleting anything else

        // Delete Note
        String noteString = noteController.deleteNote(note.getId());   // Use Delete Note method to delete notes recursively
        if (!noteString.equals(success)) { throw new ResponseStatusException(HttpStatus.CONFLICT, "Failed to Delete Game Pin. Deleting Note did not return success. "); }

        // Delete Lobby
        String lobbyString = lobbyController.deleteLobby(lobby.getId());
        if (!lobbyString.equals(success)) { throw new ResponseStatusException(HttpStatus.CONFLICT, "Failed to Delete Game Pin. Deleting Lobby did not return success. "); }

        // TODO: Delete

        return success;
    } // end Delete method


// endregion GamePin




    // Helper Methods.  Trying to make duration input easy for frontend

    /**
     * <br>Enter some decimal. Positive to add. Negative to subtract.
     * <br>Whole number is hours. Decimal number is minutes (decimal time)
     * <br>EXAMPLE: 1.25 = 1:15 | 2.5 = 2:30 | 3.75 = 3:45
     * <br>NOTE: Value is rounded to nearest hundredth* i.e.
     * @param baseTime  Time to be modified.
     * @param duration  How much to modify baseTime by.
     * @return changedTime
     */
    // This method is purposefully longer than needed to make it easier to understand
    public LocalDateTime changeTime(LocalDateTime baseTime, Double duration) {

        if (duration == null) { // Set expiration time for the last second of the year 9999. i.e. it doesn't expire
            return MAX_TIME;
        }

        // Convert duration into computable LocalDateTime format
        LocalDateTime changedTime;
        long hours = (long) (double) duration; // get number of hours from input time     // Cast from Double to double, then double to long int (need in case big time conversion to minutes)
        double minutes = ( (duration - hours) * 100);  // Get decimal part of duration (minutes)
        minutes *= 0.6;    // Change scale from [0:100] to [0:60]
        minutes += (hours * 60);    // Get total time in minutes
        minutes = Math.round(minutes);

        // Add duration to baseTime
        changedTime = baseTime.plusMinutes((long)minutes);

        // Ensure new time is at or below MAX_TIME
        if (changedTime.isAfter(MAX_TIME)) { return MAX_TIME; }

        return changedTime;
    }   // end changeTime


    // Check Inputs for Post Method
    private void checkInputs(DynamicPin pin, String method, String pinType) {

        LocalDateTime expirationTime = changeTime(LocalDateTime.now(), pin.getDuration());
        if (LocalDateTime.now().isAfter(expirationTime) && method.equals("Create")) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to " + method + " " + pinType + " Pin. Duration is bad. Current Time is past Expiration Time." ); }

        Note note = pin.getNote();                             // Get Note
        if (note == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to " + method + " " + pinType + " Pin. Note does not exist for given Pin Body. (Note was null). "); }

        User user = note.getUser();                             // Get User
        if (user == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to " + method + " " + pinType + " Pin. User does not exist for given Pin Body. (User was null). "); }

        Lobby lobby = pin.getLobby();                          // Get Lobby
        if (lobby == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to " + method + " " + pinType + " Pin. Lobby does not exist for given Pin Body. (Lobby was null). "); }

    }


    // Do other logic for Post Method
    private void postLogic(DynamicPin pin, String method, String pinType) {

        // Get Necessary Fields
        Note note = pin.getNote();                             // Get Note
        User user = note.getUser();                            // Get User
        Lobby lobby = pin.getLobby();                          // Get Lobby

        // Create Note. Post method should return String success. If not, throw an exception
        String noteString = noteController.createNote(note);
        if (!noteString.equals(success)) { throw new ResponseStatusException(HttpStatus.CONFLICT, "Failed to " + method + " " + pinType + " Pin. Creating Note did not return success. "); }

        // Set default Pin and Lobby names if missing
        if (lobby.getTitle() == null) { lobby.setTitle(user.getName() + "'s " + pinType + " Lobby"); }
        if (pin.getPinName() == null) { pin.setPinName(user.getName() + "'s " + pinType + " Pin"); }

        String lobbyString = lobbyController.createLobby(lobby);    // createLobby returns a success or failure string
        if (!lobbyString.equals(success)) { throw new ResponseStatusException(HttpStatus.CONFLICT, "Failed to " + method + " " + pinType + " Pin. Creating Lobby did not return success. "); }
    } // end postLost helper method


    // Check if Game Data is missing
    private void checkGameData(GamePin gPin) {
        if ((gPin.getGameData() == null) || (gPin.getGameData().isEmpty())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Create Game Pin. Game Data is missing. (was null or empty). " );
        }
    }

}