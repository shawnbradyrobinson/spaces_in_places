package com.project1_sd_2.pin.dynamicPins;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;


/**
 * @author Isaiah Pridie
 */

public interface DynamicPinRepository extends JpaRepository<DynamicPin, Integer> {

    DynamicPin findById(int id);

    DynamicPin findByLobby_Id(int lobbyId);

    List<DynamicPin> findByUserId(int userId);

    boolean existsByUserIdAndLobbyId(int userId, int lobbyId);

    @Transactional
    void deleteById(int id);

}

