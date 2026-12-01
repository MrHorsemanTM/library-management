package com.library;

import com.library.exception.BorrowLimitExceededException;
import com.library.exception.InvalidOperationException;
import com.library.exception.MaterialNotAvailableException;
import com.library.exception.MaterialNotFoundException;
import com.library.exception.MemberNotFoundException;
import com.library.model.Book;
import com.library.model.DVD;
import com.library.model.Faculty;
import com.library.model.Loan;
import com.library.model.Magazine;
import com.library.model.Student;
import com.library.service.Library;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LibraryBorrowReturnTest {

    private Library library;
    private Student student;
    private Faculty faculty;
    private Book book;
    private DVD dvd;

    @BeforeEach
    void setUp() {
        library = new Library();
        student = new Student("S1", "Ali Yilmaz", "210309001");
        faculty = new Faculty("F1", "Prof. Dr. Ayse Demir", "Bilgisayar Muhendisligi");
        book = new Book("B1", "Effective Java", "Joshua Bloch");
        dvd = new DVD("D1", "Lord of the Rings: The Two Towers", 235);

        library.registerMember(student);
        library.registerMember(faculty);
        library.addMaterial(book);
        library.addMaterial(dvd);
    }

    @Test
    void addingDuplicateMaterialShouldThrowInvalidOperationException() {
        Book duplicate = new Book("B1", "Baska Kitap", "Baska Yazar");
        assertThrows(InvalidOperationException.class, () -> library.addMaterial(duplicate));
    }

    @Test
    void registeringDuplicateMemberShouldThrowInvalidOperationException() {
        Student duplicate = new Student("S1", "Mehmet", "210309999");
        assertThrows(InvalidOperationException.class, () -> library.registerMember(duplicate));
    }

    @Test
    void getNonExistentMaterialShouldThrowMaterialNotFoundException() {
        assertThrows(MaterialNotFoundException.class, () -> library.getMaterial("YOK-99"));
    }

    @Test
    void getNonExistentMemberShouldThrowMemberNotFoundException() {
        assertThrows(MemberNotFoundException.class, () -> library.getMember("YOK-99"));
    }

    @Test
    void borrowMaterialShouldSucceedAndSetCorrectDueDate() {
        // Arrange
        LocalDate borrowDate = LocalDate.of(2026, 11, 1);

        // Act
        Loan loan = library.borrowMaterial("S1", "B1", borrowDate);

        // Assert
        assertNotNull(loan);
        assertFalse(book.isAvailable());
        assertEquals(LocalDate.of(2026, 11, 15), loan.getDueDate()); // Kitap: 14 gun
        assertEquals(1, library.getActiveLoansForMember("S1").size());
    }

    @Test
    void borrowingAlreadyBorrowedMaterialShouldThrowMaterialNotAvailableException() {
        LocalDate borrowDate = LocalDate.of(2026, 11, 1);
        library.borrowMaterial("S1", "B1", borrowDate);

        assertThrows(MaterialNotAvailableException.class,
                () -> library.borrowMaterial("F1", "B1", borrowDate));
    }

    @Test
    void studentExceedingBorrowLimitShouldThrowBorrowLimitExceededException() {
        // Ogrenci limiti: 3
        LocalDate date = LocalDate.of(2026, 11, 1);
        library.addMaterial(new Magazine("M1", "Dergi 1", 10));
        library.addMaterial(new Book("B2", "Design Patterns", "GoF"));

        library.borrowMaterial("S1", "B1", date);
        library.borrowMaterial("S1", "D1", date);
        library.borrowMaterial("S1", "M1", date);

        assertThrows(BorrowLimitExceededException.class,
                () -> library.borrowMaterial("S1", "B2", date));
    }

    @Test
    void returnMaterialOnTimeShouldProduceZeroFineAndMakeMaterialAvailable() {
        LocalDate borrowDate = LocalDate.of(2026, 11, 1);
        LocalDate returnDate = LocalDate.of(2026, 11, 10); // Son teslim: 15 Kasim
        Loan loan = library.borrowMaterial("S1", "B1", borrowDate);

        double fine = library.returnMaterial(loan.getId(), returnDate);

        assertEquals(0.0, fine);
        assertTrue(book.isAvailable());
        assertTrue(loan.isReturned());
        assertEquals(0, library.getActiveLoansForMember("S1").size());
    }

    @Test
    void returningAlreadyReturnedLoanShouldThrowInvalidOperationException() {
        LocalDate borrowDate = LocalDate.of(2026, 11, 1);
        Loan loan = library.borrowMaterial("S1", "B1", borrowDate);
        library.returnMaterial(loan.getId(), LocalDate.of(2026, 11, 5));

        assertThrows(InvalidOperationException.class,
                () -> library.returnMaterial(loan.getId(), LocalDate.of(2026, 11, 6)));
    }

    @Test
    void returningBeforeBorrowDateShouldThrowInvalidOperationException() {
        LocalDate borrowDate = LocalDate.of(2026, 11, 10);
        Loan loan = library.borrowMaterial("S1", "B1", borrowDate);

        assertThrows(InvalidOperationException.class,
                () -> library.returnMaterial(loan.getId(), LocalDate.of(2026, 11, 9)));
    }
}