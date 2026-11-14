package com.project1_sd_2.pin.gameLobby;

import com.project1_sd_2.moderation.Moderator;
import com.project1_sd_2.pin.dynamicPins.lobby.Lobby;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Game Lobby Repository
 * @author Isaiah Pridie
 */

public interface GameLobbyRepository extends JpaRepository<GameLobby, Integer> {


}
