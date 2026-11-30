import { apiClient } from './client';
import {
  ApiResponse,
  LetterTemplateDto,
  CreateLetterTemplateRequest,
  LetterIssueDto,
  IssueLetterRequest,
  CancelLetterRequest,
} from '../types';

export const lettersApi = {
  // Templates
  getAllTemplates: async (type?: string, branchId?: number): Promise<LetterTemplateDto[]> => {
    const res = await apiClient.get<ApiResponse<LetterTemplateDto[]>>('/letters/templates', {
      params: { type, branchId },
    });
    return res.data.data;
  },

  getTemplateById: async (id: number): Promise<LetterTemplateDto> => {
    const res = await apiClient.get<ApiResponse<LetterTemplateDto>>(`/letters/templates/${id}`);
    return res.data.data;
  },

  createTemplate: async (req: CreateLetterTemplateRequest): Promise<LetterTemplateDto> => {
    const res = await apiClient.post<ApiResponse<LetterTemplateDto>>('/letters/templates', req);
    return res.data.data;
  },

  // Issued Letters
  getAllIssues: async (params?: {
    templateId?: number;
    studentId?: number;
    staffId?: number;
    status?: string;
    branchId?: number;
  }): Promise<LetterIssueDto[]> => {
    const res = await apiClient.get<ApiResponse<LetterIssueDto[]>>('/letters/issues', {
      params,
    });
    return res.data.data;
  },

  getIssueById: async (id: number): Promise<LetterIssueDto> => {
    const res = await apiClient.get<ApiResponse<LetterIssueDto>>(`/letters/issues/${id}`);
    return res.data.data;
  },

  issueLetter: async (req: IssueLetterRequest): Promise<LetterIssueDto> => {
    const res = await apiClient.post<ApiResponse<LetterIssueDto>>('/letters/issues', req);
    return res.data.data;
  },

  cancelLetter: async (id: number, req: CancelLetterRequest): Promise<LetterIssueDto> => {
    const res = await apiClient.put<ApiResponse<LetterIssueDto>>(`/letters/issues/${id}/cancel`, req);
    return res.data.data;
  },
};
