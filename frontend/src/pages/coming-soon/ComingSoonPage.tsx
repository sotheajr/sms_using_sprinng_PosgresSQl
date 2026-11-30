import React from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { Clock, ArrowLeft, ShieldCheck, Sparkles } from 'lucide-react';
import { MENU_CONFIG } from '../../config/menu.config';

export const ComingSoonPage: React.FC = () => {
  const location = useLocation();
  const navigate = useNavigate();

  // Find module info from menu config
  let currentModuleTitle = 'ម៉ូឌុលនេះ';
  for (const group of MENU_CONFIG) {
    const item = group.items.find((i) => i.route === location.pathname);
    if (item) {
      currentModuleTitle = item.labelKh;
      break;
    }
  }

  return (
    <div className="flex flex-col items-center justify-center min-h-[75vh] px-4 py-12 text-center animate-fadeIn">
      <div className="relative mb-6">
        <div className="w-20 h-20 rounded-2xl bg-indigo-50 border border-indigo-100 flex items-center justify-center text-indigo-600 shadow-sm mx-auto">
          <Clock className="w-10 h-10 animate-pulse" />
        </div>
        <div className="absolute -bottom-1 -right-1 bg-amber-400 text-amber-950 p-1.5 rounded-full shadow">
          <Sparkles className="w-4 h-4" />
        </div>
      </div>

      <span className="inline-flex items-center px-3 py-1 rounded-full text-xs font-semibold bg-indigo-50 text-indigo-700 border border-indigo-200/60 mb-3">
        ដំណាក់កាលអភិវឌ្ឍន៍ (Under Development)
      </span>

      <h1 className="text-2xl sm:text-3xl font-extrabold text-slate-800 tracking-tight mb-3">
        {currentModuleTitle}
      </h1>

      <p className="text-base text-slate-500 max-w-lg mb-8 leading-relaxed">
        ម៉ូឌុលនេះកំពុងស្ថិតក្នុងការសាងសង់តាមលំដាប់លំហូរអាជីវកម្ម (Business Flow) នៃប្រព័ន្ធគ្រប់គ្រងសាលារៀន។ ទិន្នន័យពិតប្រាកដនឹងត្រូវដាក់ឱ្យប្រើប្រាស់នៅជំហានបន្ទាប់។
      </p>

      <div className="bg-white border border-slate-200 rounded-xl p-5 max-w-md w-full shadow-sm text-left mb-8">
        <div className="flex items-center space-x-3 mb-3">
          <ShieldCheck className="w-5 h-5 text-emerald-500 shrink-0" />
          <h3 className="text-sm font-bold text-slate-700">ស្ថានភាពជំហានបច្ចុប្បន្ន (Step 1 of 16)</h3>
        </div>
        <p className="text-xs text-slate-500 leading-relaxed">
          ជំហានទី ១ បានបញ្ចប់៖ ស្ថាបត្យកម្ម Monorepo, ប្រព័ន្ធផ្ទៀងផ្ទាត់ JWT, Flyway V1, វិធានតឹងរ៉ឹង Oracle, និងម៉ូឌុល <strong className="text-indigo-600">គ្រប់គ្រងអ្នកប្រើប្រាស់ (User Management)</strong>។
        </p>
      </div>

      <div className="flex items-center space-x-4">
        <button
          onClick={() => navigate('/system/users')}
          className="inline-flex items-center px-4 py-2.5 rounded-lg bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-medium shadow-sm transition-all focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:ring-offset-2"
        >
          ទៅកាន់ទំព័រអ្នកប្រើប្រាស់
        </button>
        <button
          onClick={() => navigate(-1)}
          className="inline-flex items-center px-4 py-2.5 rounded-lg bg-white hover:bg-slate-50 border border-slate-200 text-slate-700 text-sm font-medium shadow-sm transition-all"
        >
          <ArrowLeft className="w-4 h-4 mr-2" />
          ថយក្រោយ
        </button>
      </div>
    </div>
  );
};
