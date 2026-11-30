import { apiClient } from './client';
import { ApiResponse, PageResponse, UserDto, RoleDto, UserLoginHistoryDto, RoleCode } from '../types';

export interface UserFilterParams {
  search?: string;
  role?: string;
  isActive?: number;
  page?: number;
  size?: number;
  sortField?: string;
  sortDir?: 'asc' | 'desc';
}

export interface CreateUserPayload {
  username: string;
  password: string;
  fullNameKh: string;
  fullNameEn?: string;
  email?: string;
  phoneNumber?: string;
  branchId?: number;
  roleCodes: RoleCode[];
}

export interface UpdateUserPayload {
  fullNameKh: string;
  fullNameEn?: string;
  email?: string;
  phoneNumber?: string;
  branchId?: number;
  roleCodes: RoleCode[];
}

export const usersApi = {
  getUsers: async (params: UserFilterParams) => {
    const res = await apiClient.get<ApiResponse<PageResponse<UserDto>>>('/users', { params });
    return res.data;
  },

  getUserById: async (id: number) => {
    const res = await apiClient.get<ApiResponse<UserDto>>(`/users/${id}`);
    return res.data;
  },

  createUser: async (payload: CreateUserPayload) => {
    const res = await apiClient.post<ApiResponse<UserDto>>('/users', payload);
    return res.data;
  },

  updateUser: async (id: number, payload: UpdateUserPayload) => {
    const res = await apiClient.put<ApiResponse<UserDto>>(`/users/${id}`, payload);
    return res.data;
  },

  toggleStatus: async (id: number) => {
    const res = await apiClient.patch<ApiResponse<UserDto>>(`/users/${id}/status`);
    return res.data;
  },

  unlockUser: async (id: number) => {
    const res = await apiClient.patch<ApiResponse<UserDto>>(`/users/${id}/unlock`);
    return res.data;
  },

  resetPassword: async (id: number, newPassword: string) => {
    const res = await apiClient.post<ApiResponse<void>>(`/users/${id}/reset-password`, { newPassword });
    return res.data;
  },

  deleteUser: async (id: number) => {
    const res = await apiClient.delete<ApiResponse<void>>(`/users/${id}`);
    return res.data;
  },

  getLoginHistory: async (id: number, page = 0, size = 10) => {
    const res = await apiClient.get<ApiResponse<PageResponse<UserLoginHistoryDto>>>(
      `/users/${id}/login-history`,
      { params: { page, size } }
    );
    return res.data;
  },

  getRoles: async () => {
    const res = await apiClient.get<ApiResponse<RoleDto[]>>('/users/roles');
    return res.data;
  },
};
