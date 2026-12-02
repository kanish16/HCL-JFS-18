package com.bloodbank.bloodbankdonormanagementsystem;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

class SqlSchemaAndSeedValidationTest {

    private static final Path SCHEMA_PATH = Path.of("src/main/resources/schema.sql");
    private static final Path SEED_PATH = Path.of("src/main/resources/seed.sql");

    @Test
    void verifySchemaContainsAllCoreTablesAndNfrConstraints() throws Exception {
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

        // NFR-05: Optimistic locking version columns
        assertTrue(schemaSql.contains("version             BIGINT       NOT NULL DEFAULT 0"),
                "Missing @Version optimistic lock column");

        // NFR-06: BigDecimal DECIMAL(12,2) and UTC TIMESTAMPTZ
        assertTrue(schemaSql.contains("DECIMAL(12,2)"), "Monetary fee must use DECIMAL(12,2)");
        assertTrue(schemaSql.contains("TIMESTAMPTZ"), "Timestamps must use TIMESTAMPTZ (UTC)");

        // NFR-04: Composite FEFO & triage indexes
        assertTrue(schemaSql.contains("idx_blood_units_fefo"), "Missing FEFO composite index");
        assertTrue(schemaSql.contains("idx_blood_requests_triage"), "Missing triage composite index");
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

        // Idempotency check
        assertTrue(seedSql.contains("ON CONFLICT"), "seed.sql must be idempotent");
    }

    private long countSeededPrimaryKeys(String sql, String idPrefix) {
        // Counts row-start primary key tuples like ('USR-1001',
        Pattern pattern = Pattern.compile("\\(" + Pattern.quote(idPrefix) + "\\d+'");
        Matcher matcher = pattern.matcher(sql);
        long count = 0;
        while (matcher.find()) {
            count++;
        }
        return count;
    }
}