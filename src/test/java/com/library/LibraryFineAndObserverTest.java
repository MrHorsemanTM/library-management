package com.library;

import com.library.exception.InvalidOperationException;
import com.library.exception.MemberNotFoundException;
import com.library.model.Book;
import com.library.model.DVD;
import com.library.model.Faculty;
import com.library.model.Loan;
import com.library.model.Student;
import com.library.observer.AuditLogObserver;
import com.library.service.Library;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LibraryFineAndObserverTest {

    private Library library;
    private Student student;
    private Faculty faculty;
    private Book book;
    private DVD dvd;
    private AuditLogObserver auditLogObserver;

    @BeforeEach
    void setUp() {
        library = new Library();
        student = new Student("S1", "Ali Yilmaz", "210309001");
        faculty = new Faculty("F1", "Prof. Dr. Ayse Demir", "Bilgisayar Muhendisligi");
        book = new Book("B1", "Effective Java", "Joshua Bloch");
        dvd = new DVD("D1", "Interstellar", 169);
        auditLogObserver = new AuditLogObserver();

        library.addObserver(auditLogObserver);
        library.registerMember(student);
        library.registerMember(faculty);
        library.addMaterial(book);
        library.addMaterial(dvd);
    }

    @Test
    void studentOverdueFineShouldBeCalculatedUsingStudentPolicy() {
        // DVD suresi: 3 gun. 1 Kasim -> son teslim 4 Kasim.
        // 8 Kasim'da iade -> 4 gun gecikme * 5.0 TL = 20.0 TL
        Loan loan = library.borrowMaterial("S1", "D1", LocalDate.of(2026, 11, 1));

        double calculatedFine = library.calculateFine(loan.getId(), LocalDate.of(2026, 11, 8));
        double returnedFine = library.returnMaterial(loan.getId(), LocalDate.of(2026, 11, 8));

        assertEquals(20.0, calculatedFine);
        assertEquals(20.0, returnedFine);
        assertEquals(20.0, student.getUnpaidFine());
    }

    @Test
    void facultyOverdueFineShouldBeCalculatedUsingFacultyPolicy() {
        // DVD suresi: 3 gun. 1 Kasim -> son teslim 4 Kasim.
        // 8 Kasim'da iade -> 4 gun gecikme * 2.0 TL = 8.0 TL
        Loan loan = library.borrowMaterial("F1", "D1", LocalDate.of(2026, 11, 1));

        double fine = library.returnMaterial(loan.getId(), LocalDate.of(2026, 11, 8));

        assertEquals(8.0, fine);
        assertEquals(8.0, faculty.getUnpaidFine());
    }

    @Test
    void calculateFineForNonExistentLoanShouldThrowInvalidOperationException() {
        assertThrows(InvalidOperationException.class,
                () -> library.calculateFine("LOAN-999", LocalDate.of(2026, 11, 10)));
    }

    @Test
    void payFineShouldReduceMemberUnpaidFine() {
        Loan loan = library.borrowMaterial("S1", "D1", LocalDate.of(2026, 11, 1));
        library.returnMaterial(loan.getId(), LocalDate.of(2026, 11, 8)); // 20.0 TL ceza

        library.payFine("S1", 12.0);
        assertEquals(8.0, student.getUnpaidFine());

        library.payFine("S1", 8.0);
        assertEquals(0.0, student.getUnpaidFine());
    }

    @Test
    void payingNonPositiveFineShouldThrowInvalidOperationException() {
        assertThrows(InvalidOperationException.class, () -> library.payFine("S1", 0.0));
        assertThrows(InvalidOperationException.class, () -> library.payFine("S1", -5.0));
    }

    @Test
    void payingMoreThanUnpaidFineShouldThrowInvalidOperationException() {
        Loan loan = library.borrowMaterial("S1", "D1", LocalDate.of(2026, 11, 1));
        library.returnMaterial(loan.getId(), LocalDate.of(2026, 11, 8)); // 20.0 TL ceza

        assertThrows(InvalidOperationException.class, () -> library.payFine("S1", 25.0));
    }

    @Test
    void payingFineForNonExistentMemberShouldThrowMemberNotFoundException() {
        assertThrows(MemberNotFoundException.class, () -> library.payFine("YOK-1", 10.0));
    }

    @Test
    void observerShouldReceiveNotificationsForBorrowReturnAndFinePayment() {
        Loan loan = library.borrowMaterial("S1", "D1", LocalDate.of(2026, 11, 1));
        library.returnMaterial(loan.getId(), LocalDate.of(2026, 11, 6)); // 2 gun gecikme -> 10.0 TL
        library.payFine("S1", 10.0);

        assertEquals(3, auditLogObserver.getLogs().size());
        assertTrue(auditLogObserver.getLogs().get(0).contains("[MATERIAL_BORROWED]"));
        assertTrue(auditLogObserver.getLogs().get(1).contains("[MATERIAL_RETURNED]"));
        assertTrue(auditLogObserver.getLogs().get(2).contains("[FINE_PAID]"));
    }

    @Test
    void removedObserverShouldNotReceiveFurtherNotifications() {
        library.removeObserver(auditLogObserver);
        library.borrowMaterial("S1", "B1", LocalDate.of(2026, 11, 1));

        assertTrue(auditLogObserver.getLogs().isEmpty());
    }

    @Test
    void addingNullObserverShouldThrowInvalidOperationException() {
        assertThrows(InvalidOperationException.class, () -> library.addObserver(null));
    }
}