package com.project1_sd_2.savedPins;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

/**
 * WebSocket notifications for activities saved by users.
 * A STOMP client subscribes to /topic/saved-pins/users/{userId}.
 * Pin/Note controllers must call these methods after successful writes.
 */
@Service
public class SavedPinNotificationService {
    private final SavedPinRepository savedPins;
    private final SimpMessagingTemplate messaging;

    public SavedPinNotificationService(SavedPinRepository savedPins,
                                       SimpMessagingTemplate messaging) {
        this.savedPins = savedPins;
        this.messaging = messaging;
    }

    // Sent to the Android client when a reply is created
    public record ReplyEvent(int pinId, int noteId, LocalDateTime timestamp, String type) {}

    /*
     * REPLY: Notify users who saved the pin and enabled reply notifications.
     * Call only AFTER the note has been committed successfully.
     * The note's parentId is a NOTE ID, not a pin ID.
     */
    @Transactional(readOnly = true)
    public void notifyReply(int pinId, int noteId) {
        ReplyEvent event = new ReplyEvent(pinId, noteId, LocalDateTime.now(), "REPLY");
        savedPins.findByOriginalPinIdAndArchivedFalse(pinId).stream()
                .filter(s -> !s.isMuted() && s.isNotifyReplies())
                .forEach(s -> messaging.convertAndSend(
                        "/topic/saved-pins/users/" + s.getUser().getId(), event));
    }

    /*
     * DELETE: Keep bookmarks in history when the original pin is removed.
     * Call BEFORE PinRepository.deleteById(pinId), in the same transaction.
     */
    @Transactional
    public void archiveDeletedPin(int pinId) {
        savedPins.findByOriginalPinIdAndArchivedFalse(pinId)
                .forEach(SavedPin::archive);
    }

    // New nearby pins and user-selected filter subscriptions require
    // user-level preferences (area/radius and filter IDs). These are NOT
    // equivalent to the per-saved-pin mute/reply settings above.
}