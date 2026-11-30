import { apiClient } from './client';
import {
  ApiResponse,
  DashboardSummaryResponse,
  ExecutiveDashboardDto,
  TeacherDashboardDto,
  CashierDashboardDto,
} from '../types';

export const dashboardApi = {
  getSummary: async (branchId?: number, academicYearId?: number): Promise<DashboardSummaryResponse> => {
    const res = await apiClient.get<ApiResponse<DashboardSummaryResponse>>('/dashboard/summary', {
      params: { branchId, academicYearId },
    });
    return res.data.data;
  },

  getExecutive: async (branchId?: number, academicYearId?: number): Promise<ExecutiveDashboardDto> => {
    const res = await apiClient.get<ApiResponse<ExecutiveDashboardDto>>('/dashboard/executive', {
      params: { branchId, academicYearId },
    });
    return res.data.data;
  },

  getTeacher: async (branchId?: number, academicYearId?: number): Promise<TeacherDashboardDto> => {
    const res = await apiClient.get<ApiResponse<TeacherDashboardDto>>('/dashboard/teacher', {
      params: { branchId, academicYearId },
    });
    return res.data.data;
  },

  getCashier: async (branchId?: number): Promise<CashierDashboardDto> => {
    const res = await apiClient.get<ApiResponse<CashierDashboardDto>>('/dashboard/cashier', {
      params: { branchId },
    });
    return res.data.data;
  },
};
