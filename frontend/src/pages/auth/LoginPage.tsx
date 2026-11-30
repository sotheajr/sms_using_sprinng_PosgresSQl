import React, { useState } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { School, Lock, User, AlertCircle, ShieldAlert, Sparkles, Loader2 } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';

const loginSchema = z.object({
  username: z.string().min(1, 'សូមបញ្ចូលឈ្មោះគណនី (Username)'),
  password: z.string().min(1, 'សូមបញ្ចូលពាក្យសម្ងាត់ (Password)'),
});

type LoginFormData = z.infer<typeof loginSchema>;

export const LoginPage: React.FC = () => {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [isLocked, setIsLocked] = useState(false);

  const from = (location.state as { from?: { pathname: string } })?.from?.pathname || '/dashboard';

  const {
    register,
    handleSubmit,
    setValue,
    formState: { errors, isSubmitting },
  } = useForm<LoginFormData>({
    resolver: zodResolver(loginSchema),
    defaultValues: {
      username: '',
      password: '',
    },
  });

  const onSubmit = async (data: LoginFormData) => {
    setErrorMessage(null);
    setIsLocked(false);
    try {
      await login(data.username, data.password);
      navigate(from, { replace: true });
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'response' in err) {
        const axErr = err as { response?: { status?: number; data?: { messageKh?: string } } };
        const msg = axErr.response?.data?.messageKh || 'ឈ្មោះអ្នកប្រើប្រាស់ ឬពាក្យសម្ងាត់មិនត្រឹមត្រូវឡើយ';
        setErrorMessage(msg);
        if (axErr.response?.status === 423) {
          setIsLocked(true);
        }
      } else if (err instanceof Error) {
        setErrorMessage(err.message);
      } else {
        setErrorMessage('មានបញ្ហាក្នុងការភ្ជាប់ទៅកាន់ Server សូមព្យាយាមម្តងទៀត');
      }
    }
  };

  const fillQuickAccount = (user: string, pass: string) => {
    setValue('username', user);
    setValue('password', pass);
  };

  return (
    <div className="min-h-screen bg-[#090f21] flex flex-col justify-center items-center p-4 sm:p-6 relative overflow-hidden">
      {/* Background glow effects */}
      <div className="absolute top-1/4 left-1/2 -translate-x-1/2 -translate-y-1/2 w-96 h-96 bg-indigo-600/20 rounded-full blur-3xl pointer-events-none"></div>
      <div className="absolute bottom-10 right-10 w-80 h-80 bg-blue-600/10 rounded-full blur-2xl pointer-events-none"></div>

      {/* Main Login Card */}
      <div className="relative w-full max-w-md bg-slate-900/90 border border-slate-800 rounded-2xl p-6 sm:p-8 shadow-2xl backdrop-blur-xl">
        {/* Brand Header */}
        <div className="flex flex-col items-center text-center mb-8">
          <div className="w-14 h-14 rounded-2xl bg-gradient-to-tr from-indigo-600 to-indigo-400 flex items-center justify-center text-white shadow-lg shadow-indigo-600/30 mb-4">
            <School className="w-8 h-8" />
          </div>
          <h1 className="text-xl sm:text-2xl font-extrabold text-white tracking-tight">
            ប្រព័ន្ធគ្រប់គ្រងសាលារៀន
          </h1>
          <p className="text-xs text-indigo-400 mt-1 uppercase tracking-wider font-semibold">
            School Management System (Khmer UI)
          </p>
        </div>

        {/* Error Alert Box */}
        {errorMessage && (
          <div
            className={`flex items-start space-x-3 p-3.5 rounded-xl text-xs mb-6 border animate-shake ${
              isLocked
                ? 'bg-amber-500/10 border-amber-500/30 text-amber-200'
                : 'bg-rose-500/10 border-rose-500/30 text-rose-200'
            }`}
          >
            {isLocked ? (
              <ShieldAlert className="w-5 h-5 text-amber-400 shrink-0 mt-0.5" />
            ) : (
              <AlertCircle className="w-5 h-5 text-rose-400 shrink-0 mt-0.5" />
            )}
            <div className="flex-1 leading-relaxed">{errorMessage}</div>
          </div>
        )}

        {/* Form */}
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
          {/* Username */}
          <div>
            <label className="block text-xs font-semibold text-slate-300 mb-1.5">
              ឈ្មោះគណនី (Username)
            </label>
            <div className="relative">
              <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none text-slate-500">
                <User className="w-4 h-4" />
              </div>
              <input
                type="text"
                {...register('username')}
                placeholder="ឧទាហរណ៍: developer"
                className={`w-full pl-9 pr-4 py-2.5 bg-slate-800/80 border ${
                  errors.username ? 'border-rose-500' : 'border-slate-700'
                } rounded-xl text-sm text-white placeholder-slate-500 focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-transparent transition-all`}
              />
            </div>
            {errors.username && (
              <p className="text-xs text-rose-400 mt-1.5">{errors.username.message}</p>
            )}
          </div>

          {/* Password */}
          <div>
            <label className="block text-xs font-semibold text-slate-300 mb-1.5">
              ពាក្យសម្ងាត់ (Password)
            </label>
            <div className="relative">
              <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none text-slate-500">
                <Lock className="w-4 h-4" />
              </div>
              <input
                type="password"
                {...register('password')}
                placeholder="បញ្ចូលពាក្យសម្ងាត់"
                className={`w-full pl-9 pr-4 py-2.5 bg-slate-800/80 border ${
                  errors.password ? 'border-rose-500' : 'border-slate-700'
                } rounded-xl text-sm text-white placeholder-slate-500 focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-transparent transition-all`}
              />
            </div>
            {errors.password && (
              <p className="text-xs text-rose-400 mt-1.5">{errors.password.message}</p>
            )}
          </div>

          {/* Submit Button */}
          <button
            type="submit"
            disabled={isSubmitting}
            className="w-full mt-2 py-3 px-4 rounded-xl bg-indigo-600 hover:bg-indigo-500 active:bg-indigo-700 text-white font-semibold text-sm shadow-lg shadow-indigo-600/30 transition-all flex items-center justify-center space-x-2 disabled:opacity-50 disabled:cursor-not-allowed"
          >
            {isSubmitting ? (
              <>
                <Loader2 className="w-4 h-4 animate-spin" />
                <span>កំពុងផ្ទៀងផ្ទាត់...</span>
              </>
            ) : (
              <span>ចូលប្រើប្រាស់ប្រព័ន្ធ</span>
            )}
          </button>
        </form>

        {/* Quick Seed Accounts Helper for Testing */}
        <div className="mt-8 pt-5 border-t border-slate-800">
          <p className="text-[11px] font-semibold text-slate-400 uppercase tracking-wider mb-2.5 flex items-center">
            <Sparkles className="w-3 h-3 text-amber-400 mr-1.5" />
            គណនីសាកល្បងដំបូង (Seed Accounts):
          </p>
          <div className="grid grid-cols-2 gap-2 text-xs">
            <button
              type="button"
              onClick={() => fillQuickAccount('developer', 'Developer@123')}
              className="p-2.5 rounded-lg bg-slate-800/70 hover:bg-slate-800 border border-slate-700/60 text-left transition-colors group"
            >
              <div className="font-bold text-indigo-400 group-hover:text-indigo-300">DEVELOPER</div>
              <div className="text-[11px] text-slate-400 mt-0.5">developer</div>
            </button>
            <button
              type="button"
              onClick={() => fillQuickAccount('director', 'Director@123')}
              className="p-2.5 rounded-lg bg-slate-800/70 hover:bg-slate-800 border border-slate-700/60 text-left transition-colors group"
            >
              <div className="font-bold text-emerald-400 group-hover:text-emerald-300">DIRECTOR</div>
              <div className="text-[11px] text-slate-400 mt-0.5">director</div>
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};
