package com.library.policy;

public interface LoanPolicy {
    int getMaxBorrowLimit();
    double getDailyFineRate();

    default double calculateFine(long overdueDays) {
        if (overdueDays <= 0) {
            return 0.0;
        }
        return overdueDays * getDailyFineRate();
    }
}