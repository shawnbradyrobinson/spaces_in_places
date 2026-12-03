package com.project1_sd_2.pin.dynamicPins.chat;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author Isaiah Pridie
 */

public interface ChatRepository extends JpaRepository<Chat, Integer> {


    Chat findById(int id);
    List<Chat> findAllById(int id); // if this returns more than 1 then we got big problems
    List<Chat> findAll();
    List<Chat> findAllByUserId(int userId);
    List<Chat> findAllByLobbyId(int lobbyId);
    List<Chat> findAllByIsFlagged(boolean isFlagged);  // Return all Chats that are flagged
    List<Chat> findAllByUserIdAndLobbyId(int userId, int lobbyId);
    List<Chat> findAllByNoteContainingIgnoreCase(String string);    // ~ CTRL + F
    List<Chat> findAllByLobbyIdAndNoteContainingIgnoreCase(int lobbyId, String keyword);
    List<Chat> findAllByUserIdAndNoteContainingIgnoreCase(int userId, String keyword);
    List<Chat> findAllByUserIdAndLobbyIdAndNoteContainingIgnoreCase(int userId, int lobbyId, String keyword);


    @Transactional
    void deleteById(int id);
    @Transactional
    void deleteAllById(int id);
    @Transactional
    void deleteAllByLobbyId(int lobbyId);
    @Transactional
    void deleteAllByUserId(int userId);
    @Transactional
    void deleteAllByNoteContainingIgnoreCase(String keyword);
    @Transactional
    void deleteAllByLobbyIdAndNoteContainingIgnoreCase(int lobbyId, String keyword);
    @Transactional
    void deleteAllByUserIdAndNoteContainingIgnoreCase(int userId, String keyword);
    @Transactional
    void deleteAllByUserIdAndLobbyId(int userId, int lobbyId);
    @Transactional
    void deleteAllByUserIdAndLobbyIdAndNoteContainingIgnoreCase(int userId, int lobbyId, String keyword);
}