package com.assignment4;

import java.util.List;

public class OrderDiscountCalculator {

    /**
     * Calculates the final payable amount after applying a tiered discount.
     * Rules:
     *  - Subtotal >= 5000.00 -> 15% discount
     *  - Subtotal >= 2000.00 -> 10% discount
     *  - Below 2000.00       -> 0% discount
     */
    public double calculateFinalAmount(List<Double> itemPrices) {
        double subtotal = 0.0;
        for (double price : itemPrices) {
            subtotal += price;
        }

        int discountPercent = 0;
        if (subtotal >= 5000.0) {
            discountPercent = 15;
        } else if (subtotal >= 2000.0) {
            discountPercent = 10;
        }

        // FIXED DEFECT:
        // Buggy code was: double discount = subtotal * (discountPercent / 100);
        // Because discountPercent and 100 are both int, 15 / 100 evaluated to 0.
        // Dividing by 100.0 forces floating-point division.
        double discount = subtotal * (discountPercent / 100.0);
        return subtotal - discount;
    }

    /**
     * Normalizes a customer reference code.
     * Intentionally lacks a null guard to demonstrate stack trace inspection when given null.
     */
    public String parseCustomerCode(String rawCode) {
        return rawCode.trim().toUpperCase();
    }

    public static void main(String[] args) {
        OrderDiscountCalculator calculator = new OrderDiscountCalculator();

        List<Double> cart = List.of(3200.0, 2000.0); // Subtotal = 5200.0 -> 15% off = 4420.0
        System.out.println("Final Payable Amount: " + calculator.calculateFinalAmount(cart));

        // Uncomment the line below to reproduce the Task 5 stack trace:
        // System.out.println(calculator.parseCustomerCode(null));
    }
}