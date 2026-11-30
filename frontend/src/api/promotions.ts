import { apiClient } from './client';
import {
  ApiResponse,
  PromotionBatchDto,
  PromotionItemDto,
  CreatePromotionBatchRequest,
  UpdatePromotionItemRequest,
  ClassPromotionGroupDto,
} from '../types';

export const promotionsApi = {
  getAllBatches: async (branchId?: number): Promise<PromotionBatchDto[]> => {
    const res = await apiClient.get<ApiResponse<PromotionBatchDto[]>>('/promotions/batches', {
      params: { branchId },
    });
    return res.data.data;
  },

  getBatchById: async (id: number): Promise<PromotionBatchDto> => {
    const res = await apiClient.get<ApiResponse<PromotionBatchDto>>(`/promotions/batches/${id}`);
    return res.data.data;
  },

  getBatchPreviewGroupedByClass: async (id: number): Promise<ClassPromotionGroupDto[]> => {
    const res = await apiClient.get<ApiResponse<ClassPromotionGroupDto[]>>(`/promotions/batches/${id}/preview`);
    return res.data.data;
  },

  createDraftBatch: async (req: CreatePromotionBatchRequest): Promise<PromotionBatchDto> => {
    const res = await apiClient.post<ApiResponse<PromotionBatchDto>>('/promotions/batches', req);
    return res.data.data;
  },

  updatePromotionItem: async (itemId: number, req: UpdatePromotionItemRequest): Promise<PromotionItemDto> => {
    const res = await apiClient.put<ApiResponse<PromotionItemDto>>(`/promotions/items/${itemId}`, req);
    return res.data.data;
  },

  approveBatch: async (id: number): Promise<PromotionBatchDto> => {
    const res = await apiClient.post<ApiResponse<PromotionBatchDto>>(`/promotions/batches/${id}/approve`);
    return res.data.data;
  },

  cancelBatch: async (id: number): Promise<PromotionBatchDto> => {
    const res = await apiClient.post<ApiResponse<PromotionBatchDto>>(`/promotions/batches/${id}/cancel`);
    return res.data.data;
  },
};
