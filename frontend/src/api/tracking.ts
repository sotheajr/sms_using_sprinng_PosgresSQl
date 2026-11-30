import { apiClient } from './client';
import {
  ApiResponse,
  StudyTrackingDto,
  SaveStudyTrackingRequest,
  ClassTrackingListDto,
  StudentRecordEntryDto,
  CreateRecordEntryRequest,
  CumulativeRecordBookDto,
  CertificateTemplateDto,
  CreateCertificateTemplateRequest,
  CertificateIssueDto,
  BatchIssueCertificateRequest,
  CertificatePreviewRequest,
} from '../types';

/**
 * API client សម្រាប់សៀវភៅតាមដានការសិក្សា (Study Tracking API)
 */
export const studyTrackingApi = {
  getStudentTracking: async (enrollmentId: number, month = '2026-11'): Promise<StudyTrackingDto> => {
    const res = await apiClient.get<ApiResponse<StudyTrackingDto>>(`/study-tracking/enrollment/${enrollmentId}`, {
      params: { month },
    });
    return res.data.data;
  },

  getClassTracking: async (classId: number, month = '2026-11'): Promise<ClassTrackingListDto> => {
    const res = await apiClient.get<ApiResponse<ClassTrackingListDto>>(`/study-tracking/class/${classId}`, {
      params: { month },
    });
    return res.data.data;
  },

  saveStudyTracking: async (data: SaveStudyTrackingRequest): Promise<StudyTrackingDto> => {
    const res = await apiClient.post<ApiResponse<StudyTrackingDto>>('/study-tracking/save', data);
    return res.data.data;
  },
};

/**
 * API client សម្រាប់សៀវភៅសិក្ខាគារិក (Student Record Book API)
 */
export const studentRecordApi = {
  getCumulativeRecordBook: async (studentId: number): Promise<CumulativeRecordBookDto> => {
    const res = await apiClient.get<ApiResponse<CumulativeRecordBookDto>>(`/student-records/student/${studentId}`);
    return res.data.data;
  },

  addRecordEntry: async (data: CreateRecordEntryRequest): Promise<StudentRecordEntryDto> => {
    const res = await apiClient.post<ApiResponse<StudentRecordEntryDto>>('/student-records/entry', data);
    return res.data.data;
  },

  deleteRecordEntry: async (id: number): Promise<void> => {
    await apiClient.delete<ApiResponse<void>>(`/student-records/entry/${id}`);
  },
};

/**
 * API client សម្រាប់ប័ណ្ណសរសើរ (Certificates API)
 */
export const certificatesApi = {
  getAllTemplates: async (): Promise<CertificateTemplateDto[]> => {
    const res = await apiClient.get<ApiResponse<CertificateTemplateDto[]>>('/certificates/templates');
    return res.data.data;
  },

  getTemplateById: async (id: number): Promise<CertificateTemplateDto> => {
    const res = await apiClient.get<ApiResponse<CertificateTemplateDto>>(`/certificates/templates/${id}`);
    return res.data.data;
  },

  createTemplate: async (data: CreateCertificateTemplateRequest): Promise<CertificateTemplateDto> => {
    const res = await apiClient.post<ApiResponse<CertificateTemplateDto>>('/certificates/templates', data);
    return res.data.data;
  },

  updateTemplate: async (id: number, data: CreateCertificateTemplateRequest): Promise<CertificateTemplateDto> => {
    const res = await apiClient.put<ApiResponse<CertificateTemplateDto>>(`/certificates/templates/${id}`, data);
    return res.data.data;
  },

  batchIssue: async (data: BatchIssueCertificateRequest): Promise<CertificateIssueDto[]> => {
    const res = await apiClient.post<ApiResponse<CertificateIssueDto[]>>('/certificates/batch-issue', data);
    return res.data.data;
  },

  previewCertificate: async (data: CertificatePreviewRequest): Promise<CertificateIssueDto> => {
    const res = await apiClient.post<ApiResponse<CertificateIssueDto>>('/certificates/preview', data);
    return res.data.data;
  },

  getIssuedCertificates: async (examId?: number, templateId?: number): Promise<CertificateIssueDto[]> => {
    const params: Record<string, number> = {};
    if (examId) params.examId = examId;
    if (templateId) params.templateId = templateId;
    const res = await apiClient.get<ApiResponse<CertificateIssueDto[]>>('/certificates/issued', { params });
    return res.data.data;
  },

  getStudentCertificates: async (studentId: number): Promise<CertificateIssueDto[]> => {
    const res = await apiClient.get<ApiResponse<CertificateIssueDto[]>>(`/certificates/student/${studentId}`);
    return res.data.data;
  },
};
