import { apiClient } from './client';
import {
  ApiResponse,
  ItemCategoryDto,
  CreateItemCategoryRequest,
  SupplierDto,
  CreateSupplierRequest,
  ItemDto,
  CreateItemRequest,
  UpdateItemRequest,
  StockMovementDto,
  CreateStockMovementRequest,
} from '../types';

export const inventoryApi = {
  // Categories
  getCategories: async (branchId?: number): Promise<ItemCategoryDto[]> => {
    const res = await apiClient.get<ApiResponse<ItemCategoryDto[]>>('/inventory/categories', {
      params: { branchId },
    });
    return res.data.data;
  },

  createCategory: async (req: CreateItemCategoryRequest, branchId?: number): Promise<ItemCategoryDto> => {
    const res = await apiClient.post<ApiResponse<ItemCategoryDto>>('/inventory/categories', req, {
      params: { branchId },
    });
    return res.data.data;
  },

  // Suppliers
  getSuppliers: async (branchId?: number): Promise<SupplierDto[]> => {
    const res = await apiClient.get<ApiResponse<SupplierDto[]>>('/inventory/suppliers', {
      params: { branchId },
    });
    return res.data.data;
  },

  createSupplier: async (req: CreateSupplierRequest, branchId?: number): Promise<SupplierDto> => {
    const res = await apiClient.post<ApiResponse<SupplierDto>>('/inventory/suppliers', req, {
      params: { branchId },
    });
    return res.data.data;
  },

  // Items
  getItems: async (branchId?: number): Promise<ItemDto[]> => {
    const res = await apiClient.get<ApiResponse<ItemDto[]>>('/inventory/items', {
      params: { branchId },
    });
    return res.data.data;
  },

  getLowStockItems: async (branchId?: number): Promise<ItemDto[]> => {
    const res = await apiClient.get<ApiResponse<ItemDto[]>>('/inventory/items/low-stock', {
      params: { branchId },
    });
    return res.data.data;
  },

  getItemById: async (id: number): Promise<ItemDto> => {
    const res = await apiClient.get<ApiResponse<ItemDto>>(`/inventory/items/${id}`);
    return res.data.data;
  },

  getItemByBarcode: async (code: string, branchId?: number): Promise<ItemDto> => {
    const res = await apiClient.get<ApiResponse<ItemDto>>(`/inventory/items/barcode/${code}`, {
      params: { branchId },
    });
    return res.data.data;
  },

  createItem: async (req: CreateItemRequest, branchId?: number): Promise<ItemDto> => {
    const res = await apiClient.post<ApiResponse<ItemDto>>('/inventory/items', req, {
      params: { branchId },
    });
    return res.data.data;
  },

  updateItem: async (id: number, req: UpdateItemRequest): Promise<ItemDto> => {
    const res = await apiClient.put<ApiResponse<ItemDto>>(`/inventory/items/${id}`, req);
    return res.data.data;
  },

  // Stock Movements
  getMovements: async (branchId?: number): Promise<StockMovementDto[]> => {
    const res = await apiClient.get<ApiResponse<StockMovementDto[]>>('/inventory/movements', {
      params: { branchId },
    });
    return res.data.data;
  },

  recordMovement: async (req: CreateStockMovementRequest, branchId?: number): Promise<StockMovementDto> => {
    const res = await apiClient.post<ApiResponse<StockMovementDto>>('/inventory/movements', req, {
      params: { branchId },
    });
    return res.data.data;
  },
};
