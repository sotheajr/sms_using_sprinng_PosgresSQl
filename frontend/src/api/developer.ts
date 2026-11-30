import { apiClient } from './client';
import {
  ApiResponse,
  PageResponse,
  AuditLogItemDto,
  SystemHealthDto,
  SystemErrorLogItemDto,
  SupportCardDto,
  SystemSettingsDto,
} from '../types';

export interface AuditLogSearchParams {
  username?: string;
  actionType?: string;
  entityName?: string;
  startDate?: string;
  endDate?: string;
  page?: number;
  size?: number;
}

export const developerApi = {
  searchAuditLogs: async (params: AuditLogSearchParams = {}): Promise<PageResponse<AuditLogItemDto>> => {
    const res = await apiClient.get<ApiResponse<PageResponse<AuditLogItemDto>>>('/developer/audit-logs', {
      params,
    });
    return res.data.data;
  },

  getSystemHealth: async (): Promise<SystemHealthDto> => {
    const res = await apiClient.get<ApiResponse<SystemHealthDto>>('/developer/health');
    return res.data.data;
  },

  getRecentErrors: async (limit = 50): Promise<SystemErrorLogItemDto[]> => {
    const res = await apiClient.get<ApiResponse<SystemErrorLogItemDto[]>>('/developer/errors', {
      params: { limit },
    });
    return res.data.data;
  },

  getSupportCard: async (): Promise<SupportCardDto> => {
    const res = await apiClient.get<ApiResponse<SupportCardDto>>('/developer/support-card');
    return res.data.data;
  },

  updateSupportCard: async (req: SupportCardDto): Promise<SupportCardDto> => {
    const res = await apiClient.put<ApiResponse<SupportCardDto>>('/developer/support-card', req);
    return res.data.data;
  },

  getSystemSettings: async (): Promise<SystemSettingsDto> => {
    const res = await apiClient.get<ApiResponse<SystemSettingsDto>>('/developer/settings');
    return res.data.data;
  },

  updateSystemSettings: async (req: SystemSettingsDto): Promise<SystemSettingsDto> => {
    const res = await apiClient.put<ApiResponse<SystemSettingsDto>>('/developer/settings', req);
    return res.data.data;
  },
};
