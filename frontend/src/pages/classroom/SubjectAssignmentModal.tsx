import React, { useState, useEffect } from 'react';
import {
  SchoolClassDto,
  ClassSubjectTeacherDto,
  SubjectDto,
  StaffDto,
  AssignSubjectTeacherRequest,
} from '../../types';
import { classroomApi } from '../../api/classroom';
import { X, Layers, Plus, Trash2, AlertCircle, CheckCircle2, UserCheck } from 'lucide-react';

interface SubjectAssignmentModalProps {
  isOpen: boolean;
  onClose: () => void;
  schoolClass: SchoolClassDto | null;
  allSubjects: SubjectDto[];
  teachers: StaffDto[];
  onSaved: () => void;
}

interface LocalAssignment {
  subjectId: number;
  subjectCode: string;
  subjectNameKm: string;
  coefficient: number;
  maxScore: number;
  teacherId?: number;
  hoursPerWeek: number;
}

export const SubjectAssignmentModal: React.FC<SubjectAssignmentModalProps> = ({
  isOpen,
  onClose,
  schoolClass,
  allSubjects,
  teachers,
  onSaved,
}) => {
  const [assignments, setAssignments] = useState<LocalAssignment[]>([]);
  const [selectedNewSubjectId, setSelectedNewSubjectId] = useState<number | ''>('');
  const [isLoading, setIsLoading] = useState(false);
  const [isSaving, setIsSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  useEffect(() => {
    if (schoolClass && isOpen) {
      loadClassAssignments(schoolClass.id);
    }
  }, [schoolClass, isOpen]);

  const loadClassAssignments = async (classId: number) => {
    setIsLoading(true);
    setError(null);
    try {
      const detail = await classroomApi.getClassById(classId);
      const list: LocalAssignment[] = detail.subjects.map((s: ClassSubjectTeacherDto) => ({
        subjectId: s.subjectId,
        subjectCode: s.subjectCode,
        subjectNameKm: s.subjectNameKm,
        coefficient: s.coefficient,
        maxScore: s.maxScore,
        teacherId: s.teacherId,
        hoursPerWeek: s.hoursPerWeek || 2.0,
      }));
      setAssignments(list);
    } catch (err: any) {
      setError('មិនអាចទាញយកបញ្ជីមុខវិជ្ជាសម្រាប់ថ្នាក់នេះបានឡើយ');
    } finally {
      setIsLoading(false);
    }
  };

  if (!isOpen || !schoolClass) return null;

  const handleAddSubject = () => {
    if (!selectedNewSubjectId) return;
    const subj = allSubjects.find((s) => s.id === Number(selectedNewSubjectId));
    if (!subj) return;

    if (assignments.some((a) => a.subjectId === subj.id)) {
      setError(`មុខវិជ្ជា ${subj.nameKm} ត្រូវបានចាត់ចែងក្នុងថ្នាក់នេះរួចហើយ!`);
      return;
    }

    setAssignments([
      ...assignments,
      {
        subjectId: subj.id,
        subjectCode: subj.code,
        subjectNameKm: subj.nameKm,
        coefficient: subj.coefficient,
        maxScore: subj.maxScore,
        teacherId: undefined,
        hoursPerWeek: 2.0,
      },
    ]);
    setSelectedNewSubjectId('');
    setError(null);
  };

  const handleRemoveAssignment = (subjectId: number) => {
    setAssignments(assignments.filter((a) => a.subjectId !== subjectId));
  };

  const handleTeacherChange = (subjectId: number, teacherIdStr: string) => {
    const tId = teacherIdStr ? Number(teacherIdStr) : undefined;
    setAssignments(
      assignments.map((a) => (a.subjectId === subjectId ? { ...a, teacherId: tId } : a))
    );
  };

  const handleHoursChange = (subjectId: number, hours: number) => {
    setAssignments(
      assignments.map((a) => (a.subjectId === subjectId ? { ...a, hoursPerWeek: hours } : a))
    );
  };

  const handleSave = async () => {
    setIsSaving(true);
    setError(null);
    setSuccess(null);
    try {
      const payload: AssignSubjectTeacherRequest = {
        assignments: assignments.map((a) => ({
          subjectId: a.subjectId,
          teacherId: a.teacherId,
          hoursPerWeek: Number(a.hoursPerWeek),
        })),
      };
      await classroomApi.assignSubjectTeachers(schoolClass.id, payload);
      setSuccess('បានរក្សាទុកការចាត់ចែងមុខវិជ្ជា និងគ្រូបង្រៀនដោយជោគជ័យ!');
      setTimeout(() => {
        onSaved();
        onClose();
      }, 1000);
    } catch (err: any) {
      const msg = err.response?.data?.messageKh || err.message || 'មានបញ្ហាក្នុងការរក្សាទុក';
      setError(msg);
    } finally {
      setIsSaving(false);
    }
  };

  const unassignedSubjects = allSubjects.filter(
    (s) => !assignments.some((a) => a.subjectId === s.id)
  );

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center overflow-y-auto bg-black bg-opacity-50 p-4">
      <div className="relative flex max-h-[90vh] w-full max-w-4xl flex-col rounded-2xl bg-white shadow-2xl">
        {/* Header */}
        <div className="flex items-center justify-between border-b border-gray-100 px-6 py-4">
          <div className="flex items-center space-x-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-indigo-50 text-indigo-600">
              <Layers className="h-5 w-5" />
            </div>
            <div>
              <h2 className="text-lg font-bold text-gray-800">
                ចាត់ចែងមុខវិជ្ជា & គ្រូបង្រៀន (Assignment Matrix)
              </h2>
              <p className="text-xs text-gray-500">
                ថ្នាក់៖ <span className="font-semibold text-indigo-600">{schoolClass.name}</span> |
                កម្រិត៖ {schoolClass.gradeName} | ឆ្នាំសិក្សា៖ {schoolClass.academicYearName}
              </p>
            </div>
          </div>
          <button
            onClick={onClose}
            className="rounded-lg p-1.5 text-gray-400 hover:bg-gray-100 hover:text-gray-600"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        {/* Content */}
        <div className="flex-1 overflow-y-auto p-6 space-y-4">
          {error && (
            <div className="flex items-center space-x-2 rounded-xl border border-red-200 bg-red-50 p-3 text-sm text-red-600">
              <AlertCircle className="h-4 w-4 shrink-0" />
              <span>{error}</span>
            </div>
          )}

          {success && (
            <div className="flex items-center space-x-2 rounded-xl border border-emerald-200 bg-emerald-50 p-3 text-sm text-emerald-700">
              <CheckCircle2 className="h-4 w-4 shrink-0" />
              <span>{success}</span>
            </div>
          )}

          {/* Add Subject Row */}
          <div className="flex flex-wrap items-center gap-2 rounded-xl bg-gray-50 p-3 border border-gray-100">
            <span className="text-xs font-semibold text-gray-700">បន្ថែមមុខវិជ្ជាក្នុងថ្នាក់៖</span>
            <select
              value={selectedNewSubjectId}
              onChange={(e) => setSelectedNewSubjectId(e.target.value ? Number(e.target.value) : '')}
              className="flex-1 rounded-lg border border-gray-200 px-3 py-1.5 text-xs focus:border-indigo-500 focus:outline-none"
            >
              <option value="">-- ជ្រើសរើសមុខវិជ្ជាដើម្បីបន្ថែម --</option>
              {unassignedSubjects.map((s) => (
                <option key={s.id} value={s.id}>
                  {s.nameKm} ({s.code}) - មេគុណ {s.coefficient}
                </option>
              ))}
            </select>
            <button
              type="button"
              onClick={handleAddSubject}
              disabled={!selectedNewSubjectId}
              className="flex items-center space-x-1 rounded-lg bg-indigo-600 px-3 py-1.5 text-xs font-medium text-white hover:bg-indigo-700 disabled:opacity-40"
            >
              <Plus className="h-3.5 w-3.5" />
              <span>បន្ថែម</span>
            </button>
          </div>

          {/* Table */}
          {isLoading ? (
            <div className="py-12 text-center text-gray-400">
              <div className="flex items-center justify-center space-x-2">
                <div className="h-5 w-5 animate-spin rounded-full border-2 border-indigo-600 border-t-transparent" />
                <span>កំពុងទាញយកព័ត៌មាន...</span>
              </div>
            </div>
          ) : assignments.length === 0 ? (
            <div className="py-12 text-center text-gray-400">
              <Layers className="mx-auto mb-2 h-8 w-8 text-gray-300" />
              <span>មិនទាន់មានមុខវិជ្ជាណាមួយត្រូវបានចាត់ចែងក្នុងថ្នាក់នេះឡើយ</span>
            </div>
          ) : (
            <div className="overflow-x-auto rounded-xl border border-gray-100">
              <table className="w-full text-left text-sm text-gray-600">
                <thead className="border-b border-gray-100 bg-gray-50 text-xs font-semibold text-gray-500 uppercase">
                  <tr>
                    <th className="px-4 py-3">មុខវិជ្ជា</th>
                    <th className="px-4 py-3">មេគុណ</th>
                    <th className="px-4 py-3">គ្រូបង្រៀន (Teacher)</th>
                    <th className="px-4 py-3">ម៉ោង/សប្តាហ៍</th>
                    <th className="px-4 py-3 text-right">ដកចេញ</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100">
                  {assignments.map((item) => (
                    <tr key={item.subjectId} className="hover:bg-gray-50/50">
                      <td className="px-4 py-3">
                        <div className="font-semibold text-gray-900">{item.subjectNameKm}</div>
                        <div className="text-xs text-indigo-600">{item.subjectCode}</div>
                      </td>
                      <td className="px-4 py-3">
                        <span className="rounded bg-amber-50 px-2 py-0.5 text-xs font-medium text-amber-700">
                          {item.coefficient}
                        </span>
                      </td>
                      <td className="px-4 py-3">
                        <select
                          value={item.teacherId || ''}
                          onChange={(e) => handleTeacherChange(item.subjectId, e.target.value)}
                          className="w-full max-w-xs rounded-lg border border-gray-200 px-2.5 py-1 text-xs focus:border-indigo-500 focus:outline-none"
                        >
                          <option value="">-- មិនទាន់ចាត់តាំងគ្រូ --</option>
                          {teachers.map((t) => (
                            <option key={t.id} value={t.id}>
                              {t.nameKm} ({t.code})
                            </option>
                          ))}
                        </select>
                      </td>
                      <td className="px-4 py-3">
                        <input
                          type="number"
                          step="0.5"
                          min="0.5"
                          value={item.hoursPerWeek}
                          onChange={(e) =>
                            handleHoursChange(item.subjectId, parseFloat(e.target.value) || 0)
                          }
                          className="w-20 rounded-lg border border-gray-200 px-2 py-1 text-xs text-center focus:border-indigo-500 focus:outline-none"
                        />
                      </td>
                      <td className="px-4 py-3 text-right">
                        <button
                          type="button"
                          onClick={() => handleRemoveAssignment(item.subjectId)}
                          className="rounded-lg p-1.5 text-gray-400 hover:bg-red-50 hover:text-red-600"
                        >
                          <Trash2 className="h-4 w-4" />
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>

        {/* Footer */}
        <div className="flex items-center justify-between border-t border-gray-100 px-6 py-4 bg-gray-50/50">
          <div className="text-xs text-gray-500">
            សរុប {assignments.length} មុខវិជ្ជា | ម៉ោងសរុប៖{' '}
            <strong className="text-gray-800">
              {assignments.reduce((sum, a) => sum + (Number(a.hoursPerWeek) || 0), 0)} ម៉ោង/សប្តាហ៍
            </strong>
          </div>
          <div className="flex items-center space-x-3">
            <button
              type="button"
              onClick={onClose}
              disabled={isSaving}
              className="rounded-xl border border-gray-200 px-4 py-2 text-sm font-medium text-gray-600 hover:bg-gray-50"
            >
              បិទ
            </button>
            <button
              type="button"
              onClick={handleSave}
              disabled={isSaving}
              className="flex items-center space-x-2 rounded-xl bg-indigo-600 px-5 py-2 text-sm font-medium text-white shadow-sm hover:bg-indigo-700 disabled:opacity-50"
            >
              {isSaving && (
                <div className="h-4 w-4 animate-spin rounded-full border-2 border-white border-t-transparent" />
              )}
              <span>រក្សាទុកការចាត់ចែង</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};
