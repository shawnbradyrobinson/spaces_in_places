package com.project1_sd_2.pin.dynamicPins.lobbyParticipant;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * @author Isaiah Pridie
 */

public interface LobbyParticipantRepository extends JpaRepository<LobbyParticipant, Integer> {

    LobbyParticipant findById(int id);

    List<LobbyParticipant> findByLobby_Id(int lobbyId);

    // Find first in case, somehow, there is one user in multiple lobbies
    LobbyParticipant findFirstByUser_Id(int userId);

    boolean existsByUser_IdAndLobby_Id(int userId, int lobbyId);

    // Returns number of entries holding a specific lobby id.
    // i.e. how many users in a specific lobby
    int countByLobby_Id(int lobbyId);

    @Transactional
    void deleteById(int id);

    @Transactional
    void deleteAllByLobby_id(int lobbyId);

}