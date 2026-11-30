import React, { useState, useEffect } from 'react';
import { StaffDto, CreateStaffRequest, UpdateStaffRequest, BranchDto } from '../../types';
import { X, UserCheck, AlertCircle } from 'lucide-react';

interface StaffModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSubmit: (data: CreateStaffRequest | UpdateStaffRequest) => void;
  isLoading: boolean;
  staffToEdit?: StaffDto | null;
  branches: BranchDto[];
  errorMessage?: string | null;
}

export const StaffModal: React.FC<StaffModalProps> = ({
  isOpen,
  onClose,
  onSubmit,
  isLoading,
  staffToEdit,
  branches,
  errorMessage,
}) => {
  const [formData, setFormData] = useState({
    code: '',
    nameKm: '',
    nameEn: '',
    gender: 'MALE',
    dob: '',
    phone: '',
    email: '',
    position: 'TEACHER',
    department: 'បឋមសិក្សា',
    hireDate: new Date().toISOString().split('T')[0],
    status: 'ACTIVE',
    branchId: 1,
  });

  useEffect(() => {
    if (staffToEdit) {
      setFormData({
        code: staffToEdit.code,
        nameKm: staffToEdit.nameKm,
        nameEn: staffToEdit.nameEn || '',
        gender: staffToEdit.gender,
        dob: staffToEdit.dob || '',
        phone: staffToEdit.phone,
        email: staffToEdit.email || '',
        position: staffToEdit.position,
        department: staffToEdit.department || '',
        hireDate: staffToEdit.hireDate,
        status: staffToEdit.status,
        branchId: staffToEdit.branchId,
      });
    } else {
      setFormData({
        code: '',
        nameKm: '',
        nameEn: '',
        gender: 'MALE',
        dob: '',
        phone: '',
        email: '',
        position: 'TEACHER',
        department: 'បឋមសិក្សា',
        hireDate: new Date().toISOString().split('T')[0],
        status: 'ACTIVE',
        branchId: branches.length > 0 ? branches[0].id : 1,
      });
    }
  }, [staffToEdit, branches, isOpen]);

  if (!isOpen) return null;

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onSubmit(formData);
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs">
      <div className="w-full max-w-2xl max-h-[90vh] overflow-y-auto rounded-2xl bg-white p-6 shadow-xl animate-scaleUp">
        <div className="flex items-center justify-between border-b border-slate-100 pb-4">
          <div className="flex items-center gap-2">
            <UserCheck className="h-5 w-5 text-indigo-600" />
            <h3 className="text-lg font-bold text-slate-800">
              {staffToEdit ? 'កែប្រែព័ត៌មានបុគ្គលិក / គ្រូ' : 'បង្កើតបុគ្គលិក / គ្រូបង្រៀនថ្មី'}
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
                កូដសម្គាល់បុគ្គលិក {staffToEdit ? '' : '(ទុកទទេបើចង់ Auto)'}
              </label>
              <input
                type="text"
                value={formData.code}
                disabled={!!staffToEdit}
                onChange={(e) => setFormData({ ...formData, code: e.target.value.toUpperCase() })}
                placeholder="ឧ. STF-2026-0002"
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 disabled:bg-slate-100 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                ឈ្មោះជាភាសាខ្មែរ <span className="text-rose-500">*</span>
              </label>
              <input
                type="text"
                value={formData.nameKm}
                onChange={(e) => setFormData({ ...formData, nameKm: e.target.value })}
                required
                placeholder="ឧ. សុខ ចិន្តា"
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
              />
            </div>
          </div>

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                ឈ្មោះជាភាសាអង់គ្លេស
              </label>
              <input
                type="text"
                value={formData.nameEn}
                onChange={(e) => setFormData({ ...formData, nameEn: e.target.value })}
                placeholder="Sok Chenda"
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                ភេទ <span className="text-rose-500">*</span>
              </label>
              <select
                value={formData.gender}
                onChange={(e) => setFormData({ ...formData, gender: e.target.value })}
                required
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
              >
                <option value="MALE">ប្រុស (Male)</option>
                <option value="FEMALE">ស្រី (Female)</option>
              </select>
            </div>
          </div>

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                លេខទូរស័ព្ទទំនាក់ទំនង <span className="text-rose-500">*</span>
              </label>
              <input
                type="text"
                value={formData.phone}
                onChange={(e) => setFormData({ ...formData, phone: e.target.value })}
                required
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
                placeholder="chenda@school.edu.kh"
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
              />
            </div>
          </div>

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                មុខតំណែង (Position) <span className="text-rose-500">*</span>
              </label>
              <select
                value={formData.position}
                onChange={(e) => setFormData({ ...formData, position: e.target.value })}
                required
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
              >
                <option value="TEACHER">គ្រូបង្រៀន (Teacher)</option>
                <option value="HEAD_TEACHER">ប្រធានផ្នែកបង្រៀន (Head Teacher)</option>
                <option value="ACADEMIC_ADMIN">រដ្ឋបាលសិក្សា (Academic Admin)</option>
                <option value="HR_OFFICER">មន្ត្រីបុគ្គលិក (HR Officer)</option>
                <option value="ACCOUNTANT">គណនេយ្យករ (Accountant)</option>
                <option value="CASHIER">បេឡាធិការ (Cashier)</option>
                <option value="LIBRARIAN">បណ្ណារក្ស (Librarian)</option>
                <option value="IT_LAB_MANAGER">អ្នកគ្រប់គ្រងបន្ទប់កុំព្យូទ័រ (IT Lab Manager)</option>
                <option value="STAFF">បុគ្គលិកទូទៅ (General Staff)</option>
              </select>
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                ផ្នែក / ដេប៉ាតឺម៉ង់ (Department)
              </label>
              <input
                type="text"
                value={formData.department}
                onChange={(e) => setFormData({ ...formData, department: e.target.value })}
                placeholder="ឧ. បឋមសិក្សា, មធ្យមសិក្សា..."
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
              />
            </div>
          </div>

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                ថ្ងៃខែឆ្នាំកំណើត
              </label>
              <input
                type="date"
                value={formData.dob}
                onChange={(e) => setFormData({ ...formData, dob: e.target.value })}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                ថ្ងៃចូលធ្វើការ <span className="text-rose-500">*</span>
              </label>
              <input
                type="date"
                value={formData.hireDate}
                onChange={(e) => setFormData({ ...formData, hireDate: e.target.value })}
                required
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                សាខាបម្រើការងារ
              </label>
              <select
                value={formData.branchId}
                onChange={(e) => setFormData({ ...formData, branchId: Number(e.target.value) })}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
              >
                {branches.map((b) => (
                  <option key={b.id} value={b.id}>
                    {b.nameKm}
                  </option>
                ))}
              </select>
            </div>
          </div>

          {staffToEdit && (
            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase mb-1">
                ស្ថានភាពការងារ (Status)
              </label>
              <select
                value={formData.status}
                onChange={(e) => setFormData({ ...formData, status: e.target.value })}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
              >
                <option value="ACTIVE">កំពុងបម្រើការងារ (Active)</option>
                <option value="INACTIVE">ផ្អាកការងារ (Inactive)</option>
                <option value="ON_LEAVE">សម្រាកលំហែ (On Leave)</option>
                <option value="RESIGNED">លាឈប់ (Resigned)</option>
              </select>
            </div>
          )}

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
              className="rounded-lg bg-indigo-600 px-5 py-2 text-sm font-medium text-white hover:bg-indigo-700 focus:outline-hidden focus:ring-2 focus:ring-indigo-500 disabled:opacity-50"
            >
              {isLoading ? 'កំពុងរក្សាទុក...' : staffToEdit ? 'កែប្រែ' : 'បង្កើតបុគ្គលិក'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
