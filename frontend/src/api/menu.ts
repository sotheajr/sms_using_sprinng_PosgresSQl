import { apiClient } from './client';
import { ApiResponse, MenuCounts } from '../types';

export const menuApi = {
  getCounts: async () => {
    const res = await apiClient.get<ApiResponse<MenuCounts>>('/menu/counts');
    return res.data;
  },
};
