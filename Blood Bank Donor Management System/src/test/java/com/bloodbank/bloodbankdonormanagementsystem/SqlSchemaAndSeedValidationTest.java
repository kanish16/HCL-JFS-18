package com.bloodbank.bloodbankdonormanagementsystem;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
/**
 * Application component: small, focused class or interface owned by this package.
 */

class SqlSchemaAndSeedValidationTest {

    private static final Path SCHEMA_PATH = Path.of("src/main/resources/schema.sql");
    private static final Path SEED_PATH = Path.of("src/main/resources/seed.sql");

    @Test
    void verifySchemaContainsAllCoreTablesAndBusinessRuleConstraints() throws Exception {
        assertTrue(Files.exists(SCHEMA_PATH), "schema.sql must exist in src/main/resources");
        String schemaSql = Files.readString(SCHEMA_PATH);

        List<String> expectedTables = List.of(
                "app_users", "donors", "donation_camps", "blood_units",
                "blood_requests", "unit_issuances", "notification_logs", "audit_logs"
        );
        for (String table : expectedTables) {
            assertTrue(schemaSql.contains("CREATE TABLE IF NOT EXISTS " + table),
                    "Missing table definition: " + table);
        }

        // Verify named business-rule CHECK constraints (BR-01 through BR-10)
        List<String> expectedConstraints = List.of(
                "chk_donor_age_range",
                "chk_donor_min_weight",
                "chk_donor_blood_group",
                "chk_camp_time_window",
                "chk_unit_shelf_life_window",
                "chk_request_fulfillment_bounds",
                "chk_request_due_after_created",
                "chk_issuance_fee_non_negative",
                "chk_notification_status_and_reason",
                "chk_notification_masked_pii"
        );
        for (String constraint : expectedConstraints) {
            assertTrue(schemaSql.contains("CONSTRAINT " + constraint),
                    "Missing business-rule constraint: " + constraint);
        }

        // NFR-05 & NFR-06 checks
        assertTrue(schemaSql.contains("version             BIGINT       NOT NULL DEFAULT 0"),
                "Missing @Version optimistic lock column");
        assertTrue(schemaSql.contains("DECIMAL(12,2)"), "Monetary fee must use DECIMAL(12,2)");
        assertTrue(schemaSql.contains("TIMESTAMPTZ"), "Timestamps must use TIMESTAMPTZ (UTC)");
    }

    @Test
    void verifyJustifiedIndexesAndReportingView() throws Exception {
        String schemaSql = Files.readString(SCHEMA_PATH);

        // 2 Justified Partial Composite Indexes (NFR-04)
        assertTrue(schemaSql.contains("CREATE INDEX IF NOT EXISTS idx_blood_units_fefo_available"),
                "Missing justified FEFO partial index");
        assertTrue(schemaSql.contains("CREATE INDEX IF NOT EXISTS idx_blood_requests_open_triage"),
                "Missing justified open triage partial index");

        // 1 Reporting View (NFR-11 privacy-safe)
        assertTrue(schemaSql.contains("CREATE OR REPLACE VIEW vw_fefo_inventory_summary AS"),
                "Missing reporting view vw_fefo_inventory_summary");
        String viewDefinition = schemaSql.substring(schemaSql.indexOf("CREATE OR REPLACE VIEW vw_fefo_inventory_summary"));
        assertFalse(viewDefinition.toLowerCase().contains("d.phone"),
                "Reporting view must not expose raw donor phone PII");
    }

    @Test
    void verifySeedSqlContainsAtLeastTwentyRowsPerMainTable() throws Exception {
        assertTrue(Files.exists(SEED_PATH), "seed.sql must exist in src/main/resources");
        String seedSql = Files.readString(SEED_PATH);

        assertTrue(countSeededPrimaryKeys(seedSql, "'USR-10") >= 20, "app_users must have >= 20 rows");
        assertTrue(countSeededPrimaryKeys(seedSql, "'DNR-10") >= 20, "donors must have >= 20 rows");
        assertTrue(countSeededPrimaryKeys(seedSql, "'CMP-20") >= 20, "donation_camps must have >= 20 rows");
        assertTrue(countSeededPrimaryKeys(seedSql, "'UNT-") >= 20, "blood_units must have >= 20 rows");
        assertTrue(countSeededPrimaryKeys(seedSql, "'REQ-70") >= 20, "blood_requests must have >= 20 rows");
        assertTrue(countSeededPrimaryKeys(seedSql, "'ISS-80") >= 20, "unit_issuances must have >= 20 rows");
        assertTrue(seedSql.contains("ON CONFLICT"), "seed.sql must be idempotent");
    }

    private long countSeededPrimaryKeys(String sql, String idPrefix) {
        Pattern pattern = Pattern.compile("\\(" + Pattern.quote(idPrefix) + "\\d+'");
        Matcher matcher = pattern.matcher(sql);
        long count = 0;
        while (matcher.find()) {
            count++;
        }
        return count;
    }
}