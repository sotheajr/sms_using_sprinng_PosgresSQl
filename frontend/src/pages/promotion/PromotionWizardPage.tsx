import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { promotionsApi } from '../../api/promotions';
import { academicYearsApi } from '../../api/academicYears';
import { classroomApi } from '../../api/classroom';
import {
  PromotionBatchDto,
  PromotionItemDto,
  ClassPromotionGroupDto,
  CreatePromotionBatchRequest,
  PromotionDecision,
  SchoolClassDto,
  AcademicYearDto,
} from '../../types';
import {
  GraduationCap,
  Award,
  ArrowRight,
  CheckCircle2,
  AlertTriangle,
  XCircle,
  Clock,
  User,
  Users,
  Search,
  Filter,
  Save,
  RefreshCw,
  ChevronDown,
  ChevronRight,
  ShieldCheck,
  FileCheck,
  Sparkles,
  Info,
} from 'lucide-react';

export const PromotionWizardPage: React.FC = () => {
  const queryClient = useQueryClient();

  // Wizard state
  const [selectedBatchId, setSelectedBatchId] = useState<number | null>(null);
  const [searchKeyword, setSearchKeyword] = useState<string>('');
  const [decisionFilter, setDecisionFilter] = useState<string>('ALL');
  const [openClassAccordions, setOpenClassAccordions] = useState<Record<number, boolean>>({});

  // Setup Form State
  const [fromYearId, setFromYearId] = useState<number | ''>('');
  const [toYearId, setToYearId] = useState<number | ''>('');
  const [passMark, setPassMark] = useState<number>(5.0);
  const [batchNotes, setBatchNotes] = useState<string>('');
  const [isConfirmApproveOpen, setIsConfirmApproveOpen] = useState(false);
  const [approveSuccessMsg, setApproveSuccessMsg] = useState<string | null>(null);

  // Queries
  const { data: yearsPage } = useQuery({
    queryKey: ['academic-years-all'],
    queryFn: () => academicYearsApi.searchAcademicYears({ size: 50 }),
  });
  const academicYears: AcademicYearDto[] = yearsPage?.content || [];

  const { data: batches = [], isLoading: isLoadingBatches } = useQuery({
    queryKey: ['promotion-batches'],
    queryFn: () => promotionsApi.getAllBatches(),
  });

  // Current selected batch
  const activeBatch = batches.find((b) => b.id === selectedBatchId) || batches.find((b) => b.status === 'DRAFT') || batches[0];

  // If activeBatch exists, fetch class preview
  const { data: classGroups = [], isLoading: isLoadingClasses } = useQuery({
    queryKey: ['promotion-batch-classes', activeBatch?.id],
    queryFn: () => (activeBatch ? promotionsApi.getBatchPreviewGroupedByClass(activeBatch.id) : Promise.resolve([])),
    enabled: !!activeBatch?.id,
  });

  // Target classes for dropdown
  const { data: targetClassesPage } = useQuery({
    queryKey: ['target-classes', activeBatch?.toYearId],
    queryFn: async () => {
      if (!activeBatch?.toYearId) return null;
      return classroomApi.getClasses({ academicYearId: activeBatch.toYearId, size: 100 });
    },
    enabled: !!activeBatch?.toYearId,
  });
  const targetClasses: SchoolClassDto[] = targetClassesPage?.content || [];

  // Mutations
  const createBatchMutation = useMutation({
    mutationFn: promotionsApi.createDraftBatch,
    onSuccess: (data) => {
      queryClient.invalidateQueries({ queryKey: ['promotion-batches'] });
      setSelectedBatchId(data.id);
      setApproveSuccessMsg(null);
    },
  });

  const updateItemMutation = useMutation({
    mutationFn: ({ itemId, decision, targetClassId, notes }: { itemId: number; decision: string; targetClassId?: number; notes?: string }) =>
      promotionsApi.updatePromotionItem(itemId, { decision, targetClassId, notes }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['promotion-batch-classes'] });
      queryClient.invalidateQueries({ queryKey: ['promotion-batches'] });
    },
  });

  const approveBatchMutation = useMutation({
    mutationFn: (batchId: number) => promotionsApi.approveBatch(batchId),
    onSuccess: (data) => {
      queryClient.invalidateQueries({ queryKey: ['promotion-batches'] });
      queryClient.invalidateQueries({ queryKey: ['promotion-batch-classes'] });
      setIsConfirmApproveOpen(false);
      setApproveSuccessMsg(`ការអនុម័តឡើងថ្នាក់ទទួលបានជោគជ័យ! សិស្សានុសិស្សត្រូវបានបង្កើតកំណត់ត្រាចុះឈ្មោះ (Enrollment) ថ្មីក្នុងឆ្នាំសិក្សា ${data.toYearName} ដោយរក្សាប្រវត្តិចាស់នៅដដែល។`);
    },
  });

  const cancelBatchMutation = useMutation({
    mutationFn: (batchId: number) => promotionsApi.cancelBatch(batchId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['promotion-batches'] });
      queryClient.invalidateQueries({ queryKey: ['promotion-batch-classes'] });
    },
  });

  const toggleAccordion = (classId: number) => {
    setOpenClassAccordions((prev) => ({
      ...prev,
      [classId]: prev[classId] === undefined ? false : !prev[classId],
    }));
  };

  const handleCreateDraft = (e: React.FormEvent) => {
    e.preventDefault();
    if (!fromYearId || !toYearId) {
      alert('សូមជ្រើសរើសឆ្នាំសិក្សាចាស់ និងឆ្នាំសិក្សាថ្មី!');
      return;
    }
    createBatchMutation.mutate({
      fromYearId: Number(fromYearId),
      toYearId: Number(toYearId),
      passMark: Number(passMark),
      notes: batchNotes.trim() || undefined,
    });
  };

  return (
    <div className="p-6 max-w-7xl mx-auto space-y-6">
      {/* Header */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 bg-white p-6 rounded-2xl shadow-sm border border-gray-100">
        <div>
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-xl bg-emerald-50 text-emerald-600 flex items-center justify-center font-bold">
              <GraduationCap className="w-5 h-5" />
            </div>
            <div>
              <h1 className="text-xl font-bold text-gray-900">ការឡើងថ្នាក់សិស្សប្រចាំឆ្នាំ</h1>
              <p className="text-sm text-gray-500">
                Student Promotion Wizard — គណនាមធ្យមភាគប្រចាំឆ្នាំ កំណត់សេចក្តីសម្រេចឡើងថ្នាក់ និងផ្ទេរសិស្សចូលឆ្នាំថ្មី
              </p>
            </div>
          </div>
        </div>

        {activeBatch && (
          <div className="flex items-center gap-2">
            <span
              className={`px-3 py-1 rounded-full text-xs font-semibold ${
                activeBatch.status === 'APPROVED'
                  ? 'bg-emerald-50 text-emerald-700 border border-emerald-200'
                  : activeBatch.status === 'CANCELLED'
                  ? 'bg-rose-50 text-rose-700 border border-rose-200'
                  : 'bg-amber-50 text-amber-700 border border-amber-200 animate-pulse'
              }`}
            >
              ស្ថានភាព៖ {activeBatch.status === 'APPROVED' ? 'អនុម័តរួច (APPROVED)' : activeBatch.status === 'CANCELLED' ? 'បានបោះបង់ (CANCELLED)' : 'សេចក្តីព្រាង (DRAFT)'}
            </span>
          </div>
        )}
      </div>

      {approveSuccessMsg && (
        <div className="p-4 bg-emerald-50 border border-emerald-200 text-emerald-800 rounded-2xl flex items-start gap-3 animate-in fade-in">
          <CheckCircle2 className="w-5 h-5 text-emerald-600 shrink-0 mt-0.5" />
          <div className="text-sm">
            <p className="font-bold">ជោគជ័យ!</p>
            <p>{approveSuccessMsg}</p>
          </div>
        </div>
      )}

      {/* STEP 1: CREATE OR SELECT PROMOTION BATCH */}
      <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-6 space-y-4">
        <div className="flex items-center gap-2 border-b border-gray-100 pb-3">
          <span className="w-6 h-6 rounded-full bg-blue-100 text-blue-700 flex items-center justify-center text-xs font-bold">
            ១
          </span>
          <h2 className="text-base font-bold text-gray-900">ជ្រើសរើសឆ្នាំសិក្សា & កំណត់ពិន្ទុមធ្យមភាគជាប់</h2>
        </div>

        <form onSubmit={handleCreateDraft} className="grid grid-cols-1 sm:grid-cols-4 gap-4 items-end">
          <div>
            <label className="block text-xs font-semibold text-gray-700 mb-1">
              ពីឆ្នាំសិក្សា (Source) <span className="text-red-500">*</span>
            </label>
            <select
              value={fromYearId}
              onChange={(e) => setFromYearId(e.target.value ? Number(e.target.value) : '')}
              className="w-full px-3 py-2 border border-gray-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white"
            >
              <option value="">-- ជ្រើសរើសឆ្នាំសិក្សា --</option>
              {academicYears.map((y) => (
                <option key={y.id} value={y.id}>
                  {y.name} {y.isCurrent ? '(បច្ចុប្បន្ន)' : ''}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 mb-1">
              ទៅឆ្នាំសិក្សាថ្មី (Target) <span className="text-red-500">*</span>
            </label>
            <select
              value={toYearId}
              onChange={(e) => setToYearId(e.target.value ? Number(e.target.value) : '')}
              className="w-full px-3 py-2 border border-gray-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white"
            >
              <option value="">-- ជ្រើសរើសឆ្នាំសិក្សា --</option>
              {academicYears.map((y) => (
                <option key={y.id} value={y.id}>
                  {y.name}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 mb-1">
              ពិន្ទុមធ្យមភាគជាប់ (Pass Mark)
            </label>
            <input
              type="number"
              step="0.01"
              min="0"
              max="10"
              value={passMark}
              onChange={(e) => setPassMark(Number(e.target.value))}
              className="w-full px-3 py-2 border border-gray-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
          </div>

          <div>
            <button
              type="submit"
              disabled={createBatchMutation.isPending}
              className="w-full flex items-center justify-center gap-2 px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white text-sm font-semibold rounded-xl shadow-sm transition-all disabled:opacity-50"
            >
              <Sparkles className="w-4 h-4" />
              {createBatchMutation.isPending ? 'កំពុងគណនា...' : 'ចាប់ផ្តើមរៀបចំឡើងថ្នាក់'}
            </button>
          </div>
        </form>
      </div>

      {/* STEP 2: PREVIEW & DECISION OVERRIDES */}
      {activeBatch && (
        <div className="space-y-6">
          {/* Summary KPI Cards */}
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
            <div className="bg-white border border-gray-100 p-4 rounded-2xl shadow-2xs">
              <p className="text-xs text-gray-500 font-medium">សិស្សសរុប (Total Students)</p>
              <p className="text-2xl font-bold text-gray-900 mt-1">{activeBatch.totalStudents}</p>
            </div>
            <div className="bg-emerald-50 border border-emerald-100 p-4 rounded-2xl">
              <p className="text-xs text-emerald-700 font-medium">ឡើងថ្នាក់ (Promote)</p>
              <p className="text-2xl font-bold text-emerald-700 mt-1">{activeBatch.promoteCount}</p>
            </div>
            <div className="bg-amber-50 border border-amber-100 p-4 rounded-2xl">
              <p className="text-xs text-amber-700 font-medium">ត្រួតថ្នាក់ (Retain)</p>
              <p className="text-2xl font-bold text-amber-700 mt-1">{activeBatch.retainCount}</p>
            </div>
            <div className="bg-blue-50 border border-blue-100 p-4 rounded-2xl">
              <p className="text-xs text-blue-700 font-medium">បញ្ចប់ការសិក្សា (Graduate)</p>
              <p className="text-2xl font-bold text-blue-700 mt-1">{activeBatch.graduateCount}</p>
            </div>
          </div>

          {/* Review Grid */}
          <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-6 space-y-4">
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-b border-gray-100 pb-4">
              <div className="flex items-center gap-2">
                <span className="w-6 h-6 rounded-full bg-blue-100 text-blue-700 flex items-center justify-center text-xs font-bold">
                  ២
                </span>
                <h2 className="text-base font-bold text-gray-900">
                  ពិនិត្យបញ្ជីលទ្ធផលឡើងថ្នាក់តាមថ្នាក់រៀន
                </h2>
              </div>

              <div className="flex items-center gap-3">
                <div className="relative w-64">
                  <Search className="w-4 h-4 absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
                  <input
                    type="text"
                    placeholder="ស្វែងរកតាមឈ្មោះ ឬអត្តលេខ..."
                    value={searchKeyword}
                    onChange={(e) => setSearchKeyword(e.target.value)}
                    className="w-full pl-9 pr-3 py-1.5 border border-gray-200 rounded-xl text-xs focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                </div>

                <select
                  value={decisionFilter}
                  onChange={(e) => setDecisionFilter(e.target.value)}
                  className="border border-gray-200 rounded-xl px-3 py-1.5 text-xs focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white"
                >
                  <option value="ALL">ការសម្រេចចិត្តទាំងអស់</option>
                  <option value="PROMOTE">ឡើងថ្នាក់ (PROMOTE)</option>
                  <option value="RETAIN">ត្រួតថ្នាក់ (RETAIN)</option>
                  <option value="GRADUATE">បញ្ចប់ការសិក្សា (GRADUATE)</option>
                </select>
              </div>
            </div>

            {/* Accordion Per Class */}
            {isLoadingClasses ? (
              <div className="py-12 text-center text-gray-400">កំពុងទាញយកទិន្នន័យ...</div>
            ) : classGroups.length === 0 ? (
              <div className="py-12 text-center text-gray-400">ពុំមានទិន្នន័យសិស្សក្នុងថ្នាក់ណាមួយឡើយ</div>
            ) : (
              classGroups.map((group) => {
                const isOpen = openClassAccordions[group.classId] !== false; // default open
                const groupItems = group.items || (group as any).students || [];
                const filteredItems = groupItems.filter((item: PromotionItemDto) => {
                  if (decisionFilter !== 'ALL' && item.decision !== decisionFilter) return false;
                  if (searchKeyword.trim()) {
                    const kw = searchKeyword.toLowerCase();
                    const matchNameKm = item.studentNameKm?.toLowerCase().includes(kw);
                    const matchNameEn = item.studentNameEn?.toLowerCase().includes(kw);
                    const matchCode = item.studentCode?.toLowerCase().includes(kw);
                    if (!matchNameKm && !matchNameEn && !matchCode) return false;
                  }
                  return true;
                });

                return (
                  <div key={group.classId} className="border border-gray-200 rounded-xl overflow-hidden mb-4">
                    {/* Accordion Header */}
                    <div
                      onClick={() => toggleAccordion(group.classId)}
                      className="bg-gray-50 px-4 py-3 flex items-center justify-between cursor-pointer hover:bg-gray-100/70 transition-colors"
                    >
                      <div className="flex items-center gap-3">
                        {isOpen ? <ChevronDown className="w-4 h-4 text-gray-500" /> : <ChevronRight className="w-4 h-4 text-gray-500" />}
                        <span className="font-bold text-gray-900 text-sm">{group.className}</span>
                        <span className="text-xs text-gray-500 font-medium">({group.gradeName})</span>
                      </div>

                      <div className="flex items-center gap-3 text-xs">
                        <span className="bg-gray-200/80 px-2 py-0.5 rounded-full text-gray-700 font-medium">
                          សរុប {group.totalStudents} នាក់
                        </span>
                        <span className="bg-emerald-100 text-emerald-800 px-2 py-0.5 rounded-full font-medium">
                          ឡើងថ្នាក់ {group.promoteCount}
                        </span>
                        <span className="bg-amber-100 text-amber-800 px-2 py-0.5 rounded-full font-medium">
                          ត្រួតថ្នាក់ {group.retainCount}
                        </span>
                        {group.graduateCount > 0 && (
                          <span className="bg-blue-100 text-blue-800 px-2 py-0.5 rounded-full font-medium">
                            បញ្ចប់ {group.graduateCount}
                          </span>
                        )}
                      </div>
                    </div>

                    {/* Table */}
                    {isOpen && (
                      <div className="overflow-x-auto">
                        <table className="w-full text-left border-collapse">
                          <thead>
                            <tr className="border-b border-gray-200 bg-white text-[11px] text-gray-500 font-semibold uppercase">
                              <th className="py-2.5 px-4 w-12 text-center">ល.រ</th>
                              <th className="py-2.5 px-4">អត្តលេខ</th>
                              <th className="py-2.5 px-4">ឈ្មោះសិស្ស</th>
                              <th className="py-2.5 px-4 text-center">ភេទ</th>
                              <th className="py-2.5 px-4 text-center">មធ្យមភាគប្រចាំឆ្នាំ</th>
                              <th className="py-2.5 px-4 text-center">ចំណាត់ថ្នាក់</th>
                              <th className="py-2.5 px-4">ការសម្រេចចិត្ត (Decision)</th>
                              <th className="py-2.5 px-4">ថ្នាក់គោលដៅ (Target Class)</th>
                            </tr>
                          </thead>
                          <tbody className="divide-y divide-gray-100 text-xs">
                            {filteredItems.map((item, idx) => {
                              const isPassing = (item.yearlyAverage || 0) >= activeBatch.passMark;
                              const isEditable = activeBatch.status === 'DRAFT';

                              return (
                                <tr key={item.id} className="hover:bg-blue-50/20 transition-colors">
                                  <td className="py-3 px-4 text-center text-gray-400 font-medium">{idx + 1}</td>
                                  <td className="py-3 px-4 font-mono font-medium text-gray-700">{item.studentCode}</td>
                                  <td className="py-3 px-4 font-semibold text-gray-900">
                                    {item.studentNameKm}
                                    {item.studentNameEn && (
                                      <span className="block text-[11px] font-normal text-gray-500">
                                        {item.studentNameEn}
                                      </span>
                                    )}
                                  </td>
                                  <td className="py-3 px-4 text-center text-gray-600">
                                    {item.gender === 'FEMALE' ? 'ស្រី' : 'ប្រុស'}
                                  </td>
                                  <td className="py-3 px-4 text-center">
                                    <span
                                      className={`inline-flex items-center px-2 py-0.5 rounded-full font-bold text-xs ${
                                        isPassing
                                          ? 'bg-emerald-50 text-emerald-700 border border-emerald-200'
                                          : 'bg-rose-50 text-rose-700 border border-rose-200'
                                      }`}
                                    >
                                      {item.yearlyAverage != null ? item.yearlyAverage.toFixed(2) : '—'}
                                    </span>
                                  </td>
                                  <td className="py-3 px-4 text-center font-bold text-gray-700">
                                    {item.yearlyRank != null ? `#${item.yearlyRank}` : '—'}
                                  </td>
                                  <td className="py-3 px-4">
                                    {isEditable ? (
                                      <select
                                        value={item.decision}
                                        onChange={(e) => {
                                          const newDec = e.target.value as PromotionDecision;
                                          updateItemMutation.mutate({
                                            itemId: item.id,
                                            decision: newDec,
                                            targetClassId: newDec === 'GRADUATE' ? undefined : item.targetClassId,
                                          });
                                        }}
                                        className={`border rounded-lg px-2.5 py-1 text-xs font-semibold focus:outline-none focus:ring-2 focus:ring-blue-500 ${
                                          item.decision === 'PROMOTE'
                                            ? 'bg-emerald-50 text-emerald-800 border-emerald-300'
                                            : item.decision === 'RETAIN'
                                            ? 'bg-amber-50 text-amber-800 border-amber-300'
                                            : 'bg-blue-50 text-blue-800 border-blue-300'
                                        }`}
                                      >
                                        <option value="PROMOTE">ឡើងថ្នាក់ (PROMOTE)</option>
                                        <option value="RETAIN">ត្រួតថ្នាក់ (RETAIN)</option>
                                        <option value="GRADUATE">បញ្ចប់ការសិក្សា (GRADUATE)</option>
                                      </select>
                                    ) : (
                                      <span
                                        className={`inline-flex px-2 py-0.5 rounded-full text-xs font-semibold ${
                                          item.decision === 'PROMOTE'
                                            ? 'bg-emerald-50 text-emerald-700'
                                            : item.decision === 'RETAIN'
                                            ? 'bg-amber-50 text-amber-700'
                                            : 'bg-blue-50 text-blue-700'
                                        }`}
                                      >
                                        {item.decision === 'PROMOTE'
                                          ? 'ឡើងថ្នាក់'
                                          : item.decision === 'RETAIN'
                                          ? 'ត្រួតថ្នាក់'
                                          : 'បញ្ចប់ការសិក្សា'}
                                      </span>
                                    )}
                                  </td>
                                  <td className="py-3 px-4">
                                    {item.decision === 'GRADUATE' ? (
                                      <span className="text-gray-400 italic">គ្មាន (បញ្ចប់ការសិក្សា)</span>
                                    ) : isEditable ? (
                                      <select
                                        value={item.targetClassId || ''}
                                        onChange={(e) => {
                                          const tId = e.target.value ? Number(e.target.value) : undefined;
                                          updateItemMutation.mutate({
                                            itemId: item.id,
                                            decision: item.decision,
                                            targetClassId: tId,
                                          });
                                        }}
                                        className="w-full border border-gray-200 rounded-lg px-2 py-1 text-xs focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white"
                                      >
                                        <option value="">-- ជ្រើសរើសថ្នាក់គោលដៅ --</option>
                                        {targetClasses.map((tc) => (
                                          <option key={tc.id} value={tc.id}>
                                            {tc.name} ({tc.gradeName})
                                          </option>
                                        ))}
                                      </select>
                                    ) : (
                                      <span className="font-medium text-gray-800">{item.targetClassName || '—'}</span>
                                    )}
                                  </td>
                                </tr>
                              );
                            })}
                          </tbody>
                        </table>
                      </div>
                    )}
                  </div>
                );
              })
            )}

            {/* STEP 3: ACTION BUTTONS BAR */}
            {activeBatch.status === 'DRAFT' && (
              <div className="flex flex-col sm:flex-row items-center justify-between gap-4 pt-4 border-t border-gray-100">
                <button
                  type="button"
                  onClick={() => {
                    if (window.confirm('តើអ្នកពិតជាចង់បោះបង់ដំណើរការឡើងថ្នាក់សេចក្តីព្រាងនេះមែនទេ? (ទិន្នន័យចាស់មិនរងផលប៉ះពាល់ឡើយ)')) {
                      cancelBatchMutation.mutate(activeBatch.id);
                    }
                  }}
                  disabled={cancelBatchMutation.isPending}
                  className="flex items-center gap-1.5 px-4 py-2 border border-rose-200 text-rose-600 hover:bg-rose-50 rounded-xl text-xs font-semibold transition-colors"
                >
                  <XCircle className="w-4 h-4" />
                  បោះបង់សេចក្តីព្រាង (Cancel Draft)
                </button>

                <button
                  type="button"
                  onClick={() => setIsConfirmApproveOpen(true)}
                  disabled={approveBatchMutation.isPending}
                  className="flex items-center gap-2 px-6 py-2.5 bg-emerald-600 hover:bg-emerald-700 text-white rounded-xl text-sm font-bold shadow-md transition-all"
                >
                  <ShieldCheck className="w-5 h-5" />
                  អនុម័តឡើងថ្នាក់ (SCHOOL_DIRECTOR Approves)
                </button>
              </div>
            )}
          </div>
        </div>
      )}

      {/* HISTORICAL PROMOTION BATCHES TABLE */}
      <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-6 space-y-4">
        <h3 className="font-bold text-gray-900 text-base">ប្រវត្តិដំណើរការឡើងថ្នាក់ (Promotion Batches History)</h3>
        <div className="overflow-x-auto">
          <table className="w-full text-left border-collapse">
            <thead>
              <tr className="border-b border-gray-200 bg-gray-50/50 text-xs text-gray-600 font-semibold">
                <th className="py-3 px-4">លេខសម្គាល់</th>
                <th className="py-3 px-4">ពីឆ្នាំសិក្សា</th>
                <th className="py-3 px-4">ទៅឆ្នាំសិក្សា</th>
                <th className="py-3 px-4 text-center">ពិន្ទុមធ្យមភាគ</th>
                <th className="py-3 px-4 text-center">សិស្សសរុប</th>
                <th className="py-3 px-4 text-center">ស្ថានភាព</th>
                <th className="py-3 px-4">អ្នកអនុម័ត</th>
                <th className="py-3 px-4 text-right">សកម្មភាព</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100 text-sm">
              {batches.length === 0 ? (
                <tr>
                  <td colSpan={8} className="py-8 text-center text-gray-400">
                    ពុំទាន់មានប្រវត្តិដំណើរការឡើងថ្នាក់ឡើយ
                  </td>
                </tr>
              ) : (
                batches.map((b) => (
                  <tr key={b.id} className="hover:bg-gray-50/60 transition-colors">
                    <td className="py-3 px-4 font-mono text-xs font-bold text-blue-600">#{b.id}</td>
                    <td className="py-3 px-4 font-medium text-gray-800">{b.fromYearName}</td>
                    <td className="py-3 px-4 font-medium text-gray-800">{b.toYearName}</td>
                    <td className="py-3 px-4 text-center font-mono font-bold text-xs">{b.passMark?.toFixed(2)}</td>
                    <td className="py-3 px-4 text-center font-bold text-gray-700">{b.totalStudents} នាក់</td>
                    <td className="py-3 px-4 text-center">
                      <span
                        className={`inline-flex px-2 py-0.5 rounded-full text-xs font-semibold ${
                          b.status === 'APPROVED'
                            ? 'bg-emerald-50 text-emerald-700'
                            : b.status === 'CANCELLED'
                            ? 'bg-rose-50 text-rose-700'
                            : 'bg-amber-50 text-amber-700'
                        }`}
                      >
                        {b.status}
                      </span>
                    </td>
                    <td className="py-3 px-4 text-xs text-gray-600">
                      {b.approvedBy ? `${b.approvedBy} (${b.approvedAt?.split('T')[0]})` : '—'}
                    </td>
                    <td className="py-3 px-4 text-right">
                      <button
                        onClick={() => setSelectedBatchId(b.id)}
                        className="px-3 py-1 bg-gray-100 hover:bg-blue-50 hover:text-blue-600 rounded-lg text-xs font-semibold transition-colors"
                      >
                        បើកមើល
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* CONFIRMATION APPROVAL MODAL */}
      {isConfirmApproveOpen && activeBatch && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-xs p-4">
          <div className="bg-white rounded-2xl shadow-xl w-full max-w-md overflow-hidden animate-in fade-in zoom-in-95 duration-150">
            <div className="p-6 text-center space-y-4">
              <div className="w-12 h-12 bg-emerald-100 text-emerald-600 rounded-full flex items-center justify-center mx-auto">
                <ShieldCheck className="w-7 h-7" />
              </div>
              <h3 className="text-lg font-bold text-gray-900">បញ្ជាក់ការអនុម័តឡើងថ្នាក់</h3>
              <p className="text-xs text-gray-600 text-left bg-gray-50 p-4 rounded-xl leading-relaxed">
                ពេលលោក/លោកស្រីអនុម័ត៖
                <br />• សិស្សានុសិស្សដែលបានជ្រើសរើសនឹងត្រូវបង្កើតការចុះឈ្មោះ (Enrollment) ថ្មីក្នុងឆ្នាំសិក្សា{' '}
                <strong>{activeBatch.toYearName}</strong>
                <br />• ប្រវត្តិសិក្សា និងកំណត់ត្រាចាស់ក្នុងឆ្នាំ <strong>{activeBatch.fromYearName}</strong> នឹងត្រូវបានរក្សាទុកដដែល
                <br />• សិស្សដែលបញ្ចប់ការសិក្សា (Graduate) នឹងត្រូវកែប្រែស្ថានភាពទៅជា GRADUATED។
              </p>

              <div className="flex items-center justify-center gap-3 pt-2">
                <button
                  type="button"
                  onClick={() => setIsConfirmApproveOpen(false)}
                  className="px-4 py-2 border border-gray-200 rounded-xl text-xs font-semibold text-gray-600 hover:bg-gray-50"
                >
                  ត្រឡប់ក្រោយ
                </button>
                <button
                  type="button"
                  onClick={() => approveBatchMutation.mutate(activeBatch.id)}
                  disabled={approveBatchMutation.isPending}
                  className="px-5 py-2 bg-emerald-600 hover:bg-emerald-700 text-white rounded-xl text-xs font-bold shadow-md transition-colors disabled:opacity-50"
                >
                  {approveBatchMutation.isPending ? 'កំពុងអនុម័ត...' : 'យល់ព្រមអនុម័តឡើងថ្នាក់'}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
