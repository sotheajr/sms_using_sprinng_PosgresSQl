import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { classroomApi } from '../../api/classroom';
import { levelsApi } from '../../api/levels';
import { SubjectDto, CreateSubjectRequest, UpdateSubjectRequest, GradeDto } from '../../types';
import { SubjectModal } from './SubjectModal';
import {
  BookOpen,
  Plus,
  Search,
  Edit2,
  Trash2,
  AlertCircle,
  CheckCircle2,
  Layers,
  Award,
} from 'lucide-react';

export const SubjectListPage: React.FC = () => {
  const queryClient = useQueryClient();

  const [keyword, setKeyword] = useState('');
  const [page, setPage] = useState(0);
  const [pageSize] = useState(15);

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [subjectToEdit, setSubjectToEdit] = useState<SubjectDto | null>(null);
  const [modalError, setModalError] = useState<string | null>(null);

  const [deleteConfirmSubject, setDeleteConfirmSubject] = useState<SubjectDto | null>(null);
  const [actionSuccess, setActionSuccess] = useState<string | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);

  // Fetch all grades for assignment in modal
  const { data: gradesData } = useQuery({
    queryKey: ['grades-all'],
    queryFn: async () => {
      const levels = await levelsApi.getAllLevels();
      const allGrades: GradeDto[] = [];
      for (const lvl of levels) {
        if (lvl.grades) {
          allGrades.push(...lvl.grades);
        }
      }
      return allGrades;
    },
  });
  const grades = gradesData || [];

  // Fetch subjects list
  const { data: pageData, isLoading } = useQuery({
    queryKey: ['subjects', keyword, page, pageSize],
    queryFn: () => classroomApi.getSubjects({ keyword, page, size: pageSize }),
  });

  const subjects = pageData?.content || [];
  const totalElements = pageData?.totalElements || 0;
  const totalPages = pageData?.totalPages || 0;

  // Create mutation
  const createMutation = useMutation({
    mutationFn: (data: CreateSubjectRequest) => classroomApi.createSubject(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['subjects'] });
      queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
      setIsModalOpen(false);
      setActionSuccess('បានបង្កើតមុខវិជ្ជាថ្មីដោយជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      const msg = err.response?.data?.messageKh || err.message || 'មានបញ្ហាក្នុងការបង្កើតមុខវិជ្ជា';
      setModalError(msg);
    },
  });

  // Update mutation
  const updateMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: UpdateSubjectRequest }) =>
      classroomApi.updateSubject(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['subjects'] });
      setIsModalOpen(false);
      setSubjectToEdit(null);
      setActionSuccess('បានកែប្រែព័ត៌មានមុខវិជ្ជាដោយជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      const msg = err.response?.data?.messageKh || err.message || 'មានបញ្ហាក្នុងការកែប្រែមុខវិជ្ជា';
      setModalError(msg);
    },
  });

  // Delete mutation
  const deleteMutation = useMutation({
    mutationFn: (id: number) => classroomApi.deleteSubject(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['subjects'] });
      queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
      setDeleteConfirmSubject(null);
      setActionSuccess('បានលុបមុខវិជ្ជាដោយជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      const msg = err.response?.data?.messageKh || err.message || 'មិនអាចលុបមុខវិជ្ជានេះបានឡើយ';
      setActionError(msg);
      setDeleteConfirmSubject(null);
      setTimeout(() => setActionError(null), 5000);
    },
  });

  const handleOpenCreateModal = () => {
    setSubjectToEdit(null);
    setModalError(null);
    setIsModalOpen(true);
  };

  const handleOpenEditModal = (subject: SubjectDto) => {
    setSubjectToEdit(subject);
    setModalError(null);
    setIsModalOpen(true);
  };

  const handleSubmitModal = async (data: CreateSubjectRequest | UpdateSubjectRequest) => {
    setModalError(null);
    if (subjectToEdit) {
      await updateMutation.mutateAsync({ id: subjectToEdit.id, data: data as UpdateSubjectRequest });
    } else {
      await createMutation.mutateAsync(data as CreateSubjectRequest);
    }
  };

  return (
    <div className="space-y-6">
      {/* Page Header */}
      <div className="flex flex-col justify-between gap-4 md:flex-row md:items-center">
        <div>
          <h1 className="flex items-center space-x-2 text-2xl font-bold text-gray-800">
            <BookOpen className="h-7 w-7 text-indigo-600" />
            <span>គ្រប់គ្រងមុខវិជ្ជា (Subjects Management)</span>
          </h1>
          <p className="mt-1 text-sm text-gray-500">
            កំណត់មុខវិជ្ជាសិក្សា មេគុណ ពិន្ទុអតិបរមា និងកម្រិតថ្នាក់ដែលត្រូវសិក្សា
          </p>
        </div>

        <button
          onClick={handleOpenCreateModal}
          className="flex items-center space-x-2 rounded-xl bg-indigo-600 px-4 py-2.5 text-sm font-medium text-white shadow-sm hover:bg-indigo-700 transition-colors"
        >
          <Plus className="h-4 w-4" />
          <span>បន្ថែមមុខវិជ្ជាថ្មី</span>
        </button>
      </div>

      {/* Alerts */}
      {actionSuccess && (
        <div className="flex items-center space-x-2 rounded-xl border border-emerald-200 bg-emerald-50 p-4 text-sm text-emerald-700 shadow-sm">
          <CheckCircle2 className="h-5 w-5 shrink-0" />
          <span>{actionSuccess}</span>
        </div>
      )}

      {actionError && (
        <div className="flex items-center space-x-2 rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700 shadow-sm">
          <AlertCircle className="h-5 w-5 shrink-0" />
          <span>{actionError}</span>
        </div>
      )}

      {/* Search Bar */}
      <div className="rounded-2xl border border-gray-100 bg-white p-4 shadow-sm">
        <div className="relative max-w-md">
          <Search className="absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-gray-400" />
          <input
            type="text"
            value={keyword}
            onChange={(e) => {
              setKeyword(e.target.value);
              setPage(0);
            }}
            placeholder="ស្វែងរកតាមកូដ ឬឈ្មោះមុខវិជ្ជា..."
            className="w-full rounded-xl border border-gray-200 pl-10 pr-4 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
          />
        </div>
      </div>

      {/* Table */}
      <div className="overflow-hidden rounded-2xl border border-gray-100 bg-white shadow-sm">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm text-gray-600">
            <thead className="border-b border-gray-100 bg-gray-50/75 text-xs font-semibold uppercase text-gray-500">
              <tr>
                <th className="px-6 py-4">កូដ</th>
                <th className="px-6 py-4">ឈ្មោះមុខវិជ្ជា (ខ្មែរ / English)</th>
                <th className="px-6 py-4 text-center">មេគុណ</th>
                <th className="px-6 py-4 text-center">ពិន្ទុអតិបរមា</th>
                <th className="px-6 py-4">កម្រិតថ្នាក់ដែលរៀន</th>
                <th className="px-6 py-4 text-right">សកម្មភាព</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {isLoading ? (
                <tr>
                  <td colSpan={6} className="py-12 text-center text-gray-400">
                    <div className="flex items-center justify-center space-x-2">
                      <div className="h-5 w-5 animate-spin rounded-full border-2 border-indigo-600 border-t-transparent" />
                      <span>កំពុងទាញយកទិន្នន័យ...</span>
                    </div>
                  </td>
                </tr>
              ) : subjects.length === 0 ? (
                <tr>
                  <td colSpan={6} className="py-12 text-center text-gray-400">
                    <BookOpen className="mx-auto mb-2 h-8 w-8 text-gray-300" />
                    <span>មិនមានទិន្នន័យមុខវិជ្ជាឡើយ</span>
                  </td>
                </tr>
              ) : (
                subjects.map((sub) => (
                  <tr key={sub.id} className="hover:bg-gray-50/50 transition-colors">
                    <td className="px-6 py-4 font-semibold text-indigo-600">
                      <span className="inline-block rounded-lg bg-indigo-50 px-2.5 py-1 text-xs font-bold text-indigo-700">
                        {sub.code}
                      </span>
                    </td>
                    <td className="px-6 py-4">
                      <div className="font-semibold text-gray-900">{sub.nameKm}</div>
                      {sub.nameEn && <div className="text-xs text-gray-400">{sub.nameEn}</div>}
                    </td>
                    <td className="px-6 py-4 text-center">
                      <span className="inline-flex items-center rounded-full bg-amber-50 px-2.5 py-0.5 text-xs font-semibold text-amber-700">
                        {sub.coefficient}
                      </span>
                    </td>
                    <td className="px-6 py-4 text-center">
                      <span className="inline-flex items-center space-x-1 rounded-full bg-blue-50 px-2.5 py-0.5 text-xs font-semibold text-blue-700">
                        <Award className="h-3 w-3" />
                        <span>{sub.maxScore}</span>
                      </span>
                    </td>
                    <td className="px-6 py-4">
                      {sub.gradeNames && sub.gradeNames.length > 0 ? (
                        <div className="flex flex-wrap gap-1 max-w-xs">
                          {sub.gradeNames.slice(0, 3).map((gName, idx) => (
                            <span
                              key={idx}
                              className="rounded-md bg-gray-100 px-2 py-0.5 text-[11px] font-medium text-gray-700"
                            >
                              {gName}
                            </span>
                          ))}
                          {sub.gradeNames.length > 3 && (
                            <span className="rounded-md bg-indigo-50 px-1.5 py-0.5 text-[11px] font-semibold text-indigo-600">
                              +{sub.gradeNames.length - 3} ថ្នាក់ទៀត
                            </span>
                          )}
                        </div>
                      ) : (
                        <span className="text-xs text-gray-400 italic">មិនទាន់ភ្ជាប់កម្រិត</span>
                      )}
                    </td>
                    <td className="px-6 py-4 text-right">
                      <div className="flex items-center justify-end space-x-2">
                        <button
                          onClick={() => handleOpenEditModal(sub)}
                          title="កែប្រែ"
                          className="rounded-lg p-1.5 text-gray-400 hover:bg-indigo-50 hover:text-indigo-600"
                        >
                          <Edit2 className="h-4 w-4" />
                        </button>
                        <button
                          onClick={() => setDeleteConfirmSubject(sub)}
                          title="លុប"
                          className="rounded-lg p-1.5 text-gray-400 hover:bg-red-50 hover:text-red-600"
                        >
                          <Trash2 className="h-4 w-4" />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        {/* Pagination */}
        {totalPages > 1 && (
          <div className="flex items-center justify-between border-t border-gray-100 px-6 py-3 text-sm text-gray-500">
            <span>
              បង្ហាញ {subjects.length} ក្នុងចំណោម {totalElements} មុខវិជ្ជា
            </span>
            <div className="flex items-center space-x-2">
              <button
                onClick={() => setPage((p) => Math.max(p - 1, 0))}
                disabled={page === 0}
                className="rounded-lg border border-gray-200 px-3 py-1 text-xs font-medium hover:bg-gray-50 disabled:opacity-40"
              >
                មុន
              </button>
              <span className="text-xs">
                ទំព័រ {page + 1} នៃ {totalPages}
              </span>
              <button
                onClick={() => setPage((p) => Math.min(p + 1, totalPages - 1))}
                disabled={page >= totalPages - 1}
                className="rounded-lg border border-gray-200 px-3 py-1 text-xs font-medium hover:bg-gray-50 disabled:opacity-40"
              >
                បន្ទាប់
              </button>
            </div>
          </div>
        )}
      </div>

      {/* Subject Modal */}
      <SubjectModal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        onSubmit={handleSubmitModal}
        subjectToEdit={subjectToEdit}
        grades={grades}
        isLoading={createMutation.isPending || updateMutation.isPending}
        error={modalError}
      />

      {/* Delete Confirmation Modal */}
      {deleteConfirmSubject && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-50 p-4">
          <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-2xl">
            <div className="flex items-center space-x-3 text-red-600">
              <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-red-100">
                <Trash2 className="h-5 w-5" />
              </div>
              <h3 className="text-lg font-bold text-gray-800">បញ្ជាក់ការលុបមុខវិជ្ជា</h3>
            </div>
            <p className="mt-3 text-sm text-gray-600">
              តើអ្នកពិតជាចង់លុបមុខវិជ្ជា{' '}
              <strong className="text-gray-900">{deleteConfirmSubject.nameKm}</strong> ({deleteConfirmSubject.code})
              នេះមែនឬទេ? សកម្មភាពនេះមិនអាចត្រឡប់ក្រោយវិញបានឡើយ។
            </p>
            <div className="mt-6 flex items-center justify-end space-x-3">
              <button
                onClick={() => setDeleteConfirmSubject(null)}
                className="rounded-xl border border-gray-200 px-4 py-2 text-sm font-medium text-gray-600 hover:bg-gray-50"
              >
                បោះបង់
              </button>
              <button
                onClick={() => deleteMutation.mutate(deleteConfirmSubject.id)}
                disabled={deleteMutation.isPending}
                className="rounded-xl bg-red-600 px-4 py-2 text-sm font-medium text-white hover:bg-red-700 disabled:opacity-50"
              >
                {deleteMutation.isPending ? 'កំពុងលុប...' : 'យល់ព្រមលុប'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
