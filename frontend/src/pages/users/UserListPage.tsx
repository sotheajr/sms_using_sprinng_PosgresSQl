import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  Users,
  Search,
  Filter,
  UserPlus,
  Edit,
  KeyRound,
  History,
  Trash2,
  Lock,
  Unlock,
  CheckCircle2,
  XCircle,
  ChevronLeft,
  ChevronRight,
  ShieldAlert,
  ArrowUpDown,
  RefreshCw,
} from 'lucide-react';
import { usersApi, UserFilterParams } from '../../api/users';
import { UserDto, RoleDto } from '../../types';
import { useAuth } from '../../context/AuthContext';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { UserCreateModal } from './UserCreateModal';
import { UserEditModal } from './UserEditModal';
import { UserResetPasswordModal } from './UserResetPasswordModal';
import { UserLoginHistoryModal } from './UserLoginHistoryModal';

export const UserListPage: React.FC = () => {
  const queryClient = useQueryClient();
  const { hasAnyRole, hasRole } = useAuth();

  // Search & Filter State
  const [search, setSearch] = useState('');
  const [selectedRole, setSelectedRole] = useState<string>('');
  const [selectedStatus, setSelectedStatus] = useState<string>('');
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [sortField, setSortField] = useState('id');
  const [sortDir, setSortDir] = useState<'asc' | 'desc'>('desc');

  // Modal states
  const [createModalOpen, setCreateModalOpen] = useState(false);
  const [editModalOpen, setEditModalOpen] = useState(false);
  const [resetModalOpen, setResetModalOpen] = useState(false);
  const [historyModalOpen, setHistoryModalOpen] = useState(false);
  const [selectedUser, setSelectedUser] = useState<UserDto | null>(null);

  // Notification / Alert message
  const [alertMessage, setAlertMessage] = useState<{ type: 'success' | 'error'; text: string } | null>(null);

  const showAlert = (type: 'success' | 'error', text: string) => {
    setAlertMessage({ type, text });
    setTimeout(() => setAlertMessage(null), 4000);
  };

  // 1. Fetch Roles for dropdown and form
  const { data: rolesData } = useQuery({
    queryKey: ['roles'],
    queryFn: usersApi.getRoles,
  });
  const roles: RoleDto[] = rolesData?.data || [];

  // 2. Fetch Users with filters
  const filterParams: UserFilterParams = {
    search: search.trim() || undefined,
    role: selectedRole || undefined,
    isActive: selectedStatus !== '' ? Number(selectedStatus) : undefined,
    page,
    size: pageSize,
    sortField,
    sortDir,
  };

  const { data: usersData, isLoading, isFetching, refetch } = useQuery({
    queryKey: ['users', filterParams],
    queryFn: () => usersApi.getUsers(filterParams),
  });

  const pageData = usersData?.data;
  const users = pageData?.content || [];

  // Mutations
  const toggleStatusMutation = useMutation({
    mutationFn: usersApi.toggleStatus,
    onSuccess: (res) => {
      queryClient.invalidateQueries({ queryKey: ['users'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      showAlert('success', res.messageKh || 'កែប្រែស្ថានភាពជោគជ័យ');
    },
    onError: () => showAlert('error', 'មានបញ្ហាក្នុងការកែប្រែស្ថានភាព'),
  });

  const unlockMutation = useMutation({
    mutationFn: usersApi.unlockUser,
    onSuccess: (res) => {
      queryClient.invalidateQueries({ queryKey: ['users'] });
      showAlert('success', res.messageKh || 'បានដោះសោរគណនីជោគជ័យ');
    },
    onError: () => showAlert('error', 'មានបញ្ហាក្នុងការដោះសោរគណនី'),
  });

  const deleteMutation = useMutation({
    mutationFn: usersApi.deleteUser,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['users'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      showAlert('success', 'បានលុបគណនី (Soft Delete) ដោយជោគជ័យ');
    },
    onError: () => showAlert('error', 'មានបញ្ហាក្នុងការលុបគណនី'),
  });

  const handleDelete = (user: UserDto) => {
    if (window.confirm(`តើអ្នកពិតជាចង់លុបគណនី "${user.username}" (${user.fullNameKh}) មែនទេ?`)) {
      deleteMutation.mutate(user.id);
    }
  };

  const handleSort = (field: string) => {
    if (sortField === field) {
      setSortDir((d) => (d === 'asc' ? 'desc' : 'asc'));
    } else {
      setSortField(field);
      setSortDir('asc');
    }
    setPage(0);
  };

  const canManageUsers = hasAnyRole(['DEVELOPER', 'SCHOOL_DIRECTOR']);
  const canDeleteUser = hasRole('DEVELOPER');

  return (
    <div className="space-y-6 animate-fadeIn">
      {/* Top Banner / Breadcrumb */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <div className="flex items-center space-x-2 text-xs font-semibold text-indigo-600 mb-1">
            <span className="hover:underline cursor-pointer">គណនី & ប្រព័ន្ធ</span>
            <span>/</span>
            <span className="text-slate-500">អ្នកប្រើប្រាស់</span>
          </div>
          <h1 className="text-xl sm:text-2xl font-extrabold text-slate-800 tracking-tight flex items-center space-x-2.5">
            <Users className="w-6 h-6 text-indigo-600" />
            <span>គ្រប់គ្រងអ្នកប្រើប្រាស់ (User Management)</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            គ្រប់គ្រងគណនីបុគ្គលិក កំណត់តួនាទី បើក/ផ្អាកដំណើរការ និងតាមដានប្រវត្តិ
          </p>
        </div>

        {canManageUsers && (
          <button
            onClick={() => setCreateModalOpen(true)}
            className="inline-flex items-center justify-center px-4 py-2.5 rounded-xl bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-bold shadow-md shadow-indigo-600/20 transition-all space-x-2 focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:ring-offset-2 shrink-0"
          >
            <UserPlus className="w-4 h-4" />
            <span>បង្កើតអ្នកប្រើប្រាស់ថ្មី</span>
          </button>
        )}
      </div>

      {/* Floating Alert */}
      {alertMessage && (
        <div
          className={`p-3.5 rounded-xl text-xs font-semibold border flex items-center justify-between shadow-sm animate-slideDown ${
            alertMessage.type === 'success'
              ? 'bg-emerald-50 border-emerald-200 text-emerald-800'
              : 'bg-rose-50 border-rose-200 text-rose-800'
          }`}
        >
          <div className="flex items-center space-x-2">
            {alertMessage.type === 'success' ? (
              <CheckCircle2 className="w-4 h-4 text-emerald-600" />
            ) : (
              <XCircle className="w-4 h-4 text-rose-600" />
            )}
            <span>{alertMessage.text}</span>
          </div>
          <button onClick={() => setAlertMessage(null)} className="text-slate-400 hover:text-slate-600">
            &times;
          </button>
        </div>
      )}

      {/* Filter & Search Bar */}
      <div className="bg-white rounded-2xl border border-slate-200 p-4 shadow-xs space-y-3">
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3">
          {/* Search box */}
          <div className="relative">
            <Search className="w-4 h-4 absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" />
            <input
              type="text"
              value={search}
              onChange={(e) => {
                setSearch(e.target.value);
                setPage(0);
              }}
              placeholder="ស្វែងរកតាមឈ្មោះ, គណនី, ទូរស័ព្ទ..."
              className="w-full pl-9 pr-4 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:ring-2 focus:ring-indigo-500 focus:bg-white focus:outline-none transition-all"
            />
          </div>

          {/* Role filter */}
          <div className="relative">
            <Filter className="w-4 h-4 absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" />
            <select
              value={selectedRole}
              onChange={(e) => {
                setSelectedRole(e.target.value);
                setPage(0);
              }}
              className="w-full pl-9 pr-8 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:ring-2 focus:ring-indigo-500 focus:bg-white focus:outline-none appearance-none transition-all cursor-pointer"
            >
              <option value="">-- តួនាទីទាំងអស់ (All Roles) --</option>
              {roles.map((r) => (
                <option key={r.code} value={r.code}>
                  {r.nameKh} ({r.nameEn})
                </option>
              ))}
            </select>
          </div>

          {/* Status filter */}
          <div>
            <select
              value={selectedStatus}
              onChange={(e) => {
                setSelectedStatus(e.target.value);
                setPage(0);
              }}
              className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:ring-2 focus:ring-indigo-500 focus:bg-white focus:outline-none transition-all cursor-pointer"
            >
              <option value="">-- ស្ថានភាពទាំងអស់ (All Status) --</option>
              <option value="1">សកម្ម (Active)</option>
              <option value="0">ផ្អាក (Inactive)</option>
            </select>
          </div>

          {/* Refresh button */}
          <div className="flex items-center space-x-2">
            <button
              onClick={() => refetch()}
              className="flex-1 py-2 px-3 rounded-xl border border-slate-200 hover:bg-slate-50 text-xs font-semibold text-slate-700 flex items-center justify-center space-x-1.5 transition-colors"
            >
              <RefreshCw className={`w-3.5 h-3.5 ${isFetching ? 'animate-spin text-indigo-600' : ''}`} />
              <span>ទាញទិន្នន័យឡើងវិញ</span>
            </button>
            <select
              value={pageSize}
              onChange={(e) => {
                setPageSize(Number(e.target.value));
                setPage(0);
              }}
              className="px-2.5 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs cursor-pointer focus:outline-none"
            >
              <option value={10}>10 / ទំព័រ</option>
              <option value={20}>20 / ទំព័រ</option>
              <option value={50}>50 / ទំព័រ</option>
            </select>
          </div>
        </div>
      </div>

      {/* Main Table */}
      <div className="bg-white rounded-2xl border border-slate-200 shadow-xs overflow-hidden">
        {isLoading ? (
          <LoadingSpinner message="កំពុងទាញយកទិន្នន័យពី Oracle Database..." />
        ) : users.length === 0 ? (
          <div className="text-center py-16 px-4">
            <div className="w-12 h-12 bg-slate-100 text-slate-400 rounded-full flex items-center justify-center mx-auto mb-3">
              <Users className="w-6 h-6" />
            </div>
            <h3 className="text-sm font-bold text-slate-700">ពុំមានទិន្នន័យអ្នកប្រើប្រាស់ឡើយ</h3>
            <p className="text-xs text-slate-400 max-w-sm mx-auto mt-1">
              សូមសាកល្បងផ្លាស់ប្តូរពាក្យស្វែងរក ឬចុចប៊ូតុង "បង្កើតអ្នកប្រើប្រាស់ថ្មី" ដើម្បីបន្ថែម។
            </p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse text-xs">
              <thead>
                <tr className="border-b border-slate-200/80 bg-slate-50/80 text-slate-600 font-bold tracking-wide">
                  <th
                    onClick={() => handleSort('id')}
                    className="py-3 px-4 cursor-pointer hover:bg-slate-100 transition-colors"
                  >
                    <div className="flex items-center space-x-1">
                      <span>ID</span>
                      <ArrowUpDown className="w-3 h-3 text-slate-400" />
                    </div>
                  </th>
                  <th
                    onClick={() => handleSort('fullNameKh')}
                    className="py-3 px-4 cursor-pointer hover:bg-slate-100 transition-colors"
                  >
                    <div className="flex items-center space-x-1">
                      <span>ឈ្មោះអ្នកប្រើប្រាស់ (Full Name)</span>
                      <ArrowUpDown className="w-3 h-3 text-slate-400" />
                    </div>
                  </th>
                  <th
                    onClick={() => handleSort('username')}
                    className="py-3 px-4 cursor-pointer hover:bg-slate-100 transition-colors"
                  >
                    <div className="flex items-center space-x-1">
                      <span>ឈ្មោះគណនី (Username)</span>
                      <ArrowUpDown className="w-3 h-3 text-slate-400" />
                    </div>
                  </th>
                  <th className="py-3 px-4">តួនាទី (Roles)</th>
                  <th className="py-3 px-4">លេខទូរស័ព្ទ / អ៊ីមែល</th>
                  <th className="py-3 px-4 text-center">ស្ថានភាព (Status)</th>
                  <th className="py-3 px-4 text-center">សកម្មភាព (Actions)</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {users.map((u) => {
                  const isActive = u.isActive === 1;
                  const isLocked = u.isLocked === 1;

                  return (
                    <tr
                      key={u.id}
                      className="hover:bg-indigo-50/30 transition-colors group"
                    >
                      {/* ID */}
                      <td className="py-3.5 px-4 font-mono text-slate-400">
                        #{u.id}
                      </td>

                      {/* Name */}
                      <td className="py-3.5 px-4">
                        <div className="flex flex-col">
                          <span className="font-bold text-slate-800 text-xs">
                            {u.fullNameKh}
                          </span>
                          {u.fullNameEn && (
                            <span className="text-[11px] text-slate-400">
                              {u.fullNameEn}
                            </span>
                          )}
                        </div>
                      </td>

                      {/* Username */}
                      <td className="py-3.5 px-4 font-mono font-medium text-slate-700">
                        {u.username}
                      </td>

                      {/* Roles */}
                      <td className="py-3.5 px-4">
                        <div className="flex flex-wrap gap-1">
                          {u.roles?.map((r) => (
                            <span
                              key={r.code}
                              className="inline-flex items-center px-2 py-0.5 rounded-md text-[10px] font-semibold bg-indigo-50 text-indigo-700 border border-indigo-200/60"
                            >
                              {r.nameKh}
                            </span>
                          ))}
                        </div>
                      </td>

                      {/* Contact */}
                      <td className="py-3.5 px-4 text-slate-600">
                        <div>{u.phoneNumber || '---'}</div>
                        <div className="text-[11px] text-slate-400">{u.email || ''}</div>
                      </td>

                      {/* Status */}
                      <td className="py-3.5 px-4 text-center">
                        {isLocked ? (
                          <span className="inline-flex items-center px-2 py-0.5 rounded-full text-[10px] font-bold bg-amber-50 text-amber-700 border border-amber-200">
                            <Lock className="w-3 h-3 mr-1 text-amber-600" /> ចាក់សោរ
                          </span>
                        ) : isActive ? (
                          <span className="inline-flex items-center px-2 py-0.5 rounded-full text-[10px] font-bold bg-emerald-50 text-emerald-700 border border-emerald-200">
                            <CheckCircle2 className="w-3 h-3 mr-1 text-emerald-600" /> សកម្ម
                          </span>
                        ) : (
                          <span className="inline-flex items-center px-2 py-0.5 rounded-full text-[10px] font-bold bg-slate-100 text-slate-600 border border-slate-200">
                            <XCircle className="w-3 h-3 mr-1 text-slate-400" /> ផ្អាក
                          </span>
                        )}
                      </td>

                      {/* Actions */}
                      <td className="py-3.5 px-4 text-center">
                        <div className="flex items-center justify-center space-x-1">
                          {/* Unlock (if locked) */}
                          {isLocked && canManageUsers && (
                            <button
                              onClick={() => unlockMutation.mutate(u.id)}
                              title="ដោះសោរគណនី (Unlock)"
                              className="p-1.5 rounded-lg text-amber-600 hover:bg-amber-50 transition-colors"
                            >
                              <Unlock className="w-4 h-4" />
                            </button>
                          )}

                          {/* Toggle Active/Inactive */}
                          {canManageUsers && (
                            <button
                              onClick={() => toggleStatusMutation.mutate(u.id)}
                              title={isActive ? 'ផ្អាកដំណើរការ (Deactivate)' : 'បើកដំណើរការ (Activate)'}
                              className={`p-1.5 rounded-lg transition-colors ${
                                isActive
                                  ? 'text-slate-400 hover:text-amber-600 hover:bg-amber-50'
                                  : 'text-emerald-600 hover:bg-emerald-50'
                              }`}
                            >
                              {isActive ? <Lock className="w-4 h-4" /> : <Unlock className="w-4 h-4" />}
                            </button>
                          )}

                          {/* Edit */}
                          {canManageUsers && (
                            <button
                              onClick={() => {
                                setSelectedUser(u);
                                setEditModalOpen(true);
                              }}
                              title="កែប្រែព័ត៌មាន (Edit)"
                              className="p-1.5 rounded-lg text-indigo-600 hover:bg-indigo-50 transition-colors"
                            >
                              <Edit className="w-4 h-4" />
                            </button>
                          )}

                          {/* Reset Password */}
                          {canManageUsers && (
                            <button
                              onClick={() => {
                                setSelectedUser(u);
                                setResetModalOpen(true);
                              }}
                              title="កំណត់ពាក្យសម្ងាត់ថ្មី (Reset Password)"
                              className="p-1.5 rounded-lg text-amber-600 hover:bg-amber-50 transition-colors"
                            >
                              <KeyRound className="w-4 h-4" />
                            </button>
                          )}

                          {/* Login History */}
                          <button
                            onClick={() => {
                              setSelectedUser(u);
                              setHistoryModalOpen(true);
                            }}
                            title="ប្រវត្តិការចូលប្រព័ន្ធ (Login History)"
                            className="p-1.5 rounded-lg text-slate-500 hover:bg-slate-100 transition-colors"
                          >
                            <History className="w-4 h-4" />
                          </button>

                          {/* Delete (Soft delete) */}
                          {canDeleteUser && (
                            <button
                              onClick={() => handleDelete(u)}
                              title="លុបគណនី (Soft Delete)"
                              className="p-1.5 rounded-lg text-rose-500 hover:bg-rose-50 transition-colors"
                            >
                              <Trash2 className="w-4 h-4" />
                            </button>
                          )}
                        </div>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}

        {/* Pagination Footer */}
        {pageData && (
          <div className="flex flex-col sm:flex-row items-center justify-between px-6 py-3.5 border-t border-slate-100 bg-slate-50/50 text-xs text-slate-500 gap-3">
            <div>
              បង្ហាញពី <span className="font-semibold text-slate-700">{page * pageSize + 1}</span> ដល់{' '}
              <span className="font-semibold text-slate-700">
                {Math.min((page + 1) * pageSize, pageData.totalElements)}
              </span>{' '}
              នៃចំនួនសរុប{' '}
              <span className="font-bold text-indigo-600">{pageData.totalElements}</span> នាក់
            </div>

            <div className="flex items-center space-x-2">
              <button
                onClick={() => setPage((p) => Math.max(0, p - 1))}
                disabled={pageData.first}
                className="inline-flex items-center px-2.5 py-1.5 rounded-lg border border-slate-200 bg-white hover:bg-slate-50 disabled:opacity-30 disabled:cursor-not-allowed transition-colors font-medium shadow-2xs"
              >
                <ChevronLeft className="w-3.5 h-3.5 mr-1" />
                មុន
              </button>

              <span className="px-3 py-1 font-semibold text-slate-700 bg-slate-100 rounded-lg">
                ទំព័រ {pageData.pageNumber + 1} / {pageData.totalPages || 1}
              </span>

              <button
                onClick={() => setPage((p) => p + 1)}
                disabled={pageData.last}
                className="inline-flex items-center px-2.5 py-1.5 rounded-lg border border-slate-200 bg-white hover:bg-slate-50 disabled:opacity-30 disabled:cursor-not-allowed transition-colors font-medium shadow-2xs"
              >
                បន្ទាប់
                <ChevronRight className="w-3.5 h-3.5 ml-1" />
              </button>
            </div>
          </div>
        )}
      </div>

      {/* Modals */}
      <UserCreateModal
        isOpen={createModalOpen}
        onClose={() => setCreateModalOpen(false)}
        onSuccess={() => {
          setCreateModalOpen(false);
          queryClient.invalidateQueries({ queryKey: ['users'] });
          queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
          showAlert('success', 'បានបង្កើតអ្នកប្រើប្រាស់ថ្មីដោយជោគជ័យ!');
        }}
        roles={roles}
      />

      <UserEditModal
        isOpen={editModalOpen}
        onClose={() => {
          setEditModalOpen(false);
          setSelectedUser(null);
        }}
        onSuccess={() => {
          setEditModalOpen(false);
          setSelectedUser(null);
          queryClient.invalidateQueries({ queryKey: ['users'] });
          showAlert('success', 'បានកែប្រែព័ត៌មានអ្នកប្រើប្រាស់ដោយជោគជ័យ!');
        }}
        user={selectedUser}
        roles={roles}
      />

      <UserResetPasswordModal
        isOpen={resetModalOpen}
        onClose={() => {
          setResetModalOpen(false);
          setSelectedUser(null);
        }}
        onSuccess={() => {
          setResetModalOpen(false);
          setSelectedUser(null);
          showAlert('success', 'បានប្តូរពាក្យសម្ងាត់ដោយជោគជ័យ!');
        }}
        user={selectedUser}
      />

      <UserLoginHistoryModal
        isOpen={historyModalOpen}
        onClose={() => {
          setHistoryModalOpen(false);
          setSelectedUser(null);
        }}
        user={selectedUser}
      />
    </div>
  );
};
