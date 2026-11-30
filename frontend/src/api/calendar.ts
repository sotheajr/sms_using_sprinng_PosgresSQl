import { apiClient } from './client';
import {
  ApiResponse,
  SchoolEventDto,
  CreateSchoolEventRequest,
  UpdateSchoolEventRequest,
} from '../types';

export const calendarApi = {
  getEvents: async (startDate?: string, endDate?: string): Promise<SchoolEventDto[]> => {
    const res = await apiClient.get<ApiResponse<SchoolEventDto[]>>('/calendar/events', {
      params: { startDate, endDate },
    });
    return res.data.data;
  },

  getAllEvents: async (branchId?: number): Promise<SchoolEventDto[]> => {
    const res = await apiClient.get<ApiResponse<SchoolEventDto[]>>('/calendar/events/all', {
      params: { branchId },
    });
    return res.data.data;
  },

  getEventById: async (id: number): Promise<SchoolEventDto> => {
    const res = await apiClient.get<ApiResponse<SchoolEventDto>>(`/calendar/events/${id}`);
    return res.data.data;
  },

  createEvent: async (req: CreateSchoolEventRequest): Promise<SchoolEventDto> => {
    const res = await apiClient.post<ApiResponse<SchoolEventDto>>('/calendar/events', req);
    return res.data.data;
  },

  updateEvent: async (id: number, req: UpdateSchoolEventRequest): Promise<SchoolEventDto> => {
    const res = await apiClient.put<ApiResponse<SchoolEventDto>>(`/calendar/events/${id}`, req);
    return res.data.data;
  },

  deleteEvent: async (id: number): Promise<void> => {
    await apiClient.delete<ApiResponse<void>>(`/calendar/events/${id}`);
  },
};
