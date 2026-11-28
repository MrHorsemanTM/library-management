package com.library.policy;

public class FacultyLoanPolicy implements LoanPolicy {
    @Override
    public int getMaxBorrowLimit() {
        return 10;
    }

    @Override
    public double getDailyFineRate() {
        return 2.0;
    }
}