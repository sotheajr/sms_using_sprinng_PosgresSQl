import React, { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { classroomApi } from '../../api/classroom';
import { studentsApi } from '../../api/students';
import { StudentDto } from '../../types';
import { X, ArrowRightLeft, AlertCircle } from 'lucide-react';

interface TransferModalProps {
  isOpen: boolean;
  onClose: () => void;
  student: StudentDto | null;
  onSuccess: () => void;
}

export const TransferModal: React.FC<TransferModalProps> = ({
  isOpen,
  onClose,
  student,
  onSuccess,
}) => {
  const [targetClassId, setTargetClassId] = useState<number | undefined>(undefined);
  const [reason, setReason] = useState('');
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  // Fetch classes for transfer
  const { data: classesPage } = useQuery({
    queryKey: ['classes', student?.branchId],
    queryFn: () => classroomApi.getClasses({ branchId: student?.branchId, size: 100 }),
    enabled: isOpen && !!student,
  });
  const classes = classesPage?.content || [];

  if (!isOpen || !student) return null;

  // Filter out the student's current class
  const availableClasses = classes.filter(c => c.id !== student.currentClassId);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!targetClassId) {
      setErrorMsg('សូមជ្រើសរើសថ្នាក់រៀនគោលដៅ');
      return;
    }

    setIsSubmitting(true);
    setErrorMsg(null);

    try {
      await studentsApi.transferStudent({
        studentId: student.id,
        targetClassId,
        reason: reason.trim() || undefined,
      });
      onSuccess();
      onClose();
    } catch (err: any) {
      const msg = err.response?.data?.messageKh || err.message || 'មានបញ្ហាក្នុងការផ្ទេរសិស្សទៅថ្នាក់ថ្មី';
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
            <ArrowRightLeft className="w-6 h-6 text-amber-600" />
            <h2 className="text-lg font-bold text-gray-800">ផ្ទេរសិស្សទៅថ្នាក់ថ្មី (Transfer Student)</h2>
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

          {/* Student Info */}
          <div className="p-4 bg-amber-50 border border-amber-200 rounded-lg text-sm text-amber-900 space-y-1">
            <div className="flex justify-between">
              <span className="font-semibold">សិស្ស៖</span>
              <span className="font-bold">{student.nameKm} ({student.code})</span>
            </div>
            <div className="flex justify-between">
              <span className="font-semibold">ថ្នាក់បច្ចុប្បន្ន៖</span>
              <span className="font-bold text-indigo-700">{student.currentClassName || 'មិនទាន់មាន'}</span>
            </div>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              ថ្នាក់រៀនគោលដៅ <span className="text-red-500">*</span>
            </label>
            <select
              required
              value={targetClassId || ''}
              onChange={(e) => setTargetClassId(e.target.value ? Number(e.target.value) : undefined)}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-amber-500 focus:border-amber-500"
            >
              <option value="">-- ជ្រើសរើសថ្នាក់រៀនគោលដៅ --</option>
              {availableClasses.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name} (កម្រិត/ថ្នាក់ទី: {c.gradeName || ''} | ចំណុះ: {c.capacity} នាក់)
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              មូលហេតុនៃការផ្ទេរ (Reason)
            </label>
            <textarea
              rows={3}
              value={reason}
              onChange={(e) => setReason(e.target.value)}
              placeholder="ឧ. សុំប្តូរវេនសិក្សាពីព្រឹកទៅរសៀល, ប្តូរតាមការស្នើសុំរបស់អាណាព្យាបាល..."
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-amber-500 focus:border-amber-500 text-sm"
            />
          </div>

          <div className="p-3 bg-blue-50 border border-blue-100 rounded-lg text-xs text-blue-800">
            ℹ️ ការផ្ទេរថ្នាក់នឹងប្តូរកំណត់ត្រាចាស់ទៅជា <b>TRANSFERRED</b> និងបង្កើតកំណត់ត្រាថ្មីជា <b>ACTIVE</b> ដើម្បីរក្សាទុកប្រវត្តិនៃការផ្លាស់ប្តូរ។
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
              className="px-5 py-2 text-sm font-medium text-white bg-amber-600 rounded-lg hover:bg-amber-700 disabled:opacity-50"
            >
              {isSubmitting ? 'កំពុងដំណើរការ...' : 'យល់ព្រមផ្ទេរថ្នាក់'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
