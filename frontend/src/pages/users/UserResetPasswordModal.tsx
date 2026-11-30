import React, { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { X, Loader2, KeyRound, AlertCircle, CheckCircle2 } from 'lucide-react';
import { UserDto } from '../../types';
import { usersApi } from '../../api/users';

const resetSchema = z.object({
  newPassword: z.string().min(6, 'ពាក្យសម្ងាត់ត្រូវមានយ៉ាងតិច ៦ តួអក្សរ'),
  confirmPassword: z.string().min(1, 'សូមបញ្ជាក់ពាក្យសម្ងាត់ថ្មីម្តងទៀត'),
}).refine((data) => data.newPassword === data.confirmPassword, {
  message: 'ពាក្យសម្ងាត់ទាំងពីរមិនដូចគ្នាឡើយ',
  path: ['confirmPassword'],
});

type FormData = z.infer<typeof resetSchema>;

interface Props {
  isOpen: boolean;
  onClose: () => void;
  onSuccess: () => void;
  user: UserDto | null;
}

export const UserResetPasswordModal: React.FC<Props> = ({ isOpen, onClose, onSuccess, user }) => {
  const [apiError, setApiError] = useState<string | null>(null);
  const [successMsg, setSuccessMsg] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<FormData>({
    resolver: zodResolver(resetSchema),
  });

  const onSubmit = async (data: FormData) => {
    if (!user) return;
    setApiError(null);
    setSuccessMsg(null);
    try {
      await usersApi.resetPassword(user.id, data.newPassword);
      setSuccessMsg('បានប្តូរពាក្យសម្ងាត់ដោយជោគជ័យ!');
      setTimeout(() => {
        reset();
        onSuccess();
      }, 1000);
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'response' in err) {
        const axErr = err as { response?: { data?: { messageKh?: string } } };
        setApiError(axErr.response?.data?.messageKh || 'មានបញ្ហាក្នុងការប្តូរពាក្យសម្ងាត់');
      } else {
        setApiError('មានបញ្ហាក្នុងការភ្ជាប់ទៅកាន់ Server');
      }
    }
  };

  if (!isOpen || !user) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-950/60 backdrop-blur-xs">
      <div className="relative w-full max-w-md bg-white rounded-2xl shadow-2xl border border-slate-200 overflow-hidden animate-scaleIn">
        {/* Modal Header */}
        <div className="flex items-center justify-between px-6 py-4 border-b border-slate-100 bg-slate-50/50">
          <div className="flex items-center space-x-2.5">
            <div className="w-8 h-8 rounded-lg bg-amber-50 text-amber-600 flex items-center justify-center">
              <KeyRound className="w-4 h-4" />
            </div>
            <div>
              <h2 className="text-base font-bold text-slate-800">កំណត់ពាក្យសម្ងាត់ឡើងវិញ</h2>
              <p className="text-xs text-slate-500">
                សម្រាប់គណនី: <span className="font-mono text-indigo-600 font-semibold">{user.username}</span>
              </p>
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

          {successMsg && (
            <div className="flex items-center space-x-2.5 p-3 rounded-xl bg-emerald-50 border border-emerald-200 text-emerald-700 text-xs">
              <CheckCircle2 className="w-4 h-4 shrink-0" />
              <span>{successMsg}</span>
            </div>
          )}

          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">
              ពាក្យសម្ងាត់ថ្មី (New Password) *
            </label>
            <input
              type="password"
              {...register('newPassword')}
              placeholder="យ៉ាងហោចណាស់ ៦ តួអក្សរ"
              className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-lg text-xs focus:ring-2 focus:ring-indigo-500 focus:bg-white focus:outline-none"
            />
            {errors.newPassword && (
              <p className="text-[11px] text-rose-500 mt-1">{errors.newPassword.message}</p>
            )}
          </div>

          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">
              បញ្ជាក់ពាក្យសម្ងាត់ថ្មី (Confirm Password) *
            </label>
            <input
              type="password"
              {...register('confirmPassword')}
              placeholder="បញ្ចូលពាក្យសម្ងាត់ថ្មីម្តងទៀត"
              className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-lg text-xs focus:ring-2 focus:ring-indigo-500 focus:bg-white focus:outline-none"
            />
            {errors.confirmPassword && (
              <p className="text-[11px] text-rose-500 mt-1">{errors.confirmPassword.message}</p>
            )}
          </div>

          <div className="p-3 rounded-xl bg-slate-50 border border-slate-200/80 text-[11px] text-slate-500 leading-relaxed">
            ចំណាំ៖ ការកំណត់ពាក្យសម្ងាត់ថ្មីនឹងដោះសោរគណនីនេះជាស្វ័យប្រវត្តិ ប្រសិនបើគណនីធ្លាប់ត្រូវបានចាក់សោរពីមុន។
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
                <span>ប្តូរពាក្យសម្ងាត់</span>
              )}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
