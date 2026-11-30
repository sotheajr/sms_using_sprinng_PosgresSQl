import React, { useState, useEffect, useMemo } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  staffAttendanceApi,
  StaffDailyBoardItem,
  StaffAttendanceStatus,
  StaffLeaveDto,
  StaffAttendanceMonthlySummaryDto,
} from '../../api/staffAttendance';
import { branchesApi } from '../../api/branches';
import { staffApi } from '../../api/staff';
import { useAuth } from '../../context/AuthContext';
import { StaffLeaveModal } from './StaffLeaveModal';
import {
  Calendar,
  CalendarCheck,
  CheckCircle2,
  XCircle,
  AlertCircle,
  Clock,
  Save,
  Download,
  Printer,
  FileSpreadsheet,
  AlertTriangle,
  Plus,
  RefreshCw,
  Building,
  Check,
  X,
  UserCheck,
  CalendarDays,
  FileText,
  Sparkles,
} from 'lucide-react';

export const StaffAttendancePage: React.FC = () => {
  const queryClient = useQueryClient();
  const { user, hasAnyRole } = useAuth();

  const [activeTab, setActiveTab] = useState<'daily' | 'leaves' | 'monthly'>('daily');

  // Branch Selection
  const { data: branchData } = useQuery({
    queryKey: ['branches-all'],
    queryFn: () => branchesApi.searchBranches({ size: 100 }),
  });
  const branches = branchData?.content || [];
  const [selectedBranchId, setSelectedBranchId] = useState<number>(1);

  // Set default branch
  useEffect(() => {
    if (branches.length > 0 && !selectedBranchId) {
      setSelectedBranchId(branches[0].id);
    }
  }, [branches, selectedBranchId]);

  // -------------------------------------------------------------
  // TAB 1: DAILY BOARD STATE
  // -------------------------------------------------------------
  const todayStr = useMemo(() => new Date().toISOString().split('T')[0], []);
  const [attendanceDate, setAttendanceDate] = useState<string>(todayStr);
  const [dailyItems, setDailyItems] = useState<StaffDailyBoardItem[]>([]);
  const [isSavingDaily, setIsSavingDaily] = useState(false);
  const [saveSuccessMsg, setSaveSuccessMsg] = useState<string | null>(null);
  const [saveErrorMsg, setSaveErrorMsg] = useState<string | null>(null);

  // Fetch Daily Board
  const {
    data: dailyBoardData,
    isLoading: isDailyLoading,
    refetch: refetchDaily,
  } = useQuery({
    queryKey: ['staff-daily-board', selectedBranchId, attendanceDate],
    queryFn: () => staffAttendanceApi.getDailyBoard(selectedBranchId, attendanceDate),
    enabled: !!selectedBranchId && activeTab === 'daily',
  });

  // Sync Daily Board items when data arrives
  useEffect(() => {
    if (dailyBoardData) {
      setDailyItems(dailyBoardData);
    }
  }, [dailyBoardData]);

  // Check if date is older than 3 days
  const isOlderThan3Days = useMemo(() => {
    if (!attendanceDate) return false;
    const selected = new Date(attendanceDate);
    const limit = new Date();
    limit.setDate(limit.getDate() - 3);
    limit.setHours(0, 0, 0, 0);
    return selected < limit;
  }, [attendanceDate]);

  // Holiday check from daily board items
  const holidayInfo = useMemo(() => {
    if (dailyItems.length > 0 && dailyItems[0].isHoliday) {
      return dailyItems[0].holidayTitle || 'ថ្ងៃឈប់សម្រាក';
    }
    return null;
  }, [dailyItems]);

  // Quick stats for daily board
  const dailyStats = useMemo(() => {
    const total = dailyItems.length;
    const present = dailyItems.filter((i) => i.status === 'PRESENT').length;
    const late = dailyItems.filter((i) => i.status === 'LATE').length;
    const absent = dailyItems.filter((i) => i.status === 'ABSENT').length;
    const leave = dailyItems.filter((i) => i.status === 'LEAVE').length;
    const mission = dailyItems.filter((i) => i.status === 'MISSION').length;
    const rate = total > 0 ? Math.round(((present + late) / total) * 100) : 0;
    return { total, present, late, absent, leave, mission, rate };
  }, [dailyItems]);

  // Update a single staff's status in local state
  const handleStatusChange = (staffId: number, status: StaffAttendanceStatus) => {
    setDailyItems((prev) =>
      prev.map((item) => {
        if (item.staffId === staffId) {
          let updatedCheckIn = item.checkIn;
          if (status === 'PRESENT' && !updatedCheckIn) {
            updatedCheckIn = '07:55';
          } else if (status === 'LATE' && (!updatedCheckIn || updatedCheckIn <= '08:00')) {
            updatedCheckIn = '08:15';
          }
          return { ...item, status, checkIn: updatedCheckIn };
        }
        return item;
      })
    );
  };

  // Update check-in or check-out or note
  const handleFieldChange = (staffId: number, field: 'checkIn' | 'checkOut' | 'note', value: string) => {
    setDailyItems((prev) =>
      prev.map((item) => {
        if (item.staffId === staffId) {
          const updated = { ...item, [field]: value };
          // If checkIn set after 08:00 and status was PRESENT, auto shift to LATE
          if (field === 'checkIn' && value > '08:00' && item.status === 'PRESENT') {
            updated.status = 'LATE';
          }
          return updated;
        }
        return item;
      })
    );
  };

  // "All Present" Quick Action
  const handleSetAllPresent = () => {
    setDailyItems((prev) =>
      prev.map((item) => {
        if (item.hasApprovedLeave) {
          return item; // Keep approved leave
        }
        return {
          ...item,
          status: 'PRESENT',
          checkIn: item.checkIn || '07:55',
        };
      })
    );
  };

  // Save Daily Board
  const handleSaveDaily = async () => {
    setSaveErrorMsg(null);
    setSaveSuccessMsg(null);
    setIsSavingDaily(true);

    try {
      await staffAttendanceApi.saveDailyAttendance({
        branchId: selectedBranchId,
        attendanceDate,
        records: dailyItems.map((item) => ({
          staffId: item.staffId,
          status: item.status,
          checkIn: item.checkIn,
          checkOut: item.checkOut,
          note: item.note,
        })),
      });

      setSaveSuccessMsg('រក្សាទុកវត្តមានបុគ្គលិកជោគជ័យ!');
      // Invalidate menu counts so the sidebar badge updates immediately!
      queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
      queryClient.invalidateQueries({ queryKey: ['staff-daily-board'] });
      setTimeout(() => setSaveSuccessMsg(null), 4000);
    } catch (err: any) {
      const msg = err.response?.data?.messageKh || err.message || 'មានបញ្ហាក្នុងការរក្សាទុកវត្តមាន';
      setSaveErrorMsg(msg);
    } finally {
      setIsSavingDaily(false);
    }
  };

  // -------------------------------------------------------------
  // TAB 2: LEAVE REQUESTS STATE
  // -------------------------------------------------------------
  const [leaveStatusFilter, setLeaveStatusFilter] = useState<string>('');
  const [isLeaveModalOpen, setIsLeaveModalOpen] = useState(false);
  const [leaveActionSuccess, setLeaveActionSuccess] = useState<string | null>(null);
  const [leaveActionError, setLeaveActionError] = useState<string | null>(null);

  // Fetch staff list for modal
  const { data: allStaffData } = useQuery({
    queryKey: ['staff-list-leave-options', selectedBranchId],
    queryFn: () => staffApi.searchStaff({ branchId: selectedBranchId, size: 200, status: 'ACTIVE' }),
  });
  const staffOptions = useMemo(() => {
    return (allStaffData?.content || []).map((s) => ({
      id: s.id,
      code: s.code,
      fullNameKhmer: s.nameKm,
      fullNameLatin: s.nameEn || '',
    }));
  }, [allStaffData]);

  // Fetch leaves
  const {
    data: leavesData,
    isLoading: isLeavesLoading,
    refetch: refetchLeaves,
  } = useQuery({
    queryKey: ['staff-leaves', selectedBranchId, leaveStatusFilter],
    queryFn: () => staffAttendanceApi.getLeaveRequests(selectedBranchId, leaveStatusFilter || undefined),
    enabled: activeTab === 'leaves',
  });

  const canManageLeaves = hasAnyRole(['DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER']);

  const handleApproveLeave = async (id: number) => {
    if (!window.confirm('តើលោកអ្នកពិតជាចង់អនុម័តច្បាប់ឈប់សម្រាកនេះមែនទេ? (ប្រព័ន្ធនឹងចុះ LEAVE ស្វ័យប្រវត្តិ)')) return;
    try {
      await staffAttendanceApi.approveLeave(id);
      setLeaveActionSuccess('បានអនុម័តច្បាប់ឈប់សម្រាកជោគជ័យ និងបានចុះ LEAVE ស្វ័យប្រវត្តិ');
      refetchLeaves();
      queryClient.invalidateQueries({ queryKey: ['staff-daily-board'] });
      queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
      setTimeout(() => setLeaveActionSuccess(null), 4000);
    } catch (err: any) {
      const msg = err.response?.data?.messageKh || err.message || 'មានបញ្ហាក្នុងការអនុម័តច្បាប់';
      setLeaveActionError(msg);
      setTimeout(() => setLeaveActionError(null), 4000);
    }
  };

  const handleRejectLeave = async (id: number) => {
    if (!window.confirm('តើលោកអ្នកពិតជាចង់បដិសេធច្បាប់ឈប់សម្រាកនេះមែនទេ?')) return;
    try {
      await staffAttendanceApi.rejectLeave(id);
      setLeaveActionSuccess('បានបដិសេធច្បាប់ឈប់សម្រាកជោគជ័យ');
      refetchLeaves();
      setTimeout(() => setLeaveActionSuccess(null), 4000);
    } catch (err: any) {
      const msg = err.response?.data?.messageKh || err.message || 'មានបញ្ហាក្នុងការបដិសេធច្បាប់';
      setLeaveActionError(msg);
      setTimeout(() => setLeaveActionError(null), 4000);
    }
  };

  // -------------------------------------------------------------
  // TAB 3: MONTHLY SUMMARY STATE
  // -------------------------------------------------------------
  const [selectedYear, setSelectedYear] = useState<number>(new Date().getFullYear());
  const [selectedMonth, setSelectedMonth] = useState<number>(new Date().getMonth() + 1);
  const [isExportingExcel, setIsExportingExcel] = useState(false);

  const {
    data: monthlySummaryData,
    isLoading: isMonthlyLoading,
    refetch: refetchMonthly,
  } = useQuery({
    queryKey: ['staff-monthly-summary', selectedBranchId, selectedYear, selectedMonth],
    queryFn: () => staffAttendanceApi.getMonthlySummary(selectedBranchId, selectedYear, selectedMonth),
    enabled: activeTab === 'monthly',
  });

  // Calculate monthly overall stats
  const monthlyOverall = useMemo(() => {
    if (!monthlySummaryData || monthlySummaryData.length === 0) {
      return { totalStaff: 0, avgRate: 0, totalRecordedDays: 0, totalPresent: 0, totalLate: 0, totalAbsent: 0, totalLeave: 0, totalMission: 0 };
    }
    const totalStaff = monthlySummaryData.length;
    let sumRate = 0;
    let totalPresent = 0;
    let totalLate = 0;
    let totalAbsent = 0;
    let totalLeave = 0;
    let totalMission = 0;
    const totalRecordedDays = monthlySummaryData[0]?.totalRecordedDays || 0;

    monthlySummaryData.forEach((s) => {
      sumRate += s.attendanceRatePercentage || 0;
      totalPresent += s.totalPresent || 0;
      totalLate += s.totalLate || 0;
      totalAbsent += s.totalAbsent || 0;
      totalLeave += s.totalLeave || 0;
      totalMission += s.totalMission || 0;
    });

    const avgRate = totalStaff > 0 ? Math.round(sumRate / totalStaff) : 0;
    return { totalStaff, avgRate, totalRecordedDays, totalPresent, totalLate, totalAbsent, totalLeave, totalMission };
  }, [monthlySummaryData]);

  // Number of days in selected month
  const daysInMonth = useMemo(() => {
    return new Date(selectedYear, selectedMonth, 0).getDate();
  }, [selectedYear, selectedMonth]);

  // Export to Excel
  const handleExportExcel = async () => {
    try {
      setIsExportingExcel(true);
      const blob = await staffAttendanceApi.exportMonthlySummaryToExcel(selectedBranchId, selectedYear, selectedMonth);
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `staff_attendance_${selectedYear}_${String(selectedMonth).padStart(2, '0')}.xlsx`;
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      window.URL.revokeObjectURL(url);
    } catch (err: any) {
      alert('មានបញ្ហាក្នុងការទាញយក Excel៖ ' + (err.message || 'Error downloading excel'));
    } finally {
      setIsExportingExcel(false);
    }
  };

  return (
    <div className="space-y-6 pb-12">
      {/* Page Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 border-b border-gray-200 pb-5">
        <div>
          <div className="flex items-center space-x-3">
            <div className="w-10 h-10 rounded-xl bg-gradient-to-br from-indigo-500 to-indigo-700 text-white flex items-center justify-center shadow-md">
              <CalendarCheck className="w-6 h-6" />
            </div>
            <div>
              <h1 className="text-2xl font-black text-gray-900 tracking-tight">វត្តមានបុគ្គលិក & ច្បាប់ឈប់សម្រាក</h1>
              <p className="text-xs text-gray-500">Staff Attendance & Leave Management</p>
            </div>
          </div>
        </div>

        {/* Branch Selector */}
        <div className="flex items-center space-x-2">
          <Building className="w-4 h-4 text-gray-400" />
          <span className="text-xs font-bold text-gray-600">សាខា៖</span>
          <select
            value={selectedBranchId}
            onChange={(e) => setSelectedBranchId(Number(e.target.value))}
            className="px-3 py-1.5 bg-white border border-gray-300 rounded-lg text-sm text-gray-800 font-semibold focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 shadow-sm"
          >
            {branches.map((b) => (
              <option key={b.id} value={b.id}>
                {b.nameKm}
              </option>
            ))}
          </select>
        </div>
      </div>

      {/* Tabs Navigation */}
      <div className="flex border-b border-gray-200 space-x-4">
        <button
          onClick={() => setActiveTab('daily')}
          className={`flex items-center space-x-2 py-3 px-4 font-bold text-sm border-b-2 transition-colors ${
            activeTab === 'daily'
              ? 'border-indigo-600 text-indigo-600 bg-indigo-50/50 rounded-t-lg'
              : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
          }`}
        >
          <CalendarCheck className="w-4 h-4" />
          <span>តារាងវត្តមានប្រចាំថ្ងៃ (Daily Board)</span>
        </button>

        <button
          onClick={() => setActiveTab('leaves')}
          className={`flex items-center space-x-2 py-3 px-4 font-bold text-sm border-b-2 transition-colors ${
            activeTab === 'leaves'
              ? 'border-indigo-600 text-indigo-600 bg-indigo-50/50 rounded-t-lg'
              : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
          }`}
        >
          <CalendarDays className="w-4 h-4" />
          <span>ច្បាប់ឈប់សម្រាក (Leave Requests)</span>
        </button>

        <button
          onClick={() => setActiveTab('monthly')}
          className={`flex items-center space-x-2 py-3 px-4 font-bold text-sm border-b-2 transition-colors ${
            activeTab === 'monthly'
              ? 'border-indigo-600 text-indigo-600 bg-indigo-50/50 rounded-t-lg'
              : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
          }`}
        >
          <FileText className="w-4 h-4" />
          <span>របាយការណ៍សង្ខេបប្រចាំខែ (Monthly Summary)</span>
        </button>
      </div>

      {/* ============================================================= */}
      {/* TAB 1: DAILY BOARD */}
      {/* ============================================================= */}
      {activeTab === 'daily' && (
        <div className="space-y-5 animate-in fade-in duration-150">
          {/* Controls Bar */}
          <div className="bg-white p-4 rounded-xl shadow-sm border border-gray-200 flex flex-col md:flex-row md:items-center md:justify-between gap-4">
            <div className="flex flex-wrap items-center gap-3">
              <div className="flex items-center space-x-2">
                <span className="text-sm font-semibold text-gray-700">កាលបរិច្ឆេទ៖</span>
                <input
                  type="date"
                  value={attendanceDate}
                  onChange={(e) => setAttendanceDate(e.target.value)}
                  className="px-3 py-1.5 bg-white border border-gray-300 rounded-lg text-sm text-gray-800 focus:ring-2 focus:ring-indigo-500"
                />
              </div>

              <button
                type="button"
                onClick={handleSetAllPresent}
                className="inline-flex items-center space-x-1.5 px-3.5 py-1.5 bg-emerald-50 text-emerald-700 border border-emerald-300 rounded-lg text-sm font-bold hover:bg-emerald-100 transition-colors shadow-sm"
              >
                <Sparkles className="w-4 h-4 text-emerald-600" />
                <span>វត្តមានទាំងអស់ (All Present)</span>
              </button>

              <button
                type="button"
                onClick={() => refetchDaily()}
                className="p-2 text-gray-500 hover:text-indigo-600 rounded-lg hover:bg-gray-100"
                title="Refresh"
              >
                <RefreshCw className="w-4 h-4" />
              </button>
            </div>

            <div className="flex items-center space-x-3">
              <button
                type="button"
                onClick={handleSaveDaily}
                disabled={isSavingDaily}
                className="inline-flex items-center space-x-2 px-5 py-2 bg-indigo-600 text-white rounded-lg text-sm font-bold hover:bg-indigo-700 transition-colors shadow-md disabled:opacity-50"
              >
                {isSavingDaily ? (
                  <>
                    <div className="w-4 h-4 border-2 border-white border-t-transparent rounded-full animate-spin" />
                    <span>កំពុងរក្សាទុក...</span>
                  </>
                ) : (
                  <>
                    <Save className="w-4 h-4" />
                    <span>រក្សាទុកវត្តមាន</span>
                  </>
                )}
              </button>
            </div>
          </div>

          {/* Feedback Messages */}
          {saveSuccessMsg && (
            <div className="p-3.5 bg-emerald-50 border border-emerald-200 text-emerald-800 rounded-lg flex items-center space-x-2 text-sm font-semibold shadow-sm">
              <CheckCircle2 className="w-5 h-5 text-emerald-600 flex-shrink-0" />
              <span>{saveSuccessMsg}</span>
            </div>
          )}
          {saveErrorMsg && (
            <div className="p-3.5 bg-red-50 border border-red-200 text-red-800 rounded-lg flex items-center space-x-2 text-sm font-semibold shadow-sm">
              <AlertCircle className="w-5 h-5 text-red-600 flex-shrink-0" />
              <span>{saveErrorMsg}</span>
            </div>
          )}

          {/* Holiday Alert Banner (Step 14 hook) */}
          {holidayInfo && (
            <div className="p-3.5 bg-amber-50 border border-amber-300 text-amber-900 rounded-lg flex items-center space-x-2 text-sm font-bold shadow-sm">
              <AlertTriangle className="w-5 h-5 text-amber-600 flex-shrink-0" />
              <span>ថ្ងៃនេះជាថ្ងៃឈប់សម្រាកបុណ្យជាតិ៖ {holidayInfo} (មិនតម្រូវឱ្យចុះវត្តមានជាកាតព្វកិច្ចឡើយ)</span>
            </div>
          )}

          {/* Older Than 3 Days Banner */}
          {isOlderThan3Days && (
            <div className="p-3.5 bg-blue-50 border border-blue-200 text-blue-900 rounded-lg flex items-center space-x-2 text-sm shadow-sm">
              <Clock className="w-5 h-5 text-blue-600 flex-shrink-0" />
              <span>
                <span className="font-bold">ចំណាំ៖</span> កាលបរិច្ឆេទនេះហួស ៣ ថ្ងៃហើយ។ ការកែប្រែទាមទារសិទ្ធិ{' '}
                <span className="font-bold underline">SCHOOL_DIRECTOR</span> និងត្រូវបានកត់ត្រាក្នុង Audit Log។
              </span>
            </div>
          )}

          {/* KPI Summary Cards */}
          <div className="grid grid-cols-2 sm:grid-cols-4 md:grid-cols-7 gap-3">
            <div className="bg-white p-3 rounded-xl border border-gray-200 shadow-sm text-center">
              <p className="text-[11px] font-bold text-gray-500 uppercase">បុគ្គលិកសរុប</p>
              <p className="text-xl font-black text-gray-900 mt-0.5">{dailyStats.total}</p>
            </div>
            <div className="bg-emerald-50 p-3 rounded-xl border border-emerald-200 shadow-sm text-center">
              <p className="text-[11px] font-bold text-emerald-700 uppercase">វត្តមាន</p>
              <p className="text-xl font-black text-emerald-800 mt-0.5">{dailyStats.present}</p>
            </div>
            <div className="bg-amber-50 p-3 rounded-xl border border-amber-200 shadow-sm text-center">
              <p className="text-[11px] font-bold text-amber-700 uppercase">យឺត</p>
              <p className="text-xl font-black text-amber-800 mt-0.5">{dailyStats.late}</p>
            </div>
            <div className="bg-rose-50 p-3 rounded-xl border border-rose-200 shadow-sm text-center">
              <p className="text-[11px] font-bold text-rose-700 uppercase">អវត្តមាន</p>
              <p className="text-xl font-black text-rose-800 mt-0.5">{dailyStats.absent}</p>
            </div>
            <div className="bg-purple-50 p-3 rounded-xl border border-purple-200 shadow-sm text-center">
              <p className="text-[11px] font-bold text-purple-700 uppercase">ច្បាប់</p>
              <p className="text-xl font-black text-purple-800 mt-0.5">{dailyStats.leave}</p>
            </div>
            <div className="bg-blue-50 p-3 rounded-xl border border-blue-200 shadow-sm text-center">
              <p className="text-[11px] font-bold text-blue-700 uppercase">បេសកកម្ម</p>
              <p className="text-xl font-black text-blue-800 mt-0.5">{dailyStats.mission}</p>
            </div>
            <div className="bg-indigo-50 p-3 rounded-xl border border-indigo-200 shadow-sm text-center">
              <p className="text-[11px] font-bold text-indigo-700 uppercase">អត្រាវត្តមាន</p>
              <p className="text-xl font-black text-indigo-800 mt-0.5">{dailyStats.rate}%</p>
            </div>
          </div>

          {/* Daily Table */}
          <div className="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden">
            <div className="p-4 border-b border-gray-200 bg-gray-50 flex items-center justify-between">
              <span className="font-bold text-gray-800 text-sm">
                បញ្ជីវត្តមានបុគ្គលិកប្រចាំថ្ងៃ ទី {attendanceDate}
              </span>
              <span className="text-xs text-gray-500">
                (ម៉ោងចូលធ្វើការស្តង់ដារ៖ ០៨:០០ — ចូលក្រោយ ០៨:០០ ចាត់ទុកជា "យឺត")
              </span>
            </div>

            {isDailyLoading ? (
              <div className="py-16 text-center text-gray-500">
                <div className="w-8 h-8 border-4 border-indigo-500 border-t-transparent rounded-full animate-spin mx-auto mb-2" />
                <p className="text-sm">កំពុងផ្ទុកទិន្នន័យវត្តមានបុគ្គលិក...</p>
              </div>
            ) : dailyItems.length === 0 ? (
              <div className="py-16 text-center text-gray-500">
                <UserCheck className="w-12 h-12 text-gray-300 mx-auto mb-2" />
                <p className="text-base font-semibold">ពុំមានបុគ្គលិកសកម្មក្នុងសាខានេះទេ</p>
              </div>
            ) : (
              <div className="overflow-x-auto">
                <table className="min-w-full divide-y divide-gray-200 text-sm">
                  <thead className="bg-gray-50 text-gray-700 text-xs font-bold uppercase tracking-wider">
                    <tr>
                      <th className="px-4 py-3 text-center w-12">ល.រ</th>
                      <th className="px-4 py-3 text-left w-24">អត្តលេខ</th>
                      <th className="px-4 py-3 text-left">ឈ្មោះបុគ្គលិក</th>
                      <th className="px-4 py-3 text-left">តួនាទី</th>
                      <th className="px-4 py-3 text-center w-80">ស្ថានភាពវត្តមាន</th>
                      <th className="px-3 py-3 text-center w-28">ម៉ោងចូល</th>
                      <th className="px-3 py-3 text-center w-28">ម៉ោងចេញ</th>
                      <th className="px-4 py-3 text-left">កំណត់សម្គាល់</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-gray-200 bg-white">
                    {dailyItems.map((item, index) => {
                      return (
                        <tr key={item.staffId} className="hover:bg-gray-50/80 transition-colors">
                          <td className="px-4 py-3 text-center text-gray-500 font-medium text-xs">
                            {index + 1}
                          </td>
                          <td className="px-4 py-3 text-gray-700 font-mono text-xs font-bold">
                            {item.staffCode}
                          </td>
                          <td className="px-4 py-3">
                            <div className="font-bold text-gray-900">{item.staffNameKm}</div>
                            <div className="text-xs text-gray-500 font-sans">{item.staffNameEn}</div>
                            {item.hasApprovedLeave && (
                              <span className="inline-block mt-1 px-2 py-0.5 bg-purple-100 text-purple-800 rounded text-[11px] font-bold">
                                📅 មានច្បាប់៖ {item.leaveReason}
                              </span>
                            )}
                          </td>
                          <td className="px-4 py-3 text-gray-600 text-xs font-medium">
                            {item.position || '—'}
                          </td>
                          <td className="px-4 py-3">
                            <div className="flex items-center justify-center space-x-1.5">
                              {/* PRESENT */}
                              <button
                                type="button"
                                onClick={() => handleStatusChange(item.staffId, 'PRESENT')}
                                className={`px-2.5 py-1 rounded text-xs font-bold transition-all ${
                                  item.status === 'PRESENT'
                                    ? 'bg-emerald-600 text-white shadow-sm ring-2 ring-emerald-300'
                                    : 'bg-gray-100 text-gray-600 hover:bg-gray-200'
                                }`}
                              >
                                វត្តមាន
                              </button>

                              {/* LATE */}
                              <button
                                type="button"
                                onClick={() => handleStatusChange(item.staffId, 'LATE')}
                                className={`px-2.5 py-1 rounded text-xs font-bold transition-all ${
                                  item.status === 'LATE'
                                    ? 'bg-amber-500 text-white shadow-sm ring-2 ring-amber-300'
                                    : 'bg-gray-100 text-gray-600 hover:bg-gray-200'
                                }`}
                              >
                                យឺត
                              </button>

                              {/* ABSENT */}
                              <button
                                type="button"
                                onClick={() => handleStatusChange(item.staffId, 'ABSENT')}
                                className={`px-2.5 py-1 rounded text-xs font-bold transition-all ${
                                  item.status === 'ABSENT'
                                    ? 'bg-rose-600 text-white shadow-sm ring-2 ring-rose-300'
                                    : 'bg-gray-100 text-gray-600 hover:bg-gray-200'
                                }`}
                              >
                                អវត្តមាន
                              </button>

                              {/* LEAVE */}
                              <button
                                type="button"
                                onClick={() => handleStatusChange(item.staffId, 'LEAVE')}
                                className={`px-2.5 py-1 rounded text-xs font-bold transition-all ${
                                  item.status === 'LEAVE'
                                    ? 'bg-purple-600 text-white shadow-sm ring-2 ring-purple-300'
                                    : 'bg-gray-100 text-gray-600 hover:bg-gray-200'
                                }`}
                              >
                                ច្បាប់
                              </button>

                              {/* MISSION */}
                              <button
                                type="button"
                                onClick={() => handleStatusChange(item.staffId, 'MISSION')}
                                className={`px-2.5 py-1 rounded text-xs font-bold transition-all ${
                                  item.status === 'MISSION'
                                    ? 'bg-blue-600 text-white shadow-sm ring-2 ring-blue-300'
                                    : 'bg-gray-100 text-gray-600 hover:bg-gray-200'
                                }`}
                              >
                                បេសកកម្ម
                              </button>
                            </div>
                          </td>
                          <td className="px-3 py-3 text-center">
                            <input
                              type="time"
                              value={item.checkIn || ''}
                              onChange={(e) => handleFieldChange(item.staffId, 'checkIn', e.target.value)}
                              className="px-2 py-1 text-xs border border-gray-300 rounded font-mono text-center focus:ring-1 focus:ring-indigo-500 w-24"
                            />
                          </td>
                          <td className="px-3 py-3 text-center">
                            <input
                              type="time"
                              value={item.checkOut || ''}
                              onChange={(e) => handleFieldChange(item.staffId, 'checkOut', e.target.value)}
                              className="px-2 py-1 text-xs border border-gray-300 rounded font-mono text-center focus:ring-1 focus:ring-indigo-500 w-24"
                            />
                          </td>
                          <td className="px-4 py-3">
                            <input
                              type="text"
                              value={item.note || ''}
                              onChange={(e) => handleFieldChange(item.staffId, 'note', e.target.value)}
                              placeholder="ចំណាំ..."
                              className="w-full px-2 py-1 text-xs border border-gray-200 rounded focus:border-indigo-500 focus:ring-1 focus:ring-indigo-500"
                            />
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      )}

      {/* ============================================================= */}
      {/* TAB 2: LEAVE REQUESTS */}
      {/* ============================================================= */}
      {activeTab === 'leaves' && (
        <div className="space-y-5 animate-in fade-in duration-150">
          {/* Controls Bar */}
          <div className="bg-white p-4 rounded-xl shadow-sm border border-gray-200 flex flex-col md:flex-row md:items-center md:justify-between gap-4">
            <div className="flex flex-wrap items-center gap-3">
              <span className="text-sm font-semibold text-gray-700">ស្ថានភាព៖</span>
              <select
                value={leaveStatusFilter}
                onChange={(e) => setLeaveStatusFilter(e.target.value)}
                className="px-3 py-1.5 bg-white border border-gray-300 rounded-lg text-sm text-gray-800 focus:ring-2 focus:ring-indigo-500 shadow-sm"
              >
                <option value="">ទាំងអស់ (All Statuses)</option>
                <option value="PENDING">រង់ចាំអនុម័ត (Pending)</option>
                <option value="APPROVED">បានអនុម័ត (Approved)</option>
                <option value="REJECTED">បានបដិសេធ (Rejected)</option>
              </select>

              <button
                type="button"
                onClick={() => refetchLeaves()}
                className="p-2 text-gray-500 hover:text-indigo-600 rounded-lg hover:bg-gray-100"
                title="Refresh"
              >
                <RefreshCw className="w-4 h-4" />
              </button>
            </div>

            <button
              type="button"
              onClick={() => setIsLeaveModalOpen(true)}
              className="inline-flex items-center space-x-2 px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-bold hover:bg-indigo-700 transition-colors shadow-md"
            >
              <Plus className="w-4 h-4" />
              <span>ស្នើសុំច្បាប់ថ្មី</span>
            </button>
          </div>

          {/* Toast Messages */}
          {leaveActionSuccess && (
            <div className="p-3.5 bg-emerald-50 border border-emerald-200 text-emerald-800 rounded-lg flex items-center space-x-2 text-sm font-semibold shadow-sm">
              <CheckCircle2 className="w-5 h-5 text-emerald-600 flex-shrink-0" />
              <span>{leaveActionSuccess}</span>
            </div>
          )}
          {leaveActionError && (
            <div className="p-3.5 bg-red-50 border border-red-200 text-red-800 rounded-lg flex items-center space-x-2 text-sm font-semibold shadow-sm">
              <AlertCircle className="w-5 h-5 text-red-600 flex-shrink-0" />
              <span>{leaveActionError}</span>
            </div>
          )}

          {/* Leaves Table */}
          <div className="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden">
            <div className="p-4 border-b border-gray-200 bg-gray-50 flex items-center justify-between">
              <span className="font-bold text-gray-800 text-sm">បញ្ជីសំណើសុំច្បាប់ឈប់សម្រាកបុគ្គលិក</span>
              <span className="text-xs text-gray-500">
                (ច្បាប់ដែលបានអនុម័ត នឹងកំណត់ស្ថានភាព LEAVE លើតារាងវត្តមានដោយស្វ័យប្រវត្តិ)
              </span>
            </div>

            {isLeavesLoading ? (
              <div className="py-16 text-center text-gray-500">
                <div className="w-8 h-8 border-4 border-indigo-500 border-t-transparent rounded-full animate-spin mx-auto mb-2" />
                <p className="text-sm">កំពុងផ្ទុកបញ្ជីច្បាប់ឈប់សម្រាក...</p>
              </div>
            ) : !leavesData || leavesData.length === 0 ? (
              <div className="py-16 text-center text-gray-500">
                <CalendarDays className="w-12 h-12 text-gray-300 mx-auto mb-2" />
                <p className="text-base font-semibold">ពុំមានសំណើសុំច្បាប់ឈប់សម្រាកឡើយ</p>
              </div>
            ) : (
              <div className="overflow-x-auto">
                <table className="min-w-full divide-y divide-gray-200 text-sm">
                  <thead className="bg-gray-50 text-gray-700 text-xs font-bold uppercase tracking-wider">
                    <tr>
                      <th className="px-4 py-3 text-center w-12">ល.រ</th>
                      <th className="px-4 py-3 text-left w-24">អត្តលេខ</th>
                      <th className="px-4 py-3 text-left">ឈ្មោះបុគ្គលិក</th>
                      <th className="px-4 py-3 text-center">ប្រភេទច្បាប់</th>
                      <th className="px-4 py-3 text-center">កាលបរិច្ឆេទឈប់</th>
                      <th className="px-4 py-3 text-left">មូលហេតុ</th>
                      <th className="px-4 py-3 text-center">ស្ថានភាព</th>
                      <th className="px-4 py-3 text-left">អនុម័តដោយ</th>
                      <th className="px-4 py-3 text-center w-36">សកម្មភាព</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-gray-200 bg-white">
                    {leavesData.map((leave, index) => {
                      const isPending = leave.status === 'PENDING';
                      const isApproved = leave.status === 'APPROVED';
                      const isRejected = leave.status === 'REJECTED';

                      let typeBadge = 'bg-gray-100 text-gray-700';
                      let typeLabel: string = leave.leaveType;
                      if (leave.leaveType === 'ANNUAL') {
                        typeBadge = 'bg-blue-100 text-blue-800';
                        typeLabel = 'ប្រចាំឆ្នាំ';
                      } else if (leave.leaveType === 'SICK') {
                        typeBadge = 'bg-rose-100 text-rose-800';
                        typeLabel = 'ជំងឺ';
                      } else if (leave.leaveType === 'PERSONAL') {
                        typeBadge = 'bg-amber-100 text-amber-800';
                        typeLabel = 'ផ្ទាល់ខ្លួន';
                      } else {
                        typeBadge = 'bg-gray-100 text-gray-800';
                        typeLabel = 'ផ្សេងៗ';
                      }

                      return (
                        <tr key={leave.id} className="hover:bg-gray-50/80 transition-colors">
                          <td className="px-4 py-3 text-center text-gray-500 font-medium text-xs">
                            {index + 1}
                          </td>
                          <td className="px-4 py-3 text-gray-700 font-mono text-xs font-bold">
                            {leave.staffCode}
                          </td>
                          <td className="px-4 py-3">
                            <div className="font-bold text-gray-900">{leave.staffNameKm}</div>
                            <div className="text-xs text-gray-500 font-sans">{leave.staffNameEn}</div>
                          </td>
                          <td className="px-4 py-3 text-center">
                            <span className={`inline-block px-2.5 py-1 rounded-full text-xs font-bold ${typeBadge}`}>
                              {typeLabel}
                            </span>
                          </td>
                          <td className="px-4 py-3 text-center text-xs">
                            <div className="font-mono font-bold text-gray-800">
                              {leave.startDate} ដល់ {leave.endDate}
                            </div>
                          </td>
                          <td className="px-4 py-3 text-gray-700 text-xs">
                            {leave.reason}
                          </td>
                          <td className="px-4 py-3 text-center">
                            {isPending && (
                              <span className="inline-block px-2.5 py-1 rounded-full text-xs font-bold bg-amber-100 text-amber-800 border border-amber-200">
                                រង់ចាំអនុម័ត
                              </span>
                            )}
                            {isApproved && (
                              <span className="inline-block px-2.5 py-1 rounded-full text-xs font-bold bg-emerald-100 text-emerald-800 border border-emerald-200">
                                បានអនុម័ត
                              </span>
                            )}
                            {isRejected && (
                              <span className="inline-block px-2.5 py-1 rounded-full text-xs font-bold bg-rose-100 text-rose-800 border border-rose-200">
                                បានបដិសេធ
                              </span>
                            )}
                          </td>
                          <td className="px-4 py-3 text-xs text-gray-600 font-mono">
                            {leave.approvedBy || '—'}
                          </td>
                          <td className="px-4 py-3 text-center">
                            {isPending && canManageLeaves ? (
                              <div className="flex items-center justify-center space-x-1.5">
                                <button
                                  type="button"
                                  onClick={() => handleApproveLeave(leave.id)}
                                  className="inline-flex items-center space-x-1 px-2.5 py-1 bg-emerald-600 text-white rounded text-xs font-bold hover:bg-emerald-700 transition-colors shadow-sm"
                                  title="Approve"
                                >
                                  <Check className="w-3.5 h-3.5" />
                                  <span>អនុម័ត</span>
                                </button>
                                <button
                                  type="button"
                                  onClick={() => handleRejectLeave(leave.id)}
                                  className="inline-flex items-center space-x-1 px-2.5 py-1 bg-rose-600 text-white rounded text-xs font-bold hover:bg-rose-700 transition-colors shadow-sm"
                                  title="Reject"
                                >
                                  <X className="w-3.5 h-3.5" />
                                  <span>បដិសេធ</span>
                                </button>
                              </div>
                            ) : (
                              <span className="text-gray-400 text-xs">—</span>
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
        </div>
      )}

      {/* ============================================================= */}
      {/* TAB 3: MONTHLY SUMMARY */}
      {/* ============================================================= */}
      {activeTab === 'monthly' && (
        <div className="space-y-5 animate-in fade-in duration-150">
          {/* Controls Bar */}
          <div className="bg-white p-4 rounded-xl shadow-sm border border-gray-200 flex flex-col md:flex-row md:items-center md:justify-between gap-4 print:hidden">
            <div className="flex flex-wrap items-center gap-3">
              <div className="flex items-center space-x-2">
                <span className="text-sm font-semibold text-gray-700">ឆ្នាំ៖</span>
                <select
                  value={selectedYear}
                  onChange={(e) => setSelectedYear(Number(e.target.value))}
                  className="px-3 py-1.5 bg-white border border-gray-300 rounded-lg text-sm text-gray-800 font-semibold focus:ring-2 focus:ring-indigo-500 shadow-sm"
                >
                  <option value={2025}>2025</option>
                  <option value={2026}>2026</option>
                  <option value={2027}>2027</option>
                </select>
              </div>

              <div className="flex items-center space-x-2">
                <span className="text-sm font-semibold text-gray-700">ខែ៖</span>
                <select
                  value={selectedMonth}
                  onChange={(e) => setSelectedMonth(Number(e.target.value))}
                  className="px-3 py-1.5 bg-white border border-gray-300 rounded-lg text-sm text-gray-800 font-semibold focus:ring-2 focus:ring-indigo-500 shadow-sm"
                >
                  {[
                    'មករា (01)',
                    'កុម្ភៈ (02)',
                    'មីនា (03)',
                    'មេសា (04)',
                    'ឧសភា (05)',
                    'មិថុនា (06)',
                    'កក្កដា (07)',
                    'សីហា (08)',
                    'កញ្ញា (09)',
                    'តុលា (10)',
                    'វិច្ឆិកា (11)',
                    'ធ្នូ (12)',
                  ].map((m, idx) => (
                    <option key={idx + 1} value={idx + 1}>
                      {m}
                    </option>
                  ))}
                </select>
              </div>

              <button
                type="button"
                onClick={() => refetchMonthly()}
                className="p-2 text-gray-500 hover:text-indigo-600 rounded-lg hover:bg-gray-100"
                title="Refresh"
              >
                <RefreshCw className="w-4 h-4" />
              </button>
            </div>

            {/* Export and Print Actions */}
            <div className="flex items-center space-x-2">
              <button
                type="button"
                onClick={handleExportExcel}
                disabled={isExportingExcel}
                className="inline-flex items-center space-x-1.5 px-3.5 py-2 bg-emerald-600 text-white rounded-lg text-sm font-semibold hover:bg-emerald-700 transition-colors shadow-sm disabled:opacity-50"
              >
                {isExportingExcel ? (
                  <div className="w-4 h-4 border-2 border-white border-t-transparent rounded-full animate-spin" />
                ) : (
                  <Download className="w-4 h-4" />
                )}
                <span>ទាញយក Excel</span>
              </button>

              <button
                type="button"
                onClick={() => window.print()}
                className="inline-flex items-center space-x-1.5 px-3.5 py-2 bg-indigo-600 text-white rounded-lg text-sm font-semibold hover:bg-indigo-700 transition-colors shadow-sm"
              >
                <Printer className="w-4 h-4" />
                <span>បោះពុម្ព</span>
              </button>
            </div>
          </div>

          {/* Printable Header (Visible when printing) */}
          <div className="hidden print:block text-center mb-6">
            <h2 className="text-xl font-black text-gray-900">សាលាអន្តរជាតិ — របាយការណ៍សង្ខេបវត្តមានបុគ្គលិកប្រចាំខែ</h2>
            <p className="text-sm text-gray-600 mt-1">
              ខែ {selectedMonth} ឆ្នាំ {selectedYear} | សាខា៖ {branches.find((b) => b.id === selectedBranchId)?.nameKm || 'ទូទៅ'}
            </p>
          </div>

          {/* Monthly KPI Overview Cards */}
          <div className="grid grid-cols-2 sm:grid-cols-4 md:grid-cols-7 gap-3 print:hidden">
            <div className="bg-white p-3 rounded-xl border border-gray-200 shadow-sm text-center">
              <p className="text-[11px] font-bold text-gray-500 uppercase">បុគ្គលិកសរុប</p>
              <p className="text-xl font-black text-gray-900 mt-0.5">{monthlyOverall.totalStaff}</p>
            </div>
            <div className="bg-emerald-50 p-3 rounded-xl border border-emerald-200 shadow-sm text-center">
              <p className="text-[11px] font-bold text-emerald-700 uppercase">វត្តមានសរុប</p>
              <p className="text-xl font-black text-emerald-800 mt-0.5">{monthlyOverall.totalPresent}</p>
            </div>
            <div className="bg-amber-50 p-3 rounded-xl border border-amber-200 shadow-sm text-center">
              <p className="text-[11px] font-bold text-amber-700 uppercase">យឺតសរុប</p>
              <p className="text-xl font-black text-amber-800 mt-0.5">{monthlyOverall.totalLate}</p>
            </div>
            <div className="bg-rose-50 p-3 rounded-xl border border-rose-200 shadow-sm text-center">
              <p className="text-[11px] font-bold text-rose-700 uppercase">អវត្តមានសរុប</p>
              <p className="text-xl font-black text-rose-800 mt-0.5">{monthlyOverall.totalAbsent}</p>
            </div>
            <div className="bg-purple-50 p-3 rounded-xl border border-purple-200 shadow-sm text-center">
              <p className="text-[11px] font-bold text-purple-700 uppercase">ច្បាប់សរុប</p>
              <p className="text-xl font-black text-purple-800 mt-0.5">{monthlyOverall.totalLeave}</p>
            </div>
            <div className="bg-blue-50 p-3 rounded-xl border border-blue-200 shadow-sm text-center">
              <p className="text-[11px] font-bold text-blue-700 uppercase">បេសកកម្ម</p>
              <p className="text-xl font-black text-blue-800 mt-0.5">{monthlyOverall.totalMission}</p>
            </div>
            <div className="bg-indigo-50 p-3 rounded-xl border border-indigo-200 shadow-sm text-center">
              <p className="text-[11px] font-bold text-indigo-700 uppercase">មធ្យមភាគវត្តមាន</p>
              <p className="text-xl font-black text-indigo-800 mt-0.5">{monthlyOverall.avgRate}%</p>
            </div>
          </div>

          {/* Monthly Table with Day-by-Day Matrix */}
          <div className="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden print:border-none print:shadow-none">
            <div className="p-4 border-b border-gray-200 bg-gray-50 flex items-center justify-between print:hidden">
              <span className="font-bold text-gray-800 text-sm">
                តារាងវត្តមានលម្អិតប្រចាំខែ {selectedMonth}/{selectedYear}
              </span>
              <div className="flex items-center space-x-3 text-xs">
                <span className="inline-flex items-center space-x-1">
                  <span className="w-2.5 h-2.5 rounded-full bg-emerald-500 inline-block" />
                  <span>P: វត្តមាន</span>
                </span>
                <span className="inline-flex items-center space-x-1">
                  <span className="w-2.5 h-2.5 rounded-full bg-amber-500 inline-block" />
                  <span>L: យឺត</span>
                </span>
                <span className="inline-flex items-center space-x-1">
                  <span className="w-2.5 h-2.5 rounded-full bg-rose-500 inline-block" />
                  <span>A: អវត្តមាន</span>
                </span>
                <span className="inline-flex items-center space-x-1">
                  <span className="w-2.5 h-2.5 rounded-full bg-purple-500 inline-block" />
                  <span>V: ច្បាប់</span>
                </span>
                <span className="inline-flex items-center space-x-1">
                  <span className="w-2.5 h-2.5 rounded-full bg-blue-500 inline-block" />
                  <span>M: បេសកកម្ម</span>
                </span>
              </div>
            </div>

            {isMonthlyLoading ? (
              <div className="py-16 text-center text-gray-500">
                <div className="w-8 h-8 border-4 border-indigo-500 border-t-transparent rounded-full animate-spin mx-auto mb-2" />
                <p className="text-sm">កំពុងគណនារបាយការណ៍សង្ខេបប្រចាំខែ...</p>
              </div>
            ) : !monthlySummaryData || monthlySummaryData.length === 0 ? (
              <div className="py-16 text-center text-gray-500">
                <FileSpreadsheet className="w-12 h-12 text-gray-300 mx-auto mb-2" />
                <p className="text-base font-semibold">ពុំទាន់មានទិន្នន័យវត្តមានសម្រាប់ខែនេះឡើយ</p>
              </div>
            ) : (
              <div className="overflow-x-auto">
                <table className="min-w-full divide-y divide-gray-200 text-xs">
                  <thead className="bg-gray-50 text-gray-700 font-bold">
                    <tr>
                      <th className="px-3 py-2 text-center sticky left-0 bg-gray-50 z-10 w-10">ល.រ</th>
                      <th className="px-3 py-2 text-left sticky left-10 bg-gray-50 z-10 w-20">អត្តលេខ</th>
                      <th className="px-3 py-2 text-left sticky left-30 bg-gray-50 z-10 w-36">ឈ្មោះបុគ្គលិក</th>
                      <th className="px-2 py-2 text-left w-24">តួនាទី</th>

                      {/* Daily 1..daysInMonth */}
                      {Array.from({ length: daysInMonth }, (_, i) => i + 1).map((d) => (
                        <th key={d} className="px-1 py-2 text-center w-6 border-l border-gray-200 text-[10px]">
                          {d}
                        </th>
                      ))}

                      {/* Metrics columns */}
                      <th className="px-2 py-2 text-center bg-emerald-50 text-emerald-800 border-l border-gray-200">វត្តមាន</th>
                      <th className="px-2 py-2 text-center bg-amber-50 text-amber-800">យឺត</th>
                      <th className="px-2 py-2 text-center bg-rose-50 text-rose-800">អវត្តមាន</th>
                      <th className="px-2 py-2 text-center bg-purple-50 text-purple-800">ច្បាប់</th>
                      <th className="px-2 py-2 text-center bg-blue-50 text-blue-800">បេសកកម្ម</th>
                      <th className="px-3 py-2 text-center bg-indigo-50 text-indigo-800">អត្រា %</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-gray-200 bg-white">
                    {monthlySummaryData.map((staff, idx) => {
                      return (
                        <tr key={staff.staffId} className="hover:bg-gray-50/80 transition-colors">
                          <td className="px-3 py-2 text-center text-gray-500 sticky left-0 bg-white z-10">
                            {idx + 1}
                          </td>
                          <td className="px-3 py-2 font-mono font-bold text-gray-700 sticky left-10 bg-white z-10">
                            {staff.staffCode}
                          </td>
                          <td className="px-3 py-2 font-bold text-gray-900 sticky left-30 bg-white z-10 whitespace-nowrap">
                            {staff.staffNameKm}
                          </td>
                          <td className="px-2 py-2 text-gray-600 truncate max-w-[100px]">
                            {staff.position || '—'}
                          </td>

                          {/* Days status cells */}
                          {Array.from({ length: daysInMonth }, (_, i) => i + 1).map((d) => {
                            const dateKey = `${selectedYear}-${String(selectedMonth).padStart(2, '0')}-${String(d).padStart(2, '0')}`;
                            const st = staff.dailyStatus ? staff.dailyStatus[dateKey] : null;
                            let char = '';
                            let badgeStyle = 'text-gray-300';
                            if (st === 'PRESENT') {
                              char = 'P';
                              badgeStyle = 'bg-emerald-100 text-emerald-800 font-bold';
                            } else if (st === 'LATE') {
                              char = 'L';
                              badgeStyle = 'bg-amber-100 text-amber-800 font-bold';
                            } else if (st === 'ABSENT') {
                              char = 'A';
                              badgeStyle = 'bg-rose-100 text-rose-800 font-bold';
                            } else if (st === 'LEAVE') {
                              char = 'V';
                              badgeStyle = 'bg-purple-100 text-purple-800 font-bold';
                            } else if (st === 'MISSION') {
                              char = 'M';
                              badgeStyle = 'bg-blue-100 text-blue-800 font-bold';
                            }

                            return (
                              <td
                                key={d}
                                className="px-0.5 py-1 text-center border-l border-gray-100 text-[10px]"
                              >
                                {char ? (
                                  <span className={`inline-block w-4 h-4 leading-4 rounded text-center ${badgeStyle}`}>
                                    {char}
                                  </span>
                                ) : (
                                  <span className="text-gray-300">-</span>
                                )}
                              </td>
                            );
                          })}

                          {/* Aggregated Totals */}
                          <td className="px-2 py-2 text-center font-bold text-emerald-700 bg-emerald-50/30 border-l border-gray-200">
                            {staff.totalPresent}
                          </td>
                          <td className="px-2 py-2 text-center font-bold text-amber-700 bg-amber-50/30">
                            {staff.totalLate}
                          </td>
                          <td className="px-2 py-2 text-center font-bold text-rose-700 bg-rose-50/30">
                            {staff.totalAbsent}
                          </td>
                          <td className="px-2 py-2 text-center font-bold text-purple-700 bg-purple-50/30">
                            {staff.totalLeave}
                          </td>
                          <td className="px-2 py-2 text-center font-bold text-blue-700 bg-blue-50/30">
                            {staff.totalMission}
                          </td>
                          <td className="px-3 py-2 text-center font-black bg-indigo-50/40">
                            <span
                              className={`inline-block px-2 py-0.5 rounded text-xs ${
                                (staff.attendanceRatePercentage || 0) >= 80
                                  ? 'bg-emerald-100 text-emerald-800'
                                  : (staff.attendanceRatePercentage || 0) >= 60
                                  ? 'bg-amber-100 text-amber-800'
                                  : 'bg-rose-100 text-rose-800'
                              }`}
                            >
                              {staff.attendanceRatePercentage != null ? Math.round(staff.attendanceRatePercentage) : 0}%
                            </span>
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      )}

      {/* Leave Request Modal */}
      <StaffLeaveModal
        isOpen={isLeaveModalOpen}
        onClose={() => setIsLeaveModalOpen(false)}
        onSuccess={() => {
          refetchLeaves();
          queryClient.invalidateQueries({ queryKey: ['staff-daily-board'] });
          setLeaveActionSuccess('បានដាក់សំណើសុំច្បាប់ជោគជ័យ!');
          setTimeout(() => setLeaveActionSuccess(null), 4000);
        }}
        staffList={staffOptions}
      />
    </div>
  );
};
