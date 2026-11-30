import { apiClient } from './client';
import {
  ApiResponse,
  TimeSlotDto,
  CreateTimeSlotRequest,
  UpdateTimeSlotRequest,
  TimetableEntryDto,
  CreateTimetableEntryRequest,
  UpdateTimetableEntryRequest,
  TimetableGridDto,
} from '../types';

export const timetableApi = {
  // =====================
  // ម៉ោងសិក្សា (Time Slots)
  // =====================
  getTimeSlots: async (shift?: string): Promise<TimeSlotDto[]> => {
    const response = await apiClient.get<ApiResponse<TimeSlotDto[]>>('/time-slots', {
      params: { shift },
    });
    return response.data.data;
  },

  getTimeSlotById: async (id: number): Promise<TimeSlotDto> => {
    const response = await apiClient.get<ApiResponse<TimeSlotDto>>(`/time-slots/${id}`);
    return response.data.data;
  },

  createTimeSlot: async (data: CreateTimeSlotRequest): Promise<TimeSlotDto> => {
    const response = await apiClient.post<ApiResponse<TimeSlotDto>>('/time-slots', data);
    return response.data.data;
  },

  updateTimeSlot: async (id: number, data: UpdateTimeSlotRequest): Promise<TimeSlotDto> => {
    const response = await apiClient.put<ApiResponse<TimeSlotDto>>(`/time-slots/${id}`, data);
    return response.data.data;
  },

  deleteTimeSlot: async (id: number): Promise<void> => {
    await apiClient.delete<ApiResponse<void>>(`/time-slots/${id}`);
  },

  // =====================
  // កាលវិភាគបង្រៀន & រៀន (Timetable)
  // =====================
  getClassTimetable: async (classId: number): Promise<TimetableGridDto> => {
    const response = await apiClient.get<ApiResponse<TimetableGridDto>>(`/timetable/class/${classId}`);
    return response.data.data;
  },

  getTeacherTimetable: async (teacherId: number, academicYearId?: number): Promise<TimetableGridDto> => {
    const response = await apiClient.get<ApiResponse<TimetableGridDto>>(`/timetable/teacher/${teacherId}`, {
      params: { academicYearId },
    });
    return response.data.data;
  },

  getRoomTimetable: async (roomId: number, academicYearId?: number): Promise<TimetableGridDto> => {
    const response = await apiClient.get<ApiResponse<TimetableGridDto>>(`/timetable/room/${roomId}`, {
      params: { academicYearId },
    });
    return response.data.data;
  },

  createEntry: async (data: CreateTimetableEntryRequest): Promise<TimetableEntryDto> => {
    const response = await apiClient.post<ApiResponse<TimetableEntryDto>>('/timetable/entries', data);
    return response.data.data;
  },

  updateEntry: async (id: number, data: UpdateTimetableEntryRequest): Promise<TimetableEntryDto> => {
    const response = await apiClient.put<ApiResponse<TimetableEntryDto>>(`/timetable/entries/${id}`, data);
    return response.data.data;
  },

  deleteEntry: async (id: number): Promise<void> => {
    await apiClient.delete<ApiResponse<void>>(`/timetable/entries/${id}`);
  },
};
