package com.project1_sd_2.pin.websocket;

import java.io.IOException;
import java.util.Hashtable;
import java.util.Map;

import com.project1_sd_2.pin.dynamicPins.lobbyParticipant.LobbyParticipantRepository;
import com.project1_sd_2.user.User;
import org.springframework.beans.factory.annotation.Autowired;

import com.project1_sd_2.pin.dynamicPins.lobby.LobbyRepository;
import com.project1_sd_2.user.UserRepository;
import com.project1_sd_2.pin.dynamicPins.chat.Chat;
import com.project1_sd_2.pin.dynamicPins.chat.ChatRepository;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Represents a WebSocket chat server for handling real-time communication
 * between users. Each user connects to the server using their unique
 * username.
 *
 * This class is annotated with Spring's `@ServerEndpoint` and `@Component`
 * annotations, making it a WebSocket endpoint that can handle WebSocket
 * connections at the "/chat/{username}" endpoint.
 *
 * Example URL: ws://localhost:8080/chat/username
 *
 * The server provides functionality for broadcasting messages to all connected
 * users and sending messages to specific users.
 */
@ServerEndpoint("/ws/chats/{lobbyId}/{userId}")
@Component
public class ChatServer {


    // Store all socket session and their corresponding userId AND corresponding lobbyId.
    // Autowire UserRepository to get usernames from UserIds
    // Autowire LobbyRepository to get lobby shit
    // THREE maps for the ease of retrieval by key
    private static Map < Session, Integer > sessionUserIdMap  = new Hashtable < > ();
    private static Map < Integer, Session > userIdSessionMap  = new Hashtable < > ();
    private static Map < Session, Integer > sessionLobbyIdMap = new Hashtable < > ();


    // server side logger
    private final Logger logger = LoggerFactory.getLogger(ChatServer.class);
//    private final UserRepository userRepository;
    private static LobbyParticipantRepository LppRepo; // How to address repository in the rest of this class
    private static LobbyRepository lobbyRepo;
    private static UserRepository userRepo;
    private static ChatRepository chatRepo;

    @Autowired
    public void setPinParticipantRepository(LobbyParticipantRepository repo) {
        LppRepo = repo;
    }

    @Autowired
    public void setLobbyRepository(LobbyRepository repo) { lobbyRepo = repo; }

    @Autowired
    public void setUserRepository(UserRepository repo) { userRepo = repo; }

    @Autowired
    public void setChatRepository(ChatRepository repo) { chatRepo = repo; }


    /**
     * This method is called when a new WebSocket connection is established.
     *
     * @param session represents the WebSocket session for the connected user.
     * @param lobbyId ID of the User specified in path parameter.
     * @param userId ID of the Lobby specified in the path parameter
     * @throws IOException throws exception...? This JavaDoc wasn't in the original code example...?
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("lobbyId") int lobbyId, @PathParam("userId") int userId) throws IOException {


        boolean verify = LppRepo.existsByUser_IdAndLobby_Id(userId, lobbyId);
        if (!verify) {  // If the provided UserId and LobbyId do not exist in the LobbyParticipant table, close the new users session (close connection)
            session.getBasicRemote().sendText("User is not present in this Lobby");
            session.close();
        } else {
            // Immediately send this message when a client connects to the server
            logger.info("[onOpen] User " + userId + " connected to lobby " + lobbyId);

            // Map current session with userId
            sessionUserIdMap.put(session, userId);

            // Map current userId with session
            userIdSessionMap.put(userId, session);

            // Map current session with lobbyId
            sessionLobbyIdMap.put(session, lobbyId);

            // send to the user joining in
            sendMessageToPArticularUser(userId, "Welcome to " + lobbyRepo.findById(lobbyId).getTitle() +"!");

            String message_join = "User: " + userRepo.findById(userId).getName() + " has Joined the Chat";

            // Send join message to every other user in the lobby
            // Iterate through every session
            for (Session thisSesh : sessionLobbyIdMap.keySet())  {

                // If the user that entered the lobby, skip the rest of this loop
                if (sessionUserIdMap.get(thisSesh) == userId) { continue; }

                // Out of all sessions, if it is open AND in the current Lobby
                if (sessionLobbyIdMap.get(thisSesh) == lobbyId && thisSesh.isOpen()) {
                    thisSesh.getBasicRemote().sendText(message_join);
                }
            }
        }   // end else
    }   // end OnOpen


//    private void localBroadcast(Session session, int lobbyId, String message) {
//        sessionLobbyIdMap.forEach(session, sessionLobbyId) {
//
//        }
//    }

    /**
     * Handles incoming WebSocket messages from a client.
     * space
     * param session The WebSocket session representing the client's connection.
     * param message The message received from the client.
     */
    @OnMessage
    public void onMessage(Session session, String message) throws IOException {

        // Get the userId and lobbyId for this session
        Integer lobbyId = sessionLobbyIdMap.get(session);
        Integer userId = sessionUserIdMap.get(session);

        if (userId == null) { return; }
        if (lobbyId == null) { return; }

        // Create a new Chat Object and save it to the database
        Chat chat = new Chat();
        chat.setUserId(userId);
        chat.setLobbyId(lobbyId);
        chat.setNote(message);
        chat.setIsFlagged(false);   // flagged for moderation false by default
        chatRepo.save(chat);


        // server side log
        logger.info("[onMessage] Received" + message);

        // get the username by session
        User user = userRepo.findById((int)userId);
        String username = user.getName();

        // server side log
        logger.info("[onMessage] " + username + ": " + message);

        // Direct message to a user using the format "@username <message>"
        if (message.startsWith("@")) {

            // split by space
            String[] split_msg =  message.split("\\s+");

            // Combine the rest of message
            StringBuilder actualMessageBuilder = new StringBuilder();
            for (int i = 1; i < split_msg.length; i++) {
                actualMessageBuilder.append(split_msg[i]).append(" ");
            }
            String destUserName = split_msg[0].substring(1);    //@username and get rid of @
            User destUser = userRepo.findByName(destUserName);
            if (destUser == null) { return; }
            int destUserId = destUser.getId();
            String actualMessage = actualMessageBuilder.toString();
            sendMessageToPArticularUser(destUserId, "[DM from " + username + "]: " + actualMessage);
            sendMessageToPArticularUser(userId, "[DM to " + destUserName + "]: " + actualMessage);
        }
        else { // Message to whole Lobby
            for (Session thisSesh : sessionLobbyIdMap.keySet())  {

//                // If the user that entered the lobby, skip the rest of this loop
//                if (sessionUserIdMap.get(thisSesh).equals(userId)) { continue; }

                // Out of all sessions, if it is open AND in the current Lobby
                if (sessionLobbyIdMap.get(thisSesh).equals(lobbyId) && thisSesh.isOpen()) {
                    thisSesh.getBasicRemote().sendText(username + ": " + message);
                }
            }
        } // end if else
    } // end OnMessage

    /**
     * Handles the closure of a WebSocket connection.
     *
     * @param session The WebSocket session that is being closed.
     */
    @OnClose
    public void onClose(Session session) throws IOException {

        Integer userId = sessionUserIdMap.get(session);
        Integer lobbyId = sessionLobbyIdMap.get(session);

        if (userId != null && userIdSessionMap.get(userId) == session) { userIdSessionMap.remove(userId); }

        logger.info("[onClose] WebSocket disconnected");

        sessionUserIdMap.remove(session);
        sessionLobbyIdMap.remove(session);

        if (lobbyId == null) { return; }
        if (userId == null) { return; }

        // get the username from user repository
        String username = userRepo.findById((int)userId).getName();

        // server side log
        logger.info("[onClose] " + username);

        // send the message to chat
        for (Session thisSesh : sessionLobbyIdMap.keySet())  {

            // Out of all sessions, if it is open AND in the current Lobby
            if (sessionLobbyIdMap.get(thisSesh).equals(lobbyId) && thisSesh.isOpen()) {
                thisSesh.getBasicRemote().sendText(username + ": " + "disconnected");
            }
        }
    }









 /*
    /**
     * Handles WebSocket errors that occur during the connection.
     *
     * @param session   The WebSocket session where the error occurred.
     * @param throwable The Throwable representing the error condition.
     */
 /*   @OnError
    public void onError(Session session, Throwable throwable) {

        // get the username from session-username mapping
        String username = sessionUsernameMap.get(session);

        // do error handling here
        logger.info("[onError]" + username + ": " + throwable.getMessage());
    }

    /**
     * Sends a message to a specific user in the chat (DM).
     *
     * @param username userId the ID of the receivers
     * @param message  The message to be sent.
     */
  private void sendMessageToPArticularUser(int userId, String message) {
        try {
            Session receiver = userIdSessionMap.get(userId);

            if (receiver == null) { return; }
            if (receiver.isOpen()) { receiver.getBasicRemote().sendText(message); }

        } catch (IOException e) {
            logger.info("[DM Exception] " + e.getMessage());
        }
    } // end method

} // end class