import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { levelsApi } from '../../api/levels';
import {
  EduLevelDto,
  CreateEduLevelRequest,
  UpdateEduLevelRequest,
  GradeDto,
  CreateGradeRequest,
  UpdateGradeRequest,
} from '../../types';
import { LevelModal } from './LevelModal';
import { GradeModal } from './GradeModal';
import {
  Layers,
  Plus,
  Search,
  CheckCircle2,
  Edit2,
  Trash2,
  AlertCircle,
  BookOpen,
  ArrowRight,
  ChevronDown,
  ChevronRight,
} from 'lucide-react';

export const LevelGradePage: React.FC = () => {
  const queryClient = useQueryClient();
  const [keyword, setKeyword] = useState('');
  const [page, setPage] = useState(0);
  const [pageSize] = useState(10);

  // Selected/Expanded Level
  const [expandedLevelId, setExpandedLevelId] = useState<number | null>(null);

  // Level Modal state
  const [isLevelModalOpen, setIsLevelModalOpen] = useState(false);
  const [levelToEdit, setLevelToEdit] = useState<EduLevelDto | null>(null);
  const [levelModalError, setLevelModalError] = useState<string | null>(null);

  // Grade Modal state
  const [isGradeModalOpen, setIsGradeModalOpen] = useState(false);
  const [targetLevelForGrade, setTargetLevelForGrade] = useState<EduLevelDto | null>(null);
  const [gradeToEdit, setGradeToEdit] = useState<GradeDto | null>(null);
  const [gradeModalError, setGradeModalError] = useState<string | null>(null);

  // Confirm delete dialogs
  const [deleteConfirmLevel, setDeleteConfirmLevel] = useState<EduLevelDto | null>(null);
  const [deleteConfirmGrade, setDeleteConfirmGrade] = useState<{ levelId: number; grade: GradeDto } | null>(null);

  const [actionSuccess, setActionSuccess] = useState<string | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);

  // Queries
  const { data: pageData, isLoading } = useQuery({
    queryKey: ['levels', { keyword, page, pageSize }],
    queryFn: () =>
      levelsApi.searchLevels({
        keyword: keyword || undefined,
        page,
        size: pageSize,
        sortBy: 'sortOrder',
        sortDir: 'asc',
      }),
  });

  const { data: allGrades = [] } = useQuery({
    queryKey: ['all-grades'],
    queryFn: levelsApi.getAllGrades,
  });

  // Auto-expand first level if none selected
  React.useEffect(() => {
    if (pageData?.content && pageData.content.length > 0 && expandedLevelId === null) {
      setExpandedLevelId(pageData.content[0].id);
    }
  }, [pageData, expandedLevelId]);

  // Level Mutations
  const createLevelMutation = useMutation({
    mutationFn: (data: CreateEduLevelRequest) => levelsApi.createLevel(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['levels'] });
      queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
      setIsLevelModalOpen(false);
      setLevelModalError(null);
      setActionSuccess('បានបង្កើតកម្រិតសិក្សាថ្មីដោយជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      setLevelModalError(err.response?.data?.messageKh || 'មិនអាចបង្កើតកម្រិតសិក្សាបានឡើយ');
    },
  });

  const updateLevelMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: UpdateEduLevelRequest }) =>
      levelsApi.updateLevel(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['levels'] });
      queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
      setIsLevelModalOpen(false);
      setLevelToEdit(null);
      setLevelModalError(null);
      setActionSuccess('បានកែប្រែកម្រិតសិក្សាជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      setLevelModalError(err.response?.data?.messageKh || 'មិនអាចកែប្រែកម្រិតសិក្សាបានឡើយ');
    },
  });

  const deleteLevelMutation = useMutation({
    mutationFn: (id: number) => levelsApi.deleteLevel(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['levels'] });
      queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
      setDeleteConfirmLevel(null);
      setActionSuccess('បានលុបកម្រិតសិក្សាដោយជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      setActionError(err.response?.data?.messageKh || 'មិនអាចលុបកម្រិតសិក្សាបានឡើយ');
      setDeleteConfirmLevel(null);
      setTimeout(() => setActionError(null), 6000);
    },
  });

  // Grade Mutations
  const createGradeMutation = useMutation({
    mutationFn: ({ levelId, data }: { levelId: number; data: CreateGradeRequest }) =>
      levelsApi.createGrade(levelId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['levels'] });
      queryClient.invalidateQueries({ queryKey: ['all-grades'] });
      setIsGradeModalOpen(false);
      setGradeModalError(null);
      setActionSuccess('បានបង្កើតថ្នាក់រៀនថ្មីជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      setGradeModalError(err.response?.data?.messageKh || 'មិនអាចបង្កើតថ្នាក់រៀនបានឡើយ');
    },
  });

  const updateGradeMutation = useMutation({
    mutationFn: ({ levelId, gradeId, data }: { levelId: number; gradeId: number; data: UpdateGradeRequest }) =>
      levelsApi.updateGrade(levelId, gradeId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['levels'] });
      queryClient.invalidateQueries({ queryKey: ['all-grades'] });
      setIsGradeModalOpen(false);
      setGradeToEdit(null);
      setGradeModalError(null);
      setActionSuccess('បានកែប្រែថ្នាក់រៀនជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      setGradeModalError(err.response?.data?.messageKh || 'មិនអាចកែប្រែថ្នាក់រៀនបានឡើយ');
    },
  });

  const deleteGradeMutation = useMutation({
    mutationFn: ({ levelId, gradeId }: { levelId: number; gradeId: number }) =>
      levelsApi.deleteGrade(levelId, gradeId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['levels'] });
      queryClient.invalidateQueries({ queryKey: ['all-grades'] });
      setDeleteConfirmGrade(null);
      setActionSuccess('បានលុបថ្នាក់រៀនជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      setActionError(err.response?.data?.messageKh || 'មិនអាចលុបថ្នាក់រៀនបានឡើយ');
      setDeleteConfirmGrade(null);
      setTimeout(() => setActionError(null), 5000);
    },
  });

  const handleLevelModalSubmit = (data: CreateEduLevelRequest | UpdateEduLevelRequest) => {
    if (levelToEdit) {
      updateLevelMutation.mutate({ id: levelToEdit.id, data: data as UpdateEduLevelRequest });
    } else {
      createLevelMutation.mutate(data as CreateEduLevelRequest);
    }
  };

  const handleGradeModalSubmit = (data: CreateGradeRequest | UpdateGradeRequest) => {
    if (!targetLevelForGrade) return;
    if (gradeToEdit) {
      updateGradeMutation.mutate({
        levelId: targetLevelForGrade.id,
        gradeId: gradeToEdit.id,
        data: data as UpdateGradeRequest,
      });
    } else {
      createGradeMutation.mutate({
        levelId: targetLevelForGrade.id,
        data: data as CreateGradeRequest,
      });
    }
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="flex items-center gap-2 text-2xl font-bold text-slate-800">
            <Layers className="h-7 w-7 text-indigo-600" />
            កម្រិតសិក្សា & ថ្នាក់រៀន (Education Levels & Grades)
          </h1>
          <p className="text-sm text-slate-500">
            គ្រប់គ្រងកម្រិតសិក្សា (មត្តេយ្យ, បឋម, អនុវិទ្យាល័យ, វិទ្យាល័យ) និងថ្នាក់រៀននីមួយៗ
          </p>
        </div>

        <button
          onClick={() => {
            setLevelToEdit(null);
            setLevelModalError(null);
            setIsLevelModalOpen(true);
          }}
          className="inline-flex items-center gap-2 rounded-lg bg-indigo-600 px-4 py-2.5 text-sm font-medium text-white shadow-xs hover:bg-indigo-700 focus:outline-hidden focus:ring-2 focus:ring-indigo-500"
        >
          <Plus className="h-4 w-4" />
          <span>បង្កើតកម្រិតថ្មី</span>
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
            placeholder="ស្វែងរកតាមឈ្មោះកម្រិតសិក្សា..."
            className="w-full rounded-lg border border-slate-200 py-2 pl-9 pr-4 text-sm text-slate-800 placeholder-slate-400 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
          />
        </div>
      </div>

      {/* Level List with Grades Accordion */}
      <div className="space-y-4">
        {isLoading ? (
          <div className="rounded-xl border border-slate-200 bg-white p-12 text-center text-slate-400 shadow-xs">
            <div className="inline-block h-6 w-6 animate-spin rounded-full border-2 border-indigo-600 border-t-transparent" />
            <p className="mt-2 text-xs">កំពុងទាញយកទិន្នន័យ...</p>
          </div>
        ) : pageData?.content.length === 0 ? (
          <div className="rounded-xl border border-slate-200 bg-white p-12 text-center text-slate-400 shadow-xs">
            <Layers className="mx-auto mb-2 h-8 w-8 text-slate-300" />
            <p className="text-sm">មិនមានកម្រិតសិក្សាត្រូវបានរកឃើញឡើយ</p>
          </div>
        ) : (
          pageData?.content.map((level) => {
            const isExpanded = expandedLevelId === level.id;

            return (
              <div
                key={level.id}
                className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-xs transition-all"
              >
                {/* Level Header Row */}
                <div className="flex flex-col gap-4 p-5 sm:flex-row sm:items-center sm:justify-between border-b border-slate-100">
                  <div className="flex items-center gap-3">
                    <button
                      onClick={() => setExpandedLevelId(isExpanded ? null : level.id)}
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
                        <span className="flex h-6 w-6 items-center justify-center rounded-full bg-indigo-50 text-xs font-bold text-indigo-700">
                          {level.sortOrder}
                        </span>
                        <h3 className="text-lg font-bold text-slate-800">{level.nameKm}</h3>
                        {level.nameEn && (
                          <span className="text-sm text-slate-400">({level.nameEn})</span>
                        )}
                        <span className="rounded-full bg-slate-100 px-2.5 py-0.5 text-xs font-semibold text-slate-600">
                          {level.gradeCount} ថ្នាក់
                        </span>
                      </div>
                    </div>
                  </div>

                  {/* Level Action Buttons */}
                  <div className="flex items-center gap-2">
                    <button
                      onClick={() => {
                        setTargetLevelForGrade(level);
                        setGradeToEdit(null);
                        setGradeModalError(null);
                        setIsGradeModalOpen(true);
                      }}
                      className="inline-flex items-center gap-1 rounded-lg border border-slate-200 bg-white px-2.5 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-50 transition-colors"
                      title="បន្ថែមថ្នាក់រៀនថ្មី"
                    >
                      <Plus className="h-3.5 w-3.5 text-indigo-600" />
                      <span>បន្ថែមថ្នាក់រៀន</span>
                    </button>

                    <button
                      onClick={() => {
                        setLevelToEdit(level);
                        setLevelModalError(null);
                        setIsLevelModalOpen(true);
                      }}
                      className="rounded-lg p-1.5 text-slate-500 hover:bg-slate-100 hover:text-indigo-600 transition-colors"
                      title="កែប្រែកម្រិតសិក្សា"
                    >
                      <Edit2 className="h-4 w-4" />
                    </button>

                    <button
                      onClick={() => setDeleteConfirmLevel(level)}
                      className="rounded-lg p-1.5 text-slate-500 hover:bg-rose-50 hover:text-rose-600 transition-colors"
                      title="លុបកម្រិតសិក្សា"
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                </div>

                {/* Grades Table under this level */}
                {isExpanded && (
                  <div className="bg-slate-50/50 p-5">
                    <div className="mb-3 flex items-center justify-between">
                      <h4 className="text-xs font-bold uppercase text-slate-500 tracking-wider">
                        បញ្ជីថ្នាក់រៀនក្នុង {level.nameKm} (Grades in this Level)
                      </h4>
                    </div>

                    {level.grades && level.grades.length > 0 ? (
                      <div className="overflow-hidden rounded-lg border border-slate-200 bg-white shadow-2xs">
                        <table className="w-full text-left text-sm text-slate-600">
                          <thead className="border-b border-slate-100 bg-slate-50 text-xs font-semibold uppercase text-slate-500">
                            <tr>
                              <th className="px-4 py-2.5">លំដាប់</th>
                              <th className="px-4 py-2.5">ឈ្មោះថ្នាក់រៀន</th>
                              <th className="px-4 py-2.5">ថ្នាក់បន្ទាប់សម្រាប់ការឡើងថ្នាក់ (Next Grade)</th>
                              <th className="px-4 py-2.5 text-right">សកម្មភាព</th>
                            </tr>
                          </thead>
                          <tbody className="divide-y divide-slate-100 text-xs">
                            {level.grades.map((grade) => (
                              <tr key={grade.id} className="hover:bg-slate-50/70">
                                <td className="px-4 py-3 font-semibold text-slate-700">
                                  #{grade.sortOrder}
                                </td>
                                <td className="px-4 py-3 font-semibold text-slate-900 flex items-center gap-2">
                                  <BookOpen className="h-4 w-4 text-indigo-500" />
                                  <span>{grade.nameKm}</span>
                                </td>
                                <td className="px-4 py-3">
                                  {grade.nextGradeNameKm ? (
                                    <div className="inline-flex items-center gap-1.5 rounded-full bg-indigo-50 px-3 py-1 font-medium text-indigo-700 border border-indigo-100">
                                      <span>{grade.nameKm}</span>
                                      <ArrowRight className="h-3.5 w-3.5 text-indigo-500" />
                                      <span className="font-bold">{grade.nextGradeNameKm}</span>
                                    </div>
                                  ) : (
                                    <span className="text-slate-400 italic">
                                      -- គ្មាន (ថ្នាក់បញ្ចប់) --
                                    </span>
                                  )}
                                </td>
                                <td className="px-4 py-3 text-right">
                                  <div className="flex items-center justify-end gap-1">
                                    <button
                                      onClick={() => {
                                        setTargetLevelForGrade(level);
                                        setGradeToEdit(grade);
                                        setGradeModalError(null);
                                        setIsGradeModalOpen(true);
                                      }}
                                      className="rounded-md p-1 text-slate-500 hover:bg-slate-100 hover:text-indigo-600"
                                      title="កែប្រែថ្នាក់"
                                    >
                                      <Edit2 className="h-3.5 w-3.5" />
                                    </button>
                                    <button
                                      onClick={() =>
                                        setDeleteConfirmGrade({ levelId: level.id, grade })
                                      }
                                      className="rounded-md p-1 text-slate-500 hover:bg-rose-50 hover:text-rose-600"
                                      title="លុបថ្នាក់"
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
                        មិនទាន់មានថ្នាក់រៀនក្នុងកម្រិតនេះនៅឡើយ។ សូមចុច "បន្ថែមថ្នាក់រៀន" ខាងលើ។
                      </div>
                    )}
                  </div>
                )}
              </div>
            );
          })
        )}
      </div>

      {/* Level Modal */}
      <LevelModal
        isOpen={isLevelModalOpen}
        onClose={() => setIsLevelModalOpen(false)}
        onSubmit={handleLevelModalSubmit}
        isLoading={createLevelMutation.isPending || updateLevelMutation.isPending}
        levelToEdit={levelToEdit}
        errorMessage={levelModalError}
        suggestedSortOrder={(pageData?.content?.length || 0) + 1}
      />

      {/* Grade Modal */}
      {targetLevelForGrade && (
        <GradeModal
          isOpen={isGradeModalOpen}
          onClose={() => {
            setIsGradeModalOpen(false);
            setTargetLevelForGrade(null);
          }}
          onSubmit={handleGradeModalSubmit}
          isLoading={createGradeMutation.isPending || updateGradeMutation.isPending}
          eduLevel={targetLevelForGrade}
          gradeToEdit={gradeToEdit}
          allGrades={allGrades}
          errorMessage={gradeModalError}
        />
      )}

      {/* Delete Confirmation Level */}
      {deleteConfirmLevel && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs">
          <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl animate-scaleUp">
            <div className="flex items-center gap-3 text-rose-600 mb-3">
              <AlertCircle className="h-6 w-6" />
              <h3 className="text-lg font-bold text-slate-800">បញ្ជាក់ការលុបកម្រិតសិក្សា</h3>
            </div>
            <p className="text-sm text-slate-600">
              តើអ្នកប្រាកដជាចង់លុប <span className="font-semibold text-slate-900">"{deleteConfirmLevel.nameKm}"</span> នេះមែនទេ?
            </p>
            <p className="mt-2 text-xs text-slate-500">
              ចំណាំ៖ ប្រសិនបើកម្រិតនេះមានថ្នាក់រៀនកំពុងប្រើប្រាស់ ប្រព័ន្ធនឹងមិនអនុញ្ញាតឱ្យលុបឡើយ។
            </p>
            <div className="mt-6 flex justify-end gap-3">
              <button
                type="button"
                onClick={() => setDeleteConfirmLevel(null)}
                className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
              >
                បោះបង់
              </button>
              <button
                type="button"
                onClick={() => deleteLevelMutation.mutate(deleteConfirmLevel.id)}
                disabled={deleteLevelMutation.isPending}
                className="rounded-lg bg-rose-600 px-4 py-2 text-sm font-medium text-white hover:bg-rose-700 disabled:opacity-50"
              >
                {deleteLevelMutation.isPending ? 'កំពុងលុប...' : 'យល់ព្រមលុប'}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Delete Confirmation Grade */}
      {deleteConfirmGrade && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs">
          <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl animate-scaleUp">
            <div className="flex items-center gap-3 text-rose-600 mb-3">
              <AlertCircle className="h-6 w-6" />
              <h3 className="text-lg font-bold text-slate-800">បញ្ជាក់ការលុបថ្នាក់រៀន</h3>
            </div>
            <p className="text-sm text-slate-600">
              តើអ្នកប្រាកដជាចង់លុប <span className="font-semibold text-slate-900">"{deleteConfirmGrade.grade.nameKm}"</span> នេះមែនទេ?
            </p>
            <div className="mt-6 flex justify-end gap-3">
              <button
                type="button"
                onClick={() => setDeleteConfirmGrade(null)}
                className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
              >
                បោះបង់
              </button>
              <button
                type="button"
                onClick={() =>
                  deleteGradeMutation.mutate({
                    levelId: deleteConfirmGrade.levelId,
                    gradeId: deleteConfirmGrade.grade.id,
                  })
                }
                disabled={deleteGradeMutation.isPending}
                className="rounded-lg bg-rose-600 px-4 py-2 text-sm font-medium text-white hover:bg-rose-700 disabled:opacity-50"
              >
                {deleteGradeMutation.isPending ? 'កំពុងលុប...' : 'យល់ព្រមលុប'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
