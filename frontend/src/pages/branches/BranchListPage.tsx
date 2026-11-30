import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { branchesApi } from '../../api/branches';
import { BranchDto, CreateBranchRequest, UpdateBranchRequest } from '../../types';
import { BranchModal } from './BranchModal';
import {
  Building,
  Plus,
  Search,
  CheckCircle2,
  XCircle,
  Edit2,
  Trash2,
  AlertCircle,
  Phone,
  Mail,
  MapPin,
  ShieldCheck,
} from 'lucide-react';

export const BranchListPage: React.FC = () => {
  const queryClient = useQueryClient();
  const [keyword, setKeyword] = useState('');
  const [statusFilter, setStatusFilter] = useState<number | undefined>(undefined);
  const [page, setPage] = useState(0);
  const [pageSize] = useState(10);

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [branchToEdit, setBranchToEdit] = useState<BranchDto | null>(null);
  const [modalError, setModalError] = useState<string | null>(null);

  const [deleteConfirmBranch, setDeleteConfirmBranch] = useState<BranchDto | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);
  const [actionSuccess, setActionSuccess] = useState<string | null>(null);

  const { data: pageData, isLoading } = useQuery({
    queryKey: ['branches', { keyword, statusFilter, page, pageSize }],
    queryFn: () =>
      branchesApi.searchBranches({
        keyword: keyword || undefined,
        isActive: statusFilter,
        page,
        size: pageSize,
        sortBy: 'id',
        sortDir: 'asc',
      }),
  });

  const createMutation = useMutation({
    mutationFn: (data: CreateBranchRequest) => branchesApi.createBranch(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['branches'] });
      queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
      setIsModalOpen(false);
      setModalError(null);
      setActionSuccess('បានបង្កើតសាខាថ្មីដោយជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      setModalError(err.response?.data?.messageKh || 'មិនអាចបង្កើតសាខាថ្មីបានឡើយ');
    },
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: UpdateBranchRequest }) =>
      branchesApi.updateBranch(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['branches'] });
      queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
      setIsModalOpen(false);
      setBranchToEdit(null);
      setModalError(null);
      setActionSuccess('បានកែប្រែព័ត៌មានសាខាជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      setModalError(err.response?.data?.messageKh || 'មិនអាចកែប្រែព័ត៌មានសាខាបានឡើយ');
    },
  });

  const statusMutation = useMutation({
    mutationFn: ({ id, active }: { id: number; active: number }) =>
      branchesApi.updateBranchStatus(id, active),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['branches'] });
      queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
      setActionSuccess('បានផ្លាស់ប្តូរស្ថានភាពសាខាជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      setActionError(err.response?.data?.messageKh || 'មិនអាចផ្លាស់ប្តូរស្ថានភាពសាខាបានឡើយ');
      setTimeout(() => setActionError(null), 5000);
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => branchesApi.deleteBranch(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['branches'] });
      queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
      setDeleteConfirmBranch(null);
      setActionSuccess('បានលុបសាខាដោយជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      setActionError(err.response?.data?.messageKh || 'មិនអាចលុបសាខាបានឡើយ');
      setDeleteConfirmBranch(null);
      setTimeout(() => setActionError(null), 6000);
    },
  });

  const handleOpenCreateModal = () => {
    setBranchToEdit(null);
    setModalError(null);
    setIsModalOpen(true);
  };

  const handleOpenEditModal = (branch: BranchDto) => {
    setBranchToEdit(branch);
    setModalError(null);
    setIsModalOpen(true);
  };

  const handleModalSubmit = (data: CreateBranchRequest | UpdateBranchRequest) => {
    if (branchToEdit) {
      updateMutation.mutate({ id: branchToEdit.id, data: data as UpdateBranchRequest });
    } else {
      createMutation.mutate(data as CreateBranchRequest);
    }
  };

  const handleToggleStatus = (branch: BranchDto) => {
    const nextStatus = branch.isActive === 1 ? 0 : 1;
    statusMutation.mutate({ id: branch.id, active: nextStatus });
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="flex items-center gap-2 text-2xl font-bold text-slate-800">
            <Building className="h-7 w-7 text-indigo-600" />
            សាខាសាលារៀន (School Branches)
          </h1>
          <p className="text-sm text-slate-500">
            គ្រប់គ្រងទីស្នាក់ការកណ្តាល និងសាខានានារបស់គ្រឹះស្ថានសិក្សា
          </p>
        </div>

        <button
          onClick={handleOpenCreateModal}
          className="inline-flex items-center gap-2 rounded-lg bg-indigo-600 px-4 py-2.5 text-sm font-medium text-white shadow-xs hover:bg-indigo-700 focus:outline-hidden focus:ring-2 focus:ring-indigo-500"
        >
          <Plus className="h-4 w-4" />
          <span>បង្កើតសាខាថ្មី</span>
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

      {/* Filter and Search Bar */}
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
            placeholder="ស្វែងរកតាមឈ្មោះសាខា ឬកូដសម្គាល់..."
            className="w-full rounded-lg border border-slate-200 py-2 pl-9 pr-4 text-sm text-slate-800 placeholder-slate-400 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
          />
        </div>

        <div className="flex items-center gap-3">
          <select
            value={statusFilter === undefined ? '' : statusFilter}
            onChange={(e) => {
              const val = e.target.value;
              setStatusFilter(val === '' ? undefined : Number(val));
              setPage(0);
            }}
            className="rounded-lg border border-slate-200 bg-white px-3 py-2 text-sm text-slate-700 focus:border-indigo-500 focus:outline-hidden"
          >
            <option value="">ស្ថានភាពទាំងអស់</option>
            <option value="1">កំពុងដំណើរការ (Active)</option>
            <option value="0">បានបិទ (Inactive)</option>
          </select>
        </div>
      </div>

      {/* Branch Table */}
      <div className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-xs">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm text-slate-600">
            <thead className="border-b border-slate-200 bg-slate-50 text-xs font-semibold uppercase text-slate-500">
              <tr>
                <th className="px-6 py-4">កូដសាខា</th>
                <th className="px-6 py-4">ឈ្មោះសាខា</th>
                <th className="px-6 py-4">ទំនាក់ទំនង</th>
                <th className="px-6 py-4">អាសយដ្ឋាន</th>
                <th className="px-6 py-4">ស្ថានភាព</th>
                <th className="px-6 py-4 text-right">សកម្មភាព</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {isLoading ? (
                <tr>
                  <td colSpan={6} className="px-6 py-12 text-center text-slate-400">
                    <div className="inline-block h-6 w-6 animate-spin rounded-full border-2 border-indigo-600 border-t-transparent" />
                    <p className="mt-2 text-xs">កំពុងទាញយកទិន្នន័យ...</p>
                  </td>
                </tr>
              ) : pageData?.content.length === 0 ? (
                <tr>
                  <td colSpan={6} className="px-6 py-12 text-center text-slate-400">
                    <Building className="mx-auto mb-2 h-8 w-8 text-slate-300" />
                    <p className="text-sm">មិនមានសាខាត្រូវបានរកឃើញឡើយ</p>
                  </td>
                </tr>
              ) : (
                pageData?.content.map((branch) => (
                  <tr key={branch.id} className="hover:bg-slate-50/70 transition-colors">
                    <td className="px-6 py-4 font-mono font-medium text-slate-800">
                      <span className="rounded-md bg-slate-100 px-2.5 py-1 text-xs font-semibold text-slate-700">
                        {branch.code}
                      </span>
                    </td>
                    <td className="px-6 py-4">
                      <div className="flex items-center gap-2">
                        <div>
                          <div className="font-semibold text-slate-800 flex items-center gap-1.5">
                            {branch.nameKm}
                            {branch.isMain === 1 && (
                              <span className="inline-flex items-center gap-1 rounded-full bg-indigo-50 px-2 py-0.5 text-xs font-medium text-indigo-700 border border-indigo-200">
                                <ShieldCheck className="h-3 w-3" />
                                ទីស្នាក់ការកណ្តាល
                              </span>
                            )}
                          </div>
                          {branch.nameEn && (
                            <div className="text-xs text-slate-400">{branch.nameEn}</div>
                          )}
                        </div>
                      </div>
                    </td>
                    <td className="px-6 py-4">
                      <div className="space-y-1 text-xs">
                        {branch.phone && (
                          <div className="flex items-center gap-1.5 text-slate-600">
                            <Phone className="h-3 w-3 text-slate-400" />
                            <span>{branch.phone}</span>
                          </div>
                        )}
                        {branch.email && (
                          <div className="flex items-center gap-1.5 text-slate-600">
                            <Mail className="h-3 w-3 text-slate-400" />
                            <span>{branch.email}</span>
                          </div>
                        )}
                      </div>
                    </td>
                    <td className="px-6 py-4 max-w-xs truncate text-xs text-slate-600">
                      {branch.address ? (
                        <div className="flex items-center gap-1.5">
                          <MapPin className="h-3 w-3 text-slate-400 shrink-0" />
                          <span className="truncate">{branch.address}</span>
                        </div>
                      ) : (
                        <span className="text-slate-400">-</span>
                      )}
                    </td>
                    <td className="px-6 py-4">
                      <button
                        onClick={() => handleToggleStatus(branch)}
                        title={branch.isActive === 1 ? 'ចុចដើម្បីបិទដំណើរការ' : 'ចុចដើម្បីបើកដំណើរការ'}
                        className={`inline-flex items-center gap-1 rounded-full px-2.5 py-1 text-xs font-semibold cursor-pointer transition-colors ${
                          branch.isActive === 1
                            ? 'bg-emerald-50 text-emerald-700 border border-emerald-200 hover:bg-emerald-100'
                            : 'bg-slate-100 text-slate-600 border border-slate-200 hover:bg-slate-200'
                        }`}
                      >
                        {branch.isActive === 1 ? (
                          <>
                            <CheckCircle2 className="h-3.5 w-3.5 text-emerald-600" />
                            <span>ដំណើរការ</span>
                          </>
                        ) : (
                          <>
                            <XCircle className="h-3.5 w-3.5 text-slate-400" />
                            <span>បានបិទ</span>
                          </>
                        )}
                      </button>
                    </td>
                    <td className="px-6 py-4 text-right">
                      <div className="flex items-center justify-end gap-2">
                        <button
                          onClick={() => handleOpenEditModal(branch)}
                          className="rounded-lg p-1.5 text-slate-500 hover:bg-slate-100 hover:text-indigo-600 transition-colors"
                          title="កែប្រែ"
                        >
                          <Edit2 className="h-4 w-4" />
                        </button>
                        <button
                          onClick={() => setDeleteConfirmBranch(branch)}
                          disabled={branch.isMain === 1}
                          className={`rounded-lg p-1.5 transition-colors ${
                            branch.isMain === 1
                              ? 'text-slate-300 cursor-not-allowed'
                              : 'text-slate-500 hover:bg-rose-50 hover:text-rose-600'
                          }`}
                          title={branch.isMain === 1 ? 'មិនអាចលុបសាខាមេឡើយ' : 'លុបសាខា'}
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

        {/* Pagination Footer */}
        {pageData && pageData.totalPages > 1 && (
          <div className="flex items-center justify-between border-t border-slate-200 bg-slate-50 px-6 py-3 text-xs text-slate-600">
            <div>
              បង្ហាញសរុប {pageData.totalElements} សាខា (ទំព័រ {page + 1} នៃ {pageData.totalPages})
            </div>
            <div className="flex items-center gap-2">
              <button
                disabled={page === 0}
                onClick={() => setPage((p) => Math.max(0, p - 1))}
                className="rounded-md border border-slate-300 bg-white px-3 py-1.5 font-medium hover:bg-slate-50 disabled:opacity-40"
              >
                ថយក្រោយ
              </button>
              <button
                disabled={pageData.last}
                onClick={() => setPage((p) => p + 1)}
                className="rounded-md border border-slate-300 bg-white px-3 py-1.5 font-medium hover:bg-slate-50 disabled:opacity-40"
              >
                បន្ទាប់
              </button>
            </div>
          </div>
        )}
      </div>

      {/* Modal Dialog */}
      <BranchModal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        onSubmit={handleModalSubmit}
        isLoading={createMutation.isPending || updateMutation.isPending}
        branchToEdit={branchToEdit}
        errorMessage={modalError}
      />

      {/* Delete Confirmation Modal */}
      {deleteConfirmBranch && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs">
          <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl animate-scaleUp">
            <div className="flex items-center gap-3 text-rose-600 mb-3">
              <AlertCircle className="h-6 w-6" />
              <h3 className="text-lg font-bold text-slate-800">បញ្ជាក់ការលុបសាខា</h3>
            </div>
            <p className="text-sm text-slate-600">
              តើអ្នកប្រាកដជាចង់លុបសាខា <span className="font-semibold text-slate-900">"{deleteConfirmBranch.nameKm}"</span> ({deleteConfirmBranch.code}) នេះមែនទេ?
            </p>
            <p className="mt-2 text-xs text-slate-500">
              ចំណាំ៖ សាខាដែលមានទិន្នន័យកំពុងប្រើប្រាស់ មិនអាចលុបបានឡើយ (ត្រូវបិទដំណើរការជំនួសវិញ)។
            </p>
            <div className="mt-6 flex justify-end gap-3">
              <button
                type="button"
                onClick={() => setDeleteConfirmBranch(null)}
                className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
              >
                បោះបង់
              </button>
              <button
                type="button"
                onClick={() => deleteMutation.mutate(deleteConfirmBranch.id)}
                disabled={deleteMutation.isPending}
                className="rounded-lg bg-rose-600 px-4 py-2 text-sm font-medium text-white hover:bg-rose-700 disabled:opacity-50"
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
