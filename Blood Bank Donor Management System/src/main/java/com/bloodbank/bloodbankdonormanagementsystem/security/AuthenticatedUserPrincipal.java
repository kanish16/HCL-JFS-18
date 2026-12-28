package com.bloodbank.bloodbankdonormanagementsystem.security;

public record AuthenticatedUserPrincipal(
        String username,
        Role role,
        String donorId,
        String hospitalName
) {}