
package com.example.concurrency;

import java.util.concurrent.ExecutionException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class PriceAggregator {

    // Simulates a slow supplier API
    private static double fetchPrice(String supplier, boolean shouldFail) {

        System.out.println(
                supplier + " started on thread: "
                        + Thread.currentThread().getName()
        );

        try {
            // Simulate a slow network request
            Thread.sleep(1500);

            // Simulate supplier failure
            if (shouldFail) {
                throw new RuntimeException(
                        supplier + " is currently unavailable!"
                );
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(
                    supplier + " request was interrupted", e
            );
        }

        double price;

        switch (supplier) {
            case "Supplier A":
                price = 1200.0;
                break;

            case "Supplier B":
                price = 1150.0;
                break;

            case "Supplier C":
                price = 1100.0;
                break;

            default:
                price = 0.0;
        }

        System.out.println(
                supplier + " returned price: Rs." + price
        );

        return price;
    }

    // Measures execution time
    private static double getExecutionTime(long startTime) {
        return (System.nanoTime() - startTime) / 1_000_000_000.0;
    }

    public static void main(String[] args) {

        ExecutorService executor =
                Executors.newFixedThreadPool(3);

        try {

            // ==========================================
            // 1. SEQUENTIAL EXECUTION
            // ==========================================

            System.out.println("\n========== 1. SEQUENTIAL EXECUTION ==========");

            long sequentialStart = System.nanoTime();

            double priceA = fetchPrice("Supplier A", false);
            double priceB = fetchPrice("Supplier B", false);
            double priceC = fetchPrice("Supplier C", false);

            double sequentialTime =
                    getExecutionTime(sequentialStart);

            System.out.println("Supplier A: Rs." + priceA);
            System.out.println("Supplier B: Rs." + priceB);
            System.out.println("Supplier C: Rs." + priceC);

            System.out.printf(
                    "Sequential execution time: %.2f seconds%n",
                    sequentialTime
            );


            // ==========================================
            // 2. EXECUTORSERVICE + CALLABLE
            // ==========================================

            System.out.println(
                    "\n========== 2. EXECUTORSERVICE + CALLABLE =========="
            );

            long executorStart = System.nanoTime();

            List<Callable<Double>> tasks = new ArrayList<>();

            tasks.add(() -> fetchPrice("Supplier A", false));
            tasks.add(() -> fetchPrice("Supplier B", false));
            tasks.add(() -> fetchPrice("Supplier C", false));

            // Submit all tasks and wait for their completion
            List<Future<Double>> results = executor.invokeAll(tasks);

            for (int i = 0; i < results.size(); i++) {
                System.out.println(
                        "Supplier " + (char) ('A' + i)
                                + " price: Rs." + results.get(i).get()
                );
            }

            double executorTime =
                    getExecutionTime(executorStart);

            System.out.printf(
                    "ExecutorService execution time: %.2f seconds%n",
                    executorTime
            );


            // ==========================================
            // 3. COMPLETABLEFUTURE + ALL OF
            // ==========================================

            System.out.println(
                    "\n========== 3. COMPLETABLEFUTURE =========="
            );

            long futureStart = System.nanoTime();

            CompletableFuture<Double> futureA =
                    CompletableFuture.supplyAsync(
                            () -> fetchPrice("Supplier A", false),
                            executor
                    );

            CompletableFuture<Double> futureB =
                    CompletableFuture.supplyAsync(
                            () -> fetchPrice("Supplier B", false),
                            executor
                    );

            CompletableFuture<Double> futureC =
                    CompletableFuture.supplyAsync(
                            () -> fetchPrice("Supplier C", false),
                            executor
                    );

            // Wait until all three futures complete
            CompletableFuture.allOf(
                    futureA, futureB, futureC
            ).join();

            System.out.println("Supplier A: Rs." + futureA.join());
            System.out.println("Supplier B: Rs." + futureB.join());
            System.out.println("Supplier C: Rs." + futureC.join());

            double futureTime =
                    getExecutionTime(futureStart);

            System.out.printf(
                    "CompletableFuture execution time: %.2f seconds%n",
                    futureTime
            );


            // ==========================================
            // 4. FAILURE HANDLING WITH EXCEPTIONALLY()
            // ==========================================

            System.out.println(
                    "\n========== 4. FAILURE HANDLING =========="
            );

            long failureStart = System.nanoTime();

            CompletableFuture<Double> failureA =
                    CompletableFuture.supplyAsync(
                            () -> fetchPrice("Supplier A", false),
                            executor
                    );

            CompletableFuture<Double> failureB =
                    CompletableFuture.supplyAsync(
                            () -> fetchPrice("Supplier B", false),
                            executor
                    );

            CompletableFuture<Double> failureC =
                    CompletableFuture.supplyAsync(
                            () -> fetchPrice("Supplier C", true),
                            executor
                    ).exceptionally(ex -> {
                        System.out.println(
                                "Error handled: " + ex.getMessage()
                        );

                        System.out.println(
                                "Using fallback price: Rs.999.0"
                        );

                        return 999.0;
                    });

            // Wait for all tasks, including the handled failure
            CompletableFuture.allOf(
                    failureA, failureB, failureC
            ).join();

            System.out.println(
                    "Supplier A: Rs." + failureA.join()
            );

            System.out.println(
                    "Supplier B: Rs." + failureB.join()
            );

            System.out.println(
                    "Supplier C: Rs." + failureC.join()
            );

            System.out.printf(
                    "Failure handling execution time: %.2f seconds%n",
                    getExecutionTime(failureStart)
            );


            // ==========================================
            // 5. FINAL TIMING COMPARISON
            // ==========================================

            System.out.println(
                    "\n========== FINAL TIMING COMPARISON =========="
            );

            System.out.printf(
                    "Sequential:        %.2f seconds%n",
                    sequentialTime
            );

            System.out.printf(
                    "ExecutorService:   %.2f seconds%n",
                    executorTime
            );

            System.out.printf(
                    "CompletableFuture: %.2f seconds%n",
                    futureTime
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println(
                    "Main execution was interrupted."
            );

        } catch (ExecutionException e) {

            System.out.println(
                    "A supplier task failed: " + e.getCause()
            );

        } finally {

            // Shut down the thread pool
            executor.shutdown();

            System.out.println("\nExecutorService shut down.");
        }
    }
}
