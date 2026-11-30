import { apiClient } from './client';
import {
  ApiResponse,
  BusRouteDto,
  CreateBusRouteRequest,
  BusAssignmentDto,
  AssignStudentBusRequest,
  BulkAssignBusRequest,
  BulkAssignBusResultDto,
  DaycareEnrollmentDto,
  CreateDaycareEnrollmentRequest,
  DaycareLogDto,
  SaveDaycareLogRequest,
  BatchSaveDaycareLogRequest,
  DaycareDailyBoardDto,
} from '../types';

export const servicesApi = {
  // ==========================================
  // សេវាដឹកជញ្ជូនរថយន្តក្រុង (Bus Transport)
  // ==========================================
  getRoutes: async (activeOnly?: boolean): Promise<BusRouteDto[]> => {
    const response = await apiClient.get<ApiResponse<BusRouteDto[]>>('/transport/bus/routes', {
      params: { activeOnly },
    });
    return response.data.data;
  },

  getRouteById: async (id: number): Promise<BusRouteDto> => {
    const response = await apiClient.get<ApiResponse<BusRouteDto>>(`/transport/bus/routes/${id}`);
    return response.data.data;
  },

  createRoute: async (req: CreateBusRouteRequest): Promise<BusRouteDto> => {
    const response = await apiClient.post<ApiResponse<BusRouteDto>>('/transport/bus/routes', req);
    return response.data.data;
  },

  updateRoute: async (id: number, req: CreateBusRouteRequest): Promise<BusRouteDto> => {
    const response = await apiClient.put<ApiResponse<BusRouteDto>>(`/transport/bus/routes/${id}`, req);
    return response.data.data;
  },

  deleteRoute: async (id: number): Promise<void> => {
    await apiClient.delete<ApiResponse<void>>(`/transport/bus/routes/${id}`);
  },

  getAssignments: async (routeId?: number): Promise<BusAssignmentDto[]> => {
    const response = await apiClient.get<ApiResponse<BusAssignmentDto[]>>('/transport/bus/assignments', {
      params: { routeId },
    });
    return response.data.data;
  },

  assignStudent: async (req: AssignStudentBusRequest): Promise<BusAssignmentDto> => {
    const response = await apiClient.post<ApiResponse<BusAssignmentDto>>('/transport/bus/assignments', req);
    return response.data.data;
  },

  bulkAssignStudents: async (req: BulkAssignBusRequest): Promise<BulkAssignBusResultDto> => {
    const response = await apiClient.post<ApiResponse<BulkAssignBusResultDto>>('/transport/bus/assignments/bulk', req);
    return response.data.data;
  },

  endAssignment: async (id: number, endDate?: string): Promise<BusAssignmentDto> => {
    const response = await apiClient.put<ApiResponse<BusAssignmentDto>>(`/transport/bus/assignments/${id}/end`, null, {
      params: { endDate },
    });
    return response.data.data;
  },

  cancelAssignment: async (id: number): Promise<void> => {
    await apiClient.delete<ApiResponse<void>>(`/transport/bus/assignments/${id}`);
  },

  // ==========================================
  // សេវាថែទាំកុមារ Day Care (Day Care Services)
  // ==========================================
  getDaycareEnrollments: async (activeOnly?: boolean): Promise<DaycareEnrollmentDto[]> => {
    const response = await apiClient.get<ApiResponse<DaycareEnrollmentDto[]>>('/daycare/enrollments', {
      params: { activeOnly },
    });
    return response.data.data;
  },

  enrollDaycareStudent: async (req: CreateDaycareEnrollmentRequest): Promise<DaycareEnrollmentDto> => {
    const response = await apiClient.post<ApiResponse<DaycareEnrollmentDto>>('/daycare/enrollments', req);
    return response.data.data;
  },

  endDaycareEnrollment: async (id: number, endDate?: string): Promise<DaycareEnrollmentDto> => {
    const response = await apiClient.put<ApiResponse<DaycareEnrollmentDto>>(`/daycare/enrollments/${id}/end`, null, {
      params: { endDate },
    });
    return response.data.data;
  },

  cancelDaycareEnrollment: async (id: number): Promise<void> => {
    await apiClient.delete<ApiResponse<void>>(`/daycare/enrollments/${id}`);
  },

  getDaycareDailyBoard: async (date?: string): Promise<DaycareDailyBoardDto> => {
    const response = await apiClient.get<ApiResponse<DaycareDailyBoardDto>>('/daycare/daily-board', {
      params: { date },
    });
    return response.data.data;
  },

  saveDaycareLog: async (req: SaveDaycareLogRequest): Promise<DaycareLogDto> => {
    const response = await apiClient.post<ApiResponse<DaycareLogDto>>('/daycare/logs', req);
    return response.data.data;
  },

  batchSaveDaycareLogs: async (req: BatchSaveDaycareLogRequest): Promise<DaycareLogDto[]> => {
    const response = await apiClient.post<ApiResponse<DaycareLogDto[]>>('/daycare/logs/batch', req);
    return response.data.data;
  },

  getStudentDaycareHistory: async (studentId: number): Promise<DaycareLogDto[]> => {
    const response = await apiClient.get<ApiResponse<DaycareLogDto[]>>(`/daycare/logs/student/${studentId}`);
    return response.data.data;
  },
};
