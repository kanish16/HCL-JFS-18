package com.bloodbank.bloodbankdonormanagementsystem;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SqlBusinessReportsValidationTest {

    private static final Path REPORTS_PATH = Path.of("src/main/resources/reports.sql");

    @Test
    void verifyFiveBusinessReportsWithJoinGroupByAndHaving() throws Exception {
        assertTrue(Files.exists(REPORTS_PATH), "reports.sql must exist in src/main/resources");
        String content = Files.readString(REPORTS_PATH);

        // Split into individual SQL statements terminated by semicolon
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

            // NFR-11: Ensure sensitive columns (password_hash, raw phone) are never selected in reports
            assertFalse(upperSql.contains("PASSWORD_HASH"), "Report " + reportNum + " must not expose password_hash");
            assertFalse(upperSql.contains("D.PHONE"), "Report " + reportNum + " must not expose raw donor phone PII");
        }
    }
}