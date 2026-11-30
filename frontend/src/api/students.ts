import { apiClient } from './client';
import {
  ApiResponse,
  PageResponse,
  StudentDto,
  StudentDetailDto,
  CreateStudentRequest,
  UpdateStudentRequest,
  EnrollmentDto,
  CreateEnrollmentRequest,
  TransferStudentRequest,
  IdCardTemplateDto,
  IdCardIssueDto,
  StudentCardBatchDto,
  ExcelImportResultDto,
} from '../types';

export interface StudentSearchParams {
  keyword?: string;
  status?: string;
  branchId?: number;
  classId?: number;
  gradeId?: number;
  page?: number;
  size?: number;
  sort?: string;
}

export const studentsApi = {
  searchStudents: async (params: StudentSearchParams): Promise<PageResponse<StudentDto>> => {
    const response = await apiClient.get<ApiResponse<PageResponse<StudentDto>>>('/students', { params });
    return response.data.data;
  },

  getStudentDetail: async (id: number): Promise<StudentDetailDto> => {
    const response = await apiClient.get<ApiResponse<StudentDetailDto>>(`/students/${id}`);
    return response.data.data;
  },

  createStudent: async (data: CreateStudentRequest): Promise<StudentDetailDto> => {
    const response = await apiClient.post<ApiResponse<StudentDetailDto>>('/students', data);
    return response.data.data;
  },

  updateStudent: async (id: number, data: UpdateStudentRequest): Promise<StudentDetailDto> => {
    const response = await apiClient.put<ApiResponse<StudentDetailDto>>(`/students/${id}`, data);
    return response.data.data;
  },

  deleteStudent: async (id: number): Promise<void> => {
    await apiClient.delete<ApiResponse<void>>(`/students/${id}`);
  },

  exportToExcel: async (params: Omit<StudentSearchParams, 'page' | 'size' | 'sort'>): Promise<Blob> => {
    const response = await apiClient.get('/students/export', {
      params,
      responseType: 'blob',
    });
    return response.data;
  },

  importFromExcel: async (
    file: File,
    branchId?: number,
    classId?: number,
    academicYearId?: number
  ): Promise<ExcelImportResultDto> => {
    const formData = new FormData();
    formData.append('file', file);
    if (branchId) formData.append('branchId', String(branchId));
    if (classId) formData.append('classId', String(classId));
    if (academicYearId) formData.append('academicYearId', String(academicYearId));

    const response = await apiClient.post<ApiResponse<ExcelImportResultDto>>('/students/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    return response.data.data;
  },

  downloadTemplate: async (): Promise<Blob> => {
    const response = await apiClient.get('/students/template', {
      responseType: 'blob',
    });
    return response.data;
  },

  // Enrollments
  enrollStudent: async (data: CreateEnrollmentRequest): Promise<EnrollmentDto> => {
    const response = await apiClient.post<ApiResponse<EnrollmentDto>>('/enrollments', data);
    return response.data.data;
  },

  transferStudent: async (data: TransferStudentRequest): Promise<EnrollmentDto> => {
    const response = await apiClient.post<ApiResponse<EnrollmentDto>>('/enrollments/transfer', data);
    return response.data.data;
  },

  getStudentEnrollmentHistory: async (studentId: number): Promise<EnrollmentDto[]> => {
    const response = await apiClient.get<ApiResponse<EnrollmentDto[]>>(`/enrollments/student/${studentId}`);
    return response.data.data;
  },

  getClassEnrollments: async (classId: number): Promise<EnrollmentDto[]> => {
    const response = await apiClient.get<ApiResponse<EnrollmentDto[]>>(`/enrollments/class/${classId}`);
    return response.data.data;
  },

  // ID Cards
  getDefaultIdCardTemplate: async (): Promise<IdCardTemplateDto> => {
    const response = await apiClient.get<ApiResponse<IdCardTemplateDto>>('/id-cards/template');
    return response.data.data;
  },

  getCardBatchForClass: async (classId: number): Promise<StudentCardBatchDto> => {
    const response = await apiClient.get<ApiResponse<StudentCardBatchDto>>(`/id-cards/class/${classId}`);
    return response.data.data;
  },

  issueCard: async (studentId: number, expiryDate?: string, templateId?: number): Promise<IdCardIssueDto> => {
    const response = await apiClient.post<ApiResponse<IdCardIssueDto>>('/id-cards/issue', null, {
      params: { studentId, expiryDate, templateId },
    });
    return response.data.data;
  },
};
