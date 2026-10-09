package com.project1_sd_2.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Table;   // For @Table. ig "user" is a keyword for SQL. Thus, "user" is an invalid name
import jakarta.persistence.Id;

/**
 * @author Isaiah Pridie
 */

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Table Columns:
    private int id;             // User ID
    private String name;        // User Name
    // @ // JsonIgnore // If a user object is sent to frontend, do NOT send password
    private String password;    // User Password
    private String email;       // User Email
    private char userType;      // User Type                U = Default, M = Mod, A = Admin, D = Deleted, B = Banned
//  private String userPic_URL; // Profile Picture       // TODO: Finalize decision on Profile Pictures


    // Getters and Setters:

    public int getId() { return id;}
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public char getUserType() { return userType; }
    public void setUserType(char userType) { this.userType = userType; }

//    public String getPP() { return userPic_URL; }
//    public void setPP(String userPic_URL) { this.userPic_URL = userPic_URL; }

}
