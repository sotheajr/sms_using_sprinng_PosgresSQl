import React, { useState, useEffect } from 'react';
import { useQuery } from '@tanstack/react-query';
import { academicYearsApi } from '../../api/academicYears';
import { classroomApi } from '../../api/classroom';
import { studentsApi } from '../../api/students';
import { StudentDto } from '../../types';
import { X, GraduationCap, AlertCircle, CheckCircle2 } from 'lucide-react';

interface EnrollmentModalProps {
  isOpen: boolean;
  onClose: () => void;
  student: StudentDto | null;
  onSuccess: () => void;
}

export const EnrollmentModal: React.FC<EnrollmentModalProps> = ({
  isOpen,
  onClose,
  student,
  onSuccess,
}) => {
  const [academicYearId, setAcademicYearId] = useState<number | undefined>(undefined);
  const [classId, setClassId] = useState<number | undefined>(undefined);
  const [enrolledDate, setEnrolledDate] = useState<string>(new Date().toISOString().split('T')[0]);
  const [notes, setNotes] = useState('');
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  // Fetch academic years
  const { data: yearsPage } = useQuery({
    queryKey: ['academicYears'],
    queryFn: () => academicYearsApi.searchAcademicYears({ size: 100 }),
    enabled: isOpen,
  });
  const academicYears = yearsPage?.content || [];

  // Fetch classes for selected academic year
  const { data: classesPage } = useQuery({
    queryKey: ['classes', student?.branchId, academicYearId],
    queryFn: () => classroomApi.getClasses({ branchId: student?.branchId, academicYearId, size: 100 }),
    enabled: isOpen && !!academicYearId,
  });
  const classes = classesPage?.content || [];

  useEffect(() => {
    if (isOpen) {
      const yList = yearsPage?.content || [];
      const currentYear = yList.find(y => y.isCurrent === 1);
      if (currentYear) {
        setAcademicYearId(currentYear.id);
      } else if (yList.length > 0) {
        setAcademicYearId(yList[0].id);
      }
      setClassId(undefined);
      setEnrolledDate(new Date().toISOString().split('T')[0]);
      setNotes('');
      setErrorMsg(null);
    }
  }, [isOpen, yearsPage]);

  if (!isOpen || !student) return null;

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!academicYearId) {
      setErrorMsg('សូមជ្រើសរើសឆ្នាំសិក្សា');
      return;
    }
    if (!classId) {
      setErrorMsg('សូមជ្រើសរើសថ្នាក់រៀន');
      return;
    }

    setIsSubmitting(true);
    setErrorMsg(null);

    try {
      await studentsApi.enrollStudent({
        studentId: student.id,
        classId,
        academicYearId,
        enrolledDate,
        notes: notes.trim() || undefined,
      });
      onSuccess();
      onClose();
    } catch (err: any) {
      const msg = err.response?.data?.messageKh || err.message || 'មានបញ្ហាក្នុងការចុះឈ្មោះចូលរៀន';
      setErrorMsg(msg);
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 overflow-y-auto bg-black bg-opacity-50 flex items-center justify-center p-4">
      <div className="bg-white rounded-xl shadow-2xl max-w-lg w-full">
        {/* Header */}
        <div className="flex items-center justify-between px-6 py-4 border-b border-gray-200 bg-gray-50 rounded-t-xl">
          <div className="flex items-center space-x-2">
            <GraduationCap className="w-6 h-6 text-indigo-600" />
            <h2 className="text-lg font-bold text-gray-800">ចុះឈ្មោះសិស្សចូលរៀនក្នុងថ្នាក់</h2>
          </div>
          <button
            onClick={onClose}
            className="text-gray-400 hover:text-gray-600 p-1.5 rounded-lg hover:bg-gray-200 transition-colors"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Form Body */}
        <form onSubmit={handleSubmit} className="p-6 space-y-4">
          {errorMsg && (
            <div className="p-3 bg-red-50 border border-red-200 rounded-lg flex items-start space-x-2 text-red-700 text-sm">
              <AlertCircle className="w-5 h-5 flex-shrink-0 mt-0.5" />
              <span>{errorMsg}</span>
            </div>
          )}

          {/* Student Info preview */}
          <div className="p-3 bg-indigo-50 border border-indigo-100 rounded-lg text-sm text-indigo-900 flex justify-between items-center">
            <div>
              <span className="font-semibold text-gray-700">សិស្ស៖</span>{' '}
              <span className="font-bold">{student.nameKm}</span> ({student.code})
            </div>
            {student.currentClassName && (
              <span className="text-xs bg-indigo-200 text-indigo-800 px-2 py-0.5 rounded-full font-medium">
                ថ្នាក់បច្ចុប្បន្ន៖ {student.currentClassName}
              </span>
            )}
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              ឆ្នាំសិក្សា <span className="text-red-500">*</span>
            </label>
            <select
              required
              value={academicYearId || ''}
              onChange={(e) => {
                setAcademicYearId(e.target.value ? Number(e.target.value) : undefined);
                setClassId(undefined);
              }}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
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
            <label className="block text-sm font-medium text-gray-700 mb-1">
              ថ្នាក់រៀន <span className="text-red-500">*</span>
            </label>
            <select
              required
              value={classId || ''}
              onChange={(e) => setClassId(e.target.value ? Number(e.target.value) : undefined)}
              disabled={!academicYearId}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 disabled:bg-gray-100"
            >
              <option value="">-- ជ្រើសរើសថ្នាក់រៀន --</option>
              {classes.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name} (កម្រិត/ថ្នាក់ទី: {c.gradeName || ''} | ចំណុះ: {c.capacity} នាក់)
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              កាលបរិច្ឆេទចុះឈ្មោះ <span className="text-red-500">*</span>
            </label>
            <input
              type="date"
              required
              value={enrolledDate}
              onChange={(e) => setEnrolledDate(e.target.value)}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              កំណត់សម្គាល់ (Notes)
            </label>
            <textarea
              rows={2}
              value={notes}
              onChange={(e) => setNotes(e.target.value)}
              placeholder="ព័ត៌មានបន្ថែម..."
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 text-sm"
            />
          </div>

          {/* Footer Actions */}
          <div className="flex justify-end space-x-3 pt-4 border-t border-gray-200">
            <button
              type="button"
              onClick={onClose}
              className="px-4 py-2 text-sm font-medium text-gray-700 bg-white border border-gray-300 rounded-lg hover:bg-gray-50"
            >
              បោះបង់
            </button>
            <button
              type="submit"
              disabled={isSubmitting}
              className="px-5 py-2 text-sm font-medium text-white bg-indigo-600 rounded-lg hover:bg-indigo-700 disabled:opacity-50"
            >
              {isSubmitting ? 'កំពុងដំណើរការ...' : 'យល់ព្រមចុះឈ្មោះ'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
