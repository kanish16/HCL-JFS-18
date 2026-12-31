# Assignment 4 — Maven, IDE, and Debugging

## Overview
This project fulfills **Assignment 4 (Maven, IDE, and Debugging)** using Java 17, Apache Maven, JUnit 5, and IntelliJ IDEA. It demonstrates standard Maven project organization, external dependency management, Maven build lifecycle execution (`compile`, `test`, `package`), IDE breakpoint debugging of a logical defect, and JVM stack trace diagnosis.

---

## Requirements vs. Implementation Summary

|   #   | Assignment Requirement                                                                             | What Was Implemented                                                                                                                                                                                           | Deliverable / Evidence                                                                                 |
|:-----:|:---------------------------------------------------------------------------------------------------|:---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:-------------------------------------------------------------------------------------------------------|
| **1** | Create a Maven Java project using the standard directory structure                                 | Structured project under `Assignments/Module 4/maven-debugging-assignment/` with `pom.xml`, `src/main/java`, and `src/test/java`                                                                               | Project directory & `pom.xml`                                                                          |
| **2** | Add one external dependency and explain why the project requires it                                | Added `org.junit.jupiter:junit-jupiter:5.10.2` (`<scope>test</scope>`) with `maven-surefire-plugin` for automated unit testing without bloating the production JAR                                             | `pom.xml` & `debugging-report.md` (Section 1)                                                          |
| **3** | Run Maven `compile`, `test`, and `package` phases                                                  | Executed `mvn clean compile`, `mvn test > test-output.txt`, and `mvn package` cleanly (`Tests run: 4, Failures: 0, Errors: 0`, `BUILD SUCCESS`)                                                                | `test-output.txt` & `target/maven-debugging-assignment-1.0.0.jar`                                      |
| **4** | Write a program with a logical defect, use breakpoints & variable inspection, and document the fix | Built `OrderDiscountCalculator.java` where integer division (`discountPercent / 100`) truncated `15 / 100` to `0`; inspected variables in IntelliJ Debugger and fixed divisor to `100.0`, verified via JUnit 5 | `OrderDiscountCalculator.java`, `OrderDiscountCalculatorTest.java` & `debugging-report.md` (Section 3) |
| **5** | Inspect a stack trace and identify exception type, likely source, and next debugging step          | Captured a `NullPointerException` from `parseCustomerCode(null)` and documented the exception type, failing line (`OrderDiscountCalculator.java:41`), and next debugging/validation steps                      | `OrderDiscountCalculator.java` & `debugging-report.md` (Section 4)                                     |

---

## Project Structure
```text
maven-debugging-assignment/
├── pom.xml
├── README.md
├── debugging-report.md
├── test-output.txt
└── src/
    ├── main/
    │   └── java/
    │       └── com/assignment4/
    │           └── OrderDiscountCalculator.java
    └── test/
        └── java/
            └── com/assignment4/
                └── OrderDiscountCalculatorTest.java