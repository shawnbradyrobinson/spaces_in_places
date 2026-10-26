package com.project1_sd_2.pin.websocket;

import java.io.IOException;
import java.util.Hashtable;
import java.util.Map;

import com.project1_sd_2.pin.dynamicPins.lobbyParticipant.LobbyParticipantRepository;
import com.project1_sd_2.pinParticipant.PinParticipant;
import com.project1_sd_2.pinParticipant.PinParticipantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.server.standard.SpringConfigurator;

import com.project1_sd_2.pin.dynamicPins.lobby.LobbyRepository;
import com.project1_sd_2.user.UserRepository;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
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
//    private final LobbyRepository lobbyRepository;
//    private final UserRepository userRepository;
    private static LobbyParticipantRepository LppRepo; // How to address repository in the rest of this class

    @Autowired
    public void setPinParticipantRepository(LobbyParticipantRepository repo) {
        LppRepo = repo;
    }

    // region OldConstructor*
/*  // Constructor. Uses inputs to get access to repositories
    public ChatServer(LobbyRepository lobbyRepository, UserRepository userRepository) {
        this.lobbyRepository = lobbyRepository;
        this.userRepository = userRepository;
    }   */
    //endregion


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


        boolean verify = LppRepo.existsByUserIdAndLobbyId(userId, lobbyId);
        if (!verify) {  // If the provided UserId and LobbyId do not exist in the LobbyParticipant table, close the new users session (close connection)
            session.getBasicRemote().sendText("User is not present in this Lobby");
            session.close();
        } else {
            // Map current session with userId
            sessionUserIdMap.put(session, userId);

            // Map current userId with session
            userIdSessionMap.put(userId, session);

            // Map current session with lobbyId
            sessionLobbyIdMap.put(session, lobbyId);





//            // send to the user joining in
//            sendMessageToPArticularUser(userId, "Welcome to " + lobbyRepository.findById(lobbyId).getTitle() +"!");
//
//            // send to everyone in the chat
//            broadcast("User: " + userRepository.findById(userId).getName() + "has Joined the Chat");


        }   // end else


        // Immediately send this message when a client connects to the server
        logger.info("[onOpen] User " + userId + " connected to lobby " + lobbyId);

/*      Original Code Region
        if(userIdSessionMap.containsKey(userId)) {  // If a user is already present inside a lobby, close the new users session (close connection)
            session.getBasicRemote().sendText("Username already exists");
            session.close();
        } else {
            // Map current session with userId
            sessionUserIdMap.put(session, userId);

            // Map current userId with session
            userIdSessionMap.put(userId, session);

            // Map current session with lobbyId
            sessionLobbyIdMap.put(session, lobbyId);

            // send to the user joining in
            sendMessageToPArticularUser(userId, "Welcome to " + lobbyRepository.findById(lobbyId).getTitle() +"!");

            // send to everyone in the chat
            broadcast("User: " + userRepository.findById(userId).getName() + "has Joined the Chat");
        } // end else

        session.getBasicRemote().sendText("Connected to the server! User: " + userId + ", Lobby: " + lobbyId);
        End Original Code Region    */

        // Delete this post mini assigment
        session.getBasicRemote().sendText("Connected to the server! User: " + userId + ", Lobby: " + lobbyId);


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

        logger.info("[onMessage] Received" + message);

        session.getBasicRemote().sendText("Server received: " + message);

        /*  Save as a reference for later
        // get the username by session
        String username = sessionUsernameMap.get(session);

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
            String actualMessage = actualMessageBuilder.toString();
            sendMessageToPArticularUser(destUserName, "[DM from " + username + "]: " + actualMessage);
            sendMessageToPArticularUser(username, "[DM from " + username + "]: " + actualMessage);
        }
        else { // Message to whole chat
            broadcast(username + ": " + message);
        } // end OnMessage  */

    }

    /**
     * Handles the closure of a WebSocket connection.
     *
     * @param session The WebSocket session that is being closed.
     */
    @OnClose
    public void onClose(Session session) {

        logger.info("[onClose] WebSocket disconnected");

        /*  Save this to reference later
        // get the username from session-username mapping
        String username = sessionUsernameMap.get(session);

        // server side log
        logger.info("[onClose] " + username);

        // remove user from memory mappings
        sessionUsernameMap.remove(session);
        usernameSessionMap.remove(username);

        // send the message to chat
        broadcast(username + " disconnected");
        */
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
     * @param username The username of the recipient.
     * @param message  The message to be sent.
     */
 /*   private void sendMessageToPArticularUser(int userId, String message) {
        try {
            usernameSessionMap.get(username).getBasicRemote().sendText(message);
        } catch (IOException e) {
            logger.info("[DM Exception] " + e.getMessage());
        }
    }

    /**
     * Broadcasts a message to all users in the chat.
     *
     * @param message The message to be broadcasted to all users.
     */
 /*   private void broadcast(String message) {
        sessionUsernameMap.forEach((session, username) -> {
            try {
                session.getBasicRemote().sendText(message);
            } catch (IOException e) {
                logger.info("[Broadcast Exception] " + e.getMessage());
            }
        });

    }
    */

}