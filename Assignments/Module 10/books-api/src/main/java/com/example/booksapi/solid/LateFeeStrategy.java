package com.example.booksapi.solid;

public interface LateFeeStrategy {

    double calculateFee(int overdueDays);
}
