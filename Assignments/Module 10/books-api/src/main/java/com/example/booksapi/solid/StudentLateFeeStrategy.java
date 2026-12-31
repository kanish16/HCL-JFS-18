package com.example.booksapi.solid;

public class StudentLateFeeStrategy implements LateFeeStrategy {

    private static final double DAILY_FEE = 2.0;

    @Override
    public double calculateFee(int overdueDays) {
        return Math.max(0, overdueDays) * DAILY_FEE;
    }
}
