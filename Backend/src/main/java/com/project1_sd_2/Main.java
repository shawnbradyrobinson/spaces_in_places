package com.project1_sd_2;

import com.project1_sd_2.moderation.Moderator;
import com.project1_sd_2.moderation.ModeratorRepository;
import com.project1_sd_2.user.User;
import com.project1_sd_2.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.beans.BeanProperty;

/**
 * @author Isaiah Pridie
 * Code based off of backend experiment 2_1: springboot_example/src/main/java/onetoone/Main.java
 */

@SpringBootApplication
public class Main {

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    // Upon server creation, set up an admin in the database
    @Bean
    CommandLineRunner initAdmin(UserRepository userRepository/*, ModeratorRepository moderatorRepository*/) {
        return args -> {

            User potentialAdmin = userRepository.findByName("ADMIN");

            if (potentialAdmin == null) {   // if an Admin does not already exist
                User admin = new User();    // Create new user
                admin.setName("ADMIN");
                admin.setPassword("ADMIN"); // Something easy to remember
                admin.setEmail(""); // No email
                admin.setUserType('A');
                userRepository.save(admin); // Save to database
            }

            /*User admin = userRepository.findByName("ADMIN");    // Fetch ADMIN user
            Moderator potentialModAdmin = moderatorRepository.findById(admin.getId()).orElse(null); // Grab admin from moderator table

            if (potentialModAdmin == null) {    // If no Admin inside ModeratorTable, add admin
                Moderator modAdmin = new Moderator();   // New moderator objects
                modAdmin.setMod(admin);     // Add user admin to object
                moderatorRepository.save(modAdmin); // Save object in moderator table
            }
             */
        };  // end args
    }   // end @Bean
}   // end class