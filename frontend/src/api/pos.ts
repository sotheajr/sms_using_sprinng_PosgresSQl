import { apiClient } from './client';
import {
  ApiResponse,
  CashShiftDto,
  OpenCashShiftRequest,
  CloseCashShiftRequest,
  PosSaleDto,
  CreatePosSaleRequest,
  VoidSaleRequest,
  PosReceiptDto,
} from '../types';

export const posApi = {
  // Cash Shifts
  getCurrentShift: async (): Promise<CashShiftDto | null> => {
    const res = await apiClient.get<ApiResponse<CashShiftDto | null>>('/pos/shifts/current');
    return res.data.data;
  },

  getAllShifts: async (branchId?: number): Promise<CashShiftDto[]> => {
    const res = await apiClient.get<ApiResponse<CashShiftDto[]>>('/pos/shifts', {
      params: { branchId },
    });
    return res.data.data;
  },

  openShift: async (req: OpenCashShiftRequest, branchId?: number): Promise<CashShiftDto> => {
    const res = await apiClient.post<ApiResponse<CashShiftDto>>('/pos/shifts/open', req, {
      params: { branchId },
    });
    return res.data.data;
  },

  closeShift: async (shiftId: number, req: CloseCashShiftRequest): Promise<CashShiftDto> => {
    const res = await apiClient.post<ApiResponse<CashShiftDto>>(`/pos/shifts/${shiftId}/close`, req);
    return res.data.data;
  },

  // Sales
  createSale: async (req: CreatePosSaleRequest, branchId?: number): Promise<PosSaleDto> => {
    const res = await apiClient.post<ApiResponse<PosSaleDto>>('/pos/sales', req, {
      params: { branchId },
    });
    return res.data.data;
  },

  getAllSales: async (branchId?: number): Promise<PosSaleDto[]> => {
    const res = await apiClient.get<ApiResponse<PosSaleDto[]>>('/pos/sales', {
      params: { branchId },
    });
    return res.data.data;
  },

  getSaleById: async (id: number): Promise<PosSaleDto> => {
    const res = await apiClient.get<ApiResponse<PosSaleDto>>(`/pos/sales/${id}`);
    return res.data.data;
  },

  getReceipt: async (id: number): Promise<PosReceiptDto> => {
    const res = await apiClient.get<ApiResponse<PosReceiptDto>>(`/pos/sales/${id}/receipt`);
    return res.data.data;
  },

  voidSale: async (id: number, req: VoidSaleRequest): Promise<PosSaleDto> => {
    const res = await apiClient.post<ApiResponse<PosSaleDto>>(`/pos/sales/${id}/void`, req);
    return res.data.data;
  },
};
