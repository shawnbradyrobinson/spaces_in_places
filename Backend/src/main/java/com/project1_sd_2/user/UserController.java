package com.project1_sd_2.user;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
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
 * THIS IS A GENERAL CONTROLLER
 *  DO NOT USE!!!
 *  MAKE INDIVIDUAL CONTROLLERS FOR [SIGN UP] AND [LOG IN]
 *  THIS WILL SUPPORT METHODS THAT ARE NOT EXPLICITLY [SIGN UP] and [LOG IN]
 *
 * @author Isaiah Pridie
 */

@RestController
public class UserController {

    @Autowired
    UserRepository userRepository;

    private static final String success = "{\"message\":\"success\"}";
    private static final String failure = "{\"message\":\"failure\"}";
    private static final String failureDeleted = "{\"message\":\"failure\", \"reason\":\"deleted\"}";
    private static final String failureBanned = "{\"message\":\"failure\", \"reason\":\"banned\"}";
    private static final String failureAccessDenied = "{\"message\":\"failure\", \"reason\":\"AccessDenied\"}";

    // Get all users
    @Operation(summary = "Get all users")
    @GetMapping(path = "/users")
    List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Get a specific user
    @Operation(summary = "Get a specific user")
    @GetMapping(path = "/users/{id}")
    User getUserById(@PathVariable int id) {
        User user = userRepository.findById(id);
        return user;
    }

    // NOTE:
    // An error occurs when the URL is the same between two methods that have the same request type
    // i.e. get users/{id} and GET user/{email}. SpringBoot does not care about the different variable names
    // This is why the following method has a weird URL

    // Get a specific user by email
    @Operation(summary = "Get a specific user by email")
    @GetMapping(path = "/users/email/{email}")
    User getUserByEmail(@PathVariable String email){
        User user = userRepository.findByEmail(email);
        return user;
    }

    // Create a user
    /* THIS METHOD IS USED IN SIGN UP*/
//    @PostMapping(path = "/users")
//    String createUser(@RequestBody User user) {
//        if (user == null) { return failure; }
//        if (userRepository.findByName(user.getName() != null) { return failureUserName; }   // UserName already exists
//        if (userRepository.findByEmail(user.getEmail() != null) { return failureEmail; }    // Email already exists
//
//        user.setUserType('U');  // Default user type give to all new users
//        userRepository.save(user);
//
//        return success;
//    }

    // Update a user
    @Operation(summary = "Update a user")
    @PutMapping(path = "/users/{id}")
    User updateUser(@PathVariable int id, @RequestBody User request) {
        User user = userRepository.findById(id);
        if (user == null) { return null; }
        if (user.getUserType() == 'D') { return null; } // TODO? return failure: deleted
        if (user.getUserType() == 'B') { return null; } // TODO? return failure: banned

        // Check for already existing name and email, excluding the current user
        User existingName = userRepository.findByName(request.getName());
        if ( (existingName != null) && (existingName.getId() != id) ) { return null; } // TODO? return failure: username taken
        User existingEmail = userRepository.findByEmail(request.getEmail());
        if ( (existingEmail != null) && (existingEmail.getId() != id) ) {return null; } // TODO? return failure: email taken

        // Move items from User request to User user
        user.setName(request.getName());
        user.setPassword(request.getPassword());
        user.setEmail(request.getEmail());
        // Only admin can change user type
        userRepository.save(user);

        return userRepository.findById(id);
    }

    // Update a user by Mod or Admin
    @Operation(summary = "Update a user by Mod or Admin")
    @PutMapping(path = "/mods/{modId}/users/{id}")
    User updateUser(@PathVariable int modId, @PathVariable int id, @RequestBody User request) {
        User user = userRepository.findById(id);    // User ID
        User mod  = userRepository.findById(modId); // Mod ID

        if (user == null) { return null; }
        if (mod == null) { return null; }
        if (user.getUserType() == 'D') { return null; } // TODO? return failure: deleted
        if (user.getUserType() == 'B') { return null; } // TODO? return failure: banned
        if ( ((mod.getUserType() != 'M') && (mod.getUserType() != 'A'))) { return null; }   // TODO? return failure: access denied

        // Move items from User request to User user
        // Mod can change privileges or visible items like Name
        user.setName(request.getName());
        user.setUserType(request.getUserType());
        userRepository.save(user);

        return userRepository.findById(id);
    }

        // Delete a user
    @Operation(summary = "Delete a user")
    @DeleteMapping(path = "/users/{id}")
    String deleteUser(@PathVariable int id) {
        User user = userRepository.findById(id);
        if (user == null) { return failure; }
        if (user.getUserType() == 'D')   {return failureDeleted;}

        // Check if there are objects that depend on this user (i.e. a pin, note, etc.)
            // If so do the following:
        if (false) {    // TODO    // For now skip and delete user
            user.setName("[deleted]");
            user.setPassword(null);
            user.setEmail(null);
            user.setUserType('D');
            userRepository.save(user);  // Save changes to user
        } else { userRepository.deleteById(id); }   // If no dependency, delete user

        return success;
    }

    // Delete a user by Mod or Admin
    @Operation(summary = "Delete a user by Mod or Admin")
    @DeleteMapping(path = "/mods/{modId}/users/{id}")    // Mod command
    String deleteUser(@PathVariable int modId, @PathVariable int id) {
        User user = userRepository.findById(id);    // User ID
        User mod  = userRepository.findById(modId); // Mod ID

        if (user == null) { return failure; }
        if (user.getUserType() == 'D')   { return failureDeleted; }
        if (mod == null) { return failure; }
        if ((mod.getUserType() != 'M') && (mod.getUserType() != 'A')) { return failureAccessDenied; }

        // Check if there are objects that depend on this user (i.e. a pin, note, etc.)
        // If so do the following:
        if (false) {    // TODO    // For now skip check and delete user by default
            user.setName("[deleted]");
            user.setPassword(null);
            user.setEmail(null);
            user.setUserType('D');
            userRepository.save(user);  // Save changes to user
        } else {
            // If no dependency, delete user
            userRepository.deleteById(id);
        }

        return success;
    } // end mod delete user


    // READ ME: THIS METHOD WIPES THE USER TABLE (except for Admin)
        // USE ONLY FOR A FRESH TESTING ENVIRONMENT
        // Use this if you want to start with a clean table without terminating and rerunning main
    @Operation(summary = "CAUTION: THIS METHOD WIPES THE USER TABLE. FOR INITIAL TESTING ONLY.")
    @DeleteMapping(path = "/admin/wipeUserTable/{id}")
    String deleteUsers(@PathVariable int id) {
        User admin = userRepository.findById(id);   // grab user from id input

        if(admin == null) { return null; }  // User does not exist
        if(admin.getUserType()!= 'A') { return failureAccessDenied; }

        userRepository.deleteByIdNot(admin.getId()); // Wipe whole user table except for Admin

        return "UserTableWiped";
    } // end genocide
} // end class
