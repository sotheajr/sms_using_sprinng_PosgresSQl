import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  DollarSign,
  Search,
  CheckCircle2,
  AlertCircle,
  Receipt,
  Printer,
  Calendar,
  CreditCard,
  Building,
  User,
  ArrowRight,
  Clock,
  RefreshCw,
  FileText,
  TrendingDown,
  X,
  ExternalLink,
} from 'lucide-react';
import { financeApi } from '../../api/finance';
import {
  CashierStudentDto,
  InvoiceDto,
  PaymentDto,
  ReceiptDto,
  StudentStatementDto,
  CreatePaymentRequest,
} from '../../types';
import { ReceiptModal } from '../../components/finance/ReceiptModal';

export const PaymentsPage: React.FC = () => {
  const queryClient = useQueryClient();

  // Active Tab: 'cashier' | 'overdue' | 'history' | 'statement'
  const [activeTab, setActiveTab] = useState<'cashier' | 'overdue' | 'history' | 'statement'>('cashier');

  // Notification Banner
  const [notification, setNotification] = useState<{ type: 'success' | 'error'; message: string } | null>(null);

  // Receipt Modal State
  const [selectedReceipt, setSelectedReceipt] = useState<ReceiptDto | null>(null);

  // --------------------------------------------------------------------------
  // Exchange Rate Query
  // --------------------------------------------------------------------------
  const { data: exchangeRate } = useQuery({
    queryKey: ['finance', 'rate'],
    queryFn: () => financeApi.getRate(),
  });
  const rateValue = exchangeRate?.usdToKhr || 4100;

  // --------------------------------------------------------------------------
  // TAB 1: POS / Cashier State & Queries
  // --------------------------------------------------------------------------
  const [searchQuery, setSearchQuery] = useState<string>('STU-2026-0001');
  const [searchedStudent, setSearchedStudent] = useState<CashierStudentDto | null>(null);
  const [isSearching, setIsSearching] = useState<boolean>(false);

  // Payment Form Modal State
  const [showPayModal, setShowPayModal] = useState<boolean>(false);
  const [payingInvoice, setPayingInvoice] = useState<InvoiceDto | null>(null);
  const [payAmount, setPayAmount] = useState<number>(0);
  const [payMethod, setPayMethod] = useState<'CASH' | 'BANK' | 'QR'>('CASH');
  const [payNote, setPayNote] = useState<string>('');
  const [payValidationError, setPayValidationError] = useState<string | null>(null);

  // Search Cashier Student
  const handleSearchStudent = async (queryToSearch?: string) => {
    const q = (queryToSearch || searchQuery).trim();
    if (!q) {
      setNotification({ type: 'error', message: 'សូមបញ្ចូលអត្តលេខសិស្ស ឬ ឈ្មោះសិស្សដើម្បីស្វែងរក' });
      return;
    }
    setIsSearching(true);
    setNotification(null);
    try {
      const student = await financeApi.getCashierStudent(q);
      setSearchedStudent(student);
    } catch (err: any) {
      setSearchedStudent(null);
      setNotification({
        type: 'error',
        message: err.response?.data?.messageKh || 'មិនអាចស្វែងរកសិស្សបានទេ សូមពិនិត្យអត្តលេខឡើងវិញ',
      });
    } finally {
      setIsSearching(false);
    }
  };

  // Open Payment Modal
  const openPaymentModal = (invoice: InvoiceDto) => {
    setPayingInvoice(invoice);
    setPayAmount(invoice.balanceAmount); // default to full remaining balance
    setPayMethod('CASH');
    setPayNote('');
    setPayValidationError(null);
    setShowPayModal(true);
  };

  // Payment Validation & Amount Change
  const handleAmountChange = (val: number) => {
    setPayAmount(val);
    if (!payingInvoice) return;
    if (val <= 0) {
      setPayValidationError('ចំនួនទឹកប្រាក់បង់ត្រូវតែធំជាង 0');
    } else if (val > payingInvoice.balanceAmount) {
      setPayValidationError(`ចំនួនទឹកប្រាក់បង់ ($${val.toFixed(2)}) មិនអាចលើសពីសមតុល្យនៅខ្វះ ($${payingInvoice.balanceAmount.toFixed(2)}) ឡើយ`);
    } else {
      setPayValidationError(null);
    }
  };

  // Quick Pay Full Balance
  const handlePayFull = () => {
    if (payingInvoice) {
      setPayAmount(payingInvoice.balanceAmount);
      setPayValidationError(null);
    }
  };

  // Process Payment Mutation
  const payMutation = useMutation({
    mutationFn: (req: CreatePaymentRequest) => financeApi.processPayment(req),
    onSuccess: (receipt: ReceiptDto) => {
      setShowPayModal(false);
      setSelectedReceipt(receipt);
      setNotification({
        type: 'success',
        message: `ការទូទាត់ប្រាក់ជោគជ័យ! បង្កាន់ដៃលេខ #${receipt.receiptNo} ត្រូវបានបង្កើតឡើង។`,
      });
      // Refresh Cashier Student & Invoices & Menu counts
      if (searchedStudent) {
        handleSearchStudent(searchedStudent.studentCode);
      }
      queryClient.invalidateQueries({ queryKey: ['finance'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
    },
    onError: (err: any) => {
      setPayValidationError(err.response?.data?.messageKh || 'មានបញ្ហាក្នុងការទូទាត់ប្រាក់ សូមពិនិត្យឡើងវិញ');
    },
  });

  const handleConfirmPayment = () => {
    if (!payingInvoice) return;
    if (payAmount <= 0) {
      setPayValidationError('សូមបញ្ចូលចំនួនទឹកប្រាក់បង់ធំជាង 0');
      return;
    }
    if (payAmount > payingInvoice.balanceAmount) {
      setPayValidationError(`ចំនួនទឹកប្រាក់បង់មិនអាចលើសពីសមតុល្យនៅខ្វះ ($${payingInvoice.balanceAmount.toFixed(2)})`);
      return;
    }
    payMutation.mutate({
      invoiceId: payingInvoice.id,
      amount: payAmount,
      currency: payingInvoice.currency || 'USD',
      paymentMethod: payMethod,
      note: payNote,
    });
  };

  // --------------------------------------------------------------------------
  // TAB 2: Overdue Invoices Query
  // --------------------------------------------------------------------------
  const { data: overdueInvoices = [], isLoading: isLoadingOverdue } = useQuery({
    queryKey: ['finance', 'invoices', 'overdue'],
    queryFn: () => financeApi.getInvoices({ overdueOnly: true }),
    enabled: activeTab === 'overdue',
  });

  // Calculate days overdue
  const getDaysOverdue = (dueDateStr: string) => {
    try {
      const due = new Date(dueDateStr).getTime();
      const now = new Date().getTime();
      const diffDays = Math.ceil((now - due) / (1000 * 60 * 60 * 24));
      return diffDays > 0 ? diffDays : 0;
    } catch {
      return 0;
    }
  };

  // Go to cashier from overdue row
  const handleCashierFromOverdue = (studentCode: string) => {
    setSearchQuery(studentCode);
    setActiveTab('cashier');
    handleSearchStudent(studentCode);
  };

  // --------------------------------------------------------------------------
  // TAB 3: All Payments Query
  // --------------------------------------------------------------------------
  const { data: allPayments = [], isLoading: isLoadingPayments } = useQuery({
    queryKey: ['finance', 'payments'],
    queryFn: () => financeApi.getAllPayments(),
    enabled: activeTab === 'history',
  });

  const [paymentSearch, setPaymentSearch] = useState<string>('');
  const filteredPayments = allPayments.filter((p) => {
    if (!paymentSearch.trim()) return true;
    const term = paymentSearch.toLowerCase();
    return (
      p.receiptNo.toLowerCase().includes(term) ||
      p.invoiceNo.toLowerCase().includes(term) ||
      (p.studentNameKm && p.studentNameKm.toLowerCase().includes(term)) ||
      (p.studentCode && p.studentCode.toLowerCase().includes(term))
    );
  });

  const handleViewReceipt = async (receiptNo: string) => {
    try {
      const receipt = await financeApi.getReceipt(receiptNo);
      setSelectedReceipt(receipt);
    } catch (err: any) {
      setNotification({
        type: 'error',
        message: err.response?.data?.messageKh || 'មិនអាចទាញយកទិន្នន័យបង្កាន់ដៃបានទេ',
      });
    }
  };

  // --------------------------------------------------------------------------
  // TAB 4: Student Statement Query & State
  // --------------------------------------------------------------------------
  const [statementStudentId, setStatementStudentId] = useState<number | null>(null);
  const [statementQueryInput, setStatementQueryInput] = useState<string>('STU-2026-0001');

  const { data: studentStatement, isLoading: isLoadingStatement, refetch: refetchStatement } = useQuery({
    queryKey: ['finance', 'statement', statementStudentId],
    queryFn: () => financeApi.getStudentStatement(statementStudentId!),
    enabled: activeTab === 'statement' && statementStudentId !== null,
  });

  const handleSearchStatement = async () => {
    if (!statementQueryInput.trim()) return;
    try {
      const student = await financeApi.getCashierStudent(statementQueryInput.trim());
      setStatementStudentId(student.studentId);
    } catch (err: any) {
      setNotification({
        type: 'error',
        message: err.response?.data?.messageKh || 'រកមិនឃើញសិស្សសម្រាប់របាយការណ៍ទេ',
      });
    }
  };

  // Print Statement Helper
  const handlePrintStatement = () => {
    window.print();
  };

  return (
    <div className="space-y-6">
      {/* Top Banner & Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 bg-white p-6 rounded-2xl shadow-sm border border-gray-100">
        <div>
          <div className="flex items-center gap-3 mb-1">
            <div className="p-2.5 bg-emerald-100 text-emerald-700 rounded-xl">
              <Receipt className="w-6 h-6" />
            </div>
            <div>
              <h1 className="text-xl font-bold font-moul text-gray-800">ផ្ទាំងគិតលុយ & បង្កាន់ដៃទទួលប្រាក់</h1>
              <p className="text-sm font-khmer text-gray-500">
                ការគ្រប់គ្រងការទូទាត់ប្រាក់ វិក្កយបត្រជំពាក់ បង្កាន់ដៃផ្លូវការ និងរបាយការណ៍បង់ប្រាក់
              </p>
            </div>
          </div>
        </div>

        {/* Exchange Rate Badge */}
        <div className="flex items-center gap-2 px-4 py-2 bg-emerald-50 border border-emerald-200 rounded-xl">
          <DollarSign className="w-4 h-4 text-emerald-600" />
          <span className="text-xs font-khmer text-gray-600">អត្រាប្តូរប្រាក់បច្ចុប្បន្ន:</span>
          <span className="text-sm font-bold font-mono text-emerald-700">$1 = {rateValue.toLocaleString()} ៛</span>
        </div>
      </div>

      {/* Notification */}
      {notification && (
        <div
          className={`flex items-center justify-between p-4 rounded-xl border ${
            notification.type === 'success'
              ? 'bg-emerald-50 border-emerald-200 text-emerald-800'
              : 'bg-red-50 border-red-200 text-red-800'
          }`}
        >
          <div className="flex items-center gap-3">
            {notification.type === 'success' ? (
              <CheckCircle2 className="w-5 h-5 text-emerald-600" />
            ) : (
              <AlertCircle className="w-5 h-5 text-red-600" />
            )}
            <span className="text-sm font-khmer">{notification.message}</span>
          </div>
          <button
            onClick={() => setNotification(null)}
            className="text-gray-400 hover:text-gray-600 transition"
          >
            <X className="w-4 h-4" />
          </button>
        </div>
      )}

      {/* Navigation Tabs */}
      <div className="flex border-b border-gray-200 bg-white px-6 rounded-t-2xl shadow-sm">
        <button
          onClick={() => setActiveTab('cashier')}
          className={`py-4 px-4 font-khmer font-semibold text-sm border-b-2 transition flex items-center gap-2 ${
            activeTab === 'cashier'
              ? 'border-emerald-600 text-emerald-700'
              : 'border-transparent text-gray-500 hover:text-gray-700'
          }`}
        >
          <Receipt className="w-4 h-4" />
          <span>ផ្ទាំងគិតលុយ (POS / Cashier)</span>
        </button>

        <button
          onClick={() => setActiveTab('overdue')}
          className={`py-4 px-4 font-khmer font-semibold text-sm border-b-2 transition flex items-center gap-2 ${
            activeTab === 'overdue'
              ? 'border-emerald-600 text-emerald-700'
              : 'border-transparent text-gray-500 hover:text-gray-700'
          }`}
        >
          <Clock className="w-4 h-4" />
          <span>វិក្កយបត្រហួសកាលកំណត់</span>
          {overdueInvoices.length > 0 && (
            <span className="px-2 py-0.5 text-xs bg-red-100 text-red-700 font-bold rounded-full">
              {overdueInvoices.length}
            </span>
          )}
        </button>

        <button
          onClick={() => setActiveTab('history')}
          className={`py-4 px-4 font-khmer font-semibold text-sm border-b-2 transition flex items-center gap-2 ${
            activeTab === 'history'
              ? 'border-emerald-600 text-emerald-700'
              : 'border-transparent text-gray-500 hover:text-gray-700'
          }`}
        >
          <CreditCard className="w-4 h-4" />
          <span>ប្រវត្តិទូទាត់ប្រាក់ & បង្កាន់ដៃ</span>
        </button>

        <button
          onClick={() => setActiveTab('statement')}
          className={`py-4 px-4 font-khmer font-semibold text-sm border-b-2 transition flex items-center gap-2 ${
            activeTab === 'statement'
              ? 'border-emerald-600 text-emerald-700'
              : 'border-transparent text-gray-500 hover:text-gray-700'
          }`}
        >
          <FileText className="w-4 h-4" />
          <span>របាយការណ៍បង់ប្រាក់សិស្ស (Statement)</span>
        </button>
      </div>

      {/* ==================================================================== */}
      {/* TAB 1: POS / CASHIER SCREEN                                          */}
      {/* ==================================================================== */}
      {activeTab === 'cashier' && (
        <div className="space-y-6">
          {/* Search Bar & Quick Fill */}
          <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100 space-y-4">
            <h2 className="text-sm font-semibold font-khmer text-gray-700 flex items-center gap-2">
              <Search className="w-4 h-4 text-emerald-600" />
              <span>ស្វែងរកសិស្សដើម្បីទូទាត់ប្រាក់</span>
            </h2>

            <div className="flex flex-col sm:flex-row gap-3">
              <div className="relative flex-1">
                <input
                  type="text"
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                  onKeyDown={(e) => e.key === 'Enter' && handleSearchStudent()}
                  placeholder="វាយបញ្ចូលអត្តលេខសិស្ស (ឧ. STU-2026-0001) ឬ ឈ្មោះសិស្ស..."
                  className="w-full pl-10 pr-4 py-2.5 bg-gray-50 border border-gray-200 rounded-xl text-sm font-khmer focus:outline-none focus:ring-2 focus:ring-emerald-500 focus:bg-white transition"
                />
                <Search className="w-4 h-4 text-gray-400 absolute left-3.5 top-3.5" />
              </div>

              <button
                onClick={() => handleSearchStudent()}
                disabled={isSearching}
                className="px-6 py-2.5 bg-emerald-600 hover:bg-emerald-700 text-white font-khmer font-semibold text-sm rounded-xl transition shadow-sm flex items-center justify-center gap-2"
              >
                {isSearching ? <RefreshCw className="w-4 h-4 animate-spin" /> : <Search className="w-4 h-4" />}
                <span>ស្វែងរកសិស្ស</span>
              </button>
            </div>

            {/* Quick Demo Chips */}
            <div className="flex items-center gap-2 pt-1">
              <span className="text-xs font-khmer text-gray-400">គំរូសាកល្បង៖</span>
              {['STU-2026-0001', 'STU-2026-0002', 'STU-2026-0003', 'STU-2026-0004'].map((code) => (
                <button
                  key={code}
                  type="button"
                  onClick={() => {
                    setSearchQuery(code);
                    handleSearchStudent(code);
                  }}
                  className="px-2.5 py-1 text-xs font-mono font-medium bg-gray-100 hover:bg-emerald-100 hover:text-emerald-800 text-gray-600 rounded-lg transition"
                >
                  {code}
                </button>
              ))}
            </div>
          </div>

          {/* Searched Student Card & Outstanding Invoices */}
          {searchedStudent ? (
            <div className="space-y-6">
              {/* Student Overview Info Card */}
              <div className="bg-gradient-to-r from-emerald-900 via-emerald-800 to-teal-900 rounded-2xl p-6 text-white shadow-md">
                <div className="flex flex-col md:flex-row justify-between items-start md:items-center gap-6">
                  <div className="flex items-center gap-4">
                    <div className="w-16 h-16 rounded-2xl bg-white/10 flex items-center justify-center text-white border border-white/20 shadow-inner">
                      <User className="w-8 h-8" />
                    </div>
                    <div>
                      <div className="flex items-center gap-2 mb-1">
                        <span className="px-2.5 py-0.5 text-xs font-mono font-bold bg-white/20 rounded-md">
                          {searchedStudent.studentCode}
                        </span>
                        <span className="text-xs text-emerald-200">
                          {searchedStudent.gender === 'FEMALE' ? 'ស្រី (Female)' : 'ប្រុស (Male)'}
                        </span>
                      </div>
                      <h2 className="text-xl font-bold font-moul text-white">
                        {searchedStudent.studentNameKm}
                      </h2>
                      <div className="text-sm text-emerald-200 font-sans">
                        {searchedStudent.studentNameEn || ''} • ថ្នាក់៖{' '}
                        <span className="font-semibold text-white">{searchedStudent.className || 'មិនទាន់ចាត់ថ្នាក់'}</span>
                        {searchedStudent.phone && ` • ទូរស័ព្ទ៖ ${searchedStudent.phone}`}
                      </div>
                    </div>
                  </div>

                  {/* Balance Display */}
                  <div className="bg-white/10 backdrop-blur-sm border border-white/20 rounded-2xl p-4 text-right min-w-[220px]">
                    <div className="text-xs font-khmer text-emerald-200 uppercase tracking-wider mb-1">
                      សមតុល្យត្រូវទូទាត់សរុប (Total Balance)
                    </div>
                    <div className="text-2xl font-bold font-mono text-amber-300">
                      ${searchedStudent.totalOutstandingBalance.toFixed(2)}
                    </div>
                    <div className="text-xs font-khmer text-emerald-100 mt-0.5">
                      ≈ {(searchedStudent.totalOutstandingBalance * rateValue).toLocaleString()} ៛
                    </div>
                  </div>
                </div>
              </div>

              {/* Outstanding Invoices Table */}
              <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
                <div className="p-6 border-b border-gray-100 flex justify-between items-center">
                  <div>
                    <h3 className="font-khmer font-bold text-gray-800 text-base">
                      បញ្ជីវិក្កយបត្រមិនទាន់ទូទាត់ (Outstanding Invoices)
                    </h3>
                    <p className="text-xs font-khmer text-gray-500">
                      វិក្កយបត្រដែលមានស្ថានភាព UNPAID ឬ PARTIAL សម្រាប់សិស្សនេះ
                    </p>
                  </div>
                  <span className="px-3 py-1 bg-emerald-50 text-emerald-700 text-xs font-khmer font-semibold rounded-full border border-emerald-200">
                    ចំនួន {searchedStudent.outstandingInvoices.length} សន្លឹក
                  </span>
                </div>

                {searchedStudent.outstandingInvoices.length === 0 ? (
                  <div className="p-12 text-center">
                    <CheckCircle2 className="w-12 h-12 text-emerald-500 mx-auto mb-3" />
                    <h4 className="font-khmer font-bold text-gray-800 text-base mb-1">
                      សិស្សនេះគ្មានវិក្កយបត្រជំពាក់ឡើយ!
                    </h4>
                    <p className="font-khmer text-gray-500 text-xs">
                      ការបង់ថ្លៃសិក្សា និងសេវាកម្មទាំងអស់ត្រូវបានទូទាត់រួចរាល់ហើយ។
                    </p>
                  </div>
                ) : (
                  <div className="overflow-x-auto">
                    <table className="w-full text-left border-collapse">
                      <thead>
                        <tr className="bg-gray-50/80 border-b border-gray-100 text-xs font-khmer text-gray-600">
                          <th className="py-3.5 px-6">លេខវិក្កយបត្រ</th>
                          <th className="py-3.5 px-6">ខែសិក្សា</th>
                          <th className="py-3.5 px-6">កាលបរិច្ឆេទ</th>
                          <th className="py-3.5 px-6 text-right">ទឹកប្រាក់សរុប</th>
                          <th className="py-3.5 px-6 text-right">បានបង់រួច</th>
                          <th className="py-3.5 px-6 text-right">សមតុល្យនៅខ្វះ</th>
                          <th className="py-3.5 px-6 text-center">ស្ថានភាព</th>
                          <th className="py-3.5 px-6 text-right">សកម្មភាព</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-gray-100 text-sm font-khmer">
                        {searchedStudent.outstandingInvoices.map((inv) => (
                          <tr key={inv.id} className="hover:bg-emerald-50/30 transition">
                            <td className="py-4 px-6 font-mono font-semibold text-emerald-700">
                              {inv.invoiceNo}
                            </td>
                            <td className="py-4 px-6 font-medium text-gray-800">
                              {inv.billingMonth}
                            </td>
                            <td className="py-4 px-6 text-xs text-gray-500">
                              <div>ចេញ៖ {inv.issueDate}</div>
                              <div className={inv.overdue ? 'text-red-600 font-semibold' : ''}>
                                ផុតកំណត់៖ {inv.dueDate} {inv.overdue && '(ហួសកំណត់)'}
                              </div>
                            </td>
                            <td className="py-4 px-6 text-right font-mono font-bold text-gray-800">
                              ${inv.totalAmount.toFixed(2)}
                            </td>
                            <td className="py-4 px-6 text-right font-mono text-emerald-600">
                              ${inv.paidAmount.toFixed(2)}
                            </td>
                            <td className="py-4 px-6 text-right font-mono font-bold text-red-600">
                              ${inv.balanceAmount.toFixed(2)}
                              <div className="text-xs text-gray-400 font-normal">
                                ≈ {(inv.balanceAmount * rateValue).toLocaleString()} ៛
                              </div>
                            </td>
                            <td className="py-4 px-6 text-center">
                              <span
                                className={`px-2.5 py-1 text-xs font-semibold rounded-full ${
                                  inv.status === 'PARTIAL'
                                    ? 'bg-amber-100 text-amber-800'
                                    : 'bg-red-100 text-red-800'
                                }`}
                              >
                                {inv.status === 'PARTIAL' ? 'បង់ផ្នែកខ្លះ' : 'មិនទាន់បង់'}
                              </span>
                            </td>
                            <td className="py-4 px-6 text-right">
                              <button
                                onClick={() => openPaymentModal(inv)}
                                className="px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-khmer font-semibold rounded-xl shadow-sm transition flex items-center gap-1.5 ml-auto"
                              >
                                <DollarSign className="w-3.5 h-3.5" />
                                <span>បង់ប្រាក់</span>
                              </button>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>
            </div>
          ) : (
            <div className="bg-white p-16 rounded-2xl shadow-sm border border-gray-100 text-center">
              <div className="w-16 h-16 rounded-2xl bg-emerald-50 text-emerald-600 flex items-center justify-center mx-auto mb-4">
                <Receipt className="w-8 h-8" />
              </div>
              <h3 className="font-khmer font-bold text-gray-800 text-lg mb-2">
                សូមស្វែងរកសិស្សដើម្បីចាប់ផ្តើមគិតលុយ
              </h3>
              <p className="font-khmer text-gray-500 text-sm max-w-md mx-auto">
                វាយបញ្ចូលអត្តលេខសិស្សដូចជា <span className="font-mono font-semibold text-emerald-700">STU-2026-0001</span> រួចចុចប៊ូតុង "ស្វែងរកសិស្ស" ដើម្បីមើលវិក្កយបត្រជំពាក់ និងទទួលការទូទាត់ប្រាក់។
              </p>
            </div>
          )}
        </div>
      )}

      {/* ==================================================================== */}
      {/* TAB 2: OVERDUE INVOICES                                              */}
      {/* ==================================================================== */}
      {activeTab === 'overdue' && (
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
          <div className="p-6 border-b border-gray-100 flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
            <div>
              <h2 className="font-khmer font-bold text-gray-800 text-lg flex items-center gap-2">
                <Clock className="w-5 h-5 text-red-500" />
                <span>បញ្ជីវិក្កយបត្រហួសកាលកំណត់ (Overdue Invoices)</span>
              </h2>
              <p className="text-xs font-khmer text-gray-500">
                វិក្កយបត្រដែលបានហួសកាលបរិច្ឆេទកំណត់បង់ ហើយនៅមានសមតុល្យជំពាក់
              </p>
            </div>

            <div className="px-4 py-2 bg-red-50 text-red-700 text-xs font-khmer font-semibold rounded-xl border border-red-200">
              សរុប៖ {overdueInvoices.length} វិក្កយបត្រ
            </div>
          </div>

          {isLoadingOverdue ? (
            <div className="p-12 text-center font-khmer text-gray-500 flex items-center justify-center gap-2">
              <RefreshCw className="w-4 h-4 animate-spin text-emerald-600" />
              <span>កំពុងទាញយកបញ្ជីវិក្កយបត្រហួសកំណត់...</span>
            </div>
          ) : overdueInvoices.length === 0 ? (
            <div className="p-16 text-center">
              <CheckCircle2 className="w-12 h-12 text-emerald-500 mx-auto mb-3" />
              <h4 className="font-khmer font-bold text-gray-800 text-base mb-1">
                អបអរសាទរ! គ្មានវិក្កយបត្រហួសកាលកំណត់ឡើយ
              </h4>
              <p className="font-khmer text-gray-500 text-xs">
                សិស្សទាំងអស់បានបង់ប្រាក់ទាន់ពេលវេលាកំណត់។
              </p>
            </div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="bg-gray-50/80 border-b border-gray-100 text-xs font-khmer text-gray-600">
                    <th className="py-3.5 px-6">លេខវិក្កយបត្រ</th>
                    <th className="py-3.5 px-6">សិស្ស</th>
                    <th className="py-3.5 px-6">ថ្នាក់</th>
                    <th className="py-3.5 px-6">ខែសិក្សា</th>
                    <th className="py-3.5 px-6">កាលបរិច្ឆេទផុតកំណត់</th>
                    <th className="py-3.5 px-6 text-center">ហួសកំណត់</th>
                    <th className="py-3.5 px-6 text-right">ទឹកប្រាក់សរុប</th>
                    <th className="py-3.5 px-6 text-right">សមតុល្យនៅខ្វះ</th>
                    <th className="py-3.5 px-6 text-right">សកម្មភាព</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100 text-sm font-khmer">
                  {overdueInvoices.map((inv) => (
                    <tr key={inv.id} className="hover:bg-red-50/30 transition">
                      <td className="py-4 px-6 font-mono font-semibold text-gray-800">
                        {inv.invoiceNo}
                      </td>
                      <td className="py-4 px-6">
                        <div className="font-bold text-gray-800">{inv.studentNameKm}</div>
                        <div className="text-xs font-mono text-gray-500">{inv.studentCode}</div>
                      </td>
                      <td className="py-4 px-6 font-medium text-gray-700">
                        {inv.className || '—'}
                      </td>
                      <td className="py-4 px-6 text-gray-700">
                        {inv.billingMonth}
                      </td>
                      <td className="py-4 px-6 text-xs text-red-600 font-medium">
                        {inv.dueDate}
                      </td>
                      <td className="py-4 px-6 text-center">
                        <span className="px-2 py-0.5 text-xs font-bold bg-red-100 text-red-700 rounded-full">
                          {getDaysOverdue(inv.dueDate)} ថ្ងៃ
                        </span>
                      </td>
                      <td className="py-4 px-6 text-right font-mono font-medium text-gray-700">
                        ${inv.totalAmount.toFixed(2)}
                      </td>
                      <td className="py-4 px-6 text-right font-mono font-bold text-red-600">
                        ${inv.balanceAmount.toFixed(2)}
                      </td>
                      <td className="py-4 px-6 text-right">
                        <button
                          onClick={() => handleCashierFromOverdue(inv.studentCode)}
                          className="px-3 py-1.5 bg-emerald-50 hover:bg-emerald-100 text-emerald-700 border border-emerald-200 text-xs font-khmer font-semibold rounded-lg transition flex items-center gap-1 ml-auto"
                        >
                          <span>គិតលុយ</span>
                          <ArrowRight className="w-3.5 h-3.5" />
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {/* ==================================================================== */}
      {/* TAB 3: PAYMENTS & RECEIPTS HISTORY                                   */}
      {/* ==================================================================== */}
      {activeTab === 'history' && (
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden space-y-4">
          <div className="p-6 border-b border-gray-100 flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
            <div>
              <h2 className="font-khmer font-bold text-gray-800 text-lg flex items-center gap-2">
                <Receipt className="w-5 h-5 text-emerald-600" />
                <span>ប្រវត្តិទូទាត់ប្រាក់ & បង្កាន់ដៃ (Payments & Receipts)</span>
              </h2>
              <p className="text-xs font-khmer text-gray-500">
                រាល់ប្រតិបត្តិការទូទាត់ប្រាក់ដែលមានលេខបង្កាន់ដៃរត់តាមលំដាប់ (RCP-...)
              </p>
            </div>

            {/* Filter */}
            <div className="w-full sm:w-72 relative">
              <input
                type="text"
                value={paymentSearch}
                onChange={(e) => setPaymentSearch(e.target.value)}
                placeholder="ស្វែងរកតាមលេខបង្កាន់ដៃ, សិស្ស..."
                className="w-full pl-9 pr-4 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs font-khmer focus:outline-none focus:ring-2 focus:ring-emerald-500"
              />
              <Search className="w-3.5 h-3.5 text-gray-400 absolute left-3 top-2.5" />
            </div>
          </div>

          {isLoadingPayments ? (
            <div className="p-12 text-center font-khmer text-gray-500 flex items-center justify-center gap-2">
              <RefreshCw className="w-4 h-4 animate-spin text-emerald-600" />
              <span>កំពុងទាញយកប្រវត្តិទូទាត់ប្រាក់...</span>
            </div>
          ) : filteredPayments.length === 0 ? (
            <div className="p-16 text-center font-khmer text-gray-500 text-sm">
              មិនទាន់មានប្រវត្តិទូទាត់ប្រាក់នៅឡើយទេ
            </div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="bg-gray-50/80 border-b border-gray-100 text-xs font-khmer text-gray-600">
                    <th className="py-3.5 px-6">លេខបង្កាន់ដៃ</th>
                    <th className="py-3.5 px-6">លេខវិក្កយបត្រ</th>
                    <th className="py-3.5 px-6">សិស្ស</th>
                    <th className="py-3.5 px-6">ថ្នាក់</th>
                    <th className="py-3.5 px-6 text-right">ចំនួនប្រាក់ ($)</th>
                    <th className="py-3.5 px-6 text-right">គិតជាប្រាក់រៀល (៛)</th>
                    <th className="py-3.5 px-6 text-center">វិធីសាស្ត្រ</th>
                    <th className="py-3.5 px-6">កាលបរិច្ឆេទ</th>
                    <th className="py-3.5 px-6">អ្នកទទួល</th>
                    <th className="py-3.5 px-6 text-right">សកម្មភាព</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100 text-sm font-khmer">
                  {filteredPayments.map((p) => (
                    <tr key={p.id} className="hover:bg-emerald-50/30 transition">
                      <td className="py-4 px-6 font-mono font-bold text-emerald-700">
                        {p.receiptNo}
                      </td>
                      <td className="py-4 px-6 font-mono text-gray-600 text-xs">
                        {p.invoiceNo}
                      </td>
                      <td className="py-4 px-6">
                        <div className="font-bold text-gray-800">{p.studentNameKm || '—'}</div>
                        <div className="text-xs font-mono text-gray-400">{p.studentCode}</div>
                      </td>
                      <td className="py-4 px-6 text-gray-600 text-xs">
                        {p.className || '—'}
                      </td>
                      <td className="py-4 px-6 text-right font-mono font-bold text-emerald-700">
                        ${p.amount.toFixed(2)}
                      </td>
                      <td className="py-4 px-6 text-right font-mono text-gray-600 text-xs">
                        {p.amountKhr ? `${p.amountKhr.toLocaleString()} ៛` : '—'}
                      </td>
                      <td className="py-4 px-6 text-center">
                        <span
                          className={`px-2.5 py-1 text-xs font-semibold rounded-full ${
                            p.paymentMethod === 'QR'
                              ? 'bg-purple-100 text-purple-700'
                              : p.paymentMethod === 'BANK'
                              ? 'bg-blue-100 text-blue-700'
                              : 'bg-emerald-100 text-emerald-700'
                          }`}
                        >
                          {p.paymentMethod === 'QR' ? 'KHQR' : p.paymentMethod === 'BANK' ? 'ធនាគារ' : 'សាច់ប្រាក់'}
                        </span>
                      </td>
                      <td className="py-4 px-6 text-xs text-gray-500 font-mono">
                        {p.paidAt ? p.paidAt.substring(0, 16) : '—'}
                      </td>
                      <td className="py-4 px-6 text-xs text-gray-600">
                        {p.receivedByName || '—'}
                      </td>
                      <td className="py-4 px-6 text-right">
                        <button
                          onClick={() => handleViewReceipt(p.receiptNo)}
                          className="px-3 py-1.5 bg-gray-100 hover:bg-emerald-100 text-gray-700 hover:text-emerald-800 text-xs font-khmer font-medium rounded-lg transition flex items-center gap-1.5 ml-auto"
                        >
                          <Printer className="w-3.5 h-3.5" />
                          <span>មើលបង្កាន់ដៃ</span>
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {/* ==================================================================== */}
      {/* TAB 4: STUDENT STATEMENT                                             */}
      {/* ==================================================================== */}
      {activeTab === 'statement' && (
        <div className="space-y-6">
          {/* Search Student for Statement */}
          <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100 flex flex-col sm:flex-row gap-4 items-center print:hidden">
            <div className="relative flex-1 w-full">
              <input
                type="text"
                value={statementQueryInput}
                onChange={(e) => setStatementQueryInput(e.target.value)}
                onKeyDown={(e) => e.key === 'Enter' && handleSearchStatement()}
                placeholder="បញ្ចូលអត្តលេខសិស្ស (ឧ. STU-2026-0001) ដើម្បីមើលរបាយការណ៍បង់ប្រាក់..."
                className="w-full pl-10 pr-4 py-2.5 bg-gray-50 border border-gray-200 rounded-xl text-sm font-khmer focus:outline-none focus:ring-2 focus:ring-emerald-500"
              />
              <Search className="w-4 h-4 text-gray-400 absolute left-3.5 top-3.5" />
            </div>

            <button
              onClick={handleSearchStatement}
              className="px-6 py-2.5 bg-emerald-600 hover:bg-emerald-700 text-white font-khmer font-semibold text-sm rounded-xl transition shadow-sm flex items-center gap-2 whitespace-nowrap"
            >
              <FileText className="w-4 h-4" />
              <span>ទាញយករបាយការណ៍</span>
            </button>
          </div>

          {isLoadingStatement ? (
            <div className="p-12 text-center font-khmer text-gray-500 flex items-center justify-center gap-2">
              <RefreshCw className="w-4 h-4 animate-spin text-emerald-600" />
              <span>កំពុងទាញយកទិន្នន័យរបាយការណ៍សិស្ស...</span>
            </div>
          ) : studentStatement ? (
            <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-8 space-y-6" id="printable-statement">
              {/* Statement Header */}
              <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center pb-6 border-b border-gray-200 gap-4">
                <div>
                  <div className="text-xl font-bold font-moul text-gray-900 mb-1">
                    របាយការណ៍បង់ប្រាក់សិស្ស (Student Statement)
                  </div>
                  <div className="text-sm font-khmer text-gray-500">
                    សិស្ស៖ <span className="font-bold text-gray-800 font-moul">{studentStatement.studentNameKm}</span> ({studentStatement.studentCode}) • ថ្នាក់៖ <span className="font-semibold text-gray-700">{studentStatement.className || '—'}</span>
                  </div>
                </div>

                <div className="print:hidden">
                  <button
                    onClick={handlePrintStatement}
                    className="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white font-khmer font-medium text-xs rounded-xl shadow-sm transition flex items-center gap-2"
                  >
                    <Printer className="w-4 h-4" />
                    <span>បោះពុម្ពរបាយការណ៍</span>
                  </button>
                </div>
              </div>

              {/* Financial Metrics Cards */}
              <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
                <div className="p-5 rounded-2xl bg-blue-50/70 border border-blue-100">
                  <div className="text-xs font-khmer text-blue-700 font-medium mb-1">
                    ទឹកប្រាក់វិក្កយបត្រសរុប (Total Invoiced)
                  </div>
                  <div className="text-2xl font-bold font-mono text-blue-900">
                    ${studentStatement.totalInvoiced.toFixed(2)}
                  </div>
                </div>

                <div className="p-5 rounded-2xl bg-emerald-50/70 border border-emerald-100">
                  <div className="text-xs font-khmer text-emerald-700 font-medium mb-1">
                    ទឹកប្រាក់បានបង់រួច (Total Paid)
                  </div>
                  <div className="text-2xl font-bold font-mono text-emerald-900">
                    ${studentStatement.totalPaid.toFixed(2)}
                  </div>
                </div>

                <div className="p-5 rounded-2xl bg-amber-50/70 border border-amber-100">
                  <div className="text-xs font-khmer text-amber-700 font-medium mb-1">
                    សមតុល្យនៅខ្វះ (Current Balance)
                  </div>
                  <div className="text-2xl font-bold font-mono text-amber-900">
                    ${studentStatement.currentBalance.toFixed(2)}
                  </div>
                  <div className="text-xs text-amber-700 font-khmer mt-0.5">
                    ≈ {(studentStatement.currentBalance * rateValue).toLocaleString()} ៛
                  </div>
                </div>
              </div>

              {/* Invoices List */}
              <div>
                <h3 className="text-sm font-bold font-khmer text-gray-800 mb-3 flex items-center gap-2">
                  <FileText className="w-4 h-4 text-emerald-600" />
                  <span>ប្រវត្តិវិក្កយបត្រទាំងអស់ ({studentStatement.invoices.length})</span>
                </h3>
                <div className="border border-gray-100 rounded-xl overflow-hidden">
                  <table className="w-full text-left border-collapse text-xs font-khmer">
                    <thead>
                      <tr className="bg-gray-50 border-b border-gray-100 text-gray-600">
                        <th className="py-2.5 px-4">លេខវិក្កយបត្រ</th>
                        <th className="py-2.5 px-4">ខែសិក្សា</th>
                        <th className="py-2.5 px-4">កាលបរិច្ឆេទ</th>
                        <th className="py-2.5 px-4 text-right">ទឹកប្រាក់សរុប</th>
                        <th className="py-2.5 px-4 text-right">បានបង់រួច</th>
                        <th className="py-2.5 px-4 text-right">សមតុល្យ</th>
                        <th className="py-2.5 px-4 text-center">ស្ថានភាព</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-gray-100">
                      {studentStatement.invoices.map((inv) => (
                        <tr key={inv.id}>
                          <td className="py-2.5 px-4 font-mono font-semibold text-emerald-700">{inv.invoiceNo}</td>
                          <td className="py-2.5 px-4">{inv.billingMonth}</td>
                          <td className="py-2.5 px-4 text-gray-500">{inv.issueDate}</td>
                          <td className="py-2.5 px-4 text-right font-mono font-medium">${inv.totalAmount.toFixed(2)}</td>
                          <td className="py-2.5 px-4 text-right font-mono text-emerald-600">${inv.paidAmount.toFixed(2)}</td>
                          <td className="py-2.5 px-4 text-right font-mono font-bold text-red-600">${inv.balanceAmount.toFixed(2)}</td>
                          <td className="py-2.5 px-4 text-center">
                            <span className="px-2 py-0.5 rounded text-[11px] font-semibold bg-gray-100 text-gray-700">
                              {inv.status}
                            </span>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>

              {/* Payments List */}
              <div>
                <h3 className="text-sm font-bold font-khmer text-gray-800 mb-3 flex items-center gap-2">
                  <CreditCard className="w-4 h-4 text-emerald-600" />
                  <span>ប្រវត្តិនៃការបង់ប្រាក់ ({studentStatement.payments.length})</span>
                </h3>
                <div className="border border-gray-100 rounded-xl overflow-hidden">
                  <table className="w-full text-left border-collapse text-xs font-khmer">
                    <thead>
                      <tr className="bg-gray-50 border-b border-gray-100 text-gray-600">
                        <th className="py-2.5 px-4">លេខបង្កាន់ដៃ</th>
                        <th className="py-2.5 px-4">លេខវិក្កយបត្រ</th>
                        <th className="py-2.5 px-4 text-right">ចំនួនប្រាក់ ($)</th>
                        <th className="py-2.5 px-4 text-right">ចំនួនប្រាក់ (៛)</th>
                        <th className="py-2.5 px-4 text-center">វិធីសាស្ត្រ</th>
                        <th className="py-2.5 px-4">កាលបរិច្ឆេទ</th>
                        <th className="py-2.5 px-4">អ្នកទទួលប្រាក់</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-gray-100">
                      {studentStatement.payments.map((p) => (
                        <tr key={p.id}>
                          <td className="py-2.5 px-4 font-mono font-semibold text-emerald-700">{p.receiptNo}</td>
                          <td className="py-2.5 px-4 font-mono text-gray-600">{p.invoiceNo}</td>
                          <td className="py-2.5 px-4 text-right font-mono font-bold text-emerald-700">${p.amount.toFixed(2)}</td>
                          <td className="py-2.5 px-4 text-right font-mono text-gray-600">{p.amountKhr?.toLocaleString()} ៛</td>
                          <td className="py-2.5 px-4 text-center">{p.paymentMethod}</td>
                          <td className="py-2.5 px-4 font-mono text-gray-500">{p.paidAt?.substring(0, 16)}</td>
                          <td className="py-2.5 px-4 text-gray-600">{p.receivedByName || '—'}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
          ) : (
            <div className="bg-white p-12 rounded-2xl shadow-sm border border-gray-100 text-center font-khmer text-gray-500 text-sm">
              សូមបញ្ចូលអត្តលេខសិស្ស រួចចុច "ទាញយករបាយការណ៍" ដើម្បីមើលរបាយការណ៍បង់ប្រាក់
            </div>
          )}
        </div>
      )}

      {/* ==================================================================== */}
      {/* MODAL: PAYMENT PROCESS (POS Cashier Form)                             */}
      {/* ==================================================================== */}
      {showPayModal && payingInvoice && (
        <div className="fixed inset-0 z-50 overflow-y-auto bg-black/60 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl shadow-2xl max-w-lg w-full overflow-hidden">
            {/* Modal Header */}
            <div className="flex items-center justify-between px-6 py-4 bg-emerald-700 text-white">
              <div className="flex items-center gap-2">
                <DollarSign className="w-5 h-5 text-emerald-200" />
                <h3 className="font-khmer font-bold text-base">ទូទាត់ប្រាក់វិក្កយបត្រ #{payingInvoice.invoiceNo}</h3>
              </div>
              <button
                onClick={() => setShowPayModal(false)}
                className="text-white/80 hover:text-white transition"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <div className="p-6 space-y-5">
              {/* Invoice Summary Box */}
              <div className="bg-gray-50 border border-gray-200 rounded-xl p-4 text-xs font-khmer space-y-2">
                <div className="flex justify-between">
                  <span className="text-gray-500">សិស្ស៖</span>
                  <span className="font-semibold text-gray-800">
                    {payingInvoice.studentNameKm} ({payingInvoice.studentCode})
                  </span>
                </div>
                <div className="flex justify-between">
                  <span className="text-gray-500">ខែសិក្សា៖</span>
                  <span className="font-medium text-gray-700">{payingInvoice.billingMonth}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-gray-500">ទឹកប្រាក់សរុប៖</span>
                  <span className="font-mono font-semibold text-gray-800">${payingInvoice.totalAmount.toFixed(2)}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-gray-500">បានបង់រួច៖</span>
                  <span className="font-mono text-emerald-600">${payingInvoice.paidAmount.toFixed(2)}</span>
                </div>
                <div className="flex justify-between pt-2 border-t border-gray-200 text-sm">
                  <span className="font-bold text-gray-800">សមតុល្យនៅខ្វះ៖</span>
                  <span className="font-mono font-bold text-red-600 text-base">
                    ${payingInvoice.balanceAmount.toFixed(2)}
                  </span>
                </div>
              </div>

              {/* Payment Amount Input */}
              <div className="space-y-1.5">
                <div className="flex justify-between items-center">
                  <label className="text-xs font-khmer font-semibold text-gray-700">
                    ចំនួនទឹកប្រាក់ត្រូវបង់ ($ USD) *
                  </label>
                  <button
                    type="button"
                    onClick={handlePayFull}
                    className="text-xs font-khmer font-medium text-emerald-600 hover:text-emerald-700 underline"
                  >
                    បង់បង្គ្រប់ (${payingInvoice.balanceAmount.toFixed(2)})
                  </button>
                </div>
                <div className="relative">
                  <input
                    type="number"
                    step="0.01"
                    min="0.01"
                    max={payingInvoice.balanceAmount}
                    value={payAmount}
                    onChange={(e) => handleAmountChange(parseFloat(e.target.value) || 0)}
                    className="w-full pl-8 pr-4 py-2.5 bg-white border border-gray-300 rounded-xl text-base font-mono font-bold text-gray-800 focus:outline-none focus:ring-2 focus:ring-emerald-500"
                  />
                  <span className="absolute left-3 top-3 text-gray-400 font-bold">$</span>
                </div>

                {/* Real-time KHR conversion preview */}
                <div className="flex items-center justify-between text-xs font-khmer text-gray-500 pt-1">
                  <span>គិតជាប្រាក់រៀល (KHR)៖</span>
                  <span className="font-mono font-bold text-emerald-700">
                    {(payAmount * rateValue).toLocaleString()} ៛ (អត្រា {rateValue} ៛/$)
                  </span>
                </div>

                {payValidationError && (
                  <p className="text-xs font-khmer text-red-600 font-medium pt-1 flex items-center gap-1">
                    <AlertCircle className="w-3.5 h-3.5" />
                    <span>{payValidationError}</span>
                  </p>
                )}
              </div>

              {/* Payment Method Selector */}
              <div className="space-y-2">
                <label className="text-xs font-khmer font-semibold text-gray-700">
                  វិធីសាស្ត្រទូទាត់ប្រាក់ *
                </label>
                <div className="grid grid-cols-3 gap-3">
                  {[
                    { id: 'CASH', label: 'សាច់ប្រាក់សុទ្ធ', desc: 'Cash' },
                    { id: 'BANK', label: 'ផ្ទេរតាមធនាគារ', desc: 'Bank Transfer' },
                    { id: 'QR', label: 'ស្កេន KHQR', desc: 'KHQR / QR' },
                  ].map((m) => (
                    <button
                      key={m.id}
                      type="button"
                      onClick={() => setPayMethod(m.id as any)}
                      className={`p-3 rounded-xl border text-center transition ${
                        payMethod === m.id
                          ? 'border-emerald-600 bg-emerald-50 text-emerald-800 font-semibold'
                          : 'border-gray-200 bg-white text-gray-600 hover:border-gray-300'
                      }`}
                    >
                      <div className="text-xs font-khmer">{m.label}</div>
                      <div className="text-[10px] text-gray-400 font-sans mt-0.5">{m.desc}</div>
                    </button>
                  ))}
                </div>
              </div>

              {/* Payment Note */}
              <div className="space-y-1.5">
                <label className="text-xs font-khmer font-semibold text-gray-700">
                  កំណត់ចំណាំ / លេខយោងប្រតិបត្តិការ (Note / Reference)
                </label>
                <input
                  type="text"
                  value={payNote}
                  onChange={(e) => setPayNote(e.target.value)}
                  placeholder="ឧ. បង់ប្រាក់ខែ 11, លេខយោងធនាគារ 123456..."
                  className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs font-khmer focus:outline-none focus:ring-2 focus:ring-emerald-500"
                />
              </div>
            </div>

            {/* Modal Actions */}
            <div className="px-6 py-4 bg-gray-50 border-t border-gray-100 flex justify-end gap-3">
              <button
                type="button"
                onClick={() => setShowPayModal(false)}
                className="px-4 py-2 border border-gray-300 text-gray-700 text-xs font-khmer rounded-xl hover:bg-gray-100 transition"
              >
                បោះបង់
              </button>
              <button
                type="button"
                onClick={handleConfirmPayment}
                disabled={payMutation.isPending || !!payValidationError || payAmount <= 0}
                className="px-6 py-2 bg-emerald-600 hover:bg-emerald-700 disabled:bg-gray-300 text-white text-xs font-khmer font-semibold rounded-xl shadow-sm transition flex items-center gap-2"
              >
                {payMutation.isPending ? (
                  <RefreshCw className="w-4 h-4 animate-spin" />
                ) : (
                  <CheckCircle2 className="w-4 h-4" />
                )}
                <span>បញ្ជាក់ការទទួលប្រាក់</span>
              </button>
            </div>
          </div>
        </div>
      )}

      {/* ==================================================================== */}
      {/* MODAL: OFFICIAL KHMER RECEIPT POPUP                                  */}
      {/* ==================================================================== */}
      <ReceiptModal receipt={selectedReceipt} onClose={() => setSelectedReceipt(null)} />
    </div>
  );
};
