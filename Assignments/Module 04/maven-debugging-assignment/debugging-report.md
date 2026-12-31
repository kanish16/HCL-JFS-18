# Assignment 4 — Maven, IDE, and Debugging Report

## 1. External Dependency Justification
- **Dependency Added:** `org.junit.jupiter:junit-jupiter:5.10.2` (`<scope>test</scope>`)
- **Why the Project Requires It:** Core Java does not include an automated unit-testing framework or assertion engine. JUnit Jupiter provides `@Test` annotations and assertion methods (`assertEquals`, `assertThrows`) that integrate directly with Maven's `maven-surefire-plugin` during the `mvn test` and `mvn package` lifecycle phases, ensuring regressions are caught automatically before packaging the JAR. Scoping it as `test` keeps test libraries out of the production artifact.

---

## 2. Maven Build Lifecycle Verification
Executed the three required lifecycle phases cleanly:
1. `mvn compile` — Compiled `OrderDiscountCalculator.java` into `target/classes` targeting Java 17 bytecode.
2. `mvn test` — Executed 4 JUnit 5 test cases in `OrderDiscountCalculatorTest` via Surefire (`Tests run: 4, Failures: 0, Errors: 0`).
3. `mvn package` — Verified compilation and unit tests, then packaged the compiled classes into `target/maven-debugging-assignment-1.0.0.jar`.

---

## 3. Logical Defect Investigation & Correction (Breakpoints & Variable Inspection)
- **Observed Symptom:** Calling `calculateFinalAmount(List.of(3200.0, 2000.0))` returned `5200.0` instead of the expected `4420.0` (15% discount applied).
- **IDE Debugging Steps (IntelliJ IDEA):**
    1. Placed a line breakpoint on `double discount = subtotal * (discountPercent / 100);` and launched the test in **Debug** mode (`Shift + F9`).
    2. Inspected the **Variables** pane at suspension: `subtotal = 5200.0` and `discountPercent = 15` were both computed accurately.
    3. Evaluated the sub-expression `discountPercent / 100` using **Evaluate Expression (`Alt + F8`)** and stepped over (`F8`), observing `discount = 0.0`.
- **Root Cause:** In Java, dividing two `int` operands (`15 / 100`) performs integer division, truncating the fractional quotient `0.15` to `0` before multiplying by `subtotal`.
- **Correction:** Changed the divisor to a `double` literal (`discountPercent / 100.0`) to enforce floating-point arithmetic, yielding `5200.0 * 0.15 = 780.0` and a final total of `4420.0`.

---

## 4. Stack Trace Analysis
### Captured Stack Trace
```text
Exception in thread "main" java.lang.NullPointerException: Cannot invoke "String.trim()" because "rawCode" is null
	at com.hcl.jfs.assignment4.OrderDiscountCalculator.parseCustomerCode(OrderDiscountCalculator.java:41)
	at com.hcl.jfs.assignment4.OrderDiscountCalculator.main(OrderDiscountCalculator.java:51)