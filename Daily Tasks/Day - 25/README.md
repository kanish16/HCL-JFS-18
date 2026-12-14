# Day 25 – Spring Core Concepts: Notification Lab

## 📌 Objective

The objective of this task is to understand and implement fundamental Spring Core concepts using a Spring Boot application.

This project demonstrates how Spring manages objects (beans), injects dependencies, controls bean selection, manages bean lifecycle, and handles different bean scopes.

## 🛠️ Technologies Used

- Java 21
- Spring Boot 4.2.0
- Maven
- Spring Core
- IntelliJ IDEA

## 📂 Project Structure

```text
NotificationLab/
│
├── pom.xml
│
└── src/
    └── main/
        ├── java/
        │   └── com/example/notificationlab/
        │       │
        │       ├── NotificationLabApplication.java
        │       │
        │       ├── sender/
        │       │   ├── NotificationSender.java
        │       │   ├── EmailNotificationSender.java
        │       │   └── SmsNotificationSender.java
        │       │
        │       ├── service/
        │       │   └── NotificationService.java
        │       │
        │       ├── scope/
        │       │   ├── SingletonBean.java
        │       │   └── PrototypeBean.java
        │       │
        │       └── runner/
        │           └── NotificationLabRunner.java
        │
        └── resources/
            └── application.properties
```

## 📚 Concepts Implemented

### 1. Dependency Injection

Implemented constructor-based dependency injection to supply notification sender objects to `NotificationService`.

Spring automatically creates and injects the required dependencies instead of manually creating objects using the `new` keyword.

### 2. Interface and Multiple Implementations

Created a common `NotificationSender` interface with two implementations:

- `EmailNotificationSender` – Sends email notifications.
- `SmsNotificationSender` – Sends SMS notifications.

Both classes implement the `sendNotification()` method.

### 3. @Primary Annotation

Used `@Primary` on `EmailNotificationSender`.

When multiple implementations of the same interface are available, Spring selects the primary implementation by default.

### 4. @Qualifier Annotation

Used `@Qualifier("smsNotificationSender")` to explicitly inject the SMS implementation.

This demonstrates how to select a particular bean when multiple implementations are available.

### 5. Bean Lifecycle

Implemented the following lifecycle annotations:

| Annotation       | Purpose                            |
|------------------|------------------------------------|
| `@PostConstruct` | Executes after bean initialization |
| `@PreDestroy`    | Executes during bean destruction   |

Constructor, initialization, and destruction messages are printed to observe the Spring bean lifecycle.

### 6. Singleton Scope

Implemented `SingletonBean` using the default Spring singleton scope.

Two references to the same bean were compared using `System.identityHashCode()` and the `==` operator.

**Result:** Both references point to the same object.

### 7. Prototype Scope

Implemented `PrototypeBean` using `@Scope("prototype")`.

Used Spring's `ObjectProvider<PrototypeBean>` to request two separate instances.

**Result:** Each request returns a new object.

Note: Spring does not automatically invoke destruction callbacks such as `@PreDestroy` for prototype-scoped beans.

## ⚙️ Implementation Workflow

1. Created a Spring Boot Maven project.
2. Created the `NotificationSender` interface.
3. Implemented Email and SMS notification classes.
4. Registered the implementations as Spring-managed components.
5. Used `@Primary` and `@Qualifier` for bean selection.
6. Created `NotificationService` using constructor injection.
7. Implemented singleton and prototype scoped beans.
8. Used `ObjectProvider` to retrieve prototype instances.
9. Created `NotificationLabRunner` using `CommandLineRunner` to execute all demonstrations.
10. Ran the application and verified the console output.

## ▶️ How to Run the Project

### Prerequisites

- JDK 21 or later compatible with the project.
- Maven 3.9 or later.

### Step 1: Clone the repository

```bash
git clone <your-repository-url>
```

### Step 2: Navigate to the project directory

```bash
cd NotificationLab
```

### Step 3: Compile the project

```bash
mvn clean compile
```

### Step 4: Run the application

```bash
mvn spring-boot:run
```

## 🖥️ Output

```text
========== NOTIFICATION LAB ==========

--- PRIMARY SENDER ---
EMAIL SENT: Your registration was successful.

--- QUALIFIER: SMS SENDER ---
SMS SENT: Your OTP is 123456.

========== SINGLETON SCOPE ==========
Singleton Object 1: 215632153
Singleton Object 2: 215632153
Same Singleton Object: true

========== PROTOTYPE SCOPE ==========
PrototypeBean constructor called
PrototypeBean initialized
PrototypeBean constructor called
PrototypeBean initialized
Prototype Object 1: 54134077
Prototype Object 2: 346377974
Same Prototype Object: false

========== LAB COMPLETED ==========
```

*Note: Identity hash codes may differ between executions. The important result is that singleton references are identical and prototype references are different.*

## 📊 Task Verification

| Requirement                   | Implementation                 | Status     |
|-------------------------------|--------------------------------|------------|
| NotificationSender interface  | Common notification contract   | Completed  |
| Email implementation          | EmailNotificationSender        | Completed  |
| SMS implementation            | SmsNotificationSender          | Completed  |
| Constructor injection         | NotificationService            | Completed  |
| @Primary                      | Email implementation           | Completed  |
| @Qualifier                    | SMS implementation             | Completed  |
| Bean lifecycle                | @PostConstruct and @PreDestroy | Completed  |
| Singleton scope               | SingletonBean                  | Completed  |
| Prototype scope               | PrototypeBean                  | Completed  |
| Identity hash code comparison | NotificationLabRunner          | Completed  |

## 🎯 Learning Outcomes

After completing this task, I understood:

- How Spring IoC manages object creation.
- How Dependency Injection works through constructors.
- How interfaces support multiple implementations.
- How `@Primary` and `@Qualifier` control bean selection.
- How Spring bean lifecycle callbacks work.
- The difference between singleton and prototype scopes.
- How `ObjectProvider` retrieves Spring-managed beans.

## 📝 Conclusion

Successfully completed the Spring Core Notification Lab using Java 21 and Spring Boot.

The application demonstrates dependency injection, bean selection, bean lifecycle management, and singleton and prototype scopes through a practical notification system.
