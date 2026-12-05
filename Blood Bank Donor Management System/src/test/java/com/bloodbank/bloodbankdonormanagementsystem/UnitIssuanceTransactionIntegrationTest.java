package com.bloodbank.bloodbankdonormanagementsystem;

import com.bloodbank.bloodbankdonormanagementsystem.dto.UnitIssuanceResultDto;
import com.bloodbank.bloodbankdonormanagementsystem.model.BloodRequest;
import com.bloodbank.bloodbankdonormanagementsystem.model.BloodUnit;
import com.bloodbank.bloodbankdonormanagementsystem.model.RequestStatus;
import com.bloodbank.bloodbankdonormanagementsystem.model.UnitStatus;
import com.bloodbank.bloodbankdonormanagementsystem.repository.CrudRepository;
import com.bloodbank.bloodbankdonormanagementsystem.repository.InMemoryRepository;
import com.bloodbank.bloodbankdonormanagementsystem.service.UnitIssuanceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class UnitIssuanceTransactionIntegrationTest {

    private CrudRepository<BloodRequest, String> requestRepo;
    private CrudRepository<BloodUnit, String> unitRepo;
    private UnitIssuanceService issuanceService;

    @BeforeEach
    void setUp() {
        requestRepo = new InMemoryRepository<>(BloodRequest::getRequestId);
        unitRepo = new InMemoryRepository<>(BloodUnit::getBarcode);
        issuanceService = new UnitIssuanceService(requestRepo, unitRepo);
    }

    @Test
    void testAtomicUnitIssuanceCommitsAllStateChanges() {
        BloodRequest request = new BloodRequest("Apollo", "O-", "PRBC", 1, "STAT");
        BloodUnit unit = new BloodUnit("DNR-1005", "O-", "PRBC");
        requestRepo.save(request);
        unitRepo.save(unit);

        UnitIssuanceResultDto result = issuanceService.issueUnitAtomically(
                request.getRequestId(), unit.getBarcode(), new BigDecimal("1450.00"), () -> true);

        assertNotNull(result.issuanceId());
        assertEquals(new BigDecimal("1450.00"), result.processingFee());
        assertInstanceOf(UnitStatus.Issued.class, unit.getStatus());
        assertInstanceOf(RequestStatus.Fulfilled.class, request.getStatus());
        assertEquals(1L, unit.getVersion());
        assertEquals(1L, request.getVersion());
        assertEquals(1, issuanceService.getIssuedLedgerCount());
    }

    @Test
    void testTransactionRollbackRestoresUnitAndRequestOnDownstreamFailure() {
        BloodRequest request = new BloodRequest("KG Hospital", "O+", "PRBC", 2, "URGENT");
        BloodUnit unit = new BloodUnit("DNR-1001", "O+", "PRBC");
        requestRepo.save(request);
        unitRepo.save(unit);

        // Simulate a failure in Step 3 (billing/audit write) after Step 1 & Step 2 mutated entities
        assertThrows(IllegalStateException.class, () ->
                issuanceService.issueUnitAtomically(
                        request.getRequestId(), unit.getBarcode(), new BigDecimal("1450.00"), () -> false));

        // Verify complete rollback: unit stays AVAILABLE at version 0, request stays PENDING with 0 fulfilled
        assertInstanceOf(UnitStatus.Available.class, unit.getStatus());
        assertEquals(0L, unit.getVersion());
        assertInstanceOf(RequestStatus.Pending.class, request.getStatus());
        assertEquals(0, request.getUnitsFulfilled());
        assertEquals(0L, request.getVersion());
        assertEquals(0, issuanceService.getIssuedLedgerCount());
    }

    @Test
    void testConcurrentIssuanceRaceConditionRollsBackSecondThread() throws Exception {
        BloodRequest req1 = new BloodRequest("Apollo", "O-", "PRBC", 1, "STAT");
        BloodRequest req2 = new BloodRequest("GKNM", "O-", "PRBC", 1, "STAT");
        BloodUnit contestedUnit = new BloodUnit("DNR-1005", "O-", "PRBC");
        requestRepo.save(req1);
        requestRepo.save(req2);
        unitRepo.save(contestedUnit);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch readyLatch = new CountDownLatch(2);
        CountDownLatch startGate = new CountDownLatch(1);

        Callable<Boolean> task1 = () -> {
            readyLatch.countDown();
            startGate.await();
            issuanceService.issueUnitAtomically(req1.getRequestId(), contestedUnit.getBarcode(), new BigDecimal("1450.00"), () -> true);
            return true;
        };

        Callable<Boolean> task2 = () -> {
            readyLatch.countDown();
            startGate.await();
            issuanceService.issueUnitAtomically(req2.getRequestId(), contestedUnit.getBarcode(), new BigDecimal("1450.00"), () -> true);
            return true;
        };

        List<Future<Boolean>> futures = List.of(pool.submit(task1), pool.submit(task2));
        readyLatch.await();
        startGate.countDown(); // Fire both threads simultaneously

        int successCount = 0;
        int failureCount = 0;
        for (Future<Boolean> f : futures) {
            try {
                if (f.get(3, TimeUnit.SECONDS)) {
                    successCount++;
                }
            } catch (ExecutionException ex) {
                failureCount++;
            }
        }
        pool.shutdown();

        // Exactly 1 thread wins the bag; the second thread rolls back cleanly without double-issuance
        assertEquals(1, successCount, "Exactly one concurrent staff transaction must succeed");
        assertEquals(1, failureCount, "Competing concurrent transaction must fail and roll back");
        assertEquals(1, issuanceService.getIssuedLedgerCount());
        assertEquals(1L, contestedUnit.getVersion());
    }

    @Test
    void verifySqlTransactionScriptContainsBeginCommitAndRollback() throws Exception {
        Path txSqlPath = Path.of("src/main/resources/transactions.sql");
        assertTrue(Files.exists(txSqlPath), "transactions.sql must exist");
        String sql = Files.readString(txSqlPath).toUpperCase();
        assertTrue(sql.contains("BEGIN;"));
        assertTrue(sql.contains("COMMIT;"));
        assertTrue(sql.contains("ROLLBACK;"));
        assertTrue(sql.contains("VERSION = VERSION + 1"));
    }
}