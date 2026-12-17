package com.bloodbank.bloodbankdonormanagementsystem.model;
/**
 * OOP design: the model package combines encapsulation, inheritance, and domain behavior.
 */

public class AdminUser extends AppUser {
    public AdminUser(String id, String username, String email) {
        super(id, username, email, "ADMIN");
    }

    @Override
    public String getLandingModule() {
        return "M5: Stock Dashboard & System Administration";
    }
}