package com.project1_sd_2.user;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Isaiah Pridie
 */

@RestController
public class UserController {

    @Autowired
    UserRepository userRepository;

    private String success = "{\"message\":\"success\"}";
    private String failure = "{\"message\":\"failure\"}";
    private String failureDeleted = "{\"message\":\"failure\", \"reason\":\"deleted\"}";
    private String failureBanned  = "{\"message\":\"failure\", \"reason\":\"banned\"}";

    // Get all users
    @GetMapping(path = "/users")
    List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Get a specific user
    @GetMapping(path = "/users/{id}")
    User getUserById(@PathVariable int id) {
        User user = userRepository.findById(id);
        return user;
    }

    // Create a user
    @PostMapping(path = "/users")
    String createUser(@RequestBody User user) {
        if (user == null) { return failure; }
        user.setUserType('U');  // Default user type give to all new users
        userRepository.save(user);
        return success;
    }

    // Update a user
    @PutMapping(path = "/users/{id}")
    User updateUser(@PathVariable int id, @RequestBody User request) {
        User user = userRepository.findById(id);
        if (user == null) { return null; }
        if (user.getUserType() == 'D') { return null; } // TODO return deleted failure message later
        if (user.getUserType() == 'B') { return null; } // TODO return banned failure message later
        // Move items from User request to User user
        user.setName(request.getName());
        user.setPassword(request.getPassword());
        user.setEmail(request.getEmail());
        // Only admin can change user type
        userRepository.save(user);
        return userRepository.findById(id);
    }

    // Delete a user
    @DeleteMapping(path = "/users/{id}")
    String deleteUser(@PathVariable int id) {
        User user = userRepository.findById(id);
        if (user == null) { return failure; }
        if (user.getUserType() == 'D')   {return failureDeleted;}

        // Check if there are objects that depend on this user (i.e. a pin, note, etc.)
            // If so do the following:
        if (true) { // TODO
            user.setName("[deleted]");
            user.setPassword(null);
            user.setEmail(null);
            user.setUserType('D');
            userRepository.save(user);  // Save changes to user
            return success;
        } else {
            // If no dependency, delete user
            userRepository.deleteById(id);
            return success;
        }

    } // end delete
} // end class

