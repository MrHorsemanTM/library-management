package com.library.model;

import com.library.exception.InvalidOperationException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class Loan {
    private final String id;
    private final Material material;
    private final Member member;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public Loan(String id, Material material, Member member, LocalDate borrowDate) {
        if (id == null || id.isBlank()) {
            throw new InvalidOperationException("Odunc kayit ID bos olamaz.");
        }
        if (material == null) {
            throw new InvalidOperationException("Materyal bos olamaz.");
        }
        if (member == null) {
            throw new InvalidOperationException("Uye bos olamaz.");
        }
        if (borrowDate == null) {
            throw new InvalidOperationException("Odunc alma tarihi bos olamaz.");
        }
        this.id = id;
        this.material = material;
        this.member = member;
        this.borrowDate = borrowDate;
        this.dueDate = borrowDate.plusDays(material.getLoanDurationDays());
        this.returnDate = null;
    }

    public String getId() {
        return id;
    }

    public Material getMaterial() {
        return material;
    }

    public Member getMember() {
        return member;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    public long calculateOverdueDays(LocalDate referenceDate) {
        if (referenceDate == null) {
            throw new InvalidOperationException("Tarih bos olamaz.");
        }
        if (referenceDate.isBefore(borrowDate)) {
            throw new InvalidOperationException("Referans tarih, odunc alma tarihinden once olamaz.");
        }
        LocalDate effectiveDate = isReturned() ? returnDate : referenceDate;
        long overdueDays = ChronoUnit.DAYS.between(dueDate, effectiveDate);
        return Math.max(0, overdueDays);
    }

    public double calculateFine(LocalDate referenceDate) {
        long overdueDays = calculateOverdueDays(referenceDate);
        return member.calculateFine(overdueDays);
    }

    public void markAsReturned(LocalDate returnDate) {
        if (isReturned()) {
            throw new InvalidOperationException("Bu odunc kaydi zaten iade edilmis. ID: " + id);
        }
        if (returnDate == null) {
            throw new InvalidOperationException("Iade tarihi bos olamaz.");
        }
        if (returnDate.isBefore(borrowDate)) {
            throw new InvalidOperationException("Iade tarihi, odunc alma tarihinden once olamaz.");
        }
        this.returnDate = returnDate;
        this.material.markAsReturned();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Loan loan)) return false;
        return Objects.equals(id, loan.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}