import React, { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { X, History, ShieldCheck, ShieldAlert, AlertTriangle, Globe, Calendar, ChevronLeft, ChevronRight } from 'lucide-react';
import { UserDto, UserLoginHistoryDto } from '../../types';
import { usersApi } from '../../api/users';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';

interface Props {
  isOpen: boolean;
  onClose: () => void;
  user: UserDto | null;
}

export const UserLoginHistoryModal: React.FC<Props> = ({ isOpen, onClose, user }) => {
  const [page, setPage] = useState(0);

  const { data, isLoading } = useQuery({
    queryKey: ['loginHistory', user?.id, page],
    queryFn: () => (user ? usersApi.getLoginHistory(user.id, page, 8) : Promise.reject('No user')),
    enabled: isOpen && !!user,
  });

  if (!isOpen || !user) return null;

  const historyPage = data?.data;
  const records = historyPage?.content || [];

  const getStatusBadge = (status: string) => {
    switch (status) {
      case 'SUCCESS':
        return (
          <span className="inline-flex items-center px-2 py-0.5 rounded-full text-[10px] font-bold bg-emerald-50 text-emerald-700 border border-emerald-200">
            <ShieldCheck className="w-3 h-3 mr-1 text-emerald-600" /> ជោគជ័យ
          </span>
        );
      case 'FAILED':
        return (
          <span className="inline-flex items-center px-2 py-0.5 rounded-full text-[10px] font-bold bg-rose-50 text-rose-700 border border-rose-200">
            <ShieldAlert className="w-3 h-3 mr-1 text-rose-600" /> បរាជ័យ
          </span>
        );
      case 'LOCKED':
        return (
          <span className="inline-flex items-center px-2 py-0.5 rounded-full text-[10px] font-bold bg-amber-50 text-amber-700 border border-amber-200">
            <AlertTriangle className="w-3 h-3 mr-1 text-amber-600" /> ចាក់សោរ
          </span>
        );
      default:
        return <span>{status}</span>;
    }
  };

  const formatDate = (dateStr: string) => {
    try {
      const d = new Date(dateStr);
      return d.toLocaleString('km-KH', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit',
      });
    } catch {
      return dateStr;
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-950/60 backdrop-blur-xs">
      <div className="relative w-full max-w-2xl bg-white rounded-2xl shadow-2xl border border-slate-200 overflow-hidden animate-scaleIn flex flex-col max-h-[85vh]">
        {/* Header */}
        <div className="flex items-center justify-between px-6 py-4 border-b border-slate-100 bg-slate-50/50">
          <div className="flex items-center space-x-2.5">
            <div className="w-8 h-8 rounded-lg bg-indigo-50 text-indigo-600 flex items-center justify-center">
              <History className="w-4 h-4" />
            </div>
            <div>
              <h2 className="text-base font-bold text-slate-800">ប្រវត្តិការចូលប្រព័ន្ធ (Login History)</h2>
              <p className="text-xs text-slate-500">
                គណនី: <span className="font-mono text-indigo-600 font-semibold">{user.username}</span> ({user.fullNameKh})
              </p>
            </div>
          </div>
          <button
            onClick={onClose}
            className="p-1.5 rounded-lg text-slate-400 hover:text-slate-600 hover:bg-slate-100 transition-colors"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Body */}
        <div className="p-6 overflow-y-auto flex-1 custom-scrollbar">
          {isLoading ? (
            <LoadingSpinner message="កំពុងទាញយកប្រវត្តិចូល..." />
          ) : records.length === 0 ? (
            <div className="text-center py-12 text-slate-400 text-xs">
              ពុំទាន់មានប្រវត្តិការចូលប្រព័ន្ធសម្រាប់គណនីនេះនៅឡើយទេ។
            </div>
          ) : (
            <div className="space-y-2.5">
              {records.map((item: UserLoginHistoryDto) => (
                <div
                  key={item.id}
                  className="p-3 rounded-xl border border-slate-100 hover:border-slate-200 bg-slate-50/50 transition-colors flex flex-col sm:flex-row sm:items-center justify-between gap-2"
                >
                  <div className="flex items-center space-x-3">
                    {getStatusBadge(item.loginStatus)}
                    <div className="flex flex-col">
                      <div className="flex items-center space-x-2 text-xs font-semibold text-slate-700">
                        <Globe className="w-3.5 h-3.5 text-slate-400" />
                        <span>IP: {item.ipAddress || 'UNKNOWN'}</span>
                      </div>
                      {item.failureReason && (
                        <span className="text-[11px] text-rose-500 mt-0.5">
                          មូលហេតុ: {item.failureReason}
                        </span>
                      )}
                    </div>
                  </div>

                  <div className="flex items-center space-x-1.5 text-xs text-slate-500">
                    <Calendar className="w-3.5 h-3.5 text-slate-400" />
                    <span>{formatDate(item.loginTime)}</span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Footer with Pagination */}
        <div className="flex items-center justify-between px-6 py-3 border-t border-slate-100 bg-slate-50/50 text-xs text-slate-500">
          <div>
            ទំព័រ {historyPage ? historyPage.pageNumber + 1 : 1} នៃ {historyPage ? historyPage.totalPages || 1 : 1}
          </div>
          <div className="flex items-center space-x-2">
            <button
              onClick={() => setPage((p) => Math.max(0, p - 1))}
              disabled={!historyPage || historyPage.first}
              className="p-1 rounded-md border border-slate-200 disabled:opacity-30 hover:bg-slate-100 transition-colors"
            >
              <ChevronLeft className="w-4 h-4" />
            </button>
            <button
              onClick={() => setPage((p) => p + 1)}
              disabled={!historyPage || historyPage.last}
              className="p-1 rounded-md border border-slate-200 disabled:opacity-30 hover:bg-slate-100 transition-colors"
            >
              <ChevronRight className="w-4 h-4" />
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};
