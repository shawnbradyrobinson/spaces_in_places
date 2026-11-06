package com.project1_sd_2.user;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.transaction.annotation.Transactional;
// import org.springframework.web.bind.annotation.DeleteMapping;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Isaiah Pridie
 */

@RestController
public class SignUpController {

    @Autowired
    UserRepository userRepository;

    private static final String success = "{\"message\":\"success\"}";
    private static final String failure = "{\"message\":\"failure\"}";
//    private final String failureDeleted  = "{\"message\":\"failure\", \"reason\":\"deleted\"}";
//    private final String failureBanned   = "{\"message\":\"failure\", \"reason\":\"banned\"}";
    private static final String failureUserName = "{\"message\":\"failure\", \"reason\":\"UserNameTaken\"}";
    private static final String failureEmail    = "{\"message\":\"failure\", \"reason\":\"EmailTaken\"}";


    // Create a user

    /**
     * Create a user
     *<br>Syntax of a Body Response for a User object:
     *<br>  {                       <ul>
     *          "name":     "String",
     *<br>      "password": "String",
     *<br>      "email":    "String",
     *</ul> }
     * @param user JSON body for a User object.
     * @return A string sending feedback for if the post succeeded or failed.
     */
    @Operation(summary = "Create a user")
    @PostMapping(path = "/users/signup")
    String createUser(@RequestBody User user) {
        if (user == null) { return failure; }   // If post failed
        if (userRepository.findByName(user.getName()) != null) { return failureUserName; }   // UserName already exists
        if (userRepository.findByEmail(user.getEmail()) != null) { return failureEmail; }    // Email already exists

        user.setUserType('U');  // Default user type give to all new users
        userRepository.save(user);
        return success;
    }
}