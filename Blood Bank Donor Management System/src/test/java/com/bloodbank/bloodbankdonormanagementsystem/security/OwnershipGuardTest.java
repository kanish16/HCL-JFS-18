package com.bloodbank.bloodbankdonormanagementsystem.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OwnershipGuardTest {

    private final OwnershipGuard guard = new OwnershipGuard();

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateAs(String username, Role role, String donorId, String hospitalName) {
        var principal = new AuthenticatedUserPrincipal(username, role, donorId, hospitalName);
        var auth = new UsernamePasswordAuthenticationToken(principal, null, List.of());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    void unauthenticatedUserIsDenied() {
        assertThrows(AccessDeniedException.class, () -> guard.checkDonorAccess("DNR-1001"));
        assertThrows(AccessDeniedException.class, () -> guard.checkHospitalAccess("City General"));
    }

    @Test
    void adminAndStaffCanAccessAnyDonorAndHospital() {
        authenticateAs("staff1", Role.STAFF, null, null);
        assertDoesNotThrow(() -> guard.checkDonorAccess("DNR-1001"));
        assertDoesNotThrow(() -> guard.checkHospitalAccess("Apollo Hospital"));

        authenticateAs("admin1", Role.ADMIN, null, null);
        assertDoesNotThrow(() -> guard.checkDonorAccess("DNR-2002"));
        assertDoesNotThrow(() -> guard.checkHospitalAccess("City General"));
    }

    @Test
    void donorCanAccessOwnRecordOnly() {
        authenticateAs("donor1", Role.DONOR, "DNR-1001", null);
        assertDoesNotThrow(() -> guard.checkDonorAccess("DNR-1001"));
        assertThrows(AccessDeniedException.class, () -> guard.checkDonorAccess("DNR-9999"));
        assertThrows(AccessDeniedException.class, () -> guard.checkHospitalAccess("City General"));
    }

    @Test
    void hospitalCanAccessOwnRequestsOnlyCaseInsensitive() {
        authenticateAs("hosp1", Role.HOSPITAL, null, "City General");
        assertDoesNotThrow(() -> guard.checkHospitalAccess("city general"));
        assertThrows(AccessDeniedException.class, () -> guard.checkHospitalAccess("Other Hospital"));
        assertThrows(AccessDeniedException.class, () -> guard.checkDonorAccess("DNR-1001"));
    }
}