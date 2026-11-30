import { apiClient } from './client';
import { ApiResponse, PageResponse, BranchDto, CreateBranchRequest, UpdateBranchRequest } from '../types';

export interface BranchSearchParams {
  keyword?: string;
  isActive?: number;
  page?: number;
  size?: number;
  sortBy?: string;
  sortDir?: string;
}

export const branchesApi = {
  searchBranches: async (params: BranchSearchParams): Promise<PageResponse<BranchDto>> => {
    const response = await apiClient.get<ApiResponse<PageResponse<BranchDto>>>('/branches', { params });
    return response.data.data;
  },

  getBranchById: async (id: number): Promise<BranchDto> => {
    const response = await apiClient.get<ApiResponse<BranchDto>>(`/branches/${id}`);
    return response.data.data;
  },

  createBranch: async (data: CreateBranchRequest): Promise<BranchDto> => {
    const response = await apiClient.post<ApiResponse<BranchDto>>('/branches', data);
    return response.data.data;
  },

  updateBranch: async (id: number, data: UpdateBranchRequest): Promise<BranchDto> => {
    const response = await apiClient.put<ApiResponse<BranchDto>>(`/branches/${id}`, data);
    return response.data.data;
  },

  updateBranchStatus: async (id: number, active: number): Promise<BranchDto> => {
    const response = await apiClient.patch<ApiResponse<BranchDto>>(`/branches/${id}/status`, null, {
      params: { active },
    });
    return response.data.data;
  },

  deleteBranch: async (id: number): Promise<void> => {
    await apiClient.delete<ApiResponse<void>>(`/branches/${id}`);
  },
};
