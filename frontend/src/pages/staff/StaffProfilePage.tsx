import React, { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { staffApi } from '../../api/staff';
import {
  CreateStaffAccountRequest,
  CreateStaffContractRequest,
  CreateStaffEducationRequest,
  CreateStaffExperienceRequest,
} from '../../types';
import {
  ArrowLeft,
  Printer,
  UserPlus,
  Camera,
  Calendar,
  Briefcase,
  GraduationCap,
  FileText,
  Building,
  Phone,
  Mail,
  ShieldCheck,
  CheckCircle2,
  AlertCircle,
  Plus,
  Trash2,
  FileCheck,
  ExternalLink,
} from 'lucide-react';

export const StaffProfilePage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const staffId = Number(id);

  const [activeTab, setActiveTab] = useState<'overview' | 'contracts' | 'education' | 'experience' | 'documents'>('overview');
  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  // Modals
  const [isAccountModalOpen, setIsAccountModalOpen] = useState(false);
  const [accountForm, setAccountForm] = useState<CreateStaffAccountRequest>({
    username: '',
    password: '',
    roleCode: 'TEACHER',
  });

  const [isContractModalOpen, setIsContractModalOpen] = useState(false);
  const [contractForm, setContractForm] = useState<CreateStaffContractRequest>({
    contractType: 'FULL_TIME',
    startDate: new Date().toISOString().split('T')[0],
    endDate: '',
    salary: 500,
    currency: 'USD',
  });

  const [isEducationModalOpen, setIsEducationModalOpen] = useState(false);
  const [educationForm, setEducationForm] = useState<CreateStaffEducationRequest>({
    degree: '',
    institution: '',
    major: '',
    graduatedYear: new Date().getFullYear(),
  });

  const [isExperienceModalOpen, setIsExperienceModalOpen] = useState(false);
  const [experienceForm, setExperienceForm] = useState<CreateStaffExperienceRequest>({
    institutionName: '',
    position: '',
    startDate: '',
    endDate: '',
    description: '',
  });

  const [isDocModalOpen, setIsDocModalOpen] = useState(false);
  const [docName, setDocName] = useState('');
  const [docFile, setDocFile] = useState<File | null>(null);

  // Fetch full staff detail
  const { data: staff, isLoading, isError } = useQuery({
    queryKey: ['staff-detail', staffId],
    queryFn: () => staffApi.getStaffDetail(staffId),
    enabled: !!staffId,
  });

  // Photo Mutation
  const photoMutation = useMutation({
    mutationFn: (file: File) => staffApi.uploadPhoto(staffId, file),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['staff-detail', staffId] });
      setSuccessMessage('បានផ្លាស់ប្តូររូបថតបុគ្គលិកជោគជ័យ!');
      setTimeout(() => setSuccessMessage(null), 4000);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.messageKh || 'មិនអាច Upload រូបថតបានឡើយ');
    },
  });

  // Create Account Mutation
  const accountMutation = useMutation({
    mutationFn: (data: CreateStaffAccountRequest) => staffApi.createLoginAccount(staffId, data),
    onSuccess: (data) => {
      queryClient.invalidateQueries({ queryKey: ['staff-detail', staffId] });
      setIsAccountModalOpen(false);
      setSuccessMessage(`បានបង្កើតគណនីចូលប្រព័ន្ធ (${data.sysUsername}) ជោគជ័យ!`);
      setTimeout(() => setSuccessMessage(null), 4000);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.messageKh || 'មិនអាចបង្កើតគណនីចូលប្រព័ន្ធបានឡើយ');
    },
  });

  // Contract Mutation
  const contractMutation = useMutation({
    mutationFn: (data: CreateStaffContractRequest) => staffApi.addContract(staffId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['staff-detail', staffId] });
      setIsContractModalOpen(false);
      setSuccessMessage('បានបន្ថែមកិច្ចសន្យាការងារជោគជ័យ!');
      setTimeout(() => setSuccessMessage(null), 4000);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.messageKh || 'មិនអាចបន្ថែមកិច្ចសន្យាបានឡើយ');
    },
  });

  // Education Mutation
  const educationMutation = useMutation({
    mutationFn: (data: CreateStaffEducationRequest) => staffApi.addEducation(staffId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['staff-detail', staffId] });
      setIsEducationModalOpen(false);
      setSuccessMessage('បានបន្ថែមកម្រិតវប្បធម៌ជោគជ័យ!');
      setTimeout(() => setSuccessMessage(null), 4000);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.messageKh || 'មិនអាចបន្ថែមកម្រិតវប្បធម៌បានឡើយ');
    },
  });

  const deleteEduMutation = useMutation({
    mutationFn: (eduId: number) => staffApi.deleteEducation(staffId, eduId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['staff-detail', staffId] });
      setSuccessMessage('បានលុបកម្រិតវប្បធម៌ជោគជ័យ!');
      setTimeout(() => setSuccessMessage(null), 4000);
    },
  });

  // Experience Mutation
  const experienceMutation = useMutation({
    mutationFn: (data: CreateStaffExperienceRequest) => staffApi.addExperience(staffId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['staff-detail', staffId] });
      setIsExperienceModalOpen(false);
      setSuccessMessage('បានបន្ថែមបទពិសោធន៍ការងារជោគជ័យ!');
      setTimeout(() => setSuccessMessage(null), 4000);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.messageKh || 'មិនអាចបន្ថែមបទពិសោធន៍បានឡើយ');
    },
  });

  const deleteExpMutation = useMutation({
    mutationFn: (expId: number) => staffApi.deleteExperience(staffId, expId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['staff-detail', staffId] });
      setSuccessMessage('បានលុបបទពិសោធន៍ការងារជោគជ័យ!');
      setTimeout(() => setSuccessMessage(null), 4000);
    },
  });

  // Document Mutation
  const documentMutation = useMutation({
    mutationFn: ({ name, file }: { name: string; file: File }) =>
      staffApi.uploadDocument(staffId, name, file),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['staff-detail', staffId] });
      setIsDocModalOpen(false);
      setDocName('');
      setDocFile(null);
      setSuccessMessage('បានផ្ទុកឡើងឯកសារភ្ជាប់ជោគជ័យ!');
      setTimeout(() => setSuccessMessage(null), 4000);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.messageKh || 'មិនអាចផ្ទុកឡើងឯកសារបានឡើយ');
    },
  });

  const deleteDocMutation = useMutation({
    mutationFn: (docId: number) => staffApi.deleteDocument(staffId, docId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['staff-detail', staffId] });
      setSuccessMessage('បានលុបឯកសារភ្ជាប់ជោគជ័យ!');
      setTimeout(() => setSuccessMessage(null), 4000);
    },
  });

  const handlePhotoSelect = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (e.target.files && e.target.files[0]) {
      photoMutation.mutate(e.target.files[0]);
    }
  };

  const handlePrint = () => {
    window.print();
  };

  if (isLoading) {
    return (
      <div className="flex h-64 items-center justify-center">
        <div className="h-8 w-8 animate-spin rounded-full border-4 border-indigo-600 border-t-transparent" />
      </div>
    );
  }

  if (isError || !staff) {
    return (
      <div className="rounded-xl border border-rose-200 bg-rose-50 p-6 text-center text-rose-700">
        <AlertCircle className="mx-auto mb-2 h-8 w-8" />
        <p className="font-medium">មិនអាចទាញយកព័ត៌មានបុគ្គលិកបានឡើយ</p>
        <button
          onClick={() => navigate('/hr/staff')}
          className="mt-4 rounded-lg bg-indigo-600 px-4 py-2 text-sm text-white hover:bg-indigo-700"
        >
          ត្រឡប់ក្រោយ
        </button>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Non-print Back Bar & Actions */}
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between print:hidden">
        <button
          onClick={() => navigate('/hr/staff')}
          className="inline-flex items-center gap-1.5 text-sm font-medium text-slate-600 hover:text-indigo-600 transition-colors"
        >
          <ArrowLeft className="h-4 w-4" />
          <span>ត្រឡប់ទៅបញ្ជីបុគ្គលិក</span>
        </button>

        <div className="flex flex-wrap items-center gap-2">
          {!staff.sysUserId && (
            <button
              onClick={() => {
                setAccountForm({
                  username: (staff.code.toLowerCase().replace(/[^a-z0-9]/g, '')),
                  password: 'Password@123',
                  roleCode: staff.position === 'TEACHER' ? 'TEACHER' : 'HR_OFFICER',
                });
                setIsAccountModalOpen(true);
              }}
              className="inline-flex items-center gap-1.5 rounded-lg border border-slate-300 bg-white px-3.5 py-2 text-sm font-medium text-slate-700 shadow-xs hover:bg-slate-50 transition-colors"
            >
              <UserPlus className="h-4 w-4 text-indigo-600" />
              <span>បង្កើតគណនីចូលប្រព័ន្ធ</span>
            </button>
          )}

          <button
            onClick={handlePrint}
            className="inline-flex items-center gap-1.5 rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white shadow-xs hover:bg-indigo-700 transition-colors"
          >
            <Printer className="h-4 w-4" />
            <span>បោះពុម្ពប្រវត្តិរូប (Print CV)</span>
          </button>
        </div>
      </div>

      {/* Notifications */}
      {successMessage && (
        <div className="flex items-center gap-2 rounded-lg border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-800 animate-fadeIn print:hidden">
          <CheckCircle2 className="h-5 w-5 text-emerald-600 shrink-0" />
          <span>{successMessage}</span>
        </div>
      )}
      {errorMessage && (
        <div className="flex items-center gap-2 rounded-lg border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-800 animate-fadeIn print:hidden">
          <AlertCircle className="h-5 w-5 text-rose-600 shrink-0" />
          <span>{errorMessage}</span>
        </div>
      )}

      {/* Profile Header Card */}
      <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-xs print:hidden">
        <div className="flex flex-col gap-6 sm:flex-row sm:items-start">
          {/* Photo */}
          <div className="relative group shrink-0">
            {staff.photo ? (
              <img
                src={staff.photo}
                alt={staff.nameKm}
                className="h-32 w-32 rounded-2xl object-cover border-2 border-slate-100 shadow-xs"
              />
            ) : (
              <div className="flex h-32 w-32 items-center justify-center rounded-2xl bg-indigo-50 border-2 border-indigo-100 text-indigo-600 text-3xl font-bold">
                {staff.nameKm.charAt(0)}
              </div>
            )}

            <label className="absolute inset-0 flex flex-col items-center justify-center rounded-2xl bg-slate-900/60 text-white opacity-0 group-hover:opacity-100 cursor-pointer transition-opacity">
              <Camera className="h-6 w-6 mb-1" />
              <span className="text-xs font-medium">ប្តូររូបថត</span>
              <input
                type="file"
                accept="image/*"
                onChange={handlePhotoSelect}
                className="hidden"
              />
            </label>
          </div>

          {/* Bio Details */}
          <div className="flex-1 space-y-3">
            <div className="flex flex-wrap items-center gap-3">
              <h2 className="text-2xl font-bold text-slate-800">{staff.nameKm}</h2>
              {staff.nameEn && (
                <span className="text-base text-slate-400 font-medium">({staff.nameEn})</span>
              )}
              <span className="font-mono text-xs rounded-md bg-slate-100 px-2.5 py-1 text-slate-700 font-bold">
                {staff.code}
              </span>
              <span
                className={`rounded-full px-2.5 py-0.5 text-xs font-semibold ${
                  staff.status === 'ACTIVE'
                    ? 'bg-emerald-50 text-emerald-700 border border-emerald-200'
                    : 'bg-slate-100 text-slate-600 border border-slate-200'
                }`}
              >
                {staff.status === 'ACTIVE' ? 'កំពុងបម្រើការងារ' : staff.status}
              </span>
            </div>

            <div className="grid grid-cols-1 gap-2 text-sm text-slate-600 sm:grid-cols-2 lg:grid-cols-3">
              <div className="flex items-center gap-2">
                <Briefcase className="h-4 w-4 text-slate-400" />
                <span>មុខតំណែង៖ <strong className="text-slate-800">{staff.position === 'TEACHER' ? 'គ្រូបង្រៀន (Teacher)' : staff.position}</strong></span>
              </div>
              <div className="flex items-center gap-2">
                <Building className="h-4 w-4 text-slate-400" />
                <span>សាខា៖ <strong className="text-slate-800">{staff.branchNameKm || 'ទីស្នាក់ការកណ្តាល'}</strong></span>
              </div>
              <div className="flex items-center gap-2">
                <Phone className="h-4 w-4 text-slate-400" />
                <span>ទូរស័ព្ទ៖ <strong className="text-slate-800">{staff.phone}</strong></span>
              </div>
              <div className="flex items-center gap-2">
                <Calendar className="h-4 w-4 text-slate-400" />
                <span>ថ្ងៃចូលធ្វើការ៖ <strong className="text-slate-800">{staff.hireDate}</strong></span>
              </div>
              {staff.email && (
                <div className="flex items-center gap-2">
                  <Mail className="h-4 w-4 text-slate-400" />
                  <span>អ៊ីមែល៖ <strong className="text-slate-800">{staff.email}</strong></span>
                </div>
              )}
              <div className="flex items-center gap-2">
                <ShieldCheck className="h-4 w-4 text-slate-400" />
                <span>
                  គណនីប្រព័ន្ធ៖{' '}
                  {staff.sysUsername ? (
                    <strong className="text-emerald-700 font-semibold">{staff.sysUsername} ({staff.sysUserRole || 'អ្នកប្រើប្រាស់'})</strong>
                  ) : (
                    <span className="text-slate-400 italic">មិនទាន់បង្កើត</span>
                  )}
                </span>
              </div>
            </div>
          </div>
        </div>

        {/* Tabs Bar */}
        <div className="mt-6 flex border-b border-slate-200 gap-6 text-sm font-medium text-slate-600">
          <button
            onClick={() => setActiveTab('overview')}
            className={`pb-3 border-b-2 font-medium transition-colors cursor-pointer ${
              activeTab === 'overview'
                ? 'border-indigo-600 text-indigo-600 font-bold'
                : 'border-transparent hover:text-slate-900'
            }`}
          >
            ព័ត៌មានទូទៅ (Overview)
          </button>
          <button
            onClick={() => setActiveTab('contracts')}
            className={`pb-3 border-b-2 font-medium transition-colors cursor-pointer ${
              activeTab === 'contracts'
                ? 'border-indigo-600 text-indigo-600 font-bold'
                : 'border-transparent hover:text-slate-900'
            }`}
          >
            កិច្ចសន្យាការងារ ({staff.contracts.length})
          </button>
          <button
            onClick={() => setActiveTab('education')}
            className={`pb-3 border-b-2 font-medium transition-colors cursor-pointer ${
              activeTab === 'education'
                ? 'border-indigo-600 text-indigo-600 font-bold'
                : 'border-transparent hover:text-slate-900'
            }`}
          >
            កម្រិតវប្បធម៌ ({staff.educations.length})
          </button>
          <button
            onClick={() => setActiveTab('experience')}
            className={`pb-3 border-b-2 font-medium transition-colors cursor-pointer ${
              activeTab === 'experience'
                ? 'border-indigo-600 text-indigo-600 font-bold'
                : 'border-transparent hover:text-slate-900'
            }`}
          >
            បទពិសោធន៍ការងារ ({staff.experiences.length})
          </button>
          <button
            onClick={() => setActiveTab('documents')}
            className={`pb-3 border-b-2 font-medium transition-colors cursor-pointer ${
              activeTab === 'documents'
                ? 'border-indigo-600 text-indigo-600 font-bold'
                : 'border-transparent hover:text-slate-900'
            }`}
          >
            ឯកសារភ្ជាប់ ({staff.documents.length})
          </button>
        </div>
      </div>

      {/* Tab Contents (Screen View) */}
      <div className="print:hidden">
        {activeTab === 'overview' && (
          <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
            <div className="rounded-xl border border-slate-200 bg-white p-5 shadow-xs space-y-3">
              <h3 className="text-base font-bold text-slate-800 border-b border-slate-100 pb-2">
                ព័ត៌មានផ្ទាល់ខ្លួន (Personal Info)
              </h3>
              <div className="grid grid-cols-2 gap-3 text-sm">
                <div>
                  <span className="text-xs text-slate-400 block">ឈ្មោះជាភាសាខ្មែរ</span>
                  <span className="font-semibold text-slate-800">{staff.nameKm}</span>
                </div>
                <div>
                  <span className="text-xs text-slate-400 block">ឈ្មោះជាភាសាអង់គ្លេស</span>
                  <span className="font-semibold text-slate-800">{staff.nameEn || '-'}</span>
                </div>
                <div>
                  <span className="text-xs text-slate-400 block">ភេទ</span>
                  <span className="font-semibold text-slate-800">{staff.gender === 'MALE' ? 'ប្រុស' : 'ស្រី'}</span>
                </div>
                <div>
                  <span className="text-xs text-slate-400 block">ថ្ងៃខែឆ្នាំកំណើត</span>
                  <span className="font-semibold text-slate-800">{staff.dob || '-'}</span>
                </div>
              </div>
            </div>

            <div className="rounded-xl border border-slate-200 bg-white p-5 shadow-xs space-y-3">
              <h3 className="text-base font-bold text-slate-800 border-b border-slate-100 pb-2">
                ព័ត៌មានការងារ & ទំនាក់ទំនង
              </h3>
              <div className="grid grid-cols-2 gap-3 text-sm">
                <div>
                  <span className="text-xs text-slate-400 block">មុខតំណែង</span>
                  <span className="font-semibold text-slate-800">{staff.position}</span>
                </div>
                <div>
                  <span className="text-xs text-slate-400 block">ដេប៉ាតឺម៉ង់ / ផ្នែក</span>
                  <span className="font-semibold text-slate-800">{staff.department || '-'}</span>
                </div>
                <div>
                  <span className="text-xs text-slate-400 block">លេខទូរស័ព្ទ</span>
                  <span className="font-semibold text-slate-800">{staff.phone}</span>
                </div>
                <div>
                  <span className="text-xs text-slate-400 block">អ៊ីមែល</span>
                  <span className="font-semibold text-slate-800">{staff.email || '-'}</span>
                </div>
              </div>
            </div>
          </div>
        )}

        {activeTab === 'contracts' && (
          <div className="rounded-xl border border-slate-200 bg-white p-5 shadow-xs space-y-4">
            <div className="flex items-center justify-between border-b border-slate-100 pb-3">
              <h3 className="text-base font-bold text-slate-800">
                បញ្ជីកិច្ចសន្យាការងារ (Employment Contracts)
              </h3>
              <button
                onClick={() => setIsContractModalOpen(true)}
                className="inline-flex items-center gap-1 rounded-lg bg-indigo-600 px-3 py-1.5 text-xs font-semibold text-white hover:bg-indigo-700"
              >
                <Plus className="h-3.5 w-3.5" />
                <span>បន្ថែមកិច្ចសន្យា</span>
              </button>
            </div>

            {staff.contracts.length === 0 ? (
              <p className="text-center py-8 text-sm text-slate-400">មិនទាន់មានកិច្ចសន្យាការងារនៅឡើយ</p>
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full text-left text-sm text-slate-600">
                  <thead className="bg-slate-50 text-xs font-semibold uppercase text-slate-500 border-b border-slate-200">
                    <tr>
                      <th className="px-4 py-2.5">ប្រភេទកិច្ចសន្យា</th>
                      <th className="px-4 py-2.5">ថ្ងៃចាប់ផ្តើម</th>
                      <th className="px-4 py-2.5">ថ្ងៃបញ្ចប់</th>
                      <th className="px-4 py-2.5">ប្រាក់បៀវត្សរ៍</th>
                      <th className="px-4 py-2.5">ស្ថានភាព</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100 text-xs">
                    {staff.contracts.map((c) => (
                      <tr key={c.id}>
                        <td className="px-4 py-3 font-semibold text-slate-800">{c.contractType}</td>
                        <td className="px-4 py-3">{c.startDate}</td>
                        <td className="px-4 py-3">{c.endDate || 'មិនកំណត់ (Indefinite)'}</td>
                        <td className="px-4 py-3 font-bold text-slate-900">
                          {c.salary.toLocaleString()} {c.currency}
                        </td>
                        <td className="px-4 py-3">
                          <span
                            className={`rounded-full px-2 py-0.5 font-semibold text-xs ${
                              c.status === 'ACTIVE'
                                ? 'bg-emerald-50 text-emerald-700 border border-emerald-200'
                                : 'bg-slate-100 text-slate-600'
                            }`}
                          >
                            {c.status}
                          </span>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        )}

        {activeTab === 'education' && (
          <div className="rounded-xl border border-slate-200 bg-white p-5 shadow-xs space-y-4">
            <div className="flex items-center justify-between border-b border-slate-100 pb-3">
              <h3 className="text-base font-bold text-slate-800">
                កម្រិតវប្បធម៌ និងការអប់រំ (Education & Qualifications)
              </h3>
              <button
                onClick={() => setIsEducationModalOpen(true)}
                className="inline-flex items-center gap-1 rounded-lg bg-indigo-600 px-3 py-1.5 text-xs font-semibold text-white hover:bg-indigo-700"
              >
                <Plus className="h-3.5 w-3.5" />
                <span>បន្ថែមការអប់រំ</span>
              </button>
            </div>

            {staff.educations.length === 0 ? (
              <p className="text-center py-8 text-sm text-slate-400">មិនទាន់មានទិន្នន័យកម្រិតវប្បធម៌នៅឡើយ</p>
            ) : (
              <div className="space-y-3">
                {staff.educations.map((edu) => (
                  <div key={edu.id} className="flex items-start justify-between rounded-lg border border-slate-200 p-4 hover:bg-slate-50">
                    <div className="flex items-start gap-3">
                      <GraduationCap className="h-5 w-5 text-indigo-600 mt-0.5 shrink-0" />
                      <div>
                        <h4 className="font-bold text-slate-800 text-sm">{edu.degree}</h4>
                        <p className="text-xs text-slate-600 mt-0.5">{edu.institution}</p>
                        {edu.major && <p className="text-xs text-slate-500">ជំនាញ៖ {edu.major}</p>}
                        {edu.graduatedYear && (
                          <span className="inline-block mt-1 text-xs text-indigo-600 bg-indigo-50 px-2 py-0.5 rounded-sm font-semibold">
                            បញ្ចប់នៅឆ្នាំ {edu.graduatedYear}
                          </span>
                        )}
                      </div>
                    </div>
                    <button
                      onClick={() => deleteEduMutation.mutate(edu.id)}
                      className="text-slate-400 hover:text-rose-600 p-1"
                      title="លុប"
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}

        {activeTab === 'experience' && (
          <div className="rounded-xl border border-slate-200 bg-white p-5 shadow-xs space-y-4">
            <div className="flex items-center justify-between border-b border-slate-100 pb-3">
              <h3 className="text-base font-bold text-slate-800">
                បទពិសោធន៍ការងារកន្លងមក (Work Experience)
              </h3>
              <button
                onClick={() => setIsExperienceModalOpen(true)}
                className="inline-flex items-center gap-1 rounded-lg bg-indigo-600 px-3 py-1.5 text-xs font-semibold text-white hover:bg-indigo-700"
              >
                <Plus className="h-3.5 w-3.5" />
                <span>បន្ថែមបទពិសោធន៍</span>
              </button>
            </div>

            {staff.experiences.length === 0 ? (
              <p className="text-center py-8 text-sm text-slate-400">មិនទាន់មានទិន្នន័យបទពិសោធន៍ការងារនៅឡើយ</p>
            ) : (
              <div className="space-y-3">
                {staff.experiences.map((exp) => (
                  <div key={exp.id} className="flex items-start justify-between rounded-lg border border-slate-200 p-4 hover:bg-slate-50">
                    <div className="flex items-start gap-3">
                      <Briefcase className="h-5 w-5 text-indigo-600 mt-0.5 shrink-0" />
                      <div>
                        <h4 className="font-bold text-slate-800 text-sm">{exp.position}</h4>
                        <p className="text-xs text-slate-600 font-medium">{exp.institutionName}</p>
                        <p className="text-xs text-slate-400 mt-0.5">
                          {exp.startDate || '-'} ដល់ {exp.endDate || 'បច្ចុប្បន្ន'}
                        </p>
                        {exp.description && (
                          <p className="text-xs text-slate-600 mt-1 italic">{exp.description}</p>
                        )}
                      </div>
                    </div>
                    <button
                      onClick={() => deleteExpMutation.mutate(exp.id)}
                      className="text-slate-400 hover:text-rose-600 p-1"
                      title="លុប"
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}

        {activeTab === 'documents' && (
          <div className="rounded-xl border border-slate-200 bg-white p-5 shadow-xs space-y-4">
            <div className="flex items-center justify-between border-b border-slate-100 pb-3">
              <h3 className="text-base font-bold text-slate-800">
                ឯកសារភ្ជាប់ & លិខិតយោង (Attachments & Documents)
              </h3>
              <button
                onClick={() => setIsDocModalOpen(true)}
                className="inline-flex items-center gap-1 rounded-lg bg-indigo-600 px-3 py-1.5 text-xs font-semibold text-white hover:bg-indigo-700"
              >
                <Plus className="h-3.5 w-3.5" />
                <span>Upload ឯកសារ</span>
              </button>
            </div>

            {staff.documents.length === 0 ? (
              <p className="text-center py-8 text-sm text-slate-400">មិនទាន់មានឯកសារភ្ជាប់នៅឡើយ</p>
            ) : (
              <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
                {staff.documents.map((doc) => (
                  <div key={doc.id} className="flex items-center justify-between rounded-lg border border-slate-200 p-3 hover:bg-slate-50">
                    <div className="flex items-center gap-2.5 truncate">
                      <FileCheck className="h-5 w-5 text-indigo-600 shrink-0" />
                      <div className="truncate">
                        <a
                          href={doc.fileUrl}
                          target="_blank"
                          rel="noreferrer"
                          className="text-xs font-semibold text-slate-800 hover:text-indigo-600 truncate block"
                        >
                          {doc.documentName}
                        </a>
                        <span className="text-2xs text-slate-400">
                          {doc.fileSize ? `${Math.round(doc.fileSize / 1024)} KB` : ''}
                        </span>
                      </div>
                    </div>
                    <div className="flex items-center gap-1 shrink-0">
                      <a
                        href={doc.fileUrl}
                        target="_blank"
                        rel="noreferrer"
                        className="p-1 text-slate-400 hover:text-indigo-600"
                        title="មើលឯកសារ"
                      >
                        <ExternalLink className="h-3.5 w-3.5" />
                      </a>
                      <button
                        onClick={() => deleteDocMutation.mutate(doc.id)}
                        className="p-1 text-slate-400 hover:text-rose-600"
                        title="លុប"
                      >
                        <Trash2 className="h-3.5 w-3.5" />
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}
      </div>

      {/* ==================================================================== */}
      {/* PRINTABLE KHMER CV (Displayed only during window.print)              */}
      {/* ==================================================================== */}
      <div className="hidden print:block font-sans text-slate-900 bg-white p-4">
        <style dangerouslySetInnerHTML={{ __html: `
          @media print {
            body { background: white !important; font-family: 'Noto Sans Khmer', sans-serif !important; }
            @page { size: A4 portrait; margin: 12mm 15mm; }
          }
        `}} />

        {/* Official Header */}
        <div className="text-center mb-6">
          <p className="text-sm font-bold tracking-wider">ព្រះរាជាណាចក្រកម្ពុជា</p>
          <p className="text-xs font-bold tracking-widest mt-0.5">ជាតិ សាសនា ព្រះមហាក្សត្រ</p>
          <div className="mx-auto my-1 w-20 border-b border-slate-800" />
          <p className="text-xs font-semibold text-slate-700 mt-2">ក្រសួងអប់រំ យុវជន និងកីឡា</p>
          <p className="text-xs font-bold text-slate-900">សាលារៀន ជំនាន់ថ្មី ({staff.branchNameKm || 'ទីស្នាក់ការកណ្តាល'})</p>

          <h1 className="text-xl font-extrabold uppercase mt-4 underline decoration-1 underline-offset-4">
            ប្រវត្តិរូបសង្ខេបបុគ្គលិក / គ្រូបង្រៀន
          </h1>
          <p className="text-xs text-slate-500 mt-1 font-mono">CURRICULUM VITAE (Ref: {staff.code})</p>
        </div>

        {/* Top Profile Box */}
        <div className="flex items-start justify-between border-2 border-slate-800 p-4 rounded-md mb-6">
          <div className="space-y-1.5 text-xs flex-1">
            <p>• ឈ្មោះជាភាសាខ្មែរ៖ <strong className="text-sm">{staff.nameKm}</strong></p>
            <p>• ឈ្មោះជាឡាតាំង៖ <strong>{staff.nameEn || '-'}</strong></p>
            <p>• ភេទ៖ <strong>{staff.gender === 'MALE' ? 'ប្រុស' : 'ស្រី'}</strong> &nbsp;&nbsp;|&nbsp;&nbsp; ថ្ងៃខែឆ្នាំកំណើត៖ <strong>{staff.dob || '-'}</strong></p>
            <p>• លេខកូដសម្គាល់៖ <strong className="font-mono">{staff.code}</strong></p>
            <p>• មុខតំណែងបច្ចុប្បន្ន៖ <strong>{staff.position === 'TEACHER' ? 'គ្រូបង្រៀន' : staff.position}</strong> ({staff.department || 'បឋមសិក្សា'})</p>
            <p>• ថ្ងៃចូលបម្រើការងារ៖ <strong>{staff.hireDate}</strong> &nbsp;&nbsp;|&nbsp;&nbsp; ស្ថានភាព៖ <strong>{staff.status === 'ACTIVE' ? 'កំពុងបម្រើការងារ' : staff.status}</strong></p>
            <p>• លេខទូរស័ព្ទ៖ <strong>{staff.phone}</strong> &nbsp;&nbsp;|&nbsp;&nbsp; អ៊ីមែល៖ <strong>{staff.email || '-'}</strong></p>
          </div>

          <div className="w-28 h-36 border border-slate-400 flex items-center justify-center shrink-0 ml-4 overflow-hidden rounded-xs bg-slate-50">
            {staff.photo ? (
              <img src={staff.photo} alt={staff.nameKm} className="w-full h-full object-cover" />
            ) : (
              <span className="text-2xs text-slate-400 text-center px-1">រូបថត 4x6</span>
            )}
          </div>
        </div>

        {/* Section 1: Education */}
        <div className="mb-5">
          <h3 className="text-xs font-bold uppercase bg-slate-200 px-2 py-1 border-l-4 border-slate-800 mb-2">
            ១. កម្រិតវប្បធម៌ និងការអប់រំ (Education & Qualifications)
          </h3>
          {staff.educations.length === 0 ? (
            <p className="text-xs text-slate-500 italic pl-2">គ្មានទិន្នន័យ</p>
          ) : (
            <table className="w-full border-collapse border border-slate-400 text-2xs">
              <thead>
                <tr className="bg-slate-100">
                  <th className="border border-slate-400 p-1.5 text-left">កម្រិតសញ្ញាបត្រ</th>
                  <th className="border border-slate-400 p-1.5 text-left">គ្រឹះស្ថានសិក្សា</th>
                  <th className="border border-slate-400 p-1.5 text-left">ជំនាញឯកទេស</th>
                  <th className="border border-slate-400 p-1.5 text-center w-20">ឆ្នាំបញ្ចប់</th>
                </tr>
              </thead>
              <tbody>
                {staff.educations.map((e) => (
                  <tr key={e.id}>
                    <td className="border border-slate-400 p-1.5 font-bold">{e.degree}</td>
                    <td className="border border-slate-400 p-1.5">{e.institution}</td>
                    <td className="border border-slate-400 p-1.5">{e.major || '-'}</td>
                    <td className="border border-slate-400 p-1.5 text-center font-mono">{e.graduatedYear || '-'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>

        {/* Section 2: Experience */}
        <div className="mb-5">
          <h3 className="text-xs font-bold uppercase bg-slate-200 px-2 py-1 border-l-4 border-slate-800 mb-2">
            ២. ប្រវត្តិការងារ និងបទពិសោធន៍ (Work Experience)
          </h3>
          {staff.experiences.length === 0 ? (
            <p className="text-xs text-slate-500 italic pl-2">គ្មានទិន្នន័យ</p>
          ) : (
            <table className="w-full border-collapse border border-slate-400 text-2xs">
              <thead>
                <tr className="bg-slate-100">
                  <th className="border border-slate-400 p-1.5 text-left">មុខតំណែង</th>
                  <th className="border border-slate-400 p-1.5 text-left">អង្គភាព / សាលារៀន</th>
                  <th className="border border-slate-400 p-1.5 text-center w-28">កាលបរិច្ឆេទ</th>
                  <th className="border border-slate-400 p-1.5 text-left">ការពិពណ៌នា</th>
                </tr>
              </thead>
              <tbody>
                {staff.experiences.map((exp) => (
                  <tr key={exp.id}>
                    <td className="border border-slate-400 p-1.5 font-bold">{exp.position}</td>
                    <td className="border border-slate-400 p-1.5">{exp.institutionName}</td>
                    <td className="border border-slate-400 p-1.5 text-center font-mono">{exp.startDate || '-'} ដល់ {exp.endDate || 'បច្ចុប្បន្ន'}</td>
                    <td className="border border-slate-400 p-1.5">{exp.description || '-'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>

        {/* Section 3: Contracts */}
        <div className="mb-8">
          <h3 className="text-xs font-bold uppercase bg-slate-200 px-2 py-1 border-l-4 border-slate-800 mb-2">
            ៣. ស្ថានភាពកិច្ចសន្យាការងារបច្ចុប្បន្ន (Employment Contract)
          </h3>
          {staff.contracts.length === 0 ? (
            <p className="text-xs text-slate-500 italic pl-2">មិនទាន់មានកិច្ចសន្យាការងារ</p>
          ) : (
            <div className="border border-slate-300 p-2.5 rounded-sm text-xs space-y-1">
              <p>• ប្រភេទកិច្ចសន្យា៖ <strong>{staff.contracts[0].contractType}</strong></p>
              <p>• សុពលភាពកិច្ចសន្យា៖ <strong>{staff.contracts[0].startDate}</strong> ដល់ <strong>{staff.contracts[0].endDate || 'មិនកំណត់កាលបរិច្ឆេទ'}</strong></p>
              <p>• ប្រាក់បៀវត្សរ៍មូលដ្ឋាន៖ <strong>{staff.contracts[0].salary.toLocaleString()} {staff.contracts[0].currency}</strong></p>
            </div>
          )}
        </div>

        {/* Signature & Date Footer */}
        <div className="grid grid-cols-2 text-center text-xs mt-12 pt-6">
          <div>
            <p className="font-semibold">បានឃើញ និងបញ្ជាក់ត្រឹមត្រូវ</p>
            <p className="font-bold text-sm mt-0.5">នាយកសាលា</p>
            <div className="h-20" />
            <p className="font-bold">ឯកឧត្តម បណ្ឌិត នាយកសាលា</p>
          </div>

          <div>
            <p className="italic text-slate-600">រាជធានីភ្នំពេញ, ថ្ងៃទី....... ខែ....... ឆ្នាំ២០២...</p>
            <p className="font-bold text-sm mt-0.5">ហត្ថលេខាសាមីខ្លួន</p>
            <div className="h-20" />
            <p className="font-bold">{staff.nameKm}</p>
          </div>
        </div>
      </div>

      {/* Modal: Create Login Account */}
      {isAccountModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs print:hidden">
          <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl animate-scaleUp">
            <h3 className="text-lg font-bold text-slate-800 border-b border-slate-100 pb-3 flex items-center gap-2">
              <UserPlus className="h-5 w-5 text-indigo-600" />
              បង្កើតគណនីចូលប្រព័ន្ធជូន {staff.nameKm}
            </h3>

            <form
              onSubmit={(e) => {
                e.preventDefault();
                accountMutation.mutate(accountForm);
              }}
              className="mt-4 space-y-4"
            >
              <div>
                <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                  ឈ្មោះគណនី (Username) <span className="text-rose-500">*</span>
                </label>
                <input
                  type="text"
                  value={accountForm.username}
                  onChange={(e) => setAccountForm({ ...accountForm, username: e.target.value.toLowerCase() })}
                  required
                  placeholder="teacher.sok"
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                  ពាក្យសម្ងាត់ (Password) <span className="text-rose-500">*</span>
                </label>
                <input
                  type="text"
                  value={accountForm.password}
                  onChange={(e) => setAccountForm({ ...accountForm, password: e.target.value })}
                  required
                  placeholder="Teacher@123"
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                  តួនាទី (Role) <span className="text-rose-500">*</span>
                </label>
                <select
                  value={accountForm.roleCode}
                  onChange={(e) => setAccountForm({ ...accountForm, roleCode: e.target.value })}
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
                >
                  <option value="TEACHER">គ្រូបង្រៀន (TEACHER)</option>
                  <option value="HR_OFFICER">មន្ត្រីបុគ្គលិក (HR_OFFICER)</option>
                  <option value="ACADEMIC_ADMIN">រដ្ឋបាលសិក្សា (ACADEMIC_ADMIN)</option>
                  <option value="ACCOUNTANT">គណនេយ្យករ (ACCOUNTANT)</option>
                  <option value="LIBRARIAN">បណ្ណារក្ស (LIBRARIAN)</option>
                </select>
              </div>

              <div className="mt-6 flex justify-end gap-3 border-t border-slate-100 pt-4">
                <button
                  type="button"
                  onClick={() => setIsAccountModalOpen(false)}
                  className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
                >
                  បោះបង់
                </button>
                <button
                  type="submit"
                  disabled={accountMutation.isPending}
                  className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
                >
                  {accountMutation.isPending ? 'កំពុងបង្កើត...' : 'បង្កើតគណនី'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Modal: Add Contract */}
      {isContractModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs print:hidden">
          <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl animate-scaleUp">
            <h3 className="text-lg font-bold text-slate-800 border-b border-slate-100 pb-3 flex items-center gap-2">
              <FileText className="h-5 w-5 text-indigo-600" />
              បន្ថែមកិច្ចសន្យាការងារ
            </h3>

            <form
              onSubmit={(e) => {
                e.preventDefault();
                contractMutation.mutate(contractForm);
              }}
              className="mt-4 space-y-4"
            >
              <div>
                <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                  ប្រភេទកិច្ចសន្យា <span className="text-rose-500">*</span>
                </label>
                <select
                  value={contractForm.contractType}
                  onChange={(e) => setContractForm({ ...contractForm, contractType: e.target.value })}
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden"
                >
                  <option value="FULL_TIME">ពេញម៉ោង (Full Time)</option>
                  <option value="PART_TIME">ក្រៅម៉ោង (Part Time)</option>
                  <option value="PROBATION">សាកល្បងការងារ (Probation)</option>
                  <option value="INTERNSHIP">កម្មសិក្សា (Internship)</option>
                </select>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                    ថ្ងៃចាប់ផ្តើម <span className="text-rose-500">*</span>
                  </label>
                  <input
                    type="date"
                    value={contractForm.startDate}
                    onChange={(e) => setContractForm({ ...contractForm, startDate: e.target.value })}
                    required
                    className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                    ថ្ងៃបញ្ចប់ (ទុកទទេបើគ្មាន)
                  </label>
                  <input
                    type="date"
                    value={contractForm.endDate || ''}
                    onChange={(e) => setContractForm({ ...contractForm, endDate: e.target.value })}
                    className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden"
                  />
                </div>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                    ប្រាក់បៀវត្សរ៍ <span className="text-rose-500">*</span>
                  </label>
                  <input
                    type="number"
                    step="0.01"
                    min="1"
                    value={contractForm.salary}
                    onChange={(e) => setContractForm({ ...contractForm, salary: Number(e.target.value) })}
                    required
                    className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                    រូបិយប័ណ្ណ
                  </label>
                  <select
                    value={contractForm.currency}
                    onChange={(e) => setContractForm({ ...contractForm, currency: e.target.value })}
                    className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden"
                  >
                    <option value="USD">USD ($)</option>
                    <option value="KHR">KHR (៛)</option>
                  </select>
                </div>
              </div>

              <div className="mt-6 flex justify-end gap-3 border-t border-slate-100 pt-4">
                <button
                  type="button"
                  onClick={() => setIsContractModalOpen(false)}
                  className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
                >
                  បោះបង់
                </button>
                <button
                  type="submit"
                  disabled={contractMutation.isPending}
                  className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
                >
                  {contractMutation.isPending ? 'កំពុងរក្សាទុក...' : 'រក្សាទុក'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Modal: Add Education */}
      {isEducationModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs print:hidden">
          <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl animate-scaleUp">
            <h3 className="text-lg font-bold text-slate-800 border-b border-slate-100 pb-3 flex items-center gap-2">
              <GraduationCap className="h-5 w-5 text-indigo-600" />
              បន្ថែមកម្រិតវប្បធម៌ និងការអប់រំ
            </h3>

            <form
              onSubmit={(e) => {
                e.preventDefault();
                educationMutation.mutate(educationForm);
              }}
              className="mt-4 space-y-4"
            >
              <div>
                <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                  កម្រិតសញ្ញាបត្រ (Degree) <span className="text-rose-500">*</span>
                </label>
                <input
                  type="text"
                  value={educationForm.degree}
                  onChange={(e) => setEducationForm({ ...educationForm, degree: e.target.value })}
                  required
                  placeholder="ឧ. បរិញ្ញាបត្រអប់រំ"
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                  គ្រឹះស្ថានសិក្សា / សាកលវិទ្យាល័យ <span className="text-rose-500">*</span>
                </label>
                <input
                  type="text"
                  value={educationForm.institution}
                  onChange={(e) => setEducationForm({ ...educationForm, institution: e.target.value })}
                  required
                  placeholder="ឧ. សាកលវិទ្យាល័យភូមិន្ទភ្នំពេញ"
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden"
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                    ជំនាញឯកទេស
                  </label>
                  <input
                    type="text"
                    value={educationForm.major || ''}
                    onChange={(e) => setEducationForm({ ...educationForm, major: e.target.value })}
                    placeholder="គណិតវិទ្យា"
                    className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                    ឆ្នាំបញ្ចប់
                  </label>
                  <input
                    type="number"
                    value={educationForm.graduatedYear || ''}
                    onChange={(e) => setEducationForm({ ...educationForm, graduatedYear: Number(e.target.value) })}
                    placeholder="2020"
                    className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden"
                  />
                </div>
              </div>

              <div className="mt-6 flex justify-end gap-3 border-t border-slate-100 pt-4">
                <button
                  type="button"
                  onClick={() => setIsEducationModalOpen(false)}
                  className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
                >
                  បោះបង់
                </button>
                <button
                  type="submit"
                  disabled={educationMutation.isPending}
                  className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
                >
                  {educationMutation.isPending ? 'កំពុងរក្សាទុក...' : 'រក្សាទុក'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Modal: Add Experience */}
      {isExperienceModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs print:hidden">
          <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl animate-scaleUp">
            <h3 className="text-lg font-bold text-slate-800 border-b border-slate-100 pb-3 flex items-center gap-2">
              <Briefcase className="h-5 w-5 text-indigo-600" />
              បន្ថែមបទពិសោធន៍ការងារ
            </h3>

            <form
              onSubmit={(e) => {
                e.preventDefault();
                experienceMutation.mutate(experienceForm);
              }}
              className="mt-4 space-y-4"
            >
              <div>
                <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                  មុខតំណែង / តួនាទី <span className="text-rose-500">*</span>
                </label>
                <input
                  type="text"
                  value={experienceForm.position}
                  onChange={(e) => setExperienceForm({ ...experienceForm, position: e.target.value })}
                  required
                  placeholder="ឧ. គ្រូបង្រៀនថ្នាក់ទី ៤"
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                  ឈ្មោះអង្គភាព / សាលារៀន <span className="text-rose-500">*</span>
                </label>
                <input
                  type="text"
                  value={experienceForm.institutionName}
                  onChange={(e) => setExperienceForm({ ...experienceForm, institutionName: e.target.value })}
                  required
                  placeholder="ឧ. សាលាបឋមសិក្សា វត្តភ្នំ"
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden"
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                    ថ្ងៃចាប់ផ្តើម
                  </label>
                  <input
                    type="date"
                    value={experienceForm.startDate || ''}
                    onChange={(e) => setExperienceForm({ ...experienceForm, startDate: e.target.value })}
                    className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                    ថ្ងៃបញ្ចប់ (ទុកទទេបើបច្ចុប្បន្ន)
                  </label>
                  <input
                    type="date"
                    value={experienceForm.endDate || ''}
                    onChange={(e) => setExperienceForm({ ...experienceForm, endDate: e.target.value })}
                    className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden"
                  />
                </div>
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                  ការពិពណ៌នាពីការងារ
                </label>
                <textarea
                  rows={2}
                  value={experienceForm.description || ''}
                  onChange={(e) => setExperienceForm({ ...experienceForm, description: e.target.value })}
                  placeholder="ការទទួលខុសត្រូវ និងស្នាដៃ..."
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden"
                />
              </div>

              <div className="mt-6 flex justify-end gap-3 border-t border-slate-100 pt-4">
                <button
                  type="button"
                  onClick={() => setIsExperienceModalOpen(false)}
                  className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
                >
                  បោះបង់
                </button>
                <button
                  type="submit"
                  disabled={experienceMutation.isPending}
                  className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
                >
                  {experienceMutation.isPending ? 'កំពុងរក្សាទុក...' : 'រក្សាទុក'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Modal: Upload Document */}
      {isDocModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs print:hidden">
          <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl animate-scaleUp">
            <h3 className="text-lg font-bold text-slate-800 border-b border-slate-100 pb-3 flex items-center gap-2">
              <FileText className="h-5 w-5 text-indigo-600" />
              Upload ឯកសារភ្ជាប់
            </h3>

            <form
              onSubmit={(e) => {
                e.preventDefault();
                if (docFile) {
                  documentMutation.mutate({ name: docName, file: docFile });
                }
              }}
              className="mt-4 space-y-4"
            >
              <div>
                <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                  ឈ្មោះឯកសារ
                </label>
                <input
                  type="text"
                  value={docName}
                  onChange={(e) => setDocName(e.target.value)}
                  placeholder="ឧ. អត្តសញ្ញាណប័ណ្ណ, សញ្ញាបត្រ..."
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                  ជ្រើសរើសឯកសារ (PDF, Image) <span className="text-rose-500">*</span>
                </label>
                <input
                  type="file"
                  required
                  onChange={(e) => {
                    if (e.target.files && e.target.files[0]) {
                      setDocFile(e.target.files[0]);
                      if (!docName) setDocName(e.target.files[0].name);
                    }
                  }}
                  className="w-full text-xs text-slate-500 file:mr-4 file:py-2 file:px-4 file:rounded-lg file:border-0 file:text-xs file:font-semibold file:bg-indigo-50 file:text-indigo-700 hover:file:bg-indigo-100"
                />
              </div>

              <div className="mt-6 flex justify-end gap-3 border-t border-slate-100 pt-4">
                <button
                  type="button"
                  onClick={() => setIsDocModalOpen(false)}
                  className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
                >
                  បោះបង់
                </button>
                <button
                  type="submit"
                  disabled={documentMutation.isPending || !docFile}
                  className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
                >
                  {documentMutation.isPending ? 'កំពុង Upload...' : 'Upload ឯកសារ'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
