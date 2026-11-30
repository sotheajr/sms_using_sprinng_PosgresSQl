import { apiClient } from './client';
import {
  ApiResponse,
  ExamDto,
  CreateExamRequest,
  GradingScaleDto,
  ScoreGridDto,
  SaveScoresRequest,
  LockStatusDto,
  LockScoreRequest,
  UnlockScoreRequest,
  ClassResultSheetDto,
  HonorRollItemDto,
  ReportCardDto,
} from '../types';

export const scoresApi = {
  // Exams
  getExams: async (academicYearId?: number): Promise<ExamDto[]> => {
    const params = academicYearId ? { academicYearId } : {};
    const res = await apiClient.get<ApiResponse<ExamDto[]>>('/scores/exams', { params });
    return res.data.data;
  },

  createExam: async (data: CreateExamRequest): Promise<ExamDto> => {
    const res = await apiClient.post<ApiResponse<ExamDto>>('/scores/exams', data);
    return res.data.data;
  },

  // Grading Scales
  getGradingScales: async (): Promise<GradingScaleDto[]> => {
    const res = await apiClient.get<ApiResponse<GradingScaleDto[]>>('/scores/grading-scales');
    return res.data.data;
  },

  // Score Grid
  getScoreGrid: async (examId: number, classId: number, subjectId: number): Promise<ScoreGridDto> => {
    const res = await apiClient.get<ApiResponse<ScoreGridDto>>('/scores/grid', {
      params: { examId, classId, subjectId },
    });
    return res.data.data;
  },

  saveScores: async (data: SaveScoresRequest): Promise<void> => {
    await apiClient.post<ApiResponse<void>>('/scores/save', data);
  },

  // Lock / Unlock
  getLockStatus: async (examId: number, classId: number): Promise<LockStatusDto> => {
    const res = await apiClient.get<ApiResponse<LockStatusDto>>('/scores/lock-status', {
      params: { examId, classId },
    });
    return res.data.data;
  },

  lockScores: async (data: LockScoreRequest): Promise<void> => {
    await apiClient.post<ApiResponse<void>>('/scores/lock', data);
  },

  unlockScores: async (data: UnlockScoreRequest): Promise<void> => {
    await apiClient.post<ApiResponse<void>>('/scores/unlock', data);
  },

  // Compute Results
  computeResults: async (examId: number, classId: number): Promise<ClassResultSheetDto> => {
    const res = await apiClient.post<ApiResponse<ClassResultSheetDto>>('/scores/compute-results', null, {
      params: { examId, classId },
    });
    return res.data.data;
  },

  // Class Result Sheet
  getClassResultSheet: async (examId: number, classId: number): Promise<ClassResultSheetDto> => {
    const res = await apiClient.get<ApiResponse<ClassResultSheetDto>>('/scores/class-result-sheet', {
      params: { examId, classId },
    });
    return res.data.data;
  },

  // Honor Roll
  getHonorRoll: async (
    examId?: number,
    classId?: number,
    academicYearId?: number,
    topN?: number
  ): Promise<HonorRollItemDto[]> => {
    const params: Record<string, any> = {};
    if (examId) params.examId = examId;
    if (classId) params.classId = classId;
    if (academicYearId) params.academicYearId = academicYearId;
    if (topN) params.topN = topN;

    const res = await apiClient.get<ApiResponse<HonorRollItemDto[]>>('/scores/honor-roll', { params });
    return res.data.data;
  },

  // Report Card
  getReportCard: async (examId: number, enrollmentId: number): Promise<ReportCardDto> => {
    const res = await apiClient.get<ApiResponse<ReportCardDto>>('/scores/report-card', {
      params: { examId, enrollmentId },
    });
    return res.data.data;
  },

  // Excel Template Download
  downloadScoreTemplate: async (examId: number, classId: number, subjectId: number): Promise<Blob> => {
    const res = await apiClient.get('/scores/export/template', {
      params: { examId, classId, subjectId },
      responseType: 'blob',
    });
    return res.data;
  },

  // Excel Import
  importScores: async (
    examId: number,
    classId: number,
    subjectId: number,
    file: File
  ): Promise<{ success: boolean; importedCount?: number; errors?: string[]; message?: string }> => {
    const formData = new FormData();
    formData.append('file', file);
    const res = await apiClient.post<ApiResponse<any>>('/scores/import', formData, {
      params: { examId, classId, subjectId },
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    return res.data.data;
  },

  // Export Class Result Sheet
  exportClassResultSheet: async (examId: number, classId: number): Promise<Blob> => {
    const res = await apiClient.get('/scores/export/class-result-sheet', {
      params: { examId, classId },
      responseType: 'blob',
    });
    return res.data;
  },
};
