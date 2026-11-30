import React, { useState, useEffect } from 'react';
import { AcademicYearDto, CreateAcademicYearRequest, UpdateAcademicYearRequest } from '../../types';
import { X, CalendarDays, AlertCircle } from 'lucide-react';

interface AcademicYearModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSubmit: (data: CreateAcademicYearRequest | UpdateAcademicYearRequest) => void;
  isLoading: boolean;
  yearToEdit?: AcademicYearDto | null;
  errorMessage?: string | null;
}

export const AcademicYearModal: React.FC<AcademicYearModalProps> = ({
  isOpen,
  onClose,
  onSubmit,
  isLoading,
  yearToEdit,
  errorMessage,
}) => {
  const [formData, setFormData] = useState({
    name: '',
    startDate: '',
    endDate: '',
    isCurrent: 0,
  });

  useEffect(() => {
    if (yearToEdit) {
      setFormData({
        name: yearToEdit.name,
        startDate: yearToEdit.startDate,
        endDate: yearToEdit.endDate,
        isCurrent: yearToEdit.isCurrent,
      });
    } else {
      setFormData({
        name: '',
        startDate: '',
        endDate: '',
        isCurrent: 0,
      });
    }
  }, [yearToEdit, isOpen]);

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
            <CalendarDays className="h-5 w-5 text-indigo-600" />
            <h3 className="text-lg font-bold text-slate-800">
              {yearToEdit ? 'កែប្រែឆ្នាំសិក្សា (Edit Academic Year)' : 'បង្កើតឆ្នាំសិក្សាថ្មី (New Academic Year)'}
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
              ឈ្មោះឆ្នាំសិក្សា <span className="text-rose-500">*</span>
            </label>
            <input
              type="text"
              value={formData.name}
              onChange={(e) => setFormData({ ...formData, name: e.target.value })}
              required
              placeholder="ឧ. ឆ្នាំសិក្សា ២០២៦-២០២៧"
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
            />
          </div>

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                កាលបរិច្ឆេទចាប់ផ្តើម <span className="text-rose-500">*</span>
              </label>
              <input
                type="date"
                value={formData.startDate}
                onChange={(e) => setFormData({ ...formData, startDate: e.target.value })}
                required
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                កាលបរិច្ឆេទបញ្ចប់ <span className="text-rose-500">*</span>
              </label>
              <input
                type="date"
                value={formData.endDate}
                onChange={(e) => setFormData({ ...formData, endDate: e.target.value })}
                required
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
              />
            </div>
          </div>

          <div className="pt-2">
            <label className="flex items-center gap-2 cursor-pointer">
              <input
                type="checkbox"
                checked={formData.isCurrent === 1}
                onChange={(e) => setFormData({ ...formData, isCurrent: e.target.checked ? 1 : 0 })}
                className="h-4 w-4 rounded-sm border-slate-300 text-indigo-600 focus:ring-indigo-500"
              />
              <span className="text-sm font-medium text-slate-700">
                កំណត់ជាឆ្នាំសិក្សាបច្ចុប្បន្ន (Current Year)
              </span>
            </label>
            <p className="mt-1 text-xs text-slate-400 pl-6">
              ប្រសិនបើធីក ប្រព័ន្ធនឹងកំណត់ឆ្នាំនេះជាឆ្នាំបច្ចុប្បន្ន ហើយដោះលែងឆ្នាំចាស់ដោយស្វ័យប្រវត្តិ។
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
              {isLoading ? 'កំពុងរក្សាទុក...' : yearToEdit ? 'កែប្រែ' : 'បង្កើតឆ្នាំសិក្សា'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
