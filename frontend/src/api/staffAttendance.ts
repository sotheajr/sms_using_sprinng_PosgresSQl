import { apiClient } from './client';
import { ApiResponse } from '../types';

export type StaffAttendanceStatus = 'PRESENT' | 'LATE' | 'ABSENT' | 'LEAVE' | 'MISSION';
export type StaffLeaveType = 'SICK' | 'ANNUAL' | 'PERSONAL' | 'OTHER';
export type StaffLeaveStatus = 'PENDING' | 'APPROVED' | 'REJECTED';

export interface StaffDailyBoardItem {
  staffId: number;
  staffCode: string;
  staffNameKm: string;
  staffNameEn?: string;
  position?: string;
  department?: string;
  gender?: string;
  phone?: string;
  attendanceId?: number;
  status: StaffAttendanceStatus;
  checkIn?: string;
  checkOut?: string;
  note?: string;
  hasApprovedLeave: boolean;
  leaveReason?: string;
  isHoliday: boolean;
  holidayTitle?: string;
  isOlderThanThreeDays: boolean;
}

export interface StaffAttendanceRecordItem {
  staffId: number;
  status: StaffAttendanceStatus;
  checkIn?: string;
  checkOut?: string;
  note?: string;
}

export interface SaveDailyAttendanceRequest {
  branchId: number;
  attendanceDate: string; // YYYY-MM-DD
  records: StaffAttendanceRecordItem[];
}

export interface StaffAttendanceDto {
  id: number;
  staffId: number;
  staffCode: string;
  staffName: string;
  attendanceDate: string;
  status: StaffAttendanceStatus;
  checkIn?: string;
  checkOut?: string;
  note?: string;
  recordedBy?: string;
}

export interface CreateStaffLeaveRequest {
  staffId: number;
  leaveType: StaffLeaveType;
  startDate: string; // YYYY-MM-DD
  endDate: string; // YYYY-MM-DD
  reason: string;
}

export interface StaffLeaveDto {
  id: number;
  staffId: number;
  staffCode: string;
  staffNameKm: string;
  staffNameEn?: string;
  position?: string;
  department?: string;
  leaveType: StaffLeaveType;
  startDate: string;
  endDate: string;
  reason: string;
  status: StaffLeaveStatus;
  approvedBy?: string;
  branchId?: number;
  createdAt: string;
}

export interface StaffAttendanceMonthlySummaryDto {
  staffId: number;
  staffCode: string;
  staffNameKm: string;
  staffNameEn?: string;
  position?: string;
  department?: string;
  totalPresent: number;
  totalLate: number;
  totalAbsent: number;
  totalLeave: number;
  totalMission: number;
  totalRecordedDays: number;
  attendanceRatePercentage: number;
  dailyStatus: Record<string, StaffAttendanceStatus>;
}

export const staffAttendanceApi = {
  getDailyBoard: async (branchId?: number, date?: string): Promise<StaffDailyBoardItem[]> => {
    const res = await apiClient.get<ApiResponse<StaffDailyBoardItem[]>>('/staff-attendance/daily-board', {
      params: { branchId, date },
    });
    return res.data.data;
  },

  saveDailyAttendance: async (payload: SaveDailyAttendanceRequest): Promise<StaffAttendanceDto[]> => {
    const res = await apiClient.post<ApiResponse<StaffAttendanceDto[]>>('/staff-attendance/daily-board', payload);
    return res.data.data;
  },

  getLeaveRequests: async (branchId?: number, status?: string): Promise<StaffLeaveDto[]> => {
    const res = await apiClient.get<ApiResponse<StaffLeaveDto[]>>('/staff-attendance/leaves', {
      params: { branchId, status },
    });
    return res.data.data;
  },

  createLeaveRequest: async (payload: CreateStaffLeaveRequest): Promise<StaffLeaveDto> => {
    const res = await apiClient.post<ApiResponse<StaffLeaveDto>>('/staff-attendance/leaves', payload);
    return res.data.data;
  },

  approveLeave: async (id: number): Promise<StaffLeaveDto> => {
    const res = await apiClient.post<ApiResponse<StaffLeaveDto>>(`/staff-attendance/leaves/${id}/approve`);
    return res.data.data;
  },

  rejectLeave: async (id: number): Promise<StaffLeaveDto> => {
    const res = await apiClient.post<ApiResponse<StaffLeaveDto>>(`/staff-attendance/leaves/${id}/reject`);
    return res.data.data;
  },

  getMonthlySummary: async (branchId?: number, year?: number, month?: number): Promise<StaffAttendanceMonthlySummaryDto[]> => {
    const res = await apiClient.get<ApiResponse<StaffAttendanceMonthlySummaryDto[]>>('/staff-attendance/monthly-summary', {
      params: { branchId, year, month },
    });
    return res.data.data;
  },

  exportMonthlySummaryToExcel: async (branchId?: number, year?: number, month?: number): Promise<Blob> => {
    const res = await apiClient.get('/staff-attendance/monthly-summary/export/excel', {
      params: { branchId, year, month },
      responseType: 'blob',
    });
    return res.data;
  },
};
