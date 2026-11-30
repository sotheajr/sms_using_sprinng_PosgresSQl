import React, { useState, useEffect } from 'react';
import { useAuth } from '../../context/AuthContext';
import { dashboardApi } from '../../api/dashboard';
import { academicYearsApi } from '../../api/academicYears';
import { branchesApi } from '../../api/branches';
import {
  ExecutiveDashboardDto,
  TeacherDashboardDto,
  CashierDashboardDto,
  AcademicYearDto,
  BranchDto,
} from '../../types';
import {
  Users,
  GraduationCap,
  School,
  CheckCircle2,
  TrendingUp,
  TrendingDown,
  DollarSign,
  AlertCircle,
  Trophy,
  Calendar,
  Clock,
  BookOpen,
  CreditCard,
  Building,
  RefreshCw,
  Eye,
  Award,
  ArrowRight,
  ShieldAlert,
} from 'lucide-react';
import { Link } from 'react-router-dom';

export const DashboardPage: React.FC = () => {
  const { user } = useAuth();

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // Filters
  const [branches, setBranches] = useState<BranchDto[]>([]);
  const [academicYears, setAcademicYears] = useState<AcademicYearDto[]>([]);
  const [selectedBranchId, setSelectedBranchId] = useState<number>(1);
  const [selectedYearId, setSelectedYearId] = useState<number | undefined>(undefined);

  // Active View ('EXECUTIVE' | 'TEACHER' | 'CASHIER')
  const [viewType, setViewType] = useState<'EXECUTIVE' | 'TEACHER' | 'CASHIER'>('EXECUTIVE');

  // Data states
  const [executiveData, setExecutiveData] = useState<ExecutiveDashboardDto | null>(null);
  const [teacherData, setTeacherData] = useState<TeacherDashboardDto | null>(null);
  const [cashierData, setCashierData] = useState<CashierDashboardDto | null>(null);

  const userRoles = user?.roles || [];
  const isSuperUser = userRoles.includes('DEVELOPER') || userRoles.includes('SCHOOL_DIRECTOR') || userRoles.includes('ACADEMIC_ADMIN');
  const isTeacher = userRoles.includes('TEACHER') && !isSuperUser;
  const isCashier = (userRoles.includes('CASHIER') || userRoles.includes('ACCOUNTANT')) && !isSuperUser;

  // Load Initial Options (Superuser only)
  useEffect(() => {
    if (isSuperUser) {
      Promise.all([
        branchesApi.searchBranches({ size: 100 }).then(res => res.content).catch(() => []),
        academicYearsApi.searchAcademicYears({ size: 100 }).then(res => res.content).catch(() => []),
      ]).then(([bList, yList]: [BranchDto[], AcademicYearDto[]]) => {
        setBranches(bList);
        setAcademicYears(yList);
        if (bList.length > 0) setSelectedBranchId(bList[0].id);
        const currYear = yList.find((y: AcademicYearDto) => y.isCurrent === 1) || yList[0];
        if (currYear) setSelectedYearId(currYear.id);
      });
    }
  }, [isSuperUser]);

  // Fetch Dashboard Data
  const loadDashboard = async () => {
    setLoading(true);
    setError(null);
    try {
      const summary = await dashboardApi.getSummary(selectedBranchId, selectedYearId);
      setViewType(summary.viewType);

      if (summary.viewType === 'EXECUTIVE') {
        setExecutiveData(summary.data as ExecutiveDashboardDto);
      } else if (summary.viewType === 'TEACHER') {
        setTeacherData(summary.data as TeacherDashboardDto);
      } else if (summary.viewType === 'CASHIER') {
        setCashierData(summary.data as CashierDashboardDto);
      }
    } catch (err: any) {
      console.error('Failed to load dashboard:', err);
      setError('មិនអាចទាញយកទិន្នន័យផ្ទាំងគ្រប់គ្រងបានទេ។ សូមព្យាយាមម្តងទៀត!');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadDashboard();
  }, [selectedBranchId, selectedYearId]);

  // View Switcher for Super Users (Director/Developer)
  const handleSwitchView = async (targetView: 'EXECUTIVE' | 'TEACHER' | 'CASHIER') => {
    setViewType(targetView);
    setLoading(true);
    try {
      if (targetView === 'EXECUTIVE') {
        const data = await dashboardApi.getExecutive(selectedBranchId, selectedYearId);
        setExecutiveData(data);
      } else if (targetView === 'TEACHER') {
        const data = await dashboardApi.getTeacher(selectedBranchId, selectedYearId);
        setTeacherData(data);
      } else if (targetView === 'CASHIER') {
        const data = await dashboardApi.getCashier(selectedBranchId);
        setCashierData(data);
      }
    } catch (err) {
      console.error('Failed to switch view:', err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="space-y-6">
      {/* Top Banner / Header */}
      <div className="bg-white rounded-2xl p-6 shadow-sm border border-slate-100 flex flex-col md:flex-row md:items-center md:justify-between gap-4">
        <div>
          <div className="flex items-center space-x-2">
            <h1 className="text-2xl font-bold text-slate-800">ផ្ទាំងគ្រប់គ្រង (Dashboard)</h1>
            <span className="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-indigo-50 text-indigo-700 border border-indigo-200">
              {viewType === 'EXECUTIVE' ? 'ទិដ្ឋភាពថ្នាក់ដឹកនាំ' : viewType === 'TEACHER' ? 'ទិដ្ឋភាពគ្រូបង្រៀន' : 'ទិដ្ឋភាពបេឡាធិការ'}
            </span>
          </div>
          <p className="text-slate-500 text-sm mt-1">
            សង្ខេបទិន្នន័យជាក់ស្តែង និងស្ថិតិប្រតិបត្តិការទូទៅក្នុងសាលារៀន
          </p>
        </div>

        {/* Filter Controls (Shown for Superuser) */}
        <div className="flex flex-wrap items-center gap-3">
          {isSuperUser && branches.length > 0 && (
            <div className="flex items-center space-x-1.5 bg-slate-50 border border-slate-200 rounded-xl px-3 py-1.5 text-xs text-slate-700">
              <Building className="w-3.5 h-3.5 text-slate-400" />
              <select
                value={selectedBranchId}
                onChange={(e) => setSelectedBranchId(Number(e.target.value))}
                className="bg-transparent focus:outline-none font-medium cursor-pointer"
              >
                {branches.map((b) => (
                  <option key={b.id} value={b.id}>
                    {b.nameKm}
                  </option>
                ))}
              </select>
            </div>
          )}

          {isSuperUser && academicYears.length > 0 && (
            <div className="flex items-center space-x-1.5 bg-slate-50 border border-slate-200 rounded-xl px-3 py-1.5 text-xs text-slate-700">
              <Calendar className="w-3.5 h-3.5 text-slate-400" />
              <select
                value={selectedYearId || ''}
                onChange={(e) => setSelectedYearId(e.target.value ? Number(e.target.value) : undefined)}
                className="bg-transparent focus:outline-none font-medium cursor-pointer"
              >
                {academicYears.map((y) => (
                  <option key={y.id} value={y.id}>
                    {y.name} {y.isCurrent === 1 ? '(បច្ចុប្បន្ន)' : ''}
                  </option>
                ))}
              </select>
            </div>
          )}

          {/* Refresh Button */}
          <button
            onClick={loadDashboard}
            disabled={loading}
            className="p-2 rounded-xl border border-slate-200 hover:bg-slate-50 text-slate-600 transition-colors"
            title="ផ្ទុកឡើងវិញ"
          >
            <RefreshCw className={`w-4 h-4 ${loading ? 'animate-spin text-indigo-600' : ''}`} />
          </button>
        </div>
      </div>

      {/* Role View Switcher for Directors / Developers */}
      {isSuperUser && (
        <div className="flex items-center space-x-2 bg-slate-100 p-1.5 rounded-xl text-xs font-medium w-fit border border-slate-200">
          <span className="text-slate-500 px-2 flex items-center">
            <Eye className="w-3.5 h-3.5 mr-1" /> មើលជាទម្រង់៖
          </span>
          <button
            onClick={() => handleSwitchView('EXECUTIVE')}
            className={`px-3 py-1.5 rounded-lg transition-all ${
              viewType === 'EXECUTIVE'
                ? 'bg-white text-indigo-700 font-semibold shadow-sm'
                : 'text-slate-600 hover:text-slate-900'
            }`}
          >
            ថ្នាក់ដឹកនាំ (Executive)
          </button>
          <button
            onClick={() => handleSwitchView('TEACHER')}
            className={`px-3 py-1.5 rounded-lg transition-all ${
              viewType === 'TEACHER'
                ? 'bg-white text-indigo-700 font-semibold shadow-sm'
                : 'text-slate-600 hover:text-slate-900'
            }`}
          >
            គ្រូបង្រៀន (Teacher)
          </button>
          <button
            onClick={() => handleSwitchView('CASHIER')}
            className={`px-3 py-1.5 rounded-lg transition-all ${
              viewType === 'CASHIER'
                ? 'bg-white text-indigo-700 font-semibold shadow-sm'
                : 'text-slate-600 hover:text-slate-900'
            }`}
          >
            បេឡាធិការ (Cashier)
          </button>
        </div>
      )}

      {/* Error Alert */}
      {error && (
        <div className="p-4 bg-rose-50 border border-rose-200 rounded-xl text-rose-700 text-sm flex items-center space-x-2">
          <AlertCircle className="w-5 h-5 flex-shrink-0" />
          <span>{error}</span>
        </div>
      )}

      {/* Loading Skeleton */}
      {loading && !executiveData && !teacherData && !cashierData && (
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4 animate-pulse">
          {[1, 2, 3, 4].map((i) => (
            <div key={i} className="h-32 bg-slate-200 rounded-2xl"></div>
          ))}
        </div>
      )}

      {/* ======================================================== */}
      {/* 1. EXECUTIVE VIEW (SCHOOL_DIRECTOR, DEVELOPER, ACADEMIC) */}
      {/* ======================================================== */}
      {viewType === 'EXECUTIVE' && executiveData && (
        <div className="space-y-6">
          {/* Top 4 Stat Cards */}
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
            {/* Card 1: Total Students */}
            <div className="bg-white rounded-2xl p-5 border border-slate-100 shadow-sm relative overflow-hidden group hover:shadow-md transition-shadow">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-xs font-semibold uppercase tracking-wider text-slate-400">សិស្សសកម្មសរុប</p>
                  <p className="text-3xl font-extrabold text-slate-800 mt-2">{executiveData.totalStudents}</p>
                  <p className="text-[11px] text-slate-400 mt-1">សិស្សចុះឈ្មោះក្នុងឆ្នាំសិក្សា</p>
                </div>
                <div className="w-12 h-12 rounded-xl bg-blue-50 text-blue-600 flex items-center justify-center">
                  <GraduationCap className="w-6 h-6" />
                </div>
              </div>
              <div className="absolute bottom-0 left-0 right-0 h-1 bg-blue-500"></div>
            </div>

            {/* Card 2: Total Staff */}
            <div className="bg-white rounded-2xl p-5 border border-slate-100 shadow-sm relative overflow-hidden group hover:shadow-md transition-shadow">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-xs font-semibold uppercase tracking-wider text-slate-400">បុគ្គលិក & គ្រូ</p>
                  <p className="text-3xl font-extrabold text-slate-800 mt-2">{executiveData.totalStaff}</p>
                  <p className="text-[11px] text-slate-400 mt-1">បុគ្គលិកកំពុងបំពេញការងារ</p>
                </div>
                <div className="w-12 h-12 rounded-xl bg-purple-50 text-purple-600 flex items-center justify-center">
                  <Users className="w-6 h-6" />
                </div>
              </div>
              <div className="absolute bottom-0 left-0 right-0 h-1 bg-purple-500"></div>
            </div>

            {/* Card 3: Total Classes */}
            <div className="bg-white rounded-2xl p-5 border border-slate-100 shadow-sm relative overflow-hidden group hover:shadow-md transition-shadow">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-xs font-semibold uppercase tracking-wider text-slate-400">ថ្នាក់រៀនសកម្ម</p>
                  <p className="text-3xl font-extrabold text-slate-800 mt-2">{executiveData.totalClasses}</p>
                  <p className="text-[11px] text-slate-400 mt-1">ថ្នាក់រៀនបើកដំណើរការ</p>
                </div>
                <div className="w-12 h-12 rounded-xl bg-amber-50 text-amber-600 flex items-center justify-center">
                  <School className="w-6 h-6" />
                </div>
              </div>
              <div className="absolute bottom-0 left-0 right-0 h-1 bg-amber-500"></div>
            </div>

            {/* Card 4: Today Attendance */}
            <div className="bg-white rounded-2xl p-5 border border-slate-100 shadow-sm relative overflow-hidden group hover:shadow-md transition-shadow">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-xs font-semibold uppercase tracking-wider text-slate-400">វត្តមានថ្ងៃនេះ</p>
                  <p className="text-3xl font-extrabold text-slate-800 mt-2">
                    {executiveData.todayAttendancePercentage}%
                  </p>
                  <p className="text-[11px] text-slate-400 mt-1">
                    វត្តមាន {executiveData.todayPresentCount} | យឺត {executiveData.todayLateCount} | អវត្តមាន {executiveData.todayAbsentCount}
                  </p>
                </div>
                <div className="w-12 h-12 rounded-xl bg-emerald-50 text-emerald-600 flex items-center justify-center">
                  <CheckCircle2 className="w-6 h-6" />
                </div>
              </div>
              <div className="absolute bottom-0 left-0 right-0 h-1 bg-emerald-500"></div>
            </div>
          </div>

          {/* Row 2: Financial Overview & Unpaid Invoices */}
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
            {/* Income vs Expense Card (2 cols) */}
            <div className="lg:col-span-2 bg-white rounded-2xl p-6 border border-slate-100 shadow-sm">
              <div className="flex items-center justify-between mb-4">
                <div>
                  <h3 className="font-bold text-slate-800 text-base">ចំណូល និងចំណាយប្រចាំខែនេះ</h3>
                  <p className="text-xs text-slate-400 mt-0.5">ការទូទាត់ថ្លៃសិក្សា & ការលក់ POS ធៀបនឹងចំណាយសាលា</p>
                </div>
                <Link
                  to="/finance/reports"
                  className="text-xs font-semibold text-indigo-600 hover:text-indigo-800 flex items-center"
                >
                  របាយការណ៍លម្អិត <ArrowRight className="w-3.5 h-3.5 ml-1" />
                </Link>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 mb-5">
                <div className="p-4 rounded-xl bg-emerald-50/60 border border-emerald-100">
                  <div className="flex items-center space-x-1.5 text-emerald-700 text-xs font-semibold mb-1">
                    <TrendingUp className="w-4 h-4" />
                    <span>ចំណូលសរុប (Income)</span>
                  </div>
                  <p className="text-2xl font-bold text-emerald-800">${executiveData.thisMonthIncome.toFixed(2)}</p>
                </div>

                <div className="p-4 rounded-xl bg-rose-50/60 border border-rose-100">
                  <div className="flex items-center space-x-1.5 text-rose-700 text-xs font-semibold mb-1">
                    <TrendingDown className="w-4 h-4" />
                    <span>ចំណាយសរុប (Expense)</span>
                  </div>
                  <p className="text-2xl font-bold text-rose-800">${executiveData.thisMonthExpense.toFixed(2)}</p>
                </div>

                <div className="p-4 rounded-xl bg-indigo-50/60 border border-indigo-100">
                  <div className="flex items-center space-x-1.5 text-indigo-700 text-xs font-semibold mb-1">
                    <DollarSign className="w-4 h-4" />
                    <span>ប្រាក់ចំណេញសុទ្ធ (Net)</span>
                  </div>
                  <p className={`text-2xl font-bold ${executiveData.thisMonthNetProfit >= 0 ? 'text-indigo-900' : 'text-rose-700'}`}>
                    ${executiveData.thisMonthNetProfit.toFixed(2)}
                  </p>
                </div>
              </div>

              {/* Progress bar visually representing income vs expense */}
              <div>
                <div className="flex justify-between text-xs text-slate-500 mb-1">
                  <span>សមាមាត្រ ចំណូល / ចំណាយ</span>
                  <span>
                    ចំណេញសុទ្ធ: ${(executiveData.thisMonthNetProfit).toFixed(2)}
                  </span>
                </div>
                <div className="w-full h-3 bg-slate-100 rounded-full overflow-hidden flex">
                  {executiveData.thisMonthIncome > 0 && (
                    <div
                      className="bg-emerald-500 h-full transition-all"
                      style={{
                        width: `${Math.min(
                          100,
                          (executiveData.thisMonthIncome /
                            (executiveData.thisMonthIncome + executiveData.thisMonthExpense || 1)) *
                            100
                        )}%`,
                      }}
                      title="ចំណូល"
                    ></div>
                  )}
                  {executiveData.thisMonthExpense > 0 && (
                    <div
                      className="bg-rose-400 h-full transition-all"
                      style={{
                        width: `${Math.min(
                          100,
                          (executiveData.thisMonthExpense /
                            (executiveData.thisMonthIncome + executiveData.thisMonthExpense || 1)) *
                            100
                        )}%`,
                      }}
                      title="ចំណាយ"
                    ></div>
                  )}
                </div>
              </div>
            </div>

            {/* Unpaid Invoices Summary Card (1 col) */}
            <div className="bg-white rounded-2xl p-6 border border-slate-100 shadow-sm flex flex-col justify-between">
              <div>
                <div className="flex items-center justify-between mb-4">
                  <div className="flex items-center space-x-2 text-amber-600 font-bold">
                    <AlertCircle className="w-5 h-5" />
                    <span>វិក្កយបត្រមិនទាន់បង់</span>
                  </div>
                  <span className="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-amber-50 text-amber-700 border border-amber-200">
                    {executiveData.unpaidInvoiceCount} វិក្កយបត្រ
                  </span>
                </div>
                <p className="text-xs text-slate-500 mb-4">
                  ចំនួនសិស្សដែលនៅជំពាក់ថ្លៃសិក្សា ឬថ្លៃសេវាកម្មផ្សេងៗ
                </p>
                <div className="p-4 bg-amber-50/50 rounded-xl border border-amber-100 text-center">
                  <p className="text-xs text-amber-700 font-medium">ទឹកប្រាក់នៅសល់សរុប (Unpaid Amount)</p>
                  <p className="text-3xl font-extrabold text-amber-900 mt-1">
                    ${executiveData.unpaidInvoiceAmount.toFixed(2)}
                  </p>
                </div>
              </div>

              <Link
                to="/finance/payments"
                className="mt-4 w-full py-2.5 px-4 bg-amber-600 hover:bg-amber-700 text-white font-medium text-xs rounded-xl text-center shadow-sm transition-colors flex items-center justify-center space-x-1"
              >
                <span>ទៅកាន់ផ្ទាំងបង់ប្រាក់ & តាមដាន</span>
                <ArrowRight className="w-4 h-4" />
              </Link>
            </div>
          </div>

          {/* Row 3: Students per Level & Honor Roll Highlights */}
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            {/* Left: Students per Edu Level */}
            <div className="bg-white rounded-2xl p-6 border border-slate-100 shadow-sm">
              <div className="flex items-center justify-between mb-4">
                <div>
                  <h3 className="font-bold text-slate-800 text-base">ការបែងចែកសិស្សតាមកម្រិតសិក្សា</h3>
                  <p className="text-xs text-slate-400 mt-0.5">ចំនួនសិស្សសកម្មតាមកម្រិតនីមួយៗ</p>
                </div>
                <BookOpen className="w-5 h-5 text-indigo-500" />
              </div>

              {executiveData.studentsPerLevel.length === 0 ? (
                <div className="py-8 text-center text-slate-400 text-xs">មិនទាន់មានទិន្នន័យកម្រិតសិក្សាទេ</div>
              ) : (
                <div className="space-y-3.5">
                  {executiveData.studentsPerLevel.map((lvl) => {
                    const pct = executiveData.totalStudents > 0
                      ? Math.round((lvl.studentCount / executiveData.totalStudents) * 100)
                      : 0;
                    return (
                      <div key={lvl.levelId} className="space-y-1">
                        <div className="flex justify-between text-xs">
                          <span className="font-semibold text-slate-700">{lvl.levelNameKm}</span>
                          <span className="text-slate-500">
                            {lvl.studentCount} នាក់ ({pct}%)
                          </span>
                        </div>
                        <div className="w-full h-2.5 bg-slate-100 rounded-full overflow-hidden">
                          <div
                            className="bg-indigo-600 h-full rounded-full transition-all"
                            style={{ width: `${pct}%` }}
                          ></div>
                        </div>
                      </div>
                    );
                  })}
                </div>
              )}
            </div>

            {/* Right: Honor Roll Highlights */}
            <div className="bg-white rounded-2xl p-6 border border-slate-100 shadow-sm">
              <div className="flex items-center justify-between mb-4">
                <div className="flex items-center space-x-2">
                  <div className="p-2 rounded-xl bg-amber-50 text-amber-600">
                    <Trophy className="w-5 h-5" />
                  </div>
                  <div>
                    <h3 className="font-bold text-slate-800 text-base">តារាងកិត្តិយស - សិស្សពូកែ</h3>
                    <p className="text-xs text-slate-400 mt-0.5">សិស្សមានពិន្ទុមធ្យមភាគខ្ពស់ជាងគេ</p>
                  </div>
                </div>
                <Link
                  to="/classroom/scores"
                  className="text-xs font-semibold text-indigo-600 hover:text-indigo-800 flex items-center"
                >
                  មើលទាំងអស់ <ArrowRight className="w-3.5 h-3.5 ml-1" />
                </Link>
              </div>

              {executiveData.honorRollHighlights.length === 0 ? (
                <div className="py-8 text-center text-slate-400 text-xs">
                  មិនទាន់មានការគណនាចំណាត់ថ្នាក់ពិន្ទុសិស្សនៅឡើយទេ
                </div>
              ) : (
                <div className="divide-y divide-slate-100">
                  {executiveData.honorRollHighlights.map((student, idx) => (
                    <div key={`${student.studentId}-${idx}`} className="py-2.5 flex items-center justify-between text-xs">
                      <div className="flex items-center space-x-3">
                        <span
                          className={`w-6 h-6 rounded-full flex items-center justify-center font-bold text-xs ${
                            idx === 0
                              ? 'bg-amber-400 text-amber-900 shadow-sm'
                              : idx === 1
                              ? 'bg-slate-300 text-slate-800'
                              : idx === 2
                              ? 'bg-amber-700 text-amber-50'
                              : 'bg-slate-100 text-slate-600'
                          }`}
                        >
                          {student.rankPosition}
                        </span>
                        <div>
                          <p className="font-semibold text-slate-800">{student.studentNameKm}</p>
                          <p className="text-[11px] text-slate-400">
                            {student.studentCode} • {student.className || 'គ្មានថ្នាក់'}
                          </p>
                        </div>
                      </div>
                      <div className="text-right">
                        <span className="font-bold text-indigo-700 text-sm">
                          {student.averageScore != null ? Number(student.averageScore).toFixed(2) : '0.00'}
                        </span>
                        <p className="text-[10px] text-slate-400">ពិន្ទុមធ្យម</p>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>

          {/* Row 4: Upcoming Events */}
          <div className="bg-white rounded-2xl p-6 border border-slate-100 shadow-sm">
            <div className="flex items-center justify-between mb-4">
              <div className="flex items-center space-x-2">
                <Calendar className="w-5 h-5 text-indigo-600" />
                <h3 className="font-bold text-slate-800 text-base">ព្រឹត្តិការណ៍ និងកាលវិភាគជិតមកដល់</h3>
              </div>
              <Link
                to="/calendar"
                className="text-xs font-semibold text-indigo-600 hover:text-indigo-800 flex items-center"
              >
                ប្រតិទិនពេញលេញ <ArrowRight className="w-3.5 h-3.5 ml-1" />
              </Link>
            </div>

            {executiveData.upcomingEvents.length === 0 ? (
              <div className="py-6 text-center text-slate-400 text-xs">គ្មានព្រឹត្តិការណ៍ជិតមកដល់ទេ</div>
            ) : (
              <div className="grid grid-cols-1 md:grid-cols-3 lg:grid-cols-5 gap-3">
                {executiveData.upcomingEvents.map((ev, idx) => (
                  <div
                    key={`${ev.id}-${idx}`}
                    className="p-3.5 rounded-xl border border-slate-100 bg-slate-50/50 hover:bg-slate-50 transition-colors"
                  >
                    <span
                      className={`inline-block px-2 py-0.5 rounded text-[10px] font-bold uppercase mb-2 ${
                        ev.type === 'HOLIDAY'
                          ? 'bg-rose-100 text-rose-700'
                          : ev.type === 'EXAM'
                          ? 'bg-amber-100 text-amber-700'
                          : 'bg-indigo-100 text-indigo-700'
                      }`}
                    >
                      {ev.type === 'HOLIDAY' ? 'ឈប់សម្រាក' : ev.type === 'EXAM' ? 'ប្រឡង' : 'ព្រឹត្តិការណ៍'}
                    </span>
                    <h4 className="font-bold text-slate-800 text-xs line-clamp-1">{ev.title}</h4>
                    <p className="text-[11px] text-slate-500 mt-1 flex items-center">
                      <Clock className="w-3 h-3 mr-1 text-slate-400" />
                      {ev.startDate}
                    </p>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      )}

      {/* ======================================================== */}
      {/* 2. TEACHER VIEW                                          */}
      {/* ======================================================== */}
      {viewType === 'TEACHER' && teacherData && (
        <div className="space-y-6">
          {/* Welcome Teacher Banner */}
          <div className="bg-gradient-to-r from-indigo-700 to-indigo-900 rounded-2xl p-6 text-white shadow-md flex flex-col md:flex-row md:items-center md:justify-between gap-4">
            <div>
              <p className="text-xs uppercase tracking-wider text-indigo-200 font-semibold">សូមស្វាគមន៍លោកគ្រូ/អ្នកគ្រូ</p>
              <h2 className="text-2xl font-extrabold mt-1">{teacherData.teacherName || user?.fullNameKh}</h2>
              <p className="text-xs text-indigo-200 mt-1">
                អត្តលេខគ្រូ៖ {teacherData.teacherStaffId ? `STF-${teacherData.teacherStaffId}` : 'មិនមាន'}
              </p>
            </div>
            <div className="flex items-center space-x-3">
              <Link
                to="/classroom/attendance"
                className="px-4 py-2 bg-white text-indigo-900 rounded-xl text-xs font-bold hover:bg-indigo-50 transition-colors shadow-sm"
              >
                ចុះវត្តមានថ្ងៃនេះ
              </Link>
              <Link
                to="/classroom/scores"
                className="px-4 py-2 bg-indigo-800/80 hover:bg-indigo-800 border border-indigo-600 rounded-xl text-xs font-semibold transition-colors"
              >
                បញ្ចូលពិន្ទុ
              </Link>
            </div>
          </div>

          {/* Teacher Stat Cards */}
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
            <div className="bg-white rounded-2xl p-5 border border-slate-100 shadow-sm flex items-center justify-between">
              <div>
                <p className="text-xs font-semibold text-slate-400">ថ្នាក់រៀនរបស់ខ្ញុំ</p>
                <p className="text-3xl font-extrabold text-slate-800 mt-1">{teacherData.myClassesCount}</p>
                <p className="text-[11px] text-slate-400 mt-0.5">ថ្នាក់បន្ទុក និងថ្នាក់បង្រៀន</p>
              </div>
              <div className="w-12 h-12 rounded-xl bg-blue-50 text-blue-600 flex items-center justify-center">
                <School className="w-6 h-6" />
              </div>
            </div>

            <div className="bg-white rounded-2xl p-5 border border-slate-100 shadow-sm flex items-center justify-between">
              <div>
                <p className="text-xs font-semibold text-slate-400">សិស្សសរុបក្នុងបន្ទុក</p>
                <p className="text-3xl font-extrabold text-slate-800 mt-1">{teacherData.myStudentsCount}</p>
                <p className="text-[11px] text-slate-400 mt-0.5">សិស្សទាំងអស់ក្នុងថ្នាក់</p>
              </div>
              <div className="w-12 h-12 rounded-xl bg-purple-50 text-purple-600 flex items-center justify-center">
                <Users className="w-6 h-6" />
              </div>
            </div>

            <div className="bg-white rounded-2xl p-5 border border-slate-100 shadow-sm flex items-center justify-between">
              <div>
                <p className="text-xs font-semibold text-slate-400">វត្តមានសិស្សថ្ងៃនេះ %</p>
                <p className="text-3xl font-extrabold text-slate-800 mt-1">
                  {teacherData.myClassesTodayAttendancePercentage}%
                </p>
                <p className="text-[11px] text-slate-400 mt-0.5">ភាគរយវត្តមានក្នុងថ្នាក់ខ្ញុំ</p>
              </div>
              <div className="w-12 h-12 rounded-xl bg-emerald-50 text-emerald-600 flex items-center justify-center">
                <CheckCircle2 className="w-6 h-6" />
              </div>
            </div>
          </div>

          {/* Timetable & My Classes */}
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            {/* Left: Today Timetable */}
            <div className="bg-white rounded-2xl p-6 border border-slate-100 shadow-sm">
              <div className="flex items-center justify-between mb-4">
                <div className="flex items-center space-x-2">
                  <Clock className="w-5 h-5 text-indigo-600" />
                  <h3 className="font-bold text-slate-800 text-base">កាលវិភាគបង្រៀនថ្ងៃនេះ</h3>
                </div>
                <Link
                  to="/classroom/timetable"
                  className="text-xs font-semibold text-indigo-600 hover:text-indigo-800 flex items-center"
                >
                  កាលវិភាគពេញ <ArrowRight className="w-3.5 h-3.5 ml-1" />
                </Link>
              </div>

              {teacherData.todayTimetable.length === 0 ? (
                <div className="py-12 text-center text-slate-400 text-xs">
                  <Clock className="w-8 h-8 mx-auto mb-2 text-slate-300" />
                  មិនមានម៉ោងបង្រៀននៅថ្ងៃនេះទេ
                </div>
              ) : (
                <div className="space-y-3">
                  {teacherData.todayTimetable.map((slot, idx) => (
                    <div
                      key={idx}
                      className="p-3.5 rounded-xl border border-slate-100 bg-slate-50 flex items-center justify-between text-xs"
                    >
                      <div className="flex items-center space-x-3">
                        <span className="w-8 h-8 rounded-lg bg-indigo-600 text-white font-bold flex items-center justify-center">
                          P{slot.periodNumber}
                        </span>
                        <div>
                          <p className="font-bold text-slate-800">{slot.subjectName || 'មុខវិជ្ជា'}</p>
                          <p className="text-[11px] text-slate-400">
                            {slot.className} • បន្ទប់ {slot.roomName || 'ទូទៅ'}
                          </p>
                        </div>
                      </div>
                      <div className="text-right text-slate-500 font-medium">
                        {slot.startTime} - {slot.endTime}
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>

            {/* Right: My Classes */}
            <div className="bg-white rounded-2xl p-6 border border-slate-100 shadow-sm">
              <div className="flex items-center justify-between mb-4">
                <div className="flex items-center space-x-2">
                  <School className="w-5 h-5 text-indigo-600" />
                  <h3 className="font-bold text-slate-800 text-base">ថ្នាក់រៀនរបស់ខ្ញុំ</h3>
                </div>
              </div>

              {teacherData.myClasses.length === 0 ? (
                <div className="py-12 text-center text-slate-400 text-xs">មិនទាន់ត្រូវបានចាត់តាំងថ្នាក់រៀនទេ</div>
              ) : (
                <div className="space-y-3">
                  {teacherData.myClasses.map((cls) => (
                    <div
                      key={cls.classId}
                      className="p-3.5 rounded-xl border border-slate-100 bg-white hover:bg-slate-50/50 transition-colors flex items-center justify-between text-xs"
                    >
                      <div>
                        <div className="flex items-center space-x-2">
                          <span className="font-bold text-slate-800 text-sm">{cls.className}</span>
                          {cls.homeroom && (
                            <span className="px-2 py-0.5 rounded-md text-[10px] font-bold bg-purple-100 text-purple-700">
                              គ្រូបន្ទុកថ្នាក់
                            </span>
                          )}
                        </div>
                        <p className="text-[11px] text-slate-400 mt-0.5">
                          {cls.gradeName} • {cls.roomName || 'បន្ទប់ទូទៅ'} • វេន {cls.shift === 'MORNING' ? 'ព្រឹក' : 'រសៀល'}
                        </p>
                      </div>
                      <div className="text-right">
                        <span className="font-bold text-slate-700 text-sm">{cls.studentCount}</span>
                        <p className="text-[10px] text-slate-400">សិស្ស</p>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        </div>
      )}

      {/* ======================================================== */}
      {/* 3. CASHIER VIEW (CASHIER, ACCOUNTANT)                    */}
      {/* ======================================================== */}
      {viewType === 'CASHIER' && cashierData && (
        <div className="space-y-6">
          {/* Top 4 Collection Cards */}
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
            <div className="bg-white rounded-2xl p-5 border border-slate-100 shadow-sm relative overflow-hidden">
              <p className="text-xs font-semibold text-slate-400 uppercase">ការប្រមូលប្រាក់ថ្ងៃនេះសរុប</p>
              <p className="text-3xl font-extrabold text-emerald-700 mt-2">
                ${cashierData.todayCollectionTotal.toFixed(2)}
              </p>
              <p className="text-[11px] text-slate-400 mt-1">{cashierData.todayTransactionCount} ប្រតិបត្តិការថ្ងៃនេះ</p>
              <div className="absolute bottom-0 left-0 right-0 h-1 bg-emerald-500"></div>
            </div>

            <div className="bg-white rounded-2xl p-5 border border-slate-100 shadow-sm relative overflow-hidden">
              <p className="text-xs font-semibold text-slate-400 uppercase">ប្រាក់សុទ្ធ (Cash)</p>
              <p className="text-3xl font-extrabold text-slate-800 mt-2">
                ${cashierData.todayCashAmount.toFixed(2)}
              </p>
              <p className="text-[11px] text-slate-400 mt-1">ប្រាក់សុទ្ធក្នុងប្រអប់</p>
              <div className="absolute bottom-0 left-0 right-0 h-1 bg-blue-500"></div>
            </div>

            <div className="bg-white rounded-2xl p-5 border border-slate-100 shadow-sm relative overflow-hidden">
              <p className="text-xs font-semibold text-slate-400 uppercase">ផ្ទេរធនាគារ (Bank Transfer)</p>
              <p className="text-3xl font-extrabold text-slate-800 mt-2">
                ${cashierData.todayBankAmount.toFixed(2)}
              </p>
              <p className="text-[11px] text-slate-400 mt-1">ផ្ទេរចូលគណនីធនាគារ</p>
              <div className="absolute bottom-0 left-0 right-0 h-1 bg-purple-500"></div>
            </div>

            <div className="bg-white rounded-2xl p-5 border border-slate-100 shadow-sm relative overflow-hidden">
              <p className="text-xs font-semibold text-slate-400 uppercase">ស្កេន KHQR / QR</p>
              <p className="text-3xl font-extrabold text-slate-800 mt-2">
                ${cashierData.todayQrAmount.toFixed(2)}
              </p>
              <p className="text-[11px] text-slate-400 mt-1">ទូទាត់តាមរយៈ QR Code</p>
              <div className="absolute bottom-0 left-0 right-0 h-1 bg-rose-500"></div>
            </div>
          </div>

          {/* Unpaid Invoices Alert Card */}
          <div className="bg-amber-50/60 rounded-2xl p-6 border border-amber-200 flex flex-col md:flex-row md:items-center md:justify-between gap-4">
            <div className="flex items-start space-x-3">
              <AlertCircle className="w-6 h-6 text-amber-600 flex-shrink-0 mt-0.5" />
              <div>
                <h3 className="font-bold text-amber-900 text-base">វិក្កយបត្រមិនទាន់ទូទាត់ក្នុងប្រព័ន្ធ</h3>
                <p className="text-xs text-amber-800 mt-0.5">
                  មានសរុប {cashierData.unpaidInvoicesCount} វិក្កយបត្រ ដែលនៅសល់ទឹកប្រាក់ជំពាក់សរុប៖{' '}
                  <strong className="text-amber-950 text-sm font-extrabold">
                    ${cashierData.unpaidInvoicesTotal.toFixed(2)}
                  </strong>
                </p>
              </div>
            </div>
            <Link
              to="/finance/payments"
              className="px-5 py-2.5 bg-amber-600 hover:bg-amber-700 text-white text-xs font-bold rounded-xl shadow-sm transition-colors flex items-center justify-center space-x-1"
            >
              <span>ចូលផ្ទាំងបេឡាធិការ & គិតលុយ</span>
              <ArrowRight className="w-4 h-4 ml-1" />
            </Link>
          </div>

          {/* Recent Payments Table */}
          <div className="bg-white rounded-2xl p-6 border border-slate-100 shadow-sm">
            <h3 className="font-bold text-slate-800 text-base mb-4">ប្រតិបត្តិការបង់ប្រាក់ ៥ ចុងក្រោយ</h3>
            {cashierData.recentPayments.length === 0 ? (
              <div className="py-8 text-center text-slate-400 text-xs">មិនទាន់មានប្រតិបត្តិការបង់ប្រាក់នៅឡើយទេ</div>
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full text-left text-xs">
                  <thead className="bg-slate-50 text-slate-500 font-semibold uppercase text-[10px]">
                    <tr>
                      <th className="py-3 px-4 rounded-l-xl">លេខបង្កាន់ដៃ</th>
                      <th className="py-3 px-4">វិក្កយបត្រ</th>
                      <th className="py-3 px-4">ឈ្មោះសិស្ស</th>
                      <th className="py-3 px-4">ចំនួនប្រាក់</th>
                      <th className="py-3 px-4">វិធីទូទាត់</th>
                      <th className="py-3 px-4 rounded-r-xl">កាលបរិច្ឆេទ</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100">
                    {cashierData.recentPayments.map((p) => (
                      <tr key={p.id} className="hover:bg-slate-50/50">
                        <td className="py-3 px-4 font-bold text-slate-800">{p.receiptNo}</td>
                        <td className="py-3 px-4 text-slate-500">{p.invoiceNo || '-'}</td>
                        <td className="py-3 px-4 font-medium text-slate-700">{p.studentName || '-'}</td>
                        <td className="py-3 px-4 font-bold text-emerald-700">
                          ${p.amount?.toFixed(2)} {p.currency}
                        </td>
                        <td className="py-3 px-4">
                          <span className="px-2 py-0.5 rounded-md text-[10px] font-semibold bg-slate-100 text-slate-700">
                            {p.method}
                          </span>
                        </td>
                        <td className="py-3 px-4 text-slate-400 text-[11px]">
                          {p.paidAt ? new Date(p.paidAt).toLocaleString('km-KH') : '-'}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
};
