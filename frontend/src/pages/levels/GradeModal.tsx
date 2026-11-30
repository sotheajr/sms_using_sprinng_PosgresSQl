import React, { useState, useEffect } from 'react';
import { GradeDto, CreateGradeRequest, UpdateGradeRequest, EduLevelDto } from '../../types';
import { X, BookOpen, AlertCircle, ArrowRight } from 'lucide-react';

interface GradeModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSubmit: (data: CreateGradeRequest | UpdateGradeRequest) => void;
  isLoading: boolean;
  eduLevel: EduLevelDto;
  gradeToEdit?: GradeDto | null;
  allGrades: GradeDto[];
  errorMessage?: string | null;
}

export const GradeModal: React.FC<GradeModalProps> = ({
  isOpen,
  onClose,
  onSubmit,
  isLoading,
  eduLevel,
  gradeToEdit,
  allGrades,
  errorMessage,
}) => {
  const [formData, setFormData] = useState<{
    nameKm: string;
    sortOrder: number;
    nextGradeId: number | null;
  }>({
    nameKm: '',
    sortOrder: 1,
    nextGradeId: null,
  });

  useEffect(() => {
    if (gradeToEdit) {
      setFormData({
        nameKm: gradeToEdit.nameKm,
        sortOrder: gradeToEdit.sortOrder,
        nextGradeId: gradeToEdit.nextGradeId || null,
      });
    } else {
      const existingCount = eduLevel.grades ? eduLevel.grades.length : 0;
      setFormData({
        nameKm: '',
        sortOrder: existingCount + 1,
        nextGradeId: null,
      });
    }
  }, [gradeToEdit, eduLevel, isOpen]);

  if (!isOpen) return null;

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onSubmit(formData);
  };

  // Filter out self from next grade choices
  const selectableGrades = allGrades.filter(
    (g) => !gradeToEdit || g.id !== gradeToEdit.id
  );

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs">
      <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl animate-scaleUp">
        <div className="flex items-center justify-between border-b border-slate-100 pb-4">
          <div className="flex items-center gap-2">
            <BookOpen className="h-5 w-5 text-indigo-600" />
            <h3 className="text-lg font-bold text-slate-800">
              {gradeToEdit ? 'កែប្រែថ្នាក់រៀន' : 'បង្កើតថ្នាក់រៀនថ្មី'}
            </h3>
          </div>
          <button
            onClick={onClose}
            className="rounded-lg p-1.5 text-slate-400 hover:bg-slate-100 hover:text-slate-600"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="mt-2 text-xs text-slate-500 bg-slate-50 p-2.5 rounded-lg border border-slate-200">
          កម្រិតសិក្សា៖ <span className="font-semibold text-slate-800">{eduLevel.nameKm}</span>
          {eduLevel.nameEn && <span> ({eduLevel.nameEn})</span>}
        </div>

        {errorMessage && (
          <div className="mt-4 flex items-center gap-2 rounded-lg border border-rose-200 bg-rose-50 p-3 text-sm text-rose-800">
            <AlertCircle className="h-4 w-4 text-rose-600 shrink-0" />
            <span>{errorMessage}</span>
          </div>
        )}

        <form onSubmit={handleSubmit} className="mt-4 space-y-4">
          <div>
            <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
              ឈ្មោះថ្នាក់រៀន (ខ្មែរ) <span className="text-rose-500">*</span>
            </label>
            <input
              type="text"
              value={formData.nameKm}
              onChange={(e) => setFormData({ ...formData, nameKm: e.target.value })}
              required
              placeholder="ឧ. ថ្នាក់ទី ១"
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
            />
          </div>

          <div>
            <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
              លេខរៀងលំដាប់ក្នុងកម្រិត (Sort Order) <span className="text-rose-500">*</span>
            </label>
            <input
              type="number"
              min={1}
              value={formData.sortOrder}
              onChange={(e) => setFormData({ ...formData, sortOrder: Number(e.target.value) })}
              required
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
            />
          </div>

          <div>
            <label className="block text-xs font-semibold text-slate-700 uppercase mb-1 flex items-center gap-1">
              <span>ថ្នាក់បន្ទាប់សម្រាប់ការឡើងថ្នាក់ (Next Grade for Promotion)</span>
              <ArrowRight className="h-3 w-3 text-indigo-500" />
            </label>
            <select
              value={formData.nextGradeId || ''}
              onChange={(e) =>
                setFormData({
                  ...formData,
                  nextGradeId: e.target.value === '' ? null : Number(e.target.value),
                })
              }
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
            >
              <option value="">-- គ្មាន (ថ្នាក់បញ្ចប់នៃកម្រិត ឬវិទ្យាល័យ) --</option>
              {selectableGrades.map((g) => (
                <option key={g.id} value={g.id}>
                  {g.nameKm} {g.eduLevelNameKm ? `(${g.eduLevelNameKm})` : ''}
                </option>
              ))}
            </select>
            <p className="mt-1 text-xs text-slate-400">
              ជ្រើសរើសថ្នាក់ដែលសិស្សនឹងត្រូវឡើងទៅ (Promotion flow) នៅពេលប្រឡងជាប់ចុងឆ្នាំ។
            </p>
          </div>

          <div className="mt-6 flex justify-end gap-3 border-t border-slate-100 pt-4">
            <button
              type="button"
              onClick={onClose}
              className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
            >
              បោះបង់
            </button>
            <button
              type="submit"
              disabled={isLoading}
              className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 focus:outline-hidden focus:ring-2 focus:ring-indigo-500 disabled:opacity-50"
            >
              {isLoading ? 'កំពុងរក្សាទុក...' : gradeToEdit ? 'កែប្រែ' : 'បង្កើតថ្នាក់'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
