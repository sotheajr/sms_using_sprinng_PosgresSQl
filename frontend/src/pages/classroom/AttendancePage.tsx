import React, { useState, useEffect } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { classroomApi } from '../../api/classroom';
import { attendanceApi } from '../../api/attendance';
import {
  AttendanceStatus,
  DailyAttendanceDto,
  AttendanceItemDto,
  SaveAttendanceRequest,
  MonthlySummaryDto,
  AbsentStudentDto,
} from '../../types';
import {
  CheckSquare,
  Calendar,
  Users,
  CheckCircle2,
  XCircle,
  AlertCircle,
  Clock,
  Save,
  Download,
  Printer,
  FileSpreadsheet,
  AlertTriangle,
  Lock,
  Sparkles,
  Phone,
  Search,
  User,
} from 'lucide-react';

export const AttendancePage: React.FC = () => {
  const queryClient = useQueryClient();

  const [activeTab, setActiveTab] = useState<'daily' | 'monthly' | 'absent'>('daily');

  // Daily State
  const [selectedClassId, setSelectedClassId] = useState<number | undefined>(undefined);
  const [attendanceDate, setAttendanceDate] = useState<string>(new Date().toISOString().split('T')[0]);
  const [attendanceItems, setAttendanceItems] = useState<AttendanceItemDto[]>([]);
  const [saveSuccessMsg, setSaveSuccessMsg] = useState<string | null>(null);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  // Monthly State
  const [monthlyClassId, setMonthlyClassId] = useState<number | undefined>(undefined);
  const [selectedYear, setSelectedYear] = useState<number>(new Date().getFullYear());
  const [selectedMonth, setSelectedMonth] = useState<number>(new Date().getMonth() + 1);

  // Absent List State
  const [absentStartDate, setAbsentStartDate] = useState<string>(new Date().toISOString().split('T')[0]);
  const [absentEndDate, setAbsentEndDate] = useState<string>(new Date().toISOString().split('T')[0]);
  const [absentClassId, setAbsentClassId] = useState<number | undefined>(undefined);

  // Fetch classes
  const { data: classesPage } = useQuery({
    queryKey: ['classes'],
    queryFn: () => classroomApi.getClasses({ size: 100 }),
  });
  const classes = classesPage?.content || [];

  // Set default class
  useEffect(() => {
    if (classes.length > 0 && !selectedClassId) {
      setSelectedClassId(classes[0].id);
      setMonthlyClassId(classes[0].id);
    }
  }, [classes, selectedClassId]);

  // Fetch Daily Attendance
  const {
    data: dailyData,
    isLoading: isDailyLoading,
    refetch: refetchDaily,
  } = useQuery({
    queryKey: ['attendanceDaily', selectedClassId, attendanceDate],
    queryFn: () => attendanceApi.getDailyAttendance(selectedClassId!, attendanceDate),
    enabled: !!selectedClassId && !!attendanceDate && activeTab === 'daily',
  });

  // Sync daily items from backend
  useEffect(() => {
    if (dailyData?.items) {
      setAttendanceItems(dailyData.items);
    }
  }, [dailyData]);

  // Fetch Monthly Summary
  const {
    data: monthlyData,
    isLoading: isMonthlyLoading,
    refetch: refetchMonthly,
  } = useQuery({
    queryKey: ['attendanceMonthly', monthlyClassId, selectedYear, selectedMonth],
    queryFn: () => attendanceApi.getMonthlySummary(monthlyClassId!, selectedYear, selectedMonth),
    enabled: !!monthlyClassId && activeTab === 'monthly',
  });

  // Fetch Absent List
  const {
    data: absentList = [],
    isLoading: isAbsentLoading,
    refetch: refetchAbsent,
  } = useQuery({
    queryKey: ['attendanceAbsent', absentStartDate, absentEndDate, absentClassId],
    queryFn: () => attendanceApi.getAbsentList(absentStartDate, absentEndDate, absentClassId),
    enabled: activeTab === 'absent',
  });

  // Save Attendance Mutation
  const saveMutation = useMutation({
    mutationFn: (req: SaveAttendanceRequest) => attendanceApi.saveAttendance(req),
    onSuccess: (data) => {
      setSaveSuccessMsg('បានរក្សាទុកវត្តមានដោយជោគជ័យ!');
      setErrorMsg(null);
      queryClient.invalidateQueries({ queryKey: ['attendanceDaily', selectedClassId, attendanceDate] });
      queryClient.invalidateQueries({ queryKey: ['attendanceMonthly'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      setTimeout(() => setSaveSuccessMsg(null), 3000);
    },
    onError: (err: any) => {
      const msg = err.response?.data?.messageKh || err.message || 'មានបញ្ហាក្នុងការរក្សាទុកវត្តមាន';
      setErrorMsg(msg);
      setSaveSuccessMsg(null);
    },
  });

  // Handlers for Daily
  const handleStatusChange = (enrollmentId: number, status: AttendanceStatus) => {
    setAttendanceItems((prev) =>
      prev.map((item) => (item.enrollmentId === enrollmentId ? { ...item, status } : item))
    );
  };

  const handleNoteChange = (enrollmentId: number, note: string) => {
    setAttendanceItems((prev) =>
      prev.map((item) => (item.enrollmentId === enrollmentId ? { ...item, note } : item))
    );
  };

  const handleAllPresent = () => {
    setAttendanceItems((prev) => prev.map((item) => ({ ...item, status: 'PRESENT' })));
  };

  const handleSaveAttendance = async () => {
    if (!selectedClassId || !attendanceDate) return;

    const payload: SaveAttendanceRequest = {
      classId: selectedClassId,
      attendanceDate,
      items: attendanceItems.map((i) => ({
        enrollmentId: i.enrollmentId,
        status: i.status,
        note: i.note,
      })),
    };

    await saveMutation.mutateAsync(payload);
  };

  const handleExportMonthly = async () => {
    if (!monthlyClassId) return;
    try {
      const blob = await attendanceApi.exportMonthlyToExcel(monthlyClassId, selectedYear, selectedMonth);
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `attendance_class_${monthlyClassId}_${selectedMonth}_${selectedYear}.xlsx`;
      document.body.appendChild(a);
      a.click();
      window.URL.revokeObjectURL(url);
      document.body.removeChild(a);
    } catch {
      alert('បរាជ័យក្នុងការនាំចេញ Excel');
    }
  };

  // Quick stats calculation from current local items
  const localPresent = attendanceItems.filter((i) => i.status === 'PRESENT').length;
  const localAbsent = attendanceItems.filter((i) => i.status === 'ABSENT').length;
  const localPermission = attendanceItems.filter((i) => i.status === 'PERMISSION').length;
  const localLate = attendanceItems.filter((i) => i.status === 'LATE').length;
  const localTotal = attendanceItems.length;
  const localPercentage =
    localTotal > 0 ? Math.round(((localPresent + localLate) / localTotal) * 1000) / 10 : 0;

  const isLocked = dailyData?.locked;

  return (
    <div className="space-y-6 pb-12">
      {/* Top Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-gray-900 flex items-center space-x-2">
            <CheckSquare className="w-7 h-7 text-indigo-600" />
            <span>គ្រប់គ្រងវត្តមានសិស្ស (Attendance Management)</span>
          </h1>
          <p className="text-sm text-gray-500 mt-1">
            កត់ត្រាវត្តមានប្រចាំថ្ងៃ របាយការណ៍សរុបប្រចាំខែ និងបញ្ជីសិស្សអវត្តមាន
          </p>
        </div>

        {/* Tab Switcher */}
        <div className="flex bg-gray-100 p-1 rounded-xl">
          <button
            onClick={() => setActiveTab('daily')}
            className={`px-4 py-2 rounded-lg text-sm font-semibold transition-all ${
              activeTab === 'daily'
                ? 'bg-white text-indigo-700 shadow-sm'
                : 'text-gray-600 hover:text-gray-900'
            }`}
          >
            កត់ត្រាវត្តមានប្រចាំថ្ងៃ
          </button>
          <button
            onClick={() => setActiveTab('monthly')}
            className={`px-4 py-2 rounded-lg text-sm font-semibold transition-all ${
              activeTab === 'monthly'
                ? 'bg-white text-indigo-700 shadow-sm'
                : 'text-gray-600 hover:text-gray-900'
            }`}
          >
            របាយការណ៍សរុបប្រចាំខែ
          </button>
          <button
            onClick={() => setActiveTab('absent')}
            className={`px-4 py-2 rounded-lg text-sm font-semibold transition-all ${
              activeTab === 'absent'
                ? 'bg-white text-indigo-700 shadow-sm'
                : 'text-gray-600 hover:text-gray-900'
            }`}
          >
            បញ្ជីសិស្សអវត្តមាន
          </button>
        </div>
      </div>

      {/* ========================================================================= */}
      {/* TAB 1: DAILY ATTENDANCE */}
      {/* ========================================================================= */}
      {activeTab === 'daily' && (
        <div className="space-y-4">
          {/* Controls & Filter Bar */}
          <div className="bg-white p-4 rounded-xl shadow-sm border border-gray-200 flex flex-wrap items-center justify-between gap-4">
            <div className="flex flex-wrap items-center gap-3">
              {/* Class Select */}
              <div>
                <label className="block text-xs font-semibold text-gray-600 mb-1">ថ្នាក់រៀន</label>
                <select
                  value={selectedClassId || ''}
                  onChange={(e) => setSelectedClassId(e.target.value ? Number(e.target.value) : undefined)}
                  className="px-3 py-2 border border-gray-300 rounded-lg text-sm font-medium focus:ring-2 focus:ring-indigo-500"
                >
                  {classes.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.name} ({c.academicYearName || ''})
                    </option>
                  ))}
                </select>
              </div>

              {/* Date Picker */}
              <div>
                <label className="block text-xs font-semibold text-gray-600 mb-1">កាលបរិច្ឆេទ</label>
                <input
                  type="date"
                  value={attendanceDate}
                  onChange={(e) => setAttendanceDate(e.target.value)}
                  className="px-3 py-2 border border-gray-300 rounded-lg text-sm font-medium focus:ring-2 focus:ring-indigo-500"
                />
              </div>
            </div>

            {/* Top Action Buttons */}
            <div className="flex items-center space-x-2">
              <button
                type="button"
                onClick={handleAllPresent}
                disabled={isLocked || attendanceItems.length === 0}
                className="inline-flex items-center space-x-1.5 px-3.5 py-2 bg-emerald-50 text-emerald-700 border border-emerald-200 rounded-lg text-sm font-semibold hover:bg-emerald-100 disabled:opacity-50 transition-colors shadow-sm"
              >
                <Sparkles className="w-4 h-4" />
                <span>វត្តមានទាំងអស់ (All Present)</span>
              </button>

              <button
                type="button"
                onClick={handleSaveAttendance}
                disabled={isLocked || saveMutation.isPending || attendanceItems.length === 0}
                className="inline-flex items-center space-x-1.5 px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-semibold hover:bg-indigo-700 disabled:opacity-50 transition-colors shadow-sm"
              >
                <Save className="w-4 h-4" />
                <span>{saveMutation.isPending ? 'កំពុងរក្សាទុក...' : 'រក្សាទុកវត្តមាន'}</span>
              </button>
            </div>
          </div>

          {/* Holiday Alert Banner */}
          {dailyData?.holidayWarning && (
            <div className="p-3 bg-amber-50 border border-amber-200 rounded-xl flex items-center space-x-2 text-amber-800 text-sm">
              <AlertTriangle className="w-5 h-5 flex-shrink-0 text-amber-600" />
              <span><b>សម្គាល់៖</b> {dailyData.holidayWarning}</span>
            </div>
          )}

          {/* Locked Notice */}
          {isLocked && (
            <div className="p-3 bg-rose-50 border border-rose-200 rounded-xl flex items-center space-x-2 text-rose-800 text-sm">
              <Lock className="w-5 h-5 flex-shrink-0 text-rose-600" />
              <span>
                វត្តមានកាលបរិច្ឆេទនេះត្រូវបានចាក់សោ (លើសពី ៣ ថ្ងៃ)។ គ្រូបង្រៀនមិនអាចកែប្រែបានឡើយ
                លើកលែងតែរដ្ឋបាលសិក្សា។
              </span>
            </div>
          )}

          {/* Feedback messages */}
          {errorMsg && (
            <div className="p-3 bg-red-50 border border-red-200 rounded-xl flex items-center space-x-2 text-red-700 text-sm">
              <AlertCircle className="w-5 h-5 flex-shrink-0" />
              <span>{errorMsg}</span>
            </div>
          )}

          {saveSuccessMsg && (
            <div className="p-3 bg-emerald-50 border border-emerald-200 rounded-xl flex items-center space-x-2 text-emerald-800 text-sm">
              <CheckCircle2 className="w-5 h-5 flex-shrink-0" />
              <span>{saveSuccessMsg}</span>
            </div>
          )}

          {/* Summary Stats Cards */}
          <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-6 gap-3">
            <div className="bg-white p-3 rounded-xl border border-gray-200 shadow-sm text-center">
              <div className="text-2xl font-bold text-gray-800">{localTotal}</div>
              <div className="text-xs text-gray-500 font-medium">សិស្សសរុប</div>
            </div>

            <div className="bg-emerald-50/70 p-3 rounded-xl border border-emerald-200 shadow-sm text-center">
              <div className="text-2xl font-bold text-emerald-700">{localPresent}</div>
              <div className="text-xs text-emerald-800 font-medium">វត្តមាន (Present)</div>
            </div>

            <div className="bg-rose-50/70 p-3 rounded-xl border border-rose-200 shadow-sm text-center">
              <div className="text-2xl font-bold text-rose-700">{localAbsent}</div>
              <div className="text-xs text-rose-800 font-medium">អវត្តមាន (Absent)</div>
            </div>

            <div className="bg-amber-50/70 p-3 rounded-xl border border-amber-200 shadow-sm text-center">
              <div className="text-2xl font-bold text-amber-700">{localPermission}</div>
              <div className="text-xs text-amber-800 font-medium">ច្បាប់ (Permission)</div>
            </div>

            <div className="bg-blue-50/70 p-3 rounded-xl border border-blue-200 shadow-sm text-center">
              <div className="text-2xl font-bold text-blue-700">{localLate}</div>
              <div className="text-xs text-blue-800 font-medium">យឺត (Late)</div>
            </div>

            <div className="bg-indigo-50/70 p-3 rounded-xl border border-indigo-200 shadow-sm text-center">
              <div className="text-2xl font-bold text-indigo-700">{localPercentage}%</div>
              <div className="text-xs text-indigo-800 font-medium">ភាគរយវត្តមាន</div>
            </div>
          </div>

          {/* Daily Table */}
          <div className="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden">
            <div className="overflow-x-auto">
              <table className="min-w-full divide-y divide-gray-200 text-sm">
                <thead className="bg-gray-50 font-semibold text-gray-700">
                  <tr>
                    <th className="px-4 py-3 text-center w-12">ល.រ</th>
                    <th className="px-4 py-3 text-left w-28">អត្តលេខ</th>
                    <th className="px-4 py-3 text-left">ឈ្មោះសិស្ស</th>
                    <th className="px-4 py-3 text-center w-20">ភេទ</th>
                    <th className="px-4 py-3 text-center w-72">ស្ថានភាពវត្តមាន</th>
                    <th className="px-4 py-3 text-left">កំណត់សម្គាល់ (មូលហេតុ)</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100 bg-white">
                  {isDailyLoading && (
                    <tr>
                      <td colSpan={6} className="px-4 py-12 text-center text-gray-500">
                        <div className="flex items-center justify-center space-x-2">
                          <div className="w-5 h-5 border-2 border-indigo-600 border-t-transparent rounded-full animate-spin" />
                          <span>កំពុងទាញយកបញ្ជីវត្តមានសិស្ស...</span>
                        </div>
                      </td>
                    </tr>
                  )}

                  {!isDailyLoading && attendanceItems.length === 0 && (
                    <tr>
                      <td colSpan={6} className="px-4 py-12 text-center text-gray-500">
                        <Users className="w-10 h-10 text-gray-300 mx-auto mb-2" />
                        <span>មិនមានសិស្សសកម្មក្នុងថ្នាក់នេះដើម្បីកត់ត្រាវត្តមានឡើយ</span>
                      </td>
                    </tr>
                  )}

                  {!isDailyLoading &&
                    attendanceItems.map((item, idx) => (
                      <tr key={item.enrollmentId} className="hover:bg-gray-50/60 transition-colors">
                        <td className="px-4 py-3 text-center text-gray-500">{idx + 1}</td>

                        <td className="px-4 py-3 font-mono font-bold text-indigo-700">
                          {item.studentCode}
                        </td>

                        <td className="px-4 py-3">
                          <div className="flex items-center space-x-3">
                            {item.photo ? (
                              <img
                                src={item.photo}
                                alt={item.studentNameKm}
                                className="w-8 h-10 object-cover rounded shadow-sm border border-gray-200"
                              />
                            ) : (
                              <div className="w-8 h-10 rounded bg-indigo-50 border border-indigo-100 flex items-center justify-center text-indigo-400">
                                <User className="w-4 h-4" />
                              </div>
                            )}
                            <div>
                              <div className="font-bold text-gray-900">{item.studentNameKm}</div>
                              {item.studentNameEn && (
                                <div className="text-xs text-gray-400">{item.studentNameEn}</div>
                              )}
                            </div>
                          </div>
                        </td>

                        <td className="px-4 py-3 text-center">
                          <span
                            className={`text-xs px-2 py-0.5 rounded-full font-medium ${
                              item.gender === 'MALE'
                                ? 'bg-blue-50 text-blue-700'
                                : 'bg-pink-50 text-pink-700'
                            }`}
                          >
                            {item.gender === 'MALE' ? 'ប្រុស' : 'ស្រី'}
                          </span>
                        </td>

                        {/* Status Toggle Buttons */}
                        <td className="px-4 py-3">
                          <div className="flex items-center justify-center space-x-1.5">
                            {/* Present */}
                            <button
                              type="button"
                              disabled={isLocked}
                              onClick={() => handleStatusChange(item.enrollmentId, 'PRESENT')}
                              className={`px-2.5 py-1 rounded-lg text-xs font-bold border transition-colors ${
                                item.status === 'PRESENT'
                                  ? 'bg-emerald-600 text-white border-emerald-600 shadow-sm'
                                  : 'bg-white text-gray-700 border-gray-300 hover:bg-gray-50'
                              }`}
                              title="វត្តមាន (Present)"
                            >
                              វត្តមាន
                            </button>

                            {/* Absent */}
                            <button
                              type="button"
                              disabled={isLocked}
                              onClick={() => handleStatusChange(item.enrollmentId, 'ABSENT')}
                              className={`px-2.5 py-1 rounded-lg text-xs font-bold border transition-colors ${
                                item.status === 'ABSENT'
                                  ? 'bg-rose-600 text-white border-rose-600 shadow-sm'
                                  : 'bg-white text-gray-700 border-gray-300 hover:bg-gray-50'
                              }`}
                              title="អវត្តមាន (Absent)"
                            >
                              អវត្តមាន
                            </button>

                            {/* Permission */}
                            <button
                              type="button"
                              disabled={isLocked}
                              onClick={() => handleStatusChange(item.enrollmentId, 'PERMISSION')}
                              className={`px-2.5 py-1 rounded-lg text-xs font-bold border transition-colors ${
                                item.status === 'PERMISSION'
                                  ? 'bg-amber-600 text-white border-amber-600 shadow-sm'
                                  : 'bg-white text-gray-700 border-gray-300 hover:bg-gray-50'
                              }`}
                              title="ច្បាប់ (Permission)"
                            >
                              ច្បាប់
                            </button>

                            {/* Late */}
                            <button
                              type="button"
                              disabled={isLocked}
                              onClick={() => handleStatusChange(item.enrollmentId, 'LATE')}
                              className={`px-2.5 py-1 rounded-lg text-xs font-bold border transition-colors ${
                                item.status === 'LATE'
                                  ? 'bg-blue-600 text-white border-blue-600 shadow-sm'
                                  : 'bg-white text-gray-700 border-gray-300 hover:bg-gray-50'
                              }`}
                              title="យឺត (Late)"
                            >
                              យឺត
                            </button>
                          </div>
                        </td>

                        {/* Note */}
                        <td className="px-4 py-3">
                          <input
                            type="text"
                            disabled={isLocked}
                            placeholder="មូលហេតុ (ឧ. ឈឺ, ធុរៈ...)"
                            value={item.note || ''}
                            onChange={(e) => handleNoteChange(item.enrollmentId, e.target.value)}
                            className="w-full px-2.5 py-1 text-xs border border-gray-300 rounded-md focus:ring-1 focus:ring-indigo-500"
                          />
                        </td>
                      </tr>
                    ))}
                </tbody>
              </table>
            </div>

            {/* Bottom Save Bar */}
            <div className="p-4 bg-gray-50 border-t border-gray-200 flex justify-end">
              <button
                type="button"
                onClick={handleSaveAttendance}
                disabled={isLocked || saveMutation.isPending || attendanceItems.length === 0}
                className="inline-flex items-center space-x-1.5 px-6 py-2 bg-indigo-600 text-white rounded-lg text-sm font-semibold hover:bg-indigo-700 disabled:opacity-50 transition-colors shadow-sm"
              >
                <Save className="w-4 h-4" />
                <span>{saveMutation.isPending ? 'កំពុងរក្សាទុក...' : 'រក្សាទុកវត្តមានទាំងអស់'}</span>
              </button>
            </div>
          </div>
        </div>
      )}

      {/* ========================================================================= */}
      {/* TAB 2: MONTHLY SUMMARY */}
      {/* ========================================================================= */}
      {activeTab === 'monthly' && (
        <div className="space-y-4">
          {/* Controls */}
          <div className="bg-white p-4 rounded-xl shadow-sm border border-gray-200 flex flex-wrap items-center justify-between gap-4">
            <div className="flex flex-wrap items-center gap-3">
              <div>
                <label className="block text-xs font-semibold text-gray-600 mb-1">ថ្នាក់រៀន</label>
                <select
                  value={monthlyClassId || ''}
                  onChange={(e) => setMonthlyClassId(e.target.value ? Number(e.target.value) : undefined)}
                  className="px-3 py-2 border border-gray-300 rounded-lg text-sm font-medium focus:ring-2 focus:ring-indigo-500"
                >
                  {classes.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.name}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-600 mb-1">ខែ</label>
                <select
                  value={selectedMonth}
                  onChange={(e) => setSelectedMonth(Number(e.target.value))}
                  className="px-3 py-2 border border-gray-300 rounded-lg text-sm font-medium focus:ring-2 focus:ring-indigo-500"
                >
                  {Array.from({ length: 12 }, (_, i) => i + 1).map((m) => (
                    <option key={m} value={m}>
                      ខែ {m}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-600 mb-1">ឆ្នាំ</label>
                <input
                  type="number"
                  value={selectedYear}
                  onChange={(e) => setSelectedYear(Number(e.target.value))}
                  className="w-24 px-3 py-2 border border-gray-300 rounded-lg text-sm font-medium focus:ring-2 focus:ring-indigo-500"
                />
              </div>
            </div>

            <div className="flex items-center space-x-2">
              <button
                type="button"
                onClick={handleExportMonthly}
                className="inline-flex items-center space-x-1.5 px-3.5 py-2 bg-emerald-600 text-white rounded-lg text-sm font-semibold hover:bg-emerald-700 transition-colors shadow-sm"
              >
                <Download className="w-4 h-4" />
                <span>នាំចេញ Excel</span>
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

          {/* Monthly Matrix Table */}
          <div className="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden">
            <div className="p-4 border-b border-gray-200 flex justify-between items-center bg-gray-50">
              <span className="font-bold text-gray-800">
                តារាងវត្តមានសិស្សប្រចាំខែ {selectedMonth}/{selectedYear} - {monthlyData?.className}
              </span>
              <span className="text-xs bg-indigo-100 text-indigo-800 px-2.5 py-1 rounded-full font-semibold">
                ថ្ងៃកត់ត្រាវត្តមានសរុប៖ {monthlyData?.recordedSchoolDays || 0} ថ្ងៃ
              </span>
            </div>

            <div className="overflow-x-auto">
              <table className="min-w-full divide-y divide-gray-200 text-xs">
                <thead className="bg-gray-50 text-gray-700">
                  <tr>
                    <th className="px-3 py-2 text-center sticky left-0 bg-gray-50 z-10 w-10">ល.រ</th>
                    <th className="px-3 py-2 text-left sticky left-10 bg-gray-50 z-10 w-24">អត្តលេខ</th>
                    <th className="px-3 py-2 text-left sticky left-34 bg-gray-50 z-10 w-36">ឈ្មោះសិស្ស</th>
                    <th className="px-2 py-2 text-center w-12">ភេទ</th>

                    {/* Days 1..totalDays */}
                    {Array.from({ length: monthlyData?.totalDaysInMonth || 31 }, (_, i) => i + 1).map((d) => (
                      <th key={d} className="px-1 py-2 text-center w-6 border-l border-gray-200 text-[10px]">
                        {d}
                      </th>
                    ))}

                    <th className="px-2 py-2 text-center bg-emerald-50 text-emerald-800 font-bold">វត្តមាន (P)</th>
                    <th className="px-2 py-2 text-center bg-rose-50 text-rose-800 font-bold">អវត្តមាន (A)</th>
                    <th className="px-2 py-2 text-center bg-amber-50 text-amber-800 font-bold">ច្បាប់ (C)</th>
                    <th className="px-2 py-2 text-center bg-blue-50 text-blue-800 font-bold">យឺត (L)</th>
                    <th className="px-3 py-2 text-center bg-indigo-50 text-indigo-900 font-bold">ភាគរយ (%)</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100 bg-white">
                  {isMonthlyLoading && (
                    <tr>
                      <td colSpan={40} className="px-4 py-12 text-center text-gray-500">
                        កំពុងទាញយកទិន្នន័យប្រចាំខែ...
                      </td>
                    </tr>
                  )}

                  {!isMonthlyLoading && (!monthlyData?.students || monthlyData.students.length === 0) && (
                    <tr>
                      <td colSpan={40} className="px-4 py-12 text-center text-gray-500">
                        មិនមានទិន្នន័យសិស្សក្នុងខែនេះឡើយ
                      </td>
                    </tr>
                  )}

                  {!isMonthlyLoading &&
                    monthlyData?.students.map((s, idx) => (
                      <tr key={s.enrollmentId} className="hover:bg-gray-50">
                        <td className="px-3 py-2 text-center sticky left-0 bg-white z-10">{idx + 1}</td>
                        <td className="px-3 py-2 font-mono font-bold text-indigo-700 sticky left-10 bg-white z-10">
                          {s.studentCode}
                        </td>
                        <td className="px-3 py-2 font-medium text-gray-900 sticky left-34 bg-white z-10 truncate max-w-[150px]">
                          {s.studentNameKm}
                        </td>
                        <td className="px-2 py-2 text-center">{s.gender === 'MALE' ? 'ប' : 'ស'}</td>

                        {/* Daily status cells */}
                        {Array.from({ length: monthlyData.totalDaysInMonth }, (_, i) => i + 1).map((d) => {
                          const status = s.dailyStatusMap[d];
                          let badge = null;
                          if (status === 'PRESENT') {
                            badge = <span className="text-[10px] text-emerald-600 font-bold">P</span>;
                          } else if (status === 'ABSENT') {
                            badge = <span className="text-[10px] text-rose-600 font-bold">A</span>;
                          } else if (status === 'PERMISSION') {
                            badge = <span className="text-[10px] text-amber-600 font-bold">C</span>;
                          } else if (status === 'LATE') {
                            badge = <span className="text-[10px] text-blue-600 font-bold">L</span>;
                          }

                          return (
                            <td key={d} className="px-1 py-1.5 text-center border-l border-gray-100">
                              {badge}
                            </td>
                          );
                        })}

                        <td className="px-2 py-2 text-center font-bold text-emerald-700 bg-emerald-50/40">
                          {s.presentCount}
                        </td>
                        <td className="px-2 py-2 text-center font-bold text-rose-700 bg-rose-50/40">
                          {s.absentCount}
                        </td>
                        <td className="px-2 py-2 text-center font-bold text-amber-700 bg-amber-50/40">
                          {s.permissionCount}
                        </td>
                        <td className="px-2 py-2 text-center font-bold text-blue-700 bg-blue-50/40">
                          {s.lateCount}
                        </td>
                        <td className="px-3 py-2 text-center font-bold text-indigo-700 bg-indigo-50/40">
                          {s.attendancePercentage}%
                        </td>
                      </tr>
                    ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {/* ========================================================================= */}
      {/* TAB 3: ABSENT LIST */}
      {/* ========================================================================= */}
      {activeTab === 'absent' && (
        <div className="space-y-4">
          {/* Controls */}
          <div className="bg-white p-4 rounded-xl shadow-sm border border-gray-200 flex flex-wrap items-center justify-between gap-4">
            <div className="flex flex-wrap items-center gap-3">
              <div>
                <label className="block text-xs font-semibold text-gray-600 mb-1">ពីថ្ងៃ</label>
                <input
                  type="date"
                  value={absentStartDate}
                  onChange={(e) => setAbsentStartDate(e.target.value)}
                  className="px-3 py-2 border border-gray-300 rounded-lg text-sm font-medium focus:ring-2 focus:ring-indigo-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-600 mb-1">ដល់ថ្ងៃ</label>
                <input
                  type="date"
                  value={absentEndDate}
                  onChange={(e) => setAbsentEndDate(e.target.value)}
                  className="px-3 py-2 border border-gray-300 rounded-lg text-sm font-medium focus:ring-2 focus:ring-indigo-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-600 mb-1">ថ្នាក់រៀន</label>
                <select
                  value={absentClassId || ''}
                  onChange={(e) => setAbsentClassId(e.target.value ? Number(e.target.value) : undefined)}
                  className="px-3 py-2 border border-gray-300 rounded-lg text-sm font-medium focus:ring-2 focus:ring-indigo-500"
                >
                  <option value="">-- ថ្នាក់រៀនទាំងអស់ --</option>
                  {classes.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.name}
                    </option>
                  ))}
                </select>
              </div>
            </div>

            <button
              type="button"
              onClick={() => refetchAbsent()}
              className="inline-flex items-center space-x-1.5 px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-semibold hover:bg-indigo-700 shadow-sm"
            >
              <Search className="w-4 h-4" />
              <span>ស្វែងរក</span>
            </button>
          </div>

          {/* Absent Table */}
          <div className="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden">
            <div className="overflow-x-auto">
              <table className="min-w-full divide-y divide-gray-200 text-sm">
                <thead className="bg-gray-50 font-semibold text-gray-700">
                  <tr>
                    <th className="px-4 py-3 text-center w-12">ល.រ</th>
                    <th className="px-4 py-3 text-center w-28">កាលបរិច្ឆេទ</th>
                    <th className="px-4 py-3 text-left w-28">អត្តលេខ</th>
                    <th className="px-4 py-3 text-left">ឈ្មោះសិស្ស</th>
                    <th className="px-4 py-3 text-left w-28">ថ្នាក់រៀន</th>
                    <th className="px-4 py-3 text-center w-28">ស្ថានភាព</th>
                    <th className="px-4 py-3 text-left">មូលហេតុ/កំណត់សម្គាល់</th>
                    <th className="px-4 py-3 text-left">អាណាព្យាបាល & លេខទូរស័ព្ទ</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100 bg-white">
                  {isAbsentLoading && (
                    <tr>
                      <td colSpan={8} className="px-4 py-12 text-center text-gray-500">
                        កំពុងទាញយកបញ្ជីសិស្សអវត្តមាន...
                      </td>
                    </tr>
                  )}

                  {!isAbsentLoading && absentList.length === 0 && (
                    <tr>
                      <td colSpan={8} className="px-4 py-12 text-center text-gray-500">
                        <CheckCircle2 className="w-10 h-10 text-emerald-400 mx-auto mb-2" />
                        <span>មិនមានសិស្សអវត្តមានក្នុងកាលបរិច្ឆេទនេះឡើយ (វត្តមាន ១០០%)</span>
                      </td>
                    </tr>
                  )}

                  {!isAbsentLoading &&
                    absentList.map((item, idx) => (
                      <tr key={item.attendanceId} className="hover:bg-gray-50">
                        <td className="px-4 py-3 text-center text-gray-500">{idx + 1}</td>
                        <td className="px-4 py-3 text-center font-medium text-gray-600">
                          {item.attendanceDate}
                        </td>
                        <td className="px-4 py-3 font-mono font-bold text-indigo-700">
                          {item.studentCode}
                        </td>
                        <td className="px-4 py-3 font-bold text-gray-900">
                          {item.studentNameKm}
                        </td>
                        <td className="px-4 py-3 font-medium text-gray-800">
                          {item.className}
                        </td>
                        <td className="px-4 py-3 text-center">
                          {item.status === 'ABSENT' && (
                            <span className="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-rose-100 text-rose-800">
                              អវត្តមាន
                            </span>
                          )}
                          {item.status === 'PERMISSION' && (
                            <span className="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-amber-100 text-amber-800">
                              ច្បាប់
                            </span>
                          )}
                          {item.status === 'LATE' && (
                            <span className="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-blue-100 text-blue-800">
                              យឺត
                            </span>
                          )}
                        </td>
                        <td className="px-4 py-3 text-gray-700 text-xs">
                          {item.note || '--'}
                        </td>
                        <td className="px-4 py-3">
                          {item.guardianName ? (
                            <div className="text-xs">
                              <span className="font-semibold text-gray-800">{item.guardianName}</span>
                              {item.guardianPhone && (
                                <div className="text-indigo-600 font-mono flex items-center space-x-1 mt-0.5">
                                  <Phone className="w-3 h-3" />
                                  <span>{item.guardianPhone}</span>
                                </div>
                              )}
                            </div>
                          ) : (
                            <span className="text-xs text-gray-400">--</span>
                          )}
                        </td>
                      </tr>
                    ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
