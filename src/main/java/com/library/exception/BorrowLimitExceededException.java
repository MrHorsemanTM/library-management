package com.library.exception;

public class BorrowLimitExceededException extends LibraryException {
    public BorrowLimitExceededException(String memberId, int limit) {
        super("Uye odunc alma limitine ulasti. Uye ID: " + memberId + ", Limit: " + limit);
    }
}