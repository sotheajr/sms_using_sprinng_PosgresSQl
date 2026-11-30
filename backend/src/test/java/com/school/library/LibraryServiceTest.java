package com.school.library;

import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.library.dto.BorrowBookRequest;
import com.school.library.dto.BorrowDto;
import com.school.library.dto.ReturnBookRequest;
import com.school.staff.StaffRepository;
import com.school.student.Student;
import com.school.student.StudentRepository;
import com.school.user.SysUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LibraryServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private LibraryMemberRepository memberRepository;

    @Mock
    private BorrowRepository borrowRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private StaffRepository staffRepository;

    @InjectMocks
    private LibraryService libraryService;

    private Book book;
    private LibraryMember member;
    private SysUser user;

    @BeforeEach
    void setUp() {
        book = new Book();
        book.setTitle("ប្រវត្តិសាស្ត្រខ្មែរ");
        book.setAuthor("ត្រាំង ង៉ា");
        book.setCategory("HISTORY");
        book.setTotalCopies(5);
        book.setAvailableCopies(5);

        member = new LibraryMember();
        member.setMemberNo("LIB-2026-0001");
        member.setMemberType("STUDENT");
        member.setStatus("ACTIVE");
        member.setMaxBorrowLimit(3);
        member.setJoinedDate(LocalDate.now());

        user = new SysUser();
        user.setUsername("developer");
    }

    @Test
    void testBorrowBookSuccess_DecrementsAvailableCopies() {
        when(bookRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(book));
        when(memberRepository.findByIdAndIsDeleted(2L, 0)).thenReturn(Optional.of(member));
        when(borrowRepository.countByMemberIdAndStatusAndIsDeleted(member.getId(), "BORROWED", 0)).thenReturn(1L);
        when(borrowRepository.save(any(Borrow.class))).thenAnswer(inv -> inv.getArgument(0));

        BorrowBookRequest req = new BorrowBookRequest();
        req.setBookId(1L);
        req.setMemberId(2L);
        req.setDurationDays(14);

        BorrowDto result = libraryService.borrowBook(req, 1L, user);

        assertNotNull(result);
        assertEquals(4, book.getAvailableCopies()); // 5 -> 4
        verify(bookRepository, times(1)).save(book);
        verify(borrowRepository, times(1)).save(any(Borrow.class));
    }

    @Test
    void testBorrowBookFails_WhenAvailableCopiesZero() {
        book.setAvailableCopies(0);
        when(bookRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(book));

        BorrowBookRequest req = new BorrowBookRequest();
        req.setBookId(1L);
        req.setMemberId(2L);

        BadRequestException ex = assertThrows(BadRequestException.class, () -> libraryService.borrowBook(req, 1L, user));
        assertTrue(ex.getMessage().contains("មិនមានច្បាប់ទំនេរក្នុងបណ្ណាល័យសម្រាប់ខ្ចីឡើយ"));
        verify(borrowRepository, never()).save(any(Borrow.class));
    }

    @Test
    void testBorrowBookFails_WhenLimitExceeded() {
        when(bookRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(book));
        when(memberRepository.findByIdAndIsDeleted(2L, 0)).thenReturn(Optional.of(member));
        when(borrowRepository.countByMemberIdAndStatusAndIsDeleted(member.getId(), "BORROWED", 0)).thenReturn(3L); // max is 3

        BorrowBookRequest req = new BorrowBookRequest();
        req.setBookId(1L);
        req.setMemberId(2L);

        BadRequestException ex = assertThrows(BadRequestException.class, () -> libraryService.borrowBook(req, 1L, user));
        assertTrue(ex.getMessage().contains("បានខ្ចីសៀវភៅដល់កម្រិតកំណត់"));
        verify(borrowRepository, never()).save(any(Borrow.class));
    }

    @Test
    void testReturnBookSuccess_IncrementsAvailableCopies() {
        book.setAvailableCopies(2);
        book.setTotalCopies(5);

        Borrow borrow = new Borrow();
        borrow.setBook(book);
        borrow.setMember(member);
        borrow.setStatus("BORROWED");
        borrow.setBorrowedAt(LocalDateTime.now().minusDays(5));
        borrow.setDueAt(LocalDateTime.now().plusDays(9));

        when(borrowRepository.findByIdAndIsDeleted(100L, 0)).thenReturn(Optional.of(borrow));
        when(borrowRepository.save(any(Borrow.class))).thenAnswer(inv -> inv.getArgument(0));

        BorrowDto result = libraryService.returnBook(100L, new ReturnBookRequest(), user);

        assertNotNull(result);
        assertEquals("RETURNED", borrow.getStatus());
        assertEquals(3, book.getAvailableCopies()); // 2 -> 3
        verify(bookRepository, times(1)).save(book);
    }
}
