import React, { useState } from 'react';
import { NavLink } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import {
  Building2,
  LayoutDashboard,
  GraduationCap,
  Building,
  CalendarDays,
  Layers,
  School,
  BookOpen,
  DoorOpen,
  Clock,
  CheckSquare,
  Award,
  BookMarked,
  Medal,
  DollarSign,
  FileText,
  Receipt,
  TrendingUp,
  Users2,
  UserCheck,
  CalendarCheck,
  Briefcase,
  UserPlus,
  Library,
  Monitor,
  Package,
  Bus,
  ShieldAlert,
  UserCog,
  ScrollText,
  Settings,
  ChevronDown,
  ChevronRight,
  LogOut,
  UserCircle,
  LucideProps,
} from 'lucide-react';
import { MENU_CONFIG, MenuGroupConfig, MenuItemConfig } from '../../config/menu.config';
import { useAuth } from '../../context/AuthContext';
import { menuApi } from '../../api/menu';
import { DeveloperSupportCard } from './DeveloperSupportCard';

const iconMap: Record<string, React.FC<LucideProps>> = {
  Building2,
  LayoutDashboard,
  GraduationCap,
  Building,
  CalendarDays,
  Layers,
  School,
  BookOpen,
  DoorOpen,
  Clock,
  CheckSquare,
  Award,
  BookMarked,
  Medal,
  DollarSign,
  FileText,
  Receipt,
  TrendingUp,
  Users2,
  UserCheck,
  CalendarCheck,
  Briefcase,
  UserPlus,
  Library,
  Monitor,
  Package,
  Bus,
  ShieldAlert,
  UserCog,
  ScrollText,
  Settings,
};

const renderIcon = (name: string, className = 'w-4 h-4') => {
  const IconComponent = iconMap[name] || LayoutDashboard;
  return <IconComponent className={className} />;
};

export const Sidebar: React.FC<{ isOpen: boolean; onClose: () => void }> = ({ isOpen, onClose }) => {
  const { user, logout, hasAnyRole } = useAuth();

  // Query menu counts from backend
  const { data: countData } = useQuery({
    queryKey: ['menuCounts'],
    queryFn: menuApi.getCounts,
    refetchInterval: 30000,
  });

  const counts = countData?.data || {};

  // State for collapsible groups (default expand all or first few)
  const [collapsedGroups, setCollapsedGroups] = useState<Record<string, boolean>>({
    institution_overview: false,
    classroom_admin: false,
    accounting_finance: true,
    admin_hr: true,
    school_admin_tasks: true,
    account_system: false,
  });

  const toggleGroup = (groupId: string) => {
    setCollapsedGroups((prev) => ({
      ...prev,
      [groupId]: !prev[groupId],
    }));
  };

  // Filter groups and items by user role
  const visibleGroups = MENU_CONFIG.map((group) => {
    const visibleItems = group.items.filter((item) => hasAnyRole(item.allowedRoles));
    return { ...group, items: visibleItems };
  }).filter((group) => group.items.length > 0);

  const roleKhmerMap: Record<string, string> = {
    DEVELOPER: 'អ្នកអភិវឌ្ឍន៍ប្រព័ន្ធ',
    SCHOOL_DIRECTOR: 'នាយកសាលា',
    ACADEMIC_ADMIN: 'រដ្ឋបាលសិក្សា',
    TEACHER: 'គ្រូបង្រៀន',
    ACCOUNTANT: 'គណនេយ្យករ',
    CASHIER: 'បេឡាធិការ',
    HR_OFFICER: 'មន្ត្រីធនធានមនុស្ស',
    LIBRARIAN: 'បណ្ណារក្ស',
    STOREKEEPER: 'អ្នកកាន់ឃ្លាំង',
    IT_LAB_MANAGER: 'អ្នកគ្រប់គ្រងកុំព្យូទ័រ',
  };

  return (
    <>
      {/* Mobile backdrop */}
      {isOpen && (
        <div
          onClick={onClose}
          className="fixed inset-0 z-40 bg-slate-950/70 backdrop-blur-xs lg:hidden"
        />
      )}

      {/* Sidebar container */}
      <aside
        className={`fixed top-0 bottom-0 left-0 z-50 w-72 bg-[#0b1329] border-r border-slate-800 text-slate-300 flex flex-col transition-transform duration-300 ease-in-out lg:translate-x-0 ${
          isOpen ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        {/* Top Branding Header */}
        <div className="h-16 flex items-center px-5 border-b border-slate-800/80 bg-[#090f21]">
          <div className="w-9 h-9 rounded-xl bg-gradient-to-tr from-indigo-600 to-indigo-400 flex items-center justify-center text-white font-bold shadow-md shadow-indigo-900/40 mr-3 shrink-0">
            <School className="w-5 h-5" />
          </div>
          <div className="flex flex-col overflow-hidden">
            <span className="font-extrabold text-sm text-white tracking-wide truncate">
              សាលារៀន ជំនាន់ថ្មី
            </span>
            <span className="text-[10px] text-indigo-400 tracking-wider uppercase font-semibold">
              School Management System
            </span>
          </div>
        </div>

        {/* Scrollable Navigation Groups */}
        <div className="flex-1 overflow-y-auto px-3 py-4 space-y-4 custom-scrollbar">
          {visibleGroups.map((group: MenuGroupConfig) => {
            const isCollapsed = collapsedGroups[group.id];

            return (
              <div key={group.id} className="space-y-1">
                {/* Group Header Button */}
                <button
                  type="button"
                  onClick={() => toggleGroup(group.id)}
                  className="w-full flex items-center justify-between px-2.5 py-1.5 text-xs font-bold text-slate-400 hover:text-white uppercase tracking-wider rounded-md hover:bg-slate-800/40 transition-colors"
                >
                  <div className="flex items-center space-x-2 truncate">
                    <span className="text-slate-400">{renderIcon(group.iconName, 'w-3.5 h-3.5')}</span>
                    <span className="truncate">{group.groupNameKh}</span>
                  </div>
                  {isCollapsed ? (
                    <ChevronRight className="w-3.5 h-3.5 text-slate-500" />
                  ) : (
                    <ChevronDown className="w-3.5 h-3.5 text-slate-500" />
                  )}
                </button>

                {/* Group Items */}
                {!isCollapsed && (
                  <div className="space-y-0.5 pt-0.5">
                    {group.items.map((item: MenuItemConfig) => {
                      const count = item.countKey ? counts[item.countKey] : undefined;

                      return (
                        <NavLink
                          key={item.id}
                          to={item.route}
                          onClick={() => {
                            if (window.innerWidth < 1024) onClose();
                          }}
                          className={({ isActive }) =>
                            `group flex items-center justify-between px-3 py-2 text-xs font-medium rounded-lg transition-all duration-150 ${
                              isActive
                                ? 'bg-indigo-600 text-white shadow-sm shadow-indigo-900/30'
                                : 'text-slate-300 hover:text-white hover:bg-slate-800/60'
                            }`
                          }
                        >
                          {({ isActive }) => (
                            <>
                              <div className="flex items-center space-x-2.5 truncate">
                                <span
                                  className={`${
                                    isActive ? 'text-white' : 'text-slate-400 group-hover:text-indigo-400'
                                  }`}
                                >
                                  {renderIcon(item.iconName, 'w-4 h-4 shrink-0')}
                                </span>
                                <span className="truncate">{item.labelKh}</span>
                              </div>

                              <div className="flex items-center space-x-1.5 shrink-0 ml-2">
                                {/* Small status badge */}
                                {item.badgeStatus === 'soon' && (
                                  <span className="px-1.5 py-0.2 rounded text-[9px] font-bold bg-amber-500/20 text-amber-300 border border-amber-500/30">
                                    ឆាប់ៗ
                                  </span>
                                )}

                                {/* Count Badge */}
                                {count !== undefined && (
                                  <span
                                    className={`px-1.5 py-0.5 rounded-full text-[10px] font-semibold ${
                                      item.countKey === 'attendance'
                                        ? count >= 90
                                          ? 'bg-emerald-500/20 text-emerald-300 border border-emerald-500/30'
                                          : count >= 70
                                          ? 'bg-amber-500/20 text-amber-300 border border-amber-500/30'
                                          : 'bg-red-500/20 text-red-300 border border-red-500/30'
                                        : isActive
                                        ? 'bg-indigo-800 text-indigo-100'
                                        : 'bg-slate-800 text-slate-300 group-hover:bg-slate-700'
                                    }`}
                                  >
                                    {item.countKey === 'attendance' ? `${count}%` : count}
                                  </span>
                                )}
                              </div>
                            </>
                          )}
                        </NavLink>
                      );
                    })}
                  </div>
                )}
              </div>
            );
          })}
        </div>

        {/* Sidebar Footer: Developer Support Card & Current User */}
        <div className="p-3 border-t border-slate-800/90 bg-[#090f21] space-y-3">
          {/* Developer Support Card */}
          <DeveloperSupportCard />

          {/* Current User Card */}
          {user && (
            <div className="flex items-center justify-between bg-slate-800/40 rounded-xl p-2.5 border border-slate-800">
              <div className="flex items-center space-x-2.5 overflow-hidden">
                <div className="w-8 h-8 rounded-full bg-indigo-500/20 border border-indigo-500/30 flex items-center justify-center text-indigo-400 shrink-0">
                  <UserCircle className="w-6 h-6" />
                </div>
                <div className="flex flex-col overflow-hidden text-left">
                  <span className="text-xs font-bold text-white truncate">
                    {user.fullNameKh || user.username}
                  </span>
                  <span className="text-[10px] text-indigo-400 truncate">
                    {user.roles && user.roles[0] ? roleKhmerMap[user.roles[0]] || user.roles[0] : 'បុគ្គលិក'}
                  </span>
                </div>
              </div>

              <button
                type="button"
                onClick={logout}
                title="ចាកចេញពីប្រព័ន្ធ (Logout)"
                className="p-1.5 rounded-lg text-slate-400 hover:text-rose-400 hover:bg-rose-500/10 transition-colors shrink-0"
              >
                <LogOut className="w-4 h-4" />
              </button>
            </div>
          )}
        </div>
      </aside>
    </>
  );
};
