package com.library.service;

import com.library.exception.BorrowLimitExceededException;
import com.library.exception.InvalidOperationException;
import com.library.exception.MaterialNotAvailableException;
import com.library.exception.MaterialNotFoundException;
import com.library.exception.MemberNotFoundException;
import com.library.model.Loan;
import com.library.model.Material;
import com.library.model.Member;
import com.library.observer.LibraryEventType;
import com.library.observer.LibraryObserver;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Library {
    private final Map<String, Material> materials = new HashMap<>();
    private final Map<String, Member> members = new HashMap<>();
    private final Map<String, Loan> loans = new HashMap<>();
    private final List<LibraryObserver> observers = new ArrayList<>();
    private int loanSequence = 1;

    public void addObserver(LibraryObserver observer) {
        if (observer == null) {
            throw new InvalidOperationException("Observer bos olamaz.");
        }
        observers.add(observer);
    }

    public void removeObserver(LibraryObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers(LibraryEventType eventType, String message) {
        for (LibraryObserver observer : observers) {
            observer.onLibraryEvent(eventType, message);
        }
    }

    public void addMaterial(Material material) {
        if (material == null) {
            throw new InvalidOperationException("Eklenecek materyal bos olamaz.");
        }
        if (materials.containsKey(material.getId())) {
            throw new InvalidOperationException("Bu ID ile kayitli materyal zaten var: " + material.getId());
        }
        materials.put(material.getId(), material);
    }

    public void registerMember(Member member) {
        if (member == null) {
            throw new InvalidOperationException("Kaydedilecek uye bos olamaz.");
        }
        if (members.containsKey(member.getId())) {
            throw new InvalidOperationException("Bu ID ile kayitli uye zaten var: " + member.getId());
        }
        members.put(member.getId(), member);
    }

    public Material getMaterial(String materialId) {
        Material material = materials.get(materialId);
        if (material == null) {
            throw new MaterialNotFoundException(materialId);
        }
        return material;
    }

    public Member getMember(String memberId) {
        Member member = members.get(memberId);
        if (member == null) {
            throw new MemberNotFoundException(memberId);
        }
        return member;
    }

    public Loan borrowMaterial(String memberId, String materialId, LocalDate borrowDate) {
        if (borrowDate == null) {
            throw new InvalidOperationException("Odunc alma tarihi bos olamaz.");
        }

        Member member = getMember(memberId);
        Material material = getMaterial(materialId);

        if (!material.isAvailable()) {
            throw new MaterialNotAvailableException(materialId);
        }

        long activeLoanCount = getActiveLoansForMember(memberId).size();
        if (activeLoanCount >= member.getMaxBorrowLimit()) {
            throw new BorrowLimitExceededException(memberId, member.getMaxBorrowLimit());
        }

        material.markAsBorrowed();
        String loanId = "LOAN-" + loanSequence++;
        Loan loan = new Loan(loanId, material, member, borrowDate);
        loans.put(loanId, loan);

        notifyObservers(
                LibraryEventType.MATERIAL_BORROWED,
                member.getName() + " (" + memberId + ") materyali odunc aldi: " + material.getTitle()
        );

        return loan;
    }

    public double returnMaterial(String loanId, LocalDate returnDate) {
        Loan loan = loans.get(loanId);
        if (loan == null) {
            throw new InvalidOperationException("Odunc kaydi bulunamadi. ID: " + loanId);
        }

        loan.markAsReturned(returnDate);
        double fine = loan.calculateFine(returnDate);
        if (fine > 0) {
            loan.getMember().addFine(fine);
        }

        notifyObservers(
                LibraryEventType.MATERIAL_RETURNED,
                loan.getMaterial().getTitle() + " iade edildi. Gecikme cezasi: " + fine
        );

        return fine;
    }

    public double calculateFine(String loanId, LocalDate currentDate) {
        Loan loan = loans.get(loanId);
        if (loan == null) {
            throw new InvalidOperationException("Odunc kaydi bulunamadi. ID: " + loanId);
        }
        return loan.calculateFine(currentDate);
    }

    public void payFine(String memberId, double amount) {
        Member member = getMember(memberId);
        member.payFine(amount);

        notifyObservers(
                LibraryEventType.FINE_PAID,
                member.getName() + " (" + memberId + ") ceza odedi: " + amount
        );
    }

    public List<Loan> getActiveLoansForMember(String memberId) {
        getMember(memberId);
        return loans.values().stream()
                .filter(loan -> loan.getMember().getId().equals(memberId) && !loan.isReturned())
                .toList();
    }
}