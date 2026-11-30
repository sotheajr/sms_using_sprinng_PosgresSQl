import { apiClient } from './client';
import {
  ApiResponse,
  PageResponse,
  SubjectDto,
  CreateSubjectRequest,
  UpdateSubjectRequest,
  RoomDto,
  CreateRoomRequest,
  UpdateRoomRequest,
  SchoolClassDto,
  ClassDetailDto,
  CreateClassRequest,
  UpdateClassRequest,
  AssignSubjectTeacherRequest,
  CopyClassesRequest,
  CopyClassesResultDto,
  StaffDto,
} from '../types';

export interface SubjectSearchParams {
  keyword?: string;
  page?: number;
  size?: number;
}

export interface RoomSearchParams {
  keyword?: string;
  type?: string;
  branchId?: number;
  page?: number;
  size?: number;
}

export interface ClassSearchParams {
  keyword?: string;
  academicYearId?: number;
  gradeId?: number;
  branchId?: number;
  shift?: string;
  page?: number;
  size?: number;
}

export const classroomApi = {
  // =====================
  // មុខវិជ្ជា (Subjects)
  // =====================
  getSubjects: async (params?: SubjectSearchParams): Promise<PageResponse<SubjectDto>> => {
    const response = await apiClient.get<ApiResponse<PageResponse<SubjectDto>>>('/subjects', { params });
    return response.data.data;
  },

  getAllSubjects: async (): Promise<SubjectDto[]> => {
    const response = await apiClient.get<ApiResponse<SubjectDto[]>>('/subjects/all');
    return response.data.data;
  },

  getSubjectById: async (id: number): Promise<SubjectDto> => {
    const response = await apiClient.get<ApiResponse<SubjectDto>>(`/subjects/${id}`);
    return response.data.data;
  },

  createSubject: async (data: CreateSubjectRequest): Promise<SubjectDto> => {
    const response = await apiClient.post<ApiResponse<SubjectDto>>('/subjects', data);
    return response.data.data;
  },

  updateSubject: async (id: number, data: UpdateSubjectRequest): Promise<SubjectDto> => {
    const response = await apiClient.put<ApiResponse<SubjectDto>>(`/subjects/${id}`, data);
    return response.data.data;
  },

  deleteSubject: async (id: number): Promise<void> => {
    await apiClient.delete<ApiResponse<void>>(`/subjects/${id}`);
  },

  // =====================
  // បន្ទប់រៀន (Rooms)
  // =====================
  getRooms: async (params?: RoomSearchParams): Promise<PageResponse<RoomDto>> => {
    const response = await apiClient.get<ApiResponse<PageResponse<RoomDto>>>('/rooms', { params });
    return response.data.data;
  },

  getActiveRooms: async (branchId?: number): Promise<RoomDto[]> => {
    const response = await apiClient.get<ApiResponse<RoomDto[]>>('/rooms/active', { params: { branchId } });
    return response.data.data;
  },

  getRoomById: async (id: number): Promise<RoomDto> => {
    const response = await apiClient.get<ApiResponse<RoomDto>>(`/rooms/${id}`);
    return response.data.data;
  },

  createRoom: async (data: CreateRoomRequest): Promise<RoomDto> => {
    const response = await apiClient.post<ApiResponse<RoomDto>>('/rooms', data);
    return response.data.data;
  },

  updateRoom: async (id: number, data: UpdateRoomRequest): Promise<RoomDto> => {
    const response = await apiClient.put<ApiResponse<RoomDto>>(`/rooms/${id}`, data);
    return response.data.data;
  },

  deleteRoom: async (id: number): Promise<void> => {
    await apiClient.delete<ApiResponse<void>>(`/rooms/${id}`);
  },

  // =====================
  // ថ្នាក់រៀន (Classes)
  // =====================
  getClasses: async (params?: ClassSearchParams): Promise<PageResponse<SchoolClassDto>> => {
    const response = await apiClient.get<ApiResponse<PageResponse<SchoolClassDto>>>('/classes', { params });
    return response.data.data;
  },

  getClassById: async (id: number): Promise<ClassDetailDto> => {
    const response = await apiClient.get<ApiResponse<ClassDetailDto>>(`/classes/${id}`);
    return response.data.data;
  },

  createClass: async (data: CreateClassRequest): Promise<SchoolClassDto> => {
    const response = await apiClient.post<ApiResponse<SchoolClassDto>>('/classes', data);
    return response.data.data;
  },

  updateClass: async (id: number, data: UpdateClassRequest): Promise<SchoolClassDto> => {
    const response = await apiClient.put<ApiResponse<SchoolClassDto>>(`/classes/${id}`, data);
    return response.data.data;
  },

  deleteClass: async (id: number): Promise<void> => {
    await apiClient.delete<ApiResponse<void>>(`/classes/${id}`);
  },

  assignSubjectTeachers: async (classId: number, data: AssignSubjectTeacherRequest): Promise<ClassDetailDto> => {
    const response = await apiClient.post<ApiResponse<ClassDetailDto>>(`/classes/${classId}/assign-subjects`, data);
    return response.data.data;
  },

  copyClassesFromPreviousYear: async (data: CopyClassesRequest): Promise<CopyClassesResultDto> => {
    const response = await apiClient.post<ApiResponse<CopyClassesResultDto>>('/classes/copy-from-year', data);
    return response.data.data;
  },

  // ជំនួយការ៖ ទាញយកគ្រូបង្រៀនទាំងអស់សម្រាប់ Dropdown
  getActiveTeachers: async (branchId?: number): Promise<StaffDto[]> => {
    const response = await apiClient.get<ApiResponse<PageResponse<StaffDto>>>('/staff', {
      params: {
        position: 'TEACHER',
        status: 'ACTIVE',
        branchId,
        size: 100,
      },
    });
    return response.data.data.content;
  },
};
