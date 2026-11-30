import React, { useState } from 'react';
import { staffAttendanceApi, StaffLeaveType } from '../../api/staffAttendance';
import { X, Calendar, AlertCircle, CheckCircle2, User } from 'lucide-react';

interface StaffOption {
  id: number;
  code: string;
  fullNameKhmer: string;
  fullNameLatin: string;
}

interface StaffLeaveModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSuccess: () => void;
  staffList: StaffOption[];
  preselectedStaffId?: number;
}

export const StaffLeaveModal: React.FC<StaffLeaveModalProps> = ({
  isOpen,
  onClose,
  onSuccess,
  staffList,
  preselectedStaffId,
}) => {
  const today = new Date().toISOString().split('T')[0];

  const [staffId, setStaffId] = useState<number | undefined>(preselectedStaffId || (staffList[0]?.id));
  const [leaveType, setLeaveType] = useState<StaffLeaveType>('ANNUAL');
  const [startDate, setStartDate] = useState<string>(today);
  const [endDate, setEndDate] = useState<string>(today);
  const [reason, setReason] = useState<string>('');
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  if (!isOpen) return null;

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setErrorMsg(null);

    if (!staffId) {
      setErrorMsg('សូមជ្រើសរើសបុគ្គលិក');
      return;
    }
    if (!startDate || !endDate) {
      setErrorMsg('សូមបញ្ចូលកាលបរិច្ឆេទចាប់ផ្តើម និងបញ្ចប់');
      return;
    }
    if (startDate > endDate) {
      setErrorMsg('កាលបរិច្ឆេទចាប់ផ្តើមមិនអាចក្រោយកាលបរិច្ឆេទបញ្ចប់បានទេ');
      return;
    }
    if (!reason.trim()) {
      setErrorMsg('សូមបញ្ជាក់មូលហេតុនៃការសុំច្បាប់');
      return;
    }

    try {
      setIsSubmitting(true);
      await staffAttendanceApi.createLeaveRequest({
        staffId,
        leaveType,
        startDate,
        endDate,
        reason: reason.trim(),
      });
      onSuccess();
      onClose();
    } catch (err: any) {
      const msg = err.response?.data?.messageKh || err.message || 'មានបញ្ហាក្នុងការបង្កើតសំណើសុំច្បាប់';
      setErrorMsg(msg);
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 overflow-y-auto bg-black bg-opacity-50 flex items-center justify-center p-4">
      <div className="bg-white rounded-xl shadow-xl max-w-lg w-full overflow-hidden animate-in fade-in zoom-in-95 duration-200">
        {/* Header */}
        <div className="flex items-center justify-between px-6 py-4 border-b border-gray-100 bg-gray-50/50">
          <div className="flex items-center space-x-2">
            <div className="w-9 h-9 rounded-lg bg-indigo-50 text-indigo-600 flex items-center justify-center font-bold">
              <Calendar className="w-5 h-5" />
            </div>
            <div>
              <h2 className="text-lg font-bold text-gray-900">ស្នើសុំច្បាប់ឈប់សម្រាក</h2>
              <p className="text-xs text-gray-500">New Staff Leave Request</p>
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="text-gray-400 hover:text-gray-600 p-1.5 rounded-lg hover:bg-gray-100 transition-colors"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Form */}
        <form onSubmit={handleSubmit} className="p-6 space-y-4">
          {errorMsg && (
            <div className="flex items-center space-x-2 p-3 bg-red-50 text-red-700 text-sm rounded-lg border border-red-200">
              <AlertCircle className="w-4 h-4 flex-shrink-0" />
              <span>{errorMsg}</span>
            </div>
          )}

          {/* Select Staff */}
          <div>
            <label className="block text-sm font-semibold text-gray-700 mb-1.5">
              បុគ្គលិក <span className="text-red-500">*</span>
            </label>
            <div className="relative">
              <select
                value={staffId || ''}
                onChange={(e) => setStaffId(Number(e.target.value))}
                className="w-full px-3.5 py-2.5 bg-white border border-gray-300 rounded-lg text-sm text-gray-800 focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                required
              >
                <option value="">-- ជ្រើសរើសបុគ្គលិក --</option>
                {staffList.map((st) => (
                  <option key={st.id} value={st.id}>
                    [{st.code}] {st.fullNameKhmer} ({st.fullNameLatin})
                  </option>
                ))}
              </select>
            </div>
          </div>

          {/* Leave Type */}
          <div>
            <label className="block text-sm font-semibold text-gray-700 mb-1.5">
              ប្រភេទច្បាប់ <span className="text-red-500">*</span>
            </label>
            <select
              value={leaveType}
              onChange={(e) => setLeaveType(e.target.value as StaffLeaveType)}
              className="w-full px-3.5 py-2.5 bg-white border border-gray-300 rounded-lg text-sm text-gray-800 focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
            >
              <option value="ANNUAL">ច្បាប់ប្រចាំឆ្នាំ (Annual Leave)</option>
              <option value="SICK">ច្បាប់ឈឺ (Sick Leave)</option>
              <option value="PERSONAL">ច្បាប់ផ្ទាល់ខ្លួន (Personal Leave)</option>
              <option value="OTHER">ផ្សេងៗ (Other)</option>
            </select>
          </div>

          {/* Dates */}
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-semibold text-gray-700 mb-1.5">
                ចាប់ពីថ្ងៃ <span className="text-red-500">*</span>
              </label>
              <input
                type="date"
                value={startDate}
                onChange={(e) => setStartDate(e.target.value)}
                className="w-full px-3.5 py-2.5 bg-white border border-gray-300 rounded-lg text-sm text-gray-800 focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                required
              />
            </div>
            <div>
              <label className="block text-sm font-semibold text-gray-700 mb-1.5">
                ដល់ថ្ងៃ <span className="text-red-500">*</span>
              </label>
              <input
                type="date"
                value={endDate}
                onChange={(e) => setEndDate(e.target.value)}
                className="w-full px-3.5 py-2.5 bg-white border border-gray-300 rounded-lg text-sm text-gray-800 focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                required
              />
            </div>
          </div>

          {/* Reason */}
          <div>
            <label className="block text-sm font-semibold text-gray-700 mb-1.5">
              មូលហេតុនៃការសុំច្បាប់ <span className="text-red-500">*</span>
            </label>
            <textarea
              rows={3}
              value={reason}
              onChange={(e) => setReason(e.target.value)}
              placeholder="បញ្ជាក់មូលហេតុឱ្យបានច្បាស់លាស់..."
              className="w-full px-3.5 py-2.5 bg-white border border-gray-300 rounded-lg text-sm text-gray-800 focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
              required
            />
          </div>

          {/* Action buttons */}
          <div className="flex items-center justify-end space-x-3 pt-4 border-t border-gray-100">
            <button
              type="button"
              onClick={onClose}
              disabled={isSubmitting}
              className="px-4 py-2 text-sm font-medium text-gray-700 bg-white border border-gray-300 rounded-lg hover:bg-gray-50 focus:outline-none"
            >
              បោះបង់
            </button>
            <button
              type="submit"
              disabled={isSubmitting}
              className="inline-flex items-center space-x-2 px-5 py-2 text-sm font-semibold text-white bg-indigo-600 rounded-lg hover:bg-indigo-700 focus:outline-none shadow-sm disabled:opacity-50"
            >
              {isSubmitting ? (
                <>
                  <div className="w-4 h-4 border-2 border-white border-t-transparent rounded-full animate-spin" />
                  <span>កំពុងបញ្ជូន...</span>
                </>
              ) : (
                <span>ដាក់សំណើសុំ</span>
              )}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
