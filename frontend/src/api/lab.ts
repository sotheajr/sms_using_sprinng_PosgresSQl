import { apiClient } from './client';
import {
  ApiResponse,
  ComputerDto,
  CreateComputerRequest,
  LabBookingDto,
  CreateLabBookingRequest,
  LabUsageLogDto,
  CreateLabUsageLogRequest,
  LabIssueDto,
  CreateLabIssueRequest,
  ResolveLabIssueRequest,
} from '../types';

export const labApi = {
  // Computers
  getAllComputers: async (params?: { roomId?: number; status?: string; branchId?: number }): Promise<ComputerDto[]> => {
    const res = await apiClient.get<ApiResponse<ComputerDto[]>>('/lab/computers', {
      params,
    });
    return res.data.data;
  },

  getComputerById: async (id: number): Promise<ComputerDto> => {
    const res = await apiClient.get<ApiResponse<ComputerDto>>(`/lab/computers/${id}`);
    return res.data.data;
  },

  createComputer: async (req: CreateComputerRequest): Promise<ComputerDto> => {
    const res = await apiClient.post<ApiResponse<ComputerDto>>('/lab/computers', req);
    return res.data.data;
  },

  updateComputerStatus: async (id: number, status: string): Promise<ComputerDto> => {
    const res = await apiClient.put<ApiResponse<ComputerDto>>(`/lab/computers/${id}/status`, null, {
      params: { status },
    });
    return res.data.data;
  },

  // Bookings
  getBookings: async (params?: {
    roomId?: number;
    classId?: number;
    teacherId?: number;
    status?: string;
    branchId?: number;
  }): Promise<LabBookingDto[]> => {
    const res = await apiClient.get<ApiResponse<LabBookingDto[]>>('/lab/bookings', {
      params,
    });
    return res.data.data;
  },

  getBookingsByDate: async (date: string, roomId?: number): Promise<LabBookingDto[]> => {
    const res = await apiClient.get<ApiResponse<LabBookingDto[]>>('/lab/bookings/by-date', {
      params: { date, roomId },
    });
    return res.data.data;
  },

  createBooking: async (req: CreateLabBookingRequest): Promise<LabBookingDto> => {
    const res = await apiClient.post<ApiResponse<LabBookingDto>>('/lab/bookings', req);
    return res.data.data;
  },

  cancelBooking: async (id: number): Promise<LabBookingDto> => {
    const res = await apiClient.put<ApiResponse<LabBookingDto>>(`/lab/bookings/${id}/cancel`);
    return res.data.data;
  },

  // Usage Logs
  getUsageLogs: async (params?: {
    roomId?: number;
    computerId?: number;
    bookingId?: number;
    branchId?: number;
  }): Promise<LabUsageLogDto[]> => {
    const res = await apiClient.get<ApiResponse<LabUsageLogDto[]>>('/lab/usage-logs', {
      params,
    });
    return res.data.data;
  },

  createUsageLog: async (req: CreateLabUsageLogRequest): Promise<LabUsageLogDto> => {
    const res = await apiClient.post<ApiResponse<LabUsageLogDto>>('/lab/usage-logs', req);
    return res.data.data;
  },

  // Issues
  getIssues: async (params?: {
    computerId?: number;
    status?: string;
    branchId?: number;
  }): Promise<LabIssueDto[]> => {
    const res = await apiClient.get<ApiResponse<LabIssueDto[]>>('/lab/issues', {
      params,
    });
    return res.data.data;
  },

  reportIssue: async (req: CreateLabIssueRequest): Promise<LabIssueDto> => {
    const res = await apiClient.post<ApiResponse<LabIssueDto>>('/lab/issues', req);
    return res.data.data;
  },

  resolveIssue: async (id: number, req: ResolveLabIssueRequest): Promise<LabIssueDto> => {
    const res = await apiClient.put<ApiResponse<LabIssueDto>>(`/lab/issues/${id}/resolve`, req);
    return res.data.data;
  },
};
