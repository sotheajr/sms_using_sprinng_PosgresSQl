import React, { useState, useEffect } from 'react';
import { EduLevelDto, CreateEduLevelRequest, UpdateEduLevelRequest } from '../../types';
import { X, Layers, AlertCircle } from 'lucide-react';

interface LevelModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSubmit: (data: CreateEduLevelRequest | UpdateEduLevelRequest) => void;
  isLoading: boolean;
  levelToEdit?: EduLevelDto | null;
  errorMessage?: string | null;
  suggestedSortOrder?: number;
}

export const LevelModal: React.FC<LevelModalProps> = ({
  isOpen,
  onClose,
  onSubmit,
  isLoading,
  levelToEdit,
  errorMessage,
  suggestedSortOrder = 1,
}) => {
  const [formData, setFormData] = useState({
    nameKm: '',
    nameEn: '',
    sortOrder: suggestedSortOrder,
  });

  useEffect(() => {
    if (levelToEdit) {
      setFormData({
        nameKm: levelToEdit.nameKm,
        nameEn: levelToEdit.nameEn || '',
        sortOrder: levelToEdit.sortOrder,
      });
    } else {
      setFormData({
        nameKm: '',
        nameEn: '',
        sortOrder: suggestedSortOrder,
      });
    }
  }, [levelToEdit, suggestedSortOrder, isOpen]);

  if (!isOpen) return null;

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onSubmit(formData);
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs">
      <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl animate-scaleUp">
        <div className="flex items-center justify-between border-b border-slate-100 pb-4">
          <div className="flex items-center gap-2">
            <Layers className="h-5 w-5 text-indigo-600" />
            <h3 className="text-lg font-bold text-slate-800">
              {levelToEdit ? 'កែប្រែកម្រិតសិក្សា (Edit Level)' : 'បង្កើតកម្រិតសិក្សាថ្មី (New Level)'}
            </h3>
          </div>
          <button
            onClick={onClose}
            className="rounded-lg p-1.5 text-slate-400 hover:bg-slate-100 hover:text-slate-600"
          >
            <X className="h-5 w-5" />
          </button>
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
              ឈ្មោះកម្រិតសិក្សា (ខ្មែរ) <span className="text-rose-500">*</span>
            </label>
            <input
              type="text"
              value={formData.nameKm}
              onChange={(e) => setFormData({ ...formData, nameKm: e.target.value })}
              required
              placeholder="ឧ. បឋមសិក្សា"
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
            />
          </div>

          <div>
            <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
              ឈ្មោះកម្រិតសិក្សា (English)
            </label>
            <input
              type="text"
              value={formData.nameEn}
              onChange={(e) => setFormData({ ...formData, nameEn: e.target.value })}
              placeholder="Primary School"
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
            />
          </div>

          <div>
            <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
              លេខរៀងលំដាប់លំដោយ (Sort Order) <span className="text-rose-500">*</span>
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
              {isLoading ? 'កំពុងរក្សាទុក...' : levelToEdit ? 'កែប្រែ' : 'បង្កើតកម្រិត'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
