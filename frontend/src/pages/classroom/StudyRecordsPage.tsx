import React, { useState, useEffect } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  BookMarked,
  BookOpen,
  Calendar,
  CheckCircle2,
  Clock,
  Download,
  FileCheck,
  FileText,
  GraduationCap,
  Medal,
  Plus,
  Printer,
  RefreshCw,
  Search,
  ShieldCheck,
  Trophy,
  User,
  UserCheck,
  Users,
  X,
  AlertCircle,
  Sparkles,
  ChevronRight,
  School,
  Award,
} from 'lucide-react';
import { classroomApi } from '../../api/classroom';
import { studentsApi } from '../../api/students';
import { studyTrackingApi, studentRecordApi } from '../../api/tracking';
import { useAuth } from '../../context/AuthContext';
import {
  SchoolClassDto,
  StudentDto,
  StudyTrackingDto,
  SaveStudyTrackingRequest,
  CumulativeRecordBookDto,
  CreateRecordEntryRequest,
  StudentRecordEntryDto,
} from '../../types';

export const StudyRecordsPage: React.FC = () => {
  const { user } = useAuth();
  const queryClient = useQueryClient();

  // Tabs: 'tracking' (សៀវភៅតាមដានប្រចាំខែ) | 'record' (សៀវភៅសិក្ខាគារិក)
  const [activeTab, setActiveTab] = useState<'tracking' | 'record'>('tracking');

  // Filter States
  const [selectedClassId, setSelectedClassId] = useState<number | null>(null);
  const [selectedMonth, setSelectedMonth] = useState<string>('2026-11');
  const [selectedEnrollmentId, setSelectedEnrollmentId] = useState<number | null>(null);
  const [selectedStudentId, setSelectedStudentId] = useState<number | null>(null);
  const [studentSearch, setStudentSearch] = useState<string>('');

  // Notification Banner
  const [notification, setNotification] = useState<{ type: 'success' | 'error'; message: string } | null>(null);

  // Form State for Study Tracking
  const [teacherRemark, setTeacherRemark] = useState<string>('');
  const [guardianSigned, setGuardianSigned] = useState<boolean>(false);
  const [signedDate, setSignedDate] = useState<string>('');

  // Add Record Entry Modal State
  const [showAddEntryModal, setShowAddEntryModal] = useState<boolean>(false);
  const [newEntryType, setNewEntryType] = useState<string>('CONDUCT');
  const [newEntryDate, setNewEntryDate] = useState<string>(new Date().toISOString().split('T')[0]);
  const [newEntryDescription, setNewEntryDescription] = useState<string>('');

  // 1. Fetch Classes
  const { data: classesData } = useQuery({
    queryKey: ['classes'],
    queryFn: () => classroomApi.getClasses({ size: 100 }),
  });
  const classes = classesData?.content || [];

  useEffect(() => {
    if (classes.length > 0 && selectedClassId === null) {
      setSelectedClassId(classes[0].id);
    }
  }, [classes, selectedClassId]);

  // 2. Fetch Class Tracking List
  const {
    data: classTracking,
    isLoading: isLoadingClassTracking,
    refetch: refetchClassTracking,
  } = useQuery({
    queryKey: ['classTracking', selectedClassId, selectedMonth],
    queryFn: () => (selectedClassId ? studyTrackingApi.getClassTracking(selectedClassId, selectedMonth) : null),
    enabled: !!selectedClassId,
  });

  // Set default selected enrollment when class tracking loads
  useEffect(() => {
    if (classTracking && classTracking.students.length > 0) {
      if (!selectedEnrollmentId || !classTracking.students.some((s) => s.enrollmentId === selectedEnrollmentId)) {
        setSelectedEnrollmentId(classTracking.students[0].enrollmentId);
        setSelectedStudentId(classTracking.students[0].studentId);
      }
    }
  }, [classTracking, selectedEnrollmentId]);

  // 3. Fetch Selected Student Tracking Details
  const {
    data: studentTracking,
    isLoading: isLoadingStudentTracking,
    refetch: refetchStudentTracking,
  } = useQuery({
    queryKey: ['studentTracking', selectedEnrollmentId, selectedMonth],
    queryFn: () => (selectedEnrollmentId ? studyTrackingApi.getStudentTracking(selectedEnrollmentId, selectedMonth) : null),
    enabled: !!selectedEnrollmentId,
  });

  // Update form fields when student tracking loads
  useEffect(() => {
    if (studentTracking) {
      setTeacherRemark(studentTracking.teacherRemark || '');
      setGuardianSigned(studentTracking.guardianSigned === 1);
      setSignedDate(studentTracking.signedDate || '');
    }
  }, [studentTracking]);

  // 4. Fetch All Students (for Record Book selector)
  const { data: allStudentsData } = useQuery({
    queryKey: ['allStudents'],
    queryFn: () => studentsApi.searchStudents({ size: 100 }),
  });
  const allStudents = allStudentsData?.content || [];

  useEffect(() => {
    if (allStudents.length > 0 && selectedStudentId === null) {
      setSelectedStudentId(allStudents[0].id);
    }
  }, [allStudents, selectedStudentId]);

  // 5. Fetch Cumulative Record Book for Selected Student
  const {
    data: recordBook,
    isLoading: isLoadingRecordBook,
    refetch: refetchRecordBook,
  } = useQuery({
    queryKey: ['cumulativeRecordBook', selectedStudentId],
    queryFn: () => (selectedStudentId ? studentRecordApi.getCumulativeRecordBook(selectedStudentId) : null),
    enabled: !!selectedStudentId && activeTab === 'record',
  });

  // Save Study Tracking Mutation
  const saveTrackingMutation = useMutation({
    mutationFn: (req: SaveStudyTrackingRequest) => studyTrackingApi.saveStudyTracking(req),
    onSuccess: () => {
      setNotification({
        type: 'success',
        message: 'បានរក្សាទុកសៀវភៅតាមដានការសិក្សាប្រចាំខែដោយជោគជ័យ!',
      });
      queryClient.invalidateQueries({ queryKey: ['classTracking'] });
      queryClient.invalidateQueries({ queryKey: ['studentTracking'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
    },
    onError: (err: any) => {
      setNotification({
        type: 'error',
        message: err.response?.data?.messageKh || 'មិនអាចរក្សាទុកសៀវភៅតាមដានបានឡើយ!',
      });
    },
  });

  const handleSaveTracking = () => {
    if (!selectedEnrollmentId) return;
    saveTrackingMutation.mutate({
      enrollmentId: selectedEnrollmentId,
      trackingMonth: selectedMonth,
      teacherRemark: teacherRemark.trim(),
      guardianSigned: guardianSigned ? 1 : 0,
      signedDate: guardianSigned ? (signedDate || new Date().toISOString().split('T')[0]) : undefined,
    });
  };

  // Add Record Entry Mutation
  const addRecordEntryMutation = useMutation({
    mutationFn: (req: CreateRecordEntryRequest) => studentRecordApi.addRecordEntry(req),
    onSuccess: () => {
      setNotification({
        type: 'success',
        message: 'បានបន្ថែមកំណត់ត្រាសិស្សថ្មីក្នុងសៀវភៅសិក្ខាគារិកដោយជោគជ័យ!',
      });
      setShowAddEntryModal(false);
      setNewEntryDescription('');
      queryClient.invalidateQueries({ queryKey: ['cumulativeRecordBook'] });
    },
    onError: (err: any) => {
      setNotification({
        type: 'error',
        message: err.response?.data?.messageKh || 'មិនអាចបន្ថែមកំណត់ត្រាសិស្សបានឡើយ!',
      });
    },
  });

  const handleAddEntry = (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedStudentId || !newEntryDescription.trim()) return;
    addRecordEntryMutation.mutate({
      studentId: selectedStudentId,
      entryType: newEntryType,
      entryDate: newEntryDate,
      description: newEntryDescription.trim(),
    });
  };

  const getEntryBadgeClass = (type: string) => {
    switch (type.toUpperCase()) {
      case 'CONDUCT':
        return 'bg-emerald-100 text-emerald-800 border-emerald-300';
      case 'AWARD':
        return 'bg-amber-100 text-amber-800 border-amber-300';
      case 'ACADEMIC':
        return 'bg-blue-100 text-blue-800 border-blue-300';
      case 'TRANSFER':
        return 'bg-purple-100 text-purple-800 border-purple-300';
      case 'DISCIPLINE':
        return 'bg-rose-100 text-rose-800 border-rose-300';
      case 'HEALTH':
        return 'bg-teal-100 text-teal-800 border-teal-300';
      default:
        return 'bg-gray-100 text-gray-800 border-gray-300';
    }
  };

  const toKhmerNumber = (num: number | string | undefined | null) => {
    if (num === undefined || num === null) return '-';
    const s = String(num);
    const khmerDigits = ['០', '១', '២', '៣', '៤', '៥', '៦', '៧', '៨', '៩'];
    return s.replace(/[0-9]/g, (w) => khmerDigits[+w]);
  };

  const filteredStudents = (classTracking?.students || []).filter(
    (s) =>
      s.studentNameKm.toLowerCase().includes(studentSearch.toLowerCase()) ||
      s.studentCode.toLowerCase().includes(studentSearch.toLowerCase())
  );

  return (
    <div className="space-y-6">
      {/* 1. Header & Tabs */}
      <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
          <div className="flex items-center gap-3">
            <div className="p-3 bg-indigo-50 text-indigo-600 rounded-xl">
              <BookMarked className="w-8 h-8" />
            </div>
            <div>
              <h1 className="text-2xl font-bold text-gray-900 font-khmer">
                សៀវភៅតាមដានការសិក្សា & សៀវភៅសិក្ខាគារិក
              </h1>
              <p className="text-sm text-gray-500 font-khmer mt-1">
                តាមដានការសិក្សាប្រចាំខែ (ទាញយកវត្តមាន & ពិន្ទុស្វ័យប្រវត្ត) និងចងក្រងប្រវត្តិសិក្ខាគារិកផ្លូវការ
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2">
            <button
              onClick={() => {
                if (activeTab === 'tracking') {
                  refetchClassTracking();
                  refetchStudentTracking();
                } else {
                  refetchRecordBook();
                }
              }}
              className="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 rounded-lg text-sm font-medium flex items-center gap-2 transition"
            >
              <RefreshCw className="w-4 h-4" />
              <span>ធ្វើបច្ចុប្បន្នភាព</span>
            </button>
            <button
              onClick={() => window.print()}
              className="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg text-sm font-medium flex items-center gap-2 shadow-sm transition"
            >
              <Printer className="w-4 h-4" />
              <span>បោះពុម្ព</span>
            </button>
          </div>
        </div>

        {/* Tab Buttons */}
        <div className="flex border-b border-gray-200 mt-6 gap-2">
          <button
            onClick={() => setActiveTab('tracking')}
            className={`pb-3 px-4 font-medium text-sm flex items-center gap-2 border-b-2 transition ${
              activeTab === 'tracking'
                ? 'border-indigo-600 text-indigo-600'
                : 'border-transparent text-gray-500 hover:text-gray-700'
            }`}
          >
            <BookOpen className="w-4 h-4" />
            <span>១. សៀវភៅតាមដានការសិក្សាប្រចាំខែ (Monthly Tracking)</span>
          </button>
          <button
            onClick={() => setActiveTab('record')}
            className={`pb-3 px-4 font-medium text-sm flex items-center gap-2 border-b-2 transition ${
              activeTab === 'record'
                ? 'border-indigo-600 text-indigo-600'
                : 'border-transparent text-gray-500 hover:text-gray-700'
            }`}
          >
            <GraduationCap className="w-4 h-4" />
            <span>២. សៀវភៅសិក្ខាគារិកផ្លូវការ (Cumulative Record Book)</span>
          </button>
        </div>
      </div>

      {/* Notification Banner */}
      {notification && (
        <div
          className={`p-4 rounded-xl flex items-center justify-between ${
            notification.type === 'success'
              ? 'bg-emerald-50 text-emerald-800 border border-emerald-200'
              : 'bg-rose-50 text-rose-800 border border-rose-200'
          }`}
        >
          <div className="flex items-center gap-3">
            {notification.type === 'success' ? (
              <CheckCircle2 className="w-5 h-5 text-emerald-600" />
            ) : (
              <AlertCircle className="w-5 h-5 text-rose-600" />
            )}
            <span className="font-khmer text-sm font-medium">{notification.message}</span>
          </div>
          <button
            onClick={() => setNotification(null)}
            className="text-gray-400 hover:text-gray-600 p-1"
          >
            <X className="w-4 h-4" />
          </button>
        </div>
      )}

      {/* ========================================================================= */}
      {/* TAB 1: MONTHLY STUDY TRACKING BOOK (សៀវភៅតាមដានការសិក្សាប្រចាំខែ) */}
      {/* ========================================================================= */}
      {activeTab === 'tracking' && (
        <div className="space-y-6">
          {/* Filter Bar */}
          <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-4">
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div>
                <label className="block text-xs font-medium text-gray-600 font-khmer mb-1">
                  ជ្រើសរើសថ្នាក់រៀន
                </label>
                <select
                  value={selectedClassId || ''}
                  onChange={(e) => setSelectedClassId(Number(e.target.value))}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 font-khmer bg-white"
                >
                  {classes.map((c: SchoolClassDto) => (
                    <option key={c.id} value={c.id}>
                      {c.name} ({c.gradeName || 'កម្រិតថ្នាក់'})
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-xs font-medium text-gray-600 font-khmer mb-1">
                  ជ្រើសរើសខែតាមដាន
                </label>
                <select
                  value={selectedMonth}
                  onChange={(e) => setSelectedMonth(e.target.value)}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 font-khmer bg-white"
                >
                  <option value="2026-10">ខែតុលា ឆ្នាំ ២០២៦ (10/2026)</option>
                  <option value="2026-11">ខែវិច្ឆិកា ឆ្នាំ ២០២៦ (11/2026)</option>
                  <option value="2026-12">ខែធ្នូ ឆ្នាំ ២០២៦ (12/2026)</option>
                  <option value="2027-01">ខែមករា ឆ្នាំ ២០២៧ (01/2027)</option>
                  <option value="2027-02">ខែកុម្ភៈ ឆ្នាំ ២០២៧ (02/2027)</option>
                </select>
              </div>

              <div>
                <label className="block text-xs font-medium text-gray-600 font-khmer mb-1">
                  ស្វែងរកសិស្សក្នុងថ្នាក់
                </label>
                <div className="relative">
                  <Search className="w-4 h-4 text-gray-400 absolute left-3 top-2.5" />
                  <input
                    type="text"
                    placeholder="ឈ្មោះសិស្ស ឬអត្តលេខ..."
                    value={studentSearch}
                    onChange={(e) => setStudentSearch(e.target.value)}
                    className="w-full pl-9 pr-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 font-khmer"
                  />
                </div>
              </div>
            </div>

            {/* Quick Stat Highlights */}
            {classTracking && (
              <div className="grid grid-cols-2 md:grid-cols-4 gap-3 mt-4 pt-4 border-t border-gray-100">
                <div className="p-3 bg-gray-50 rounded-lg">
                  <div className="text-xs text-gray-500 font-khmer">សិស្សសរុបក្នុងថ្នាក់</div>
                  <div className="text-lg font-bold text-gray-900 font-khmer">
                    {toKhmerNumber(classTracking.totalStudents)} នាក់
                  </div>
                </div>
                <div className="p-3 bg-emerald-50 rounded-lg">
                  <div className="text-xs text-emerald-600 font-khmer">អាណាព្យាបាលបានស៊ីញ៉េ</div>
                  <div className="text-lg font-bold text-emerald-700 font-khmer">
                    {toKhmerNumber(classTracking.signedCount)} / {toKhmerNumber(classTracking.totalStudents)} នាក់
                  </div>
                </div>
                <div className="p-3 bg-amber-50 rounded-lg">
                  <div className="text-xs text-amber-600 font-khmer">មិនទាន់ចុះហត្ថលេខា</div>
                  <div className="text-lg font-bold text-amber-700 font-khmer">
                    {toKhmerNumber(classTracking.totalStudents - classTracking.signedCount)} នាក់
                  </div>
                </div>
                <div className="p-3 bg-indigo-50 rounded-lg">
                  <div className="text-xs text-indigo-600 font-khmer">ខែសិក្សា</div>
                  <div className="text-lg font-bold text-indigo-700 font-khmer">
                    {selectedMonth}
                  </div>
                </div>
              </div>
            )}
          </div>

          {/* Main 2-Column Layout */}
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
            {/* Left: Student Selection List */}
            <div className="lg:col-span-4 bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden flex flex-col h-[750px]">
              <div className="p-4 bg-gray-50 border-b border-gray-200 flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <Users className="w-4 h-4 text-gray-600" />
                  <span className="font-semibold text-gray-800 font-khmer text-sm">
                    បញ្ជីសិស្ស ({toKhmerNumber(filteredStudents.length)})
                  </span>
                </div>
                <span className="text-xs text-indigo-600 bg-indigo-50 px-2 py-0.5 rounded font-khmer font-medium">
                  {classTracking?.className || 'ថ្នាក់រៀន'}
                </span>
              </div>

              <div className="overflow-y-auto flex-1 divide-y divide-gray-100">
                {isLoadingClassTracking ? (
                  <div className="p-8 text-center text-gray-400 font-khmer">កំពុងទាញយកទិន្នន័យ...</div>
                ) : filteredStudents.length === 0 ? (
                  <div className="p-8 text-center text-gray-400 font-khmer">មិនមានទិន្នន័យសិស្សឡើយ</div>
                ) : (
                  filteredStudents.map((s) => {
                    const isSelected = s.enrollmentId === selectedEnrollmentId;
                    return (
                      <div
                        key={s.enrollmentId}
                        onClick={() => {
                          setSelectedEnrollmentId(s.enrollmentId);
                          setSelectedStudentId(s.studentId);
                        }}
                        className={`p-3.5 cursor-pointer transition flex items-center justify-between ${
                          isSelected
                            ? 'bg-indigo-50/70 border-l-4 border-indigo-600'
                            : 'hover:bg-gray-50'
                        }`}
                      >
                        <div className="flex items-center gap-3">
                          <div className="w-10 h-10 rounded-full bg-indigo-100 text-indigo-600 font-bold flex items-center justify-center text-sm overflow-hidden flex-shrink-0">
                            {s.photo ? (
                              <img src={s.photo} alt={s.studentNameKm} className="w-full h-full object-cover" />
                            ) : (
                              s.studentNameKm.charAt(0)
                            )}
                          </div>
                          <div>
                            <div className="font-bold text-gray-900 font-khmer text-sm flex items-center gap-1.5">
                              <span>{s.studentNameKm}</span>
                              {s.rankPosition && s.rankPosition <= 3 && (
                                <span className="text-xs">
                                  {s.rankPosition === 1 ? '🥇' : s.rankPosition === 2 ? '🥈' : '🥉'}
                                </span>
                              )}
                            </div>
                            <div className="text-xs text-gray-400 font-mono mt-0.5">
                              {s.studentCode} • វត្តមាន {s.attendancePercentage}%
                            </div>
                          </div>
                        </div>

                        <div className="flex flex-col items-end gap-1">
                          {s.guardianSigned === 1 ? (
                            <span className="inline-flex items-center gap-1 text-[11px] font-medium text-emerald-700 bg-emerald-50 px-2 py-0.5 rounded-full border border-emerald-200">
                              <CheckCircle2 className="w-3 h-3" />
                              <span>បានស៊ីញ៉េ</span>
                            </span>
                          ) : (
                            <span className="text-[11px] font-medium text-amber-700 bg-amber-50 px-2 py-0.5 rounded-full border border-amber-200">
                              មិនទាន់ស៊ីញ៉េ
                            </span>
                          )}
                          {s.averageScore !== undefined && (
                            <span className="text-xs font-semibold text-indigo-600">
                              ពិន្ទុ {s.averageScore}
                            </span>
                          )}
                        </div>
                      </div>
                    );
                  })
                )}
              </div>
            </div>

            {/* Right: Detailed Study Tracking Book */}
            <div className="lg:col-span-8 bg-white rounded-xl shadow-sm border border-gray-200 p-6 flex flex-col justify-between">
              {isLoadingStudentTracking ? (
                <div className="p-12 text-center text-gray-400 font-khmer">កំពុងទាញយកសៀវភៅតាមដាន...</div>
              ) : !studentTracking ? (
                <div className="p-12 text-center text-gray-400 font-khmer">សូមជ្រើសរើសសិស្សដើម្បីមើលសៀវភៅតាមដាន</div>
              ) : (
                <div className="space-y-6">
                  {/* Rule Highlight Banner */}
                  <div className="bg-indigo-50/60 border border-indigo-100 rounded-xl p-3.5 flex items-center gap-3">
                    <Sparkles className="w-5 h-5 text-indigo-600 flex-shrink-0" />
                    <p className="text-xs text-indigo-900 font-khmer">
                      <strong>វិធានប្រព័ន្ធ៖</strong> ស្ថិតិវត្តមាន (Step 7) និងពិន្ទុប្រចាំខែ/ចំណាត់ថ្នាក់ (Step 8) ត្រូវបានទាញយកដោយស្វ័យប្រវត្តពីប្រព័ន្ធផ្ទាល់ ដោយមិនបាច់វាយបញ្ចូលឡើងវិញឡើយ។
                    </p>
                  </div>

                  {/* Official Header */}
                  <div className="border-b border-gray-200 pb-4 text-center">
                    <div className="text-xs font-bold text-gray-500 font-khmer tracking-widest uppercase">
                      ព្រះរាជាណាចក្រកម្ពុជា • ជាតិ សាសនា ព្រះមហាក្សត្រ
                    </div>
                    <h2 className="text-xl font-extrabold text-indigo-900 font-khmer mt-2">
                      សៀវភៅតាមដានការសិក្សាប្រចាំខែ (STUDY TRACKING BOOK)
                    </h2>
                    <p className="text-xs text-gray-500 font-khmer mt-1">
                      {studentTracking.schoolNameKm || 'សាលារៀន ជំនាន់ថ្មី'} • ខែ {studentTracking.trackingMonth} • ឆ្នាំសិក្សា {studentTracking.academicYearName}
                    </p>
                  </div>

                  {/* Student Quick Profile Card */}
                  <div className="bg-gradient-to-r from-gray-50 to-indigo-50/30 rounded-xl p-4 border border-gray-200 flex flex-col md:flex-row items-center justify-between gap-4">
                    <div className="flex items-center gap-4">
                      <div className="w-16 h-16 rounded-xl bg-white border border-gray-200 shadow-sm flex items-center justify-center overflow-hidden flex-shrink-0">
                        {studentTracking.photo ? (
                          <img src={studentTracking.photo} alt={studentTracking.studentNameKm} className="w-full h-full object-cover" />
                        ) : (
                          <User className="w-8 h-8 text-indigo-400" />
                        )}
                      </div>
                      <div>
                        <div className="flex items-center gap-2">
                          <h3 className="text-lg font-bold text-gray-900 font-khmer">
                            {studentTracking.studentNameKm}
                          </h3>
                          <span className="text-xs text-gray-500 font-mono">({studentTracking.studentNameEn})</span>
                        </div>
                        <div className="text-xs text-gray-600 font-khmer mt-1 flex flex-wrap gap-x-4 gap-y-1">
                          <span>អត្តលេខ៖ <strong className="font-mono text-gray-900">{studentTracking.studentCode}</strong></span>
                          <span>ថ្នាក់រៀន៖ <strong>{studentTracking.className}</strong></span>
                          <span>ភេទ៖ <strong>{studentTracking.gender === 'FEMALE' || studentTracking.gender === 'F' ? 'ស្រី' : 'ប្រុស'}</strong></span>
                        </div>
                      </div>
                    </div>

                    <div className="flex items-center gap-3 text-right">
                      {studentTracking.rankPosition && (
                        <div className="p-3 bg-white rounded-xl border border-gray-200 shadow-sm text-center">
                          <div className="text-[11px] text-gray-500 font-khmer">ចំណាត់ថ្នាក់</div>
                          <div className="text-base font-extrabold text-amber-600 font-khmer flex items-center justify-center gap-1">
                            {studentTracking.rankPosition === 1 ? '🥇' : studentTracking.rankPosition === 2 ? '🥈' : '🥉'}
                            <span>លេខ {toKhmerNumber(studentTracking.rankPosition)}</span>
                          </div>
                        </div>
                      )}
                      {studentTracking.gradeLetter && (
                        <div className="p-3 bg-white rounded-xl border border-gray-200 shadow-sm text-center">
                          <div className="text-[11px] text-gray-500 font-khmer">និទ្ទេស</div>
                          <div className="text-base font-extrabold text-indigo-600">
                            {studentTracking.gradeLetter}
                          </div>
                        </div>
                      )}
                    </div>
                  </div>

                  {/* Section 1: Auto-pulled Attendance (Step 7) */}
                  <div className="bg-white rounded-xl border border-gray-200 p-4">
                    <div className="flex items-center justify-between mb-3">
                      <div className="flex items-center gap-2">
                        <Calendar className="w-4 h-4 text-emerald-600" />
                        <h4 className="font-bold text-gray-900 font-khmer text-sm">
                          ១. ស្ថិតិវត្តមានប្រចាំខែ (Attendance Summary - Step 7)
                        </h4>
                      </div>
                      <span className="text-xs font-bold text-emerald-600 bg-emerald-50 px-2.5 py-1 rounded-full border border-emerald-200 font-khmer">
                        វត្តមាន {studentTracking.attendancePercentage}%
                      </span>
                    </div>

                    <div className="grid grid-cols-2 md:grid-cols-5 gap-3">
                      <div className="p-3 bg-emerald-50/60 border border-emerald-100 rounded-lg text-center">
                        <div className="text-xs text-emerald-700 font-khmer font-medium">វត្តមាន (Present)</div>
                        <div className="text-lg font-bold text-emerald-800 font-khmer mt-0.5">
                          {toKhmerNumber(studentTracking.daysPresent)} ថ្ងៃ
                        </div>
                      </div>
                      <div className="p-3 bg-rose-50/60 border border-rose-100 rounded-lg text-center">
                        <div className="text-xs text-rose-700 font-khmer font-medium">អវត្តមាន (Absent)</div>
                        <div className="text-lg font-bold text-rose-800 font-khmer mt-0.5">
                          {toKhmerNumber(studentTracking.daysAbsent)} ថ្ងៃ
                        </div>
                      </div>
                      <div className="p-3 bg-amber-50/60 border border-amber-100 rounded-lg text-center">
                        <div className="text-xs text-amber-700 font-khmer font-medium">ច្បាប់ (Permission)</div>
                        <div className="text-lg font-bold text-amber-800 font-khmer mt-0.5">
                          {toKhmerNumber(studentTracking.daysPermission)} ថ្ងៃ
                        </div>
                      </div>
                      <div className="p-3 bg-orange-50/60 border border-orange-100 rounded-lg text-center">
                        <div className="text-xs text-orange-700 font-khmer font-medium">យឺត (Late)</div>
                        <div className="text-lg font-bold text-orange-800 font-khmer mt-0.5">
                          {toKhmerNumber(studentTracking.daysLate)} ថ្ងៃ
                        </div>
                      </div>
                      <div className="p-3 bg-gray-50 border border-gray-200 rounded-lg text-center col-span-2 md:col-span-1">
                        <div className="text-xs text-gray-600 font-khmer font-medium">សរុបថ្ងៃសិក្សា</div>
                        <div className="text-lg font-bold text-gray-800 font-khmer mt-0.5">
                          {toKhmerNumber(studentTracking.totalSchoolDays)} ថ្ងៃ
                        </div>
                      </div>
                    </div>
                  </div>

                  {/* Section 2: Auto-pulled Academic Results (Step 8) */}
                  <div className="bg-white rounded-xl border border-gray-200 p-4">
                    <div className="flex items-center justify-between mb-3">
                      <div className="flex items-center gap-2">
                        <Award className="w-4 h-4 text-indigo-600" />
                        <h4 className="font-bold text-gray-900 font-khmer text-sm">
                          ២. លទ្ធផលសិក្សា និងចំណាត់ថ្នាក់ (Academic Results - Step 8)
                        </h4>
                      </div>
                      <span className="text-xs text-gray-500 font-khmer">
                        {studentTracking.examName || 'ការប្រឡងប្រចាំខែ'}
                      </span>
                    </div>

                    <div className="grid grid-cols-2 md:grid-cols-4 gap-3 mb-4">
                      <div className="p-3 bg-indigo-50/60 border border-indigo-100 rounded-lg text-center">
                        <div className="text-xs text-indigo-700 font-khmer font-medium">ពិន្ទុសរុបមេគុណ</div>
                        <div className="text-lg font-bold text-indigo-900 font-khmer mt-0.5">
                          {toKhmerNumber(studentTracking.totalScore)}
                        </div>
                      </div>
                      <div className="p-3 bg-indigo-50/60 border border-indigo-100 rounded-lg text-center">
                        <div className="text-xs text-indigo-700 font-khmer font-medium">មធ្យមភាគពិន្ទុ</div>
                        <div className="text-lg font-bold text-indigo-900 font-khmer mt-0.5">
                          {toKhmerNumber(studentTracking.averageScore)}
                        </div>
                      </div>
                      <div className="p-3 bg-amber-50/60 border border-amber-100 rounded-lg text-center">
                        <div className="text-xs text-amber-700 font-khmer font-medium">ចំណាត់ថ្នាក់ថ្នាក់</div>
                        <div className="text-lg font-bold text-amber-900 font-khmer mt-0.5">
                          {studentTracking.rankPosition ? `លេខ ${toKhmerNumber(studentTracking.rankPosition)}` : '-'}
                        </div>
                      </div>
                      <div className="p-3 bg-emerald-50/60 border border-emerald-100 rounded-lg text-center">
                        <div className="text-xs text-emerald-700 font-khmer font-medium">និទ្ទេស & លទ្ធផល</div>
                        <div className="text-lg font-bold text-emerald-800 font-khmer mt-0.5">
                          {studentTracking.gradeLetter || '-'} ({studentTracking.passed ? 'ជាប់' : 'ធ្លាក់'})
                        </div>
                      </div>
                    </div>

                    {/* Subject Score Breakdown Table */}
                    {studentTracking.subjectScores && studentTracking.subjectScores.length > 0 && (
                      <div className="overflow-x-auto border border-gray-200 rounded-lg">
                        <table className="w-full text-xs text-left">
                          <thead className="bg-gray-50 text-gray-700 font-khmer">
                            <tr>
                              <th className="px-3 py-2">កូដ</th>
                              <th className="px-3 py-2">មុខវិជ្ជា</th>
                              <th className="px-3 py-2 text-center">មេគុណ</th>
                              <th className="px-3 py-2 text-center">ពិន្ទុអតិបរមា</th>
                              <th className="px-3 py-2 text-center">ពិន្ទុជាក់ស្តែង</th>
                              <th className="px-3 py-2 text-right">ពិន្ទុសរុបមេគុណ</th>
                            </tr>
                          </thead>
                          <tbody className="divide-y divide-gray-100 font-khmer">
                            {studentTracking.subjectScores.map((sub) => (
                              <tr key={sub.subjectId} className="hover:bg-gray-50/80">
                                <td className="px-3 py-2 font-mono text-gray-600">{sub.subjectCode}</td>
                                <td className="px-3 py-2 font-medium text-gray-900">{sub.subjectNameKm}</td>
                                <td className="px-3 py-2 text-center text-gray-600">{toKhmerNumber(sub.coefficient)}</td>
                                <td className="px-3 py-2 text-center text-gray-600">{toKhmerNumber(sub.maxScore)}</td>
                                <td className="px-3 py-2 text-center font-bold text-indigo-700">
                                  {toKhmerNumber(sub.score)}
                                </td>
                                <td className="px-3 py-2 text-right font-bold text-gray-900">
                                  {toKhmerNumber(sub.weightedScore)}
                                </td>
                              </tr>
                            ))}
                          </tbody>
                        </table>
                      </div>
                    )}
                  </div>

                  {/* Section 3: Teacher Remarks & Guardian Signature Form */}
                  <div className="bg-white rounded-xl border border-gray-200 p-4 space-y-4">
                    <div className="flex items-center gap-2">
                      <FileCheck className="w-4 h-4 text-indigo-600" />
                      <h4 className="font-bold text-gray-900 font-khmer text-sm">
                        ៣. មតិយោបល់របស់គ្រូ និងការបញ្ជាក់របស់អាណាព្យាបាល
                      </h4>
                    </div>

                    <div>
                      <label className="block text-xs font-medium text-gray-700 font-khmer mb-1">
                        មតិយោបល់ និងការវាយតម្លៃរបស់គ្រូបន្ទុកថ្នាក់ (Teacher Remarks)
                      </label>
                      <textarea
                        rows={3}
                        value={teacherRemark}
                        onChange={(e) => setTeacherRemark(e.target.value)}
                        placeholder="បញ្ចូលមតិយោបល់ស្តីពីការសិក្សា វិន័យ និងការខិតខំប្រឹងប្រែងរបស់សិស្ស..."
                        className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 font-khmer"
                      />
                    </div>

                    <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 pt-2 border-t border-gray-100">
                      <div className="flex items-center gap-4">
                        <label className="flex items-center gap-2 cursor-pointer">
                          <input
                            type="checkbox"
                            checked={guardianSigned}
                            onChange={(e) => {
                              setGuardianSigned(e.target.checked);
                              if (e.target.checked && !signedDate) {
                                setSignedDate(new Date().toISOString().split('T')[0]);
                              }
                            }}
                            className="w-4 h-4 text-indigo-600 rounded border-gray-300 focus:ring-indigo-500"
                          />
                          <span className="text-xs font-bold text-gray-800 font-khmer">
                            អាណាព្យាបាលបានពិនិត្យ និងចុះហត្ថលេខា (Guardian Signed)
                          </span>
                        </label>

                        {guardianSigned && (
                          <div className="flex items-center gap-2">
                            <span className="text-xs text-gray-500 font-khmer">កាលបរិច្ឆេទ៖</span>
                            <input
                              type="date"
                              value={signedDate}
                              onChange={(e) => setSignedDate(e.target.value)}
                              className="px-2 py-1 border border-gray-300 rounded text-xs font-mono"
                            />
                          </div>
                        )}
                      </div>

                      <button
                        onClick={handleSaveTracking}
                        disabled={saveTrackingMutation.isPending}
                        className="px-5 py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg text-sm font-medium font-khmer shadow-sm flex items-center justify-center gap-2 transition disabled:opacity-50"
                      >
                        <CheckCircle2 className="w-4 h-4" />
                        <span>{saveTrackingMutation.isPending ? 'កំពុងរក្សាទុក...' : 'រក្សាទុកសៀវភៅតាមដាន'}</span>
                      </button>
                    </div>
                  </div>
                </div>
              )}
            </div>
          </div>
        </div>
      )}

      {/* ========================================================================= */}
      {/* TAB 2: CUMULATIVE RECORD BOOK (សៀវភៅសិក្ខាគារិកផ្លូវការ) */}
      {/* ========================================================================= */}
      {activeTab === 'record' && (
        <div className="space-y-6">
          {/* Student Selector Bar */}
          <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-4">
            <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
              <div className="flex-1 max-w-md">
                <label className="block text-xs font-medium text-gray-600 font-khmer mb-1">
                  ជ្រើសរើសសិស្សដើម្បីពិនិត្យសៀវភៅសិក្ខាគារិក
                </label>
                <select
                  value={selectedStudentId || ''}
                  onChange={(e) => setSelectedStudentId(Number(e.target.value))}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 font-khmer bg-white"
                >
                  {allStudents.map((st: StudentDto) => (
                    <option key={st.id} value={st.id}>
                      {st.nameKm} ({st.code}) - {st.gender === 'FEMALE' ? 'ស្រី' : 'ប្រុស'}
                    </option>
                  ))}
                </select>
              </div>

              <div className="flex items-center gap-2">
                <button
                  onClick={() => setShowAddEntryModal(true)}
                  className="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg text-sm font-medium font-khmer flex items-center gap-2 shadow-sm transition"
                >
                  <Plus className="w-4 h-4" />
                  <span>បន្ថែមកំណត់ត្រាសិស្សថ្មី</span>
                </button>
              </div>
            </div>
          </div>

          {isLoadingRecordBook ? (
            <div className="bg-white rounded-xl p-12 text-center text-gray-400 font-khmer">
              កំពុងទាញយកសៀវភៅសិក្ខាគារិក...
            </div>
          ) : !recordBook ? (
            <div className="bg-white rounded-xl p-12 text-center text-gray-400 font-khmer">
              មិនមានទិន្នន័យសៀវភៅសិក្ខាគារិកឡើយ
            </div>
          ) : (
            <div className="space-y-6">
              {/* Dossier Header */}
              <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
                <div className="border-b border-gray-200 pb-4 text-center">
                  <div className="text-xs font-bold text-gray-500 font-khmer tracking-widest uppercase">
                    ព្រះរាជាណាចក្រកម្ពុជា • ជាតិ សាសនា ព្រះមហាក្សត្រ
                  </div>
                  <h2 className="text-2xl font-extrabold text-indigo-900 font-khmer mt-2">
                    សៀវភៅសិក្ខាគារិក (OFFICIAL CUMULATIVE STUDENT RECORD BOOK)
                  </h2>
                  <p className="text-xs text-gray-500 font-khmer mt-1">
                    {recordBook.schoolNameKm || 'សាលារៀន ជំនាន់ថ្មី'} • ឯកសារចងក្រងប្រវត្តិសិក្សាផ្លូវការរបស់សិស្ស
                  </p>
                </div>

                {/* Student Personal Profile */}
                <div className="grid grid-cols-1 md:grid-cols-12 gap-6 mt-6">
                  <div className="md:col-span-3 flex flex-col items-center justify-center p-4 bg-gray-50 rounded-xl border border-gray-200">
                    <div className="w-32 h-40 bg-white rounded-lg border-2 border-dashed border-gray-300 flex items-center justify-center overflow-hidden shadow-sm">
                      {recordBook.photo ? (
                        <img src={recordBook.photo} alt={recordBook.nameKm} className="w-full h-full object-cover" />
                      ) : (
                        <User className="w-16 h-16 text-gray-300" />
                      )}
                    </div>
                    <div className="text-center mt-3">
                      <div className="font-extrabold text-gray-900 font-khmer text-base">{recordBook.nameKm}</div>
                      <div className="text-xs text-gray-500 font-mono">{recordBook.nameEn}</div>
                      <span className="inline-block mt-2 px-2.5 py-0.5 bg-indigo-100 text-indigo-800 text-xs font-bold rounded-full font-mono">
                        {recordBook.studentCode}
                      </span>
                    </div>
                  </div>

                  <div className="md:col-span-9 grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div className="space-y-2 text-sm font-khmer">
                      <div className="flex justify-between border-b border-gray-100 py-1.5">
                        <span className="text-gray-500">ភេទ៖</span>
                        <span className="font-semibold text-gray-900">
                          {recordBook.gender === 'FEMALE' || recordBook.gender === 'F' ? 'ស្រី' : 'ប្រុស'}
                        </span>
                      </div>
                      <div className="flex justify-between border-b border-gray-100 py-1.5">
                        <span className="text-gray-500">ថ្ងៃខែឆ្នាំកំណើត៖</span>
                        <span className="font-semibold text-gray-900 font-mono">
                          {recordBook.dob || '-'}
                        </span>
                      </div>
                      <div className="flex justify-between border-b border-gray-100 py-1.5">
                        <span className="text-gray-500">ទីកន្លែងកំណើត៖</span>
                        <span className="font-semibold text-gray-900">{recordBook.pob || '-'}</span>
                      </div>
                      <div className="flex justify-between border-b border-gray-100 py-1.5">
                        <span className="text-gray-500">សញ្ជាតិ៖</span>
                        <span className="font-semibold text-gray-900">{recordBook.nationality || 'ខ្មែរ'}</span>
                      </div>
                    </div>

                    <div className="space-y-2 text-sm font-khmer">
                      <div className="flex justify-between border-b border-gray-100 py-1.5">
                        <span className="text-gray-500">ស្ថានភាពសិស្ស៖</span>
                        <span className="px-2 py-0.5 bg-emerald-100 text-emerald-800 rounded font-semibold text-xs">
                          {recordBook.status}
                        </span>
                      </div>
                      <div className="flex justify-between border-b border-gray-100 py-1.5">
                        <span className="text-gray-500">អាសយដ្ឋានបច្ចុប្បន្ន៖</span>
                        <span className="font-semibold text-gray-900 text-right">{recordBook.address || '-'}</span>
                      </div>
                      <div className="flex justify-between border-b border-gray-100 py-1.5">
                        <span className="text-gray-500">អាណាព្យាបាលបឋម៖</span>
                        <span className="font-semibold text-gray-900">
                          {recordBook.guardians.length > 0
                            ? `${recordBook.guardians[0].name} (${recordBook.guardians[0].relation})`
                            : '-'}
                        </span>
                      </div>
                      <div className="flex justify-between border-b border-gray-100 py-1.5">
                        <span className="text-gray-500">លេខទូរស័ព្ទទំនាក់ទំនង៖</span>
                        <span className="font-semibold text-gray-900 font-mono">
                          {recordBook.guardians.length > 0 ? recordBook.guardians[0].phone : '-'}
                        </span>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              {/* Section 1: Multi-Year Enrollment & Results History */}
              <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
                <div className="flex items-center gap-2 mb-4">
                  <GraduationCap className="w-5 h-5 text-indigo-600" />
                  <h3 className="text-lg font-bold text-gray-900 font-khmer">
                    ១. ប្រវត្តិចុះឈ្មោះ និងលទ្ធផលសិក្សាប្រចាំឆ្នាំ (Enrollment & Yearly Academic History)
                  </h3>
                </div>

                <div className="overflow-x-auto">
                  <table className="w-full text-sm text-left">
                    <thead className="bg-gray-50 text-gray-700 font-khmer text-xs">
                      <tr>
                        <th className="px-4 py-3">ឆ្នាំសិក្សា</th>
                        <th className="px-4 py-3">កម្រិតថ្នាក់</th>
                        <th className="px-4 py-3">ថ្នាក់រៀន</th>
                        <th className="px-4 py-3">គ្រូបន្ទុកថ្នាក់</th>
                        <th className="px-4 py-3 text-center">ពិន្ទុសរុបប្រចាំឆ្នាំ</th>
                        <th className="px-4 py-3 text-center">មធ្យមភាគ</th>
                        <th className="px-4 py-3 text-center">ចំណាត់ថ្នាក់</th>
                        <th className="px-4 py-3 text-center">និទ្ទេស</th>
                        <th className="px-4 py-3 text-right">ស្ថានភាព</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-gray-100 font-khmer text-xs">
                      {recordBook.enrollmentHistory.map((enr) => (
                        <tr key={enr.enrollmentId} className="hover:bg-gray-50">
                          <td className="px-4 py-3 font-semibold text-gray-900">{enr.academicYearName}</td>
                          <td className="px-4 py-3 text-gray-700">{enr.gradeName}</td>
                          <td className="px-4 py-3 font-medium text-indigo-600">{enr.className}</td>
                          <td className="px-4 py-3 text-gray-600">{enr.homeroomTeacherName || '-'}</td>
                          <td className="px-4 py-3 text-center font-bold text-gray-900">
                            {toKhmerNumber(enr.yearlyTotal)}
                          </td>
                          <td className="px-4 py-3 text-center font-bold text-indigo-700">
                            {toKhmerNumber(enr.yearlyAverage)}
                          </td>
                          <td className="px-4 py-3 text-center">
                            {enr.yearlyRank ? (
                              <span className="font-bold text-amber-600">
                                {enr.yearlyRank === 1 ? '🥇 លេខ ១' : `លេខ ${toKhmerNumber(enr.yearlyRank)}`}
                              </span>
                            ) : (
                              '-'
                            )}
                          </td>
                          <td className="px-4 py-3 text-center">
                            {enr.yearlyGradeLetter ? (
                              <span className="px-2 py-0.5 bg-indigo-100 text-indigo-800 rounded font-bold">
                                {enr.yearlyGradeLetter}
                              </span>
                            ) : (
                              '-'
                            )}
                          </td>
                          <td className="px-4 py-3 text-right">
                            <span className="px-2 py-0.5 bg-emerald-100 text-emerald-800 rounded text-[11px] font-semibold">
                              {enr.status}
                            </span>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>

              {/* Section 2: Student Record Entries (Conduct, Discipline, Awards, Transfers) */}
              <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
                <div className="flex items-center justify-between mb-4">
                  <div className="flex items-center gap-2">
                    <ShieldCheck className="w-5 h-5 text-indigo-600" />
                    <h3 className="text-lg font-bold text-gray-900 font-khmer">
                      ២. កំណត់ត្រាកិរិយាមារយាទ និងវិន័យ (Conduct, Discipline & Awards)
                    </h3>
                  </div>
                  <button
                    onClick={() => setShowAddEntryModal(true)}
                    className="px-3 py-1.5 bg-indigo-50 text-indigo-600 hover:bg-indigo-100 rounded-lg text-xs font-bold font-khmer flex items-center gap-1.5 transition"
                  >
                    <Plus className="w-3.5 h-3.5" />
                    <span>បន្ថែមកំណត់ត្រា</span>
                  </button>
                </div>

                {recordBook.recordEntries.length === 0 ? (
                  <div className="p-8 text-center text-gray-400 font-khmer text-sm border-2 border-dashed border-gray-200 rounded-xl">
                    មិនទាន់មានកំណត់ត្រាកិរិយាមារយាទ ឬវិន័យនៅឡើយទេ
                  </div>
                ) : (
                  <div className="space-y-3">
                    {recordBook.recordEntries.map((re) => (
                      <div
                        key={re.id}
                        className="p-4 bg-gray-50 hover:bg-indigo-50/20 border border-gray-200 rounded-xl transition flex flex-col md:flex-row md:items-center justify-between gap-3"
                      >
                        <div className="space-y-1">
                          <div className="flex items-center gap-2">
                            <span
                              className={`px-2.5 py-0.5 rounded-full text-xs font-bold border font-khmer ${getEntryBadgeClass(
                                re.entryType
                              )}`}
                            >
                              {re.entryTypeLabel}
                            </span>
                            <span className="text-xs text-gray-400 font-mono">{re.entryDate}</span>
                          </div>
                          <p className="text-sm font-medium text-gray-800 font-khmer pt-1">
                            {re.description}
                          </p>
                        </div>
                        <div className="text-xs text-gray-500 font-khmer flex items-center gap-1.5 self-end md:self-center">
                          <UserCheck className="w-3.5 h-3.5 text-gray-400" />
                          <span>កត់ត្រាដោយ៖ {re.recordedByName || 'លោកគ្រូ/អ្នកគ្រូ'}</span>
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </div>

              {/* Section 3: Issued Certificates List */}
              <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
                <div className="flex items-center gap-2 mb-4">
                  <Medal className="w-5 h-5 text-amber-600" />
                  <h3 className="text-lg font-bold text-gray-900 font-khmer">
                    ៣. ប័ណ្ណសរសើរដែលទទួលបាន (Certificates & Awards Received)
                  </h3>
                </div>

                {recordBook.certificates.length === 0 ? (
                  <div className="p-8 text-center text-gray-400 font-khmer text-sm border-2 border-dashed border-gray-200 rounded-xl">
                    មិនទាន់មានប័ណ្ណសរសើរចេញជូនសិស្សនៅឡើយទេ
                  </div>
                ) : (
                  <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                    {recordBook.certificates.map((cert) => (
                      <div
                        key={cert.id}
                        className="p-4 bg-gradient-to-r from-amber-50/40 to-yellow-50/20 border border-amber-200 rounded-xl flex items-center gap-3.5"
                      >
                        <div className="w-12 h-12 rounded-xl bg-amber-100 text-amber-700 flex items-center justify-center font-bold text-xl flex-shrink-0 shadow-sm">
                          🎖️
                        </div>
                        <div>
                          <div className="flex items-center gap-2">
                            <span className="font-bold text-gray-900 font-khmer text-sm">
                              {cert.titleKm || cert.templateName}
                            </span>
                            <span className="px-2 py-0.5 bg-amber-100 text-amber-800 text-[10px] font-mono rounded font-bold">
                              {cert.serialNo}
                            </span>
                          </div>
                          <p className="text-xs text-gray-700 font-khmer mt-1">
                            {cert.reason}
                          </p>
                          <div className="text-[11px] text-gray-400 font-mono mt-1">
                            កាលបរិច្ឆេទចេញ៖ {cert.issuedDate}
                          </div>
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>
          )}
        </div>
      )}

      {/* Modal: Add Record Entry */}
      {showAddEntryModal && (
        <div className="fixed inset-0 bg-black/50 z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-xl space-y-4">
            <div className="flex items-center justify-between border-b border-gray-100 pb-3">
              <h3 className="text-lg font-bold text-gray-900 font-khmer">បន្ថែមកំណត់ត្រាសិស្សថ្មី</h3>
              <button
                onClick={() => setShowAddEntryModal(false)}
                className="text-gray-400 hover:text-gray-600 p-1"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <form onSubmit={handleAddEntry} className="space-y-4">
              <div>
                <label className="block text-xs font-medium text-gray-700 font-khmer mb-1">
                  ប្រភេទកំណត់ត្រា
                </label>
                <select
                  value={newEntryType}
                  onChange={(e) => setNewEntryType(e.target.value)}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 font-khmer bg-white"
                >
                  <option value="CONDUCT">កិរិយាមារយាទ (CONDUCT)</option>
                  <option value="AWARD">ការលើកសរសើរ / រង្វាន់ (AWARD)</option>
                  <option value="ACADEMIC">ការសិក្សា (ACADEMIC)</option>
                  <option value="TRANSFER">ការផ្ទេរការសិក្សា (TRANSFER)</option>
                  <option value="DISCIPLINE">វិន័យ (DISCIPLINE)</option>
                  <option value="HEALTH">សុខភាព (HEALTH)</option>
                </select>
              </div>

              <div>
                <label className="block text-xs font-medium text-gray-700 font-khmer mb-1">
                  កាលបរិច្ឆេទ
                </label>
                <input
                  type="date"
                  value={newEntryDate}
                  onChange={(e) => setNewEntryDate(e.target.value)}
                  required
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 font-mono"
                />
              </div>

              <div>
                <label className="block text-xs font-medium text-gray-700 font-khmer mb-1">
                  សេចក្តីពិពណ៌នា / ខ្លឹមសារកំណត់ត្រា
                </label>
                <textarea
                  rows={3}
                  value={newEntryDescription}
                  onChange={(e) => setNewEntryDescription(e.target.value)}
                  placeholder="បញ្ចូលព័ត៌មានលម្អិត..."
                  required
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 font-khmer"
                />
              </div>

              <div className="flex items-center justify-end gap-2 pt-3 border-t border-gray-100">
                <button
                  type="button"
                  onClick={() => setShowAddEntryModal(false)}
                  className="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 rounded-lg text-sm font-medium font-khmer transition"
                >
                  បោះបង់
                </button>
                <button
                  type="submit"
                  disabled={addRecordEntryMutation.isPending}
                  className="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg text-sm font-medium font-khmer shadow-sm transition disabled:opacity-50"
                >
                  {addRecordEntryMutation.isPending ? 'កំពុងរក្សាទុក...' : 'រក្សាទុក'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default StudyRecordsPage;
