package com.project1_sd_2.moderation;

import com.project1_sd_2.moderation.Moderator;
import com.project1_sd_2.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.project1_sd_2.user.UserRepository;
import jakarta.servlet.http.HttpSession;

import java.util.ArrayList;
import java.util.List;

/**
 * General Moderator Controller
 * @author Isaiah Pridie
 */

@RestController
public class ModeratorController {

    @Autowired
    ModeratorRepository moderatorRepository;

    @Autowired
    UserRepository userRepository;

    private static final String success = "{\"message\":\"success\"}";
    private static final String failure = "{\"message\":\"failure\"}";

    // Create a new mod
    @PostMapping(path = "moderation/post/mod/{userId}")
    String createMod(@PathVariable Integer userId) {
        if (userId == null) { return failure; }

        User user = userRepository.findById((int)userId);
        Moderator mod = new Moderator();
        mod.setMod(user);
        moderatorRepository.save(mod);

        return success;
    }








}


