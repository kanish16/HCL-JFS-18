package com.example.booksapi.solid;

public class StandardLateFeeStrategy implements LateFeeStrategy {

    private static final double DAILY_FEE = 5.0;

    @Override
    public double calculateFee(int overdueDays) {
        return Math.max(0, overdueDays) * DAILY_FEE;
    }
}
