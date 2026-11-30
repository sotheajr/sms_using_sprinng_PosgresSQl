import React, { useState, useEffect } from 'react';
import { TermDto, CreateTermRequest, UpdateTermRequest, AcademicYearDto } from '../../types';
import { X, Calendar, AlertCircle } from 'lucide-react';

interface TermModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSubmit: (data: CreateTermRequest | UpdateTermRequest) => void;
  isLoading: boolean;
  academicYear: AcademicYearDto;
  termToEdit?: TermDto | null;
  errorMessage?: string | null;
}

export const TermModal: React.FC<TermModalProps> = ({
  isOpen,
  onClose,
  onSubmit,
  isLoading,
  academicYear,
  termToEdit,
  errorMessage,
}) => {
  const [formData, setFormData] = useState({
    name: '',
    startDate: '',
    endDate: '',
    termOrder: 1,
  });

  useEffect(() => {
    if (termToEdit) {
      setFormData({
        name: termToEdit.name,
        startDate: termToEdit.startDate,
        endDate: termToEdit.endDate,
        termOrder: termToEdit.termOrder,
      });
    } else {
      const existingCount = academicYear.terms ? academicYear.terms.length : 0;
      setFormData({
        name: existingCount === 0 ? 'ឆមាសទី ១' : existingCount === 1 ? 'ឆមាសទី ២' : `ឆមាសទី ${existingCount + 1}`,
        startDate: academicYear.startDate,
        endDate: academicYear.endDate,
        termOrder: existingCount + 1,
      });
    }
  }, [termToEdit, academicYear, isOpen]);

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
            <Calendar className="h-5 w-5 text-indigo-600" />
            <h3 className="text-lg font-bold text-slate-800">
              {termToEdit ? 'កែប្រែឆមាសសិក្សា' : 'បន្ថែមឆមាសសិក្សាថ្មី'}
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
          ឆ្នាំសិក្សា៖ <span className="font-semibold text-slate-800">{academicYear.name}</span>
          <br />
          ចន្លោះកាលបរិច្ឆេទឆ្នាំ៖ {academicYear.startDate} ដល់ {academicYear.endDate}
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
              ឈ្មោះឆមាស <span className="text-rose-500">*</span>
            </label>
            <input
              type="text"
              value={formData.name}
              onChange={(e) => setFormData({ ...formData, name: e.target.value })}
              required
              placeholder="ឧ. ឆមាសទី ១"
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
                min={academicYear.startDate}
                max={academicYear.endDate}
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
                min={academicYear.startDate}
                max={academicYear.endDate}
                onChange={(e) => setFormData({ ...formData, endDate: e.target.value })}
                required
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
              លំដាប់ឆមាស (Term Order)
            </label>
            <input
              type="number"
              min={1}
              max={10}
              value={formData.termOrder}
              onChange={(e) => setFormData({ ...formData, termOrder: Number(e.target.value) })}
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
              {isLoading ? 'កំពុងរក្សាទុក...' : termToEdit ? 'កែប្រែ' : 'បន្ថែមឆមាស'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
