import React, { useState, useEffect } from 'react';
import {
  TrendingUp,
  DollarSign,
  ShoppingCart,
  CreditCard,
  Calendar,
  Download,
  Printer,
  RefreshCw,
  PieChart,
  BarChart3,
  CheckCircle,
  AlertCircle,
  FileText,
  Filter,
} from 'lucide-react';
import { reportsApi } from '../../api/reports';
import { IncomeExpenseReportDto, ExpenseDto } from '../../types';

export const FinancialReportsPage: React.FC = () => {
  const [periodPreset, setPeriodPreset] = useState<'TODAY' | 'THIS_MONTH' | 'THIS_YEAR' | 'CUSTOM'>('THIS_MONTH');
  
  // Default to current month
  const today = new Date();
  const firstDayOfMonth = new Date(today.getFullYear(), today.getMonth(), 1).toISOString().split('T')[0];
  const todayStr = today.toISOString().split('T')[0];

  const [startDate, setStartDate] = useState<string>(firstDayOfMonth);
  const [endDate, setEndDate] = useState<string>(todayStr);
  const [loading, setLoading] = useState<boolean>(false);
  const [report, setReport] = useState<IncomeExpenseReportDto | null>(null);
  const [expenses, setExpenses] = useState<ExpenseDto[]>([]);
  const [activeTab, setActiveTab] = useState<'SUMMARY' | 'CATEGORIES' | 'EXPENSE_LIST'>('SUMMARY');
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  // Apply Preset dates
  const handlePresetChange = (preset: 'TODAY' | 'THIS_MONTH' | 'THIS_YEAR' | 'CUSTOM') => {
    setPeriodPreset(preset);
    const now = new Date();
    if (preset === 'TODAY') {
      const d = now.toISOString().split('T')[0];
      setStartDate(d);
      setEndDate(d);
    } else if (preset === 'THIS_MONTH') {
      const start = new Date(now.getFullYear(), now.getMonth(), 1).toISOString().split('T')[0];
      const end = now.toISOString().split('T')[0];
      setStartDate(start);
      setEndDate(end);
    } else if (preset === 'THIS_YEAR') {
      const start = new Date(now.getFullYear(), 0, 1).toISOString().split('T')[0];
      const end = now.toISOString().split('T')[0];
      setStartDate(start);
      setEndDate(end);
    }
  };

  const fetchReportData = async () => {
    setLoading(true);
    setErrorMsg(null);
    try {
      const [reportData, expensesData] = await Promise.all([
        reportsApi.getIncomeExpenseReport(startDate, endDate, periodPreset),
        reportsApi.getExpenses(),
      ]);
      setReport(reportData);
      setExpenses(expensesData);
    } catch (err: any) {
      console.error('Failed to load financial report', err);
      setErrorMsg(err.response?.data?.message || 'មិនអាចទាញទិន្នន័យរបាយការណ៍ហិរញ្ញវត្ថុបានទេ');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchReportData();
  }, [startDate, endDate]);

  const handlePrint = () => {
    window.print();
  };

  const handleExportCsv = () => {
    if (!report) return;
    const rows = [
      ['កាលបរិច្ឆេទ', 'ថ្លៃសិក្សា & សេវា ($)', 'ការលក់ POS ($)', 'ចំណូលសរុប ($)', 'ចំណាយ ($)', 'ចំណេញសុទ្ធ ($)'],
      ...(report.trendData || []).map((t) => [
        t.label,
        t.tuitionIncome.toFixed(2),
        t.posIncome.toFixed(2),
        t.totalIncome.toFixed(2),
        t.expense.toFixed(2),
        t.netProfit.toFixed(2),
      ]),
      ['សរុបរួម', report.totalTuitionIncome.toFixed(2), report.totalPosIncome.toFixed(2), report.totalIncome.toFixed(2), report.totalExpense.toFixed(2), report.netProfit.toFixed(2)],
    ];

    const csvContent = 'data:text/csv;charset=utf-8,\uFEFF' + rows.map((e) => e.join(',')).join('\n');
    const encodedUri = encodeURI(csvContent);
    const link = document.createElement('a');
    link.setAttribute('href', encodedUri);
    link.setAttribute('download', `Income_Expense_Report_${startDate}_${endDate}.csv`);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  };

  // Profit Margin calculation
  const profitMargin = report && report.totalIncome > 0
    ? ((report.netProfit / report.totalIncome) * 100).toFixed(1)
    : '0.0';

  return (
    <div className="space-y-6 font-khmer pb-12">
      {/* Top Header with Actions */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 bg-white dark:bg-gray-800 p-5 rounded-2xl shadow-sm border border-gray-100 dark:border-gray-700">
        <div>
          <h1 className="text-2xl font-bold text-gray-900 dark:text-white flex items-center gap-3">
            <span className="p-2.5 bg-emerald-50 dark:bg-emerald-950/60 text-emerald-600 dark:text-emerald-400 rounded-xl">
              <TrendingUp className="w-6 h-6" />
            </span>
            របាយការណ៍ចំណូល-ចំណាយ (Financial Reports)
          </h1>
          <p className="text-sm text-gray-500 dark:text-gray-400 mt-1">
            សរុបប្រាក់ចំណូល (ថ្លៃសិក្សា + សេវាកម្ម + ការលក់ POS) និងប្រាក់ចំណាយសាលារៀន
          </p>
        </div>

        <div className="flex items-center gap-2 flex-wrap">
          <button
            onClick={fetchReportData}
            disabled={loading}
            className="px-3.5 py-2 text-sm bg-gray-100 dark:bg-gray-700 hover:bg-gray-200 dark:hover:bg-gray-600 text-gray-700 dark:text-gray-200 rounded-xl flex items-center gap-2 transition"
            title="ទាញទិន្នន័យឡើងវិញ"
          >
            <RefreshCw className={`w-4 h-4 ${loading ? 'animate-spin' : ''}`} />
            <span>ផ្ទុកឡើងវិញ</span>
          </button>
          <button
            onClick={handleExportCsv}
            disabled={!report}
            className="px-3.5 py-2 text-sm bg-blue-50 dark:bg-blue-950/60 hover:bg-blue-100 dark:hover:bg-blue-900/40 text-blue-600 dark:text-blue-400 border border-blue-200 dark:border-blue-800 rounded-xl flex items-center gap-2 transition"
          >
            <Download className="w-4 h-4" />
            <span>ទាញយក CSV</span>
          </button>
          <button
            onClick={handlePrint}
            className="px-4 py-2 text-sm bg-emerald-600 hover:bg-emerald-700 text-white rounded-xl shadow-sm flex items-center gap-2 transition"
          >
            <Printer className="w-4 h-4" />
            <span>បោះពុម្ពរបាយការណ៍</span>
          </button>
        </div>
      </div>

      {/* Filter Bar */}
      <div className="bg-white dark:bg-gray-800 p-4 rounded-2xl shadow-sm border border-gray-100 dark:border-gray-700 flex flex-col md:flex-row items-center justify-between gap-4">
        {/* Preset Buttons */}
        <div className="flex items-center gap-1.5 p-1 bg-gray-100 dark:bg-gray-700/60 rounded-xl text-sm w-full md:w-auto">
          <button
            onClick={() => handlePresetChange('TODAY')}
            className={`flex-1 md:flex-none px-3 py-1.5 rounded-lg transition ${
              periodPreset === 'TODAY'
                ? 'bg-white dark:bg-gray-800 text-emerald-600 dark:text-emerald-400 font-semibold shadow-sm'
                : 'text-gray-600 dark:text-gray-300 hover:text-gray-900'
            }`}
          >
            ថ្ងៃនេះ
          </button>
          <button
            onClick={() => handlePresetChange('THIS_MONTH')}
            className={`flex-1 md:flex-none px-3 py-1.5 rounded-lg transition ${
              periodPreset === 'THIS_MONTH'
                ? 'bg-white dark:bg-gray-800 text-emerald-600 dark:text-emerald-400 font-semibold shadow-sm'
                : 'text-gray-600 dark:text-gray-300 hover:text-gray-900'
            }`}
          >
            ខែនេះ
          </button>
          <button
            onClick={() => handlePresetChange('THIS_YEAR')}
            className={`flex-1 md:flex-none px-3 py-1.5 rounded-lg transition ${
              periodPreset === 'THIS_YEAR'
                ? 'bg-white dark:bg-gray-800 text-emerald-600 dark:text-emerald-400 font-semibold shadow-sm'
                : 'text-gray-600 dark:text-gray-300 hover:text-gray-900'
            }`}
          >
            ឆ្នាំនេះ
          </button>
          <button
            onClick={() => handlePresetChange('CUSTOM')}
            className={`flex-1 md:flex-none px-3 py-1.5 rounded-lg transition ${
              periodPreset === 'CUSTOM'
                ? 'bg-white dark:bg-gray-800 text-emerald-600 dark:text-emerald-400 font-semibold shadow-sm'
                : 'text-gray-600 dark:text-gray-300 hover:text-gray-900'
            }`}
          >
            កំណត់ដោយខ្លួនឯង
          </button>
        </div>

        {/* Date Inputs */}
        <div className="flex items-center gap-3 w-full md:w-auto justify-end">
          <div className="flex items-center gap-2">
            <span className="text-xs text-gray-500 dark:text-gray-400">ពីថ្ងៃ:</span>
            <input
              type="date"
              value={startDate}
              onChange={(e) => {
                setStartDate(e.target.value);
                setPeriodPreset('CUSTOM');
              }}
              className="px-3 py-1.5 border border-gray-300 dark:border-gray-600 rounded-xl bg-white dark:bg-gray-700 text-gray-800 dark:text-gray-200 text-sm focus:ring-2 focus:ring-emerald-500 outline-none"
            />
          </div>
          <span className="text-gray-400">→</span>
          <div className="flex items-center gap-2">
            <span className="text-xs text-gray-500 dark:text-gray-400">ដល់:</span>
            <input
              type="date"
              value={endDate}
              onChange={(e) => {
                setEndDate(e.target.value);
                setPeriodPreset('CUSTOM');
              }}
              className="px-3 py-1.5 border border-gray-300 dark:border-gray-600 rounded-xl bg-white dark:bg-gray-700 text-gray-800 dark:text-gray-200 text-sm focus:ring-2 focus:ring-emerald-500 outline-none"
            />
          </div>
        </div>
      </div>

      {errorMsg && (
        <div className="p-4 bg-red-50 dark:bg-red-950/50 border border-red-200 dark:border-red-800 rounded-xl flex items-center gap-3 text-red-700 dark:text-red-300">
          <AlertCircle className="w-5 h-5 flex-shrink-0" />
          <span>{errorMsg}</span>
        </div>
      )}

      {/* KPI Cards Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        {/* Total Income */}
        <div className="bg-white dark:bg-gray-800 p-5 rounded-2xl shadow-sm border border-emerald-100 dark:border-emerald-950">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-emerald-600 dark:text-emerald-400 uppercase tracking-wider">
              ចំណូលសរុប (Total Income)
            </span>
            <span className="p-2 bg-emerald-50 dark:bg-emerald-950/60 text-emerald-600 rounded-xl">
              <DollarSign className="w-5 h-5" />
            </span>
          </div>
          <div className="mt-3">
            <div className="text-2xl font-bold text-gray-900 dark:text-white">
              ${(report?.totalIncome || 0).toFixed(2)}
            </div>
            <div className="mt-1 flex items-center justify-between text-xs text-gray-500 dark:text-gray-400">
              <span>ថ្លៃសិក្សា: ${(report?.totalTuitionIncome || 0).toFixed(2)}</span>
              <span>POS: ${(report?.totalPosIncome || 0).toFixed(2)}</span>
            </div>
          </div>
        </div>

        {/* Total Expense */}
        <div className="bg-white dark:bg-gray-800 p-5 rounded-2xl shadow-sm border border-red-100 dark:border-red-950">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-red-600 dark:text-red-400 uppercase tracking-wider">
              ចំណាយសរុប (Total Expense)
            </span>
            <span className="p-2 bg-red-50 dark:bg-red-950/60 text-red-600 rounded-xl">
              <CreditCard className="w-5 h-5" />
            </span>
          </div>
          <div className="mt-3">
            <div className="text-2xl font-bold text-red-600 dark:text-red-400">
              ${(report?.totalExpense || 0).toFixed(2)}
            </div>
            <div className="mt-1 text-xs text-gray-500 dark:text-gray-400">
              ចំនួនប័ណ្ណចំណាយ: {report?.totalExpenseCount || 0} ប័ណ្ណ
            </div>
          </div>
        </div>

        {/* Net Profit */}
        <div className="bg-white dark:bg-gray-800 p-5 rounded-2xl shadow-sm border border-blue-100 dark:border-blue-950">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-blue-600 dark:text-blue-400 uppercase tracking-wider">
              ចំណេញសុទ្ធ (Net Profit)
            </span>
            <span className="p-2 bg-blue-50 dark:bg-blue-950/60 text-blue-600 rounded-xl">
              <TrendingUp className="w-5 h-5" />
            </span>
          </div>
          <div className="mt-3">
            <div className={`text-2xl font-bold ${(report?.netProfit || 0) >= 0 ? 'text-emerald-600 dark:text-emerald-400' : 'text-red-600 dark:text-red-400'}`}>
              ${(report?.netProfit || 0).toFixed(2)}
            </div>
            <div className="mt-1 flex items-center justify-between text-xs text-gray-500 dark:text-gray-400">
              <span>អត្រាចំណេញ (Margin):</span>
              <span className={`font-semibold ${(report?.netProfit || 0) >= 0 ? 'text-emerald-600' : 'text-red-600'}`}>
                {profitMargin}%
              </span>
            </div>
          </div>
        </div>

        {/* Total Transactions */}
        <div className="bg-white dark:bg-gray-800 p-5 rounded-2xl shadow-sm border border-purple-100 dark:border-purple-950">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-purple-600 dark:text-purple-400 uppercase tracking-wider">
              ប្រតិបត្តិការសរុប (Transactions)
            </span>
            <span className="p-2 bg-purple-50 dark:bg-purple-950/60 text-purple-600 rounded-xl">
              <ShoppingCart className="w-5 h-5" />
            </span>
          </div>
          <div className="mt-3">
            <div className="text-2xl font-bold text-gray-900 dark:text-white">
              {(report?.totalTuitionTransactions || 0) + (report?.totalPosSalesCount || 0) + (report?.totalExpenseCount || 0)}
            </div>
            <div className="mt-1 flex items-center justify-between text-xs text-gray-500 dark:text-gray-400">
              <span>ទូទាត់: {report?.totalTuitionTransactions || 0}</span>
              <span>POS: {report?.totalPosSalesCount || 0}</span>
            </div>
          </div>
        </div>
      </div>

      {/* Visual Chart / Breakdown Section */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Trend Bar Chart Visualization (Left 2 cols) */}
        <div className="lg:col-span-2 bg-white dark:bg-gray-800 p-5 rounded-2xl shadow-sm border border-gray-100 dark:border-gray-700">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-base font-bold text-gray-900 dark:text-white flex items-center gap-2">
              <BarChart3 className="w-5 h-5 text-emerald-600" />
              និន្នាការចំណូល-ចំណាយតាមកាលបរិច្ឆេទ (Daily Income vs Expense Trend)
            </h2>
            <div className="flex items-center gap-3 text-xs text-gray-600 dark:text-gray-300">
              <span className="flex items-center gap-1.5">
                <span className="w-3 h-3 bg-emerald-500 rounded-sm"></span> ចំណូល
              </span>
              <span className="flex items-center gap-1.5">
                <span className="w-3 h-3 bg-red-500 rounded-sm"></span> ចំណាយ
              </span>
              <span className="flex items-center gap-1.5">
                <span className="w-3 h-3 bg-blue-500 rounded-sm"></span> ចំណេញសុទ្ធ
              </span>
            </div>
          </div>

          {/* Simple Visual Bar Columns */}
          <div className="h-64 flex items-end gap-2 pt-6 pb-2 overflow-x-auto border-b border-gray-200 dark:border-gray-700">
            {report?.trendData && report.trendData.length > 0 ? (
              report.trendData.map((item, idx) => {
                const maxVal = Math.max(
                  ...report.trendData.map((t) => Math.max(t.totalIncome, t.expense, 1))
                );
                const incomeHeight = Math.max(4, Math.round((item.totalIncome / maxVal) * 100));
                const expenseHeight = Math.max(4, Math.round((item.expense / maxVal) * 100));

                return (
                  <div key={idx} className="flex-1 min-w-[36px] flex flex-col items-center gap-1 group relative">
                    {/* Tooltip */}
                    <div className="absolute -top-16 bg-gray-900 text-white text-[10px] p-2 rounded-lg opacity-0 group-hover:opacity-100 transition pointer-events-none z-10 whitespace-nowrap shadow-lg">
                      <div className="font-bold">{item.label}</div>
                      <div className="text-emerald-400">ចំណូល: ${item.totalIncome.toFixed(2)}</div>
                      <div className="text-red-400">ចំណាយ: ${item.expense.toFixed(2)}</div>
                      <div className="text-blue-400">សុទ្ធ: ${item.netProfit.toFixed(2)}</div>
                    </div>

                    <div className="w-full flex items-end justify-center gap-0.5 h-44">
                      <div
                        style={{ height: `${incomeHeight}%` }}
                        className="w-1/2 bg-emerald-500 hover:bg-emerald-600 rounded-t-sm transition-all"
                        title={`ចំណូល: $${item.totalIncome}`}
                      ></div>
                      <div
                        style={{ height: `${expenseHeight}%` }}
                        className="w-1/2 bg-red-400 hover:bg-red-500 rounded-t-sm transition-all"
                        title={`ចំណាយ: $${item.expense}`}
                      ></div>
                    </div>
                    <span className="text-[10px] text-gray-500 dark:text-gray-400 truncate w-full text-center">
                      {item.label.split('-').slice(1).join('/')}
                    </span>
                  </div>
                );
              })
            ) : (
              <div className="w-full h-full flex items-center justify-center text-sm text-gray-400">
                គ្មានទិន្នន័យក្នុងចន្លោះកាលបរិច្ឆេទនេះទេ
              </div>
            )}
          </div>
        </div>

        {/* Expense Category Breakdown (Right 1 col) */}
        <div className="bg-white dark:bg-gray-800 p-5 rounded-2xl shadow-sm border border-gray-100 dark:border-gray-700">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-base font-bold text-gray-900 dark:text-white flex items-center gap-2">
              <PieChart className="w-5 h-5 text-red-500" />
              ចំណាត់ថ្នាក់ចំណាយ (Expenses by Category)
            </h2>
          </div>

          <div className="space-y-3.5">
            {report?.categoryExpenses && report.categoryExpenses.length > 0 ? (
              report.categoryExpenses.map((cat, idx) => (
                <div key={idx} className="space-y-1">
                  <div className="flex justify-between text-xs">
                    <span className="font-medium text-gray-700 dark:text-gray-300">{cat.categoryNameKm}</span>
                    <span className="font-semibold text-gray-900 dark:text-white">
                      ${cat.amount.toFixed(2)} ({cat.percentage}%)
                    </span>
                  </div>
                  <div className="w-full bg-gray-100 dark:bg-gray-700 h-2 rounded-full overflow-hidden">
                    <div
                      className="bg-red-500 h-full rounded-full transition-all duration-500"
                      style={{ width: `${Math.min(100, Math.max(5, cat.percentage))}%` }}
                    ></div>
                  </div>
                </div>
              ))
            ) : (
              <div className="py-12 text-center text-sm text-gray-400">
                គ្មានការកត់ត្រាចំណាយក្នុងកាលបរិច្ឆេទនេះទេ
              </div>
            )}
          </div>
        </div>
      </div>

      {/* Tabs and Data Tables */}
      <div className="bg-white dark:bg-gray-800 rounded-2xl shadow-sm border border-gray-100 dark:border-gray-700 overflow-hidden">
        <div className="border-b border-gray-200 dark:border-gray-700 flex items-center px-4">
          <button
            onClick={() => setActiveTab('SUMMARY')}
            className={`py-3.5 px-4 font-semibold text-sm border-b-2 transition ${
              activeTab === 'SUMMARY'
                ? 'border-emerald-600 text-emerald-600 dark:text-emerald-400'
                : 'border-transparent text-gray-500 hover:text-gray-700 dark:text-gray-400'
            }`}
          >
            តារាងសង្ខេបប្រចាំថ្ងៃ (Daily Summary Table)
          </button>
          <button
            onClick={() => setActiveTab('CATEGORIES')}
            className={`py-3.5 px-4 font-semibold text-sm border-b-2 transition ${
              activeTab === 'CATEGORIES'
                ? 'border-emerald-600 text-emerald-600 dark:text-emerald-400'
                : 'border-transparent text-gray-500 hover:text-gray-700 dark:text-gray-400'
            }`}
          >
            ចំណាត់ថ្នាក់ចំណាយ (Expense Categories)
          </button>
          <button
            onClick={() => setActiveTab('EXPENSE_LIST')}
            className={`py-3.5 px-4 font-semibold text-sm border-b-2 transition ${
              activeTab === 'EXPENSE_LIST'
                ? 'border-emerald-600 text-emerald-600 dark:text-emerald-400'
                : 'border-transparent text-gray-500 hover:text-gray-700 dark:text-gray-400'
            }`}
          >
            បញ្ជីប័ណ្ណចំណាយលម្អិត (Expense Vouchers List)
          </button>
        </div>

        {/* Tab 1: Daily Summary Table */}
        {activeTab === 'SUMMARY' && (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="bg-gray-50 dark:bg-gray-700/50 text-gray-600 dark:text-gray-300 text-xs">
                <tr>
                  <th className="py-3 px-4">កាលបរិច្ឆេទ (Date)</th>
                  <th className="py-3 px-4 text-right">ថ្លៃសិក្សា & សេវា ($)</th>
                  <th className="py-3 px-4 text-right">ការលក់ POS ($)</th>
                  <th className="py-3 px-4 text-right">ចំណូលសរុប ($)</th>
                  <th className="py-3 px-4 text-right">ចំណាយសរុប ($)</th>
                  <th className="py-3 px-4 text-right">ចំណេញសុទ្ធ ($)</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100 dark:divide-gray-700">
                {report?.trendData && report.trendData.length > 0 ? (
                  report.trendData.map((row, idx) => (
                    <tr key={idx} className="hover:bg-gray-50 dark:hover:bg-gray-700/30">
                      <td className="py-3 px-4 font-medium text-gray-800 dark:text-gray-200">{row.label}</td>
                      <td className="py-3 px-4 text-right text-gray-700 dark:text-gray-300">
                        ${row.tuitionIncome.toFixed(2)}
                      </td>
                      <td className="py-3 px-4 text-right text-gray-700 dark:text-gray-300">
                        ${row.posIncome.toFixed(2)}
                      </td>
                      <td className="py-3 px-4 text-right font-semibold text-emerald-600 dark:text-emerald-400">
                        ${row.totalIncome.toFixed(2)}
                      </td>
                      <td className="py-3 px-4 text-right font-semibold text-red-600 dark:text-red-400">
                        ${row.expense.toFixed(2)}
                      </td>
                      <td
                        className={`py-3 px-4 text-right font-bold ${
                          row.netProfit >= 0 ? 'text-emerald-600 dark:text-emerald-400' : 'text-red-600 dark:text-red-400'
                        }`}
                      >
                        ${row.netProfit.toFixed(2)}
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan={6} className="py-8 text-center text-gray-400">
                      គ្មានទិន្នន័យ
                    </td>
                  </tr>
                )}
              </tbody>
              {report && (
                <tfoot className="bg-gray-50 dark:bg-gray-800 font-bold border-t-2 border-gray-300 dark:border-gray-600">
                  <tr>
                    <td className="py-3 px-4 text-gray-900 dark:text-white">សរុបរួម</td>
                    <td className="py-3 px-4 text-right text-gray-900 dark:text-white">
                      ${report.totalTuitionIncome.toFixed(2)}
                    </td>
                    <td className="py-3 px-4 text-right text-gray-900 dark:text-white">
                      ${report.totalPosIncome.toFixed(2)}
                    </td>
                    <td className="py-3 px-4 text-right text-emerald-600">
                      ${report.totalIncome.toFixed(2)}
                    </td>
                    <td className="py-3 px-4 text-right text-red-600">
                      ${report.totalExpense.toFixed(2)}
                    </td>
                    <td
                      className={`py-3 px-4 text-right ${
                        report.netProfit >= 0 ? 'text-emerald-600' : 'text-red-600'
                      }`}
                    >
                      ${report.netProfit.toFixed(2)}
                    </td>
                  </tr>
                </tfoot>
              )}
            </table>
          </div>
        )}

        {/* Tab 2: Expense Categories */}
        {activeTab === 'CATEGORIES' && (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="bg-gray-50 dark:bg-gray-700/50 text-gray-600 dark:text-gray-300 text-xs">
                <tr>
                  <th className="py-3 px-4">កូដចំណាត់ថ្នាក់ (Category Code)</th>
                  <th className="py-3 px-4">ឈ្មោះចំណាត់ថ្នាក់ (Category Name)</th>
                  <th className="py-3 px-4 text-right">ទឹកប្រាក់សរុប ($)</th>
                  <th className="py-3 px-4 text-right">ភាគរយ (%)</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100 dark:divide-gray-700">
                {report?.categoryExpenses && report.categoryExpenses.length > 0 ? (
                  report.categoryExpenses.map((c, idx) => (
                    <tr key={idx} className="hover:bg-gray-50 dark:hover:bg-gray-700/30">
                      <td className="py-3 px-4 font-mono text-xs text-gray-500">{c.category}</td>
                      <td className="py-3 px-4 font-medium text-gray-800 dark:text-gray-200">{c.categoryNameKm}</td>
                      <td className="py-3 px-4 text-right font-semibold text-red-600">${c.amount.toFixed(2)}</td>
                      <td className="py-3 px-4 text-right font-bold text-gray-700 dark:text-gray-300">
                        {c.percentage}%
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan={4} className="py-8 text-center text-gray-400">
                      គ្មានទិន្នន័យចំណាត់ថ្នាក់ចំណាយ
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        )}

        {/* Tab 3: Detailed Expense Vouchers List */}
        {activeTab === 'EXPENSE_LIST' && (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="bg-gray-50 dark:bg-gray-700/50 text-gray-600 dark:text-gray-300 text-xs">
                <tr>
                  <th className="py-3 px-4">លេខប័ណ្ណ (Voucher No)</th>
                  <th className="py-3 px-4">កាលបរិច្ឆេទ</th>
                  <th className="py-3 px-4">ចំណាត់ថ្នាក់</th>
                  <th className="py-3 px-4">ពិពណ៌នា</th>
                  <th className="py-3 px-4 text-right">ចំនួនទឹកប្រាក់</th>
                  <th className="py-3 px-4">អនុម័តដោយ</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100 dark:divide-gray-700">
                {expenses.length > 0 ? (
                  expenses.map((exp) => (
                    <tr key={exp.id} className="hover:bg-gray-50 dark:hover:bg-gray-700/30">
                      <td className="py-3 px-4 font-mono text-xs font-semibold text-emerald-600 dark:text-emerald-400">
                        {exp.expenseNo}
                      </td>
                      <td className="py-3 px-4 text-gray-600 dark:text-gray-300">{exp.expenseDate}</td>
                      <td className="py-3 px-4">
                        <span className="px-2 py-0.5 bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-200 text-xs rounded-md">
                          {exp.categoryNameKm || exp.category}
                        </span>
                      </td>
                      <td className="py-3 px-4 text-gray-700 dark:text-gray-300 max-w-xs truncate">
                        {exp.description}
                      </td>
                      <td className="py-3 px-4 text-right font-bold text-red-600 dark:text-red-400">
                        ${exp.amount.toFixed(2)}
                      </td>
                      <td className="py-3 px-4 text-xs text-gray-500 dark:text-gray-400">
                        {exp.approvedBy || '-'}
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan={6} className="py-8 text-center text-gray-400">
                      គ្មានប័ណ្ណចំណាយ
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Printable Khmer Official Report Template (Visible only when printing) */}
      <div className="hidden print:block font-khmer p-6 text-black bg-white">
        <div className="text-center mb-6">
          <p className="font-bold text-sm">ព្រះរាជាណាចក្រកម្ពុជា</p>
          <p className="font-bold text-sm">ជាតិ សាសនា ព្រះមហាក្សត្រ</p>
          <div className="w-24 h-0.5 bg-black mx-auto my-2"></div>
          <h2 className="text-xl font-bold mt-4">របាយការណ៍ចំណូល-ចំណាយសាលារៀន</h2>
          <p className="text-xs text-gray-600 mt-1">
            គិតចាប់ពីថ្ងៃទី: {startDate} ដល់ថ្ងៃទី: {endDate}
          </p>
        </div>

        {/* Summary Table for Print */}
        <div className="mb-6">
          <table className="w-full border-collapse border border-black text-xs">
            <thead>
              <tr className="bg-gray-100">
                <th className="border border-black p-2 text-left">បរិយាយ (Description)</th>
                <th className="border border-black p-2 text-right">ចំនួនទឹកប្រាក់ ($)</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td className="border border-black p-2">១. ចំណូលពីថ្លៃសិក្សា & សេវាកម្មសាលា (Tuition & Services)</td>
                <td className="border border-black p-2 text-right">${(report?.totalTuitionIncome || 0).toFixed(2)}</td>
              </tr>
              <tr>
                <td className="border border-black p-2">២. ចំណូលពីការលក់តាមហាងទំនិញ POS (POS Store Sales)</td>
                <td className="border border-black p-2 text-right">${(report?.totalPosIncome || 0).toFixed(2)}</td>
              </tr>
              <tr className="font-bold bg-gray-50">
                <td className="border border-black p-2">សរុបប្រាក់ចំណូលរួម (Total Revenue)</td>
                <td className="border border-black p-2 text-right">${(report?.totalIncome || 0).toFixed(2)}</td>
              </tr>
              <tr>
                <td className="border border-black p-2">៣. ប្រាក់ចំណាយប្រតិបត្តិការសរុប (Total Operating Expenses)</td>
                <td className="border border-black p-2 text-right font-bold text-red-600">${(report?.totalExpense || 0).toFixed(2)}</td>
              </tr>
              <tr className="font-bold bg-gray-200">
                <td className="border border-black p-2">ចំណេញសុទ្ធ / លទ្ធផលហិរញ្ញវត្ថុ (Net Profit / Margin: {profitMargin}%)</td>
                <td className="border border-black p-2 text-right">${(report?.netProfit || 0).toFixed(2)}</td>
              </tr>
            </tbody>
          </table>
        </div>

        {/* Signatures */}
        <div className="grid grid-cols-3 text-center mt-12 text-xs pt-8">
          <div>
            <p className="font-bold">អ្នករៀបចំ</p>
            <p className="mt-16">(ហត្ថលេខា & ឈ្មោះ)</p>
          </div>
          <div>
            <p className="font-bold">ប្រធានគណនេយ្យ</p>
            <p className="mt-16">(ហត្ថលេខា & ឈ្មោះ)</p>
          </div>
          <div>
            <p className="font-bold">នាយកសាលា / គណៈគ្រប់គ្រង</p>
            <p className="mt-16">(ហត្ថលេខា & ត្រា)</p>
          </div>
        </div>
      </div>
    </div>
  );
};
export default FinancialReportsPage;
