import { apiClient } from './client';
import {
  ApiResponse,
  BookDto,
  CreateBookRequest,
  LibraryMemberDto,
  CreateLibraryMemberRequest,
  BorrowDto,
  BorrowBookRequest,
  ReturnBookRequest,
} from '../types';

export const libraryApi = {
  // Books
  getAllBooks: async (params?: { category?: string; branchId?: number; keyword?: string }): Promise<BookDto[]> => {
    const res = await apiClient.get<ApiResponse<BookDto[]>>('/library/books', {
      params,
    });
    return res.data.data;
  },

  getBookById: async (id: number): Promise<BookDto> => {
    const res = await apiClient.get<ApiResponse<BookDto>>(`/library/books/${id}`);
    return res.data.data;
  },

  createBook: async (req: CreateBookRequest): Promise<BookDto> => {
    const res = await apiClient.post<ApiResponse<BookDto>>('/library/books', req);
    return res.data.data;
  },

  // Members
  getAllMembers: async (params?: { memberType?: string; status?: string; branchId?: number }): Promise<LibraryMemberDto[]> => {
    const res = await apiClient.get<ApiResponse<LibraryMemberDto[]>>('/library/members', {
      params,
    });
    return res.data.data;
  },

  getMemberById: async (id: number): Promise<LibraryMemberDto> => {
    const res = await apiClient.get<ApiResponse<LibraryMemberDto>>(`/library/members/${id}`);
    return res.data.data;
  },

  createMember: async (req: CreateLibraryMemberRequest): Promise<LibraryMemberDto> => {
    const res = await apiClient.post<ApiResponse<LibraryMemberDto>>('/library/members', req);
    return res.data.data;
  },

  // Borrows
  getAllBorrows: async (params?: {
    memberId?: number;
    bookId?: number;
    status?: string;
    branchId?: number;
  }): Promise<BorrowDto[]> => {
    const res = await apiClient.get<ApiResponse<BorrowDto[]>>('/library/borrows', {
      params,
    });
    return res.data.data;
  },

  getOverdueBorrows: async (branchId?: number): Promise<BorrowDto[]> => {
    const res = await apiClient.get<ApiResponse<BorrowDto[]>>('/library/borrows/overdue', {
      params: { branchId },
    });
    return res.data.data;
  },

  borrowBook: async (req: BorrowBookRequest): Promise<BorrowDto> => {
    const res = await apiClient.post<ApiResponse<BorrowDto>>('/library/borrows', req);
    return res.data.data;
  },

  returnBook: async (id: number, req?: ReturnBookRequest): Promise<BorrowDto> => {
    const res = await apiClient.put<ApiResponse<BorrowDto>>(`/library/borrows/${id}/return`, req || {});
    return res.data.data;
  },
};
