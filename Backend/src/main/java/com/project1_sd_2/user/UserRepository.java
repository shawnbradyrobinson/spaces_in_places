package com.project1_sd_2.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * This class is what gives User Table access to database (repo)
 *
 * @author Isaiah Pridie
 */


/*
    <x, y>
    x = the entity/class being stored           (User)
    y = the type of said entity's primary key   (id)
 */
public interface UserRepository extends JpaRepository<User, Integer> {

    User findUserById(int id);

    default User findById(int id) {      // Select a user from the User table where id = ?

        User user = findUserById(id);

        if (user == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User ID was null. "); }

        if ( (user.getUserType() == 'D' ) || (user.getUserType() == 'B') ) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User of User ID is banned or deleted. ");
        }

        return user;
    }

    @Transactional  // Tells Spring
    void deleteById(int id);    // Delete a user from the User table where id = ?

    User findByName(String name);   // Used for checking already existing usernames at Sign Up
        // Spring looks at method names and (is supposed to) conveniently generates function

    User findByEmail(String email); // Used for checking already existing emails at SignUp


    /**
     * WARNING: THIS WIPES THE USER TABLE EXCEPT FOR THE PARAMETER ID.
     * This is intended only for resetting the user table for clean tests.
     * @param id ID of the only user NOT to be wiped from the user table
     */
    @Transactional
    void deleteByIdNot(int id);  // delete all users except for this id.

}
