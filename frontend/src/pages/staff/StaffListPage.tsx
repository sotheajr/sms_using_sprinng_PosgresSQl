import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import { staffApi } from '../../api/staff';
import { branchesApi } from '../../api/branches';
import { StaffDto, CreateStaffRequest, UpdateStaffRequest } from '../../types';
import { StaffModal } from './StaffModal';
import { StaffImportModal } from './StaffImportModal';
import {
  Users,
  Plus,
  Search,
  FileSpreadsheet,
  Download,
  Upload,
  Edit2,
  Trash2,
  AlertCircle,
  CheckCircle2,
  User,
  ShieldCheck,
  Eye,
  Phone,
  Mail,
  Building,
} from 'lucide-react';

export const StaffListPage: React.FC = () => {
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const [keyword, setKeyword] = useState('');
  const [positionFilter, setPositionFilter] = useState('');
  const [departmentFilter, setDepartmentFilter] = useState('');
  const [branchFilter, setBranchFilter] = useState<number | undefined>(undefined);
  const [statusFilter, setStatusFilter] = useState('');
  const [page, setPage] = useState(0);
  const [pageSize] = useState(10);

  // Modals
  const [isStaffModalOpen, setIsStaffModalOpen] = useState(false);
  const [staffToEdit, setStaffToEdit] = useState<StaffDto | null>(null);
  const [staffModalError, setStaffModalError] = useState<string | null>(null);

  const [isImportModalOpen, setIsImportModalOpen] = useState(false);
  const [deleteConfirmStaff, setDeleteConfirmStaff] = useState<StaffDto | null>(null);

  const [actionSuccess, setActionSuccess] = useState<string | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);

  // Fetch branches for dropdown
  const { data: branchData } = useQuery({
    queryKey: ['branches-all'],
    queryFn: () => branchesApi.searchBranches({ size: 100 }),
  });
  const branches = branchData?.content || [];

  // Fetch staff list
  const { data: pageData, isLoading } = useQuery({
    queryKey: [
      'staff-list',
      { keyword, positionFilter, departmentFilter, branchFilter, statusFilter, page, pageSize },
    ],
    queryFn: () =>
      staffApi.searchStaff({
        keyword: keyword || undefined,
        position: positionFilter || undefined,
        department: departmentFilter || undefined,
        branchId: branchFilter,
        status: statusFilter || undefined,
        page,
        size: pageSize,
        sortBy: 'id',
        sortDir: 'desc',
      }),
  });

  // Mutations
  const createMutation = useMutation({
    mutationFn: (data: CreateStaffRequest) => staffApi.createStaff(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['staff-list'] });
      queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
      setIsStaffModalOpen(false);
      setStaffModalError(null);
      setActionSuccess('បានបង្កើតបុគ្គលិកថ្មីដោយជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      setStaffModalError(err.response?.data?.messageKh || 'មិនអាចបង្កើតបុគ្គលិកថ្មីបានឡើយ');
    },
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: UpdateStaffRequest }) =>
      staffApi.updateStaff(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['staff-list'] });
      queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
      setIsStaffModalOpen(false);
      setStaffToEdit(null);
      setStaffModalError(null);
      setActionSuccess('បានកែប្រែព័ត៌មានបុគ្គលិកជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      setStaffModalError(err.response?.data?.messageKh || 'មិនអាចកែប្រែព័ត៌មានបុគ្គលិកបានឡើយ');
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => staffApi.deleteStaff(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['staff-list'] });
      queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
      setDeleteConfirmStaff(null);
      setActionSuccess('បានលុបបុគ្គលិកដោយជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      setActionError(err.response?.data?.messageKh || 'មិនអាចលុបបុគ្គលិកបានឡើយ');
      setDeleteConfirmStaff(null);
      setTimeout(() => setActionError(null), 5000);
    },
  });

  const handleModalSubmit = (data: CreateStaffRequest | UpdateStaffRequest) => {
    if (staffToEdit) {
      updateMutation.mutate({ id: staffToEdit.id, data: data as UpdateStaffRequest });
    } else {
      createMutation.mutate(data as CreateStaffRequest);
    }
  };

  const handleExportExcel = async () => {
    try {
      const blob = await staffApi.exportStaff({
        keyword: keyword || undefined,
        position: positionFilter || undefined,
        department: departmentFilter || undefined,
        branchId: branchFilter,
        status: statusFilter || undefined,
      });
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `staff_list_${new Date().toISOString().split('T')[0]}.xlsx`;
      document.body.appendChild(a);
      a.click();
      a.remove();
      window.URL.revokeObjectURL(url);
    } catch {
      setActionError('មិនអាច Export ទិន្នន័យជា Excel បានឡើយ');
    }
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="flex items-center gap-2 text-2xl font-bold text-slate-800">
            <Users className="h-7 w-7 text-indigo-600" />
            បុគ្គលិក & គ្រូបង្រៀន (Staff & Teachers)
          </h1>
          <p className="text-sm text-slate-500">
            គ្រប់គ្រងបញ្ជីគ្រូបង្រៀន បុគ្គលិករដ្ឋបាល កិច្ចសន្យា និងគណនីចូលប្រព័ន្ធ
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <button
            onClick={() => setIsImportModalOpen(true)}
            className="inline-flex items-center gap-1.5 rounded-lg border border-slate-300 bg-white px-3.5 py-2 text-sm font-medium text-slate-700 shadow-xs hover:bg-slate-50 transition-colors"
          >
            <Upload className="h-4 w-4 text-emerald-600" />
            <span>នាំចូល (Import)</span>
          </button>

          <button
            onClick={handleExportExcel}
            className="inline-flex items-center gap-1.5 rounded-lg border border-slate-300 bg-white px-3.5 py-2 text-sm font-medium text-slate-700 shadow-xs hover:bg-slate-50 transition-colors"
          >
            <Download className="h-4 w-4 text-indigo-600" />
            <span>នាំចេញ Excel</span>
          </button>

          <button
            onClick={() => {
              setStaffToEdit(null);
              setStaffModalError(null);
              setIsStaffModalOpen(true);
            }}
            className="inline-flex items-center gap-2 rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white shadow-xs hover:bg-indigo-700 focus:outline-hidden focus:ring-2 focus:ring-indigo-500"
          >
            <Plus className="h-4 w-4" />
            <span>បង្កើតបុគ្គលិកថ្មី</span>
          </button>
        </div>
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

      {/* Filters Bar */}
      <div className="flex flex-col gap-3 rounded-xl border border-slate-200 bg-white p-4 shadow-xs lg:flex-row lg:items-center lg:justify-between">
        <div className="relative flex-1">
          <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
          <input
            type="text"
            value={keyword}
            onChange={(e) => {
              setKeyword(e.target.value);
              setPage(0);
            }}
            placeholder="ស្វែងរកតាមឈ្មោះ កូដ លេខទូរស័ព្ទ អ៊ីមែល..."
            className="w-full rounded-lg border border-slate-200 py-2 pl-9 pr-4 text-sm text-slate-800 placeholder-slate-400 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
          />
        </div>

        <div className="grid grid-cols-2 gap-2 sm:flex sm:items-center">
          <select
            value={positionFilter}
            onChange={(e) => {
              setPositionFilter(e.target.value);
              setPage(0);
            }}
            className="rounded-lg border border-slate-200 bg-white px-3 py-2 text-sm text-slate-700 focus:border-indigo-500 focus:outline-hidden"
          >
            <option value="">មុខតំណែងទាំងអស់</option>
            <option value="TEACHER">គ្រូបង្រៀន (Teacher)</option>
            <option value="HEAD_TEACHER">ប្រធានផ្នែកបង្រៀន</option>
            <option value="ACADEMIC_ADMIN">រដ្ឋបាលសិក្សា</option>
            <option value="HR_OFFICER">មន្ត្រីបុគ្គលិក</option>
            <option value="ACCOUNTANT">គណនេយ្យករ</option>
            <option value="CASHIER">បេឡាធិការ</option>
            <option value="LIBRARIAN">បណ្ណារក្ស</option>
          </select>

          <select
            value={branchFilter === undefined ? '' : branchFilter}
            onChange={(e) => {
              const val = e.target.value;
              setBranchFilter(val === '' ? undefined : Number(val));
              setPage(0);
            }}
            className="rounded-lg border border-slate-200 bg-white px-3 py-2 text-sm text-slate-700 focus:border-indigo-500 focus:outline-hidden"
          >
            <option value="">សាខាទាំងអស់</option>
            {branches.map((b) => (
              <option key={b.id} value={b.id}>
                {b.nameKm}
              </option>
            ))}
          </select>

          <select
            value={statusFilter}
            onChange={(e) => {
              setStatusFilter(e.target.value);
              setPage(0);
            }}
            className="rounded-lg border border-slate-200 bg-white px-3 py-2 text-sm text-slate-700 focus:border-indigo-500 focus:outline-hidden"
          >
            <option value="">ស្ថានភាពទាំងអស់</option>
            <option value="ACTIVE">កំពុងបម្រើការងារ (Active)</option>
            <option value="INACTIVE">ផ្អាកការងារ (Inactive)</option>
            <option value="ON_LEAVE">សម្រាកលំហែ (On Leave)</option>
            <option value="RESIGNED">លាឈប់ (Resigned)</option>
          </select>
        </div>
      </div>

      {/* Staff Table */}
      <div className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-xs">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm text-slate-600">
            <thead className="border-b border-slate-200 bg-slate-50 text-xs font-semibold uppercase text-slate-500">
              <tr>
                <th className="px-6 py-4">បុគ្គលិក</th>
                <th className="px-6 py-4">កូដសម្គាល់</th>
                <th className="px-6 py-4">មុខតំណែង & ផ្នែក</th>
                <th className="px-6 py-4">ទំនាក់ទំនង</th>
                <th className="px-6 py-4">សាខា</th>
                <th className="px-6 py-4">គណនីប្រព័ន្ធ</th>
                <th className="px-6 py-4">ស្ថានភាព</th>
                <th className="px-6 py-4 text-right">សកម្មភាព</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {isLoading ? (
                <tr>
                  <td colSpan={8} className="px-6 py-12 text-center text-slate-400">
                    <div className="inline-block h-6 w-6 animate-spin rounded-full border-2 border-indigo-600 border-t-transparent" />
                    <p className="mt-2 text-xs">កំពុងទាញយកទិន្នន័យ...</p>
                  </td>
                </tr>
              ) : pageData?.content.length === 0 ? (
                <tr>
                  <td colSpan={8} className="px-6 py-12 text-center text-slate-400">
                    <Users className="mx-auto mb-2 h-8 w-8 text-slate-300" />
                    <p className="text-sm">មិនមានបុគ្គលិកត្រូវបានរកឃើញឡើយ</p>
                  </td>
                </tr>
              ) : (
                pageData?.content.map((staff) => (
                  <tr key={staff.id} className="hover:bg-slate-50/70 transition-colors">
                    {/* Staff Photo & Name */}
                    <td className="px-6 py-4">
                      <div className="flex items-center gap-3">
                        {staff.photo ? (
                          <img
                            src={staff.photo}
                            alt={staff.nameKm}
                            className="h-10 w-10 rounded-full object-cover border border-slate-200"
                          />
                        ) : (
                          <div className="flex h-10 w-10 items-center justify-center rounded-full bg-indigo-50 text-indigo-600 border border-indigo-100 font-bold text-sm">
                            {staff.nameKm.charAt(0)}
                          </div>
                        )}
                        <div>
                          <div
                            onClick={() => navigate(`/hr/staff/${staff.id}`)}
                            className="font-semibold text-slate-900 hover:text-indigo-600 cursor-pointer transition-colors"
                          >
                            {staff.nameKm}
                          </div>
                          <div className="text-xs text-slate-400">
                            {staff.nameEn || (staff.gender === 'MALE' ? 'ប្រុស' : 'ស្រី')}
                          </div>
                        </div>
                      </div>
                    </td>

                    {/* Code */}
                    <td className="px-6 py-4 font-mono font-medium text-slate-800">
                      <span className="rounded-md bg-slate-100 px-2 py-0.5 text-xs text-slate-700">
                        {staff.code}
                      </span>
                    </td>

                    {/* Position & Department */}
                    <td className="px-6 py-4">
                      <div className="font-medium text-slate-800 text-xs">
                        {staff.position === 'TEACHER' ? 'គ្រូបង្រៀន (Teacher)' : staff.position}
                      </div>
                      {staff.department && (
                        <div className="text-xs text-slate-400">{staff.department}</div>
                      )}
                    </td>

                    {/* Contact */}
                    <td className="px-6 py-4">
                      <div className="space-y-0.5 text-xs">
                        <div className="flex items-center gap-1.5 text-slate-700">
                          <Phone className="h-3 w-3 text-slate-400" />
                          <span>{staff.phone}</span>
                        </div>
                        {staff.email && (
                          <div className="flex items-center gap-1.5 text-slate-500">
                            <Mail className="h-3 w-3 text-slate-400" />
                            <span className="truncate max-w-[140px]">{staff.email}</span>
                          </div>
                        )}
                      </div>
                    </td>

                    {/* Branch */}
                    <td className="px-6 py-4 text-xs text-slate-600">
                      <div className="flex items-center gap-1">
                        <Building className="h-3 w-3 text-slate-400" />
                        <span>{staff.branchNameKm || 'ទីស្នាក់ការកណ្តាល'}</span>
                      </div>
                    </td>

                    {/* SysUser Status */}
                    <td className="px-6 py-4">
                      {staff.sysUsername ? (
                        <span className="inline-flex items-center gap-1 rounded-full bg-emerald-50 px-2.5 py-0.5 text-xs font-semibold text-emerald-700 border border-emerald-200">
                          <ShieldCheck className="h-3.5 w-3.5 text-emerald-600" />
                          <span>{staff.sysUsername}</span>
                        </span>
                      ) : (
                        <span className="text-xs text-slate-400 italic">-- គ្មានគណនី --</span>
                      )}
                    </td>

                    {/* Status */}
                    <td className="px-6 py-4">
                      <span
                        className={`inline-flex rounded-full px-2.5 py-0.5 text-xs font-semibold ${
                          staff.status === 'ACTIVE'
                            ? 'bg-emerald-50 text-emerald-700 border border-emerald-200'
                            : staff.status === 'ON_LEAVE'
                            ? 'bg-amber-50 text-amber-700 border border-amber-200'
                            : 'bg-slate-100 text-slate-600 border border-slate-200'
                        }`}
                      >
                        {staff.status === 'ACTIVE'
                          ? 'កំពុងបម្រើការងារ'
                          : staff.status === 'ON_LEAVE'
                          ? 'សម្រាកលំហែ'
                          : staff.status === 'RESIGNED'
                          ? 'លាឈប់'
                          : 'ផ្អាកការងារ'}
                      </span>
                    </td>

                    {/* Actions */}
                    <td className="px-6 py-4 text-right">
                      <div className="flex items-center justify-end gap-1.5">
                        <button
                          onClick={() => navigate(`/hr/staff/${staff.id}`)}
                          className="rounded-lg p-1.5 text-slate-500 hover:bg-indigo-50 hover:text-indigo-600 transition-colors"
                          title="មើលប្រវត្តិរូប (Profile)"
                        >
                          <Eye className="h-4 w-4" />
                        </button>
                        <button
                          onClick={() => {
                            setStaffToEdit(staff);
                            setStaffModalError(null);
                            setIsStaffModalOpen(true);
                          }}
                          className="rounded-lg p-1.5 text-slate-500 hover:bg-slate-100 hover:text-indigo-600 transition-colors"
                          title="កែប្រែ"
                        >
                          <Edit2 className="h-4 w-4" />
                        </button>
                        <button
                          onClick={() => setDeleteConfirmStaff(staff)}
                          className="rounded-lg p-1.5 text-slate-500 hover:bg-rose-50 hover:text-rose-600 transition-colors"
                          title="លុប"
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
        {pageData && pageData.totalPages > 1 && (
          <div className="flex items-center justify-between border-t border-slate-200 bg-slate-50 px-6 py-3 text-xs text-slate-600">
            <div>
              បង្ហាញសរុប {pageData.totalElements} នាក់ (ទំព័រ {page + 1} នៃ {pageData.totalPages})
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

      {/* Staff Modal */}
      <StaffModal
        isOpen={isStaffModalOpen}
        onClose={() => setIsStaffModalOpen(false)}
        onSubmit={handleModalSubmit}
        isLoading={createMutation.isPending || updateMutation.isPending}
        staffToEdit={staffToEdit}
        branches={branches}
        errorMessage={staffModalError}
      />

      {/* Import Modal */}
      <StaffImportModal
        isOpen={isImportModalOpen}
        onClose={() => setIsImportModalOpen(false)}
        onSuccess={() => {
          queryClient.invalidateQueries({ queryKey: ['staff-list'] });
          queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
          setActionSuccess('បាននាំចូលបុគ្គលិកដោយជោគជ័យ!');
          setTimeout(() => setActionSuccess(null), 4000);
        }}
      />

      {/* Delete Confirmation */}
      {deleteConfirmStaff && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs">
          <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl animate-scaleUp">
            <div className="flex items-center gap-3 text-rose-600 mb-3">
              <AlertCircle className="h-6 w-6" />
              <h3 className="text-lg font-bold text-slate-800">បញ្ជាក់ការលុបបុគ្គលិក</h3>
            </div>
            <p className="text-sm text-slate-600">
              តើអ្នកប្រាកដជាចង់លុបបុគ្គលិក <span className="font-semibold text-slate-900">"{deleteConfirmStaff.nameKm}"</span> ({deleteConfirmStaff.code}) នេះមែនទេ?
            </p>
            <p className="mt-2 text-xs text-slate-500">
              ចំណាំ៖ គណនីចូលប្រើប្រព័ន្ធរបស់បុគ្គលិកនេះ (ប្រសិនបើមាន) នឹងត្រូវបិទដំណើរការដោយស្វ័យប្រវត្តិ។
            </p>
            <div className="mt-6 flex justify-end gap-3">
              <button
                type="button"
                onClick={() => setDeleteConfirmStaff(null)}
                className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
              >
                បោះបង់
              </button>
              <button
                type="button"
                onClick={() => deleteMutation.mutate(deleteConfirmStaff.id)}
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
