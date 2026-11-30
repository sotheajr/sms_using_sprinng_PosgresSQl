import React from 'react';
import { Menu, Bell, Building, ShieldCheck } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';

export const Header: React.FC<{ onOpenSidebar: () => void }> = ({ onOpenSidebar }) => {
  const { user } = useAuth();

  // Format current date in Khmer
  const today = new Date();
  const dateStr = today.toLocaleDateString('km-KH', {
    weekday: 'long',
    year: 'numeric',
    month: 'long',
    day: 'numeric',
  });

  return (
    <header className="sticky top-0 z-30 h-16 bg-white/90 backdrop-blur-md border-b border-slate-200/80 px-4 sm:px-6 flex items-center justify-between">
      {/* Left: Mobile hamburger & Greeting */}
      <div className="flex items-center space-x-3">
        <button
          type="button"
          onClick={onOpenSidebar}
          className="p-2 rounded-lg text-slate-600 hover:text-slate-900 hover:bg-slate-100 lg:hidden focus:outline-none"
        >
          <Menu className="w-5 h-5" />
        </button>

        <div className="flex flex-col">
          <span className="text-xs text-slate-500 hidden sm:inline-block">{dateStr}</span>
          <h2 className="text-sm font-bold text-slate-800">
            សូមស្វាគមន៍, {user?.fullNameKh || user?.username} 👋
          </h2>
        </div>
      </div>

      {/* Right: Branch Info & System Status */}
      <div className="flex items-center space-x-3">
        {/* Branch Badge */}
        <div className="hidden sm:flex items-center space-x-1.5 px-3 py-1 rounded-full bg-slate-100 text-slate-700 text-xs font-medium border border-slate-200">
          <Building className="w-3.5 h-3.5 text-indigo-600" />
          <span>សាខាទី ១ (ទីស្នាក់ការកណ្តាល)</span>
        </div>

        {/* Status Indicator */}
        <div className="flex items-center space-x-1.5 px-2.5 py-1 rounded-full bg-emerald-50 text-emerald-700 text-xs font-semibold border border-emerald-200">
          <ShieldCheck className="w-3.5 h-3.5 text-emerald-600" />
          <span className="hidden md:inline">ប្រព័ន្ធដំណើរការធម្មតា</span>
        </div>

        {/* Notification Icon */}
        <button
          type="button"
          className="p-2 rounded-full text-slate-500 hover:text-slate-800 hover:bg-slate-100 relative transition-colors"
        >
          <Bell className="w-4 h-4" />
          <span className="absolute top-1.5 right-1.5 w-2 h-2 bg-indigo-600 rounded-full"></span>
        </button>
      </div>
    </header>
  );
};
