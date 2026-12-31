package com.assignment4;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class OrderDiscountCalculatorTest {

    private final OrderDiscountCalculator calculator = new OrderDiscountCalculator();

    @Test
    void appliesFifteenPercentDiscountForOrdersAtOrAbove5000() {
        double finalAmount = calculator.calculateFinalAmount(List.of(3200.0, 2000.0));
        assertEquals(4420.0, finalAmount, 0.001);
    }

    @Test
    void appliesTenPercentDiscountForMidTierOrders() {
        double finalAmount = calculator.calculateFinalAmount(List.of(1500.0, 1000.0));
        assertEquals(2250.0, finalAmount, 0.001);
    }

    @Test
    void appliesZeroDiscountBelow2000() {
        double finalAmount = calculator.calculateFinalAmount(List.of(800.0, 700.0));
        assertEquals(1500.0, finalAmount, 0.001);
    }

    @Test
    void throwsNullPointerExceptionWhenCustomerCodeIsNull() {
        assertThrows(NullPointerException.class, () -> calculator.parseCustomerCode(null));
    }
}