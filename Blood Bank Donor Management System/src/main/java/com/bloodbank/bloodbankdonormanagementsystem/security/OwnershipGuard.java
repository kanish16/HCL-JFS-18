package com.bloodbank.bloodbankdonormanagementsystem.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class OwnershipGuard {

    public AuthenticatedUserPrincipal currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthenticatedUserPrincipal principal)) {
            throw new AccessDeniedException("Unauthenticated");
        }
        return principal;
    }

    public void checkDonorAccess(String targetDonorId) {
        AuthenticatedUserPrincipal user = currentUser();
        if (user.role() == Role.ADMIN || user.role() == Role.STAFF) {
            return;
        }
        if (user.role() == Role.DONOR && targetDonorId.equals(user.donorId())) {
            return;
        }
        throw new AccessDeniedException("You do not have permission to access donor " + targetDonorId);
    }

    public void checkHospitalAccess(String targetHospitalName) {
        AuthenticatedUserPrincipal user = currentUser();
        if (user.role() == Role.ADMIN || user.role() == Role.STAFF) {
            return;
        }
        if (user.role() == Role.HOSPITAL
                && user.hospitalName() != null
                && user.hospitalName().equalsIgnoreCase(targetHospitalName)) {
            return;
        }
        throw new AccessDeniedException("You do not have permission to access requests for " + targetHospitalName);
    }
}