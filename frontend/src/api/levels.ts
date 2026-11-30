import { apiClient } from './client';
import {
  ApiResponse,
  PageResponse,
  EduLevelDto,
  CreateEduLevelRequest,
  UpdateEduLevelRequest,
  GradeDto,
  CreateGradeRequest,
  UpdateGradeRequest,
} from '../types';

export interface LevelSearchParams {
  keyword?: string;
  page?: number;
  size?: number;
  sortBy?: string;
  sortDir?: string;
}

export const levelsApi = {
  searchLevels: async (params: LevelSearchParams): Promise<PageResponse<EduLevelDto>> => {
    const response = await apiClient.get<ApiResponse<PageResponse<EduLevelDto>>>('/levels', { params });
    return response.data.data;
  },

  getAllLevels: async (): Promise<EduLevelDto[]> => {
    const response = await apiClient.get<ApiResponse<EduLevelDto[]>>('/levels/all');
    return response.data.data;
  },

  getLevelById: async (id: number): Promise<EduLevelDto> => {
    const response = await apiClient.get<ApiResponse<EduLevelDto>>(`/levels/${id}`);
    return response.data.data;
  },

  createLevel: async (data: CreateEduLevelRequest): Promise<EduLevelDto> => {
    const response = await apiClient.post<ApiResponse<EduLevelDto>>('/levels', data);
    return response.data.data;
  },

  updateLevel: async (id: number, data: UpdateEduLevelRequest): Promise<EduLevelDto> => {
    const response = await apiClient.put<ApiResponse<EduLevelDto>>(`/levels/${id}`, data);
    return response.data.data;
  },

  deleteLevel: async (id: number): Promise<void> => {
    await apiClient.delete<ApiResponse<void>>(`/levels/${id}`);
  },

  // Grades
  getAllGrades: async (): Promise<GradeDto[]> => {
    const response = await apiClient.get<ApiResponse<GradeDto[]>>('/levels/grades/all');
    return response.data.data;
  },

  getGradesByLevel: async (levelId: number): Promise<GradeDto[]> => {
    const response = await apiClient.get<ApiResponse<GradeDto[]>>(`/levels/${levelId}/grades`);
    return response.data.data;
  },

  createGrade: async (levelId: number, data: CreateGradeRequest): Promise<GradeDto> => {
    const response = await apiClient.post<ApiResponse<GradeDto>>(`/levels/${levelId}/grades`, data);
    return response.data.data;
  },

  updateGrade: async (levelId: number, gradeId: number, data: UpdateGradeRequest): Promise<GradeDto> => {
    const response = await apiClient.put<ApiResponse<GradeDto>>(`/levels/${levelId}/grades/${gradeId}`, data);
    return response.data.data;
  },

  deleteGrade: async (levelId: number, gradeId: number): Promise<void> => {
    await apiClient.delete<ApiResponse<void>>(`/levels/${levelId}/grades/${gradeId}`);
  },
};
