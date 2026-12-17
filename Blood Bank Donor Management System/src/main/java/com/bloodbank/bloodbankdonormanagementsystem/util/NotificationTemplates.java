package com.bloodbank.bloodbankdonormanagementsystem.util;

import com.bloodbank.bloodbankdonormanagementsystem.model.BloodRequest;
import com.bloodbank.bloodbankdonormanagementsystem.model.Donor;
import java.time.Instant;
/**
 * Infrastructure support: utility classes handle import/export and notification formatting.
 */

public final class NotificationTemplates {

    private NotificationTemplates() {}

    public static String renderEmergencyDonorAlert(Donor donor, BloodRequest request, String correlationId) {
        return """
                ============================================================
                [URGENT BLOOD DONATION ALERT] - Ref: %s
                ============================================================
                Dear %s (Donor ID: %s),
                
                An urgent %s blood request has been raised by %s.
                - Required Blood Group : %s
                - Required Component   : %s
                - Urgency Priority     : %s
                
                Your blood group (%s) is compatible. Please report to the
                nearest collection desk if you are available to donate.
                ============================================================
                """.formatted(
                correlationId,
                donor.getName(),
                donor.getDonorId(),
                request.getUrgency(),
                request.getHospitalName(),
                request.getBloodGroup(),
                request.getComponentType(),
                request.getUrgency(),
                donor.getBloodGroup()
        );
    }

    public static String renderBroadcastAuditSummary(
            String correlationId,
            String requestId,
            int totalTargeted,
            long deliveredCount,
            long failedCount,
            long durationMs,
            Instant completedAtUtc) {
        return """
                +----------------------------------------------------------+
                | ASYNC EMERGENCY BROADCAST AUDIT SUMMARY                  |
                +----------------------------------------------------------+
                | Correlation ID : %-39s |
                | Request ID     : %-39s |
                | Completed (UTC): %-39s |
                | Elapsed Time   : %-36d ms |
                | Targeted       : %-39d |
                | Delivered      : %-39d |
                | Fallbacks      : %-39d |
                +----------------------------------------------------------+
                """.formatted(
                correlationId,
                requestId,
                completedAtUtc.toString(),
                durationMs,
                totalTargeted,
                deliveredCount,
                failedCount
        );
    }
}