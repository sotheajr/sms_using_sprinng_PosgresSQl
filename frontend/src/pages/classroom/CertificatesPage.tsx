import React, { useState, useEffect } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  Medal,
  Award,
  Trophy,
  Palette,
  Eye,
  CheckCircle2,
  Printer,
  RefreshCw,
  Search,
  Plus,
  X,
  FileCheck,
  AlertCircle,
  Sparkles,
  Users,
  Calendar,
  GraduationCap,
  School,
  Stamp,
  PenTool,
  Check,
} from 'lucide-react';
import { certificatesApi } from '../../api/tracking';
import { scoresApi } from '../../api/scores';
import { classroomApi } from '../../api/classroom';
import { studentsApi } from '../../api/students';
import { useAuth } from '../../context/AuthContext';
import {
  CertificateTemplateDto,
  CreateCertificateTemplateRequest,
  CertificateIssueDto,
  BatchIssueCertificateRequest,
  CertificatePreviewRequest,
  ExamDto,
  SchoolClassDto,
  HonorRollItemDto,
  StudentDto,
} from '../../types';

export const CertificatesPage: React.FC = () => {
  const { user, hasAnyRole } = useAuth();
  const queryClient = useQueryClient();

  const isDirectorOrAdmin = hasAnyRole(['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN']);

  // Tabs: 'designer' | 'batch' | 'issued'
  const [activeTab, setActiveTab] = useState<'designer' | 'batch' | 'issued'>('designer');

  // Notification Banner
  const [notification, setNotification] = useState<{ type: 'success' | 'error'; message: string } | null>(null);

  // ==========================================
  // TAB 1: DESIGNER & LIVE PREVIEW STATE
  // ==========================================
  const [selectedTemplateId, setSelectedTemplateId] = useState<number | null>(null);
  const [templateName, setTemplateName] = useState<string>('ប័ណ្ណសរសើរសិស្សឆ្នើមប្រចាំខែ');
  const [titleKm, setTitleKm] = useState<string>('ប័ណ្ណសរសើរ');
  const [textKm, setTextKm] = useState<string>(
    'គណៈគ្រប់គ្រងសាលារៀន សូមសម្តែងនូវការកោតសរសើរ និងលើកទឹកចិត្តយ៉ាងកក់ក្តៅចំពោះ សិស្ស {student_name} នៃ {class_name} ដែលបានខិតខំប្រឹងប្រែងសិក្សា និងទទួលបានជ័យលាភី {reason} ក្នុងឆ្នាំសិក្សា {academic_year}។'
  );
  const [includeStamp, setIncludeStamp] = useState<boolean>(true);
  const [includeSignature, setIncludeSignature] = useState<boolean>(true);
  const [borderTheme, setBorderTheme] = useState<'gold' | 'emerald' | 'blue'>('gold');

  // Preview sample student
  const [previewStudentId, setPreviewStudentId] = useState<number | null>(null);
  const [previewReason, setPreviewReason] = useState<string>('ចំណាត់ថ្នាក់លេខ ១ ប្រចាំខែ');

  // ==========================================
  // TAB 2: BATCH ISSUE STATE
  // ==========================================
  const [batchExamId, setBatchExamId] = useState<number | null>(null);
  const [batchClassId, setBatchClassId] = useState<number | null>(null);
  const [batchTemplateId, setBatchTemplateId] = useState<number | null>(null);
  const [batchReasonTemplate, setBatchReasonTemplate] = useState<string>('ទទួលបានចំណាត់ថ្នាក់ {rank} ក្នុងការប្រឡង');
  const [selectedStudentIds, setSelectedStudentIds] = useState<number[]>([]);

  // ==========================================
  // QUERIES
  // ==========================================

  // 1. Fetch Templates
  const { data: templates = [], refetch: refetchTemplates } = useQuery({
    queryKey: ['certificateTemplates'],
    queryFn: () => certificatesApi.getAllTemplates(),
  });

  useEffect(() => {
    if (templates.length > 0 && selectedTemplateId === null) {
      setSelectedTemplateId(templates[0].id);
      setBatchTemplateId(templates[0].id);
    }
  }, [templates, selectedTemplateId]);

  // Load selected template into designer form
  useEffect(() => {
    if (selectedTemplateId) {
      const tmpl = templates.find((t) => t.id === selectedTemplateId);
      if (tmpl) {
        setTemplateName(tmpl.name);
        setTitleKm(tmpl.titleKm);
        setTextKm(tmpl.textKm);
        setIncludeStamp(tmpl.includeStamp === 1);
        setIncludeSignature(tmpl.includeSignature === 1);
        try {
          const layout = JSON.parse(tmpl.layoutJson || '{}');
          if (layout.theme) setBorderTheme(layout.theme);
        } catch (e) {}
      }
    }
  }, [selectedTemplateId, templates]);

  // 2. Fetch Exams (for Batch Issue)
  const { data: exams = [] } = useQuery({
    queryKey: ['exams'],
    queryFn: () => scoresApi.getExams(),
  });

  useEffect(() => {
    if (exams.length > 0 && batchExamId === null) {
      setBatchExamId(exams[0].id);
    }
  }, [exams, batchExamId]);

  // 3. Fetch Classes
  const { data: classesData } = useQuery({
    queryKey: ['classes'],
    queryFn: () => classroomApi.getClasses({ size: 100 }),
  });
  const classes = classesData?.content || [];

  useEffect(() => {
    if (classes.length > 0 && batchClassId === null) {
      setBatchClassId(classes[0].id);
    }
  }, [classes, batchClassId]);

  // 4. Fetch All Students (for Designer sample preview)
  const { data: studentsData } = useQuery({
    queryKey: ['allStudents'],
    queryFn: () => studentsApi.searchStudents({ size: 50 }),
  });
  const allStudents = studentsData?.content || [];

  useEffect(() => {
    if (allStudents.length > 0 && previewStudentId === null) {
      setPreviewStudentId(allStudents[0].id);
    }
  }, [allStudents, previewStudentId]);

  // 5. Fetch Honor Roll Students for Selected Exam and Class
  const {
    data: honorRoll = [],
    isLoading: isLoadingHonorRoll,
    refetch: refetchHonorRoll,
  } = useQuery({
    queryKey: ['honorRollBatch', batchExamId, batchClassId],
    queryFn: () => (batchExamId ? scoresApi.getHonorRoll(batchExamId, batchClassId || undefined) : []),
    enabled: !!batchExamId,
  });

  // Auto select all honor roll students when loaded
  useEffect(() => {
    if (honorRoll.length > 0) {
      setSelectedStudentIds(honorRoll.map((h) => h.studentId));
    } else {
      setSelectedStudentIds([]);
    }
  }, [honorRoll]);

  // 6. Fetch Issued Certificates (Tab 3)
  const {
    data: issuedCertificates = [],
    isLoading: isLoadingIssued,
    refetch: refetchIssued,
  } = useQuery({
    queryKey: ['issuedCertificates'],
    queryFn: () => certificatesApi.getIssuedCertificates(),
  });

  // 7. Live Preview Query
  const { data: previewData, refetch: refetchPreview } = useQuery({
    queryKey: [
      'certificatePreview',
      selectedTemplateId,
      previewStudentId,
      titleKm,
      textKm,
      previewReason,
      includeStamp,
      includeSignature,
    ],
    queryFn: () =>
      certificatesApi.previewCertificate({
        templateId: selectedTemplateId || undefined,
        studentId: previewStudentId || undefined,
        customTitle: titleKm,
        customText: textKm,
        reason: previewReason,
        includeStamp: includeStamp ? 1 : 0,
        includeSignature: includeSignature ? 1 : 0,
      }),
    enabled: activeTab === 'designer',
  });

  // ==========================================
  // MUTATIONS
  // ==========================================

  // Save / Update Template Mutation
  const saveTemplateMutation = useMutation({
    mutationFn: () => {
      const payload: CreateCertificateTemplateRequest = {
        name: templateName,
        titleKm,
        textKm,
        includeStamp: includeStamp ? 1 : 0,
        includeSignature: includeSignature ? 1 : 0,
        layoutJson: JSON.stringify({
          theme: borderTheme,
          primaryColor: borderTheme === 'gold' ? '#b45309' : borderTheme === 'emerald' ? '#047857' : '#1d4ed8',
          borderStyle: borderTheme === 'gold' ? 'double-gold' : borderTheme === 'emerald' ? 'ornate-green' : 'royal-blue',
          orientation: 'landscape',
          fontFamily: 'Noto Sans Khmer',
        }),
        isActive: 1,
      };
      if (selectedTemplateId) {
        return certificatesApi.updateTemplate(selectedTemplateId, payload);
      }
      return certificatesApi.createTemplate(payload);
    },
    onSuccess: (saved) => {
      setNotification({
        type: 'success',
        message: `បានរក្សាទុកគំរូប័ណ្ណសរសើរ "${saved.name}" ដោយជោគជ័យ!`,
      });
      queryClient.invalidateQueries({ queryKey: ['certificateTemplates'] });
    },
    onError: (err: any) => {
      setNotification({
        type: 'error',
        message: err.response?.data?.messageKh || 'មិនអាចរក្សាទុកគំរូប័ណ្ណសរសើរបានឡើយ!',
      });
    },
  });

  // Batch Issue Mutation
  const batchIssueMutation = useMutation({
    mutationFn: () => {
      if (!batchTemplateId || selectedStudentIds.length === 0) {
        throw new Error('សូមជ្រើសរើសគំរូ និងសិស្សយ៉ាងហោចណាស់ម្នាក់!');
      }
      const req: BatchIssueCertificateRequest = {
        templateId: batchTemplateId,
        examId: batchExamId || undefined,
        reason: batchReasonTemplate,
        studentIds: selectedStudentIds,
      };
      return certificatesApi.batchIssue(req);
    },
    onSuccess: (issuedList) => {
      setNotification({
        type: 'success',
        message: `ចេញប័ណ្ណសរសើរជាក្រុមដល់សិស្សចំនួន ${issuedList.length} នាក់ជោគជ័យ! លេខស៊េរីរត់ស្វ័យប្រវត្តពី ${issuedList[0]?.serialNo} ដល់ ${issuedList[issuedList.length - 1]?.serialNo}`,
      });
      queryClient.invalidateQueries({ queryKey: ['issuedCertificates'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      setActiveTab('issued');
    },
    onError: (err: any) => {
      setNotification({
        type: 'error',
        message: err.response?.data?.messageKh || err.message || 'មិនអាចចេញប័ណ្ណសរសើរជាក្រុមបានឡើយ!',
      });
    },
  });

  const insertPlaceholder = (ph: string) => {
    setTextKm((prev) => prev + ph);
  };

  const toKhmerNumber = (num: number | string | undefined | null) => {
    if (num === undefined || num === null) return '-';
    const s = String(num);
    const khmerDigits = ['០', '១', '២', '៣', '៤', '៥', '៦', '៧', '៨', '៩'];
    return s.replace(/[0-9]/g, (w) => khmerDigits[+w]);
  };

  const getBorderColorClasses = () => {
    switch (borderTheme) {
      case 'emerald':
        return {
          outer: 'border-emerald-700 bg-emerald-50/20',
          inner: 'border-emerald-600',
          accent: 'text-emerald-800',
          seal: 'border-emerald-600 text-emerald-700',
        };
      case 'blue':
        return {
          outer: 'border-blue-700 bg-blue-50/20',
          inner: 'border-blue-600',
          accent: 'text-blue-800',
          seal: 'border-blue-600 text-blue-700',
        };
      case 'gold':
      default:
        return {
          outer: 'border-amber-600 bg-amber-50/20',
          inner: 'border-amber-500',
          accent: 'text-amber-800',
          seal: 'border-amber-600 text-amber-700',
        };
    }
  };

  const themeStyles = getBorderColorClasses();

  return (
    <div className="space-y-6">
      {/* 1. Header */}
      <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
          <div className="flex items-center gap-3">
            <div className="p-3 bg-amber-50 text-amber-600 rounded-xl">
              <Medal className="w-8 h-8" />
            </div>
            <div>
              <h1 className="text-2xl font-bold text-gray-900 font-khmer">
                រៀបចំប័ណ្ណសរសើរ & វិញ្ញាបនបត្រ (Certificates & Awards)
              </h1>
              <p className="text-sm text-gray-500 font-khmer mt-1">
                Certificate Designer, Live Preview, ចេញប័ណ្ណជាក្រុមដល់សិស្សតារាងកិត្តិយស និងលេខស៊េរីរត់ស្វ័យប្រវត្ត
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2">
            <button
              onClick={() => {
                refetchTemplates();
                refetchIssued();
              }}
              className="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 rounded-lg text-sm font-medium flex items-center gap-2 transition"
            >
              <RefreshCw className="w-4 h-4" />
              <span>ធ្វើបច្ចុប្បន្នភាព</span>
            </button>
            <button
              onClick={() => window.print()}
              className="px-4 py-2 bg-amber-600 hover:bg-amber-700 text-white rounded-lg text-sm font-medium flex items-center gap-2 shadow-sm transition"
            >
              <Printer className="w-4 h-4" />
              <span>បោះពុម្ព</span>
            </button>
          </div>
        </div>

        {/* Tab Buttons */}
        <div className="flex border-b border-gray-200 mt-6 gap-2">
          <button
            onClick={() => setActiveTab('designer')}
            className={`pb-3 px-4 font-medium text-sm flex items-center gap-2 border-b-2 transition ${
              activeTab === 'designer'
                ? 'border-amber-600 text-amber-600'
                : 'border-transparent text-gray-500 hover:text-gray-700'
            }`}
          >
            <Palette className="w-4 h-4" />
            <span>១. រចនាគំរូប័ណ្ណសរសើរ & មើលផ្ទាល់ (Designer & Live Preview)</span>
          </button>
          <button
            onClick={() => setActiveTab('batch')}
            className={`pb-3 px-4 font-medium text-sm flex items-center gap-2 border-b-2 transition ${
              activeTab === 'batch'
                ? 'border-amber-600 text-amber-600'
                : 'border-transparent text-gray-500 hover:text-gray-700'
            }`}
          >
            <Trophy className="w-4 h-4" />
            <span>២. ចេញប័ណ្ណសរសើរជាក្រុម (Batch Issue to Honor Roll)</span>
          </button>
          <button
            onClick={() => setActiveTab('issued')}
            className={`pb-3 px-4 font-medium text-sm flex items-center gap-2 border-b-2 transition ${
              activeTab === 'issued'
                ? 'border-amber-600 text-amber-600'
                : 'border-transparent text-gray-500 hover:text-gray-700'
            }`}
          >
            <FileCheck className="w-4 h-4" />
            <span>៣. បញ្ជីប័ណ្ណសរសើរដែលបានចេញ ({toKhmerNumber(issuedCertificates.length)})</span>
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
      {/* TAB 1: DESIGNER & LIVE PREVIEW */}
      {/* ========================================================================= */}
      {activeTab === 'designer' && (
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
          {/* Left Form: Designer Controls */}
          <div className="lg:col-span-5 bg-white rounded-xl shadow-sm border border-gray-200 p-6 space-y-4">
            <div className="flex items-center justify-between border-b border-gray-100 pb-3">
              <div className="flex items-center gap-2">
                <Palette className="w-4 h-4 text-amber-600" />
                <h3 className="font-bold text-gray-900 font-khmer text-sm">
                  កំណត់រចនាប័ទ្មប័ណ្ណសរសើរ
                </h3>
              </div>
              <button
                type="button"
                onClick={() => {
                  setSelectedTemplateId(null);
                  setTemplateName('គំរូប័ណ្ណសរសើរថ្មី');
                  setTitleKm('ប័ណ្ណសរសើរ');
                  setTextKm('គណៈគ្រប់គ្រងសាលា សូមសម្តែងនូវការកោតសរសើរចំពោះ សិស្ស {student_name} នៃ {class_name} ដែលបានខិតខំប្រឹងប្រែងសិក្សា និងទទួលបានជ័យលាភី {reason} ក្នុងឆ្នាំសិក្សា {academic_year}។');
                }}
                className="text-xs text-amber-600 hover:text-amber-700 font-khmer font-bold flex items-center gap-1"
              >
                <Plus className="w-3.5 h-3.5" />
                <span>បង្កើតគំរូថ្មី</span>
              </button>
            </div>

            <div>
              <label className="block text-xs font-medium text-gray-700 font-khmer mb-1">
                ជ្រើសរើសគំរូដើម (Template)
              </label>
              <select
                value={selectedTemplateId || ''}
                onChange={(e) => setSelectedTemplateId(e.target.value ? Number(e.target.value) : null)}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-amber-500 font-khmer bg-white"
              >
                {templates.map((t) => (
                  <option key={t.id} value={t.id}>
                    {t.name} ({t.titleKm})
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="block text-xs font-medium text-gray-700 font-khmer mb-1">
                ឈ្មោះគំរូ (Template Name)
              </label>
              <input
                type="text"
                value={templateName}
                onChange={(e) => setTemplateName(e.target.value)}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-amber-500 font-khmer"
              />
            </div>

            <div>
              <label className="block text-xs font-medium text-gray-700 font-khmer mb-1">
                ចំណងជើងធំលើប័ណ្ណ (Title in Khmer)
              </label>
              <input
                type="text"
                value={titleKm}
                onChange={(e) => setTitleKm(e.target.value)}
                placeholder="ឧ. ប័ណ្ណសរសើរ, លិខិតសរសើរ, វិញ្ញាបនបត្រ..."
                className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-amber-500 font-khmer font-bold text-amber-900"
              />
            </div>

            <div>
              <div className="flex items-center justify-between mb-1">
                <label className="text-xs font-medium text-gray-700 font-khmer">
                  ខ្លឹមសារអត្ថបទប័ណ្ណសរសើរ
                </label>
                <span className="text-[11px] text-gray-400 font-khmer">ចុច Chip ដើម្បីបញ្ចូល</span>
              </div>

              {/* Clickable Placeholders */}
              <div className="flex flex-wrap gap-1.5 mb-2">
                {[
                  { tag: '{student_name}', label: 'ឈ្មោះសិស្ស' },
                  { tag: '{class_name}', label: 'ថ្នាក់រៀន' },
                  { tag: '{academic_year}', label: 'ឆ្នាំសិក្សា' },
                  { tag: '{exam_name}', label: 'ការប្រឡង' },
                  { tag: '{reason}', label: 'មូលហេតុ/ជ័យលាភី' },
                ].map((p) => (
                  <button
                    key={p.tag}
                    type="button"
                    onClick={() => insertPlaceholder(p.tag)}
                    className="px-2 py-0.5 bg-gray-100 hover:bg-amber-100 hover:text-amber-800 text-gray-600 rounded text-[11px] font-mono transition"
                  >
                    + {p.label}
                  </button>
                ))}
              </div>

              <textarea
                rows={4}
                value={textKm}
                onChange={(e) => setTextKm(e.target.value)}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-amber-500 font-khmer leading-relaxed"
              />
            </div>

            {/* Border Theme Selector */}
            <div>
              <label className="block text-xs font-medium text-gray-700 font-khmer mb-1">
                ជ្រើសរើសស្ទីលក្បាច់ស៊ុម (Border Style)
              </label>
              <div className="grid grid-cols-3 gap-2">
                <button
                  type="button"
                  onClick={() => setBorderTheme('gold')}
                  className={`p-2.5 rounded-lg border-2 text-xs font-khmer font-bold flex items-center justify-center gap-1.5 transition ${
                    borderTheme === 'gold'
                      ? 'border-amber-600 bg-amber-50 text-amber-800 shadow-sm'
                      : 'border-gray-200 text-gray-600 hover:bg-gray-50'
                  }`}
                >
                  <span className="w-3 h-3 rounded-full bg-amber-500"></span>
                  <span>ក្បាច់មាស (Gold)</span>
                </button>
                <button
                  type="button"
                  onClick={() => setBorderTheme('emerald')}
                  className={`p-2.5 rounded-lg border-2 text-xs font-khmer font-bold flex items-center justify-center gap-1.5 transition ${
                    borderTheme === 'emerald'
                      ? 'border-emerald-600 bg-emerald-50 text-emerald-800 shadow-sm'
                      : 'border-gray-200 text-gray-600 hover:bg-gray-50'
                  }`}
                >
                  <span className="w-3 h-3 rounded-full bg-emerald-500"></span>
                  <span>ត្បូងមរកត (Emerald)</span>
                </button>
                <button
                  type="button"
                  onClick={() => setBorderTheme('blue')}
                  className={`p-2.5 rounded-lg border-2 text-xs font-khmer font-bold flex items-center justify-center gap-1.5 transition ${
                    borderTheme === 'blue'
                      ? 'border-blue-600 bg-blue-50 text-blue-800 shadow-sm'
                      : 'border-gray-200 text-gray-600 hover:bg-gray-50'
                  }`}
                >
                  <span className="w-3 h-3 rounded-full bg-blue-500"></span>
                  <span>ខៀវរាជវង្ស (Blue)</span>
                </button>
              </div>
            </div>

            {/* Stamp & Signature Toggles */}
            <div className="pt-2 border-t border-gray-100 space-y-2">
              <label className="flex items-center gap-2 cursor-pointer text-xs font-khmer text-gray-700">
                <input
                  type="checkbox"
                  checked={includeStamp}
                  onChange={(e) => setIncludeStamp(e.target.checked)}
                  className="w-4 h-4 text-amber-600 rounded border-gray-300 focus:ring-amber-500"
                />
                <Stamp className="w-3.5 h-3.5 text-rose-600" />
                <span>បិទត្រាសាលារៀនផ្លូវការ (Official Stamp Seal)</span>
              </label>

              <label className="flex items-center gap-2 cursor-pointer text-xs font-khmer text-gray-700">
                <input
                  type="checkbox"
                  checked={includeSignature}
                  onChange={(e) => setIncludeSignature(e.target.checked)}
                  className="w-4 h-4 text-amber-600 rounded border-gray-300 focus:ring-amber-500"
                />
                <PenTool className="w-3.5 h-3.5 text-indigo-600" />
                <span>ហត្ថលេខានាយកសាលា (Director Signature)</span>
              </label>
            </div>

            {/* Sample Student for Preview */}
            <div className="pt-2 border-t border-gray-100 grid grid-cols-2 gap-3">
              <div>
                <label className="block text-[11px] font-medium text-gray-600 font-khmer mb-1">
                  សិស្សគំរូសម្រាប់មើលផ្ទាល់
                </label>
                <select
                  value={previewStudentId || ''}
                  onChange={(e) => setPreviewStudentId(Number(e.target.value))}
                  className="w-full px-2.5 py-1.5 border border-gray-300 rounded text-xs font-khmer bg-white"
                >
                  {allStudents.map((s: StudentDto) => (
                    <option key={s.id} value={s.id}>
                      {s.nameKm}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-[11px] font-medium text-gray-600 font-khmer mb-1">
                  មូលហេតុគំរូ
                </label>
                <input
                  type="text"
                  value={previewReason}
                  onChange={(e) => setPreviewReason(e.target.value)}
                  className="w-full px-2.5 py-1.5 border border-gray-300 rounded text-xs font-khmer"
                />
              </div>
            </div>

            {/* Action Buttons */}
            <div className="pt-4 border-t border-gray-100 flex items-center justify-end gap-2">
              <button
                type="button"
                onClick={() => saveTemplateMutation.mutate()}
                disabled={saveTemplateMutation.isPending}
                className="w-full py-2.5 bg-amber-600 hover:bg-amber-700 text-white rounded-lg text-sm font-bold font-khmer shadow-sm flex items-center justify-center gap-2 transition disabled:opacity-50"
              >
                <CheckCircle2 className="w-4 h-4" />
                <span>{saveTemplateMutation.isPending ? 'កំពុងរក្សាទុក...' : 'រក្សាទុកគំរូប័ណ្ណសរសើរ'}</span>
              </button>
            </div>
          </div>

          {/* Right Preview: Live Certificate Canvas */}
          <div className="lg:col-span-7 flex flex-col items-center justify-start space-y-4">
            <div className="flex items-center justify-between w-full px-2">
              <div className="flex items-center gap-2 text-xs font-khmer text-gray-500">
                <Eye className="w-4 h-4 text-amber-600" />
                <span>ផ្ទាំងមើលគំរូផ្ទាល់ (Live Certificate Preview - Landscape A4)</span>
              </div>
              <button
                onClick={() => window.print()}
                className="px-3 py-1.5 bg-gray-100 hover:bg-gray-200 text-gray-700 rounded-lg text-xs font-medium font-khmer flex items-center gap-1.5 transition"
              >
                <Printer className="w-3.5 h-3.5" />
                <span>បោះពុម្ពប័ណ្ណសរសើរនេះ</span>
              </button>
            </div>

            {/* Certificate A4 Landscape Card */}
            <div className="w-full max-w-2xl bg-white rounded-2xl shadow-lg border border-gray-200 p-3 sm:p-5">
              <div
                className={`relative w-full aspect-[1.414/1] rounded-xl border-4 p-6 sm:p-8 flex flex-col justify-between overflow-hidden shadow-inner ${themeStyles.outer}`}
              >
                {/* Inner Ornate Border */}
                <div
                  className={`absolute inset-2 sm:inset-3 border-2 border-dashed pointer-events-none rounded-lg ${themeStyles.inner}`}
                ></div>

                {/* Corner Ornaments */}
                <div className="absolute top-4 left-4 text-xl sm:text-2xl select-none opacity-80">⚜️</div>
                <div className="absolute top-4 right-4 text-xl sm:text-2xl select-none opacity-80">⚜️</div>
                <div className="absolute bottom-4 left-4 text-xl sm:text-2xl select-none opacity-80">⚜️</div>
                <div className="absolute bottom-4 right-4 text-xl sm:text-2xl select-none opacity-80">⚜️</div>

                {/* Top Section: Kingdom Motto & School */}
                <div className="text-center relative z-10 space-y-1">
                  <div className="text-[10px] sm:text-xs font-bold text-gray-600 font-khmer tracking-widest uppercase">
                    ព្រះរាជាណាចក្រកម្ពុជា
                  </div>
                  <div className="text-[9px] sm:text-[11px] font-semibold text-gray-500 font-khmer tracking-wider">
                    ជាតិ សាសនា ព្រះមហាក្សត្រ
                  </div>
                  <div className="text-[11px] sm:text-xs font-bold text-indigo-900 font-khmer pt-1">
                    {previewData?.schoolNameKm || 'សាលារៀន ជំនាន់ថ្មី'}
                  </div>
                </div>

                {/* Middle Section: Certificate Title & Body */}
                <div className="text-center relative z-10 space-y-3 sm:space-y-4 my-auto">
                  <div>
                    <h2
                      className={`text-2xl sm:text-4xl font-extrabold font-khmer tracking-wider drop-shadow-sm ${themeStyles.accent}`}
                    >
                      {previewData?.titleKm || titleKm}
                    </h2>
                    <div className="w-24 sm:w-32 h-0.5 mx-auto bg-gradient-to-r from-transparent via-amber-500 to-transparent mt-1"></div>
                  </div>

                  {/* Awardee Student Name Calligraphy */}
                  <div className="py-1">
                    <div className="text-xl sm:text-3xl font-extrabold text-gray-900 font-khmer border-b-2 border-amber-400 inline-block px-4 pb-1">
                      {previewData?.studentNameKm || 'ស៊ុន វិសាល'}
                    </div>
                    <div className="text-[10px] sm:text-xs text-gray-500 font-mono mt-0.5">
                      អត្តលេខ៖ {previewData?.studentCode || 'STU-2026-0001'} • ថ្នាក់៖ {previewData?.className || 'ថ្នាក់ទី ៧ក'}
                    </div>
                  </div>

                  {/* Resolved Certificate Body */}
                  <p className="text-xs sm:text-sm font-medium text-gray-700 font-khmer leading-relaxed max-w-lg mx-auto px-4">
                    {previewData?.textResolved || textKm}
                  </p>
                </div>

                {/* Bottom Section: Serial No, Date, Stamp & Signatures */}
                <div className="relative z-10 flex items-end justify-between pt-4 text-xs font-khmer">
                  {/* Serial Number & Issue Date */}
                  <div className="space-y-0.5 text-left">
                    <div className="text-[10px] text-gray-400 font-mono">
                      លេខស៊េរី៖ <strong className="text-gray-700">{previewData?.serialNo || 'CERT-2026-0001'}</strong>
                    </div>
                    <div className="text-[10px] text-gray-500">
                      ចេញថ្ងៃទី {toKhmerNumber(new Date().getDate())} ខែ {toKhmerNumber(new Date().getMonth() + 1)} ឆ្នាំ {toKhmerNumber(new Date().getFullYear())}
                    </div>
                  </div>

                  {/* Center Official Stamp Seal */}
                  {includeStamp && (
                    <div className="relative flex items-center justify-center">
                      <div
                        className={`w-16 h-16 sm:w-20 sm:h-20 rounded-full border-2 border-rose-600 text-rose-600 flex flex-col items-center justify-center rotate-[-12deg] opacity-90 shadow-sm p-1 select-none`}
                      >
                        <div className="text-[8px] font-extrabold uppercase tracking-tighter">សាលារៀន ជំនាន់ថ្មី</div>
                        <div className="text-base sm:text-xl">★</div>
                        <div className="text-[7px] font-bold">ត្រាផ្លូវការ</div>
                      </div>
                    </div>
                  )}

                  {/* Right Director Signature */}
                  <div className="text-center space-y-1">
                    <div className="text-[10px] text-gray-600">នាយកសាលា</div>
                    {includeSignature ? (
                      <div className="h-10 sm:h-12 flex items-center justify-center">
                        <span className="font-serif italic text-base sm:text-lg text-indigo-900 drop-shadow">
                          {previewData?.directorName || 'ឯកឧត្តម បណ្ឌិត នាយកសាលា'}
                        </span>
                      </div>
                    ) : (
                      <div className="h-10 sm:h-12"></div>
                    )}
                    <div className="text-[10px] font-bold text-gray-800">
                      {previewData?.directorName || 'ឯកឧត្តម បណ្ឌិត នាយកសាលា'}
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* ========================================================================= */}
      {/* TAB 2: BATCH ISSUE TO HONOR ROLL */}
      {/* ========================================================================= */}
      {activeTab === 'batch' && (
        <div className="space-y-6">
          {/* Controls Bar */}
          <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-4">
            <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
              <div>
                <label className="block text-xs font-medium text-gray-600 font-khmer mb-1">
                  ជ្រើសរើសការប្រឡង
                </label>
                <select
                  value={batchExamId || ''}
                  onChange={(e) => setBatchExamId(Number(e.target.value))}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-amber-500 font-khmer bg-white"
                >
                  {exams.map((ex) => (
                    <option key={ex.id} value={ex.id}>
                      {ex.name}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-xs font-medium text-gray-600 font-khmer mb-1">
                  ជ្រើសរើសថ្នាក់រៀន
                </label>
                <select
                  value={batchClassId || ''}
                  onChange={(e) => setBatchClassId(e.target.value ? Number(e.target.value) : null)}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-amber-500 font-khmer bg-white"
                >
                  <option value="">-- គ្រប់ថ្នាក់ទាំងអស់ --</option>
                  {classes.map((c: SchoolClassDto) => (
                    <option key={c.id} value={c.id}>
                      {c.name}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-xs font-medium text-gray-600 font-khmer mb-1">
                  គំរូប័ណ្ណសរសើរសម្រាប់ចេញ
                </label>
                <select
                  value={batchTemplateId || ''}
                  onChange={(e) => setBatchTemplateId(Number(e.target.value))}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-amber-500 font-khmer bg-white"
                >
                  {templates.map((t) => (
                    <option key={t.id} value={t.id}>
                      {t.name}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-xs font-medium text-gray-600 font-khmer mb-1">
                  មូលហេតុចេញប័ណ្ណសរសើរ ({'{rank}'} នឹងត្រូវប្តូរស្វ័យប្រវត្ត)
                </label>
                <input
                  type="text"
                  value={batchReasonTemplate}
                  onChange={(e) => setBatchReasonTemplate(e.target.value)}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-amber-500 font-khmer"
                />
              </div>
            </div>

            {/* Batch Selection Action Bar */}
            <div className="flex flex-col sm:flex-row items-center justify-between gap-3 mt-4 pt-4 border-t border-gray-100">
              <div className="flex items-center gap-3">
                <span className="text-xs text-gray-600 font-khmer">
                  បានជ្រើសរើស៖ <strong className="text-amber-700">{toKhmerNumber(selectedStudentIds.length)}</strong> / {toKhmerNumber(honorRoll.length)} នាក់
                </span>
                <button
                  type="button"
                  onClick={() => setSelectedStudentIds(honorRoll.map((h) => h.studentId))}
                  className="px-2.5 py-1 bg-gray-100 hover:bg-gray-200 text-gray-700 rounded text-xs font-khmer transition"
                >
                  ជ្រើសរើសទាំងអស់
                </button>
                <button
                  type="button"
                  onClick={() =>
                    setSelectedStudentIds(
                      honorRoll.filter((h) => h.rankPosition <= 3).map((h) => h.studentId)
                    )
                  }
                  className="px-2.5 py-1 bg-amber-50 hover:bg-amber-100 text-amber-700 rounded text-xs font-khmer font-bold transition"
                >
                  ជ្រើសរើសតែ Top 3
                </button>
                <button
                  type="button"
                  onClick={() => setSelectedStudentIds([])}
                  className="px-2.5 py-1 bg-gray-100 hover:bg-gray-200 text-gray-500 rounded text-xs font-khmer transition"
                >
                  ដោះការជ្រើសរើស
                </button>
              </div>

              <button
                type="button"
                onClick={() => batchIssueMutation.mutate()}
                disabled={selectedStudentIds.length === 0 || batchIssueMutation.isPending}
                className="px-6 py-2.5 bg-amber-600 hover:bg-amber-700 text-white rounded-lg text-sm font-bold font-khmer shadow-sm flex items-center gap-2 transition disabled:opacity-50"
              >
                <Medal className="w-4 h-4" />
                <span>
                  {batchIssueMutation.isPending
                    ? 'កំពុងចេញប័ណ្ណសរសើរ...'
                    : `ចេញប័ណ្ណសរសើរជាក្រុម (${toKhmerNumber(selectedStudentIds.length)} នាក់)`}
                </span>
              </button>
            </div>
          </div>

          {/* Honor Roll List Cards */}
          <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
            <div className="flex items-center justify-between mb-4">
              <div className="flex items-center gap-2">
                <Trophy className="w-5 h-5 text-amber-500" />
                <h3 className="text-lg font-bold text-gray-900 font-khmer">
                  សិស្សក្នុងតារាងកិត្តិយស (Honor Roll Candidates)
                </h3>
              </div>
              <span className="text-xs text-amber-700 bg-amber-50 px-2.5 py-1 rounded-full border border-amber-200 font-khmer font-medium">
                លេខស៊េរីនឹងរត់ស្វ័យប្រវត្ត (CERT-YYYY-XXXX) ពេលចុចចេញប័ណ្ណ
              </span>
            </div>

            {isLoadingHonorRoll ? (
              <div className="p-12 text-center text-gray-400 font-khmer">កំពុងទាញយកតារាងកិត្តិយស...</div>
            ) : honorRoll.length === 0 ? (
              <div className="p-12 text-center text-gray-400 font-khmer border-2 border-dashed border-gray-200 rounded-xl">
                មិនមានទិន្នន័យសិស្សក្នុងតារាងកិត្តិយសសម្រាប់ការប្រឡងនេះឡើយ (សូមគណនាចំណាត់ថ្នាក់ក្នុង Step 8 ជាមុនសិន)
              </div>
            ) : (
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                {honorRoll.map((item) => {
                  const isChecked = selectedStudentIds.includes(item.studentId);
                  const medal = item.rankPosition === 1 ? '🥇' : item.rankPosition === 2 ? '🥈' : '🥉';
                  return (
                    <div
                      key={item.studentId}
                      onClick={() => {
                        if (isChecked) {
                          setSelectedStudentIds(selectedStudentIds.filter((id) => id !== item.studentId));
                        } else {
                          setSelectedStudentIds([...selectedStudentIds, item.studentId]);
                        }
                      }}
                      className={`p-4 rounded-xl border-2 cursor-pointer transition flex items-center justify-between ${
                        isChecked
                          ? 'border-amber-500 bg-amber-50/30 shadow-sm'
                          : 'border-gray-200 hover:border-gray-300 bg-white'
                      }`}
                    >
                      <div className="flex items-center gap-3">
                        <div className="text-2xl select-none">{medal}</div>
                        <div>
                          <div className="font-bold text-gray-900 font-khmer text-sm flex items-center gap-2">
                            <span>{item.studentNameKm}</span>
                            <span className="text-xs text-amber-700 bg-amber-100 px-1.5 py-0.2 rounded font-bold">
                              លេខ {toKhmerNumber(item.rankPosition)}
                            </span>
                          </div>
                          <div className="text-xs text-gray-500 font-mono mt-0.5">
                            {item.studentCode} • ថ្នាក់ {item.className}
                          </div>
                          <div className="text-xs text-gray-600 font-khmer mt-1">
                            ពិន្ទុសរុប៖ <strong>{toKhmerNumber(item.totalScore)}</strong> (មធ្យមភាគ {toKhmerNumber(item.averageScore)})
                          </div>
                        </div>
                      </div>

                      <div
                        className={`w-6 h-6 rounded-md border flex items-center justify-center transition ${
                          isChecked
                            ? 'bg-amber-600 border-amber-600 text-white'
                            : 'border-gray-300 bg-white'
                        }`}
                      >
                        {isChecked && <Check className="w-4 h-4 stroke-[3]" />}
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
          </div>
        </div>
      )}

      {/* ========================================================================= */}
      {/* TAB 3: ISSUED CERTIFICATES & BATCH PRINT */}
      {/* ========================================================================= */}
      {activeTab === 'issued' && (
        <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6 space-y-4">
          <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-b border-gray-100 pb-4">
            <div>
              <h3 className="text-lg font-bold text-gray-900 font-khmer">
                បញ្ជីប័ណ្ណសរសើរដែលបានចេញផ្លូវការ (Official Issued Certificates)
              </h3>
              <p className="text-xs text-gray-500 font-khmer mt-0.5">
                បង្ហាញប័ណ្ណសរសើរទាំងអស់ដែលបានចេញ និងលេខស៊េរីរត់ស្វ័យប្រវត្ត
              </p>
            </div>

            <button
              onClick={() => window.print()}
              className="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg text-sm font-medium font-khmer flex items-center gap-2 shadow-sm transition"
            >
              <Printer className="w-4 h-4" />
              <span>បោះពុម្ពប័ណ្ណសរសើរទាំងអស់ (Batch Print)</span>
            </button>
          </div>

          {isLoadingIssued ? (
            <div className="p-12 text-center text-gray-400 font-khmer">កំពុងទាញយកបញ្ជីប័ណ្ណសរសើរ...</div>
          ) : issuedCertificates.length === 0 ? (
            <div className="p-12 text-center text-gray-400 font-khmer border-2 border-dashed border-gray-200 rounded-xl">
              មិនទាន់មានប័ណ្ណសរសើរណាមួយត្រូវបានចេញនៅឡើយទេ
            </div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-sm text-left">
                <thead className="bg-gray-50 text-gray-700 font-khmer text-xs">
                  <tr>
                    <th className="px-4 py-3">លេខស៊េរី (Serial No)</th>
                    <th className="px-4 py-3">ឈ្មោះសិស្ស</th>
                    <th className="px-4 py-3">ថ្នាក់រៀន</th>
                    <th className="px-4 py-3">ការប្រឡង</th>
                    <th className="px-4 py-3">មូលហេតុជ័យលាភី</th>
                    <th className="px-4 py-3">កាលបរិច្ឆេទចេញ</th>
                    <th className="px-4 py-3 text-center">គំរូប័ណ្ណ</th>
                    <th className="px-4 py-3 text-right">សកម្មភាព</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100 font-khmer text-xs">
                  {issuedCertificates.map((cert) => (
                    <tr key={cert.id} className="hover:bg-amber-50/20">
                      <td className="px-4 py-3 font-mono font-bold text-amber-700">
                        {cert.serialNo}
                      </td>
                      <td className="px-4 py-3 font-bold text-gray-900">
                        {cert.studentNameKm}
                        <span className="block text-[11px] text-gray-400 font-mono font-normal">
                          {cert.studentCode}
                        </span>
                      </td>
                      <td className="px-4 py-3 text-gray-700 font-medium">
                        {cert.className || '-'}
                      </td>
                      <td className="px-4 py-3 text-gray-600">
                        {cert.examName || '-'}
                      </td>
                      <td className="px-4 py-3 font-medium text-gray-800">
                        {cert.reason}
                      </td>
                      <td className="px-4 py-3 font-mono text-gray-500">
                        {cert.issuedDate}
                      </td>
                      <td className="px-4 py-3 text-center">
                        <span className="px-2 py-0.5 bg-gray-100 text-gray-700 rounded text-[11px]">
                          {cert.titleKm || cert.templateName}
                        </span>
                      </td>
                      <td className="px-4 py-3 text-right">
                        <button
                          onClick={() => window.print()}
                          className="px-2.5 py-1 bg-amber-50 text-amber-700 hover:bg-amber-100 rounded text-xs font-bold transition flex items-center gap-1 ml-auto"
                        >
                          <Printer className="w-3 h-3" />
                          <span>បោះពុម្ព</span>
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}
    </div>
  );
};

export default CertificatesPage;
