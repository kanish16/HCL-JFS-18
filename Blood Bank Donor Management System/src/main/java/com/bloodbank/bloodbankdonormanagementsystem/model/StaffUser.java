package com.bloodbank.bloodbankdonormanagementsystem.model;
/**
 * OOP design: the model package combines encapsulation, inheritance, and domain behavior.
 */

public class StaffUser extends AppUser {
    public StaffUser(String id, String username, String email) {
        super(id, username, email, "STAFF");
    }

    @Override
    public String getLandingModule() {
        return "M3: Blood Collection, Testing & Inventory";
    }
}