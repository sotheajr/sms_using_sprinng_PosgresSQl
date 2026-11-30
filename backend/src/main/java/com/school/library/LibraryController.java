package com.school.library;

import com.school.common.dto.ApiResponse;
import com.school.library.dto.*;
import com.school.user.SysUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/library")
@Tag(name = "គ្រប់គ្រងបណ្ណាល័យ (Library Management)", description = "APIs សម្រាប់គ្រប់គ្រងសៀវភៅ សមាជិកបណ្ណាល័យ និងការខ្ចី-សងសៀវភៅ")
public class LibraryController {

    private final LibraryService libraryService;

    public LibraryController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    // -------------------------------------------------------------------------
    // Books
    // -------------------------------------------------------------------------

    @GetMapping("/books")
    @Operation(summary = "ស្វែងរក និងទាញយកបញ្ជីសៀវភៅ")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'LIBRARIAN', 'TEACHER', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<List<BookDto>>> getBooks(
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword
    ) {
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីសៀវភៅជោគជ័យ", libraryService.searchBooks(branchId, category, keyword)));
    }

    @GetMapping("/books/{id}")
    @Operation(summary = "ទាញយកព័ត៌មានលម្អិតសៀវភៅ")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'LIBRARIAN', 'TEACHER', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<BookDto>> getBookById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព័ត៌មានសៀវភៅជោគជ័យ", libraryService.getBookById(id)));
    }

    @PostMapping("/books")
    @Operation(summary = "បន្ថែមសៀវភៅថ្មីចូលបណ្ណាល័យ")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'LIBRARIAN')")
    public ResponseEntity<ApiResponse<BookDto>> createBook(
            @Valid @RequestBody CreateBookRequest req,
            @RequestParam(required = false) Long branchId,
            @AuthenticationPrincipal SysUser user
    ) {
        return ResponseEntity.ok(ApiResponse.ok("បន្ថែមសៀវភៅថ្មីជោគជ័យ", libraryService.createBook(req, branchId, user)));
    }

    // -------------------------------------------------------------------------
    // Members
    // -------------------------------------------------------------------------

    @GetMapping("/members")
    @Operation(summary = "ទាញយកបញ្ជីសមាជិកបណ្ណាល័យ")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'LIBRARIAN', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<List<LibraryMemberDto>>> getMembers(
            @RequestParam(required = false) Long branchId
    ) {
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីសមាជិកបណ្ណាល័យជោគជ័យ", libraryService.getAllMembers(branchId)));
    }

    @GetMapping("/members/{id}")
    @Operation(summary = "ទាញយកព័ត៌មានសមាជិកបណ្ណាល័យ")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'LIBRARIAN', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<LibraryMemberDto>> getMemberById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព័ត៌មានសមាជិកជោគជ័យ", libraryService.getMemberById(id)));
    }

    @PostMapping("/members")
    @Operation(summary = "ចុះឈ្មោះសមាជិកបណ្ណាល័យថ្មី")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'LIBRARIAN')")
    public ResponseEntity<ApiResponse<LibraryMemberDto>> createMember(
            @Valid @RequestBody CreateLibraryMemberRequest req,
            @RequestParam(required = false) Long branchId,
            @AuthenticationPrincipal SysUser user
    ) {
        return ResponseEntity.ok(ApiResponse.ok("ចុះឈ្មោះសមាជិកបណ្ណាល័យជោគជ័យ", libraryService.createMember(req, branchId, user)));
    }

    // -------------------------------------------------------------------------
    // Borrow & Return
    // -------------------------------------------------------------------------

    @GetMapping("/borrows")
    @Operation(summary = "ទាញយកប្រវត្តិខ្ចី-សងសៀវភៅទាំងអស់")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'LIBRARIAN', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<List<BorrowDto>>> getAllBorrows(
            @RequestParam(required = false) Long branchId
    ) {
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកប្រវត្តិកំណត់ត្រាខ្ចីសៀវភៅជោគជ័យ", libraryService.getAllBorrows(branchId)));
    }

    @GetMapping("/borrows/overdue")
    @Operation(summary = "ទាញយកបញ្ជីសៀវភៅហួសកាលកំណត់សង (Overdue List)")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'LIBRARIAN', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<List<BorrowDto>>> getOverdueBorrows(
            @RequestParam(required = false) Long branchId
    ) {
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីហួសកាលកំណត់ជោគជ័យ", libraryService.getOverdueBorrows(branchId)));
    }

    @PostMapping("/borrows")
    @Operation(summary = "ខ្ចីសៀវភៅបណ្ណាល័យ (កាត់ស្តុកច្បាប់ទំនេរ & ត្រួតពិនិត្យដែនកំណត់ខ្ចី)")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'LIBRARIAN')")
    public ResponseEntity<ApiResponse<BorrowDto>> borrowBook(
            @Valid @RequestBody BorrowBookRequest req,
            @RequestParam(required = false) Long branchId,
            @AuthenticationPrincipal SysUser user
    ) {
        return ResponseEntity.ok(ApiResponse.ok("ខ្ចីសៀវភៅបានជោគជ័យ", libraryService.borrowBook(req, branchId, user)));
    }

    @PutMapping("/borrows/{id}/return")
    @Operation(summary = "សងសៀវភៅបណ្ណាល័យ (បញ្ចូលស្តុកទំនេរវិញ & គណនាប្រាក់ពិន័យ)")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'LIBRARIAN')")
    public ResponseEntity<ApiResponse<BorrowDto>> returnBook(
            @PathVariable Long id,
            @RequestBody(required = false) ReturnBookRequest req,
            @AuthenticationPrincipal SysUser user
    ) {
        return ResponseEntity.ok(ApiResponse.ok("សងសៀវភៅបានជោគជ័យ", libraryService.returnBook(id, req, user)));
    }
}
