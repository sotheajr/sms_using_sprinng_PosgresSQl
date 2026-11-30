import React, { useState, useEffect, useMemo } from 'react';
import { auditLogApi, AuditLogFilters } from '../../api/auditLog';
import { AuditLogEntry } from '../../types';
import {
  ScrollText,
  Search,
  RefreshCw,
  Download,
  Filter,
  Eye,
  X,
  Clock,
  User,
  Database,
  ShieldAlert,
  CheckCircle2,
  AlertTriangle,
  ChevronLeft,
  ChevronRight,
  Layers,
  ArrowRight,
  Info,
} from 'lucide-react';

export const AuditLogsPage: React.FC = () => {
  // State: Data & Pagination
  const [logs, setLogs] = useState<AuditLogEntry[]>([]);
  const [loading, setLoading] = useState<boolean>(false);
  const [totalElements, setTotalElements] = useState<number>(0);
  const [totalPages, setTotalPages] = useState<number>(1);
  const [page, setPage] = useState<number>(0);
  const [pageSize, setPageSize] = useState<number>(20);

  // State: Filters
  const [search, setSearch] = useState<string>('');
  const [actionFilter, setActionFilter] = useState<string>('ALL');
  const [tableFilter, setTableFilter] = useState<string>('ALL');
  const [startDate, setStartDate] = useState<string>('');
  const [endDate, setEndDate] = useState<string>('');

  // State: Detail Drawer
  const [selectedLog, setSelectedLog] = useState<AuditLogEntry | null>(null);
  const [drawerLoading, setDrawerLoading] = useState<boolean>(false);

  // State: Export Loading
  const [exporting, setExporting] = useState<boolean>(false);

  // Fetch Audit Logs
  const fetchLogs = async (targetPage = page) => {
    setLoading(true);
    try {
      const params: AuditLogFilters = {
        page: targetPage,
        size: pageSize,
        sortField: 'createdAt',
        sortDir: 'desc',
      };

      if (search.trim()) params.search = search.trim();
      if (actionFilter && actionFilter !== 'ALL') params.action = actionFilter;
      if (tableFilter && tableFilter !== 'ALL') params.table = tableFilter;
      if (startDate) params.startDate = startDate;
      if (endDate) params.endDate = endDate;

      const res = await auditLogApi.getAuditLogs(params);
      setLogs(res.content);
      setTotalElements(res.totalElements);
      setTotalPages(res.totalPages);
      setPage(res.pageNumber);
    } catch (err) {
      console.error('Failed to load audit logs:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchLogs(0);
  }, [actionFilter, tableFilter, pageSize]);

  // Handle Search submit
  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    fetchLogs(0);
  };

  // Reset Filters
  const handleResetFilters = () => {
    setSearch('');
    setActionFilter('ALL');
    setTableFilter('ALL');
    setStartDate('');
    setEndDate('');
    setPage(0);
    setTimeout(() => {
      fetchLogs(0);
    }, 50);
  };

  // Open Detail Drawer
  const handleOpenDetail = async (logItem: AuditLogEntry) => {
    setSelectedLog(logItem);
    setDrawerLoading(true);
    try {
      const detail = await auditLogApi.getAuditLogById(logItem.id);
      setSelectedLog(detail);
    } catch (err) {
      console.error('Failed to load audit detail:', err);
    } finally {
      setDrawerLoading(false);
    }
  };

  // Export Excel
  const handleExportExcel = async () => {
    setExporting(true);
    try {
      const params: AuditLogFilters = {};
      if (search.trim()) params.search = search.trim();
      if (actionFilter && actionFilter !== 'ALL') params.action = actionFilter;
      if (tableFilter && tableFilter !== 'ALL') params.table = tableFilter;
      if (startDate) params.startDate = startDate;
      if (endDate) params.endDate = endDate;

      const blob = await auditLogApi.exportToExcel(params);
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `audit_logs_${new Date().toISOString().split('T')[0]}.xlsx`;
      document.body.appendChild(a);
      a.click();
      window.URL.revokeObjectURL(url);
      document.body.removeChild(a);
    } catch (err) {
      console.error('Export failed:', err);
      alert('បរាជ័យក្នុងការទាញយក Excel');
    } finally {
      setExporting(false);
    }
  };

  // Action Badge Config
  const getActionBadge = (action: string) => {
    switch (action?.toUpperCase()) {
      case 'CREATE':
        return (
          <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-semibold bg-emerald-100 text-emerald-800 border border-emerald-300">
            <CheckCircle2 className="w-3 h-3 text-emerald-600" />
            CREATE
          </span>
        );
      case 'UPDATE':
        return (
          <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-semibold bg-blue-100 text-blue-800 border border-blue-300">
            <RefreshCw className="w-3 h-3 text-blue-600" />
            UPDATE
          </span>
        );
      case 'DELETE':
        return (
          <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-semibold bg-rose-100 text-rose-800 border border-rose-300">
            <AlertTriangle className="w-3 h-3 text-rose-600" />
            DELETE
          </span>
        );
      case 'LOGIN':
        return (
          <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-semibold bg-indigo-100 text-indigo-800 border border-indigo-300">
            <User className="w-3 h-3 text-indigo-600" />
            LOGIN
          </span>
        );
      case 'LOGIN_FAILED':
        return (
          <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-semibold bg-amber-100 text-amber-900 border border-amber-400 animate-pulse">
            <ShieldAlert className="w-3 h-3 text-rose-600" />
            LOGIN_FAILED
          </span>
        );
      case 'LOGOUT':
        return (
          <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-semibold bg-slate-100 text-slate-700 border border-slate-300">
            LOGOUT
          </span>
        );
      case 'APPROVE':
        return (
          <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-semibold bg-purple-100 text-purple-800 border border-purple-300">
            APPROVE
          </span>
        );
      case 'PRINT':
        return (
          <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-semibold bg-teal-100 text-teal-800 border border-teal-300">
            PRINT
          </span>
        );
      default:
        return (
          <span className="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-semibold bg-gray-100 text-gray-800 border border-gray-300">
            {action || 'UNKNOWN'}
          </span>
        );
    }
  };

  // Format JSON safely
  const formatJson = (raw: string | undefined | null) => {
    if (!raw) return null;
    try {
      const parsed = JSON.parse(raw);
      return JSON.stringify(parsed, null, 2);
    } catch {
      return raw;
    }
  };

  // Compare properties between old and new JSON
  const diffComparison = useMemo(() => {
    if (!selectedLog) return null;
    let oldObj: Record<string, any> | null = null;
    let newObj: Record<string, any> | null = null;

    try {
      if (selectedLog.oldValue) oldObj = JSON.parse(selectedLog.oldValue);
    } catch {}

    try {
      if (selectedLog.newValue) newObj = JSON.parse(selectedLog.newValue);
    } catch {}

    if (!oldObj && !newObj) return null;

    const allKeys = Array.from(
      new Set([...Object.keys(oldObj || {}), ...Object.keys(newObj || {})])
    );

    return allKeys.map((key) => {
      const oldVal = oldObj ? oldObj[key] : undefined;
      const newVal = newObj ? newObj[key] : undefined;
      const isChanged = JSON.stringify(oldVal) !== JSON.stringify(newVal);

      return {
        key,
        oldVal: oldVal !== undefined ? JSON.stringify(oldVal) : '-',
        newVal: newVal !== undefined ? JSON.stringify(newVal) : '-',
        isChanged,
      };
    });
  }, [selectedLog]);

  return (
    <div className="p-6 max-w-7xl mx-auto space-y-6">
      {/* 1. Header & Title */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 bg-white p-5 rounded-xl border border-slate-200 shadow-sm">
        <div>
          <div className="flex items-center gap-2 text-xs font-medium text-slate-500 mb-1">
            <span>គណនី & ប្រព័ន្ធ</span>
            <span>/</span>
            <span className="text-primary-600 font-semibold">កំណត់ត្រាសវនកម្ម</span>
          </div>
          <h1 className="text-2xl font-bold text-slate-800 flex items-center gap-2.5">
            <ScrollText className="w-7 h-7 text-primary-600" />
            កំណត់ត្រាសវនកម្ម (Audit Logs)
          </h1>
          <p className="text-sm text-slate-500 mt-1">
            តាមដាន និងត្រួតពិនិត្យរាល់សកម្មភាពបង្កើត កែប្រែ លុប និងការចូលប្រើប្រាស់សុវត្ថិភាពក្នុងប្រព័ន្ធ
          </p>
        </div>

        {/* Action Buttons */}
        <div className="flex items-center gap-3">
          <button
            onClick={() => fetchLogs(0)}
            disabled={loading}
            className="inline-flex items-center gap-2 px-3.5 py-2 text-sm font-medium text-slate-700 bg-slate-50 hover:bg-slate-100 border border-slate-300 rounded-lg transition-colors shadow-sm disabled:opacity-50"
          >
            <RefreshCw className={`w-4 h-4 ${loading ? 'animate-spin' : ''}`} />
            ផ្ទុកឡើងវិញ
          </button>

          <button
            onClick={handleExportExcel}
            disabled={exporting || loading}
            className="inline-flex items-center gap-2 px-4 py-2 text-sm font-medium text-white bg-emerald-600 hover:bg-emerald-700 rounded-lg transition-colors shadow-sm disabled:opacity-50"
          >
            <Download className={`w-4 h-4 ${exporting ? 'animate-bounce' : ''}`} />
            {exporting ? 'កំពុង Export...' : 'ទាញយក Excel'}
          </button>
        </div>
      </div>

      {/* 2. Top Summary Quick Stats */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <div className="bg-white p-4 rounded-xl border border-slate-200 shadow-sm flex items-center gap-3">
          <div className="p-3 bg-blue-50 text-blue-600 rounded-lg">
            <ScrollText className="w-6 h-6" />
          </div>
          <div>
            <p className="text-xs text-slate-500">កំណត់ត្រាសរុប</p>
            <p className="text-xl font-bold text-slate-800">{totalElements.toLocaleString()}</p>
          </div>
        </div>

        <div className="bg-white p-4 rounded-xl border border-slate-200 shadow-sm flex items-center gap-3">
          <div className="p-3 bg-emerald-50 text-emerald-600 rounded-lg">
            <CheckCircle2 className="w-6 h-6" />
          </div>
          <div>
            <p className="text-xs text-slate-500">បង្កើត & កែប្រែ</p>
            <p className="text-xl font-bold text-emerald-700">
              {logs.filter((l) => ['CREATE', 'UPDATE'].includes(l.action?.toUpperCase())).length} ក្នុងទំព័រនេះ
            </p>
          </div>
        </div>

        <div className="bg-white p-4 rounded-xl border border-slate-200 shadow-sm flex items-center gap-3">
          <div className="p-3 bg-indigo-50 text-indigo-600 rounded-lg">
            <User className="w-6 h-6" />
          </div>
          <div>
            <p className="text-xs text-slate-500">ចូលប្រព័ន្ធ (Login)</p>
            <p className="text-xl font-bold text-indigo-700">
              {logs.filter((l) => l.action?.toUpperCase() === 'LOGIN').length} ក្នុងទំព័រនេះ
            </p>
          </div>
        </div>

        <div className="bg-white p-4 rounded-xl border border-slate-200 shadow-sm flex items-center gap-3">
          <div className="p-3 bg-rose-50 text-rose-600 rounded-lg">
            <ShieldAlert className="w-6 h-6" />
          </div>
          <div>
            <p className="text-xs text-slate-500">ចូលខុស (Login Failed)</p>
            <p className="text-xl font-bold text-rose-700">
              {logs.filter((l) => l.action?.toUpperCase() === 'LOGIN_FAILED').length} ក្នុងទំព័រនេះ
            </p>
          </div>
        </div>
      </div>

      {/* 3. Filters & Search Section */}
      <div className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm space-y-4">
        <form onSubmit={handleSearchSubmit} className="grid grid-cols-1 md:grid-cols-12 gap-3 items-end">
          {/* Keyword Search */}
          <div className="md:col-span-3">
            <label className="block text-xs font-semibold text-slate-600 mb-1">ស្វែងរកទូទៅ</label>
            <div className="relative">
              <Search className="w-4 h-4 text-slate-400 absolute left-3 top-3" />
              <input
                type="text"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                placeholder="ឈ្មោះអ្នកប្រើ, តារាង, លេខសម្គាល់..."
                className="w-full pl-9 pr-3 py-2 text-sm border border-slate-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:outline-none"
              />
            </div>
          </div>

          {/* Action Filter */}
          <div className="md:col-span-2">
            <label className="block text-xs font-semibold text-slate-600 mb-1">សកម្មភាព (Action)</label>
            <select
              value={actionFilter}
              onChange={(e) => setActionFilter(e.target.value)}
              className="w-full py-2 px-3 text-sm border border-slate-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:outline-none bg-white"
            >
              <option value="ALL">-- ទាំងអស់ --</option>
              <option value="CREATE">CREATE (បង្កើត)</option>
              <option value="UPDATE">UPDATE (កែប្រែ)</option>
              <option value="DELETE">DELETE (លុប)</option>
              <option value="LOGIN">LOGIN (ចូលប្រព័ន្ធ)</option>
              <option value="LOGIN_FAILED">LOGIN_FAILED (ចូលខុស)</option>
              <option value="LOGOUT">LOGOUT (ចាកចេញ)</option>
              <option value="APPROVE">APPROVE (អនុម័ត)</option>
              <option value="PRINT">PRINT (បោះពុម្ព)</option>
            </select>
          </div>

          {/* Entity Table Filter */}
          <div className="md:col-span-2">
            <label className="block text-xs font-semibold text-slate-600 mb-1">តារាង/អង្គភាព (Table)</label>
            <select
              value={tableFilter}
              onChange={(e) => setTableFilter(e.target.value)}
              className="w-full py-2 px-3 text-sm border border-slate-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:outline-none bg-white"
            >
              <option value="ALL">-- ទាំងអស់ --</option>
              <option value="SYS_USER">SYS_USER (គណនី)</option>
              <option value="STUDENT">STUDENT (សិស្ស)</option>
              <option value="STAFF">STAFF (បុគ្គលិក)</option>
              <option value="INVOICE">INVOICE (វិក្កយបត្រ)</option>
              <option value="PAYMENT">PAYMENT (ការបង់ប្រាក់)</option>
              <option value="PROMOTION_BATCH">PROMOTION_BATCH (ឡើងថ្នាក់)</option>
            </select>
          </div>

          {/* Start Date */}
          <div className="md:col-span-2">
            <label className="block text-xs font-semibold text-slate-600 mb-1">ចាប់ពីថ្ងៃ</label>
            <input
              type="date"
              value={startDate}
              onChange={(e) => setStartDate(e.target.value)}
              className="w-full py-2 px-3 text-sm border border-slate-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:outline-none"
            />
          </div>

          {/* End Date */}
          <div className="md:col-span-2">
            <label className="block text-xs font-semibold text-slate-600 mb-1">ដល់ថ្ងៃ</label>
            <input
              type="date"
              value={endDate}
              onChange={(e) => setEndDate(e.target.value)}
              className="w-full py-2 px-3 text-sm border border-slate-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:outline-none"
            />
          </div>

          {/* Filter Buttons */}
          <div className="md:col-span-1 flex items-center gap-1">
            <button
              type="submit"
              className="p-2.5 bg-primary-600 text-white hover:bg-primary-700 rounded-lg transition-colors shadow-sm"
              title="ស្វែងរក"
            >
              <Search className="w-4 h-4" />
            </button>
            <button
              type="button"
              onClick={handleResetFilters}
              className="p-2.5 bg-slate-100 text-slate-600 hover:bg-slate-200 rounded-lg transition-colors border border-slate-200"
              title="កំណត់ឡើងវិញ"
            >
              <RefreshCw className="w-4 h-4" />
            </button>
          </div>
        </form>
      </div>

      {/* 4. Audit Log Table */}
      <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="p-4 border-b border-slate-200 flex justify-between items-center bg-slate-50/50">
          <div className="text-sm font-semibold text-slate-700 flex items-center gap-2">
            <span>បញ្ជីកំណត់ត្រាសវនកម្ម</span>
            <span className="text-xs px-2 py-0.5 rounded-full bg-slate-200 text-slate-700 font-mono">
              {totalElements} ជួរ
            </span>
          </div>

          <div className="flex items-center gap-2">
            <label className="text-xs text-slate-500">ចំនួនជួរក្នុងមួយទំព័រ៖</label>
            <select
              value={pageSize}
              onChange={(e) => setPageSize(Number(e.target.value))}
              className="text-xs border border-slate-300 rounded px-2 py-1 bg-white focus:outline-none"
            >
              <option value={10}>10</option>
              <option value={20}>20</option>
              <option value={50}>50</option>
              <option value={100}>100</option>
            </select>
          </div>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left border-collapse">
            <thead>
              <tr className="bg-slate-50 text-slate-600 text-xs font-semibold border-b border-slate-200">
                <th className="py-3 px-4">កាលបរិច្ឆេទ & ម៉ោង</th>
                <th className="py-3 px-4">អ្នកប្រើប្រាស់</th>
                <th className="py-3 px-4">សកម្មភាព (Action)</th>
                <th className="py-3 px-4">តារាង/អង្គភាព</th>
                <th className="py-3 px-4">លេខសម្គាល់</th>
                <th className="py-3 px-4">ព័ត៌មានលម្អិត</th>
                <th className="py-3 px-4">IP Address</th>
                <th className="py-3 px-4 text-center">សកម្មភាព</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 text-sm text-slate-700">
              {loading ? (
                <tr>
                  <td colSpan={8} className="py-12 text-center text-slate-400">
                    <RefreshCw className="w-6 h-6 animate-spin mx-auto mb-2 text-primary-500" />
                    កំពុងទាញយកទិន្នន័យ...
                  </td>
                </tr>
              ) : logs.length === 0 ? (
                <tr>
                  <td colSpan={8} className="py-12 text-center text-slate-400">
                    <ScrollText className="w-10 h-10 mx-auto mb-2 text-slate-300" />
                    មិនមានកំណត់ត្រាសវនកម្មត្រូវនឹងលក្ខខណ្ឌស្វែងរកឡើយ
                  </td>
                </tr>
              ) : (
                logs.map((log) => (
                  <tr
                    key={log.id}
                    className="hover:bg-slate-50/70 transition-colors cursor-pointer"
                    onClick={() => handleOpenDetail(log)}
                  >
                    <td className="py-3 px-4 whitespace-nowrap text-xs text-slate-600 font-mono">
                      <div className="flex items-center gap-1.5">
                        <Clock className="w-3.5 h-3.5 text-slate-400" />
                        {new Date(log.createdAt).toLocaleString('km-KH', {
                          year: 'numeric',
                          month: '2-digit',
                          day: '2-digit',
                          hour: '2-digit',
                          minute: '2-digit',
                          second: '2-digit',
                        })}
                      </div>
                    </td>
                    <td className="py-3 px-4 whitespace-nowrap">
                      <div className="flex items-center gap-2">
                        <div className="w-6 h-6 rounded-full bg-slate-200 text-slate-700 flex items-center justify-center font-bold text-xs uppercase">
                          {log.username ? log.username.charAt(0) : '?'}
                        </div>
                        <span className="font-medium text-slate-800">{log.username || 'SYSTEM'}</span>
                      </div>
                    </td>
                    <td className="py-3 px-4 whitespace-nowrap">
                      {getActionBadge(log.action)}
                    </td>
                    <td className="py-3 px-4 whitespace-nowrap font-mono text-xs text-slate-700">
                      {log.entityTable ? (
                        <span className="px-2 py-0.5 rounded bg-slate-100 text-slate-700 border border-slate-200">
                          {log.entityTable}
                        </span>
                      ) : (
                        '-'
                      )}
                    </td>
                    <td className="py-3 px-4 whitespace-nowrap font-mono text-xs text-slate-600">
                      {log.entityId ? `#${log.entityId}` : '-'}
                    </td>
                    <td className="py-3 px-4 max-w-xs truncate text-xs text-slate-600" title={log.actionDetailKh}>
                      {log.actionDetailKh || '-'}
                    </td>
                    <td className="py-3 px-4 whitespace-nowrap font-mono text-xs text-slate-500">
                      {log.ipAddress || '-'}
                    </td>
                    <td className="py-3 px-4 whitespace-nowrap text-center" onClick={(e) => e.stopPropagation()}>
                      <button
                        onClick={() => handleOpenDetail(log)}
                        className="inline-flex items-center gap-1 px-2.5 py-1 text-xs font-medium text-primary-700 bg-primary-50 hover:bg-primary-100 rounded border border-primary-200 transition-colors"
                      >
                        <Eye className="w-3.5 h-3.5" />
                        មើលលម្អិត
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        {/* Pagination Footer */}
        {totalPages > 1 && (
          <div className="p-4 border-t border-slate-200 flex flex-col sm:flex-row items-center justify-between gap-3 bg-slate-50/50">
            <span className="text-xs text-slate-500">
              ទំព័រ <strong className="text-slate-800">{page + 1}</strong> នៃ{' '}
              <strong className="text-slate-800">{totalPages}</strong> (សរុប {totalElements} ជួរ)
            </span>

            <div className="flex items-center gap-1.5">
              <button
                disabled={page === 0 || loading}
                onClick={() => fetchLogs(page - 1)}
                className="p-1.5 rounded border border-slate-300 text-slate-600 hover:bg-white disabled:opacity-40 transition-colors"
                title="ទំព័រមុន"
              >
                <ChevronLeft className="w-4 h-4" />
              </button>

              <span className="px-3 py-1 text-xs font-semibold bg-white border border-slate-300 rounded text-slate-800">
                {page + 1}
              </span>

              <button
                disabled={page + 1 >= totalPages || loading}
                onClick={() => fetchLogs(page + 1)}
                className="p-1.5 rounded border border-slate-300 text-slate-600 hover:bg-white disabled:opacity-40 transition-colors"
                title="ទំព័របន្ទាប់"
              >
                <ChevronRight className="w-4 h-4" />
              </button>
            </div>
          </div>
        )}
      </div>

      {/* 5. Detail Drawer: Old vs New Values Side by Side */}
      {selectedLog && (
        <div className="fixed inset-0 z-50 overflow-hidden flex justify-end bg-slate-900/40 backdrop-blur-sm transition-opacity animate-in fade-in">
          <div className="w-full max-w-4xl bg-white shadow-2xl h-full flex flex-col z-10 animate-in slide-in-from-right duration-300">
            {/* Drawer Header */}
            <div className="p-5 border-b border-slate-200 flex items-center justify-between bg-slate-50">
              <div>
                <div className="flex items-center gap-2">
                  <span className="text-base font-bold text-slate-800">
                    ព័ត៌មានលម្អិតសវនកម្ម #{selectedLog.id}
                  </span>
                  {getActionBadge(selectedLog.action)}
                </div>
                <p className="text-xs text-slate-500 mt-0.5">
                  កត់ត្រានៅ៖ {new Date(selectedLog.createdAt).toLocaleString('km-KH')}
                </p>
              </div>

              <button
                onClick={() => setSelectedLog(null)}
                className="p-2 rounded-lg text-slate-400 hover:text-slate-600 hover:bg-slate-200 transition-colors"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            {/* Drawer Body */}
            <div className="flex-1 overflow-y-auto p-6 space-y-6">
              {/* Metadata Cards */}
              <div className="grid grid-cols-2 md:grid-cols-4 gap-3 bg-slate-50 p-4 rounded-xl border border-slate-200">
                <div>
                  <label className="text-xs text-slate-400 font-medium">អ្នកប្រើប្រាស់</label>
                  <p className="text-sm font-bold text-slate-800">{selectedLog.username || 'SYSTEM'}</p>
                </div>
                <div>
                  <label className="text-xs text-slate-400 font-medium">តារាង/អង្គភាព</label>
                  <p className="text-sm font-mono font-bold text-slate-800">{selectedLog.entityTable || '-'}</p>
                </div>
                <div>
                  <label className="text-xs text-slate-400 font-medium">លេខសម្គាល់កត់ត្រា</label>
                  <p className="text-sm font-mono font-bold text-slate-800">
                    {selectedLog.entityId ? `#${selectedLog.entityId}` : '-'}
                  </p>
                </div>
                <div>
                  <label className="text-xs text-slate-400 font-medium">អាសយដ្ឋាន IP</label>
                  <p className="text-sm font-mono font-semibold text-slate-800">{selectedLog.ipAddress || '-'}</p>
                </div>
              </div>

              {/* Action Description */}
              {selectedLog.actionDetailKh && (
                <div className="bg-blue-50 border border-blue-200 p-3.5 rounded-lg flex items-start gap-2.5">
                  <Info className="w-4 h-4 text-blue-600 mt-0.5 flex-shrink-0" />
                  <div>
                    <span className="text-xs font-semibold text-blue-900 block">ការពិពណ៌នាសកម្មភាព</span>
                    <p className="text-sm text-blue-800 mt-0.5">{selectedLog.actionDetailKh}</p>
                  </div>
                </div>
              )}

              {/* User Agent */}
              {selectedLog.userAgent && (
                <div>
                  <label className="text-xs font-semibold text-slate-500 mb-1 block">កម្មវិធីរុករក (User Agent)</label>
                  <p className="text-xs font-mono bg-slate-100 p-2.5 rounded-lg text-slate-700 break-all border border-slate-200">
                    {selectedLog.userAgent}
                  </p>
                </div>
              )}

              {/* Field by Field Difference Table */}
              {diffComparison && diffComparison.length > 0 && (
                <div>
                  <h4 className="text-sm font-bold text-slate-800 mb-2 flex items-center gap-2">
                    <Layers className="w-4 h-4 text-primary-600" />
                    ការប្រៀបធៀបលក្ខណៈសម្បត្តិ (Property Diff)
                  </h4>
                  <div className="border border-slate-200 rounded-lg overflow-hidden">
                    <table className="w-full text-xs">
                      <thead className="bg-slate-100 text-slate-700">
                        <tr>
                          <th className="py-2 px-3 text-left">ឈ្មោះ Field</th>
                          <th className="py-2 px-3 text-left">តម្លៃចាស់ (Old Value)</th>
                          <th className="py-2 px-3 text-left">តម្លៃថ្មី (New Value)</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-slate-200 font-mono">
                        {diffComparison.map((item) => (
                          <tr
                            key={item.key}
                            className={item.isChanged ? 'bg-amber-50/60 font-semibold text-amber-900' : 'text-slate-600'}
                          >
                            <td className="py-2 px-3">{item.key}</td>
                            <td className="py-2 px-3 text-slate-500 max-w-xs truncate">{item.oldVal}</td>
                            <td className="py-2 px-3 text-slate-800 max-w-xs truncate">
                              <span className={item.isChanged ? 'text-blue-700 underline' : ''}>{item.newVal}</span>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              )}

              {/* Side-by-Side Old vs New Raw JSON Values */}
              <div>
                <h4 className="text-sm font-bold text-slate-800 mb-3 flex items-center gap-2">
                  <ArrowRight className="w-4 h-4 text-primary-600" />
                  តម្លៃទិន្នន័យដើម (Old vs New Raw JSON)
                </h4>

                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  {/* Left Column: Old Value */}
                  <div className="flex flex-col">
                    <div className="flex items-center justify-between bg-slate-100 px-3 py-1.5 rounded-t-lg border-t border-x border-slate-300">
                      <span className="text-xs font-bold text-slate-700">តម្លៃចាស់ (Old Value)</span>
                      <span className="text-[10px] text-slate-500">មុនពេលកែប្រែ</span>
                    </div>
                    <div className="flex-1 bg-slate-900 text-slate-200 p-3.5 rounded-b-lg font-mono text-xs overflow-x-auto max-h-96 border-b border-x border-slate-900">
                      {selectedLog.oldValue ? (
                        <pre className="whitespace-pre-wrap">{formatJson(selectedLog.oldValue)}</pre>
                      ) : (
                        <span className="text-slate-500 italic">គ្មានតម្លៃចាស់ (បង្កើតថ្មី ឬចូលប្រព័ន្ធ)</span>
                      )}
                    </div>
                  </div>

                  {/* Right Column: New Value */}
                  <div className="flex flex-col">
                    <div className="flex items-center justify-between bg-blue-100 px-3 py-1.5 rounded-t-lg border-t border-x border-blue-300">
                      <span className="text-xs font-bold text-blue-900">តម្លៃថ្មី (New Value)</span>
                      <span className="text-[10px] text-blue-700">ក្រោយពេលកែប្រែ</span>
                    </div>
                    <div className="flex-1 bg-slate-900 text-emerald-300 p-3.5 rounded-b-lg font-mono text-xs overflow-x-auto max-h-96 border-b border-x border-slate-900">
                      {selectedLog.newValue ? (
                        <pre className="whitespace-pre-wrap">{formatJson(selectedLog.newValue)}</pre>
                      ) : (
                        <span className="text-slate-500 italic">បានលុបទិន្នន័យ (គ្មានតម្លៃថ្មី)</span>
                      )}
                    </div>
                  </div>
                </div>
              </div>
            </div>

            {/* Drawer Footer */}
            <div className="p-4 border-t border-slate-200 bg-slate-50 flex justify-end">
              <button
                onClick={() => setSelectedLog(null)}
                className="px-4 py-2 text-sm font-medium text-slate-700 bg-white hover:bg-slate-100 border border-slate-300 rounded-lg shadow-sm"
              >
                បិទផ្ទាំង
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
