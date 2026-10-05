package com.project1_sd_2.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Handles user login.
 */
@RestController
public class LoginController {

    @Autowired
    UserRepository userRepository;

    private final String success = "{\"message\":\"success\"}";
    private final String failure = "{\"message\":\"failure\"}";
    private final String failureDeleted =
            "{\"message\":\"failure\", \"reason\":\"deleted\"}";
    private final String failureBanned =
            "{\"message\":\"failure\", \"reason\":\"banned\"}";

    // Log in a user
    @PostMapping(path = "/users/login")
    String login(@RequestBody User loginRequest) {

        // Make sure a request was actually sent
        if (loginRequest == null) {
            return failure;
        }

        // Find the user in the database by username
        User user = userRepository.findByName(loginRequest.getName());

        // Username does not exist
        if (user == null) {
            return failure;
        }

        // Account has been deleted
        if (user.getUserType() == 'D') {
            return failureDeleted;
        }

        // Account has been banned
        if (user.getUserType() == 'B') {
            return failureBanned;
        }

        // Password does not match
        if (!user.getPassword().equals(loginRequest.getPassword())) {
            return failure;
        }

        return success;
    }
}