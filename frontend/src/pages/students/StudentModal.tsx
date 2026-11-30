import React, { useState, useEffect } from 'react';
import { useQuery } from '@tanstack/react-query';
import { branchesApi } from '../../api/branches';
import { classroomApi } from '../../api/classroom';
import { academicYearsApi } from '../../api/academicYears';
import {
  StudentDto,
  CreateStudentRequest,
  UpdateStudentRequest,
  CreateGuardianRequest,
} from '../../types';
import { X, Plus, Trash2, User, Users, GraduationCap, AlertCircle } from 'lucide-react';

interface StudentModalProps {
  isOpen: boolean;
  onClose: () => void;
  student?: StudentDto | null;
  onSubmit: (data: CreateStudentRequest | UpdateStudentRequest) => Promise<void>;
}

export const StudentModal: React.FC<StudentModalProps> = ({
  isOpen,
  onClose,
  student,
  onSubmit,
}) => {
  const isEdit = !!student;

  const [code, setCode] = useState('');
  const [nameKm, setNameKm] = useState('');
  const [nameEn, setNameEn] = useState('');
  const [gender, setGender] = useState<'MALE' | 'FEMALE'>('MALE');
  const [dob, setDob] = useState('');
  const [pob, setPob] = useState('');
  const [nationality, setNationality] = useState('ខ្មែរ');
  const [address, setAddress] = useState('');
  const [photo, setPhoto] = useState('');
  const [status, setStatus] = useState<'ACTIVE' | 'TRANSFERRED' | 'GRADUATED' | 'DROPPED'>('ACTIVE');
  const [branchId, setBranchId] = useState<number | undefined>(undefined);

  // Initial Enrollment (only for create mode)
  const [academicYearId, setAcademicYearId] = useState<number | undefined>(undefined);
  const [enrollmentClassId, setEnrollmentClassId] = useState<number | undefined>(undefined);

  // Guardians
  const [guardians, setGuardians] = useState<CreateGuardianRequest[]>([
    { name: '', relation: 'ឪពុក', phone: '', occupation: '', isPrimary: 1 },
  ]);

  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  // Fetch branches
  const { data: branchesPage } = useQuery({
    queryKey: ['branches'],
    queryFn: () => branchesApi.searchBranches({ size: 100 }),
    enabled: isOpen,
  });
  const branches = branchesPage?.content || [];

  // Fetch academic years
  const { data: yearsPage } = useQuery({
    queryKey: ['academicYears'],
    queryFn: () => academicYearsApi.searchAcademicYears({ size: 100 }),
    enabled: isOpen && !isEdit,
  });
  const academicYears = yearsPage?.content || [];

  // Fetch classes for initial enrollment
  const { data: classesPage } = useQuery({
    queryKey: ['classes', branchId, academicYearId],
    queryFn: () => classroomApi.getClasses({ branchId, academicYearId, size: 100 }),
    enabled: isOpen && !isEdit && !!academicYearId,
  });
  const classes = classesPage?.content || [];

  useEffect(() => {
    if (!isOpen) return;

    if (student) {
      setCode(student.code || '');
      setNameKm(student.nameKm || '');
      setNameEn(student.nameEn || '');
      setGender(student.gender || 'MALE');
      setDob(student.dob || '');
      setPob(student.pob || '');
      setNationality(student.nationality || 'ខ្មែរ');
      setAddress(student.address || '');
      setPhoto(student.photo || '');
      setStatus(student.status || 'ACTIVE');
      setBranchId(student.branchId);
    } else {
      setCode('');
      setNameKm('');
      setNameEn('');
      setGender('MALE');
      setDob('');
      setPob('');
      setNationality('ខ្មែរ');
      setAddress('');
      setPhoto('');
      setStatus('ACTIVE');
      const bList = branchesPage?.content || [];
      setBranchId(bList.length > 0 ? bList[0].id : undefined);
      setGuardians([{ name: '', relation: 'ឪពុក', phone: '', occupation: '', isPrimary: 1 }]);
      
      const yList = yearsPage?.content || [];
      const currentYear = yList.find(y => y.isCurrent === 1);
      if (currentYear) {
        setAcademicYearId(currentYear.id);
      }
    }
    setErrorMsg(null);
  }, [student, isOpen, branchesPage, yearsPage]);

  if (!isOpen) return null;

  const handleAddGuardian = () => {
    setGuardians([
      ...guardians,
      { name: '', relation: 'ម្ដាយ', phone: '', occupation: '', isPrimary: 0 },
    ]);
  };

  const handleRemoveGuardian = (index: number) => {
    const next = guardians.filter((_, idx) => idx !== index);
    if (next.length > 0 && !next.some(g => g.isPrimary === 1)) {
      next[0].isPrimary = 1;
    }
    setGuardians(next);
  };

  const handleGuardianChange = (index: number, field: keyof CreateGuardianRequest, value: any) => {
    const next = [...guardians];
    if (field === 'isPrimary' && value === 1) {
      next.forEach((g, idx) => {
        g.isPrimary = idx === index ? 1 : 0;
      });
    } else {
      next[index] = { ...next[index], [field]: value };
    }
    setGuardians(next);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!nameKm.trim()) {
      setErrorMsg('សូមបញ្ចូលឈ្មោះសិស្សជាភាសាខ្មែរ');
      return;
    }
    if (!dob) {
      setErrorMsg('សូមជ្រើសរើសថ្ងៃខែឆ្នាំកំណើត');
      return;
    }

    const validGuardians = guardians.filter(g => g.name.trim() !== '');

    setIsSubmitting(true);
    setErrorMsg(null);

    try {
      if (isEdit) {
        const payload: UpdateStudentRequest = {
          nameKm: nameKm.trim(),
          nameEn: nameEn.trim() || undefined,
          gender,
          dob,
          pob: pob.trim() || undefined,
          nationality: nationality.trim() || 'ខ្មែរ',
          address: address.trim() || undefined,
          photo: photo.trim() || undefined,
          status,
          branchId,
          guardians: validGuardians,
        };
        await onSubmit(payload);
      } else {
        const payload: CreateStudentRequest = {
          code: code.trim() || undefined,
          nameKm: nameKm.trim(),
          nameEn: nameEn.trim() || undefined,
          gender,
          dob,
          pob: pob.trim() || undefined,
          nationality: nationality.trim() || 'ខ្មែរ',
          address: address.trim() || undefined,
          photo: photo.trim() || undefined,
          status,
          branchId,
          guardians: validGuardians,
          academicYearId,
          enrollmentClassId,
        };
        await onSubmit(payload);
      }
      onClose();
    } catch (err: any) {
      const msg = err.response?.data?.messageKh || err.message || 'មានបញ្ហាក្នុងការរក្សាទុកទិន្នន័យ';
      setErrorMsg(msg);
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 overflow-y-auto bg-black bg-opacity-50 flex items-center justify-center p-4">
      <div className="bg-white rounded-xl shadow-2xl max-w-3xl w-full max-h-[90vh] flex flex-col">
        {/* Header */}
        <div className="flex items-center justify-between px-6 py-4 border-b border-gray-200 bg-gray-50 rounded-t-xl">
          <div className="flex items-center space-x-2">
            <User className="w-6 h-6 text-indigo-600" />
            <h2 className="text-xl font-bold text-gray-800">
              {isEdit ? 'កែប្រែព័ត៌មានសិស្ស' : 'ចុះឈ្មោះសិស្សថ្មី'}
            </h2>
          </div>
          <button
            onClick={onClose}
            className="text-gray-400 hover:text-gray-600 p-1.5 rounded-lg hover:bg-gray-200 transition-colors"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Form Body */}
        <form onSubmit={handleSubmit} className="flex-1 overflow-y-auto p-6 space-y-6">
          {errorMsg && (
            <div className="p-3 bg-red-50 border border-red-200 rounded-lg flex items-center space-x-2 text-red-700 text-sm">
              <AlertCircle className="w-5 h-5 flex-shrink-0" />
              <span>{errorMsg}</span>
            </div>
          )}

          {/* Section 1: Basic Information */}
          <div>
            <h3 className="text-sm font-semibold text-gray-500 uppercase tracking-wider mb-3 flex items-center space-x-2">
              <User className="w-4 h-4 text-indigo-500" />
              <span>ព័ត៌មានផ្ទាល់ខ្លួន</span>
            </h3>

            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              {!isEdit && (
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">
                    អត្តលេខ (ទុកទទេបើឱ្យប្រព័ន្ធបង្កើត)
                  </label>
                  <input
                    type="text"
                    value={code}
                    onChange={(e) => setCode(e.target.value)}
                    placeholder="ឧ. STU-2026-0001"
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                  />
                </div>
              )}

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  ឈ្មោះជាភាសាខ្មែរ <span className="text-red-500">*</span>
                </label>
                <input
                  type="text"
                  required
                  value={nameKm}
                  onChange={(e) => setNameKm(e.target.value)}
                  placeholder="ឧ. សុខ ចាន់ដារ៉ា"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  ឈ្មោះជាអក្សរឡាតាំង
                </label>
                <input
                  type="text"
                  value={nameEn}
                  onChange={(e) => setNameEn(e.target.value)}
                  placeholder="ឧ. Sok Chandara"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  ភេទ <span className="text-red-500">*</span>
                </label>
                <select
                  value={gender}
                  onChange={(e) => setGender(e.target.value as 'MALE' | 'FEMALE')}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                >
                  <option value="MALE">ប្រុស (Male)</option>
                  <option value="FEMALE">ស្រី (Female)</option>
                </select>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  ថ្ងៃខែឆ្នាំកំណើត <span className="text-red-500">*</span>
                </label>
                <input
                  type="date"
                  required
                  value={dob}
                  onChange={(e) => setDob(e.target.value)}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  សញ្ជាតិ
                </label>
                <input
                  type="text"
                  value={nationality}
                  onChange={(e) => setNationality(e.target.value)}
                  placeholder="ខ្មែរ"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  សាខាសាលា
                </label>
                <select
                  value={branchId || ''}
                  onChange={(e) => setBranchId(e.target.value ? Number(e.target.value) : undefined)}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                >
                  {branches.map((b) => (
                    <option key={b.id} value={b.id}>
                      {b.nameKm}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  ស្ថានភាព
                </label>
                <select
                  value={status}
                  onChange={(e) => setStatus(e.target.value as any)}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                >
                  <option value="ACTIVE">កំពុងសិក្សា (ACTIVE)</option>
                  <option value="TRANSFERRED">បានផ្ទេរចេញ (TRANSFERRED)</option>
                  <option value="GRADUATED">បានបញ្ចប់ការសិក្សា (GRADUATED)</option>
                  <option value="DROPPED">បោះបង់ការសិក្សា (DROPPED)</option>
                </select>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  តំណភ្ជាប់រូបថត (Photo URL)
                </label>
                <input
                  type="text"
                  value={photo}
                  onChange={(e) => setPhoto(e.target.value)}
                  placeholder="https://..."
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                />
              </div>

              <div className="md:col-span-3 grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">
                    ទីកន្លែងកំណើត
                  </label>
                  <input
                    type="text"
                    value={pob}
                    onChange={(e) => setPob(e.target.value)}
                    placeholder="ខេត្ត ឬ ក្រុងកំណើត"
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">
                    អាសយដ្ឋានបច្ចុប្បន្ន
                  </label>
                  <input
                    type="text"
                    value={address}
                    onChange={(e) => setAddress(e.target.value)}
                    placeholder="ផ្ទះលេខ ផ្លូវ ភូមិ ឃុំ/សង្កាត់ ស្រុក/ខណ្ឌ ខេត្ត/រាជធានី"
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                  />
                </div>
              </div>
            </div>
          </div>

          {/* Section 2: Immediate Enrollment (Create mode only) */}
          {!isEdit && (
            <div className="bg-indigo-50 p-4 rounded-xl border border-indigo-100">
              <h3 className="text-sm font-semibold text-indigo-900 mb-3 flex items-center space-x-2">
                <GraduationCap className="w-4 h-4 text-indigo-600" />
                <span>ចុះឈ្មោះចូលថ្នាក់ភ្លាមៗ (ស្រេចចិត្ត)</span>
              </h3>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-indigo-800 mb-1">
                    ឆ្នាំសិក្សា
                  </label>
                  <select
                    value={academicYearId || ''}
                    onChange={(e) => setAcademicYearId(e.target.value ? Number(e.target.value) : undefined)}
                    className="w-full px-3 py-2 border border-indigo-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 bg-white"
                  >
                    <option value="">-- ជ្រើសរើសឆ្នាំសិក្សា --</option>
                    {academicYears.map((y) => (
                      <option key={y.id} value={y.id}>
                        {y.name} {y.isCurrent ? '(ឆ្នាំបច្ចុប្បន្ន)' : ''}
                      </option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-indigo-800 mb-1">
                    ថ្នាក់រៀន
                  </label>
                  <select
                    value={enrollmentClassId || ''}
                    onChange={(e) => setEnrollmentClassId(e.target.value ? Number(e.target.value) : undefined)}
                    disabled={!academicYearId}
                    className="w-full px-3 py-2 border border-indigo-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 bg-white disabled:bg-gray-100"
                  >
                    <option value="">-- ជ្រើសរើសថ្នាក់រៀន --</option>
                    {classes.map((c) => (
                      <option key={c.id} value={c.id}>
                        {c.name} (ចំណុះ {c.capacity} នាក់)
                      </option>
                    ))}
                  </select>
                </div>
              </div>
            </div>
          )}

          {/* Section 3: Guardians */}
          <div>
            <div className="flex items-center justify-between mb-3">
              <h3 className="text-sm font-semibold text-gray-500 uppercase tracking-wider flex items-center space-x-2">
                <Users className="w-4 h-4 text-indigo-500" />
                <span>ព័ត៌មានអាណាព្យាបាល</span>
              </h3>
              <button
                type="button"
                onClick={handleAddGuardian}
                className="inline-flex items-center space-x-1 text-sm text-indigo-600 hover:text-indigo-800 font-medium"
              >
                <Plus className="w-4 h-4" />
                <span>បន្ថែមអាណាព្យាបាល</span>
              </button>
            </div>

            <div className="space-y-3">
              {guardians.map((g, idx) => (
                <div
                  key={idx}
                  className="p-3 border border-gray-200 rounded-lg bg-gray-50 flex flex-col md:flex-row items-center gap-3"
                >
                  <div className="flex items-center space-x-2 flex-shrink-0">
                    <input
                      type="radio"
                      name="primaryGuardian"
                      checked={g.isPrimary === 1}
                      onChange={() => handleGuardianChange(idx, 'isPrimary', 1)}
                      className="text-indigo-600 focus:ring-indigo-500"
                      title="ជាអាណាព្យាបាលចម្បង"
                    />
                    <span className="text-xs font-medium text-gray-600">ចម្បង</span>
                  </div>

                  <input
                    type="text"
                    placeholder="ឈ្មោះអាណាព្យាបាល"
                    value={g.name}
                    onChange={(e) => handleGuardianChange(idx, 'name', e.target.value)}
                    className="flex-1 px-3 py-1.5 border border-gray-300 rounded-md text-sm"
                  />

                  <select
                    value={g.relation}
                    onChange={(e) => handleGuardianChange(idx, 'relation', e.target.value)}
                    className="w-32 px-2 py-1.5 border border-gray-300 rounded-md text-sm"
                  >
                    <option value="ឪពុក">ឪពុក</option>
                    <option value="ម្ដាយ">ម្ដាយ</option>
                    <option value="អាណាព្យាបាល">អាណាព្យាបាល</option>
                    <option value="បង">បង</option>
                    <option value="ពូ/មីង">ពូ/មីង</option>
                    <option value="យាយ/តា">យាយ/តា</option>
                  </select>

                  <input
                    type="text"
                    placeholder="លេខទូរស័ព្ទ"
                    value={g.phone || ''}
                    onChange={(e) => handleGuardianChange(idx, 'phone', e.target.value)}
                    className="w-36 px-3 py-1.5 border border-gray-300 rounded-md text-sm"
                  />

                  <input
                    type="text"
                    placeholder="មុខរបរ"
                    value={g.occupation || ''}
                    onChange={(e) => handleGuardianChange(idx, 'occupation', e.target.value)}
                    className="w-36 px-3 py-1.5 border border-gray-300 rounded-md text-sm"
                  />

                  {guardians.length > 1 && (
                    <button
                      type="button"
                      onClick={() => handleRemoveGuardian(idx)}
                      className="text-red-500 hover:text-red-700 p-1 rounded hover:bg-red-50"
                      title="លុបអាណាព្យាបាលនេះ"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  )}
                </div>
              ))}
            </div>
          </div>

          {/* Footer Actions */}
          <div className="flex justify-end space-x-3 pt-4 border-t border-gray-200">
            <button
              type="button"
              onClick={onClose}
              className="px-5 py-2 text-sm font-medium text-gray-700 bg-white border border-gray-300 rounded-lg hover:bg-gray-50"
            >
              បោះបង់
            </button>
            <button
              type="submit"
              disabled={isSubmitting}
              className="px-5 py-2 text-sm font-medium text-white bg-indigo-600 rounded-lg hover:bg-indigo-700 disabled:opacity-50"
            >
              {isSubmitting ? 'កំពុងរក្សាទុក...' : isEdit ? 'រក្សាទុកការកែប្រែ' : 'ចុះឈ្មោះសិស្ស'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
