# Day 25 – Spring Core Concepts: Notification Lab

## 1. Objective

The objective of this task is to understand the basic concepts of Spring Core, including:

- Dependency Injection (DI)
- Spring Beans and `@Component`
- Constructor Injection
- `@Primary` and `@Qualifier`
- Bean Lifecycle
- Singleton and Prototype Scopes

The task demonstrates how Spring creates, manages, and injects objects automatically.

## 2. Technologies Used

- Java 21
- Spring Boot 4.2.0
- Maven
- IntelliJ IDEA

## 3. Project Structure

```text
NotificationLab/
├── pom.xml
└── src/
    └── main/
        ├── java/
        │   └── com/example/notificationlab/
        │       ├── NotificationLabApplication.java
        │       ├── sender/
        │       │   ├── NotificationSender.java
        │       │   ├── EmailNotificationSender.java
        │       │   └── SmsNotificationSender.java
        │       ├── service/
        │       │   └── NotificationService.java
        │       ├── scope/
        │       │   ├── SingletonBean.java
        │       │   └── PrototypeBean.java
        │       └── runner/
        │           └── NotificationLabRunner.java
        └── resources/
            └── application.properties
```

## 4. Concepts Learned

### 4.1 What is `@Component`?

`@Component` tells Spring to create and manage an object of that class.

Example:

```java
@Component
public class EmailNotificationSender {
}
```

Spring automatically creates and manages the object.

### 4.2 What is a Spring Bean?

A Bean is an object that is created and managed by the Spring container.

For example, when we use `@Component` on a class, Spring registers its object as a Bean.

### 4.3 What is Dependency Injection (DI)?

Dependency Injection means Spring automatically provides the required objects to a class.

Instead of manually creating objects using `new`, Spring injects the required Beans.

Example:

```java
public NotificationService(NotificationSender sender) {
    this.sender = sender;
}
```

Here, Spring provides the required `NotificationSender` object through the constructor.

### 4.4 What is `@Primary`?

`@Primary` tells Spring which Bean should be selected by default when multiple Beans of the same type are available.

Example:

```java
@Primary
@Component
public class EmailNotificationSender implements NotificationSender {
}
```

If multiple `NotificationSender` implementations exist, Spring selects Email by default when no explicit qualifier is provided.

**Remember:** `@Primary` does not decide which notification executes first. It only decides which Bean Spring injects by default.

### 4.5 What is `@Qualifier`?

`@Qualifier` is used to select a specific Bean for dependency injection.

Example:

```java
public NotificationService(
        @Qualifier("emailNotificationSender")
        NotificationSender sender) {
    this.sender = sender;
}
```

Here, Spring specifically injects the Email Bean.

**Remember:** `@Qualifier` selects a Bean, not a method.

### 4.6 Difference Between `@Primary` and `@Qualifier`

| `@Primary`                                 | `@Qualifier`                                             |
|--------------------------------------------|----------------------------------------------------------|
| Selects the default Bean.                  | Selects a specific Bean.                                 |
| Used when multiple matching Beans exist.   | Used to identify the required Bean.                      |
| Works when no explicit qualifier is given. | Takes priority over `@Primary` for that injection point. |

### 4.7 Constructor Injection

Constructor Injection means providing required dependencies through a class constructor.

In this project, constructor injection is used instead of manually creating objects.

Benefits:
- Makes dependencies clear.
- Supports easier testing.
- Helps avoid unnecessary object creation.

### 4.8 Bean Lifecycle

Spring manages the lifecycle of Beans.

Two important lifecycle annotations:

- `@PostConstruct` – Executes after the Bean is initialized.
- `@PreDestroy` – Executes before a managed Bean is destroyed.

Example:

```java
@PostConstruct
public void init() {
    System.out.println("Bean initialized");
}

@PreDestroy
public void destroy() {
    System.out.println("Bean destroyed");
}
```

### 4.9 Singleton Scope

Singleton is the default Spring Bean scope.

Only one Bean instance is created per Spring container.

In this task, the same `SingletonBean` object is accessed twice, and both references point to the same object.

### 4.10 Prototype Scope

Prototype scope creates a new Bean instance every time the Bean is requested from Spring.

In this task, two `PrototypeBean` objects are requested, and their object references are different.

**Important:** Spring does not automatically call `@PreDestroy` on prototype-scoped Beans. Their cleanup is the responsibility of the application.

## 5. Implementation

### Step 1: Create the NotificationSender Interface

Created a common interface with a `sendNotification()` method.

Both Email and SMS classes implement this interface.

### Step 2: Create Email and SMS Implementations

Created two implementations:

- `EmailNotificationSender`
- `SmsNotificationSender`

Both classes use `@Component` so Spring can manage their objects.

### Step 3: Configure `@Primary` and `@Qualifier`

Used `@Primary` to specify the default notification sender.

Used `@Qualifier` to explicitly select a particular implementation.

Also experimented by switching `@Primary` from Email to SMS to understand how Spring selects Beans.

### Step 4: Create NotificationService

Used constructor injection to receive the notification sender objects.

The service sends:
- A registration success message through Email.
- An OTP message through SMS.

### Step 5: Implement Bean Lifecycle

Added `@PostConstruct` and `@PreDestroy` methods to observe Bean initialization and destruction.

### Step 6: Test Singleton and Prototype Scopes

Used `System.identityHashCode()` to compare object identities.

Used `ObjectProvider<PrototypeBean>` to request separate prototype instances.

## 6. How to Run the Project

Open the terminal in the project root directory.

Run:

```bash
mvn clean compile
```

Then start the application:

```bash
mvn spring-boot:run
```

To stop the application, press `Ctrl + C`.

## 7. Expected Output

The application demonstrates:

```text
========== NOTIFICATION LAB ==========

--- PRIMARY SENDER ---
EMAIL SENT: Your registration was successful.

--- QUALIFIER: SMS SENDER ---
SMS SENT: Your OTP is 123456.

========== SINGLETON SCOPE ==========

Singleton Object 1: Same Identity
Singleton Object 2: Same Identity
Same Singleton Object: true

========== PROTOTYPE SCOPE ==========

Prototype Object 1: Different Identity
Prototype Object 2: Different Identity
Same Prototype Object: false

========== LAB COMPLETED ==========
```

*Note: Actual identity hash codes will be different each time the application runs.*

## 8. Verification

| Requirement                  | Status     |
|------------------------------|------------|
| NotificationSender interface | Completed  |
| Email implementation         | Completed  |
| SMS implementation           | Completed  |
| Constructor Injection        | Completed  |
| `@Primary`                   | Completed  |
| `@Qualifier`                 | Completed  |
| Bean Lifecycle               | Completed  |
| Singleton Scope              | Completed  |
| Prototype Scope              | Completed  |
| Application execution        | Successful |

## 9. Learning Outcomes

After completing this task, I understood:

1. How Spring creates and manages Beans using `@Component`.
2. How Dependency Injection works.
3. How constructor injection provides dependencies.
4. How `@Primary` selects a default Bean.
5. How `@Qualifier` selects a specific Bean.
6. How Spring manages Bean initialization and destruction.
7. The difference between Singleton and Prototype scopes.
8. How to verify object identity using `System.identityHashCode()`.

## 10. Conclusion

Successfully completed the Spring Core Notification Lab using Java and Spring Boot.

This task provided practical knowledge of Dependency Injection, Bean management, Bean lifecycle, and different Bean scopes. I also experimented with `@Primary` and `@Qualifier` to understand how Spring selects the required Bean when multiple implementations are available.

**Build Status:** SUCCESS