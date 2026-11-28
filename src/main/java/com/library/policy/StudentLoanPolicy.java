package com.library.policy;

public class StudentLoanPolicy implements LoanPolicy {
    @Override
    public int getMaxBorrowLimit() {
        return 3;
    }

    @Override
    public double getDailyFineRate() {
        return 5.0;
    }
}