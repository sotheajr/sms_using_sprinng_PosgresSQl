import React, { useState, useEffect } from 'react';
import {
  TimetableEntryDto,
  TimeSlotDto,
  ClassSubjectTeacherDto,
  RoomDto,
  StaffDto,
  CreateTimetableEntryRequest,
  UpdateTimetableEntryRequest,
} from '../../types';
import { X, Calendar, BookOpen, User, DoorOpen, Trash2, AlertCircle } from 'lucide-react';

interface TimetableEntryModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSubmit: (data: CreateTimetableEntryRequest | UpdateTimetableEntryRequest) => Promise<void>;
  onDelete?: (id: number) => Promise<void>;
  entryToEdit: TimetableEntryDto | null;
  selectedDay: string;
  selectedSlot: TimeSlotDto | null;
  classId: number;
  className: string;
  assignedSubjects: ClassSubjectTeacherDto[];
  teachers: StaffDto[];
  rooms: RoomDto[];
  isLoading: boolean;
  error: string | null;
}

const dayNamesKm: Record<string, string> = {
  MONDAY: 'ថ្ងៃច័ន្ទ',
  TUESDAY: 'ថ្ងៃអង្គារ',
  WEDNESDAY: 'ថ្ងៃពុធ',
  THURSDAY: 'ថ្ងៃព្រហស្បតិ៍',
  FRIDAY: 'ថ្ងៃសុក្រ',
  SATURDAY: 'ថ្ងៃសៅរ៍',
  SUNDAY: 'ថ្ងៃអាទិត្យ',
};

export const TimetableEntryModal: React.FC<TimetableEntryModalProps> = ({
  isOpen,
  onClose,
  onSubmit,
  onDelete,
  entryToEdit,
  selectedDay,
  selectedSlot,
  classId,
  className,
  assignedSubjects,
  teachers,
  rooms,
  isLoading,
  error,
}) => {
  const [subjectId, setSubjectId] = useState<number | ''>('');
  const [teacherId, setTeacherId] = useState<number | ''>('');
  const [roomId, setRoomId] = useState<number | ''>('');
  const [validationError, setValidationError] = useState<string | null>(null);

  useEffect(() => {
    if (entryToEdit) {
      setSubjectId(entryToEdit.subjectId || '');
      setTeacherId(entryToEdit.teacherId || '');
      setRoomId(entryToEdit.roomId || '');
    } else {
      if (assignedSubjects.length > 0) {
        const first = assignedSubjects[0];
        setSubjectId(first.subjectId);
        setTeacherId(first.teacherId || '');
      } else {
        setSubjectId('');
        setTeacherId('');
      }
      setRoomId('');
    }
    setValidationError(null);
  }, [entryToEdit, assignedSubjects, isOpen]);

  // When subject changes, automatically match assigned teacher
  const handleSubjectChange = (newSubId: number) => {
    setSubjectId(newSubId);
    const match = assignedSubjects.find((s) => s.subjectId === newSubId);
    if (match && match.teacherId) {
      setTeacherId(match.teacherId);
    }
  };

  if (!isOpen || !selectedSlot) return null;

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setValidationError(null);

    if (!subjectId) {
      setValidationError('សូមជ្រើសរើសមុខវិជ្ជា');
      return;
    }
    if (!teacherId) {
      setValidationError('សូមជ្រើសរើសគ្រូបង្រៀន');
      return;
    }

    if (entryToEdit) {
      const payload: UpdateTimetableEntryRequest = {
        subjectId: Number(subjectId),
        teacherId: Number(teacherId),
        roomId: roomId ? Number(roomId) : null,
      };
      await onSubmit(payload);
    } else {
      const payload: CreateTimetableEntryRequest = {
        classId,
        dayOfWeek: selectedDay,
        timeSlotId: selectedSlot.id,
        subjectId: Number(subjectId),
        teacherId: Number(teacherId),
        roomId: roomId ? Number(roomId) : null,
      };
      await onSubmit(payload);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center overflow-y-auto bg-black/50 p-4 backdrop-blur-sm">
      <div className="relative w-full max-w-lg rounded-2xl bg-white shadow-2xl transition-all">
        {/* Header */}
        <div className="flex items-center justify-between border-b border-gray-100 px-6 py-4">
          <div className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-indigo-50 text-indigo-600">
              <Calendar className="h-5 w-5" />
            </div>
            <div>
              <h3 className="font-semibold text-gray-900">
                {entryToEdit ? 'កែប្រែកាលវិភាគ' : 'ចាត់ចែងម៉ោងបង្រៀនថ្មី'}
              </h3>
              <p className="text-xs text-gray-500">
                {className} • {dayNamesKm[selectedDay] || selectedDay} • {selectedSlot.name} ({selectedSlot.startTime} - {selectedSlot.endTime})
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

        {/* Form */}
        <form onSubmit={handleSubmit} className="p-6 space-y-4">
          {(validationError || error) && (
            <div className="flex items-start gap-2 rounded-xl bg-red-50 p-3 text-sm text-red-600 border border-red-200">
              <AlertCircle className="h-4 w-4 shrink-0 mt-0.5" />
              <span>{validationError || error}</span>
            </div>
          )}

          {/* Context Card */}
          <div className="rounded-xl bg-indigo-50/60 p-3.5 border border-indigo-100 flex items-center justify-between">
            <div>
              <span className="text-xs text-indigo-600 font-medium">ព័ត៌មានក្រឡា</span>
              <p className="text-sm font-semibold text-indigo-950 mt-0.5">
                {dayNamesKm[selectedDay] || selectedDay} • {selectedSlot.name}
              </p>
            </div>
            <div className="text-right">
              <span className="text-xs text-indigo-600 font-medium">ពេលវេលា</span>
              <p className="text-sm font-semibold text-indigo-950 mt-0.5">
                {selectedSlot.startTime} - {selectedSlot.endTime}
              </p>
            </div>
          </div>

          {/* Subject Dropdown */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              មុខវិជ្ជា <span className="text-red-500">*</span>
            </label>
            <div className="relative">
              <select
                value={subjectId}
                onChange={(e) => handleSubjectChange(Number(e.target.value))}
                className="w-full rounded-xl border border-gray-300 px-4 py-2.5 text-sm focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-100"
                required
              >
                <option value="">-- ជ្រើសរើសមុខវិជ្ជា --</option>
                {assignedSubjects.map((s) => (
                  <option key={s.subjectId} value={s.subjectId}>
                    {s.subjectNameKm} ({s.subjectCode}) {s.hoursPerWeek ? `- ${s.hoursPerWeek} ម៉ោង/សប្តាហ៍` : ''}
                  </option>
                ))}
              </select>
            </div>
            {assignedSubjects.length === 0 && (
              <p className="text-xs text-amber-600 mt-1">
                ថ្នាក់នេះមិនទាន់បានចាត់ចែងមុខវិជ្ជាឡើយ។ សូមទៅកាន់ទំព័រថ្នាក់រៀនដើម្បី Assign មុខវិជ្ជាជាមុន។
              </p>
            )}
          </div>

          {/* Teacher Dropdown */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              គ្រូបង្រៀន <span className="text-red-500">*</span>
            </label>
            <div className="relative">
              <select
                value={teacherId}
                onChange={(e) => setTeacherId(Number(e.target.value))}
                className="w-full rounded-xl border border-gray-300 px-4 py-2.5 text-sm focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-100"
                required
              >
                <option value="">-- ជ្រើសរើសគ្រូបង្រៀន --</option>
                {teachers.map((t) => (
                  <option key={t.id} value={t.id}>
                    {t.nameKm} ({t.code}) - {t.department || 'គ្រូបង្រៀន'}
                  </option>
                ))}
              </select>
            </div>
            <p className="text-xs text-gray-500 mt-1">
              * ត្រូវតែត្រូវគ្នានឹងគ្រូដែលបានចាត់ចែងក្នុង CLASS_SUBJECT_TEACHER
            </p>
          </div>

          {/* Room Dropdown (Optional) */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              បន្ទប់រៀន (Room) <span className="text-gray-400 text-xs font-normal">(ស្រេចចិត្ត)</span>
            </label>
            <div className="relative">
              <select
                value={roomId}
                onChange={(e) => setRoomId(e.target.value ? Number(e.target.value) : '')}
                className="w-full rounded-xl border border-gray-300 px-4 py-2.5 text-sm focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-100"
              >
                <option value="">-- យកបន្ទប់ប្រចាំថ្នាក់ (Default Room) --</option>
                {rooms.map((r) => (
                  <option key={r.id} value={r.id}>
                    {r.name} ({r.type} - ចំណុះ {r.capacity} នាក់)
                  </option>
                ))}
              </select>
            </div>
          </div>

          {/* Actions */}
          <div className="flex items-center justify-between gap-3 pt-4 border-t border-gray-100">
            {entryToEdit && onDelete ? (
              <button
                type="button"
                onClick={() => onDelete(entryToEdit.id)}
                disabled={isLoading}
                className="flex items-center gap-1.5 rounded-xl border border-red-200 px-3.5 py-2.5 text-sm font-medium text-red-600 hover:bg-red-50 transition-colors"
              >
                <Trash2 className="h-4 w-4" />
                <span>លុបក្រឡានេះ</span>
              </button>
            ) : (
              <div />
            )}

            <div className="flex items-center gap-2">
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
                disabled={isLoading || assignedSubjects.length === 0}
                className="rounded-xl bg-indigo-600 px-5 py-2.5 text-sm font-medium text-white shadow-sm hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-indigo-500/20 disabled:opacity-50 transition-colors"
              >
                {isLoading ? 'កំពុងរក្សាទុក...' : 'រក្សាទុក'}
              </button>
            </div>
          </div>
        </form>
      </div>
    </div>
  );
};
