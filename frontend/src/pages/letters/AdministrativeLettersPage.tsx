import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  FileText,
  Plus,
  Search,
  Printer,
  X,
  CheckCircle2,
  AlertCircle,
  FileCheck,
  Calendar,
  Building2,
  Trash2,
  Eye,
  Filter,
  User,
  Stamp,
  Award,
} from 'lucide-react';
import { lettersApi } from '../../api/letters';
import { studentsApi } from '../../api/students';
import { staffApi } from '../../api/staff';
import { institutionApi } from '../../api/institution';
import {
  LetterTemplateDto,
  CreateLetterTemplateRequest,
  LetterIssueDto,
  IssueLetterRequest,
  StudentDto,
  StaffDto,
  SchoolInfoDto,
} from '../../types';

export const AdministrativeLettersPage: React.FC = () => {
  const queryClient = useQueryClient();

  // Tabs: 'issued' | 'issue-new' | 'templates'
  const [activeTab, setActiveTab] = useState<'issued' | 'issue-new' | 'templates'>('issued');

  // Search & Filter State
  const [keyword, setKeyword] = useState('');
  const [statusFilter, setStatusFilter] = useState<string>('');
  const [templateFilter, setTemplateFilter] = useState<string>('');

  // Modals
  const [viewingLetter, setViewingLetter] = useState<LetterIssueDto | null>(null);
  const [cancellingLetter, setCancellingLetter] = useState<LetterIssueDto | null>(null);
  const [cancelReason, setCancelReason] = useState('');
  const [isNewTemplateModalOpen, setIsNewTemplateModalOpen] = useState(false);

  // Form State for Issuing Letter
  const [selectedTemplateId, setSelectedTemplateId] = useState<number | ''>('');
  const [recipientType, setRecipientType] = useState<'STUDENT' | 'STAFF'>('STUDENT');
  const [selectedStudentId, setSelectedStudentId] = useState<number | ''>('');
  const [selectedStaffId, setSelectedStaffId] = useState<number | ''>('');
  const [customFields, setCustomFields] = useState<Record<string, string>>({
    purpose: 'ប្រើប្រាស់តាមតម្រូវការផ្លូវការ',
    reason: 'មានធុរៈផ្ទាល់ខ្លួន',
    salary: '650',
    startDate: new Date().toISOString().split('T')[0],
    endDate: new Date(Date.now() + 3 * 86400000).toISOString().split('T')[0],
  });

  // New Template Form State
  const [newTemplate, setNewTemplate] = useState<CreateLetterTemplateRequest>({
    code: '',
    type: 'CERTIFICATE',
    titleKm: '',
    titleEn: '',
    bodyKm: '',
    placeholders: '{{student_name}}, {{student_code}}, {{gender}}, {{dob}}, {{class}}, {{academic_year}}',
    isActive: 1,
  });

  // Notification state
  const [notification, setNotification] = useState<{ type: 'success' | 'error'; message: string } | null>(null);

  const showNotification = (type: 'success' | 'error', message: string) => {
    setNotification({ type, message });
    setTimeout(() => setNotification(null), 4000);
  };

  // Queries
  const { data: templates = [], isLoading: isLoadingTemplates } = useQuery({
    queryKey: ['letterTemplates'],
    queryFn: () => lettersApi.getAllTemplates(),
  });

  const { data: issues = [], isLoading: isLoadingIssues } = useQuery({
    queryKey: ['letterIssues', statusFilter, templateFilter],
    queryFn: () =>
      lettersApi.getAllIssues({
        status: statusFilter || undefined,
        templateId: templateFilter ? Number(templateFilter) : undefined,
      }),
  });

  const { data: schoolInfo } = useQuery<SchoolInfoDto>({
    queryKey: ['schoolInfo'],
    queryFn: () => institutionApi.getSchoolInfo(),
  });

  const { data: studentsData } = useQuery({
    queryKey: ['studentsForLetters'],
    queryFn: () => studentsApi.searchStudents({ size: 100 }),
  });
  const studentsList: StudentDto[] = studentsData?.content || [];

  const { data: staffData } = useQuery({
    queryKey: ['staffForLetters'],
    queryFn: () => staffApi.searchStaff({ size: 100 }),
  });
  const staffList: StaffDto[] = staffData?.content || [];

  // Mutations
  const issueMutation = useMutation({
    mutationFn: (req: IssueLetterRequest) => lettersApi.issueLetter(req),
    onSuccess: (createdLetter) => {
      queryClient.invalidateQueries({ queryKey: ['letterIssues'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      showNotification('success', `បានចេញលិខិតលេខ ${createdLetter.letterNo} ដោយជោគជ័យ!`);
      // Open preview
      setViewingLetter(createdLetter);
      setActiveTab('issued');
    },
    onError: (err: any) => {
      showNotification('error', err?.response?.data?.messageKh || 'មិនអាចចេញលិខិតបានទេ');
    },
  });

  const cancelMutation = useMutation({
    mutationFn: ({ id, reason }: { id: number; reason: string }) =>
      lettersApi.cancelLetter(id, { reason }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['letterIssues'] });
      showNotification('success', 'បានមោឃៈលិខិតដោយជោគជ័យ');
      setCancellingLetter(null);
      setCancelReason('');
    },
    onError: (err: any) => {
      showNotification('error', err?.response?.data?.messageKh || 'មិនអាចមោឃៈលិខិតបានទេ');
    },
  });

  const createTemplateMutation = useMutation({
    mutationFn: (req: CreateLetterTemplateRequest) => lettersApi.createTemplate(req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['letterTemplates'] });
      showNotification('success', 'បានបង្កើតគំរូលិខិតថ្មីដោយជោគជ័យ');
      setIsNewTemplateModalOpen(false);
      setNewTemplate({
        code: '',
        type: 'CERTIFICATE',
        titleKm: '',
        titleEn: '',
        bodyKm: '',
        placeholders: '',
        isActive: 1,
      });
    },
    onError: (err: any) => {
      showNotification('error', err?.response?.data?.messageKh || 'មិនអាចបង្កើតគំរូលិខិតបានទេ');
    },
  });

  const handleIssueSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedTemplateId) {
      showNotification('error', 'សូមជ្រើសរើសគំរូលិខិត');
      return;
    }

    if (recipientType === 'STUDENT' && !selectedStudentId) {
      showNotification('error', 'សូមជ្រើសរើសសិស្សដែលត្រូវទទួលលិខិត');
      return;
    }

    if (recipientType === 'STAFF' && !selectedStaffId) {
      showNotification('error', 'សូមជ្រើសរើសបុគ្គលិកដែលត្រូវទទួលលិខិត');
      return;
    }

    issueMutation.mutate({
      templateId: Number(selectedTemplateId),
      studentId: recipientType === 'STUDENT' ? Number(selectedStudentId) : undefined,
      staffId: recipientType === 'STAFF' ? Number(selectedStaffId) : undefined,
      customPlaceholders: customFields,
    });
  };

  const handlePrint = () => {
    window.print();
  };

  const selectedTemplate = templates.find((t) => t.id === Number(selectedTemplateId));

  // Filtered issues
  const filteredIssues = issues.filter((iss) => {
    const kw = keyword.toLowerCase();
    const matchKw =
      !keyword ||
      iss.letterNo.toLowerCase().includes(kw) ||
      (iss.studentNameKm && iss.studentNameKm.toLowerCase().includes(kw)) ||
      (iss.staffNameKm && iss.staffNameKm.toLowerCase().includes(kw)) ||
      (iss.templateTitleKm && iss.templateTitleKm.toLowerCase().includes(kw));
    return matchKw;
  });

  return (
    <div className="p-6 max-w-7xl mx-auto space-y-6">
      {/* Print-specific style */}
      <style>{`
        @media print {
          body * {
            visibility: hidden;
          }
          #print-letter-section, #print-letter-section * {
            visibility: visible;
          }
          #print-letter-section {
            position: absolute;
            left: 0;
            top: 0;
            width: 100%;
            margin: 0;
            padding: 2.5cm;
            background: white !important;
            color: black !important;
          }
          .no-print {
            display: none !important;
          }
        }
      `}</style>

      {/* Header */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 bg-white p-6 rounded-2xl shadow-sm border border-gray-100">
        <div className="flex items-center gap-4">
          <div className="p-3 bg-blue-50 text-blue-600 rounded-xl">
            <FileText className="w-8 h-8" />
          </div>
          <div>
            <h1 className="text-2xl font-bold text-gray-900 font-battambang">
              ចេញលិខិតរដ្ឋបាលផ្សេងៗ
            </h1>
            <p className="text-sm text-gray-500 font-battambang mt-1">
              គ្រប់គ្រងគំរូលិខិតផ្លូវការ ចេញលិខិតបញ្ជាក់ការសិក្សា លិខិតបញ្ជាក់ប្រាក់ខែ និងបោះពុម្ពជាមួយត្រា/ហត្ថលេខា
            </p>
          </div>
        </div>

        <div className="flex items-center gap-3">
          <button
            onClick={() => setActiveTab('issue-new')}
            className="flex items-center gap-2 px-4 py-2.5 bg-blue-600 hover:bg-blue-700 text-white rounded-xl text-sm font-medium font-battambang shadow-sm transition"
          >
            <Plus className="w-4 h-4" />
            ចេញលិខិតថ្មី
          </button>
        </div>
      </div>

      {/* Notifications */}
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
            <span className="text-sm font-battambang">{notification.message}</span>
          </div>
          <button
            onClick={() => setNotification(null)}
            className="text-gray-400 hover:text-gray-600"
          >
            <X className="w-4 h-4" />
          </button>
        </div>
      )}

      {/* Tabs */}
      <div className="flex border-b border-gray-200 gap-8">
        <button
          onClick={() => setActiveTab('issued')}
          className={`pb-4 text-sm font-medium font-battambang transition-colors relative flex items-center gap-2 ${
            activeTab === 'issued'
              ? 'text-blue-600 border-b-2 border-blue-600 font-semibold'
              : 'text-gray-500 hover:text-gray-700'
          }`}
        >
          <FileCheck className="w-4 h-4" />
          បញ្ជីលិខិតដែលបានចេញ ({issues.length})
        </button>

        <button
          onClick={() => setActiveTab('issue-new')}
          className={`pb-4 text-sm font-medium font-battambang transition-colors relative flex items-center gap-2 ${
            activeTab === 'issue-new'
              ? 'text-blue-600 border-b-2 border-blue-600 font-semibold'
              : 'text-gray-500 hover:text-gray-700'
          }`}
        >
          <Plus className="w-4 h-4" />
          ចេញលិខិតរដ្ឋបាលថ្មី
        </button>

        <button
          onClick={() => setActiveTab('templates')}
          className={`pb-4 text-sm font-medium font-battambang transition-colors relative flex items-center gap-2 ${
            activeTab === 'templates'
              ? 'text-blue-600 border-b-2 border-blue-600 font-semibold'
              : 'text-gray-500 hover:text-gray-700'
          }`}
        >
          <Building2 className="w-4 h-4" />
          គំរូលិខិតរដ្ឋបាល ({templates.length})
        </button>
      </div>

      {/* TAB 1: ISSUED LETTERS */}
      {activeTab === 'issued' && (
        <div className="space-y-4">
          {/* Filters */}
          <div className="bg-white p-4 rounded-xl border border-gray-200 shadow-sm flex flex-col md:flex-row gap-4 items-center justify-between">
            <div className="relative flex-1 w-full">
              <Search className="w-4 h-4 text-gray-400 absolute left-3 top-1/2 -translate-y-1/2" />
              <input
                type="text"
                placeholder="ស្វែងរកតាមលេខលិខិត ឈ្មោះសិស្ស បុគ្គលិក ឬចំណងជើង..."
                value={keyword}
                onChange={(e) => setKeyword(e.target.value)}
                className="w-full pl-9 pr-4 py-2 border border-gray-200 rounded-lg text-sm font-battambang focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
            </div>

            <div className="flex items-center gap-3 w-full md:w-auto">
              <select
                value={statusFilter}
                onChange={(e) => setStatusFilter(e.target.value)}
                className="px-3 py-2 border border-gray-200 rounded-lg text-sm font-battambang focus:outline-none focus:ring-2 focus:ring-blue-500"
              >
                <option value="">គ្រប់ស្ថានភាព</option>
                <option value="ISSUED">បានចេញផ្លូវការ (ISSUED)</option>
                <option value="CANCELLED">បានមោឃៈ (CANCELLED)</option>
              </select>

              <select
                value={templateFilter}
                onChange={(e) => setTemplateFilter(e.target.value)}
                className="px-3 py-2 border border-gray-200 rounded-lg text-sm font-battambang focus:outline-none focus:ring-2 focus:ring-blue-500"
              >
                <option value="">គ្រប់គំរូលិខិត</option>
                {templates.map((t) => (
                  <option key={t.id} value={t.id}>
                    {t.titleKm}
                  </option>
                ))}
              </select>
            </div>
          </div>

          {/* Table */}
          <div className="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="bg-gray-50 border-b border-gray-200 text-xs font-semibold text-gray-600 uppercase tracking-wider font-battambang">
                    <th className="py-3 px-4">លេខលិខិត</th>
                    <th className="py-3 px-4">ប្រភេទ & គំរូលិខិត</th>
                    <th className="py-3 px-4">ចេញជូន (សិស្ស/បុគ្គលិក)</th>
                    <th className="py-3 px-4">កាលបរិច្ឆេទចេញ</th>
                    <th className="py-3 px-4">អ្នកចេញលិខិត</th>
                    <th className="py-3 px-4">ស្ថានភាព</th>
                    <th className="py-3 px-4 text-center">សកម្មភាព</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100 text-sm font-battambang">
                  {isLoadingIssues ? (
                    <tr>
                      <td colSpan={7} className="text-center py-8 text-gray-500">
                        កំពុងផ្ទុកទិន្នន័យ...
                      </td>
                    </tr>
                  ) : filteredIssues.length === 0 ? (
                    <tr>
                      <td colSpan={7} className="text-center py-8 text-gray-500">
                        ពុំមានទិន្នន័យលិខិតរដ្ឋបាលនៅឡើយទេ
                      </td>
                    </tr>
                  ) : (
                    filteredIssues.map((iss) => (
                      <tr key={iss.id} className="hover:bg-gray-50 transition">
                        <td className="py-3 px-4 font-mono font-bold text-blue-600">
                          {iss.letterNo}
                        </td>
                        <td className="py-3 px-4">
                          <span className="font-medium text-gray-900">{iss.templateTitleKm}</span>
                          <span className="block text-xs text-gray-400 font-mono">
                            {iss.templateCode}
                          </span>
                        </td>
                        <td className="py-3 px-4">
                          {iss.studentNameKm ? (
                            <div>
                              <span className="font-medium text-gray-900">
                                {iss.studentNameKm}
                              </span>
                              <span className="block text-xs text-gray-500">
                                សិស្ស: {iss.studentCode}
                              </span>
                            </div>
                          ) : iss.staffNameKm ? (
                            <div>
                              <span className="font-medium text-gray-900">
                                {iss.staffNameKm}
                              </span>
                              <span className="block text-xs text-gray-500">
                                បុគ្គលិក: {iss.staffCode}
                              </span>
                            </div>
                          ) : (
                            <span className="text-gray-400">-</span>
                          )}
                        </td>
                        <td className="py-3 px-4 text-gray-600 font-mono text-xs">
                          {iss.issuedDate}
                        </td>
                        <td className="py-3 px-4 text-gray-600">{iss.issuedBy}</td>
                        <td className="py-3 px-4">
                          {iss.status === 'ISSUED' ? (
                            <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-emerald-100 text-emerald-800">
                              បានចេញផ្លូវការ
                            </span>
                          ) : (
                            <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-rose-100 text-rose-800">
                              បានមោឃៈ
                            </span>
                          )}
                        </td>
                        <td className="py-3 px-4 text-center">
                          <div className="flex items-center justify-center gap-2">
                            <button
                              onClick={() => setViewingLetter(iss)}
                              className="p-1.5 text-blue-600 hover:bg-blue-50 rounded-lg transition"
                              title="មើល & បោះពុម្ព"
                            >
                              <Printer className="w-4 h-4" />
                            </button>
                            {iss.status === 'ISSUED' && (
                              <button
                                onClick={() => {
                                  setCancellingLetter(iss);
                                  setCancelReason('');
                                }}
                                className="p-1.5 text-rose-600 hover:bg-rose-50 rounded-lg transition"
                                title="មោឃៈលិខិត"
                              >
                                <Trash2 className="w-4 h-4" />
                              </button>
                            )}
                          </div>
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

      {/* TAB 2: ISSUE NEW LETTER */}
      {activeTab === 'issue-new' && (
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
          {/* Form */}
          <div className="lg:col-span-7 bg-white p-6 rounded-2xl border border-gray-200 shadow-sm space-y-6">
            <h2 className="text-lg font-bold text-gray-900 font-battambang flex items-center gap-2">
              <FileCheck className="w-5 h-5 text-blue-600" />
              បំពេញព័ត៌មានដើម្បីចេញលិខិតរដ្ឋបាល
            </h2>

            <form onSubmit={handleIssueSubmit} className="space-y-4 font-battambang">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  ជ្រើសរើសគំរូលិខិត *
                </label>
                <select
                  value={selectedTemplateId}
                  onChange={(e) => {
                    const val = e.target.value ? Number(e.target.value) : '';
                    setSelectedTemplateId(val);
                    const t = templates.find((item) => item.id === val);
                    if (t?.type === 'SALARY') {
                      setRecipientType('STAFF');
                    } else if (t?.type === 'CERTIFICATE' || t?.type === 'TRANSFER') {
                      setRecipientType('STUDENT');
                    }
                  }}
                  required
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                >
                  <option value="">-- ជ្រើសរើសគំរូលិខិត --</option>
                  {templates.map((t) => (
                    <option key={t.id} value={t.id}>
                      {t.titleKm} ({t.code})
                    </option>
                  ))}
                </select>
              </div>

              {/* Recipient Type */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  អ្នកទទួលលិខិត *
                </label>
                <div className="flex gap-4">
                  <label className="flex items-center gap-2 cursor-pointer">
                    <input
                      type="radio"
                      name="recipientType"
                      checked={recipientType === 'STUDENT'}
                      onChange={() => setRecipientType('STUDENT')}
                      className="text-blue-600 focus:ring-blue-500"
                    />
                    <span className="text-sm">សិស្ស (Student)</span>
                  </label>
                  <label className="flex items-center gap-2 cursor-pointer">
                    <input
                      type="radio"
                      name="recipientType"
                      checked={recipientType === 'STAFF'}
                      onChange={() => setRecipientType('STAFF')}
                      className="text-blue-600 focus:ring-blue-500"
                    />
                    <span className="text-sm">បុគ្គលិក / គ្រូបង្រៀន (Staff)</span>
                  </label>
                </div>
              </div>

              {/* Recipient Selector */}
              {recipientType === 'STUDENT' ? (
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">
                    ជ្រើសរើសសិស្ស *
                  </label>
                  <select
                    value={selectedStudentId}
                    onChange={(e) => setSelectedStudentId(e.target.value ? Number(e.target.value) : '')}
                    required
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                  >
                    <option value="">-- ជ្រើសរើសសិស្ស --</option>
                    {studentsList.map((s) => (
                      <option key={s.id} value={s.id}>
                        {s.code} - {s.nameKm} ({s.gender === 'MALE' ? 'ប្រុស' : 'ស្រី'})
                      </option>
                    ))}
                  </select>
                </div>
              ) : (
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">
                    ជ្រើសរើសបុគ្គលិក *
                  </label>
                  <select
                    value={selectedStaffId}
                    onChange={(e) => setSelectedStaffId(e.target.value ? Number(e.target.value) : '')}
                    required
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                  >
                    <option value="">-- ជ្រើសរើសបុគ្គលិក --</option>
                    {staffList.map((st) => (
                      <option key={st.id} value={st.id}>
                        {st.code} - {st.nameKm} ({st.position || 'បុគ្គលិក'})
                      </option>
                    ))}
                  </select>
                </div>
              )}

              {/* Dynamic Placeholders Input */}
              <div className="pt-2 border-t border-gray-200">
                <h3 className="text-sm font-semibold text-gray-800 mb-2">
                  ទិន្នន័យបំពេញបន្ថែម (Custom Placeholders)
                </h3>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                  <div>
                    <label className="block text-xs text-gray-500 mb-1">
                      គោលបំណង / យកទៅប្រើប្រាស់ (purpose)
                    </label>
                    <input
                      type="text"
                      value={customFields.purpose || ''}
                      onChange={(e) =>
                        setCustomFields({ ...customFields, purpose: e.target.value })
                      }
                      className="w-full px-3 py-1.5 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                    />
                  </div>

                  <div>
                    <label className="block text-xs text-gray-500 mb-1">
                      មូលហេតុ / ធុរៈ (reason)
                    </label>
                    <input
                      type="text"
                      value={customFields.reason || ''}
                      onChange={(e) =>
                        setCustomFields({ ...customFields, reason: e.target.value })
                      }
                      className="w-full px-3 py-1.5 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                    />
                  </div>

                  <div>
                    <label className="block text-xs text-gray-500 mb-1">
                      ប្រាក់ខែ / ប្រាក់បំណាច់ ($) (salary)
                    </label>
                    <input
                      type="text"
                      value={customFields.salary || ''}
                      onChange={(e) =>
                        setCustomFields({ ...customFields, salary: e.target.value })
                      }
                      className="w-full px-3 py-1.5 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                    />
                  </div>

                  <div>
                    <label className="block text-xs text-gray-500 mb-1">
                      កាលបរិច្ឆេទចាប់ផ្តើម (startDate)
                    </label>
                    <input
                      type="date"
                      value={customFields.startDate || ''}
                      onChange={(e) =>
                        setCustomFields({ ...customFields, startDate: e.target.value })
                      }
                      className="w-full px-3 py-1.5 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                    />
                  </div>
                </div>
              </div>

              <div className="pt-4">
                <button
                  type="submit"
                  disabled={issueMutation.isPending}
                  className="w-full flex items-center justify-center gap-2 py-2.5 px-4 bg-blue-600 hover:bg-blue-700 text-white rounded-xl text-sm font-semibold shadow-md transition disabled:opacity-50"
                >
                  <FileText className="w-4 h-4" />
                  {issueMutation.isPending ? 'កំពុងចេញលិខិត...' : 'ចេញលិខិត និងរក្សាទុក Snapshot'}
                </button>
              </div>
            </form>
          </div>

          {/* Template Info / Quick Preview */}
          <div className="lg:col-span-5 bg-gray-50 p-6 rounded-2xl border border-gray-200 flex flex-col justify-between">
            <div>
              <h3 className="text-base font-bold text-gray-900 font-battambang mb-3 flex items-center gap-2">
                <Eye className="w-4 h-4 text-blue-600" />
                គំរូទម្រង់លិខិត
              </h3>

              {selectedTemplate ? (
                <div className="space-y-3 font-battambang">
                  <div className="p-3 bg-white rounded-xl border border-gray-200">
                    <span className="text-xs text-gray-400 uppercase">ចំណងជើង</span>
                    <p className="font-semibold text-gray-900">{selectedTemplate.titleKm}</p>
                    <span className="text-xs text-blue-600 font-mono">
                      កូដ: {selectedTemplate.code} | ប្រភេទ: {selectedTemplate.type}
                    </span>
                  </div>

                  <div className="p-3 bg-white rounded-xl border border-gray-200 text-xs">
                    <span className="text-gray-400 block mb-1">អត្ថបទគំរូ (Raw Template Body):</span>
                    <p className="whitespace-pre-line text-gray-700 leading-relaxed max-h-56 overflow-y-auto">
                      {selectedTemplate.bodyKm}
                    </p>
                  </div>

                  <div className="p-3 bg-blue-50 rounded-xl border border-blue-200 text-xs text-blue-800">
                    <span className="font-semibold block mb-1">អថេរស្វ័យប្រវត្តិ (Auto Placeholders):</span>
                    <p className="leading-relaxed">
                      {selectedTemplate.placeholders ||
                        '{{student_name}}, {{student_code}}, {{class}}, {{date}}, {{director_name}}'}
                    </p>
                  </div>
                </div>
              ) : (
                <div className="text-center py-12 text-gray-400 font-battambang">
                  សូមជ្រើសរើសគំរូលិខិតនៅខាងឆ្វេង ដើម្បីមើលគំរូ និងរៀបចំចេញលិខិត
                </div>
              )}
            </div>

            <div className="mt-6 pt-4 border-t border-gray-200 text-xs text-gray-500 font-battambang">
              <p>
                * លេខលិខិតនឹងត្រូវបានរត់ស្វ័យប្រវត្តិតាមទម្រង់{' '}
                <span className="font-mono font-bold text-gray-700">00X/2026</span>។
              </p>
              <p className="mt-1">
                * ខ្លឹមសារលិខិតត្រូវបាន snapshot ទុកជាក់ស្តែង ធានាមិនផ្លាស់ប្តូរនៅពេលក្រោយ។
              </p>
            </div>
          </div>
        </div>
      )}

      {/* TAB 3: TEMPLATES LIST */}
      {activeTab === 'templates' && (
        <div className="space-y-4">
          <div className="flex justify-between items-center bg-white p-4 rounded-xl border border-gray-200 shadow-sm">
            <div>
              <h2 className="text-base font-bold text-gray-900 font-battambang">
                បញ្ជីគំរូលិខិតផ្លូវការ (Letter Templates)
              </h2>
              <p className="text-xs text-gray-500 font-battambang">
                គំរូលិខិតរដ្ឋបាលសម្រាប់សាលា អាចបង្កើត និងកែសម្រួលបាន
              </p>
            </div>
            <button
              onClick={() => setIsNewTemplateModalOpen(true)}
              className="flex items-center gap-2 px-3.5 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-lg text-sm font-medium font-battambang transition shadow-sm"
            >
              <Plus className="w-4 h-4" />
              បង្កើតគំរូថ្មី
            </button>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {templates.map((tmpl) => (
              <div
                key={tmpl.id}
                className="bg-white p-5 rounded-xl border border-gray-200 shadow-sm flex flex-col justify-between font-battambang"
              >
                <div>
                  <div className="flex items-center justify-between">
                    <span className="px-2 py-0.5 rounded text-xs font-mono font-semibold bg-blue-50 text-blue-700">
                      {tmpl.code}
                    </span>
                    <span className="text-xs text-gray-400 uppercase">{tmpl.type}</span>
                  </div>
                  <h3 className="text-base font-bold text-gray-900 mt-2">{tmpl.titleKm}</h3>
                  {tmpl.titleEn && (
                    <p className="text-xs text-gray-400 font-sans">{tmpl.titleEn}</p>
                  )}
                  <p className="mt-3 text-xs text-gray-600 line-clamp-3 whitespace-pre-line bg-gray-50 p-2.5 rounded-lg border border-gray-100">
                    {tmpl.bodyKm}
                  </p>
                </div>

                <div className="mt-4 pt-3 border-t border-gray-100 flex items-center justify-between text-xs text-gray-500">
                  <span>អថេរ: {tmpl.placeholders || '-'}</span>
                  <button
                    onClick={() => {
                      setSelectedTemplateId(tmpl.id);
                      setActiveTab('issue-new');
                    }}
                    className="text-blue-600 hover:underline font-semibold"
                  >
                    ប្រើគំរូនេះ &rarr;
                  </button>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* MODAL: VIEW & PRINT OFFICIAL LETTER */}
      {viewingLetter && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm p-4 overflow-y-auto">
          <div className="bg-white rounded-2xl max-w-3xl w-full max-h-[90vh] flex flex-col shadow-2xl">
            {/* Modal Header */}
            <div className="p-4 border-b border-gray-200 flex items-center justify-between no-print">
              <div className="flex items-center gap-2">
                <Printer className="w-5 h-5 text-blue-600" />
                <h3 className="font-bold text-gray-900 font-battambang">
                  បោះពុម្ពលិខិតរដ្ឋបាលផ្លូវការ (លេខ: {viewingLetter.letterNo})
                </h3>
              </div>
              <div className="flex items-center gap-3">
                <button
                  onClick={handlePrint}
                  className="flex items-center gap-1.5 px-3 py-1.5 bg-blue-600 hover:bg-blue-700 text-white rounded-lg text-sm font-medium font-battambang transition shadow-sm"
                >
                  <Printer className="w-4 h-4" />
                  បោះពុម្ព (Print)
                </button>
                <button
                  onClick={() => setViewingLetter(null)}
                  className="p-1.5 text-gray-400 hover:text-gray-600 rounded-lg"
                >
                  <X className="w-5 h-5" />
                </button>
              </div>
            </div>

            {/* Printable Content Frame */}
            <div className="p-8 overflow-y-auto" id="print-letter-section">
              <div className="border border-gray-300 p-8 rounded-xl bg-white text-black font-battambang">
                {/* Kingdom Header */}
                <div className="text-center space-y-1 mb-8">
                  <h2 className="text-lg font-bold">ព្រះរាជាណាចក្រកម្ពុជា</h2>
                  <h3 className="text-base font-bold">ជាតិ សាសនា ព្រះមហាក្សត្រ</h3>
                  <div className="text-sm font-sans tracking-widest text-gray-500">
                    3 3 3
                  </div>
                </div>

                {/* School Header & Date */}
                <div className="flex justify-between items-start mb-8 text-sm">
                  <div className="space-y-1">
                    <p className="font-bold text-base text-gray-900">
                      {schoolInfo?.nameKm || 'សាលារៀន ជំនាន់ថ្មី'}
                    </p>
                    <p className="text-xs text-gray-600">
                      អាសយដ្ឋាន: {schoolInfo?.address || 'រាជធានីភ្នំពេញ'}
                    </p>
                    <p className="text-xs text-gray-600">
                      ទូរស័ព្ទ: {schoolInfo?.phone || '012 345 678'}
                    </p>
                    <p className="text-xs font-mono font-bold text-blue-700 mt-2">
                      លេខ: {viewingLetter.letterNo}
                    </p>
                  </div>

                  <div className="text-right text-xs space-y-1">
                    <p>រាជធានីភ្នំពេញ, ថ្ងៃទី {viewingLetter.issuedDate.split('-')[2]} ខែ {viewingLetter.issuedDate.split('-')[1]} ឆ្នាំ {viewingLetter.issuedDate.split('-')[0]}</p>
                    <p className="font-semibold text-gray-700">
                      {viewingLetter.status === 'CANCELLED' && (
                        <span className="text-rose-600 font-bold border border-rose-600 px-2 py-0.5 rounded">
                          លិខិតនេះត្រូវបានមោឃៈ
                        </span>
                      )}
                    </p>
                  </div>
                </div>

                {/* Letter Title */}
                <div className="text-center my-8">
                  <h1 className="text-xl font-bold uppercase underline tracking-wide">
                    {viewingLetter.templateTitleKm}
                  </h1>
                </div>

                {/* Letter Body Snapshot */}
                <div className="my-8 text-sm leading-relaxed whitespace-pre-line text-justify px-4">
                  {viewingLetter.contentSnapshot}
                </div>

                {/* Footer Signatures & Stamp */}
                <div className="mt-16 grid grid-cols-2 text-center text-sm pt-4">
                  <div>
                    <p className="font-semibold text-xs text-gray-500">បានឃើញ និងឯកភាព</p>
                    <p className="mt-1 font-bold">ប្រធានផ្នែករដ្ឋបាល</p>
                  </div>

                  <div className="flex flex-col items-center">
                    <p className="font-bold">នាយកសាលា</p>
                    <div className="relative my-4 w-32 h-20 flex items-center justify-center">
                      {schoolInfo?.stampImage ? (
                        <img
                          src={schoolInfo.stampImage}
                          alt="Stamp"
                          className="absolute inset-0 w-full h-full object-contain opacity-80"
                        />
                      ) : (
                        <div className="w-16 h-16 rounded-full border-2 border-rose-500 border-dashed flex items-center justify-center text-[10px] text-rose-500 font-bold rotate-[-12deg]">
                          ត្រាសាលា
                        </div>
                      )}
                      {schoolInfo?.signatureImage && (
                        <img
                          src={schoolInfo.signatureImage}
                          alt="Signature"
                          className="absolute inset-0 w-full h-full object-contain"
                        />
                      )}
                    </div>
                    <p className="font-bold underline">
                      {schoolInfo?.directorName || 'គង់ សុខា'}
                    </p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* MODAL: CANCEL LETTER */}
      {cancellingLetter && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm p-4">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-xl space-y-4 font-battambang">
            <h3 className="text-base font-bold text-gray-900 flex items-center gap-2">
              <AlertCircle className="w-5 h-5 text-rose-600" />
              មោឃៈលិខិតរដ្ឋបាល
            </h3>
            <p className="text-sm text-gray-600">
              តើអ្នកពិតជាចង់មោឃៈលិខិតលេខ{' '}
              <span className="font-bold font-mono text-gray-900">
                {cancellingLetter.letterNo}
              </span>{' '}
              មែនឬទេ?
            </p>

            <div>
              <label className="block text-xs font-semibold text-gray-700 mb-1">
                មូលហេតុនៃការមោឃៈ *
              </label>
              <textarea
                value={cancelReason}
                onChange={(e) => setCancelReason(e.target.value)}
                placeholder="សូមបញ្ជាក់មូលហេតុនៃការមោឃៈ..."
                rows={3}
                required
                className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-rose-500"
              />
            </div>

            <div className="flex justify-end gap-3 pt-2">
              <button
                type="button"
                onClick={() => setCancellingLetter(null)}
                className="px-4 py-2 border border-gray-300 text-gray-700 rounded-xl text-sm font-medium hover:bg-gray-50 transition"
              >
                បោះបង់
              </button>
              <button
                type="button"
                disabled={!cancelReason.trim() || cancelMutation.isPending}
                onClick={() =>
                  cancelMutation.mutate({
                    id: cancellingLetter.id,
                    reason: cancelReason,
                  })
                }
                className="px-4 py-2 bg-rose-600 hover:bg-rose-700 text-white rounded-xl text-sm font-semibold transition disabled:opacity-50"
              >
                {cancelMutation.isPending ? 'កំពុងមោឃៈ...' : 'យល់ព្រមមោឃៈ'}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* MODAL: CREATE NEW TEMPLATE */}
      {isNewTemplateModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm p-4 overflow-y-auto">
          <div className="bg-white rounded-2xl max-w-lg w-full p-6 shadow-xl space-y-4 font-battambang">
            <div className="flex items-center justify-between border-b border-gray-200 pb-3">
              <h3 className="font-bold text-gray-900">បង្កើតគំរូលិខិតរដ្ឋបាលថ្មី</h3>
              <button
                onClick={() => setIsNewTemplateModalOpen(false)}
                className="text-gray-400 hover:text-gray-600"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <form
              onSubmit={(e) => {
                e.preventDefault();
                createTemplateMutation.mutate(newTemplate);
              }}
              className="space-y-3"
            >
              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">
                  កូដគំរូ (Code) *
                </label>
                <input
                  type="text"
                  required
                  placeholder="e.g. TMPL-LEAVE-01"
                  value={newTemplate.code}
                  onChange={(e) => setNewTemplate({ ...newTemplate, code: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm font-mono focus:outline-none focus:ring-2 focus:ring-blue-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">
                  ប្រភេទលិខិត (Type) *
                </label>
                <select
                  value={newTemplate.type}
                  onChange={(e) => setNewTemplate({ ...newTemplate, type: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                >
                  <option value="CERTIFICATE">លិខិតបញ្ជាក់ (CERTIFICATE)</option>
                  <option value="SALARY">លិខិតបញ្ជាក់ប្រាក់ខែ (SALARY)</option>
                  <option value="LEAVE">លិខិតអនុញ្ញាតច្បាប់ (LEAVE)</option>
                  <option value="TRANSFER">លិខិតផ្ទេរការសិក្សា (TRANSFER)</option>
                  <option value="OTHER">ផ្សេងៗ (OTHER)</option>
                </select>
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">
                  ចំណងជើងជាភាសាខ្មែរ (Title Khmer) *
                </label>
                <input
                  type="text"
                  required
                  placeholder="e.g. លិខិតបញ្ជាក់ការសិក្សា"
                  value={newTemplate.titleKm}
                  onChange={(e) =>
                    setNewTemplate({ ...newTemplate, titleKm: e.target.value })
                  }
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">
                  ខ្លឹមសារគំរូ (Body Text with Placeholders) *
                </label>
                <textarea
                  required
                  rows={4}
                  placeholder="នាយកសាលា សូមបញ្ជាក់ថា សិស្សឈ្មោះ {{student_name}}..."
                  value={newTemplate.bodyKm}
                  onChange={(e) =>
                    setNewTemplate({ ...newTemplate, bodyKm: e.target.value })
                  }
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">
                  បញ្ជីអថេរ (Placeholders)
                </label>
                <input
                  type="text"
                  placeholder="{{student_name}}, {{class}}, {{date}}"
                  value={newTemplate.placeholders || ''}
                  onChange={(e) =>
                    setNewTemplate({ ...newTemplate, placeholders: e.target.value })
                  }
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                />
              </div>

              <div className="flex justify-end gap-3 pt-3">
                <button
                  type="button"
                  onClick={() => setIsNewTemplateModalOpen(false)}
                  className="px-4 py-2 border border-gray-300 text-gray-700 rounded-xl text-sm font-medium hover:bg-gray-50 transition"
                >
                  បោះបង់
                </button>
                <button
                  type="submit"
                  disabled={createTemplateMutation.isPending}
                  className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-xl text-sm font-semibold transition disabled:opacity-50"
                >
                  {createTemplateMutation.isPending ? 'កំពុងរក្សាទុក...' : 'រក្សាទុកគំរូ'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
export default AdministrativeLettersPage;
