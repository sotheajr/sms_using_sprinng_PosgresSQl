import { apiClient } from './client';
import {
  ApiResponse,
  PageResponse,
  AcademicYearDto,
  CreateAcademicYearRequest,
  UpdateAcademicYearRequest,
  TermDto,
  CreateTermRequest,
  UpdateTermRequest,
} from '../types';

export interface AcademicYearSearchParams {
  keyword?: string;
  page?: number;
  size?: number;
  sortBy?: string;
  sortDir?: string;
}

export const academicYearsApi = {
  searchAcademicYears: async (params: AcademicYearSearchParams): Promise<PageResponse<AcademicYearDto>> => {
    const response = await apiClient.get<ApiResponse<PageResponse<AcademicYearDto>>>('/academic-years', { params });
    return response.data.data;
  },

  getCurrentAcademicYear: async (): Promise<AcademicYearDto> => {
    const response = await apiClient.get<ApiResponse<AcademicYearDto>>('/academic-years/current');
    return response.data.data;
  },

  getAcademicYearById: async (id: number): Promise<AcademicYearDto> => {
    const response = await apiClient.get<ApiResponse<AcademicYearDto>>(`/academic-years/${id}`);
    return response.data.data;
  },

  createAcademicYear: async (data: CreateAcademicYearRequest): Promise<AcademicYearDto> => {
    const response = await apiClient.post<ApiResponse<AcademicYearDto>>('/academic-years', data);
    return response.data.data;
  },

  updateAcademicYear: async (id: number, data: UpdateAcademicYearRequest): Promise<AcademicYearDto> => {
    const response = await apiClient.put<ApiResponse<AcademicYearDto>>(`/academic-years/${id}`, data);
    return response.data.data;
  },

  setCurrentAcademicYear: async (id: number): Promise<AcademicYearDto> => {
    const response = await apiClient.patch<ApiResponse<AcademicYearDto>>(`/academic-years/${id}/current`);
    return response.data.data;
  },

  deleteAcademicYear: async (id: number): Promise<void> => {
    await apiClient.delete<ApiResponse<void>>(`/academic-years/${id}`);
  },

  // Terms
  getTermsByAcademicYear: async (yearId: number): Promise<TermDto[]> => {
    const response = await apiClient.get<ApiResponse<TermDto[]>>(`/academic-years/${yearId}/terms`);
    return response.data.data;
  },

  createTerm: async (yearId: number, data: CreateTermRequest): Promise<TermDto> => {
    const response = await apiClient.post<ApiResponse<TermDto>>(`/academic-years/${yearId}/terms`, data);
    return response.data.data;
  },

  updateTerm: async (yearId: number, termId: number, data: UpdateTermRequest): Promise<TermDto> => {
    const response = await apiClient.put<ApiResponse<TermDto>>(`/academic-years/${yearId}/terms/${termId}`, data);
    return response.data.data;
  },

  deleteTerm: async (yearId: number, termId: number): Promise<void> => {
    await apiClient.delete<ApiResponse<void>>(`/academic-years/${yearId}/terms/${termId}`);
  },
};
