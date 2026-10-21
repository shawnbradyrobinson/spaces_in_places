
package com.project1_sd_2.savedPins;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Handles WebSocket notifications involving saved pins.
 *
 * When someone replies to a note on a saved pin,
 * users who saved that pin can receive a notification.
 *
 * Notifications are only sent if the user has not
 * muted the pin and has reply notifications enabled.
 *
 * TODO: Connect to NoteController after note creation
 */
@Service
public class SavedPinNotificationService {

    private final SavedPinRepository savedPins;
    private final SimpMessagingTemplate messaging;

    public SavedPinNotificationService(
            SavedPinRepository savedPins,
            SimpMessagingTemplate messaging) {

        this.savedPins = savedPins;
        this.messaging = messaging;
    }

    /*
     * Information sent to frontend through WebSocket.
     *
     * pinId = pin that received the reply
     * noteId = newly created reply
     * timestamp = time notification was created
     * type = notification type
     */
    public record ReplyEvent(
            int pinId,
            int noteId,
            LocalDateTime timestamp,
            String type
    ) {}

    /*
     * Send a notification when a new reply is created.
     *
     * Finds all users who saved the pin and checks
     * whether they have notifications enabled.
     *
     * FRONTEND:
     * Subscribe to /topic/saved-pins/users/{userId}
     */
    public void notifyReply(int pinId, int noteId) {

        ReplyEvent event = new ReplyEvent(
                pinId,
                noteId,
                LocalDateTime.now(),
                "REPLY"
        );

        savedPins.findByPin_Id(pinId)
                .stream()
                .filter(s -> !s.isMuted()
                        && s.isNotifyReplies())
                .forEach(s -> {

                    messaging.convertAndSend(
                            "/topic/saved-pins/users/"
                                    + s.getUser().getId(),
                            event
                    );
                });
    }

    /*
     * TODO: Connect this to NoteController.
     *
     * Need to figure out which pin the new reply
     * belongs to before sending the notification.
     *
     * notifyReply(pinId, noteId);
     */

    // TODO: Notify users when a new pin is created
    // TODO: Add notifications based on selected filters
    // TODO: Add notifications for pins near the user
    // TODO: Add notification history
    // TODO: Add option to mute individual notes

    // Might need to prevent duplicate notifications if a user saves the same pin more than once
}
