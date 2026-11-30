import { apiClient } from './client';
import { ApiResponse, PageResponse, AuditLogEntry } from '../types';

export interface AuditLogFilters {
  username?: string;
  action?: string;
  table?: string;
  startDate?: string;
  endDate?: string;
  search?: string;
  page?: number;
  size?: number;
  sortField?: string;
  sortDir?: string;
}

export const auditLogApi = {
  getAuditLogs: async (params: AuditLogFilters = {}): Promise<PageResponse<AuditLogEntry>> => {
    const res = await apiClient.get<ApiResponse<PageResponse<AuditLogEntry>>>('/audit-logs', {
      params,
    });
    return res.data.data;
  },

  getAuditLogById: async (id: number): Promise<AuditLogEntry> => {
    const res = await apiClient.get<ApiResponse<AuditLogEntry>>(`/audit-logs/${id}`);
    return res.data.data;
  },

  exportToExcel: async (params: AuditLogFilters = {}): Promise<Blob> => {
    const res = await apiClient.get('/audit-logs/export/excel', {
      params,
      responseType: 'blob',
    });
    return res.data;
  },
};
