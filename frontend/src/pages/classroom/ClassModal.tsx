import React, { useState, useEffect } from 'react';
import {
  SchoolClassDto,
  CreateClassRequest,
  UpdateClassRequest,
  AcademicYearDto,
  GradeDto,
  RoomDto,
  StaffDto,
} from '../../types';
import { X, School, AlertCircle } from 'lucide-react';

interface ClassModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSubmit: (data: CreateClassRequest | UpdateClassRequest) => Promise<void>;
  classToEdit: SchoolClassDto | null;
  academicYears: AcademicYearDto[];
  grades: GradeDto[];
  rooms: RoomDto[];
  teachers: StaffDto[];
  isLoading: boolean;
  error: string | null;
}

export const ClassModal: React.FC<ClassModalProps> = ({
  isOpen,
  onClose,
  onSubmit,
  classToEdit,
  academicYears,
  grades,
  rooms,
  teachers,
  isLoading,
  error,
}) => {
  const [name, setName] = useState('');
  const [academicYearId, setAcademicYearId] = useState<number | ''>('');
  const [gradeId, setGradeId] = useState<number | ''>('');
  const [roomId, setRoomId] = useState<number | ''>('');
  const [homeroomTeacherId, setHomeroomTeacherId] = useState<number | ''>('');
  const [capacity, setCapacity] = useState<number>(40);
  const [shift, setShift] = useState('MORNING');
  const [validationError, setValidationError] = useState<string | null>(null);

  useEffect(() => {
    if (classToEdit) {
      setName(classToEdit.name || '');
      setAcademicYearId(classToEdit.academicYearId || '');
      setGradeId(classToEdit.gradeId || '');
      setRoomId(classToEdit.roomId || '');
      setHomeroomTeacherId(classToEdit.homeroomTeacherId || '');
      setCapacity(classToEdit.capacity || 40);
      setShift(classToEdit.shift || 'MORNING');
    } else {
      setName('');
      // Default to current academic year if available
      const currentYear = academicYears.find((y) => y.isCurrent === 1);
      setAcademicYearId(currentYear ? currentYear.id : academicYears[0]?.id || '');
      setGradeId(grades[0]?.id || '');
      setRoomId('');
      setHomeroomTeacherId('');
      setCapacity(40);
      setShift('MORNING');
    }
    setValidationError(null);
  }, [classToEdit, academicYears, grades, isOpen]);

  if (!isOpen) return null;

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setValidationError(null);

    if (!name.trim()) {
      setValidationError('សូមបញ្ចូលឈ្មោះថ្នាក់រៀន (ឧ. ថ្នាក់ទី ៧ក)');
      return;
    }
    if (!academicYearId) {
      setValidationError('សូមជ្រើសរើសឆ្នាំសិក្សា');
      return;
    }
    if (!gradeId) {
      setValidationError('សូមជ្រើសរើសកម្រិតថ្នាក់');
      return;
    }
    if (capacity <= 0) {
      setValidationError('ចំណុះសិស្សក្នុងថ្នាក់ត្រូវតែធំជាង 0');
      return;
    }

    const payload: CreateClassRequest | UpdateClassRequest = {
      name: name.trim(),
      academicYearId: Number(academicYearId),
      gradeId: Number(gradeId),
      roomId: roomId ? Number(roomId) : undefined,
      homeroomTeacherId: homeroomTeacherId ? Number(homeroomTeacherId) : undefined,
      capacity: Number(capacity),
      shift,
    };

    await onSubmit(payload);
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center overflow-y-auto bg-black bg-opacity-50 p-4">
      <div className="relative w-full max-w-xl rounded-2xl bg-white shadow-2xl">
        <div className="flex items-center justify-between border-b border-gray-100 px-6 py-4">
          <div className="flex items-center space-x-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-indigo-50 text-indigo-600">
              <School className="h-5 w-5" />
            </div>
            <div>
              <h2 className="text-lg font-bold text-gray-800">
                {classToEdit ? 'កែប្រែព័ត៌មានថ្នាក់រៀន' : 'បង្កើតថ្នាក់រៀនថ្មី'}
              </h2>
              <p className="text-xs text-gray-500">កំណត់ឆ្នាំសិក្សា កម្រិតថ្នាក់ បន្ទប់ និងគ្រូបន្ទុកថ្នាក់</p>
            </div>
          </div>
          <button
            onClick={onClose}
            className="rounded-lg p-1.5 text-gray-400 hover:bg-gray-100 hover:text-gray-600"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="p-6">
          {(error || validationError) && (
            <div className="mb-4 flex items-center space-x-2 rounded-xl border border-red-200 bg-red-50 p-3 text-sm text-red-600">
              <AlertCircle className="h-4 w-4 shrink-0" />
              <span>{error || validationError}</span>
            </div>
          )}

          <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
            <div className="md:col-span-2">
              <label className="mb-1 block text-sm font-semibold text-gray-700">
                ឈ្មោះថ្នាក់រៀន <span className="text-red-500">*</span>
              </label>
              <input
                type="text"
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder="ឧ. ថ្នាក់ទី ៧ក, ថ្នាក់ទី ១០A"
                className="w-full rounded-xl border border-gray-200 px-3.5 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
                required
              />
            </div>

            <div>
              <label className="mb-1 block text-sm font-semibold text-gray-700">
                ឆ្នាំសិក្សា <span className="text-red-500">*</span>
              </label>
              <select
                value={academicYearId}
                onChange={(e) => setAcademicYearId(e.target.value ? Number(e.target.value) : '')}
                className="w-full rounded-xl border border-gray-200 px-3.5 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
                required
              >
                <option value="">-- ជ្រើសរើសឆ្នាំសិក្សា --</option>
                {academicYears.map((y) => (
                  <option key={y.id} value={y.id}>
                    {y.name} {y.isCurrent === 1 ? '(ឆ្នាំបច្ចុប្បន្ន)' : ''}
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="mb-1 block text-sm font-semibold text-gray-700">
                កម្រិតថ្នាក់ <span className="text-red-500">*</span>
              </label>
              <select
                value={gradeId}
                onChange={(e) => setGradeId(e.target.value ? Number(e.target.value) : '')}
                className="w-full rounded-xl border border-gray-200 px-3.5 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
                required
              >
                <option value="">-- ជ្រើសរើសកម្រិតថ្នាក់ --</option>
                {grades.map((g) => (
                  <option key={g.id} value={g.id}>
                    {g.nameKm}
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="mb-1 block text-sm font-semibold text-gray-700">បន្ទប់រៀន (Room)</label>
              <select
                value={roomId}
                onChange={(e) => setRoomId(e.target.value ? Number(e.target.value) : '')}
                className="w-full rounded-xl border border-gray-200 px-3.5 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
              >
                <option value="">-- មិនទាន់កំណត់បន្ទប់ --</option>
                {rooms.map((r) => (
                  <option key={r.id} value={r.id}>
                    {r.name} (ចំណុះ {r.capacity} នាក់)
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="mb-1 block text-sm font-semibold text-gray-700">គ្រូបន្ទុកថ្នាក់ (Homeroom)</label>
              <select
                value={homeroomTeacherId}
                onChange={(e) => setHomeroomTeacherId(e.target.value ? Number(e.target.value) : '')}
                className="w-full rounded-xl border border-gray-200 px-3.5 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
              >
                <option value="">-- មិនទាន់ចាត់តាំងគ្រូ --</option>
                {teachers.map((t) => (
                  <option key={t.id} value={t.id}>
                    {t.nameKm} ({t.code})
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="mb-1 block text-sm font-semibold text-gray-700">
                ចំណុះសិស្ស <span className="text-red-500">*</span>
              </label>
              <input
                type="number"
                min="1"
                value={capacity}
                onChange={(e) => setCapacity(parseInt(e.target.value) || 0)}
                className="w-full rounded-xl border border-gray-200 px-3.5 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
                required
              />
            </div>

            <div>
              <label className="mb-1 block text-sm font-semibold text-gray-700">
                វេនសិក្សា <span className="text-red-500">*</span>
              </label>
              <select
                value={shift}
                onChange={(e) => setShift(e.target.value)}
                className="w-full rounded-xl border border-gray-200 px-3.5 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
              >
                <option value="MORNING">ពេលព្រឹក (Morning)</option>
                <option value="AFTERNOON">ពេលរសៀល (Afternoon)</option>
                <option value="EVENING">ពេលយប់ / វេនទីបី (Evening)</option>
              </select>
            </div>
          </div>

          <div className="mt-6 flex items-center justify-end space-x-3 border-t border-gray-100 pt-4">
            <button
              type="button"
              onClick={onClose}
              disabled={isLoading}
              className="rounded-xl border border-gray-200 px-4 py-2 text-sm font-medium text-gray-600 hover:bg-gray-50"
            >
              បោះបង់
            </button>
            <button
              type="submit"
              disabled={isLoading}
              className="flex items-center space-x-2 rounded-xl bg-indigo-600 px-5 py-2 text-sm font-medium text-white shadow-sm hover:bg-indigo-700 disabled:opacity-50"
            >
              {isLoading && (
                <div className="h-4 w-4 animate-spin rounded-full border-2 border-white border-t-transparent" />
              )}
              <span>{classToEdit ? 'រក្សាទុកការកែប្រែ' : 'បង្កើតថ្នាក់រៀន'}</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
