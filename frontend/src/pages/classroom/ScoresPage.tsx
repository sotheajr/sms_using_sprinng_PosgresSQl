import React, { useState, useEffect, useRef } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  Award,
  BookOpen,
  Calendar,
  CheckCircle,
  Download,
  FileSpreadsheet,
  Lock,
  Unlock,
  Printer,
  RefreshCw,
  Search,
  Trophy,
  Upload,
  User,
  Users,
  AlertTriangle,
  FileText,
  Star,
  Medal,
  ChevronRight,
  GraduationCap,
  X,
} from 'lucide-react';
import { scoresApi } from '../../api/scores';
import { classroomApi } from '../../api/classroom';
import { useAuth } from '../../context/AuthContext';
import {
  ExamDto,
  GradingScaleDto,
  ScoreGridDto,
  ClassResultSheetDto,
  HonorRollItemDto,
  ReportCardDto,
  SchoolClassDto,
  ClassSubjectTeacherDto,
} from '../../types';

export const ScoresPage: React.FC = () => {
  const { user, hasAnyRole } = useAuth();
  const queryClient = useQueryClient();

  const isDirectorOrAdmin = hasAnyRole(['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN']);

  // Tabs: 'grid' | 'sheet' | 'honor' | 'card' | 'grading'
  const [activeTab, setActiveTab] = useState<'grid' | 'sheet' | 'honor' | 'card' | 'grading'>('grid');

  // Filter States
  const [selectedExamId, setSelectedExamId] = useState<number | undefined>(undefined);
  const [selectedClassId, setSelectedClassId] = useState<number | undefined>(undefined);
  const [selectedSubjectId, setSelectedSubjectId] = useState<number | undefined>(undefined);
  const [selectedEnrollmentId, setSelectedEnrollmentId] = useState<number | undefined>(undefined);
  const [topN, setTopN] = useState<number>(5);

  // Score grid editing local state: enrollmentId -> { scoreValue, notes }
  const [scoreInputs, setScoreInputs] = useState<Record<number, { scoreValue: string; notes: string }>>({});
  const inputRefs = useRef<(HTMLInputElement | null)[]>([]);

  // Unlock Modal
  const [isUnlockModalOpen, setIsUnlockModalOpen] = useState(false);
  const [unlockReason, setUnlockReason] = useState('');

  // Notifications
  const [successMsg, setSuccessMsg] = useState<string | null>(null);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  // Auto clear message after 5 seconds
  useEffect(() => {
    if (successMsg || errorMsg) {
      const timer = setTimeout(() => {
        setSuccessMsg(null);
        setErrorMsg(null);
      }, 5000);
      return () => clearTimeout(timer);
    }
  }, [successMsg, errorMsg]);

  // Excel Import
  const fileInputRef = useRef<HTMLInputElement | null>(null);

  // ===========================================================================
  // Queries
  // ===========================================================================

  const { data: exams = [] } = useQuery<ExamDto[]>({
    queryKey: ['exams'],
    queryFn: () => scoresApi.getExams(),
  });

  const { data: classesData } = useQuery({
    queryKey: ['classes'],
    queryFn: () => classroomApi.getClasses({ page: 0, size: 100 }),
  });
  const classes: SchoolClassDto[] = classesData?.content || [];

  const { data: gradingScales = [] } = useQuery<GradingScaleDto[]>({
    queryKey: ['gradingScales'],
    queryFn: () => scoresApi.getGradingScales(),
  });

  // Set default exam and class
  useEffect(() => {
    if (exams.length > 0 && !selectedExamId) {
      setSelectedExamId(exams[0].id);
    }
  }, [exams, selectedExamId]);

  useEffect(() => {
    if (classes.length > 0 && !selectedClassId) {
      setSelectedClassId(classes[0].id);
    }
  }, [classes, selectedClassId]);

  // Selected Class details for subjects
  const { data: classDetail } = useQuery({
    queryKey: ['classDetail', selectedClassId],
    queryFn: () => classroomApi.getClassById(selectedClassId!),
    enabled: !!selectedClassId,
  });

  const availableSubjects: ClassSubjectTeacherDto[] = classDetail?.subjects || [];

  useEffect(() => {
    if (availableSubjects.length > 0) {
      if (!selectedSubjectId || !availableSubjects.some((s: ClassSubjectTeacherDto) => s.subjectId === selectedSubjectId)) {
        setSelectedSubjectId(availableSubjects[0].subjectId);
      }
    } else {
      setSelectedSubjectId(undefined);
    }
  }, [availableSubjects, selectedSubjectId]);

  // Score Grid Query
  const {
    data: scoreGrid,
    isLoading: isLoadingGrid,
    refetch: refetchGrid,
  } = useQuery<ScoreGridDto>({
    queryKey: ['scoreGrid', selectedExamId, selectedClassId, selectedSubjectId],
    queryFn: () => scoresApi.getScoreGrid(selectedExamId!, selectedClassId!, selectedSubjectId!),
    enabled: !!selectedExamId && !!selectedClassId && !!selectedSubjectId && activeTab === 'grid',
  });

  const isLocked = Boolean(scoreGrid?.isLocked || (scoreGrid as any)?.locked);

  // Populate local scoreInputs from scoreGrid
  useEffect(() => {
    if (scoreGrid?.students) {
      const initial: Record<number, { scoreValue: string; notes: string }> = {};
      scoreGrid.students.forEach((stu) => {
        initial[stu.enrollmentId] = {
          scoreValue: stu.scoreValue !== null && stu.scoreValue !== undefined ? String(stu.scoreValue) : '',
          notes: stu.notes || '',
        };
      });
      setScoreInputs(initial);
      inputRefs.current = inputRefs.current.slice(0, scoreGrid.students.length);
    }
  }, [scoreGrid]);

  // Set default enrollment for report card
  useEffect(() => {
    if (scoreGrid?.students && scoreGrid.students.length > 0 && !selectedEnrollmentId) {
      setSelectedEnrollmentId(scoreGrid.students[0].enrollmentId);
    }
  }, [scoreGrid, selectedEnrollmentId]);

  // Class Result Sheet Query
  const {
    data: resultSheet,
    isLoading: isLoadingSheet,
    refetch: refetchSheet,
  } = useQuery<ClassResultSheetDto>({
    queryKey: ['classResultSheet', selectedExamId, selectedClassId],
    queryFn: () => scoresApi.getClassResultSheet(selectedExamId!, selectedClassId!),
    enabled: !!selectedExamId && !!selectedClassId && activeTab === 'sheet',
  });

  // Honor Roll Query
  const {
    data: honorRoll = [],
    isLoading: isLoadingHonor,
    refetch: refetchHonor,
  } = useQuery<HonorRollItemDto[]>({
    queryKey: ['honorRoll', selectedExamId, selectedClassId, topN],
    queryFn: () => scoresApi.getHonorRoll(selectedExamId, selectedClassId, undefined, topN),
    enabled: activeTab === 'honor',
  });

  // Report Card Query
  const {
    data: reportCard,
    isLoading: isLoadingCard,
  } = useQuery<ReportCardDto>({
    queryKey: ['reportCard', selectedExamId, selectedEnrollmentId],
    queryFn: () => scoresApi.getReportCard(selectedExamId!, selectedEnrollmentId!),
    enabled: !!selectedExamId && !!selectedEnrollmentId && activeTab === 'card',
  });

  // ===========================================================================
  // Mutations
  // ===========================================================================

  const saveScoresMutation = useMutation({
    mutationFn: scoresApi.saveScores,
    onSuccess: () => {
      setSuccessMsg('រក្សាទុកពិន្ទុដោយជោគជ័យ!');
      queryClient.invalidateQueries({ queryKey: ['scoreGrid'] });
      queryClient.invalidateQueries({ queryKey: ['classResultSheet'] });
      queryClient.invalidateQueries({ queryKey: ['honorRoll'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
    },
    onError: (err: any) => {
      const msg = err.response?.data?.messageKh || err.message || 'បរាជ័យក្នុងការរក្សាទុកពិន្ទុ!';
      setErrorMsg(msg);
    },
  });

  const lockMutation = useMutation({
    mutationFn: scoresApi.lockScores,
    onSuccess: () => {
      setSuccessMsg('ចាក់សោពិន្ទុដោយជោគជ័យ!');
      queryClient.invalidateQueries({ queryKey: ['scoreGrid'] });
      queryClient.invalidateQueries({ queryKey: ['classResultSheet'] });
    },
    onError: (err: any) => {
      setErrorMsg(err.response?.data?.messageKh || 'បរាជ័យក្នុងការចាក់សោពិន្ទុ!');
    },
  });

  const unlockMutation = useMutation({
    mutationFn: scoresApi.unlockScores,
    onSuccess: () => {
      setSuccessMsg('ដោះសោពិន្ទុដោយជោគជ័យ!');
      setIsUnlockModalOpen(false);
      setUnlockReason('');
      queryClient.invalidateQueries({ queryKey: ['scoreGrid'] });
      queryClient.invalidateQueries({ queryKey: ['classResultSheet'] });
    },
    onError: (err: any) => {
      setErrorMsg(err.response?.data?.messageKh || 'បរាជ័យក្នុងការដោះសោពិន្ទុ!');
    },
  });

  const computeMutation = useMutation({
    mutationFn: () => scoresApi.computeResults(selectedExamId!, selectedClassId!),
    onSuccess: () => {
      setSuccessMsg('គណនាចំណាត់ថ្នាក់ និងលទ្ធផលរួមដោយជោគជ័យ!');
      queryClient.invalidateQueries({ queryKey: ['classResultSheet'] });
      queryClient.invalidateQueries({ queryKey: ['honorRoll'] });
      queryClient.invalidateQueries({ queryKey: ['reportCard'] });
    },
    onError: (err: any) => {
      setErrorMsg(err.response?.data?.messageKh || 'បរាជ័យក្នុងការគណនាលទ្ធផល!');
    },
  });

  // ===========================================================================
  // Handlers
  // ===========================================================================

  const handleScoreChange = (enrollmentId: number, val: string) => {
    setScoreInputs((prev) => ({
      ...prev,
      [enrollmentId]: {
        ...prev[enrollmentId],
        scoreValue: val,
      },
    }));
  };

  const handleNotesChange = (enrollmentId: number, val: string) => {
    setScoreInputs((prev) => ({
      ...prev,
      [enrollmentId]: {
        ...prev[enrollmentId],
        notes: val,
      },
    }));
  };

  const handleSaveGrid = () => {
    if (!selectedExamId || !selectedClassId || !selectedSubjectId || !scoreGrid) return;

    const items = scoreGrid.students.map((stu) => {
      const input = scoreInputs[stu.enrollmentId];
      let val: number | null = null;
      if (input && input.scoreValue.trim() !== '') {
        val = parseFloat(input.scoreValue);
      }
      return {
        enrollmentId: stu.enrollmentId,
        scoreValue: val,
        notes: input?.notes || undefined,
      };
    });

    // Check client-side validation first
    for (const item of items) {
      if (item.scoreValue !== null && !isNaN(item.scoreValue)) {
        if (item.scoreValue < 0 || item.scoreValue > scoreGrid.maxScore) {
          setErrorMsg(
            `ពិន្ទុមិនត្រឹមត្រូវ! ពិន្ទុត្រូវតែនៅចន្លោះ ០ ដល់ ${scoreGrid.maxScore} (ពិន្ទុបញ្ចូល៖ ${item.scoreValue})`
          );
          return;
        }
      }
    }

    saveScoresMutation.mutate({
      examId: selectedExamId,
      classId: selectedClassId,
      subjectId: selectedSubjectId,
      items,
    });
  };

  const handleKeyDown = (e: React.KeyboardEvent, index: number) => {
    if (e.key === 'Enter' || e.key === 'ArrowDown') {
      e.preventDefault();
      if (index + 1 < inputRefs.current.length) {
        inputRefs.current[index + 1]?.focus();
      }
    } else if (e.key === 'ArrowUp') {
      e.preventDefault();
      if (index - 1 >= 0) {
        inputRefs.current[index - 1]?.focus();
      }
    }
  };

  const handleDownloadTemplate = async () => {
    if (!selectedExamId || !selectedClassId || !selectedSubjectId) return;
    try {
      const blob = await scoresApi.downloadScoreTemplate(selectedExamId, selectedClassId, selectedSubjectId);
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `score_template_${selectedClassId}_${selectedSubjectId}.xlsx`;
      document.body.appendChild(a);
      a.click();
      window.URL.revokeObjectURL(url);
      document.body.removeChild(a);
      setSuccessMsg('ទាញយកគំរូ Excel ជោគជ័យ!');
    } catch {
      setErrorMsg('បរាជ័យក្នុងការទាញយកគំរូ Excel!');
    }
  };

  const handleFileChange = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file || !selectedExamId || !selectedClassId || !selectedSubjectId) return;

    try {
      const res = await scoresApi.importScores(selectedExamId, selectedClassId, selectedSubjectId, file);
      if (res.success) {
        setSuccessMsg(res.message || 'នាំចូលពិន្ទុជោគជ័យ!');
        refetchGrid();
      } else if (res.errors && res.errors.length > 0) {
        setErrorMsg(`កំហុសក្នុងការនាំចូល៖ ${res.errors.join(', ')}`);
      }
    } catch (err: any) {
      setErrorMsg(err.response?.data?.messageKh || 'បរាជ័យក្នុងការនាំចូល Excel!');
    } finally {
      if (fileInputRef.current) fileInputRef.current.value = '';
    }
  };

  const handleExportSheet = async () => {
    if (!selectedExamId || !selectedClassId) return;
    try {
      const blob = await scoresApi.exportClassResultSheet(selectedExamId, selectedClassId);
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `class_result_sheet_${selectedClassId}.xlsx`;
      document.body.appendChild(a);
      a.click();
      window.URL.revokeObjectURL(url);
      document.body.removeChild(a);
      setSuccessMsg('នាំចេញតារាងពិន្ទុជោគជ័យ!');
    } catch {
      setErrorMsg('បរាជ័យក្នុងការនាំចេញតារាងពិន្ទុ!');
    }
  };

  const handlePrint = () => {
    window.print();
  };

  // Helper for Grade Letter Badge styling
  const getGradeBadge = (letter?: string) => {
    if (!letter) return <span className="text-slate-400 font-bold">-</span>;
    switch (letter.toUpperCase()) {
      case 'A':
        return <span className="px-2 py-0.5 rounded-full text-xs font-bold bg-emerald-500/20 text-emerald-300 border border-emerald-500/30">A</span>;
      case 'B':
        return <span className="px-2 py-0.5 rounded-full text-xs font-bold bg-blue-500/20 text-blue-300 border border-blue-500/30">B</span>;
      case 'C':
        return <span className="px-2 py-0.5 rounded-full text-xs font-bold bg-cyan-500/20 text-cyan-300 border border-cyan-500/30">C</span>;
      case 'D':
        return <span className="px-2 py-0.5 rounded-full text-xs font-bold bg-amber-500/20 text-amber-300 border border-amber-500/30">D</span>;
      case 'E':
        return <span className="px-2 py-0.5 rounded-full text-xs font-bold bg-orange-500/20 text-orange-300 border border-orange-500/30">E</span>;
      default:
        return <span className="px-2 py-0.5 rounded-full text-xs font-bold bg-red-500/20 text-red-300 border border-red-500/30">F</span>;
    }
  };

  const getRankBadge = (rank?: number) => {
    if (!rank) return <span>-</span>;
    if (rank === 1) {
      return (
        <span className="inline-flex items-center space-x-1 px-2.5 py-1 rounded-full text-xs font-extrabold bg-amber-500/20 text-amber-300 border border-amber-500/40">
          <span>🥇</span>
          <span>លេខ ១</span>
        </span>
      );
    }
    if (rank === 2) {
      return (
        <span className="inline-flex items-center space-x-1 px-2.5 py-1 rounded-full text-xs font-extrabold bg-slate-300/20 text-slate-200 border border-slate-300/40">
          <span>🥈</span>
          <span>លេខ ២</span>
        </span>
      );
    }
    if (rank === 3) {
      return (
        <span className="inline-flex items-center space-x-1 px-2.5 py-1 rounded-full text-xs font-extrabold bg-amber-700/20 text-amber-400 border border-amber-700/40">
          <span>🥉</span>
          <span>លេខ ៣</span>
        </span>
      );
    }
    return (
      <span className="px-2 py-0.5 rounded text-xs font-semibold bg-slate-800 text-slate-300">
        លេខ {rank}
      </span>
    );
  };

  return (
    <div className="space-y-6 pb-12 print:p-0 print:space-y-0">
      {/* Toast Alerts (Fixed top-right) */}
      <div className="fixed top-5 right-5 z-50 flex flex-col space-y-2 max-w-md pointer-events-none print:hidden">
        {successMsg && (
          <div className="pointer-events-auto p-3.5 bg-emerald-950 border border-emerald-500/50 rounded-xl text-emerald-200 text-xs font-medium shadow-xl flex items-center justify-between space-x-3">
            <div className="flex items-center space-x-2">
              <CheckCircle className="w-4 h-4 text-emerald-400 shrink-0" />
              <span>{successMsg}</span>
            </div>
            <button onClick={() => setSuccessMsg(null)} className="text-emerald-400 hover:text-white">
              <X className="w-4 h-4" />
            </button>
          </div>
        )}
        {errorMsg && (
          <div className="pointer-events-auto p-3.5 bg-red-950 border border-red-500/50 rounded-xl text-red-200 text-xs font-medium shadow-xl flex items-center justify-between space-x-3">
            <div className="flex items-center space-x-2">
              <AlertTriangle className="w-4 h-4 text-red-400 shrink-0" />
              <span>{errorMsg}</span>
            </div>
            <button onClick={() => setErrorMsg(null)} className="text-red-400 hover:text-white">
              <X className="w-4 h-4" />
            </button>
          </div>
        )}
      </div>

      {/* Page Header (Hidden on Print) */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 print:hidden">
        <div>
          <div className="flex items-center space-x-2 text-indigo-400 text-sm mb-1">
            <Award className="w-4 h-4" />
            <span>រដ្ឋបាលថ្នាក់រៀន</span>
            <ChevronRight className="w-3.5 h-3.5 text-slate-500" />
            <span className="text-slate-300 font-medium">ពិន្ទុ & ចំណាត់ថ្នាក់</span>
          </div>
          <h1 className="text-2xl font-bold text-white tracking-wide">
            គ្រប់គ្រងពិន្ទុ & ចំណាត់ថ្នាក់ (Scores & Ranking)
          </h1>
          <p className="text-sm text-slate-400 mt-1">
            កត់ត្រាពិន្ទុតាមមុខវិជ្ជា ចាក់សោ/ដោះសោពិន្ទុ គណនាចំណាត់ថ្នាក់ស្វ័យប្រវត្តិ តារាងកិត្តិយស និងព្រឹត្តិបត្រពិន្ទុផ្លូវការ
          </p>
        </div>

        {/* Global Quick Actions */}
        <div className="flex items-center space-x-2">
          {activeTab === 'sheet' && (
            <button
              onClick={() => computeMutation.mutate()}
              disabled={computeMutation.isPending || !selectedExamId || !selectedClassId}
              className="px-3.5 py-2 bg-gradient-to-r from-indigo-600 to-indigo-700 hover:from-indigo-500 hover:to-indigo-600 text-white rounded-lg text-sm font-medium flex items-center space-x-2 shadow-sm transition disabled:opacity-50"
            >
              <RefreshCw className={`w-4 h-4 ${computeMutation.isPending ? 'animate-spin' : ''}`} />
              <span>គណនាចំណាត់ថ្នាក់ឡើងវិញ</span>
            </button>
          )}

          {(activeTab === 'sheet' || activeTab === 'honor' || activeTab === 'card') && (
            <button
              onClick={handlePrint}
              className="px-3.5 py-2 bg-slate-800 hover:bg-slate-700 text-slate-200 border border-slate-700 rounded-lg text-sm font-medium flex items-center space-x-2 shadow-sm transition"
            >
              <Printer className="w-4 h-4 text-slate-300" />
              <span>បោះពុម្ព</span>
            </button>
          )}
        </div>
      </div>

      {/* Navigation Tabs (Hidden on Print) */}
      <div className="flex border-b border-slate-800 print:hidden overflow-x-auto">
        <button
          onClick={() => setActiveTab('grid')}
          className={`px-5 py-3 text-sm font-medium border-b-2 flex items-center space-x-2 whitespace-nowrap transition-colors ${
            activeTab === 'grid'
              ? 'border-indigo-500 text-indigo-400 bg-indigo-500/5'
              : 'border-transparent text-slate-400 hover:text-slate-200 hover:border-slate-700'
          }`}
        >
          <BookOpen className="w-4 h-4" />
          <span>កត់ត្រាពិន្ទុ (Score Entry)</span>
        </button>

        <button
          onClick={() => setActiveTab('sheet')}
          className={`px-5 py-3 text-sm font-medium border-b-2 flex items-center space-x-2 whitespace-nowrap transition-colors ${
            activeTab === 'sheet'
              ? 'border-indigo-500 text-indigo-400 bg-indigo-500/5'
              : 'border-transparent text-slate-400 hover:text-slate-200 hover:border-slate-700'
          }`}
        >
          <FileSpreadsheet className="w-4 h-4" />
          <span>តារាងពិន្ទុរួមប្រចាំថ្នាក់ (Class Result Sheet)</span>
        </button>

        <button
          onClick={() => setActiveTab('honor')}
          className={`px-5 py-3 text-sm font-medium border-b-2 flex items-center space-x-2 whitespace-nowrap transition-colors ${
            activeTab === 'honor'
              ? 'border-indigo-500 text-indigo-400 bg-indigo-500/5'
              : 'border-transparent text-slate-400 hover:text-slate-200 hover:border-slate-700'
          }`}
        >
          <Trophy className="w-4 h-4 text-amber-400" />
          <span>តារាងកិត្តិយស (Honor Roll)</span>
        </button>

        <button
          onClick={() => setActiveTab('card')}
          className={`px-5 py-3 text-sm font-medium border-b-2 flex items-center space-x-2 whitespace-nowrap transition-colors ${
            activeTab === 'card'
              ? 'border-indigo-500 text-indigo-400 bg-indigo-500/5'
              : 'border-transparent text-slate-400 hover:text-slate-200 hover:border-slate-700'
          }`}
        >
          <FileText className="w-4 h-4" />
          <span>ព្រឹត្តិបត្រពិន្ទុ / សន្លឹកពិន្ទុ (Report Card)</span>
        </button>

        <button
          onClick={() => setActiveTab('grading')}
          className={`px-5 py-3 text-sm font-medium border-b-2 flex items-center space-x-2 whitespace-nowrap transition-colors ${
            activeTab === 'grading'
              ? 'border-indigo-500 text-indigo-400 bg-indigo-500/5'
              : 'border-transparent text-slate-400 hover:text-slate-200 hover:border-slate-700'
          }`}
        >
          <GraduationCap className="w-4 h-4" />
          <span>កម្រិតពិន្ទុ & និទ្ទេស (Grading Scales)</span>
        </button>
      </div>

      {/* Filter Bar (Hidden on Print and on Grading Tab) */}
      {activeTab !== 'grading' && (
        <div className="bg-[#111c3a] border border-slate-800 rounded-xl p-4 shadow-sm print:hidden">
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
            {/* Exam Select */}
            <div>
              <label className="block text-xs font-medium text-slate-400 mb-1.5">
                ការប្រឡង (Examination)
              </label>
              <select
                value={selectedExamId || ''}
                onChange={(e) => setSelectedExamId(Number(e.target.value))}
                className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-slate-200 focus:outline-hidden focus:border-indigo-500"
              >
                {exams.map((ex: ExamDto) => (
                  <option key={ex.id} value={ex.id}>
                    {ex.name} ({ex.examType === 'MONTHLY' ? `ខែ ${ex.examMonth}` : ex.examType})
                  </option>
                ))}
              </select>
            </div>

            {/* Class Select */}
            <div>
              <label className="block text-xs font-medium text-slate-400 mb-1.5">
                ថ្នាក់រៀន (Class)
              </label>
              <select
                value={selectedClassId || ''}
                onChange={(e) => setSelectedClassId(Number(e.target.value))}
                className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-slate-200 focus:outline-hidden focus:border-indigo-500"
              >
                {classes.map((c: SchoolClassDto) => (
                  <option key={c.id} value={c.id}>
                    {c.name}
                  </option>
                ))}
              </select>
            </div>

            {/* Subject Select (For Grid Tab only) */}
            {activeTab === 'grid' && (
              <div>
                <label className="block text-xs font-medium text-slate-400 mb-1.5">
                  មុខវិជ្ជា (Subject)
                </label>
                <select
                  value={selectedSubjectId || ''}
                  onChange={(e) => setSelectedSubjectId(Number(e.target.value))}
                  disabled={availableSubjects.length === 0}
                  className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-slate-200 focus:outline-hidden focus:border-indigo-500 disabled:opacity-50"
                >
                  {availableSubjects.map((s: ClassSubjectTeacherDto) => (
                    <option key={s.subjectId} value={s.subjectId}>
                      {s.subjectNameKm} (មេគុណ: {s.coefficient})
                    </option>
                  ))}
                </select>
              </div>
            )}

            {/* Top N Select (For Honor Roll Tab only) */}
            {activeTab === 'honor' && (
              <div>
                <label className="block text-xs font-medium text-slate-400 mb-1.5">
                  ចំនួនសិស្សកំពូល (Top N)
                </label>
                <select
                  value={topN}
                  onChange={(e) => setTopN(Number(e.target.value))}
                  className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-slate-200 focus:outline-hidden focus:border-indigo-500"
                >
                  <option value={1}>កំពូល ១ នាក់ (Top 1)</option>
                  <option value={3}>កំពូល ៣ នាក់ (Top 3)</option>
                  <option value={5}>កំពូល ៥ នាក់ (Top 5)</option>
                  <option value={10}>កំពូល ១០ នាក់ (Top 10)</option>
                </select>
              </div>
            )}

            {/* Student Select (For Report Card Tab only) */}
            {activeTab === 'card' && (
              <div>
                <label className="block text-xs font-medium text-slate-400 mb-1.5">
                  សិស្សានុសិស្ស (Student)
                </label>
                <select
                  value={selectedEnrollmentId || ''}
                  onChange={(e) => setSelectedEnrollmentId(Number(e.target.value))}
                  className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-slate-200 focus:outline-hidden focus:border-indigo-500"
                >
                  {scoreGrid?.students?.map((s) => (
                    <option key={s.enrollmentId} value={s.enrollmentId}>
                      {s.studentCode} - {s.studentNameKm}
                    </option>
                  ))}
                </select>
              </div>
            )}

            {/* Info / Status Box */}
            <div className="flex items-end">
              {activeTab === 'grid' && scoreGrid && (
                <div className="w-full flex items-center justify-between p-2 rounded-lg bg-slate-900/60 border border-slate-800 text-xs text-slate-400">
                  <div>
                    <span>មេគុណ៖ </span>
                    <span className="text-indigo-400 font-bold">{scoreGrid.coefficient}</span>
                    <span className="mx-2">|</span>
                    <span>អតិបរមា៖ </span>
                    <span className="text-amber-400 font-bold">{scoreGrid.maxScore}</span>
                  </div>
                  <div>
                    {isLocked ? (
                      <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-red-500/20 text-red-300 border border-red-500/30 flex items-center space-x-1">
                        <Lock className="w-3 h-3" />
                        <span>បានចាក់សោ</span>
                      </span>
                    ) : (
                      <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-emerald-500/20 text-emerald-300 border border-emerald-500/30 flex items-center space-x-1">
                        <Unlock className="w-3 h-3" />
                        <span>មិនទាន់ចាក់សោ</span>
                      </span>
                    )}
                  </div>
                </div>
              )}
            </div>
          </div>
        </div>
      )}

      {/* =====================================================================
          TAB 1: Score Entry Grid
          ===================================================================== */}
      {activeTab === 'grid' && (
        <div className="space-y-4">
          {/* Lock Banner if locked */}
          {isLocked && (
            <div className="p-3.5 bg-red-950/40 border border-red-800/60 rounded-xl text-red-200 flex items-center justify-between text-sm">
              <div className="flex items-center space-x-3">
                <Lock className="w-5 h-5 text-red-400 shrink-0" />
                <div>
                  <p className="font-semibold text-white">
                    ពិន្ទុសម្រាប់ថ្នាក់រៀន និងការប្រឡងនេះត្រូវបានចាក់សោរួចហើយ (Scores Locked)
                  </p>
                  <p className="text-xs text-red-300/80 mt-0.5">
                    ចាក់សោដោយ៖ {scoreGrid?.lockedBy} នៅថ្ងៃ៖ {scoreGrid?.lockedAt ? new Date(scoreGrid.lockedAt).toLocaleString('km-KH') : ''}
                  </p>
                </div>
              </div>
              {isDirectorOrAdmin && (
                <button
                  onClick={() => setIsUnlockModalOpen(true)}
                  className="px-3 py-1.5 bg-red-600 hover:bg-red-500 text-white rounded-lg text-xs font-medium flex items-center space-x-1.5 transition"
                >
                  <Unlock className="w-3.5 h-3.5" />
                  <span>ដោះសោពិន្ទុ (Unlock)</span>
                </button>
              )}
            </div>
          )}

          {/* Action Toolbar */}
          <div className="flex flex-wrap items-center justify-between gap-3 bg-[#111c3a] border border-slate-800 rounded-xl p-3 shadow-sm">
            <div className="flex items-center space-x-2">
              <button
                onClick={handleDownloadTemplate}
                disabled={!selectedExamId || !selectedClassId || !selectedSubjectId}
                className="px-3 py-1.5 bg-slate-800 hover:bg-slate-700 text-slate-300 border border-slate-700 rounded-lg text-xs font-medium flex items-center space-x-1.5 transition disabled:opacity-50"
              >
                <Download className="w-3.5 h-3.5 text-slate-400" />
                <span>ទាញយកគំរូ Excel</span>
              </button>

              {!isLocked && (
                <>
                  <input
                    ref={fileInputRef}
                    type="file"
                    accept=".xlsx"
                    onChange={handleFileChange}
                    className="hidden"
                  />
                  <button
                    onClick={() => fileInputRef.current?.click()}
                    disabled={!selectedExamId || !selectedClassId || !selectedSubjectId}
                    className="px-3 py-1.5 bg-slate-800 hover:bg-slate-700 text-slate-300 border border-slate-700 rounded-lg text-xs font-medium flex items-center space-x-1.5 transition disabled:opacity-50"
                  >
                    <Upload className="w-3.5 h-3.5 text-indigo-400" />
                    <span>នាំចូលពី Excel</span>
                  </button>
                </>
              )}

              {isDirectorOrAdmin && (
                <>
                  {!isLocked ? (
                    <button
                      onClick={() =>
                        lockMutation.mutate({ examId: selectedExamId!, classId: selectedClassId! })
                      }
                      disabled={lockMutation.isPending || !selectedExamId || !selectedClassId}
                      className="px-3 py-1.5 bg-amber-600/20 hover:bg-amber-600/30 text-amber-300 border border-amber-500/30 rounded-lg text-xs font-medium flex items-center space-x-1.5 transition disabled:opacity-50"
                    >
                      <Lock className="w-3.5 h-3.5" />
                      <span>ចាក់សោពិន្ទុ</span>
                    </button>
                  ) : null}
                </>
              )}
            </div>

            {!isLocked && (
              <button
                onClick={handleSaveGrid}
                disabled={saveScoresMutation.isPending || !selectedExamId || !selectedClassId || !selectedSubjectId}
                className="px-4 py-2 bg-gradient-to-r from-emerald-600 to-emerald-700 hover:from-emerald-500 hover:to-emerald-600 text-white rounded-lg text-sm font-semibold flex items-center space-x-2 shadow-sm transition disabled:opacity-50"
              >
                <CheckCircle className="w-4 h-4" />
                <span>រក្សាទុកពិន្ទុ (Save Scores)</span>
              </button>
            )}
          </div>

          {/* Score Grid Table */}
          <div className="bg-[#111c3a] border border-slate-800 rounded-xl overflow-hidden shadow-sm">
            <div className="p-3 bg-slate-900/60 border-b border-slate-800 flex items-center justify-between text-xs text-slate-400">
              <span className="font-medium text-slate-300">
                គន្លឹះ៖ ប្រើប៊ូតុង Enter ឬ ព្រួញចុះក្រោម (↓) ដើម្បីរំកិលទៅសិស្សបន្ទាប់, ព្រួញឡើងលើ (↑) ទៅសិស្សមុន
              </span>
              <span>
                សិស្សសរុប៖ <strong className="text-white">{scoreGrid?.students?.length || 0}</strong> នាក់
              </span>
            </div>

            <div className="overflow-x-auto">
              <table className="w-full text-left text-sm text-slate-300">
                <thead className="bg-slate-900/80 text-xs font-semibold text-slate-400 border-b border-slate-800 uppercase">
                  <tr>
                    <th className="py-3 px-4 w-12 text-center">ល.រ</th>
                    <th className="py-3 px-4">អត្តលេខ</th>
                    <th className="py-3 px-4">ឈ្មោះសិស្ស</th>
                    <th className="py-3 px-4 text-center">ភេទ</th>
                    <th className="py-3 px-4 w-48">
                      ពិន្ទុ (អតិបរមា: {scoreGrid?.maxScore || 100})
                    </th>
                    <th className="py-3 px-4">កំណត់សម្គាល់</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-800/60">
                  {isLoadingGrid ? (
                    <tr>
                      <td colSpan={6} className="py-8 text-center text-slate-500">
                        កំពុងទាញយកបញ្ជីពិន្ទុ...
                      </td>
                    </tr>
                  ) : !scoreGrid || scoreGrid.students.length === 0 ? (
                    <tr>
                      <td colSpan={6} className="py-8 text-center text-slate-500">
                        មិនមានសិស្សក្នុងថ្នាក់រៀននេះឡើយ
                      </td>
                    </tr>
                  ) : (
                    scoreGrid.students.map((stu, idx) => {
                      const input = scoreInputs[stu.enrollmentId] || { scoreValue: '', notes: '' };
                      const numVal = parseFloat(input.scoreValue);
                      const isOver = !isNaN(numVal) && (numVal < 0 || numVal > (scoreGrid?.maxScore || 100));

                      return (
                        <tr
                          key={stu.enrollmentId}
                          className="hover:bg-slate-800/40 transition-colors"
                        >
                          <td className="py-3 px-4 text-center text-slate-500 font-medium">
                            {idx + 1}
                          </td>
                          <td className="py-3 px-4 font-mono text-xs text-indigo-300">
                            {stu.studentCode}
                          </td>
                          <td className="py-3 px-4">
                            <div className="flex items-center space-x-2.5">
                              {stu.photoUrl ? (
                                <img
                                  src={stu.photoUrl}
                                  alt=""
                                  className="w-7 h-7 rounded-full object-cover border border-slate-700"
                                />
                              ) : (
                                <div className="w-7 h-7 rounded-full bg-slate-800 border border-slate-700 flex items-center justify-center text-slate-400">
                                  <User className="w-3.5 h-3.5" />
                                </div>
                              )}
                              <div>
                                <span className="font-semibold text-white block">
                                  {stu.studentNameKm}
                                </span>
                                {stu.studentNameEn && (
                                  <span className="text-[11px] text-slate-400 block font-sans">
                                    {stu.studentNameEn}
                                  </span>
                                )}
                              </div>
                            </div>
                          </td>
                          <td className="py-3 px-4 text-center text-xs">
                            <span
                              className={`px-2 py-0.5 rounded-full text-[11px] font-semibold ${
                                stu.gender === 'FEMALE'
                                  ? 'bg-pink-500/20 text-pink-300'
                                  : 'bg-blue-500/20 text-blue-300'
                              }`}
                            >
                              {stu.gender === 'FEMALE' ? 'ស្រី' : 'ប្រុស'}
                            </span>
                          </td>
                          <td className="py-3 px-4">
                            <div className="relative">
                              <input
                                ref={(el) => {
                                  inputRefs.current[idx] = el;
                                }}
                                type="number"
                                step="0.5"
                                min="0"
                                max={scoreGrid?.maxScore || 100}
                                disabled={isLocked}
                                value={input.scoreValue}
                                onChange={(e) => handleScoreChange(stu.enrollmentId, e.target.value)}
                                onKeyDown={(e) => handleKeyDown(e, idx)}
                                placeholder="0.00"
                                className={`w-full bg-slate-900 border rounded-lg px-3 py-1.5 text-sm font-semibold transition focus:outline-hidden ${
                                  isOver
                                    ? 'border-red-500 text-red-400 focus:border-red-500 ring-1 ring-red-500'
                                    : 'border-slate-700 text-white focus:border-indigo-500'
                                } disabled:opacity-60 disabled:bg-slate-950`}
                              />
                              {isOver && (
                                <span className="absolute -bottom-4 left-1 text-[10px] text-red-400 font-medium">
                                  លើសអតិបរមា ({scoreGrid?.maxScore})!
                                </span>
                              )}
                            </div>
                          </td>
                          <td className="py-3 px-4">
                            <input
                              type="text"
                              disabled={isLocked}
                              value={input.notes}
                              onChange={(e) => handleNotesChange(stu.enrollmentId, e.target.value)}
                              placeholder="កំណត់សម្គាល់..."
                              className="w-full bg-slate-900 border border-slate-700 rounded-lg px-2.5 py-1 text-xs text-slate-300 focus:outline-hidden focus:border-indigo-500 disabled:opacity-60 disabled:bg-slate-950"
                            />
                          </td>
                        </tr>
                      );
                    })
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {/* =====================================================================
          TAB 2: Class Result Sheet (តារាងពិន្ទុរួមប្រចាំថ្នាក់)
          ===================================================================== */}
      {activeTab === 'sheet' && (
        <div className="space-y-4">
          {/* Toolbar */}
          <div className="flex flex-wrap items-center justify-between gap-3 bg-[#111c3a] border border-slate-800 rounded-xl p-3 shadow-sm print:hidden">
            <div className="flex items-center space-x-2">
              <span className="text-sm text-slate-400">
                ការប្រឡង៖ <strong className="text-white">{resultSheet?.examName}</strong>
              </span>
              <span className="text-slate-600">|</span>
              <span className="text-sm text-slate-400">
                ថ្នាក់៖ <strong className="text-indigo-400">{resultSheet?.className}</strong>
              </span>
            </div>

            <div className="flex items-center space-x-2">
              <button
                onClick={handleExportSheet}
                disabled={!selectedExamId || !selectedClassId}
                className="px-3.5 py-1.5 bg-slate-800 hover:bg-slate-700 text-slate-300 border border-slate-700 rounded-lg text-xs font-medium flex items-center space-x-1.5 transition"
              >
                <Download className="w-3.5 h-3.5 text-slate-400" />
                <span>នាំចេញ Excel</span>
              </button>

              <button
                onClick={() => computeMutation.mutate()}
                disabled={computeMutation.isPending || !selectedExamId || !selectedClassId}
                className="px-3.5 py-1.5 bg-indigo-600 hover:bg-indigo-500 text-white rounded-lg text-xs font-medium flex items-center space-x-1.5 transition disabled:opacity-50"
              >
                <RefreshCw className={`w-3.5 h-3.5 ${computeMutation.isPending ? 'animate-spin' : ''}`} />
                <span>គណនាឡើងវិញ</span>
              </button>
            </div>
          </div>

          {/* Result Matrix Table */}
          <div className="bg-[#111c3a] border border-slate-800 rounded-xl overflow-hidden shadow-sm print:border-none print:bg-white print:text-black">
            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs border-collapse">
                <thead className="bg-slate-900/90 text-slate-400 font-semibold border-b border-slate-800 print:bg-slate-100 print:text-black">
                  <tr>
                    <th className="py-2.5 px-3 text-center border-r border-slate-800/80">
                      ចំណាត់ថ្នាក់
                    </th>
                    <th className="py-2.5 px-3 border-r border-slate-800/80">អត្តលេខ</th>
                    <th className="py-2.5 px-3 border-r border-slate-800/80">ឈ្មោះសិស្ស</th>
                    <th className="py-2.5 px-3 text-center border-r border-slate-800/80">ភេទ</th>

                    {/* Subjects Header */}
                    {resultSheet?.subjects?.map((subj) => (
                      <th
                        key={subj.subjectId}
                        className="py-2.5 px-2.5 text-center border-r border-slate-800/80"
                      >
                        <div>{subj.nameKm}</div>
                        <div className="text-[10px] text-indigo-400 font-normal">
                          (x{subj.coefficient})
                        </div>
                      </th>
                    ))}

                    <th className="py-2.5 px-3 text-center font-bold text-white border-r border-slate-800/80 print:text-black">
                      ពិន្ទុសរុប
                    </th>
                    <th className="py-2.5 px-3 text-center font-bold text-indigo-400 border-r border-slate-800/80">
                      មធ្យមភាគ
                    </th>
                    <th className="py-2.5 px-3 text-center font-bold text-amber-400 border-r border-slate-800/80">
                      និទ្ទេស
                    </th>
                    <th className="py-2.5 px-3 text-center font-bold text-emerald-400">
                      លទ្ធផល
                    </th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-800/60 print:divide-slate-300">
                  {isLoadingSheet ? (
                    <tr>
                      <td colSpan={15} className="py-8 text-center text-slate-500">
                        កំពុងទាញយកតារាងពិន្ទុរួម...
                      </td>
                    </tr>
                  ) : !resultSheet || !resultSheet.rows || resultSheet.rows.length === 0 ? (
                    <tr>
                      <td colSpan={15} className="py-8 text-center text-slate-500">
                        មិនទាន់មានទិន្នន័យពិន្ទុឡើយ សូមបញ្ចូលពិន្ទុ និងចុច "គណនាចំណាត់ថ្នាក់"
                      </td>
                    </tr>
                  ) : (
                    resultSheet.rows.map((row) => (
                      <tr key={row.enrollmentId} className="hover:bg-slate-800/40 transition">
                        <td className="py-2.5 px-3 text-center font-bold border-r border-slate-800/60">
                          {getRankBadge(row.rankPosition)}
                        </td>
                        <td className="py-2.5 px-3 font-mono text-[11px] text-slate-400 border-r border-slate-800/60">
                          {row.studentCode}
                        </td>
                        <td className="py-2.5 px-3 font-medium text-white border-r border-slate-800/60 print:text-black">
                          {row.studentNameKm}
                        </td>
                        <td className="py-2.5 px-3 text-center border-r border-slate-800/60">
                          <span
                            className={`px-1.5 py-0.5 rounded text-[10px] font-semibold ${
                              row.gender === 'FEMALE' ? 'text-pink-300' : 'text-blue-300'
                            }`}
                          >
                            {row.gender === 'FEMALE' ? 'ស្រី' : 'ប្រុស'}
                          </span>
                        </td>

                        {/* Subject Scores */}
                        {resultSheet.subjects?.map((subj) => {
                          const s = row.subjectScores ? row.subjectScores[subj.subjectId] : undefined;
                          return (
                            <td
                              key={subj.subjectId}
                              className="py-2.5 px-2.5 text-center font-mono border-r border-slate-800/60"
                            >
                              {s !== undefined ? s : <span className="text-slate-600">-</span>}
                            </td>
                          );
                        })}

                        <td className="py-2.5 px-3 text-center font-bold font-mono text-white border-r border-slate-800/60 print:text-black">
                          {row.totalScore !== undefined ? row.totalScore : '-'}
                        </td>
                        <td className="py-2.5 px-3 text-center font-bold font-mono text-indigo-300 border-r border-slate-800/60">
                          {row.averageScore !== undefined ? row.averageScore : '-'}
                        </td>
                        <td className="py-2.5 px-3 text-center border-r border-slate-800/60">
                          {getGradeBadge(row.gradeLetter)}
                        </td>
                        <td className="py-2.5 px-3 text-center">
                          {row.passed ? (
                            <span className="text-emerald-400 font-bold">ជាប់</span>
                          ) : (
                            <span className="text-red-400 font-bold">ធ្លាក់</span>
                          )}
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {/* =====================================================================
          TAB 3: Honor Roll (តារាងកិត្តិយស)
          ===================================================================== */}
      {activeTab === 'honor' && (
        <div className="space-y-6">
          <div className="text-center max-w-xl mx-auto space-y-1">
            <div className="inline-flex items-center space-x-2 px-3 py-1 rounded-full bg-amber-500/10 border border-amber-500/30 text-amber-300 text-xs font-semibold">
              <Trophy className="w-4 h-4 text-amber-400" />
              <span>កិត្តិយស & ការលើកទឹកចិត្ត</span>
            </div>
            <h2 className="text-2xl font-bold text-white tracking-wide">
              តារាងកិត្តិយសសិស្សឆ្នើម (Honor Roll)
            </h2>
            <p className="text-xs text-slate-400">
              សិស្សានុសិស្សដែលមានស្នាដៃ និងលទ្ធផលសិក្សាខ្ពស់ជាងគេក្នុងការប្រឡង
            </p>
          </div>

          {isLoadingHonor ? (
            <div className="py-12 text-center text-slate-500">កំពុងទាញយកតារាងកិត្តិយស...</div>
          ) : honorRoll.length === 0 ? (
            <div className="py-12 text-center text-slate-500 bg-[#111c3a] border border-slate-800 rounded-xl">
              មិនទាន់មានទិន្នន័យតារាងកិត្តិយសនៅឡើយទេ សូមចុច "គណនាចំណាត់ថ្នាក់" ក្នុងផ្ទាំងតារាងពិន្ទុរួម
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
              {honorRoll.map((h) => {
                const isGold = h.rankPosition === 1;
                const isSilver = h.rankPosition === 2;
                const isBronze = h.rankPosition === 3;

                return (
                  <div
                    key={h.id}
                    className={`relative overflow-hidden rounded-2xl border p-6 shadow-lg transition transform hover:-translate-y-1 ${
                      isGold
                        ? 'bg-gradient-to-b from-amber-950/40 via-[#111c3a] to-[#0c142b] border-amber-500/50'
                        : isSilver
                        ? 'bg-gradient-to-b from-slate-800/40 via-[#111c3a] to-[#0c142b] border-slate-400/40'
                        : isBronze
                        ? 'bg-gradient-to-b from-amber-900/30 via-[#111c3a] to-[#0c142b] border-amber-700/40'
                        : 'bg-[#111c3a] border-slate-800'
                    }`}
                  >
                    {/* Top Ribbon */}
                    <div className="flex items-center justify-between mb-4">
                      <div className="flex items-center space-x-1.5">
                        {isGold && <span className="text-2xl">🥇</span>}
                        {isSilver && <span className="text-2xl">🥈</span>}
                        {isBronze && <span className="text-2xl">🥉</span>}
                        <span className="font-extrabold text-sm text-amber-300">
                          {h.honorTitleKm}
                        </span>
                      </div>
                      <div>{getGradeBadge(h.gradeLetter)}</div>
                    </div>

                    {/* Student Info */}
                    <div className="flex items-center space-x-4 mb-4">
                      {h.photoUrl ? (
                        <img
                          src={h.photoUrl}
                          alt=""
                          className="w-16 h-16 rounded-full object-cover border-2 border-amber-400 shadow-md"
                        />
                      ) : (
                        <div className="w-16 h-16 rounded-full bg-slate-800 border-2 border-slate-700 flex items-center justify-center text-slate-400">
                          <User className="w-8 h-8" />
                        </div>
                      )}
                      <div>
                        <h3 className="text-lg font-bold text-white tracking-wide">
                          {h.studentNameKm}
                        </h3>
                        {h.studentNameEn && (
                          <p className="text-xs text-slate-400 font-sans">{h.studentNameEn}</p>
                        )}
                        <p className="text-xs font-mono text-indigo-400 mt-0.5">{h.studentCode}</p>
                        <p className="text-xs text-slate-400 mt-0.5">ថ្នាក់៖ {h.className}</p>
                      </div>
                    </div>

                    {/* Score stats */}
                    <div className="grid grid-cols-2 gap-2 p-3 bg-slate-900/80 rounded-xl border border-slate-800/80 text-center">
                      <div>
                        <span className="text-[11px] text-slate-400 block">ពិន្ទុសរុប</span>
                        <span className="text-base font-bold font-mono text-white">
                          {h.totalScore}
                        </span>
                      </div>
                      <div>
                        <span className="text-[11px] text-slate-400 block">មធ្យមភាគ</span>
                        <span className="text-base font-bold font-mono text-indigo-400">
                          {h.averageScore}
                        </span>
                      </div>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>
      )}

      {/* =====================================================================
          TAB 4: Printable Khmer Report Card (ព្រឹត្តិបត្រពិន្ទុ)
          ===================================================================== */}
      {activeTab === 'card' && (
        <div className="space-y-4">
          <div className="flex justify-end print:hidden">
            <button
              onClick={handlePrint}
              className="px-4 py-2 bg-indigo-600 hover:bg-indigo-500 text-white rounded-lg text-sm font-semibold flex items-center space-x-2 shadow-sm transition"
            >
              <Printer className="w-4 h-4" />
              <span>បោះពុម្ពព្រឹត្តិបត្រពិន្ទុ (Print Report Card)</span>
            </button>
          </div>

          {isLoadingCard ? (
            <div className="py-12 text-center text-slate-500">កំពុងទាញយកព្រឹត្តិបត្រពិន្ទុ...</div>
          ) : !reportCard ? (
            <div className="py-12 text-center text-slate-500 bg-[#111c3a] border border-slate-800 rounded-xl">
              មិនមានទិន្នន័យព្រឹត្តិបត្រពិន្ទុសម្រាប់សិស្សនេះឡើយ
            </div>
          ) : (
            /* Printable Container */
            <div className="bg-white text-slate-900 rounded-xl p-8 max-w-4xl mx-auto shadow-md border border-slate-200 print:shadow-none print:border-none print:p-0 print:max-w-none">
              {/* National Motto */}
              <div className="text-center space-y-1 mb-6">
                <h4 className="text-sm font-bold text-slate-800 font-khmer">
                  ព្រះរាជាណាចក្រកម្ពុជា
                </h4>
                <h5 className="text-xs font-semibold text-slate-700 font-khmer">
                  ជាតិ សាសនា ព្រះមហាក្សត្រ
                </h5>
                <div className="w-24 h-0.5 bg-amber-500 mx-auto mt-1" />
              </div>

              {/* School Header */}
              <div className="flex items-start justify-between border-b border-slate-200 pb-4 mb-6">
                <div className="flex items-center space-x-4">
                  {reportCard.logoUrl && (
                    <img
                      src={reportCard.logoUrl}
                      alt="Logo"
                      className="w-16 h-16 object-contain rounded-md"
                    />
                  )}
                  <div>
                    <h2 className="text-lg font-bold text-indigo-950 font-khmer">
                      {reportCard.schoolNameKm || 'សាលារៀន ជំនាន់ថ្មី'}
                    </h2>
                    <h3 className="text-xs font-semibold text-slate-600">
                      {reportCard.schoolNameEn || 'NEW GENERATION SCHOOL'}
                    </h3>
                    <p className="text-[11px] text-slate-500 mt-1">{reportCard.address}</p>
                    <p className="text-[11px] text-slate-500">ទូរស័ព្ទ៖ {reportCard.phone}</p>
                  </div>
                </div>

                <div className="text-right">
                  <div className="inline-block px-3 py-1 bg-indigo-50 border border-indigo-200 rounded-lg text-center">
                    <span className="text-xs font-bold text-indigo-900 block font-khmer">
                      ព្រឹត្តិបត្រពិន្ទុសិស្ស
                    </span>
                    <span className="text-[10px] text-indigo-700 font-mono">
                      {reportCard.examName}
                    </span>
                  </div>
                </div>
              </div>

              {/* Student Info Box */}
              <div className="grid grid-cols-2 md:grid-cols-4 gap-4 p-4 bg-slate-50 rounded-lg border border-slate-200 text-xs mb-6">
                <div>
                  <span className="text-slate-500 block">អត្តលេខសិស្ស៖</span>
                  <strong className="text-slate-900 font-mono text-sm">{reportCard.studentCode}</strong>
                </div>
                <div>
                  <span className="text-slate-500 block">ឈ្មោះសិស្ស (ខ្មែរ)៖</span>
                  <strong className="text-slate-900 text-sm font-khmer">{reportCard.studentNameKm}</strong>
                </div>
                <div>
                  <span className="text-slate-500 block">ឈ្មោះឡាតាំង៖</span>
                  <strong className="text-slate-900 font-sans">{reportCard.studentNameEn || '-'}</strong>
                </div>
                <div>
                  <span className="text-slate-500 block">ភេទ៖</span>
                  <strong className="text-slate-900">
                    {reportCard.gender === 'FEMALE' ? 'ស្រី' : 'ប្រុស'}
                  </strong>
                </div>
                <div>
                  <span className="text-slate-500 block">ថ្នាក់រៀន៖</span>
                  <strong className="text-indigo-900">{reportCard.className}</strong>
                </div>
                <div>
                  <span className="text-slate-500 block">ឆ្នាំសិក្សា៖</span>
                  <strong className="text-slate-900">{reportCard.academicYearName}</strong>
                </div>
                <div>
                  <span className="text-slate-500 block">ឆមាស៖</span>
                  <strong className="text-slate-900">{reportCard.termName || '-'}</strong>
                </div>
                <div>
                  <span className="text-slate-500 block">គ្រូបន្ទុកថ្នាក់៖</span>
                  <strong className="text-slate-900 font-khmer">
                    {reportCard.homeroomTeacherName || '-'}
                  </strong>
                </div>
              </div>

              {/* Subject Breakdown Table */}
              <div className="mb-6">
                <table className="w-full text-left text-xs border border-slate-300">
                  <thead className="bg-slate-100 font-semibold text-slate-700 border-b border-slate-300">
                    <tr>
                      <th className="py-2 px-3 border-r border-slate-300">មុខវិជ្ជាសិក្សា</th>
                      <th className="py-2 px-2 text-center border-r border-slate-300">មេគុណ</th>
                      <th className="py-2 px-2 text-center border-r border-slate-300">ពិន្ទុទទួលបាន</th>
                      <th className="py-2 px-2 text-center border-r border-slate-300">ពិន្ទុគុណមេគុណ</th>
                      <th className="py-2 px-2 text-center border-r border-slate-300">និទ្ទេស</th>
                      <th className="py-2 px-3">គ្រូបង្រៀន</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-200">
                    {reportCard.subjects?.map((subj) => (
                      <tr key={subj.subjectId}>
                        <td className="py-2 px-3 font-medium text-slate-800 border-r border-slate-200">
                          {subj.subjectNameKm}
                        </td>
                        <td className="py-2 px-2 text-center font-mono border-r border-slate-200">
                          {subj.coefficient}
                        </td>
                        <td className="py-2 px-2 text-center font-bold font-mono border-r border-slate-200">
                          {subj.scoreValue !== undefined ? subj.scoreValue : '-'}
                        </td>
                        <td className="py-2 px-2 text-center font-mono text-indigo-900 border-r border-slate-200">
                          {subj.weightedScore !== undefined ? subj.weightedScore : '-'}
                        </td>
                        <td className="py-2 px-2 text-center font-bold border-r border-slate-200">
                          {subj.gradeLetter || '-'}
                        </td>
                        <td className="py-2 px-3 text-slate-600 font-khmer">
                          {subj.teacherName || '-'}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>

              {/* Overall Summary & Attendance Grid */}
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4 mb-8">
                {/* Score Summary Box */}
                <div className="p-3.5 bg-indigo-50/60 rounded-lg border border-indigo-200 text-xs space-y-1.5">
                  <h5 className="font-bold text-indigo-950 font-khmer mb-1">
                    លទ្ធផលរួមនៃការប្រឡង
                  </h5>
                  <div className="flex justify-between">
                    <span className="text-slate-600">ពិន្ទុសរុប៖</span>
                    <strong className="font-mono text-sm text-slate-900">
                      {reportCard.totalScore}
                    </strong>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-slate-600">មធ្យមភាគ៖</span>
                    <strong className="font-mono text-sm text-indigo-900">
                      {reportCard.averageScore}
                    </strong>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-slate-600">ចំណាត់ថ្នាក់ក្នុងថ្នាក់៖</span>
                    <strong className="font-khmer text-sm text-amber-700">
                      លេខ {reportCard.rankPosition} (ក្នុងចំណោម {reportCard.totalStudentsInClass || 0} នាក់)
                    </strong>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-slate-600">និទ្ទេសរួម៖</span>
                    <strong className="font-khmer text-sm text-emerald-800">
                      {reportCard.gradeLetter} ({reportCard.descriptionKm || 'ល្អប្រសើរ'})
                    </strong>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-slate-600">លទ្ធផល៖</span>
                    <strong
                      className={`text-sm ${
                        reportCard.passed ? 'text-emerald-700' : 'text-red-700'
                      }`}
                    >
                      {reportCard.passed ? 'ជាប់ (Passed)' : 'ធ្លាក់ (Failed)'}
                    </strong>
                  </div>
                </div>

                {/* Attendance Summary Box */}
                <div className="p-3.5 bg-slate-50 rounded-lg border border-slate-200 text-xs space-y-1.5">
                  <h5 className="font-bold text-slate-800 font-khmer mb-1">
                    ស្ថិតិវត្តមានសិស្ស
                  </h5>
                  <div className="flex justify-between">
                    <span className="text-slate-600">វត្តមាន (Present)៖</span>
                    <span className="font-mono font-bold text-emerald-700">
                      {reportCard.attendancePresentCount} ថ្ងៃ
                    </span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-slate-600">អវត្តមានឥតច្បាប់ (Absent)៖</span>
                    <span className="font-mono font-bold text-red-700">
                      {reportCard.attendanceAbsentCount} ថ្ងៃ
                    </span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-slate-600">មានច្បាប់ (Permission)៖</span>
                    <span className="font-mono font-bold text-amber-700">
                      {reportCard.attendancePermissionCount} ថ្ងៃ
                    </span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-slate-600">យឺត (Late)៖</span>
                    <span className="font-mono font-bold text-orange-700">
                      {reportCard.attendanceLateCount} លើក
                    </span>
                  </div>
                </div>
              </div>

              {/* Signatures Section */}
              <div className="grid grid-cols-3 gap-4 text-center text-xs pt-6 border-t border-slate-300">
                <div>
                  <p className="font-semibold text-slate-700 font-khmer">
                    ហត្ថលេខាអាណាព្យាបាល
                  </p>
                  <p className="text-[10px] text-slate-400 mt-1">កាលបរិច្ឆេទ៖ ......./......./...........</p>
                  <div className="h-16" />
                  <p className="text-slate-500 font-khmer">................................................</p>
                </div>

                <div>
                  <p className="font-semibold text-slate-700 font-khmer">
                    ហត្ថលេខាគ្រូបន្ទុកថ្នាក់
                  </p>
                  <p className="text-[10px] text-slate-400 mt-1">កាលបរិច្ឆេទ៖ ......./......./...........</p>
                  <div className="h-16" />
                  <p className="font-bold text-slate-800 font-khmer">
                    {reportCard.homeroomTeacherName || '................................................'}
                  </p>
                </div>

                <div>
                  <p className="font-semibold text-slate-700 font-khmer">
                    ហត្ថលេខានិងត្រានាយកសាលា
                  </p>
                  <p className="text-[10px] text-slate-400 mt-1">កាលបរិច្ឆេទ៖ ......./......./...........</p>
                  <div className="h-16 flex items-center justify-center">
                    {reportCard.stampUrl && (
                      <img src={reportCard.stampUrl} alt="Stamp" className="h-14 object-contain" />
                    )}
                  </div>
                  <p className="font-bold text-slate-800 font-khmer">
                    {reportCard.directorName || 'ឯកឧត្តម បណ្ឌិត នាយកសាលា'}
                  </p>
                </div>
              </div>
            </div>
          )}
        </div>
      )}

      {/* =====================================================================
          TAB 5: Grading Scales (កម្រិតពិន្ទុ & និទ្ទេស)
          ===================================================================== */}
      {activeTab === 'grading' && (
        <div className="bg-[#111c3a] border border-slate-800 rounded-xl overflow-hidden shadow-sm">
          <div className="p-4 border-b border-slate-800">
            <h3 className="text-base font-bold text-white tracking-wide">
              កម្រិតពិន្ទុ និងនិទ្ទេសស្តង់ដារជាតិកម្ពុជា (Grading Scales)
            </h3>
            <p className="text-xs text-slate-400 mt-0.5">
              ប្រព័ន្ធវាយតម្លៃលទ្ធផលសិក្សាតាមក្រសួងអប់រំ យុវជន និងកីឡា
            </p>
          </div>

          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm text-slate-300">
              <thead className="bg-slate-900/80 text-xs font-semibold text-slate-400 border-b border-slate-800 uppercase">
                <tr>
                  <th className="py-3 px-4">លំដាប់</th>
                  <th className="py-3 px-4 text-center">និទ្ទេស</th>
                  <th className="py-3 px-4">ពិន្ទុអប្បបរមា</th>
                  <th className="py-3 px-4">ពិន្ទុអតិបរមា</th>
                  <th className="py-3 px-4">ការវាយតម្លៃ (ខ្មែរ)</th>
                  <th className="py-3 px-4 text-center">GPA</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800/60">
                {gradingScales.map((gs) => (
                  <tr key={gs.id} className="hover:bg-slate-800/40 transition">
                    <td className="py-3 px-4 text-slate-500 font-mono">{gs.sortOrder}</td>
                    <td className="py-3 px-4 text-center">{getGradeBadge(gs.gradeLetter)}</td>
                    <td className="py-3 px-4 font-mono font-semibold text-slate-200">{gs.minScore}</td>
                    <td className="py-3 px-4 font-mono font-semibold text-slate-200">{gs.maxScore}</td>
                    <td className="py-3 px-4 font-semibold text-white">{gs.descriptionKm}</td>
                    <td className="py-3 px-4 text-center font-mono font-bold text-indigo-400">
                      {gs.gpaValue}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* Unlock Reason Modal */}
      {isUnlockModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/70 backdrop-blur-xs p-4">
          <div className="bg-[#111c3a] border border-slate-800 rounded-2xl w-full max-w-md p-6 shadow-2xl space-y-4">
            <div className="flex items-center space-x-3 text-red-400">
              <div className="p-2.5 bg-red-500/10 rounded-xl">
                <Unlock className="w-6 h-6" />
              </div>
              <div>
                <h3 className="text-lg font-bold text-white">ដោះសោពិន្ទុ (Unlock Scores)</h3>
                <p className="text-xs text-slate-400">តម្រូវឱ្យបញ្ជាក់មូលហេតុសម្រាប់ការកត់ត្រាសវនកម្ម</p>
              </div>
            </div>

            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1.5">
                មូលហេតុនៃការដោះសោពិន្ទុ <span className="text-red-400">*</span>
              </label>
              <textarea
                rows={3}
                value={unlockReason}
                onChange={(e) => setUnlockReason(e.target.value)}
                placeholder="ឧ. កែតម្រូវពិន្ទុមុខវិជ្ជាភាសាខ្មែរតាមសំណើគ្រូបន្ទុកថ្នាក់..."
                className="w-full bg-slate-900 border border-slate-700 rounded-xl px-3 py-2 text-sm text-slate-200 focus:outline-hidden focus:border-red-500"
              />
            </div>

            <div className="flex justify-end space-x-3 pt-2">
              <button
                onClick={() => {
                  setIsUnlockModalOpen(false);
                  setUnlockReason('');
                }}
                className="px-4 py-2 bg-slate-800 hover:bg-slate-700 text-slate-300 rounded-xl text-xs font-semibold transition"
              >
                បោះបង់
              </button>
              <button
                onClick={() =>
                  unlockMutation.mutate({
                    examId: selectedExamId!,
                    classId: selectedClassId!,
                    reason: unlockReason,
                  })
                }
                disabled={unlockMutation.isPending || !unlockReason.trim()}
                className="px-4 py-2 bg-red-600 hover:bg-red-500 text-white rounded-xl text-xs font-semibold flex items-center space-x-1.5 transition disabled:opacity-50"
              >
                <Unlock className="w-3.5 h-3.5" />
                <span>បញ្ជាក់ការដោះសោ</span>
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
