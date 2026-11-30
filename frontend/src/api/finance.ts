import { apiClient } from './client';
import {
  ApiResponse,
  ExchangeRateDto,
  FeeItemDto,
  CreateFeeItemRequest,
  DiscountRuleDto,
  CreateDiscountRuleRequest,
  InvoiceDto,
  CreateInvoiceRequest,
  BulkGenerateInvoicesRequest,
  BulkGenerateInvoicesResultDto,
  CancelInvoiceRequest,
  PaymentDto,
  CreatePaymentRequest,
  CashierStudentDto,
  ReceiptDto,
  StudentStatementDto,
} from '../types';

export const financeApi = {
  // ==========================================
  // អត្រាប្តូរប្រាក់ (Exchange Rate)
  // ==========================================
  getRate: async (): Promise<ExchangeRateDto> => {
    const response = await apiClient.get<ApiResponse<ExchangeRateDto>>('/finance/fees/rate');
    return response.data.data;
  },

  updateRate: async (usdToKhr: number): Promise<ExchangeRateDto> => {
    const response = await apiClient.put<ApiResponse<ExchangeRateDto>>('/finance/fees/rate', { usdToKhr });
    return response.data.data;
  },

  // ==========================================
  // ថ្លៃសិក្សា & សេវាកម្ម (Fee Items)
  // ==========================================
  getFeeItems: async (activeOnly?: boolean): Promise<FeeItemDto[]> => {
    const response = await apiClient.get<ApiResponse<FeeItemDto[]>>('/finance/fees/items', {
      params: { activeOnly },
    });
    return response.data.data;
  },

  getFeesForGrade: async (gradeId: number): Promise<FeeItemDto[]> => {
    const response = await apiClient.get<ApiResponse<FeeItemDto[]>>(`/finance/fees/items/grade/${gradeId}`);
    return response.data.data;
  },

  createFeeItem: async (req: CreateFeeItemRequest): Promise<FeeItemDto> => {
    const response = await apiClient.post<ApiResponse<FeeItemDto>>('/finance/fees/items', req);
    return response.data.data;
  },

  updateFeeItem: async (id: number, req: CreateFeeItemRequest): Promise<FeeItemDto> => {
    const response = await apiClient.put<ApiResponse<FeeItemDto>>(`/finance/fees/items/${id}`, req);
    return response.data.data;
  },

  deleteFeeItem: async (id: number): Promise<void> => {
    await apiClient.delete<ApiResponse<void>>(`/finance/fees/items/${id}`);
  },

  // ==========================================
  // ច្បាប់បញ្ចុះតម្លៃ (Discount Rules)
  // ==========================================
  getDiscountRules: async (activeOnly?: boolean): Promise<DiscountRuleDto[]> => {
    const response = await apiClient.get<ApiResponse<DiscountRuleDto[]>>('/finance/fees/discounts', {
      params: { activeOnly },
    });
    return response.data.data;
  },

  createDiscountRule: async (req: CreateDiscountRuleRequest): Promise<DiscountRuleDto> => {
    const response = await apiClient.post<ApiResponse<DiscountRuleDto>>('/finance/fees/discounts', req);
    return response.data.data;
  },

  updateDiscountRule: async (id: number, req: CreateDiscountRuleRequest): Promise<DiscountRuleDto> => {
    const response = await apiClient.put<ApiResponse<DiscountRuleDto>>(`/finance/fees/discounts/${id}`, req);
    return response.data.data;
  },

  deleteDiscountRule: async (id: number): Promise<void> => {
    await apiClient.delete<ApiResponse<void>>(`/finance/fees/discounts/${id}`);
  },

  // ==========================================
  // វិក្កយបត្រ (Invoices)
  // ==========================================
  getInvoices: async (params?: {
    classId?: number;
    billingMonth?: string;
    status?: string;
    overdueOnly?: boolean;
  }): Promise<InvoiceDto[]> => {
    const response = await apiClient.get<ApiResponse<InvoiceDto[]>>('/finance/invoices', { params });
    return response.data.data;
  },

  getInvoiceById: async (id: number): Promise<InvoiceDto> => {
    const response = await apiClient.get<ApiResponse<InvoiceDto>>(`/finance/invoices/${id}`);
    return response.data.data;
  },

  getInvoicesByStudent: async (studentId: number): Promise<InvoiceDto[]> => {
    const response = await apiClient.get<ApiResponse<InvoiceDto[]>>(`/finance/invoices/student/${studentId}`);
    return response.data.data;
  },

  getOutstandingInvoices: async (studentId: number): Promise<InvoiceDto[]> => {
    const response = await apiClient.get<ApiResponse<InvoiceDto[]>>(`/finance/invoices/student/${studentId}/outstanding`);
    return response.data.data;
  },

  createInvoice: async (req: CreateInvoiceRequest): Promise<InvoiceDto> => {
    const response = await apiClient.post<ApiResponse<InvoiceDto>>('/finance/invoices', req);
    return response.data.data;
  },

  bulkGenerateInvoices: async (req: BulkGenerateInvoicesRequest): Promise<BulkGenerateInvoicesResultDto> => {
    const response = await apiClient.post<ApiResponse<BulkGenerateInvoicesResultDto>>('/finance/invoices/bulk-generate', req);
    return response.data.data;
  },

  cancelInvoice: async (id: number, req: CancelInvoiceRequest): Promise<InvoiceDto> => {
    const response = await apiClient.post<ApiResponse<InvoiceDto>>(`/finance/invoices/${id}/cancel`, req);
    return response.data.data;
  },

  // ==========================================
  // ការទូទាត់ប្រាក់ & Cashier (Payments)
  // ==========================================
  getCashierStudent: async (query: string): Promise<CashierStudentDto> => {
    const response = await apiClient.get<ApiResponse<CashierStudentDto>>('/finance/payments/cashier/search', {
      params: { query },
    });
    return response.data.data;
  },

  processPayment: async (req: CreatePaymentRequest): Promise<ReceiptDto> => {
    const response = await apiClient.post<ApiResponse<ReceiptDto>>('/finance/payments', req);
    return response.data.data;
  },

  getReceipt: async (receiptNo: string): Promise<ReceiptDto> => {
    const response = await apiClient.get<ApiResponse<ReceiptDto>>(`/finance/payments/receipts/${receiptNo}`);
    return response.data.data;
  },

  getAllPayments: async (): Promise<PaymentDto[]> => {
    const response = await apiClient.get<ApiResponse<PaymentDto[]>>('/finance/payments');
    return response.data.data;
  },

  getStudentStatement: async (studentId: number): Promise<StudentStatementDto> => {
    const response = await apiClient.get<ApiResponse<StudentStatementDto>>(`/finance/payments/statement/${studentId}`);
    return response.data.data;
  },
};
