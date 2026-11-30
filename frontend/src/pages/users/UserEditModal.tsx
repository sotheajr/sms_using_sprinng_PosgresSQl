import React, { useState, useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { X, Loader2, Edit3, AlertCircle } from 'lucide-react';
import { RoleDto, RoleCode, UserDto } from '../../types';
import { usersApi } from '../../api/users';

const editUserSchema = z.object({
  fullNameKh: z.string().min(1, 'សូមបញ្ចូលឈ្មោះពេញជាភាសាខ្មែរ'),
  fullNameEn: z.string().optional(),
  email: z.string().email('ទម្រង់អ៊ីមែលមិនត្រឹមត្រូវ').or(z.literal('')).optional(),
  phoneNumber: z.string().optional(),
  branchId: z.number().optional(),
  roleCodes: z.array(z.string()).min(1, 'សូមជ្រើសរើសតួនាទីយ៉ាងហោចណាស់មួយ'),
});

type FormData = z.infer<typeof editUserSchema>;

interface Props {
  isOpen: boolean;
  onClose: () => void;
  onSuccess: () => void;
  user: UserDto | null;
  roles: RoleDto[];
}

export const UserEditModal: React.FC<Props> = ({ isOpen, onClose, onSuccess, user, roles }) => {
  const [apiError, setApiError] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    setValue,
    watch,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<FormData>({
    resolver: zodResolver(editUserSchema),
  });

  useEffect(() => {
    if (user) {
      reset({
        fullNameKh: user.fullNameKh || '',
        fullNameEn: user.fullNameEn || '',
        email: user.email || '',
        phoneNumber: user.phoneNumber || '',
        branchId: user.branchId || 1,
        roleCodes: user.roles?.map((r) => r.code) || ['TEACHER'],
      });
    }
  }, [user, reset]);

  const selectedRoles = watch('roleCodes') || [];

  const handleRoleToggle = (code: string) => {
    if (selectedRoles.includes(code)) {
      if (selectedRoles.length > 1) {
        setValue(
          'roleCodes',
          selectedRoles.filter((r) => r !== code)
        );
      }
    } else {
      setValue('roleCodes', [...selectedRoles, code]);
    }
  };

  const onSubmit = async (data: FormData) => {
    if (!user) return;
    setApiError(null);
    try {
      await usersApi.updateUser(user.id, {
        fullNameKh: data.fullNameKh,
        fullNameEn: data.fullNameEn || undefined,
        email: data.email || undefined,
        phoneNumber: data.phoneNumber || undefined,
        branchId: data.branchId,
        roleCodes: data.roleCodes as RoleCode[],
      });
      onSuccess();
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'response' in err) {
        const axErr = err as { response?: { data?: { messageKh?: string } } };
        setApiError(axErr.response?.data?.messageKh || 'មានបញ្ហាក្នុងការកែប្រែព័ត៌មាន');
      } else {
        setApiError('មានបញ្ហាក្នុងការភ្ជាប់ទៅកាន់ Server');
      }
    }
  };

  if (!isOpen || !user) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-950/60 backdrop-blur-xs">
      <div className="relative w-full max-w-xl bg-white rounded-2xl shadow-2xl border border-slate-200 overflow-hidden animate-scaleIn">
        {/* Modal Header */}
        <div className="flex items-center justify-between px-6 py-4 border-b border-slate-100 bg-slate-50/50">
          <div className="flex items-center space-x-2.5">
            <div className="w-8 h-8 rounded-lg bg-indigo-50 text-indigo-600 flex items-center justify-center">
              <Edit3 className="w-4 h-4" />
            </div>
            <div>
              <h2 className="text-base font-bold text-slate-800">
                កែប្រែគណនី: <span className="text-indigo-600 font-mono">{user.username}</span>
              </h2>
              <p className="text-xs text-slate-500">កែប្រែព័ត៌មានផ្ទាល់ខ្លួន និងតួនាទី</p>
            </div>
          </div>
          <button
            onClick={onClose}
            className="p-1.5 rounded-lg text-slate-400 hover:text-slate-600 hover:bg-slate-100 transition-colors"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Modal Body */}
        <form onSubmit={handleSubmit(onSubmit)} className="p-6 space-y-4">
          {apiError && (
            <div className="flex items-center space-x-2.5 p-3 rounded-xl bg-rose-50 border border-rose-200 text-rose-700 text-xs">
              <AlertCircle className="w-4 h-4 shrink-0" />
              <span>{apiError}</span>
            </div>
          )}

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            {/* Full Name Khmer */}
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">
                ឈ្មោះពេញជាភាសាខ្មែរ *
              </label>
              <input
                type="text"
                {...register('fullNameKh')}
                placeholder="ឧ. សុខ សុធា"
                className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-lg text-xs focus:ring-2 focus:ring-indigo-500 focus:bg-white focus:outline-none"
              />
              {errors.fullNameKh && (
                <p className="text-[11px] text-rose-500 mt-1">{errors.fullNameKh.message}</p>
              )}
            </div>

            {/* Full Name English */}
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">
                ឈ្មោះជាភាសាអង់គ្លេស (English Name)
              </label>
              <input
                type="text"
                {...register('fullNameEn')}
                placeholder="ឧ. Sok Sothea"
                className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-lg text-xs focus:ring-2 focus:ring-indigo-500 focus:bg-white focus:outline-none"
              />
            </div>

            {/* Email */}
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">
                អ៊ីមែល (Email)
              </label>
              <input
                type="email"
                {...register('email')}
                placeholder="ឧ. sothea@school.com"
                className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-lg text-xs focus:ring-2 focus:ring-indigo-500 focus:bg-white focus:outline-none"
              />
              {errors.email && (
                <p className="text-[11px] text-rose-500 mt-1">{errors.email.message}</p>
              )}
            </div>

            {/* Phone */}
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">
                លេខទូរស័ព្ទ (Phone Number)
              </label>
              <input
                type="text"
                {...register('phoneNumber')}
                placeholder="ឧ. 012 345 678"
                className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-lg text-xs focus:ring-2 focus:ring-indigo-500 focus:bg-white focus:outline-none"
              />
            </div>
          </div>

          {/* Role Assignment */}
          <div className="pt-2">
            <label className="block text-xs font-semibold text-slate-700 mb-2">
              កំណត់តួនាទី (Assign Roles) *
            </label>
            <div className="grid grid-cols-2 sm:grid-cols-3 gap-2">
              {roles.map((role) => {
                const isChecked = selectedRoles.includes(role.code);
                return (
                  <button
                    key={role.code}
                    type="button"
                    onClick={() => handleRoleToggle(role.code)}
                    className={`p-2 rounded-lg border text-left transition-all ${
                      isChecked
                        ? 'bg-indigo-50 border-indigo-300 text-indigo-900 ring-1 ring-indigo-500'
                        : 'bg-white border-slate-200 text-slate-600 hover:bg-slate-50'
                    }`}
                  >
                    <div className="text-xs font-bold truncate">{role.nameKh}</div>
                    <div className="text-[10px] text-slate-400 truncate">{role.code}</div>
                  </button>
                );
              })}
            </div>
            {errors.roleCodes && (
              <p className="text-[11px] text-rose-500 mt-1.5">{errors.roleCodes.message}</p>
            )}
          </div>

          {/* Actions */}
          <div className="flex items-center justify-end space-x-3 pt-4 border-t border-slate-100">
            <button
              type="button"
              onClick={onClose}
              className="px-4 py-2 rounded-lg text-xs font-medium text-slate-600 hover:bg-slate-100 transition-colors"
            >
              បោះបង់
            </button>
            <button
              type="submit"
              disabled={isSubmitting}
              className="px-4 py-2 rounded-lg bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-semibold shadow-sm transition-all flex items-center space-x-1.5 disabled:opacity-50"
            >
              {isSubmitting ? (
                <>
                  <Loader2 className="w-3.5 h-3.5 animate-spin" />
                  <span>កំពុងរក្សាទុក...</span>
                </>
              ) : (
                <span>រក្សាទុកការកែប្រែ</span>
              )}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
