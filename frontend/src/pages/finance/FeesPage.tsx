import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  DollarSign,
  Plus,
  Edit2,
  Trash2,
  CheckCircle2,
  AlertCircle,
  TrendingUp,
  Receipt,
  Layers,
  Calendar,
  X,
  RefreshCw,
  Search,
  Ban,
  FileText,
} from 'lucide-react';
import { financeApi } from '../../api/finance';
import { classroomApi } from '../../api/classroom';
import { academicYearsApi } from '../../api/academicYears';
import {
  FeeItemDto,
  CreateFeeItemRequest,
  DiscountRuleDto,
  CreateDiscountRuleRequest,
  InvoiceDto,
  BulkGenerateInvoicesRequest,
  SchoolClassDto,
  AcademicYearDto,
} from '../../types';

export const FeesPage: React.FC = () => {
  const queryClient = useQueryClient();

  // Tabs: 'fees' | 'discounts' | 'invoices'
  const [activeTab, setActiveTab] = useState<'fees' | 'discounts' | 'invoices'>('fees');

  // Notification Banner
  const [notification, setNotification] = useState<{ type: 'success' | 'error'; message: string } | null>(null);

  // Exchange Rate Modal
  const [showRateModal, setShowRateModal] = useState<boolean>(false);
  const [newRate, setNewRate] = useState<number>(4100);

  // Fee Item Modal
  const [showFeeModal, setShowFeeModal] = useState<boolean>(false);
  const [editingFeeId, setEditingFeeId] = useState<number | null>(null);
  const [feeForm, setFeeForm] = useState<CreateFeeItemRequest>({
    code: '',
    nameKm: '',
    nameEn: '',
    feeType: 'TUITION',
    amount: 60,
    currency: 'USD',
    frequency: 'MONTHLY',
    isActive: 1,
  });

  // Discount Modal
  const [showDiscountModal, setShowDiscountModal] = useState<boolean>(false);
  const [editingDiscountId, setEditingDiscountId] = useState<number | null>(null);
  const [discountForm, setDiscountForm] = useState<CreateDiscountRuleRequest>({
    code: '',
    name: '',
    discountType: 'PERCENT',
    discountValue: 10,
    currency: 'USD',
    description: '',
    isActive: 1,
  });

  // Bulk Invoice Generation State
  const [bulkClassId, setBulkClassId] = useState<number | null>(null);
  const [bulkMonth, setBulkMonth] = useState<string>('2026-11');
  const [bulkResult, setBulkResult] = useState<{
    generated: number;
    skipped: number;
    message: string;
    skippedNames: string[];
  } | null>(null);

  // Cancel Invoice Modal
  const [cancelModalInvoice, setCancelModalInvoice] = useState<InvoiceDto | null>(null);
  const [cancelReason, setCancelReason] = useState<string>('');

  // ==========================================
  // QUERIES
  // ==========================================

  // 1. Exchange Rate
  const { data: exchangeRate, refetch: refetchRate } = useQuery({
    queryKey: ['exchangeRate'],
    queryFn: () => financeApi.getRate(),
  });

  // 2. Fee Items
  const { data: feeItems = [], isLoading: isLoadingFees, refetch: refetchFees } = useQuery({
    queryKey: ['feeItems'],
    queryFn: () => financeApi.getFeeItems(),
  });

  // 3. Discount Rules
  const { data: discountRules = [], isLoading: isLoadingDiscounts, refetch: refetchDiscounts } = useQuery({
    queryKey: ['discountRules'],
    queryFn: () => financeApi.getDiscountRules(),
  });

  // 4. Classes (for bulk generate & invoice filter)
  const { data: classesData } = useQuery({
    queryKey: ['classes'],
    queryFn: () => classroomApi.getClasses({ size: 100 }),
  });
  const classes: SchoolClassDto[] = classesData?.content || [];

  // 5. Academic Years
  const { data: yearsData } = useQuery({
    queryKey: ['academicYears'],
    queryFn: () => academicYearsApi.searchAcademicYears({ size: 100 }),
  });
  const academicYears: AcademicYearDto[] = yearsData?.content || [];
  const currentAcademicYear = academicYears.find((y: AcademicYearDto) => y.isCurrent === 1) || academicYears[0];

  // Set default class for bulk generate
  React.useEffect(() => {
    if (classes.length > 0 && bulkClassId === null) {
      setBulkClassId(classes[0].id);
    }
  }, [classes, bulkClassId]);

  // 6. Invoices Query
  const { data: invoices = [], isLoading: isLoadingInvoices, refetch: refetchInvoices } = useQuery({
    queryKey: ['invoices', bulkClassId, bulkMonth],
    queryFn: () => financeApi.getInvoices({ classId: bulkClassId || undefined, billingMonth: bulkMonth }),
    enabled: activeTab === 'invoices',
  });

  // ==========================================
  // MUTATIONS
  // ==========================================

  // Update Exchange Rate Mutation
  const updateRateMutation = useMutation({
    mutationFn: (rate: number) => financeApi.updateRate(rate),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['exchangeRate'] });
      setShowRateModal(false);
      setNotification({ type: 'success', message: 'កែប្រែអត្រាប្តូរប្រាក់បានជោគជ័យ!' });
    },
    onError: (err: any) => {
      setNotification({ type: 'error', message: err?.response?.data?.messageKh || 'បរាជ័យក្នុងការកែប្រែអត្រាប្តូរប្រាក់' });
    },
  });

  // Save Fee Item Mutation
  const saveFeeMutation = useMutation({
    mutationFn: (data: CreateFeeItemRequest) => {
      if (editingFeeId) {
        return financeApi.updateFeeItem(editingFeeId, data);
      }
      return financeApi.createFeeItem(data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['feeItems'] });
      setShowFeeModal(false);
      setNotification({ type: 'success', message: editingFeeId ? 'កែប្រែថ្លៃសិក្សាជោគជ័យ!' : 'បង្កើតថ្លៃសិក្សាថ្មីជោគជ័យ!' });
    },
    onError: (err: any) => {
      setNotification({ type: 'error', message: err?.response?.data?.messageKh || 'បរាជ័យក្នុងការរក្សាទុកថ្លៃសិក្សា' });
    },
  });

  // Delete Fee Item Mutation
  const deleteFeeMutation = useMutation({
    mutationFn: (id: number) => financeApi.deleteFeeItem(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['feeItems'] });
      setNotification({ type: 'success', message: 'លុបថ្លៃសិក្សាបានជោគជ័យ!' });
    },
  });

  // Save Discount Rule Mutation
  const saveDiscountMutation = useMutation({
    mutationFn: (data: CreateDiscountRuleRequest) => {
      if (editingDiscountId) {
        return financeApi.updateDiscountRule(editingDiscountId, data);
      }
      return financeApi.createDiscountRule(data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['discountRules'] });
      setShowDiscountModal(false);
      setNotification({ type: 'success', message: editingDiscountId ? 'កែប្រែច្បាប់បញ្ចុះតម្លៃជោគជ័យ!' : 'បង្កើតច្បាប់បញ្ចុះតម្លៃថ្មីជោគជ័យ!' });
    },
    onError: (err: any) => {
      setNotification({ type: 'error', message: err?.response?.data?.messageKh || 'បរាជ័យក្នុងការរក្សាទុកច្បាប់បញ្ចុះតម្លៃ' });
    },
  });

  // Delete Discount Rule Mutation
  const deleteDiscountMutation = useMutation({
    mutationFn: (id: number) => financeApi.deleteDiscountRule(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['discountRules'] });
      setNotification({ type: 'success', message: 'លុបច្បាប់បញ្ចុះតម្លៃបានជោគជ័យ!' });
    },
  });

  // Bulk Generate Invoices Mutation
  const bulkGenerateMutation = useMutation({
    mutationFn: (req: BulkGenerateInvoicesRequest) => financeApi.bulkGenerateInvoices(req),
    onSuccess: (data) => {
      queryClient.invalidateQueries({ queryKey: ['invoices'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      setBulkResult({
        generated: data.generatedCount,
        skipped: data.skippedCount,
        message: data.message,
        skippedNames: data.skippedStudentNames,
      });
      setNotification({ type: 'success', message: data.message });
    },
    onError: (err: any) => {
      setNotification({ type: 'error', message: err?.response?.data?.messageKh || 'បរាជ័យក្នុងការចេញវិក្កយបត្រទាំងថ្នាក់' });
    },
  });

  // Cancel Invoice Mutation
  const cancelInvoiceMutation = useMutation({
    mutationFn: ({ id, reason }: { id: number; reason: string }) =>
      financeApi.cancelInvoice(id, { reason }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['invoices'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      setCancelModalInvoice(null);
      setCancelReason('');
      setNotification({ type: 'success', message: 'លុបចោលវិក្កយបត្របានជោគជ័យ!' });
    },
    onError: (err: any) => {
      setNotification({ type: 'error', message: err?.response?.data?.messageKh || 'បរាជ័យក្នុងការលុបចោលវិក្កយបត្រ' });
    },
  });

  const handleOpenFeeModal = (fee?: FeeItemDto) => {
    if (fee) {
      setEditingFeeId(fee.id);
      setFeeForm({
        code: fee.code,
        nameKm: fee.nameKm,
        nameEn: fee.nameEn || '',
        feeType: fee.feeType,
        amount: fee.amount,
        currency: fee.currency,
        gradeId: fee.gradeId,
        frequency: fee.frequency,
        isActive: fee.isActive,
      });
    } else {
      setEditingFeeId(null);
      setFeeForm({
        code: `FEE-${Date.now().toString().slice(-4)}`,
        nameKm: '',
        nameEn: '',
        feeType: 'TUITION',
        amount: 60,
        currency: 'USD',
        frequency: 'MONTHLY',
        isActive: 1,
      });
    }
    setShowFeeModal(true);
  };

  const handleOpenDiscountModal = (disc?: DiscountRuleDto) => {
    if (disc) {
      setEditingDiscountId(disc.id);
      setDiscountForm({
        code: disc.code,
        name: disc.name,
        discountType: disc.discountType,
        discountValue: disc.discountValue,
        currency: disc.currency,
        description: disc.description || '',
        isActive: disc.isActive,
      });
    } else {
      setEditingDiscountId(null);
      setDiscountForm({
        code: `DISC-${Date.now().toString().slice(-4)}`,
        name: '',
        discountType: 'PERCENT',
        discountValue: 10,
        currency: 'USD',
        description: '',
        isActive: 1,
      });
    }
    setShowDiscountModal(true);
  };

  const handleTriggerBulkGenerate = () => {
    if (!bulkClassId || !currentAcademicYear) {
      setNotification({ type: 'error', message: 'សូមជ្រើសរើសថ្នាក់រៀន និងឆ្នាំសិក្សាជាមុនសិន!' });
      return;
    }
    bulkGenerateMutation.mutate({
      classId: bulkClassId,
      academicYearId: currentAcademicYear.id,
      billingMonth: bulkMonth,
    });
  };

  return (
    <div className="space-y-6">
      {/* Header Banner */}
      <div className="bg-gradient-to-r from-emerald-800 to-teal-900 rounded-2xl p-6 text-white shadow-lg">
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
          <div>
            <div className="flex items-center gap-3 mb-2">
              <span className="p-2.5 bg-white/10 rounded-xl backdrop-blur-sm">
                <DollarSign className="w-6 h-6 text-emerald-300" />
              </span>
              <h1 className="text-2xl font-bold font-moul tracking-wide">កំណត់តម្លៃសិក្សា & វិក្កយបត្រ</h1>
            </div>
            <p className="text-emerald-100/90 text-sm font-khmer">
              គ្រប់គ្រងប្រភេទថ្លៃសិក្សា សេវាកម្ម ច្បាប់បញ្ចុះតម្លៃ និងការចេញវិក្កយបត្រជាក្រុមតាមថ្នាក់រៀន
            </p>
          </div>

          {/* Current Exchange Rate Card */}
          <div className="bg-white/10 backdrop-blur-md px-4 py-3 rounded-xl border border-white/15 flex items-center gap-4">
            <div>
              <div className="text-[11px] text-emerald-200 font-khmer uppercase tracking-wider">អត្រាប្តូរប្រាក់ថ្ងៃនេះ</div>
              <div className="text-lg font-bold font-mono text-white">
                1 USD = {exchangeRate ? Number(exchangeRate.usdToKhr).toLocaleString() : '4,100'} ៛
              </div>
            </div>
            <button
              onClick={() => {
                setNewRate(exchangeRate ? exchangeRate.usdToKhr : 4100);
                setShowRateModal(true);
              }}
              className="p-2 bg-emerald-700/60 hover:bg-emerald-600/80 rounded-lg text-emerald-100 transition shadow-sm"
              title="កែប្រែអត្រាប្តូរប្រាក់"
            >
              <Edit2 className="w-4 h-4" />
            </button>
          </div>
        </div>
      </div>

      {/* Notification Banner */}
      {notification && (
        <div
          className={`p-4 rounded-xl flex items-center justify-between font-khmer text-sm animate-fade-in ${
            notification.type === 'success'
              ? 'bg-emerald-50 text-emerald-800 border border-emerald-200'
              : 'bg-red-50 text-red-800 border border-red-200'
          }`}
        >
          <div className="flex items-center gap-3">
            {notification.type === 'success' ? (
              <CheckCircle2 className="w-5 h-5 text-emerald-600 flex-shrink-0" />
            ) : (
              <AlertCircle className="w-5 h-5 text-red-600 flex-shrink-0" />
            )}
            <span>{notification.message}</span>
          </div>
          <button onClick={() => setNotification(null)} className="text-gray-400 hover:text-gray-600">
            <X className="w-4 h-4" />
          </button>
        </div>
      )}

      {/* Tabs Bar */}
      <div className="flex items-center gap-2 border-b border-gray-200 pb-2">
        <button
          onClick={() => setActiveTab('fees')}
          className={`px-4 py-2.5 rounded-lg text-sm font-medium font-khmer flex items-center gap-2 transition ${
            activeTab === 'fees'
              ? 'bg-emerald-600 text-white shadow-sm'
              : 'text-gray-600 hover:bg-gray-100'
          }`}
        >
          <DollarSign className="w-4 h-4" />
          <span>ប្រភេទថ្លៃសិក្សា & សេវាកម្ម ({feeItems.length})</span>
        </button>

        <button
          onClick={() => setActiveTab('discounts')}
          className={`px-4 py-2.5 rounded-lg text-sm font-medium font-khmer flex items-center gap-2 transition ${
            activeTab === 'discounts'
              ? 'bg-emerald-600 text-white shadow-sm'
              : 'text-gray-600 hover:bg-gray-100'
          }`}
        >
          <TrendingUp className="w-4 h-4" />
          <span>ច្បាប់បញ្ចុះតម្លៃ ({discountRules.length})</span>
        </button>

        <button
          onClick={() => setActiveTab('invoices')}
          className={`px-4 py-2.5 rounded-lg text-sm font-medium font-khmer flex items-center gap-2 transition ${
            activeTab === 'invoices'
              ? 'bg-emerald-600 text-white shadow-sm'
              : 'text-gray-600 hover:bg-gray-100'
          }`}
        >
          <Receipt className="w-4 h-4" />
          <span>វិក្កយបត្រ & ចេញជាក្រុម ({invoices.length})</span>
        </button>
      </div>

      {/* ============================================================== */}
      {/* TAB 1: ថ្លៃសិក្សា & សេវាកម្ម (Fee Items) */}
      {/* ============================================================== */}
      {activeTab === 'fees' && (
        <div className="bg-white rounded-2xl shadow-sm border border-gray-200 p-6 space-y-4">
          <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-4 border-b border-gray-100">
            <div>
              <h2 className="text-base font-bold text-gray-900 font-khmer">បញ្ជីប្រភេទថ្លៃសិក្សា និងសេវាកម្ម</h2>
              <p className="text-xs text-gray-500 font-khmer mt-0.5">
                កំណត់ថ្លៃសិក្សាប្រចាំខែ សេវាកម្មបន្ថែម ឯកសណ្ឋាន និងសៀវភៅពុម្ព
              </p>
            </div>
            <button
              onClick={() => handleOpenFeeModal()}
              className="px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white rounded-xl text-sm font-medium font-khmer flex items-center gap-2 shadow-sm transition"
            >
              <Plus className="w-4 h-4" />
              <span>បន្ថែមថ្លៃសិក្សាថ្មី</span>
            </button>
          </div>

          <div className="overflow-x-auto">
            <table className="w-full text-xs font-khmer text-left">
              <thead className="bg-gray-50 text-gray-700 uppercase font-medium">
                <tr>
                  <th className="py-3 px-4">កូដសម្គាល់</th>
                  <th className="py-3 px-4">ឈ្មោះថ្លៃសិក្សា / សេវាកម្ម</th>
                  <th className="py-3 px-4">ប្រភេទ</th>
                  <th className="py-3 px-4 text-right">តម្លៃ</th>
                  <th className="py-3 px-4">កាលកំណត់បង់</th>
                  <th className="py-3 px-4">កម្រិតថ្នាក់</th>
                  <th className="py-3 px-4 text-center">ស្ថានភាព</th>
                  <th className="py-3 px-4 text-right">សកម្មភាព</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {isLoadingFees ? (
                  <tr>
                    <td colSpan={8} className="py-8 text-center text-gray-400">
                      កំពុងទាញយកទិន្នន័យ...
                    </td>
                  </tr>
                ) : feeItems.length === 0 ? (
                  <tr>
                    <td colSpan={8} className="py-8 text-center text-gray-400">
                      មិនទាន់មានទិន្នន័យថ្លៃសិក្សានៅឡើយទេ។
                    </td>
                  </tr>
                ) : (
                  feeItems.map((fee) => (
                    <tr key={fee.id} className="hover:bg-gray-50/60 transition">
                      <td className="py-3 px-4 font-mono font-bold text-indigo-700">{fee.code}</td>
                      <td className="py-3 px-4">
                        <div className="font-semibold text-gray-900">{fee.nameKm}</div>
                        {fee.nameEn && <div className="text-[11px] text-gray-400 font-sans">{fee.nameEn}</div>}
                      </td>
                      <td className="py-3 px-4">
                        <span
                          className={`px-2 py-0.5 rounded text-[11px] font-medium ${
                            fee.feeType === 'TUITION'
                              ? 'bg-emerald-50 text-emerald-700 border border-emerald-200'
                              : fee.feeType === 'SERVICE'
                              ? 'bg-blue-50 text-blue-700 border border-blue-200'
                              : fee.feeType === 'UNIFORM'
                              ? 'bg-amber-50 text-amber-700 border border-amber-200'
                              : 'bg-purple-50 text-purple-700 border border-purple-200'
                          }`}
                        >
                          {fee.feeType === 'TUITION'
                            ? 'ថ្លៃសិក្សា'
                            : fee.feeType === 'SERVICE'
                            ? 'សេវាកម្ម'
                            : fee.feeType === 'UNIFORM'
                            ? 'ឯកសណ្ឋាន'
                            : fee.feeType === 'BOOK'
                            ? 'សៀវភៅ'
                            : 'ផ្សេងៗ'}
                        </span>
                      </td>
                      <td className="py-3 px-4 text-right font-mono font-bold text-gray-900 text-sm">
                        ${Number(fee.amount).toFixed(2)}
                      </td>
                      <td className="py-3 px-4 text-gray-600">
                        {fee.frequency === 'MONTHLY'
                          ? 'ប្រចាំខែ'
                          : fee.frequency === 'TERM'
                          ? 'ប្រចាំឆមាស'
                          : fee.frequency === 'YEARLY'
                          ? 'ប្រចាំឆ្នាំ'
                          : 'ម្តងគត់'}
                      </td>
                      <td className="py-3 px-4 text-gray-700">
                        {fee.gradeName ? (
                          <span className="font-medium text-indigo-800">{fee.gradeName}</span>
                        ) : (
                          <span className="text-gray-400">គ្រប់ថ្នាក់ទាំងអស់</span>
                        )}
                      </td>
                      <td className="py-3 px-4 text-center">
                        <span
                          className={`px-2 py-0.5 rounded-full text-[10px] font-semibold ${
                            fee.isActive === 1
                              ? 'bg-emerald-100 text-emerald-800'
                              : 'bg-gray-100 text-gray-600'
                          }`}
                        >
                          {fee.isActive === 1 ? 'សកម្ម' : 'អសកម្ម'}
                        </span>
                      </td>
                      <td className="py-3 px-4 text-right">
                        <div className="flex items-center justify-end gap-1.5">
                          <button
                            onClick={() => handleOpenFeeModal(fee)}
                            className="p-1.5 text-indigo-600 hover:bg-indigo-50 rounded-lg transition"
                            title="កែប្រែ"
                          >
                            <Edit2 className="w-3.5 h-3.5" />
                          </button>
                          <button
                            onClick={() => {
                              if (confirm(`តើអ្នកពិតជាចង់លុបថ្លៃសិក្សា "${fee.nameKm}" មែនទេ?`)) {
                                deleteFeeMutation.mutate(fee.id);
                              }
                            }}
                            className="p-1.5 text-red-600 hover:bg-red-50 rounded-lg transition"
                            title="លុប"
                          >
                            <Trash2 className="w-3.5 h-3.5" />
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* ============================================================== */}
      {/* TAB 2: ច្បាប់បញ្ចុះតម្លៃ (Discount Rules) */}
      {/* ============================================================== */}
      {activeTab === 'discounts' && (
        <div className="bg-white rounded-2xl shadow-sm border border-gray-200 p-6 space-y-4">
          <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-4 border-b border-gray-100">
            <div>
              <h2 className="text-base font-bold text-gray-900 font-khmer">បញ្ជីច្បាប់បញ្ចុះតម្លៃ</h2>
              <p className="text-xs text-gray-500 font-khmer mt-0.5">
                គ្រប់គ្រងការបញ្ចុះតម្លៃជាភាគរយ (%) ឬជាទឹកប្រាក់ថេរ ($)
              </p>
            </div>
            <button
              onClick={() => handleOpenDiscountModal()}
              className="px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white rounded-xl text-sm font-medium font-khmer flex items-center gap-2 shadow-sm transition"
            >
              <Plus className="w-4 h-4" />
              <span>បន្ថែមច្បាប់បញ្ចុះតម្លៃ</span>
            </button>
          </div>

          <div className="overflow-x-auto">
            <table className="w-full text-xs font-khmer text-left">
              <thead className="bg-gray-50 text-gray-700 uppercase font-medium">
                <tr>
                  <th className="py-3 px-4">កូដសម្គាល់</th>
                  <th className="py-3 px-4">ឈ្មោះច្បាប់បញ្ចុះតម្លៃ</th>
                  <th className="py-3 px-4">ប្រភេទ</th>
                  <th className="py-3 px-4 text-right">តម្លៃបញ្ចុះ</th>
                  <th className="py-3 px-4">ពិពណ៌នា</th>
                  <th className="py-3 px-4 text-center">ស្ថានភាព</th>
                  <th className="py-3 px-4 text-right">សកម្មភាព</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {isLoadingDiscounts ? (
                  <tr>
                    <td colSpan={7} className="py-8 text-center text-gray-400">
                      កំពុងទាញយកទិន្នន័យ...
                    </td>
                  </tr>
                ) : discountRules.length === 0 ? (
                  <tr>
                    <td colSpan={7} className="py-8 text-center text-gray-400">
                      មិនទាន់មានច្បាប់បញ្ចុះតម្លៃនៅឡើយទេ។
                    </td>
                  </tr>
                ) : (
                  discountRules.map((disc) => (
                    <tr key={disc.id} className="hover:bg-gray-50/60 transition">
                      <td className="py-3 px-4 font-mono font-bold text-indigo-700">{disc.code}</td>
                      <td className="py-3 px-4 font-semibold text-gray-900">{disc.name}</td>
                      <td className="py-3 px-4">
                        <span
                          className={`px-2 py-0.5 rounded text-[11px] font-medium ${
                            disc.discountType === 'PERCENT'
                              ? 'bg-blue-50 text-blue-700 border border-blue-200'
                              : 'bg-emerald-50 text-emerald-700 border border-emerald-200'
                          }`}
                        >
                          {disc.discountType === 'PERCENT' ? 'ភាគរយ (%)' : 'ថេរជាទឹកប្រាក់ ($)'}
                        </span>
                      </td>
                      <td className="py-3 px-4 text-right font-mono font-bold text-emerald-700 text-sm">
                        {disc.discountType === 'PERCENT'
                          ? `${Number(disc.discountValue).toFixed(0)}%`
                          : `$${Number(disc.discountValue).toFixed(2)}`}
                      </td>
                      <td className="py-3 px-4 text-gray-500 max-w-xs truncate">{disc.description || '—'}</td>
                      <td className="py-3 px-4 text-center">
                        <span
                          className={`px-2 py-0.5 rounded-full text-[10px] font-semibold ${
                            disc.isActive === 1
                              ? 'bg-emerald-100 text-emerald-800'
                              : 'bg-gray-100 text-gray-600'
                          }`}
                        >
                          {disc.isActive === 1 ? 'សកម្ម' : 'អសកម្ម'}
                        </span>
                      </td>
                      <td className="py-3 px-4 text-right">
                        <div className="flex items-center justify-end gap-1.5">
                          <button
                            onClick={() => handleOpenDiscountModal(disc)}
                            className="p-1.5 text-indigo-600 hover:bg-indigo-50 rounded-lg transition"
                            title="កែប្រែ"
                          >
                            <Edit2 className="w-3.5 h-3.5" />
                          </button>
                          <button
                            onClick={() => {
                              if (confirm(`តើអ្នកពិតជាចង់លុបច្បាប់បញ្ចុះតម្លៃ "${disc.name}" មែនទេ?`)) {
                                deleteDiscountMutation.mutate(disc.id);
                              }
                            }}
                            className="p-1.5 text-red-600 hover:bg-red-50 rounded-lg transition"
                            title="លុប"
                          >
                            <Trash2 className="w-3.5 h-3.5" />
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* ============================================================== */}
      {/* TAB 3: វិក្កយបត្រ & ចេញជាក្រុម (Invoices & Bulk Generation) */}
      {/* ============================================================== */}
      {activeTab === 'invoices' && (
        <div className="space-y-6">
          {/* Bulk Generation Card */}
          <div className="bg-white rounded-2xl shadow-sm border border-gray-200 p-6">
            <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 pb-4 border-b border-gray-100">
              <div>
                <h2 className="text-base font-bold text-gray-900 font-khmer flex items-center gap-2">
                  <Receipt className="w-5 h-5 text-emerald-600" />
                  <span>ចេញវិក្កយបត្រទាំងថ្នាក់ប្រចាំខែ (Bulk Generate)</span>
                </h2>
                <p className="text-xs text-gray-500 font-khmer mt-0.5">
                  បង្កើតវិក្កយបត្រស្វ័យប្រវត្តិតាមថ្នាក់រៀន និងខែសិក្សា ដោយមិនបង្កើតស្ទួន (Duplicate Prevention)
                </p>
              </div>

              <div className="flex items-center gap-3">
                <button
                  onClick={handleTriggerBulkGenerate}
                  disabled={bulkGenerateMutation.isPending}
                  className="px-5 py-2.5 bg-indigo-600 hover:bg-indigo-700 disabled:bg-gray-300 text-white rounded-xl text-sm font-medium font-khmer flex items-center gap-2 shadow-sm transition"
                >
                  <RefreshCw className={`w-4 h-4 ${bulkGenerateMutation.isPending ? 'animate-spin' : ''}`} />
                  <span>ចេញវិក្កយបត្រទាំងថ្នាក់</span>
                </button>
              </div>
            </div>

            {/* Filter / Controls */}
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4 pt-4">
              <div>
                <label className="block text-xs font-medium text-gray-600 font-khmer mb-1">
                  ជ្រើសរើសថ្នាក់រៀន
                </label>
                <select
                  value={bulkClassId || ''}
                  onChange={(e) => setBulkClassId(Number(e.target.value))}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm font-khmer bg-white focus:ring-2 focus:ring-emerald-500"
                >
                  {classes.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.name} ({c.gradeName || 'កម្រិតថ្នាក់'})
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-xs font-medium text-gray-600 font-khmer mb-1">
                  ជ្រើសរើសខែបង់ប្រាក់
                </label>
                <select
                  value={bulkMonth}
                  onChange={(e) => setBulkMonth(e.target.value)}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm font-khmer bg-white focus:ring-2 focus:ring-emerald-500"
                >
                  <option value="2026-10">ខែតុលា ឆ្នាំ ២០២៦ (10/2026)</option>
                  <option value="2026-11">ខែវិច្ឆិកា ឆ្នាំ ២០២៦ (11/2026)</option>
                  <option value="2026-12">ខែធ្នូ ឆ្នាំ ២០២៦ (12/2026)</option>
                  <option value="2027-01">ខែមករា ឆ្នាំ ២០២៧ (01/2027)</option>
                </select>
              </div>

              <div className="flex items-end">
                <button
                  onClick={() => refetchInvoices()}
                  className="w-full px-4 py-2 border border-gray-300 text-gray-700 hover:bg-gray-50 rounded-lg text-sm font-khmer flex items-center justify-center gap-2 transition"
                >
                  <RefreshCw className="w-4 h-4 text-gray-500" />
                  <span>ផ្ទុកបញ្ជីឡើងវិញ</span>
                </button>
              </div>
            </div>

            {/* Bulk Result Banner */}
            {bulkResult && (
              <div className="mt-4 p-4 rounded-xl bg-indigo-50/80 border border-indigo-200 text-xs font-khmer">
                <div className="font-semibold text-indigo-900 mb-1">{bulkResult.message}</div>
                {bulkResult.skipped > 0 && (
                  <div className="text-indigo-700">
                    សិស្សដែលត្រូវបានរំលងស្ទួន៖ {bulkResult.skippedNames.join(', ')}
                  </div>
                )}
              </div>
            )}
          </div>

          {/* Invoices List Table */}
          <div className="bg-white rounded-2xl shadow-sm border border-gray-200 p-6 space-y-4">
            <div className="flex items-center justify-between pb-4 border-b border-gray-100">
              <h3 className="text-base font-bold text-gray-900 font-khmer">
                បញ្ជីវិក្កយបត្រក្នុងខែ {bulkMonth} ({invoices.length} សន្លឹក)
              </h3>
            </div>

            <div className="overflow-x-auto">
              <table className="w-full text-xs font-khmer text-left">
                <thead className="bg-gray-50 text-gray-700 uppercase font-medium">
                  <tr>
                    <th className="py-3 px-3">លេខវិក្កយបត្រ</th>
                    <th className="py-3 px-3">អត្តលេខ & ឈ្មោះសិស្ស</th>
                    <th className="py-3 px-3">ថ្នាក់</th>
                    <th className="py-3 px-3">កាលបរិច្ឆេទចេញ</th>
                    <th className="py-3 px-3">ថ្ងៃផុតកំណត់</th>
                    <th className="py-3 px-3 text-right">សរុប</th>
                    <th className="py-3 px-3 text-right">បានបង់</th>
                    <th className="py-3 px-3 text-right">នៅខ្វះ</th>
                    <th className="py-3 px-3 text-center">ស្ថានភាព</th>
                    <th className="py-3 px-3 text-right">សកម្មភាព</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100">
                  {isLoadingInvoices ? (
                    <tr>
                      <td colSpan={10} className="py-8 text-center text-gray-400">
                        កំពុងទាញយកបញ្ជីវិក្កយបត្រ...
                      </td>
                    </tr>
                  ) : invoices.length === 0 ? (
                    <tr>
                      <td colSpan={10} className="py-8 text-center text-gray-400">
                        មិនទាន់មានវិក្កយបត្រសម្រាប់ថ្នាក់នេះក្នុងខែ {bulkMonth} ឡើយ។ សូមចុច "ចេញវិក្កយបត្រទាំងថ្នាក់"។
                      </td>
                    </tr>
                  ) : (
                    invoices.map((inv) => (
                      <tr key={inv.id} className="hover:bg-gray-50/60 transition">
                        <td className="py-3 px-3 font-mono font-bold text-indigo-700">{inv.invoiceNo}</td>
                        <td className="py-3 px-3">
                          <div className="font-semibold text-gray-900">{inv.studentNameKm}</div>
                          <div className="text-[11px] text-gray-400 font-mono">{inv.studentCode}</div>
                        </td>
                        <td className="py-3 px-3 text-gray-700">{inv.className || '—'}</td>
                        <td className="py-3 px-3 text-gray-600">{inv.issueDate}</td>
                        <td className="py-3 px-3">
                          <span className={inv.overdue ? 'font-bold text-red-600' : 'text-gray-600'}>
                            {inv.dueDate}
                          </span>
                        </td>
                        <td className="py-3 px-3 text-right font-mono font-bold text-gray-900">
                          ${Number(inv.totalAmount).toFixed(2)}
                        </td>
                        <td className="py-3 px-3 text-right font-mono font-medium text-emerald-700">
                          ${Number(inv.paidAmount).toFixed(2)}
                        </td>
                        <td className="py-3 px-3 text-right font-mono font-bold text-amber-700">
                          ${Number(inv.balanceAmount).toFixed(2)}
                        </td>
                        <td className="py-3 px-3 text-center">
                          <span
                            className={`px-2 py-0.5 rounded-full text-[10px] font-bold ${
                              inv.status === 'PAID'
                                ? 'bg-emerald-100 text-emerald-800'
                                : inv.status === 'PARTIAL'
                                ? 'bg-blue-100 text-blue-800'
                                : inv.status === 'UNPAID'
                                ? 'bg-amber-100 text-amber-800'
                                : 'bg-gray-200 text-gray-600 line-through'
                            }`}
                          >
                            {inv.status === 'PAID'
                              ? 'រួចរាល់'
                              : inv.status === 'PARTIAL'
                              ? 'បង់ខ្លះ'
                              : inv.status === 'UNPAID'
                              ? 'មិនទាន់បង់'
                              : 'លុបចោល'}
                          </span>
                        </td>
                        <td className="py-3 px-3 text-right">
                          {inv.status !== 'CANCELLED' && inv.paidAmount === 0 && (
                            <button
                              onClick={() => {
                                setCancelModalInvoice(inv);
                                setCancelReason('');
                              }}
                              className="px-2.5 py-1 text-red-600 hover:bg-red-50 rounded border border-red-200 text-[11px] font-khmer transition"
                            >
                              លុបចោល
                            </button>
                          )}
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {/* ============================================================== */}
      {/* MODAL 1: កែប្រែអត្រាប្តូរប្រាក់ (Exchange Rate Modal) */}
      {/* ============================================================== */}
      {showRateModal && (
        <div className="fixed inset-0 z-50 bg-black/50 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl shadow-xl max-w-sm w-full p-6 space-y-4 font-khmer">
            <div className="flex items-center justify-between pb-3 border-b border-gray-100">
              <h3 className="font-bold text-gray-900 text-sm">កែប្រែអត្រាប្តូរប្រាក់ប្រចាំថ្ងៃ</h3>
              <button onClick={() => setShowRateModal(false)} className="text-gray-400 hover:text-gray-600">
                <X className="w-4 h-4" />
              </button>
            </div>
            <div>
              <label className="block text-xs font-medium text-gray-700 mb-1">
                អត្រា 1 ដុល្លារ (USD) ស្មើនឹងរៀល (KHR)
              </label>
              <input
                type="number"
                value={newRate}
                onChange={(e) => setNewRate(Number(e.target.value))}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm font-mono focus:ring-2 focus:ring-emerald-500"
              />
            </div>
            <div className="flex justify-end gap-2 pt-2">
              <button
                onClick={() => setShowRateModal(false)}
                className="px-4 py-2 border border-gray-300 rounded-lg text-xs text-gray-700 hover:bg-gray-50"
              >
                បោះបង់
              </button>
              <button
                onClick={() => updateRateMutation.mutate(newRate)}
                disabled={updateRateMutation.isPending}
                className="px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white rounded-lg text-xs font-medium"
              >
                រក្សាទុក
              </button>
            </div>
          </div>
        </div>
      )}

      {/* ============================================================== */}
      {/* MODAL 2: បង្កើត/កែប្រែថ្លៃសិក្សា (Fee Item Modal) */}
      {/* ============================================================== */}
      {showFeeModal && (
        <div className="fixed inset-0 z-50 bg-black/50 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl shadow-xl max-w-lg w-full p-6 space-y-4 font-khmer max-h-[90vh] overflow-y-auto">
            <div className="flex items-center justify-between pb-3 border-b border-gray-100">
              <h3 className="font-bold text-gray-900 text-sm">
                {editingFeeId ? 'កែប្រែថ្លៃសិក្សា / សេវាកម្ម' : 'បន្ថែមថ្លៃសិក្សាថ្មី'}
              </h3>
              <button onClick={() => setShowFeeModal(false)} className="text-gray-400 hover:text-gray-600">
                <X className="w-4 h-4" />
              </button>
            </div>

            <div className="space-y-3 text-xs">
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block font-medium text-gray-700 mb-1">កូដសម្គាល់ *</label>
                  <input
                    type="text"
                    value={feeForm.code}
                    onChange={(e) => setFeeForm({ ...feeForm, code: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg font-mono"
                    required
                  />
                </div>
                <div>
                  <label className="block font-medium text-gray-700 mb-1">ប្រភេទ *</label>
                  <select
                    value={feeForm.feeType}
                    onChange={(e) => setFeeForm({ ...feeForm, feeType: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg bg-white"
                  >
                    <option value="TUITION">ថ្លៃសិក្សា (Tuition)</option>
                    <option value="SERVICE">សេវាកម្ម (Service)</option>
                    <option value="UNIFORM">ឯកសណ្ឋាន (Uniform)</option>
                    <option value="BOOK">សៀវភៅ (Book)</option>
                    <option value="OTHER">ផ្សេងៗ (Other)</option>
                  </select>
                </div>
              </div>

              <div>
                <label className="block font-medium text-gray-700 mb-1">ឈ្មោះជាភាសាខ្មែរ *</label>
                <input
                  type="text"
                  value={feeForm.nameKm}
                  onChange={(e) => setFeeForm({ ...feeForm, nameKm: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg"
                  placeholder="ឧ. ថ្លៃសិក្សាប្រចាំខែ (ថ្នាក់ទី ៧)"
                  required
                />
              </div>

              <div>
                <label className="block font-medium text-gray-700 mb-1">ឈ្មោះជាអក្សរឡាតាំង (English)</label>
                <input
                  type="text"
                  value={feeForm.nameEn || ''}
                  onChange={(e) => setFeeForm({ ...feeForm, nameEn: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg font-sans"
                  placeholder="e.g. Monthly Tuition (Grade 7)"
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block font-medium text-gray-700 mb-1">តម្លៃទឹកប្រាក់ ($ USD) *</label>
                  <input
                    type="number"
                    step="0.01"
                    value={feeForm.amount}
                    onChange={(e) => setFeeForm({ ...feeForm, amount: Number(e.target.value) })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg font-mono"
                    required
                  />
                </div>
                <div>
                  <label className="block font-medium text-gray-700 mb-1">កាលកំណត់បង់</label>
                  <select
                    value={feeForm.frequency}
                    onChange={(e) => setFeeForm({ ...feeForm, frequency: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg bg-white"
                  >
                    <option value="MONTHLY">ប្រចាំខែ (Monthly)</option>
                    <option value="TERM">ប្រចាំឆមាស (Term)</option>
                    <option value="YEARLY">ប្រចាំឆ្នាំ (Yearly)</option>
                    <option value="ONE_TIME">ម្តងគត់ (One-time)</option>
                  </select>
                </div>
              </div>
            </div>

            <div className="flex justify-end gap-2 pt-3 border-t border-gray-100">
              <button
                onClick={() => setShowFeeModal(false)}
                className="px-4 py-2 border border-gray-300 rounded-lg text-xs text-gray-700 hover:bg-gray-50"
              >
                បោះបង់
              </button>
              <button
                onClick={() => saveFeeMutation.mutate(feeForm)}
                disabled={saveFeeMutation.isPending || !feeForm.nameKm}
                className="px-5 py-2 bg-emerald-600 hover:bg-emerald-700 text-white rounded-lg text-xs font-medium"
              >
                រក្សាទុក
              </button>
            </div>
          </div>
        </div>
      )}

      {/* ============================================================== */}
      {/* MODAL 3: បង្កើត/កែប្រែច្បាប់បញ្ចុះតម្លៃ (Discount Rule Modal) */}
      {/* ============================================================== */}
      {showDiscountModal && (
        <div className="fixed inset-0 z-50 bg-black/50 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl shadow-xl max-w-lg w-full p-6 space-y-4 font-khmer">
            <div className="flex items-center justify-between pb-3 border-b border-gray-100">
              <h3 className="font-bold text-gray-900 text-sm">
                {editingDiscountId ? 'កែប្រែច្បាប់បញ្ចុះតម្លៃ' : 'បន្ថែមច្បាប់បញ្ចុះតម្លៃថ្មី'}
              </h3>
              <button onClick={() => setShowDiscountModal(false)} className="text-gray-400 hover:text-gray-600">
                <X className="w-4 h-4" />
              </button>
            </div>

            <div className="space-y-3 text-xs">
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block font-medium text-gray-700 mb-1">កូដសម្គាល់ *</label>
                  <input
                    type="text"
                    value={discountForm.code}
                    onChange={(e) => setDiscountForm({ ...discountForm, code: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg font-mono"
                    required
                  />
                </div>
                <div>
                  <label className="block font-medium text-gray-700 mb-1">ប្រភេទបញ្ចុះតម្លៃ *</label>
                  <select
                    value={discountForm.discountType}
                    onChange={(e) => setDiscountForm({ ...discountForm, discountType: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg bg-white"
                  >
                    <option value="PERCENT">ភាគរយ (%)</option>
                    <option value="FIXED">ទឹកប្រាក់ថេរ ($)</option>
                  </select>
                </div>
              </div>

              <div>
                <label className="block font-medium text-gray-700 mb-1">ឈ្មោះច្បាប់បញ្ចុះតម្លៃ *</label>
                <input
                  type="text"
                  value={discountForm.name}
                  onChange={(e) => setDiscountForm({ ...discountForm, name: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg"
                  placeholder="ឧ. បញ្ចុះតម្លៃបងប្អូនបង្កើត ១០%"
                  required
                />
              </div>

              <div>
                <label className="block font-medium text-gray-700 mb-1">តម្លៃបញ្ចុះ *</label>
                <input
                  type="number"
                  step="0.01"
                  value={discountForm.discountValue}
                  onChange={(e) => setDiscountForm({ ...discountForm, discountValue: Number(e.target.value) })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg font-mono"
                  placeholder={discountForm.discountType === 'PERCENT' ? '10' : '20.00'}
                  required
                />
              </div>

              <div>
                <label className="block font-medium text-gray-700 mb-1">ការពិពណ៌នា</label>
                <textarea
                  value={discountForm.description || ''}
                  onChange={(e) => setDiscountForm({ ...discountForm, description: e.target.value })}
                  rows={2}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg"
                  placeholder="លក្ខខណ្ឌនៃការបញ្ចុះតម្លៃ..."
                />
              </div>
            </div>

            <div className="flex justify-end gap-2 pt-3 border-t border-gray-100">
              <button
                onClick={() => setShowDiscountModal(false)}
                className="px-4 py-2 border border-gray-300 rounded-lg text-xs text-gray-700 hover:bg-gray-50"
              >
                បោះបង់
              </button>
              <button
                onClick={() => saveDiscountMutation.mutate(discountForm)}
                disabled={saveDiscountMutation.isPending || !discountForm.name}
                className="px-5 py-2 bg-emerald-600 hover:bg-emerald-700 text-white rounded-lg text-xs font-medium"
              >
                រក្សាទុក
              </button>
            </div>
          </div>
        </div>
      )}

      {/* ============================================================== */}
      {/* MODAL 4: លុបចោលវិក្កយបត្រ (Cancel Invoice Modal) */}
      {/* ============================================================== */}
      {cancelModalInvoice && (
        <div className="fixed inset-0 z-50 bg-black/50 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl shadow-xl max-w-md w-full p-6 space-y-4 font-khmer">
            <div className="flex items-center gap-3 text-red-600 pb-3 border-b border-gray-100">
              <Ban className="w-5 h-5 flex-shrink-0" />
              <h3 className="font-bold text-gray-900 text-sm">
                លុបចោលវិក្កយបត្រ {cancelModalInvoice.invoiceNo}
              </h3>
            </div>

            <p className="text-xs text-gray-600">
              តើអ្នកពិតជាចង់លុបចោលវិក្កយបត្ររបស់សិស្ស <span className="font-semibold text-gray-900">{cancelModalInvoice.studentNameKm}</span> ចំនួន{' '}
              <span className="font-bold text-indigo-700 font-mono">${cancelModalInvoice.totalAmount}</span> នេះមែនទេ?
            </p>

            <div>
              <label className="block text-xs font-medium text-gray-700 mb-1">
                មូលហេតុលុបចោល (តម្រូវឱ្យបញ្ចូលសម្រាប់សវនកម្ម) *
              </label>
              <textarea
                value={cancelReason}
                onChange={(e) => setCancelReason(e.target.value)}
                rows={3}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg text-xs focus:ring-2 focus:ring-red-500"
                placeholder="ឧ. សិស្សផ្ទេរថ្នាក់, ចេញវិក្កយបត្រច្រឡំ..."
                required
              />
            </div>

            <div className="flex justify-end gap-2 pt-2">
              <button
                onClick={() => setCancelModalInvoice(null)}
                className="px-4 py-2 border border-gray-300 rounded-lg text-xs text-gray-700 hover:bg-gray-50"
              >
                បោះបង់
              </button>
              <button
                onClick={() =>
                  cancelInvoiceMutation.mutate({
                    id: cancelModalInvoice.id,
                    reason: cancelReason,
                  })
                }
                disabled={cancelInvoiceMutation.isPending || !cancelReason.trim()}
                className="px-4 py-2 bg-red-600 hover:bg-red-700 text-white rounded-lg text-xs font-medium transition"
              >
                បញ្ជាក់ការលុបចោល
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
