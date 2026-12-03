package com.project1_sd_2.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;    // Isaiah did this. But if it is wrong, Mar did it  :)

/**
 * Handles user login.
 * @author Marian Eluszkiewicz
 */
@RestController
public class LoginController {

    @Autowired
    UserRepository userRepository;

//    private final String success = "{\"message\":\"success\"}";
//    private final String failure = "{\"message\":\"failure\"}";
//    private final String failureLoginRequest = "{\"message\":\"failure\",\"reason:\":\"LoginRequest_is_null\"}";
//
//    private final String failureDeleted =
//            "{\"message\":\"failure\", \"reason\":\"deleted\"}";
//    private final String failureBanned =
//            "{\"message\":\"failure\", \"reason\":\"banned\"}";

    // Log in a user
    @GetMapping(path = "/user/login")
    User login(@RequestBody User loginRequest/*, HttpSession userSession*/) {

        // Make sure a request was actually sent
        if (loginRequest == null) {
            return null;    // Reason: no loginRequest body present
        }

        // Find the user in the database by username
        User user = userRepository.findByName(loginRequest.getName());

        // If username does not belong to a user in database
        if (user == null) {
            return null;
        }

        // Account has been deleted
        if (user.getUserType() == 'D') {
            return null;    // Deleted
        }

        // Account has been banned
        if (user.getUserType() == 'B') {
            return null;    // Banned
        }

        // Password does not match
        if (!user.getPassword().equals(loginRequest.getPassword())) {
            return null;
        }

        // Syntax:
            // request.setAttribute("name", "value");
            // Object val = request.getAttribute("name");
       // userSession.setAttribute("keepUserId", user.getId());

        return user;
    }
}