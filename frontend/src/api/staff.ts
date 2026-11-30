import { apiClient } from './client';
import {
  ApiResponse,
  PageResponse,
  StaffDto,
  StaffDetailDto,
  CreateStaffRequest,
  UpdateStaffRequest,
  StaffContractDto,
  CreateStaffContractRequest,
  StaffEducationDto,
  CreateStaffEducationRequest,
  StaffExperienceDto,
  CreateStaffExperienceRequest,
  StaffDocumentDto,
  CreateStaffAccountRequest,
  ImportStaffResult,
} from '../types';

export interface StaffSearchParams {
  keyword?: string;
  position?: string;
  department?: string;
  branchId?: number;
  status?: string;
  page?: number;
  size?: number;
  sortBy?: string;
  sortDir?: string;
}

export const staffApi = {
  searchStaff: async (params: StaffSearchParams): Promise<PageResponse<StaffDto>> => {
    const response = await apiClient.get<ApiResponse<PageResponse<StaffDto>>>('/staff', { params });
    return response.data.data;
  },

  getStaffDetail: async (id: number): Promise<StaffDetailDto> => {
    const response = await apiClient.get<ApiResponse<StaffDetailDto>>(`/staff/${id}`);
    return response.data.data;
  },

  createStaff: async (data: CreateStaffRequest): Promise<StaffDto> => {
    const response = await apiClient.post<ApiResponse<StaffDto>>('/staff', data);
    return response.data.data;
  },

  updateStaff: async (id: number, data: UpdateStaffRequest): Promise<StaffDto> => {
    const response = await apiClient.put<ApiResponse<StaffDto>>(`/staff/${id}`, data);
    return response.data.data;
  },

  deleteStaff: async (id: number): Promise<void> => {
    await apiClient.delete<ApiResponse<void>>(`/staff/${id}`);
  },

  uploadPhoto: async (id: number, file: File): Promise<StaffDto> => {
    const formData = new FormData();
    formData.append('file', file);
    const response = await apiClient.post<ApiResponse<StaffDto>>(`/staff/${id}/photo`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return response.data.data;
  },

  createLoginAccount: async (id: number, data: CreateStaffAccountRequest): Promise<StaffDto> => {
    const response = await apiClient.post<ApiResponse<StaffDto>>(`/staff/${id}/create-account`, data);
    return response.data.data;
  },

  // Contracts
  addContract: async (id: number, data: CreateStaffContractRequest): Promise<StaffContractDto> => {
    const response = await apiClient.post<ApiResponse<StaffContractDto>>(`/staff/${id}/contracts`, data);
    return response.data.data;
  },

  // Education
  addEducation: async (id: number, data: CreateStaffEducationRequest): Promise<StaffEducationDto> => {
    const response = await apiClient.post<ApiResponse<StaffEducationDto>>(`/staff/${id}/educations`, data);
    return response.data.data;
  },

  deleteEducation: async (id: number, educationId: number): Promise<void> => {
    await apiClient.delete<ApiResponse<void>>(`/staff/${id}/educations/${educationId}`);
  },

  // Experience
  addExperience: async (id: number, data: CreateStaffExperienceRequest): Promise<StaffExperienceDto> => {
    const response = await apiClient.post<ApiResponse<StaffExperienceDto>>(`/staff/${id}/experiences`, data);
    return response.data.data;
  },

  deleteExperience: async (id: number, experienceId: number): Promise<void> => {
    await apiClient.delete<ApiResponse<void>>(`/staff/${id}/experiences/${experienceId}`);
  },

  // Documents
  uploadDocument: async (id: number, documentName: string, file: File): Promise<StaffDocumentDto> => {
    const formData = new FormData();
    formData.append('documentName', documentName);
    formData.append('file', file);
    const response = await apiClient.post<ApiResponse<StaffDocumentDto>>(`/staff/${id}/documents`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return response.data.data;
  },

  deleteDocument: async (id: number, documentId: number): Promise<void> => {
    await apiClient.delete<ApiResponse<void>>(`/staff/${id}/documents/${documentId}`);
  },

  // Excel
  exportStaff: async (params: StaffSearchParams): Promise<Blob> => {
    const response = await apiClient.get('/staff/export', {
      params,
      responseType: 'blob',
    });
    return response.data;
  },

  importStaff: async (file: File): Promise<ImportStaffResult> => {
    const formData = new FormData();
    formData.append('file', file);
    const response = await apiClient.post<ApiResponse<ImportStaffResult>>('/staff/import', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return response.data.data;
  },

  downloadImportTemplate: async (): Promise<Blob> => {
    const response = await apiClient.get('/staff/import-template', {
      responseType: 'blob',
    });
    return response.data;
  },
};
