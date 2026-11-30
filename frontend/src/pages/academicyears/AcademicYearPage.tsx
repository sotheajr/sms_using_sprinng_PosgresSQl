import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { academicYearsApi } from '../../api/academicYears';
import {
  AcademicYearDto,
  CreateAcademicYearRequest,
  UpdateAcademicYearRequest,
  TermDto,
  CreateTermRequest,
  UpdateTermRequest,
} from '../../types';
import { AcademicYearModal } from './AcademicYearModal';
import { TermModal } from './TermModal';
import {
  CalendarDays,
  Plus,
  Search,
  CheckCircle2,
  Edit2,
  Trash2,
  AlertCircle,
  Calendar,
  Check,
  ChevronRight,
  ChevronDown,
} from 'lucide-react';

export const AcademicYearPage: React.FC = () => {
  const queryClient = useQueryClient();
  const [keyword, setKeyword] = useState('');
  const [page, setPage] = useState(0);
  const [pageSize] = useState(10);

  // Expanded year row tracking
  const [expandedYearId, setExpandedYearId] = useState<number | null>(null);

  // Year Modal
  const [isYearModalOpen, setIsYearModalOpen] = useState(false);
  const [yearToEdit, setYearToEdit] = useState<AcademicYearDto | null>(null);
  const [yearModalError, setYearModalError] = useState<string | null>(null);

  // Term Modal
  const [isTermModalOpen, setIsTermModalOpen] = useState(false);
  const [targetYearForTerm, setTargetYearForTerm] = useState<AcademicYearDto | null>(null);
  const [termToEdit, setTermToEdit] = useState<TermDto | null>(null);
  const [termModalError, setTermModalError] = useState<string | null>(null);

  // Confirm delete dialogs
  const [deleteConfirmYear, setDeleteConfirmYear] = useState<AcademicYearDto | null>(null);
  const [deleteConfirmTerm, setDeleteConfirmTerm] = useState<{ yearId: number; term: TermDto } | null>(null);

  const [actionSuccess, setActionSuccess] = useState<string | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);

  const { data: pageData, isLoading } = useQuery({
    queryKey: ['academic-years', { keyword, page, pageSize }],
    queryFn: () =>
      academicYearsApi.searchAcademicYears({
        keyword: keyword || undefined,
        page,
        size: pageSize,
        sortBy: 'startDate',
        sortDir: 'desc',
      }),
  });

  // Automatically expand the current year or first year on load
  React.useEffect(() => {
    if (pageData?.content && pageData.content.length > 0 && expandedYearId === null) {
      const current = pageData.content.find((y) => y.isCurrent === 1);
      setExpandedYearId(current ? current.id : pageData.content[0].id);
    }
  }, [pageData, expandedYearId]);

  // Year Mutations
  const createYearMutation = useMutation({
    mutationFn: (data: CreateAcademicYearRequest) => academicYearsApi.createAcademicYear(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['academic-years'] });
      queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
      setIsYearModalOpen(false);
      setYearModalError(null);
      setActionSuccess('បានបង្កើតឆ្នាំសិក្សាថ្មីដោយជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      setYearModalError(err.response?.data?.messageKh || 'មិនអាចបង្កើតឆ្នាំសិក្សាថ្មីបានឡើយ');
    },
  });

  const updateYearMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: UpdateAcademicYearRequest }) =>
      academicYearsApi.updateAcademicYear(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['academic-years'] });
      queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
      setIsYearModalOpen(false);
      setYearToEdit(null);
      setYearModalError(null);
      setActionSuccess('បានកែប្រែឆ្នាំសិក្សាជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      setYearModalError(err.response?.data?.messageKh || 'មិនអាចកែប្រែឆ្នាំសិក្សាបានឡើយ');
    },
  });

  const setCurrentMutation = useMutation({
    mutationFn: (id: number) => academicYearsApi.setCurrentAcademicYear(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['academic-years'] });
      setActionSuccess('បានកំណត់ជាឆ្នាំសិក្សាបច្ចុប្បន្នដោយជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      setActionError(err.response?.data?.messageKh || 'មិនអាចកំណត់ជាឆ្នាំបច្ចុប្បន្នបានឡើយ');
      setTimeout(() => setActionError(null), 5000);
    },
  });

  const deleteYearMutation = useMutation({
    mutationFn: (id: number) => academicYearsApi.deleteAcademicYear(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['academic-years'] });
      queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
      setDeleteConfirmYear(null);
      setActionSuccess('បានលុបឆ្នាំសិក្សាដោយជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      setActionError(err.response?.data?.messageKh || 'មិនអាចលុបឆ្នាំសិក្សាបានឡើយ');
      setDeleteConfirmYear(null);
      setTimeout(() => setActionError(null), 6000);
    },
  });

  // Term Mutations
  const createTermMutation = useMutation({
    mutationFn: ({ yearId, data }: { yearId: number; data: CreateTermRequest }) =>
      academicYearsApi.createTerm(yearId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['academic-years'] });
      setIsTermModalOpen(false);
      setTermModalError(null);
      setActionSuccess('បានបន្ថែមឆមាសសិក្សាជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      setTermModalError(err.response?.data?.messageKh || 'មិនអាចបង្កើតឆមាសបានឡើយ');
    },
  });

  const updateTermMutation = useMutation({
    mutationFn: ({ yearId, termId, data }: { yearId: number; termId: number; data: UpdateTermRequest }) =>
      academicYearsApi.updateTerm(yearId, termId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['academic-years'] });
      setIsTermModalOpen(false);
      setTermToEdit(null);
      setTermModalError(null);
      setActionSuccess('បានកែប្រែឆមាសសិក្សាជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      setTermModalError(err.response?.data?.messageKh || 'មិនអាចកែប្រែឆមាសបានឡើយ');
    },
  });

  const deleteTermMutation = useMutation({
    mutationFn: ({ yearId, termId }: { yearId: number; termId: number }) =>
      academicYearsApi.deleteTerm(yearId, termId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['academic-years'] });
      setDeleteConfirmTerm(null);
      setActionSuccess('បានលុបឆមាសសិក្សាជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      setActionError(err.response?.data?.messageKh || 'មិនអាចលុបឆមាសបានឡើយ');
      setDeleteConfirmTerm(null);
      setTimeout(() => setActionError(null), 5000);
    },
  });

  const handleYearModalSubmit = (data: CreateAcademicYearRequest | UpdateAcademicYearRequest) => {
    if (yearToEdit) {
      updateYearMutation.mutate({ id: yearToEdit.id, data: data as UpdateAcademicYearRequest });
    } else {
      createYearMutation.mutate(data as CreateAcademicYearRequest);
    }
  };

  const handleTermModalSubmit = (data: CreateTermRequest | UpdateTermRequest) => {
    if (!targetYearForTerm) return;
    if (termToEdit) {
      updateTermMutation.mutate({
        yearId: targetYearForTerm.id,
        termId: termToEdit.id,
        data: data as UpdateTermRequest,
      });
    } else {
      createTermMutation.mutate({
        yearId: targetYearForTerm.id,
        data: data as CreateTermRequest,
      });
    }
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="flex items-center gap-2 text-2xl font-bold text-slate-800">
            <CalendarDays className="h-7 w-7 text-indigo-600" />
            ឆ្នាំសិក្សា & ឆមាស (Academic Years & Terms)
          </h1>
          <p className="text-sm text-slate-500">
            កំណត់ឆ្នាំសិក្សាផ្លូវការ កំណត់ឆ្នាំបច្ចុប្បន្ន និងគ្រប់គ្រងឆមាសសិក្សា
          </p>
        </div>

        <button
          onClick={() => {
            setYearToEdit(null);
            setYearModalError(null);
            setIsYearModalOpen(true);
          }}
          className="inline-flex items-center gap-2 rounded-lg bg-indigo-600 px-4 py-2.5 text-sm font-medium text-white shadow-xs hover:bg-indigo-700 focus:outline-hidden focus:ring-2 focus:ring-indigo-500"
        >
          <Plus className="h-4 w-4" />
          <span>បង្កើតឆ្នាំសិក្សាថ្មី</span>
        </button>
      </div>

      {/* Notifications */}
      {actionSuccess && (
        <div className="flex items-center gap-2 rounded-lg border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-800 animate-fadeIn">
          <CheckCircle2 className="h-5 w-5 text-emerald-600 shrink-0" />
          <span>{actionSuccess}</span>
        </div>
      )}
      {actionError && (
        <div className="flex items-center gap-2 rounded-lg border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-800 animate-fadeIn">
          <AlertCircle className="h-5 w-5 text-rose-600 shrink-0" />
          <span>{actionError}</span>
        </div>
      )}

      {/* Filter and Search */}
      <div className="flex flex-col gap-3 rounded-xl border border-slate-200 bg-white p-4 shadow-xs sm:flex-row sm:items-center sm:justify-between">
        <div className="relative flex-1">
          <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
          <input
            type="text"
            value={keyword}
            onChange={(e) => {
              setKeyword(e.target.value);
              setPage(0);
            }}
            placeholder="ស្វែងរកតាមឈ្មោះឆ្នាំសិក្សា..."
            className="w-full rounded-lg border border-slate-200 py-2 pl-9 pr-4 text-sm text-slate-800 placeholder-slate-400 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
          />
        </div>
      </div>

      {/* Academic Year List with Nested Terms */}
      <div className="space-y-4">
        {isLoading ? (
          <div className="rounded-xl border border-slate-200 bg-white p-12 text-center text-slate-400 shadow-xs">
            <div className="inline-block h-6 w-6 animate-spin rounded-full border-2 border-indigo-600 border-t-transparent" />
            <p className="mt-2 text-xs">កំពុងទាញយកទិន្នន័យ...</p>
          </div>
        ) : pageData?.content.length === 0 ? (
          <div className="rounded-xl border border-slate-200 bg-white p-12 text-center text-slate-400 shadow-xs">
            <CalendarDays className="mx-auto mb-2 h-8 w-8 text-slate-300" />
            <p className="text-sm">មិនមានឆ្នាំសិក្សាត្រូវបានរកឃើញឡើយ</p>
          </div>
        ) : (
          pageData?.content.map((year) => {
            const isExpanded = expandedYearId === year.id;

            return (
              <div
                key={year.id}
                className={`overflow-hidden rounded-xl border transition-all ${
                  year.isCurrent === 1
                    ? 'border-indigo-300 bg-white shadow-xs'
                    : 'border-slate-200 bg-white shadow-xs'
                }`}
              >
                {/* Year Header Card */}
                <div className="flex flex-col gap-4 p-5 sm:flex-row sm:items-center sm:justify-between border-b border-slate-100">
                  <div className="flex items-center gap-3">
                    <button
                      onClick={() => setExpandedYearId(isExpanded ? null : year.id)}
                      className="rounded-lg p-1 text-slate-400 hover:bg-slate-100 hover:text-slate-700"
                    >
                      {isExpanded ? (
                        <ChevronDown className="h-5 w-5 text-indigo-600" />
                      ) : (
                        <ChevronRight className="h-5 w-5" />
                      )}
                    </button>

                    <div>
                      <div className="flex items-center gap-2">
                        <h3 className="text-lg font-bold text-slate-800">{year.name}</h3>
                        {year.isCurrent === 1 && (
                          <span className="inline-flex items-center gap-1 rounded-full bg-emerald-50 px-2.5 py-0.5 text-xs font-semibold text-emerald-700 border border-emerald-200">
                            <Check className="h-3.5 w-3.5 text-emerald-600" />
                            ឆ្នាំសិក្សាបច្ចុប្បន្ន (Current Year)
                          </span>
                        )}
                      </div>
                      <div className="mt-1 flex items-center gap-2 text-xs text-slate-500">
                        <Calendar className="h-3.5 w-3.5 text-slate-400" />
                        <span>
                          {year.startDate} ដល់ {year.endDate}
                        </span>
                        <span className="text-slate-300">•</span>
                        <span>{year.terms ? year.terms.length : 0} ឆមាស</span>
                      </div>
                    </div>
                  </div>

                  {/* Actions for Year */}
                  <div className="flex items-center gap-2 sm:self-center">
                    {year.isCurrent !== 1 && (
                      <button
                        onClick={() => setCurrentMutation.mutate(year.id)}
                        disabled={setCurrentMutation.isPending}
                        className="inline-flex items-center gap-1.5 rounded-lg border border-indigo-200 bg-indigo-50 px-3 py-1.5 text-xs font-semibold text-indigo-700 hover:bg-indigo-100 transition-colors"
                      >
                        <Check className="h-3.5 w-3.5" />
                        <span>កំណត់ជាឆ្នាំបច្ចុប្បន្ន</span>
                      </button>
                    )}

                    <button
                      onClick={() => {
                        setTargetYearForTerm(year);
                        setTermToEdit(null);
                        setTermModalError(null);
                        setIsTermModalOpen(true);
                      }}
                      className="inline-flex items-center gap-1 rounded-lg border border-slate-200 bg-white px-2.5 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-50 transition-colors"
                      title="បន្ថែមឆមាសថ្មី"
                    >
                      <Plus className="h-3.5 w-3.5 text-indigo-600" />
                      <span>បន្ថែមឆមាស</span>
                    </button>

                    <button
                      onClick={() => {
                        setYearToEdit(year);
                        setYearModalError(null);
                        setIsYearModalOpen(true);
                      }}
                      className="rounded-lg p-1.5 text-slate-500 hover:bg-slate-100 hover:text-indigo-600 transition-colors"
                      title="កែប្រែឆ្នាំសិក្សា"
                    >
                      <Edit2 className="h-4 w-4" />
                    </button>

                    <button
                      onClick={() => setDeleteConfirmYear(year)}
                      disabled={year.isCurrent === 1}
                      className={`rounded-lg p-1.5 transition-colors ${
                        year.isCurrent === 1
                          ? 'text-slate-300 cursor-not-allowed'
                          : 'text-slate-500 hover:bg-rose-50 hover:text-rose-600'
                      }`}
                      title={year.isCurrent === 1 ? 'មិនអាចលុបឆ្នាំបច្ចុប្បន្នបានឡើយ' : 'លុបឆ្នាំសិក្សា'}
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                </div>

                {/* Terms Sub-table (Accordion Content) */}
                {isExpanded && (
                  <div className="bg-slate-50/50 p-5">
                    <div className="mb-3 flex items-center justify-between">
                      <h4 className="text-xs font-bold uppercase text-slate-500 tracking-wider">
                        បញ្ជីឆមាសសិក្សា (Terms in this Academic Year)
                      </h4>
                    </div>

                    {year.terms && year.terms.length > 0 ? (
                      <div className="overflow-hidden rounded-lg border border-slate-200 bg-white shadow-2xs">
                        <table className="w-full text-left text-sm text-slate-600">
                          <thead className="border-b border-slate-100 bg-slate-50 text-xs font-semibold uppercase text-slate-500">
                            <tr>
                              <th className="px-4 py-2.5">លំដាប់</th>
                              <th className="px-4 py-2.5">ឈ្មោះឆមាស</th>
                              <th className="px-4 py-2.5">កាលបរិច្ឆេទចាប់ផ្តើម</th>
                              <th className="px-4 py-2.5">កាលបរិច្ឆេទបញ្ចប់</th>
                              <th className="px-4 py-2.5 text-right">សកម្មភាព</th>
                            </tr>
                          </thead>
                          <tbody className="divide-y divide-slate-100 text-xs">
                            {year.terms.map((term) => (
                              <tr key={term.id} className="hover:bg-slate-50/70">
                                <td className="px-4 py-3 font-semibold text-slate-700">
                                  #{term.termOrder}
                                </td>
                                <td className="px-4 py-3 font-medium text-slate-900">
                                  {term.name}
                                </td>
                                <td className="px-4 py-3 text-slate-600">{term.startDate}</td>
                                <td className="px-4 py-3 text-slate-600">{term.endDate}</td>
                                <td className="px-4 py-3 text-right">
                                  <div className="flex items-center justify-end gap-1">
                                    <button
                                      onClick={() => {
                                        setTargetYearForTerm(year);
                                        setTermToEdit(term);
                                        setTermModalError(null);
                                        setIsTermModalOpen(true);
                                      }}
                                      className="rounded-md p-1 text-slate-500 hover:bg-slate-100 hover:text-indigo-600"
                                      title="កែប្រែឆមាស"
                                    >
                                      <Edit2 className="h-3.5 w-3.5" />
                                    </button>
                                    <button
                                      onClick={() =>
                                        setDeleteConfirmTerm({ yearId: year.id, term })
                                      }
                                      className="rounded-md p-1 text-slate-500 hover:bg-rose-50 hover:text-rose-600"
                                      title="លុបឆមាស"
                                    >
                                      <Trash2 className="h-3.5 w-3.5" />
                                    </button>
                                  </div>
                                </td>
                              </tr>
                            ))}
                          </tbody>
                        </table>
                      </div>
                    ) : (
                      <div className="rounded-lg border border-dashed border-slate-300 p-6 text-center text-xs text-slate-500">
                        មិនទាន់មានឆមាសសម្រាប់ឆ្នាំសិក្សានេះនៅឡើយ។ សូមចុចប៊ូតុង "បន្ថែមឆមាស" ខាងលើ។
                      </div>
                    )}
                  </div>
                )}
              </div>
            );
          })
        )}
      </div>

      {/* Year Modal */}
      <AcademicYearModal
        isOpen={isYearModalOpen}
        onClose={() => setIsYearModalOpen(false)}
        onSubmit={handleYearModalSubmit}
        isLoading={createYearMutation.isPending || updateYearMutation.isPending}
        yearToEdit={yearToEdit}
        errorMessage={yearModalError}
      />

      {/* Term Modal */}
      {targetYearForTerm && (
        <TermModal
          isOpen={isTermModalOpen}
          onClose={() => {
            setIsTermModalOpen(false);
            setTargetYearForTerm(null);
          }}
          onSubmit={handleTermModalSubmit}
          isLoading={createTermMutation.isPending || updateTermMutation.isPending}
          academicYear={targetYearForTerm}
          termToEdit={termToEdit}
          errorMessage={termModalError}
        />
      )}

      {/* Delete Confirmation Year */}
      {deleteConfirmYear && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs">
          <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl animate-scaleUp">
            <div className="flex items-center gap-3 text-rose-600 mb-3">
              <AlertCircle className="h-6 w-6" />
              <h3 className="text-lg font-bold text-slate-800">បញ្ជាក់ការលុបឆ្នាំសិក្សា</h3>
            </div>
            <p className="text-sm text-slate-600">
              តើអ្នកប្រាកដជាចង់លុប <span className="font-semibold text-slate-900">"{deleteConfirmYear.name}"</span> មែនទេ?
            </p>
            <p className="mt-2 text-xs text-slate-500">
              រាល់ឆមាសសិក្សាទាំងអស់ដែលស្ថិតក្រោមឆ្នាំសិក្សានេះ នឹងត្រូវបានលុបផងដែរ។
            </p>
            <div className="mt-6 flex justify-end gap-3">
              <button
                type="button"
                onClick={() => setDeleteConfirmYear(null)}
                className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
              >
                បោះបង់
              </button>
              <button
                type="button"
                onClick={() => deleteYearMutation.mutate(deleteConfirmYear.id)}
                disabled={deleteYearMutation.isPending}
                className="rounded-lg bg-rose-600 px-4 py-2 text-sm font-medium text-white hover:bg-rose-700 disabled:opacity-50"
              >
                {deleteYearMutation.isPending ? 'កំពុងលុប...' : 'យល់ព្រមលុប'}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Delete Confirmation Term */}
      {deleteConfirmTerm && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs">
          <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl animate-scaleUp">
            <div className="flex items-center gap-3 text-rose-600 mb-3">
              <AlertCircle className="h-6 w-6" />
              <h3 className="text-lg font-bold text-slate-800">បញ្ជាក់ការលុបឆមាស</h3>
            </div>
            <p className="text-sm text-slate-600">
              តើអ្នកប្រាកដជាចង់លុបឆមាស <span className="font-semibold text-slate-900">"{deleteConfirmTerm.term.name}"</span> នេះមែនទេ?
            </p>
            <div className="mt-6 flex justify-end gap-3">
              <button
                type="button"
                onClick={() => setDeleteConfirmTerm(null)}
                className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
              >
                បោះបង់
              </button>
              <button
                type="button"
                onClick={() =>
                  deleteTermMutation.mutate({
                    yearId: deleteConfirmTerm.yearId,
                    termId: deleteConfirmTerm.term.id,
                  })
                }
                disabled={deleteTermMutation.isPending}
                className="rounded-lg bg-rose-600 px-4 py-2 text-sm font-medium text-white hover:bg-rose-700 disabled:opacity-50"
              >
                {deleteTermMutation.isPending ? 'កំពុងលុប...' : 'យល់ព្រមលុប'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
