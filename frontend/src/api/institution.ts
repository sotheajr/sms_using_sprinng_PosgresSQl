import { apiClient } from './client';
import { ApiResponse, SchoolInfoDto, UpdateSchoolInfoRequest } from '../types';

export const institutionApi = {
  getSchoolInfo: async (): Promise<SchoolInfoDto> => {
    const response = await apiClient.get<ApiResponse<SchoolInfoDto>>('/school-info');
    return response.data.data;
  },

  updateSchoolInfo: async (data: UpdateSchoolInfoRequest): Promise<SchoolInfoDto> => {
    const response = await apiClient.put<ApiResponse<SchoolInfoDto>>('/school-info', data);
    return response.data.data;
  },

  uploadLogo: async (file: File): Promise<SchoolInfoDto> => {
    const formData = new FormData();
    formData.append('file', file);
    const response = await apiClient.post<ApiResponse<SchoolInfoDto>>('/school-info/upload-logo', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return response.data.data;
  },

  uploadStamp: async (file: File): Promise<SchoolInfoDto> => {
    const formData = new FormData();
    formData.append('file', file);
    const response = await apiClient.post<ApiResponse<SchoolInfoDto>>('/school-info/upload-stamp', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return response.data.data;
  },

  uploadSignature: async (file: File): Promise<SchoolInfoDto> => {
    const formData = new FormData();
    formData.append('file', file);
    const response = await apiClient.post<ApiResponse<SchoolInfoDto>>('/school-info/upload-signature', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return response.data.data;
  },
};
