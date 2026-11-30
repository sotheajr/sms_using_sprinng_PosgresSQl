import React, { useState, useEffect } from 'react';
import { SubjectDto, CreateSubjectRequest, UpdateSubjectRequest, GradeDto } from '../../types';
import { X, BookOpen, AlertCircle } from 'lucide-react';

interface SubjectModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSubmit: (data: CreateSubjectRequest | UpdateSubjectRequest) => Promise<void>;
  subjectToEdit: SubjectDto | null;
  grades: GradeDto[];
  isLoading: boolean;
  error: string | null;
}

export const SubjectModal: React.FC<SubjectModalProps> = ({
  isOpen,
  onClose,
  onSubmit,
  subjectToEdit,
  grades,
  isLoading,
  error,
}) => {
  const [code, setCode] = useState('');
  const [nameKm, setNameKm] = useState('');
  const [nameEn, setNameEn] = useState('');
  const [coefficient, setCoefficient] = useState<number>(1.0);
  const [maxScore, setMaxScore] = useState<number>(100.0);
  const [selectedGradeIds, setSelectedGradeIds] = useState<number[]>([]);
  const [validationError, setValidationError] = useState<string | null>(null);

  useEffect(() => {
    if (subjectToEdit) {
      setCode(subjectToEdit.code || '');
      setNameKm(subjectToEdit.nameKm || '');
      setNameEn(subjectToEdit.nameEn || '');
      setCoefficient(subjectToEdit.coefficient || 1.0);
      setMaxScore(subjectToEdit.maxScore || 100.0);
      setSelectedGradeIds(subjectToEdit.gradeIds || []);
    } else {
      setCode('');
      setNameKm('');
      setNameEn('');
      setCoefficient(1.0);
      setMaxScore(100.0);
      setSelectedGradeIds([]);
    }
    setValidationError(null);
  }, [subjectToEdit, isOpen]);

  if (!isOpen) return null;

  const handleToggleGrade = (gradeId: number) => {
    setSelectedGradeIds((prev) =>
      prev.includes(gradeId) ? prev.filter((id) => id !== gradeId) : [...prev, gradeId]
    );
  };

  const handleSelectAllGrades = () => {
    if (selectedGradeIds.length === grades.length) {
      setSelectedGradeIds([]);
    } else {
      setSelectedGradeIds(grades.map((g) => g.id));
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setValidationError(null);

    if (!code.trim()) {
      setValidationError('សូមបញ្ចូលកូដមុខវិជ្ជា (ឧ. MATH, KHM)');
      return;
    }
    if (!nameKm.trim()) {
      setValidationError('សូមបញ្ចូលឈ្មោះមុខវិជ្ជាជាភាសាខ្មែរ');
      return;
    }
    if (coefficient <= 0) {
      setValidationError('មេគុណមុខវិជ្ជាត្រូវតែធំជាង 0');
      return;
    }
    if (maxScore <= 0) {
      setValidationError('ពិន្ទុអតិបរមាត្រូវតែធំជាង 0');
      return;
    }

    const payload: CreateSubjectRequest | UpdateSubjectRequest = {
      code: code.trim().toUpperCase(),
      nameKm: nameKm.trim(),
      nameEn: nameEn.trim() || undefined,
      coefficient: Number(coefficient),
      maxScore: Number(maxScore),
      gradeIds: selectedGradeIds,
    };

    await onSubmit(payload);
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center overflow-y-auto bg-black bg-opacity-50 p-4">
      <div className="relative w-full max-w-2xl rounded-2xl bg-white shadow-2xl">
        {/* Header */}
        <div className="flex items-center justify-between border-b border-gray-100 px-6 py-4">
          <div className="flex items-center space-x-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-indigo-50 text-indigo-600">
              <BookOpen className="h-5 w-5" />
            </div>
            <div>
              <h2 className="text-lg font-bold text-gray-800">
                {subjectToEdit ? 'កែប្រែព័ត៌មានមុខវិជ្ជា' : 'បន្ថែមមុខវិជ្ជាថ្មី'}
              </h2>
              <p className="text-xs text-gray-500">កំណត់កូដ ឈ្មោះ មេគុណ ពិន្ទុ និងកម្រិតថ្នាក់</p>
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
        <form onSubmit={handleSubmit} className="p-6">
          {(error || validationError) && (
            <div className="mb-4 flex items-center space-x-2 rounded-xl border border-red-200 bg-red-50 p-3 text-sm text-red-600">
              <AlertCircle className="h-4 w-4 shrink-0" />
              <span>{error || validationError}</span>
            </div>
          )}

          <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
            <div>
              <label className="mb-1 block text-sm font-semibold text-gray-700">
                កូដមុខវិជ្ជា <span className="text-red-500">*</span>
              </label>
              <input
                type="text"
                value={code}
                onChange={(e) => setCode(e.target.value.toUpperCase())}
                placeholder="ឧ. MATH, KHM, PHY"
                className="w-full rounded-xl border border-gray-200 px-3.5 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
                required
              />
            </div>

            <div>
              <label className="mb-1 block text-sm font-semibold text-gray-700">
                ឈ្មោះជាភាសាខ្មែរ <span className="text-red-500">*</span>
              </label>
              <input
                type="text"
                value={nameKm}
                onChange={(e) => setNameKm(e.target.value)}
                placeholder="ឧ. គណិតវិទ្យា"
                className="w-full rounded-xl border border-gray-200 px-3.5 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
                required
              />
            </div>

            <div>
              <label className="mb-1 block text-sm font-semibold text-gray-700">ឈ្មោះជាឡាតាំង</label>
              <input
                type="text"
                value={nameEn}
                onChange={(e) => setNameEn(e.target.value)}
                placeholder="ឧ. Mathematics"
                className="w-full rounded-xl border border-gray-200 px-3.5 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
              />
            </div>

            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="mb-1 block text-sm font-semibold text-gray-700">
                  មេគុណ <span className="text-red-500">*</span>
                </label>
                <input
                  type="number"
                  step="0.1"
                  min="0.1"
                  value={coefficient}
                  onChange={(e) => setCoefficient(parseFloat(e.target.value))}
                  className="w-full rounded-xl border border-gray-200 px-3.5 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
                  required
                />
              </div>
              <div>
                <label className="mb-1 block text-sm font-semibold text-gray-700">
                  ពិន្ទុអតិបរមា <span className="text-red-500">*</span>
                </label>
                <input
                  type="number"
                  step="1"
                  min="1"
                  value={maxScore}
                  onChange={(e) => setMaxScore(parseFloat(e.target.value))}
                  className="w-full rounded-xl border border-gray-200 px-3.5 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
                  required
                />
              </div>
            </div>
          </div>

          {/* Grades Selection */}
          <div className="mt-5">
            <div className="mb-2 flex items-center justify-between">
              <label className="text-sm font-semibold text-gray-700">
                ជ្រើសរើសកម្រិតថ្នាក់ដែលត្រូវរៀនមុខវិជ្ជានេះ
              </label>
              <button
                type="button"
                onClick={handleSelectAllGrades}
                className="text-xs font-medium text-indigo-600 hover:text-indigo-800"
              >
                {selectedGradeIds.length === grades.length ? 'ដោះជ្រើសរើសទាំងអស់' : 'ជ្រើសរើសទាំងអស់'}
              </button>
            </div>
            <div className="max-h-44 overflow-y-auto rounded-xl border border-gray-100 bg-gray-50 p-3">
              <div className="grid grid-cols-2 gap-2 sm:grid-cols-3">
                {grades.map((grade) => {
                  const isChecked = selectedGradeIds.includes(grade.id);
                  return (
                    <label
                      key={grade.id}
                      className={`flex cursor-pointer items-center space-x-2 rounded-lg border p-2 text-xs transition-colors ${
                        isChecked
                          ? 'border-indigo-300 bg-indigo-50 text-indigo-900 font-medium'
                          : 'border-gray-200 bg-white text-gray-700 hover:bg-gray-100'
                      }`}
                    >
                      <input
                        type="checkbox"
                        checked={isChecked}
                        onChange={() => handleToggleGrade(grade.id)}
                        className="rounded border-gray-300 text-indigo-600 focus:ring-indigo-500"
                      />
                      <span className="truncate">{grade.nameKm}</span>
                    </label>
                  );
                })}
              </div>
            </div>
          </div>

          {/* Actions */}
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
              <span>{subjectToEdit ? 'រក្សាទុកការកែប្រែ' : 'បង្កើតមុខវិជ្ជា'}</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
