package com.library;

import com.library.exception.InvalidOperationException;
import com.library.model.Book;
import com.library.model.DVD;
import com.library.model.Faculty;
import com.library.model.Magazine;
import com.library.model.Student;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModelValidationTest {

    @Test
    void materialLoanDurationsShouldMatchMaterialTypes() {
        // Arrange
        Book book = new Book("B1", "Kodlama", "Kerem Menteşe");
        Magazine magazine = new Magazine("M1", "Bilim ve Teknik", 650);
        DVD dvd = new DVD("D1", "Interstaller", 169);

        // Act & Assert
        assertEquals(14, book.getLoanDurationDays());
        assertEquals(7, magazine.getLoanDurationDays());
        assertEquals(3, dvd.getLoanDurationDays());
    }

    @Test
    void creatingBookWithBlankTitleShouldThrowInvalidOperationException() {
        assertThrows(InvalidOperationException.class,
                () -> new Book("B1", "   ", "Kerem Menteşe"));
    }

    @Test
    void creatingDvdWithNonPositiveDurationShouldThrowInvalidOperationException() {
        assertThrows(InvalidOperationException.class,
                () -> new DVD("D1", "Matrix", 0));
    }

    @Test
    void creatingMagazineWithNegativeIssueShouldThrowInvalidOperationException() {
        assertThrows(InvalidOperationException.class,
                () -> new Magazine("M1", "IGN", -5));
    }

    @Test
    void creatingStudentWithBlankNumberShouldThrowInvalidOperationException() {
        assertThrows(InvalidOperationException.class,
                () -> new Student("S1", "Emre", ""));
    }

    @Test
    void creatingFacultyWithNullDepartmentShouldThrowInvalidOperationException() {
        assertThrows(InvalidOperationException.class,
                () -> new Faculty("F1", "Dr. Ahmet", null));
    }

    @Test
    void materialsWithSameIdShouldBeEqual() {
        Book book1 = new Book("B1", "Kodlama", "Kerem Menteşe");
        Book book2 = new Book("B1", "Kodlama (2nd Ed)", "Kerem Menteşe");

        assertEquals(book1, book2);
        assertEquals(book1.hashCode(), book2.hashCode());
    }
}