import { apiClient } from './client';
import {
  ApiResponse,
  ExpenseDto,
  CreateExpenseRequest,
  IncomeExpenseReportDto,
} from '../types';

export const reportsApi = {
  // Expenses
  getExpenses: async (branchId?: number): Promise<ExpenseDto[]> => {
    const res = await apiClient.get<ApiResponse<ExpenseDto[]>>('/finance/expenses', {
      params: { branchId },
    });
    return res.data.data;
  },

  createExpense: async (req: CreateExpenseRequest, branchId?: number): Promise<ExpenseDto> => {
    const res = await apiClient.post<ApiResponse<ExpenseDto>>('/finance/expenses', req, {
      params: { branchId },
    });
    return res.data.data;
  },

  deleteExpense: async (id: number): Promise<void> => {
    await apiClient.delete<ApiResponse<void>>(`/finance/expenses/${id}`);
  },

  // Financial Reports
  getIncomeExpenseReport: async (
    startDate?: string,
    endDate?: string,
    periodType: string = 'CUSTOM',
    branchId?: number
  ): Promise<IncomeExpenseReportDto> => {
    const res = await apiClient.get<ApiResponse<IncomeExpenseReportDto>>('/finance/reports/income-expense', {
      params: {
        startDate,
        endDate,
        periodType,
        branchId,
      },
    });
    return res.data.data;
  },
};
