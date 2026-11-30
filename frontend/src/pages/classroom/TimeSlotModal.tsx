import React, { useState, useEffect } from 'react';
import { TimeSlotDto, CreateTimeSlotRequest, UpdateTimeSlotRequest } from '../../types';
import { X, Clock, AlertCircle } from 'lucide-react';

interface TimeSlotModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSubmit: (data: CreateTimeSlotRequest | UpdateTimeSlotRequest) => Promise<void>;
  slotToEdit: TimeSlotDto | null;
  defaultShift?: string;
  isLoading: boolean;
  error: string | null;
}

export const TimeSlotModal: React.FC<TimeSlotModalProps> = ({
  isOpen,
  onClose,
  onSubmit,
  slotToEdit,
  defaultShift = 'MORNING',
  isLoading,
  error,
}) => {
  const [name, setName] = useState('');
  const [startTime, setStartTime] = useState('07:00');
  const [endTime, setEndTime] = useState('07:45');
  const [shift, setShift] = useState(defaultShift);
  const [isBreak, setIsBreak] = useState(0);
  const [sortOrder, setSortOrder] = useState<number>(1);
  const [validationError, setValidationError] = useState<string | null>(null);

  useEffect(() => {
    if (slotToEdit) {
      setName(slotToEdit.name || '');
      setStartTime(slotToEdit.startTime || '07:00');
      setEndTime(slotToEdit.endTime || '07:45');
      setShift(slotToEdit.shift || defaultShift);
      setIsBreak(slotToEdit.isBreak || 0);
      setSortOrder(slotToEdit.sortOrder || 1);
    } else {
      setName('');
      setStartTime(defaultShift === 'AFTERNOON' ? '13:00' : '07:00');
      setEndTime(defaultShift === 'AFTERNOON' ? '13:45' : '07:45');
      setShift(defaultShift);
      setIsBreak(0);
      setSortOrder(1);
    }
    setValidationError(null);
  }, [slotToEdit, defaultShift, isOpen]);

  if (!isOpen) return null;

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setValidationError(null);

    if (!name.trim()) {
      setValidationError('សូមបញ្ចូលឈ្មោះម៉ោងសិក្សា');
      return;
    }
    if (!startTime.trim() || !endTime.trim()) {
      setValidationError('សូមបញ្ចូលម៉ោងចាប់ផ្តើម និងម៉ោងបញ្ចប់');
      return;
    }
    if (startTime >= endTime) {
      setValidationError('ម៉ោងចាប់ផ្តើមត្រូវតែមុនម៉ោងបញ្ចប់');
      return;
    }

    const payload: CreateTimeSlotRequest | UpdateTimeSlotRequest = {
      name: name.trim(),
      startTime: startTime.trim(),
      endTime: endTime.trim(),
      shift,
      isBreak,
      sortOrder: Number(sortOrder),
    };

    try {
      await onSubmit(payload);
    } catch {
      // handled by parent
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center overflow-y-auto bg-black/50 p-4 backdrop-blur-sm">
      <div className="relative w-full max-w-md rounded-2xl bg-white shadow-2xl transition-all">
        {/* Header */}
        <div className="flex items-center justify-between border-b border-gray-100 px-6 py-4">
          <div className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-indigo-50 text-indigo-600">
              <Clock className="h-5 w-5" />
            </div>
            <div>
              <h3 className="font-semibold text-gray-900">
                {slotToEdit ? 'កែប្រែម៉ោងសិក្សា' : 'បន្ថែមម៉ោងសិក្សាថ្មី'}
              </h3>
              <p className="text-xs text-gray-500">កំណត់ឈ្មោះ ពេលវេលា និងវេនសិក្សា</p>
            </div>
          </div>
          <button
            onClick={onClose}
            className="rounded-lg p-1.5 text-gray-400 hover:bg-gray-100 hover:text-gray-600"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        {/* Form */}
        <form onSubmit={handleSubmit} className="p-6 space-y-4">
          {(validationError || error) && (
            <div className="flex items-center gap-2 rounded-xl bg-red-50 p-3 text-sm text-red-600 border border-red-200">
              <AlertCircle className="h-4 w-4 shrink-0" />
              <span>{validationError || error}</span>
            </div>
          )}

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              ឈ្មោះម៉ោងសិក្សា <span className="text-red-500">*</span>
            </label>
            <input
              type="text"
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="ឧ. ម៉ោងទី ១, ម៉ោងសម្រាកលំហែកាយ"
              className="w-full rounded-xl border border-gray-300 px-4 py-2.5 text-sm focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-100"
              required
            />
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                ម៉ោងចាប់ផ្តើម <span className="text-red-500">*</span>
              </label>
              <input
                type="text"
                value={startTime}
                onChange={(e) => setStartTime(e.target.value)}
                placeholder="07:00"
                className="w-full rounded-xl border border-gray-300 px-4 py-2.5 text-sm focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-100"
                required
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                ម៉ោងបញ្ចប់ <span className="text-red-500">*</span>
              </label>
              <input
                type="text"
                value={endTime}
                onChange={(e) => setEndTime(e.target.value)}
                placeholder="07:45"
                className="w-full rounded-xl border border-gray-300 px-4 py-2.5 text-sm focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-100"
                required
              />
            </div>
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                វេនសិក្សា <span className="text-red-500">*</span>
              </label>
              <select
                value={shift}
                onChange={(e) => setShift(e.target.value)}
                className="w-full rounded-xl border border-gray-300 px-4 py-2.5 text-sm focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-100"
              >
                <option value="MORNING">ពេលព្រឹក (Morning)</option>
                <option value="AFTERNOON">ពេលរសៀល (Afternoon)</option>
                <option value="EVENING">ពេលល្ងាច (Evening)</option>
              </select>
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                លំដាប់លំដោយ <span className="text-red-500">*</span>
              </label>
              <input
                type="number"
                min="1"
                value={sortOrder}
                onChange={(e) => setSortOrder(Number(e.target.value))}
                className="w-full rounded-xl border border-gray-300 px-4 py-2.5 text-sm focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-100"
                required
              />
            </div>
          </div>

          <div className="rounded-xl border border-gray-200 p-3 bg-gray-50/50">
            <label className="flex items-center gap-3 cursor-pointer">
              <input
                type="checkbox"
                checked={isBreak === 1}
                onChange={(e) => setIsBreak(e.target.checked ? 1 : 0)}
                className="h-4 w-4 rounded border-gray-300 text-indigo-600 focus:ring-indigo-500"
              />
              <div>
                <span className="text-sm font-medium text-gray-900">ជាម៉ោងសម្រាក (Break Time)</span>
                <p className="text-xs text-gray-500">
                  មិនអនុញ្ញាតឱ្យចាត់ចែងមុខវិជ្ជានៅក្នុងម៉ោងសម្រាកឡើយ
                </p>
              </div>
            </label>
          </div>

          {/* Actions */}
          <div className="flex items-center justify-end gap-3 pt-3 border-t border-gray-100">
            <button
              type="button"
              onClick={onClose}
              disabled={isLoading}
              className="rounded-xl border border-gray-200 px-4 py-2.5 text-sm font-medium text-gray-600 hover:bg-gray-50 transition-colors"
            >
              បោះបង់
            </button>
            <button
              type="submit"
              disabled={isLoading}
              className="rounded-xl bg-indigo-600 px-5 py-2.5 text-sm font-medium text-white shadow-sm hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-indigo-500/20 disabled:opacity-50 transition-colors"
            >
              {isLoading ? 'កំពុងរក្សាទុក...' : 'រក្សាទុក'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
