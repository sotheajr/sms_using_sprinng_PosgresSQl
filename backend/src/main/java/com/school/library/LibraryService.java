package com.school.library;

import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.library.dto.*;
import com.school.staff.Staff;
import com.school.staff.StaffRepository;
import com.school.student.Student;
import com.school.student.StudentRepository;
import com.school.user.SysUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LibraryService {

    private final BookRepository bookRepository;
    private final LibraryMemberRepository memberRepository;
    private final BorrowRepository borrowRepository;
    private final StudentRepository studentRepository;
    private final StaffRepository staffRepository;

    public LibraryService(BookRepository bookRepository,
                          LibraryMemberRepository memberRepository,
                          BorrowRepository borrowRepository,
                          StudentRepository studentRepository,
                          StaffRepository staffRepository) {
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.borrowRepository = borrowRepository;
        this.studentRepository = studentRepository;
        this.staffRepository = staffRepository;
    }

    // -------------------------------------------------------------------------
    // 1. Books
    // -------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<BookDto> getAllBooks(Long branchId) {
        Long bId = branchId != null ? branchId : 1L;
        return bookRepository.findAllByBranchIdAndIsDeletedOrderByTitleAsc(bId, 0)
                .stream()
                .map(this::mapBookToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BookDto> searchBooks(Long branchId, String category, String keyword) {
        Long bId = branchId != null ? branchId : 1L;
        String cat = (category != null && !category.trim().isEmpty() && !"ALL".equalsIgnoreCase(category)) ? category.trim() : null;
        String kw = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;

        return bookRepository.searchBooks(bId, cat, kw)
                .stream()
                .map(this::mapBookToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BookDto getBookById(Long id) {
        Book book = bookRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញសៀវភៅនេះឡើយ"));
        return mapBookToDto(book);
    }

    @Transactional
    public BookDto createBook(CreateBookRequest req, Long branchId, SysUser user) {
        Long bId = branchId != null ? branchId : 1L;
        String username = user != null ? user.getUsername() : "SYSTEM";

        if (req.getIsbn() != null && !req.getIsbn().trim().isEmpty()) {
            if (bookRepository.findByIsbnAndBranchIdAndIsDeleted(req.getIsbn().trim(), bId, 0).isPresent()) {
                throw new BadRequestException("លេខកូដ ISBN '" + req.getIsbn() + "' មានរួចហើយក្នុងប្រព័ន្ធ!");
            }
        }

        Book book = new Book();
        book.setIsbn(req.getIsbn() != null ? req.getIsbn().trim() : null);
        book.setTitle(req.getTitle().trim());
        book.setAuthor(req.getAuthor().trim());
        book.setCategory(req.getCategory().trim().toUpperCase());
        book.setPublisher(req.getPublisher());
        book.setPublishYear(req.getPublishYear());
        book.setTotalCopies(req.getTotalCopies());
        book.setAvailableCopies(req.getTotalCopies());
        book.setShelfLocation(req.getShelfLocation());
        book.setPrice(req.getPrice());
        book.setIsActive(1);
        book.setBranchId(bId);
        book.setCreatedBy(username);
        book.setUpdatedBy(username);

        book = bookRepository.save(book);
        return mapBookToDto(book);
    }

    // -------------------------------------------------------------------------
    // 2. Library Members
    // -------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<LibraryMemberDto> getAllMembers(Long branchId) {
        Long bId = branchId != null ? branchId : 1L;
        return memberRepository.findAllByBranchIdAndIsDeletedOrderByMemberNoAsc(bId, 0)
                .stream()
                .map(this::mapMemberToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public LibraryMemberDto getMemberById(Long id) {
        LibraryMember member = memberRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញសមាជិកបណ្ណាល័យនេះឡើយ"));
        return mapMemberToDto(member);
    }

    @Transactional
    public LibraryMemberDto createMember(CreateLibraryMemberRequest req, Long branchId, SysUser user) {
        Long bId = branchId != null ? branchId : 1L;
        String username = user != null ? user.getUsername() : "SYSTEM";

        Student student = null;
        Staff staff = null;

        if ("STUDENT".equalsIgnoreCase(req.getMemberType())) {
            if (req.getStudentId() == null) {
                throw new BadRequestException("សូមជ្រើសរើសសិស្សដើម្បីបង្កើតកាតសមាជិកបណ្ណាល័យ");
            }
            if (memberRepository.findByStudentIdAndIsDeleted(req.getStudentId(), 0).isPresent()) {
                throw new BadRequestException("សិស្សនេះមានកាតសមាជិកបណ្ណាល័យរួចហើយ!");
            }
            student = studentRepository.findByIdAndIsDeleted(req.getStudentId(), 0)
                    .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញសិស្សនេះឡើយ"));
        } else if ("STAFF".equalsIgnoreCase(req.getMemberType())) {
            if (req.getStaffId() == null) {
                throw new BadRequestException("សូមជ្រើសរើសបុគ្គលិកដើម្បីបង្កើតកាតសមាជិកបណ្ណាល័យ");
            }
            if (memberRepository.findByStaffIdAndIsDeleted(req.getStaffId(), 0).isPresent()) {
                throw new BadRequestException("បុគ្គលិកនេះមានកាតសមាជិកបណ្ណាល័យរួចហើយ!");
            }
            staff = staffRepository.findByIdAndIsDeleted(req.getStaffId(), 0)
                    .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញបុគ្គលិកនេះឡើយ"));
        } else {
            throw new BadRequestException("ប្រភេទសមាជិកមិនត្រឹមត្រូវ (ត្រូវតែជា STUDENT ឬ STAFF)");
        }

        Long seq = memberRepository.getNextMemberNoSeq();
        int year = LocalDate.now().getYear();
        String memberNo = String.format("LIB-%d-%04d", year, seq);

        LibraryMember member = new LibraryMember();
        member.setMemberNo(memberNo);
        member.setMemberType(req.getMemberType().toUpperCase());
        member.setStudent(student);
        member.setStaff(staff);
        member.setStatus("ACTIVE");
        member.setJoinedDate(LocalDate.now());
        member.setExpiryDate(req.getExpiryDate() != null ? req.getExpiryDate() : LocalDate.now().plusYears(1));
        member.setMaxBorrowLimit(req.getMaxBorrowLimit() != null ? req.getMaxBorrowLimit() : 3);
        member.setBranchId(bId);
        member.setCreatedBy(username);
        member.setUpdatedBy(username);

        member = memberRepository.save(member);
        return mapMemberToDto(member);
    }

    // -------------------------------------------------------------------------
    // 3. Borrowing & Returning Books
    // -------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<BorrowDto> getAllBorrows(Long branchId) {
        Long bId = branchId != null ? branchId : 1L;
        return borrowRepository.findAllByBranchIdAndIsDeletedOrderByBorrowedAtDesc(bId, 0)
                .stream()
                .map(this::mapBorrowToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BorrowDto> getOverdueBorrows(Long branchId) {
        Long bId = branchId != null ? branchId : 1L;
        return borrowRepository.findOverdueBorrows(bId, LocalDateTime.now())
                .stream()
                .map(this::mapBorrowToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public BorrowDto borrowBook(BorrowBookRequest req, Long branchId, SysUser user) {
        Long bId = branchId != null ? branchId : 1L;
        String username = user != null ? user.getUsername() : "SYSTEM";

        Book book = bookRepository.findByIdAndIsDeleted(req.getBookId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញសៀវភៅដែលត្រូវខ្ចីឡើយ"));

        // RULE: No borrowing when available_copies = 0
        if (book.getAvailableCopies() == null || book.getAvailableCopies() <= 0) {
            throw new BadRequestException("សៀវភៅ '" + book.getTitle() + "' មិនមានច្បាប់ទំនេរក្នុងបណ្ណាល័យសម្រាប់ខ្ចីឡើយ (អស់ពីស្តុក)!");
        }

        LibraryMember member = memberRepository.findByIdAndIsDeleted(req.getMemberId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញសមាជិកបណ្ណាល័យដែលត្រូវខ្ចីឡើយ"));

        if (!"ACTIVE".equalsIgnoreCase(member.getStatus())) {
            throw new BadRequestException("កាតសមាជិកបណ្ណាល័យនេះមិនស្ថិតក្នុងស្ថានភាពសកម្ម (ACTIVE) ឡើយ!");
        }

        // RULE: Borrow limit per member
        long currentBorrows = borrowRepository.countByMemberIdAndStatusAndIsDeleted(member.getId(), "BORROWED", 0);
        if (currentBorrows >= member.getMaxBorrowLimit()) {
            throw new BadRequestException("សមាជិកនេះបានខ្ចីសៀវភៅដល់កម្រិតកំណត់ (" + member.getMaxBorrowLimit() + " ក្បាល) រួចហើយ មិនអាចខ្ចីបន្ថែមបានទេ!");
        }

        // Decrement available copies
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        int durationDays = (req.getDurationDays() != null && req.getDurationDays() > 0) ? req.getDurationDays() : 14;
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dueAt = now.plusDays(durationDays);

        Borrow borrow = new Borrow();
        borrow.setBook(book);
        borrow.setMember(member);
        borrow.setBorrowedAt(now);
        borrow.setDueAt(dueAt);
        borrow.setFineAmount(BigDecimal.ZERO);
        borrow.setStatus("BORROWED");
        borrow.setNote(req.getNote());
        borrow.setBranchId(bId);
        borrow.setCreatedBy(username);
        borrow.setUpdatedBy(username);

        borrow = borrowRepository.save(borrow);
        return mapBorrowToDto(borrow);
    }

    @Transactional
    public BorrowDto returnBook(Long borrowId, ReturnBookRequest req, SysUser user) {
        Borrow borrow = borrowRepository.findByIdAndIsDeleted(borrowId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញកំណត់ត្រាខ្ចីសៀវភៅនេះឡើយ"));

        if (!"BORROWED".equalsIgnoreCase(borrow.getStatus())) {
            throw new BadRequestException("សៀវភៅនេះត្រូវបានសង ឬបញ្ចប់ការខ្ចីរួចហើយ!");
        }

        String username = user != null ? user.getUsername() : "SYSTEM";
        LocalDateTime now = LocalDateTime.now();

        // Increment available copies
        Book book = borrow.getBook();
        if (book != null) {
            book.setAvailableCopies(Math.min(book.getTotalCopies(), (book.getAvailableCopies() != null ? book.getAvailableCopies() : 0) + 1));
            bookRepository.save(book);
        }

        borrow.setReturnedAt(now);
        borrow.setStatus("RETURNED");

        // Calculate fine if overdue ($0.50 per day)
        if (req != null && req.getFineAmount() != null) {
            borrow.setFineAmount(req.getFineAmount());
        } else if (now.isAfter(borrow.getDueAt())) {
            long days = Duration.between(borrow.getDueAt(), now).toDays();
            if (days == 0) days = 1;
            borrow.setFineAmount(BigDecimal.valueOf(days * 0.50));
        }

        if (req != null && req.getNote() != null) {
            borrow.setNote(req.getNote());
        }

        borrow.setUpdatedBy(username);
        borrow = borrowRepository.save(borrow);

        return mapBorrowToDto(borrow);
    }

    // -------------------------------------------------------------------------
    // Mappers
    // -------------------------------------------------------------------------

    private BookDto mapBookToDto(Book book) {
        BookDto dto = new BookDto();
        dto.setId(book.getId());
        dto.setIsbn(book.getIsbn());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setCategory(book.getCategory());
        dto.setPublisher(book.getPublisher());
        dto.setPublishYear(book.getPublishYear());
        dto.setTotalCopies(book.getTotalCopies());
        dto.setAvailableCopies(book.getAvailableCopies());
        dto.setShelfLocation(book.getShelfLocation());
        dto.setPrice(book.getPrice());
        dto.setIsActive(book.getIsActive());
        dto.setBranchId(book.getBranchId());
        dto.setCreatedAt(book.getCreatedAt());
        return dto;
    }

    private LibraryMemberDto mapMemberToDto(LibraryMember member) {
        LibraryMemberDto dto = new LibraryMemberDto();
        dto.setId(member.getId());
        dto.setMemberNo(member.getMemberNo());
        dto.setMemberType(member.getMemberType());
        if (member.getStudent() != null) {
            dto.setStudentId(member.getStudent().getId());
            dto.setStudentNameKm(member.getStudent().getNameKm());
            dto.setStudentCode(member.getStudent().getCode());
        }
        if (member.getStaff() != null) {
            dto.setStaffId(member.getStaff().getId());
            dto.setStaffNameKm(member.getStaff().getNameKm());
            dto.setStaffCode(member.getStaff().getCode());
        }
        dto.setStatus(member.getStatus());
        dto.setJoinedDate(member.getJoinedDate());
        dto.setExpiryDate(member.getExpiryDate());
        dto.setMaxBorrowLimit(member.getMaxBorrowLimit());

        long activeBorrows = borrowRepository.countByMemberIdAndStatusAndIsDeleted(member.getId(), "BORROWED", 0);
        dto.setCurrentBorrowedCount(activeBorrows);

        dto.setBranchId(member.getBranchId());
        dto.setCreatedAt(member.getCreatedAt());
        return dto;
    }

    private BorrowDto mapBorrowToDto(Borrow borrow) {
        BorrowDto dto = new BorrowDto();
        dto.setId(borrow.getId());
        if (borrow.getBook() != null) {
            dto.setBookId(borrow.getBook().getId());
            dto.setBookTitle(borrow.getBook().getTitle());
            dto.setBookIsbn(borrow.getBook().getIsbn());
        }
        if (borrow.getMember() != null) {
            dto.setMemberId(borrow.getMember().getId());
            dto.setMemberNo(borrow.getMember().getMemberNo());
            if (borrow.getMember().getStudent() != null) {
                dto.setBorrowerName(borrow.getMember().getStudent().getNameKm());
                dto.setBorrowerType("សិស្ស (" + borrow.getMember().getStudent().getCode() + ")");
            } else if (borrow.getMember().getStaff() != null) {
                dto.setBorrowerName(borrow.getMember().getStaff().getNameKm());
                dto.setBorrowerType("បុគ្គលិក (" + borrow.getMember().getStaff().getCode() + ")");
            }
        }
        dto.setBorrowedAt(borrow.getBorrowedAt());
        dto.setDueAt(borrow.getDueAt());
        dto.setReturnedAt(borrow.getReturnedAt());
        dto.setFineAmount(borrow.getFineAmount());
        dto.setStatus(borrow.getStatus());
        dto.setNote(borrow.getNote());

        LocalDateTime now = LocalDateTime.now();
        if ("BORROWED".equalsIgnoreCase(borrow.getStatus()) && now.isAfter(borrow.getDueAt())) {
            dto.setOverdue(true);
            dto.setDaysOverdue(Math.max(1, Duration.between(borrow.getDueAt(), now).toDays()));
        } else {
            dto.setOverdue(false);
            dto.setDaysOverdue(0);
        }

        dto.setBranchId(borrow.getBranchId());
        dto.setCreatedAt(borrow.getCreatedAt());
        return dto;
    }
}
