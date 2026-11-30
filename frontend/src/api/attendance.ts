import { apiClient } from './client';
import {
  ApiResponse,
  DailyAttendanceDto,
  SaveAttendanceRequest,
  MonthlySummaryDto,
  AbsentStudentDto,
} from '../types';

export const attendanceApi = {
  getDailyAttendance: async (classId: number, date?: string): Promise<DailyAttendanceDto> => {
    const response = await apiClient.get<ApiResponse<DailyAttendanceDto>>('/attendance/daily', {
      params: { classId, date },
    });
    return response.data.data;
  },

  saveAttendance: async (data: SaveAttendanceRequest): Promise<DailyAttendanceDto> => {
    const response = await apiClient.post<ApiResponse<DailyAttendanceDto>>('/attendance/daily', data);
    return response.data.data;
  },

  getMonthlySummary: async (classId: number, year: number, month: number): Promise<MonthlySummaryDto> => {
    const response = await apiClient.get<ApiResponse<MonthlySummaryDto>>('/attendance/monthly', {
      params: { classId, year, month },
    });
    return response.data.data;
  },

  getAbsentList: async (startDate?: string, endDate?: string, classId?: number): Promise<AbsentStudentDto[]> => {
    const response = await apiClient.get<ApiResponse<AbsentStudentDto[]>>('/attendance/absent', {
      params: { startDate, endDate, classId },
    });
    return response.data.data;
  },

  exportMonthlyToExcel: async (classId: number, year: number, month: number): Promise<Blob> => {
    const response = await apiClient.get('/attendance/export/monthly', {
      params: { classId, year, month },
      responseType: 'blob',
    });
    return response.data;
  },

  getTodayAttendancePercentage: async (): Promise<number> => {
    const response = await apiClient.get<ApiResponse<number>>('/attendance/today-percentage');
    return response.data.data;
  },
};
