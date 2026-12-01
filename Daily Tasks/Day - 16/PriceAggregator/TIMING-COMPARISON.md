
# Day 16 - Concurrency Essentials: Price Aggregator

## 1. Execution Time Comparison

Each supplier takes approximately 1.5 seconds to respond.

| Approach                   | Expected Time | Execution Behaviour                             |
|----------------------------|--------------:|-------------------------------------------------|
| Sequential                 |  ~4.5 seconds | One supplier runs after another                 |
| ExecutorService + Callable |  ~1.5 seconds | Suppliers execute concurrently                  |
| CompletableFuture.allOf()  |  ~1.5 seconds | Asynchronous execution with combined completion |

## 2. Failure Handling

- Supplier A: Returns its price successfully.
- Supplier B: Returns its price successfully.
- Supplier C: Simulates a failure.
- exceptionally() catches the failure and returns a fallback price of Rs.999.

## 3. Conclusion

Sequential execution takes longer because each supplier must finish before the next one starts.

ExecutorService improves performance by executing supplier requests concurrently using multiple threads.

CompletableFuture provides asynchronous execution and convenient exception handling through methods such as exceptionally().

Concurrent execution reduces waiting time when supplier requests are independent and can run simultaneously.

## 4. Actual Execution Timings

![img.png](img.png)