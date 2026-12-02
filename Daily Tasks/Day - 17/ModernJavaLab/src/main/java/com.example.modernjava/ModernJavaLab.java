
package com.example.modernjava;
import java.util.List;
import java.util.Scanner;

// ==========================================
// 1. SEALED INTERFACE
// ==========================================

sealed interface Shape permits Circle, Rectangle, Triangle {

    double area();
}

// ==========================================
// 2. RECORDS
// ==========================================

record Circle(double radius) implements Shape {

    public Circle {
        if (radius <= 0) {
            throw new IllegalArgumentException(
                    "Circle radius must be positive."
            );
        }
    }

    @Override
    public double area() {
        return Math.PI * radius * radius;
    }
}

record Rectangle(double length, double width) implements Shape {

    public Rectangle {
        if (length <= 0 || width <= 0) {
            throw new IllegalArgumentException(
                    "Rectangle dimensions must be positive."
            );
        }
    }

    @Override
    public double area() {
        return length * width;
    }
}

record Triangle(double base, double height) implements Shape {

    public Triangle {
        if (base <= 0 || height <= 0) {
            throw new IllegalArgumentException(
                    "Triangle dimensions must be positive."
            );
        }
    }

    @Override
    public double area() {
        return 0.5 * base * height;
    }
}


// ==========================================
// 3. MAIN CLASS
// ==========================================

public class ModernJavaLab {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("==================================");
        System.out.println("       MODERN JAVA LAB");
        System.out.println("==================================");

        // ==========================================
        // 4. CLEAN USER INPUT: strip() and isBlank()
        // ==========================================

        System.out.println("\n1. USER INPUT CLEANING");

        System.out.print("Enter customer name: ");
        String customerName = scanner.nextLine().strip();

        while (customerName.isBlank()) {
            System.out.println("Name cannot be empty or blank.");
            System.out.print("Enter customer name again: ");
            customerName = scanner.nextLine().strip();
        }

        System.out.print("Enter customer email: ");
        String email = scanner.nextLine().strip();

        while (email.isBlank()) {
            System.out.println("Email cannot be empty or blank.");
            System.out.print("Enter customer email again: ");
            email = scanner.nextLine().strip();
        }

        System.out.println("Cleaned customer name: " + customerName);
        System.out.println("Cleaned email: " + email);


        // ==========================================
        // 5. RECORDS AND SEALED INTERFACE
        // ==========================================

        System.out.println("\n2. SHAPE AREA CALCULATION");

        List<Shape> shapes = List.of(
                new Circle(5),
                new Rectangle(10, 4),
                new Triangle(8, 6)
        );

        for (Shape shape : shapes) {

            double area = switch (shape) {

                case Circle circle ->
                        Math.PI * circle.radius() * circle.radius();

                case Rectangle rectangle ->
                        rectangle.length() * rectangle.width();

                case Triangle triangle ->
                        0.5 * triangle.base() * triangle.height();

            };

            System.out.printf(
                    "%s area = %.2f%n",
                    shape.getClass().getSimpleName(),
                    area
            );
        }


        // ==========================================
        // 6. TEXT BLOCK: INVOICE EMAIL TEMPLATE
        // ==========================================

        System.out.println("\n3. INVOICE EMAIL TEMPLATE");

        String invoiceNumber = "INV-2026-001";
        double invoiceAmount = 2500.00;

        String invoiceEmail = """
                Dear %s,

                Thank you for your purchase!

                Your invoice details are:

                Invoice Number : %s
                Customer Email : %s
                Invoice Amount : Rs. %.2f

                Please make the payment at your earliest convenience.

                Regards,
                Billing Department
                """.formatted(
                customerName,
                invoiceNumber,
                email,
                invoiceAmount
        );

        System.out.println(invoiceEmail);


        // ==========================================
        // 7. LIST.OF() IMMUTABILITY
        // ==========================================

        System.out.println("\n4. LIST.OF() IMMUTABILITY");

        List<String> invoiceStatuses = List.of(
                "PENDING",
                "PAID",
                "CANCELLED"
        );

        System.out.println("Original statuses: " + invoiceStatuses);

        try {

            invoiceStatuses.add("PROCESSING");

        } catch (UnsupportedOperationException e) {

            System.out.println(
                    "Exception caught: " + e
            );

            System.out.println(
                    "List.of() creates an unmodifiable list."
            );
        }


        // ==========================================
        // 8. FINAL OUTPUT
        // ==========================================

        System.out.println("\n==================================");
        System.out.println("       LAB COMPLETED");
        System.out.println("==================================");

        scanner.close();
    }
}
