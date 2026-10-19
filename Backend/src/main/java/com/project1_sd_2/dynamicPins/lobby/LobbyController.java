package com.project1_sd_2.dynamicPins.lobby;

import java.time.LocalDateTime;
import java.util.List;
import com.project1_sd_2.notes.*;
import com.project1_sd_2.user.*;
import com.project1_sd_2.dynamicPins.lobby.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
public class LobbyController {

    @Autowired
    LobbyRepository lobbyRepository;

    private static final String success = "{\"message\":\"success\"}";
    private static final String failure = "{\"message\":\"failure\"}";


    // Create a new lobby
    // Backend calls this method; A lobby is automatically created when a dynamic pin is created
    String createDynamicPin(@RequestBody Lobby lobby) {
        if (lobby == null) { return failure; }

        




        return success;
    }

}
