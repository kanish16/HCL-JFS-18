package com.bloodbank.bloodbankdonormanagementsystem;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
/**
 * Application component: small, focused class or interface owned by this package.
 */

class SqlBusinessReportsValidationTest {

    private static final Path REPORTS_PATH = Path.of("src/main/resources/reports.sql");

    @Test
    void verifyFiveBusinessReportsWithJoinGroupByHavingAndPrivacyGuardrails() throws Exception {
        assertTrue(Files.exists(REPORTS_PATH), "reports.sql must exist in src/main/resources");
        String content = Files.readString(REPORTS_PATH);

        List<String> statements = Arrays.stream(content.split(";"))
                .map(String::trim)
                .filter(s -> s.toUpperCase().contains("SELECT"))
                .toList();

        assertEquals(5, statements.size(), "reports.sql must contain exactly 5 business reports");

        for (int i = 0; i < statements.size(); i++) {
            String upperSql = statements.get(i).toUpperCase();
            int reportNum = i + 1;
            assertTrue(upperSql.contains("JOIN "), "Report " + reportNum + " must use JOIN");
            assertTrue(upperSql.contains("GROUP BY"), "Report " + reportNum + " must use GROUP BY");
            assertTrue(upperSql.contains("HAVING"), "Report " + reportNum + " must use HAVING");

            // Zero raw PII in analytical outputs
            assertFalse(upperSql.contains("PASSWORD_HASH"), "Report " + reportNum + " must not expose password_hash");
            assertFalse(upperSql.contains("D.PHONE"), "Report " + reportNum + " must not expose raw donor phone PII");
            assertFalse(upperSql.contains("D.FULL_NAME"), "Report " + reportNum + " must not expose raw donor full_name PII");
        }

        // Report 1 must filter for eligible donors
        String report1 = statements.get(0).toUpperCase();
        assertTrue(report1.contains("D.ELIGIBLE = TRUE"), "Report 1 must filter WHERE d.eligible = TRUE");

        // Report 4 must pre-aggregate demand and stock in CTEs to prevent Cartesian fan-out
        String report4 = statements.get(3).toUpperCase();
        assertTrue(report4.contains("WITH DEMAND_BY_TYPE AS"),
                "Report 4 must pre-aggregate demand and stock via CTEs to avoid join fan-out");
    }
}