import React, { useState, useEffect } from 'react';
import { BranchDto, CreateBranchRequest, UpdateBranchRequest } from '../../types';
import { X, Building, AlertCircle } from 'lucide-react';

interface BranchModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSubmit: (data: CreateBranchRequest | UpdateBranchRequest) => void;
  isLoading: boolean;
  branchToEdit?: BranchDto | null;
  errorMessage?: string | null;
}

export const BranchModal: React.FC<BranchModalProps> = ({
  isOpen,
  onClose,
  onSubmit,
  isLoading,
  branchToEdit,
  errorMessage,
}) => {
  const [formData, setFormData] = useState({
    nameKm: '',
    nameEn: '',
    code: '',
    address: '',
    phone: '',
    email: '',
    isActive: 1,
    isMain: 0,
  });

  useEffect(() => {
    if (branchToEdit) {
      setFormData({
        nameKm: branchToEdit.nameKm,
        nameEn: branchToEdit.nameEn || '',
        code: branchToEdit.code,
        address: branchToEdit.address || '',
        phone: branchToEdit.phone || '',
        email: branchToEdit.email || '',
        isActive: branchToEdit.isActive,
        isMain: branchToEdit.isMain,
      });
    } else {
      setFormData({
        nameKm: '',
        nameEn: '',
        code: '',
        address: '',
        phone: '',
        email: '',
        isActive: 1,
        isMain: 0,
      });
    }
  }, [branchToEdit, isOpen]);

  if (!isOpen) return null;

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onSubmit(formData);
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs">
      <div className="w-full max-w-lg rounded-2xl bg-white p-6 shadow-xl animate-scaleUp">
        <div className="flex items-center justify-between border-b border-slate-100 pb-4">
          <div className="flex items-center gap-2">
            <Building className="h-5 w-5 text-indigo-600" />
            <h3 className="text-lg font-bold text-slate-800">
              {branchToEdit ? 'កែប្រែព័ត៌មានសាខា (Edit Branch)' : 'បង្កើតសាខាថ្មី (New Branch)'}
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
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                កូដសាខា (Code) <span className="text-rose-500">*</span>
              </label>
              <input
                type="text"
                value={formData.code}
                onChange={(e) => setFormData({ ...formData, code: e.target.value.toUpperCase() })}
                required
                placeholder="BR-001"
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 uppercase focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                ឈ្មោះសាខា (ខ្មែរ) <span className="text-rose-500">*</span>
              </label>
              <input
                type="text"
                value={formData.nameKm}
                onChange={(e) => setFormData({ ...formData, nameKm: e.target.value })}
                required
                placeholder="សាខាទី ១ - ទីស្នាក់ការកណ្តាល"
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
              ឈ្មោះសាខា (English)
            </label>
            <input
              type="text"
              value={formData.nameEn}
              onChange={(e) => setFormData({ ...formData, nameEn: e.target.value })}
              placeholder="Branch 1 - Headquarter"
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
            />
          </div>

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                លេខទូរស័ព្ទ
              </label>
              <input
                type="text"
                value={formData.phone}
                onChange={(e) => setFormData({ ...formData, phone: e.target.value })}
                placeholder="012 345 678"
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                អ៊ីមែល
              </label>
              <input
                type="email"
                value={formData.email}
                onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                placeholder="contact@school.edu.kh"
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
              អាសយដ្ឋាន
            </label>
            <textarea
              rows={2}
              value={formData.address}
              onChange={(e) => setFormData({ ...formData, address: e.target.value })}
              placeholder="រាជធានីភ្នំពេញ ព្រះរាជាណាចក្រកម្ពុជា"
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
            />
          </div>

          <div className="flex items-center gap-6 pt-2">
            <label className="flex items-center gap-2 cursor-pointer">
              <input
                type="checkbox"
                checked={formData.isActive === 1}
                onChange={(e) => setFormData({ ...formData, isActive: e.target.checked ? 1 : 0 })}
                className="h-4 w-4 rounded-sm border-slate-300 text-indigo-600 focus:ring-indigo-500"
              />
              <span className="text-sm font-medium text-slate-700">បើកដំណើរការ (Active)</span>
            </label>

            <label className="flex items-center gap-2 cursor-pointer">
              <input
                type="checkbox"
                checked={formData.isMain === 1}
                onChange={(e) => setFormData({ ...formData, isMain: e.target.checked ? 1 : 0 })}
                className="h-4 w-4 rounded-sm border-slate-300 text-indigo-600 focus:ring-indigo-500"
              />
              <span className="text-sm font-medium text-slate-700">ទីស្នាក់ការកណ្តាល (Main Branch)</span>
            </label>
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
              {isLoading ? 'កំពុងរក្សាទុក...' : branchToEdit ? 'កែប្រែ' : 'បង្កើតសាខា'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
