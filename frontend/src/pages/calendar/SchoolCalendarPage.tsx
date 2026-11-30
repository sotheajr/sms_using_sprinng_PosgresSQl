import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { calendarApi } from '../../api/calendar';
import { SchoolEventDto, CreateSchoolEventRequest, SchoolEventType } from '../../types';
import {
  Calendar as CalendarIcon,
  ChevronLeft,
  ChevronRight,
  Plus,
  Filter,
  Search,
  Clock,
  MapPin,
  Tag,
  AlertTriangle,
  Info,
  CheckCircle,
  X,
  Edit2,
  Trash2,
  CalendarDays,
  List,
  Sparkles,
} from 'lucide-react';

const EVENT_TYPE_LABELS: Record<SchoolEventType, { labelKm: string; color: string; bg: string; text: string; border: string }> = {
  HOLIDAY: {
    labelKm: 'ឈប់សម្រាក (Holiday)',
    color: '#EF4444',
    bg: 'bg-rose-50',
    text: 'text-rose-700',
    border: 'border-rose-200',
  },
  EXAM: {
    labelKm: 'ការប្រឡង (Exam)',
    color: '#3B82F6',
    bg: 'bg-blue-50',
    text: 'text-blue-700',
    border: 'border-blue-200',
  },
  EVENT: {
    labelKm: 'កម្មវិធីសាលា (Event)',
    color: '#10B981',
    bg: 'bg-emerald-50',
    text: 'text-emerald-700',
    border: 'border-emerald-200',
  },
  MEETING: {
    labelKm: 'កិច្ចប្រជុំ (Meeting)',
    color: '#8B5CF6',
    bg: 'bg-purple-50',
    text: 'text-purple-700',
    border: 'border-purple-200',
  },
};

const KHMER_MONTHS = [
  'មករា', 'កុម្ភៈ', 'មីនា', 'មេសា', 'ឧសភា', 'មិថុនា',
  'កក្កដា', 'សីហា', 'កញ្ញា', 'តុលា', 'វិច្ឆិកា', 'ធ្នូ'
];

const KHMER_DAYS = ['ច័ន្ទ', 'អង្គារ', 'ពុធ', 'ព្រហស្បតិ៍', 'សុក្រ', 'សៅរ៍', 'អាទិត្យ'];

export const SchoolCalendarPage: React.FC = () => {
  const queryClient = useQueryClient();

  const [currentDate, setCurrentDate] = useState<Date>(new Date(2026, 11, 1)); // Default Dec 2026 for demonstration
  const [activeView, setActiveView] = useState<'calendar' | 'list'>('calendar');
  const [typeFilter, setTypeFilter] = useState<string>('ALL');
  const [searchKeyword, setSearchKeyword] = useState<string>('');

  // Modal States
  const [isCreateModalOpen, setIsCreateModalOpen] = useState(false);
  const [selectedEvent, setSelectedEvent] = useState<SchoolEventDto | null>(null);
  const [isDetailModalOpen, setIsDetailModalOpen] = useState(false);
  const [isEditMode, setIsEditMode] = useState(false);

  // Form State
  const [formData, setFormData] = useState<CreateSchoolEventRequest>({
    title: '',
    type: 'HOLIDAY',
    startDate: new Date().toISOString().split('T')[0],
    endDate: new Date().toISOString().split('T')[0],
    description: '',
    color: '#EF4444',
  });

  const year = currentDate.getFullYear();
  const month = currentDate.getMonth(); // 0-indexed

  // Calculate start and end date for fetching
  const startDateStr = `${year}-${String(month + 1).padStart(2, '0')}-01`;
  const lastDayOfMonth = new Date(year, month + 1, 0).getDate();
  const endDateStr = `${year}-${String(month + 1).padStart(2, '0')}-${String(lastDayOfMonth).padStart(2, '0')}`;

  // Fetch events
  const { data: events = [], isLoading } = useQuery({
    queryKey: ['school-events', startDateStr, endDateStr],
    queryFn: () => calendarApi.getEvents(startDateStr, endDateStr),
  });

  // Mutations
  const createMutation = useMutation({
    mutationFn: calendarApi.createEvent,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['school-events'] });
      setIsCreateModalOpen(false);
      resetForm();
    },
  });

  const deleteMutation = useMutation({
    mutationFn: calendarApi.deleteEvent,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['school-events'] });
      setIsDetailModalOpen(false);
      setSelectedEvent(null);
    },
  });

  const resetForm = () => {
    setFormData({
      title: '',
      type: 'HOLIDAY',
      startDate: new Date().toISOString().split('T')[0],
      endDate: new Date().toISOString().split('T')[0],
      description: '',
      color: '#EF4444',
    });
  };

  const handlePrevMonth = () => {
    setCurrentDate(new Date(year, month - 1, 1));
  };

  const handleNextMonth = () => {
    setCurrentDate(new Date(year, month + 1, 1));
  };

  const handleToday = () => {
    setCurrentDate(new Date());
  };

  const handleOpenCreateWithDate = (dateStr: string) => {
    setFormData((prev) => ({
      ...prev,
      startDate: dateStr,
      endDate: dateStr,
    }));
    setIsCreateModalOpen(true);
  };

  // Calendar calculations
  // First day of month (0 = Sun, 1 = Mon, ..., 6 = Sat)
  const firstDayRaw = new Date(year, month, 1).getDay();
  // Adjust to Monday = 0, Sunday = 6
  const firstDay = firstDayRaw === 0 ? 6 : firstDayRaw - 1;
  const daysInMonth = new Date(year, month + 1, 0).getDate();
  const daysInPrevMonth = new Date(year, month, 0).getDate();

  const calendarDays: Array<{
    dateStr: string;
    dayNum: number;
    isCurrentMonth: boolean;
    isToday: boolean;
  }> = [];

  // Previous month trailing days
  for (let i = firstDay - 1; i >= 0; i--) {
    const d = daysInPrevMonth - i;
    const prevMonthDate = new Date(year, month - 1, d);
    const dateStr = prevMonthDate.toISOString().split('T')[0];
    calendarDays.push({
      dateStr,
      dayNum: d,
      isCurrentMonth: false,
      isToday: false,
    });
  }

  // Current month days
  const todayStr = new Date().toISOString().split('T')[0];
  for (let d = 1; d <= daysInMonth; d++) {
    const dateStr = `${year}-${String(month + 1).padStart(2, '0')}-${String(d).padStart(2, '0')}`;
    calendarDays.push({
      dateStr,
      dayNum: d,
      isCurrentMonth: true,
      isToday: dateStr === todayStr,
    });
  }

  // Next month leading days (to complete 35 or 42 grid cells)
  const totalCells = calendarDays.length > 35 ? 42 : 35;
  const remaining = totalCells - calendarDays.length;
  for (let d = 1; d <= remaining; d++) {
    const nextMonthDate = new Date(year, month + 1, d);
    const dateStr = nextMonthDate.toISOString().split('T')[0];
    calendarDays.push({
      dateStr,
      dayNum: d,
      isCurrentMonth: false,
      isToday: false,
    });
  }

  // Filter events
  const filteredEvents = events.filter((ev) => {
    if (typeFilter !== 'ALL' && ev.type !== typeFilter) return false;
    if (searchKeyword.trim() && !ev.title.toLowerCase().includes(searchKeyword.toLowerCase())) return false;
    return true;
  });

  // Count by types
  const holidayCount = events.filter((e) => e.type === 'HOLIDAY').length;
  const examCount = events.filter((e) => e.type === 'EXAM').length;
  const meetingCount = events.filter((e) => e.type === 'MEETING').length;
  const eventCount = events.filter((e) => e.type === 'EVENT').length;

  return (
    <div className="p-6 max-w-7xl mx-auto space-y-6">
      {/* Top Header */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 bg-white p-6 rounded-2xl shadow-sm border border-gray-100">
        <div>
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-xl bg-blue-50 text-blue-600 flex items-center justify-center font-bold">
              <CalendarIcon className="w-5 h-5" />
            </div>
            <div>
              <h1 className="text-xl font-bold text-gray-900">ផែនការណ៍ប្រចាំឆ្នាំសិក្សា & ប្រតិទិន</h1>
              <p className="text-sm text-gray-500">
                Academic Calendar — គ្រប់គ្រងថ្ងៃឈប់សម្រាក កាលបរិច្ឆេទប្រឡង និងកម្មវិធីសាលា
              </p>
            </div>
          </div>
        </div>

        <div className="flex items-center gap-3">
          <div className="flex bg-gray-100 p-1 rounded-xl">
            <button
              onClick={() => setActiveView('calendar')}
              className={`flex items-center gap-1.5 px-3 py-1.5 text-xs font-medium rounded-lg transition-colors ${
                activeView === 'calendar' ? 'bg-white text-gray-900 shadow-sm' : 'text-gray-600 hover:text-gray-900'
              }`}
            >
              <CalendarDays className="w-4 h-4" />
              ប្រតិទិនប្រចាំខែ
            </button>
            <button
              onClick={() => setActiveView('list')}
              className={`flex items-center gap-1.5 px-3 py-1.5 text-xs font-medium rounded-lg transition-colors ${
                activeView === 'list' ? 'bg-white text-gray-900 shadow-sm' : 'text-gray-600 hover:text-gray-900'
              }`}
            >
              <List className="w-4 h-4" />
              បញ្ជីព្រឹត្តិការណ៍
            </button>
          </div>

          <button
            onClick={() => {
              resetForm();
              setIsCreateModalOpen(true);
            }}
            className="flex items-center gap-2 px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white text-sm font-medium rounded-xl shadow-sm transition-all"
          >
            <Plus className="w-4 h-4" />
            បន្ថែមព្រឹត្តិការណ៍
          </button>
        </div>
      </div>

      {/* Summary KPI Badges */}
      <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
        <div className="bg-rose-50 border border-rose-100 p-4 rounded-xl flex items-center justify-between">
          <div>
            <p className="text-xs text-rose-600 font-medium">ថ្ងៃឈប់សម្រាក (Holidays)</p>
            <p className="text-2xl font-bold text-rose-700">{holidayCount}</p>
          </div>
          <div className="w-9 h-9 rounded-lg bg-rose-100 text-rose-600 flex items-center justify-center font-bold text-xs">
            សម្រាក
          </div>
        </div>
        <div className="bg-blue-50 border border-blue-100 p-4 rounded-xl flex items-center justify-between">
          <div>
            <p className="text-xs text-blue-600 font-medium">ការប្រឡង (Exams)</p>
            <p className="text-2xl font-bold text-blue-700">{examCount}</p>
          </div>
          <div className="w-9 h-9 rounded-lg bg-blue-100 text-blue-600 flex items-center justify-center font-bold text-xs">
            ប្រឡង
          </div>
        </div>
        <div className="bg-purple-50 border border-purple-100 p-4 rounded-xl flex items-center justify-between">
          <div>
            <p className="text-xs text-purple-600 font-medium">កិច្ចប្រជុំ (Meetings)</p>
            <p className="text-2xl font-bold text-purple-700">{meetingCount}</p>
          </div>
          <div className="w-9 h-9 rounded-lg bg-purple-100 text-purple-600 flex items-center justify-center font-bold text-xs">
            ប្រជុំ
          </div>
        </div>
        <div className="bg-emerald-50 border border-emerald-100 p-4 rounded-xl flex items-center justify-between">
          <div>
            <p className="text-xs text-emerald-600 font-medium">កម្មវិធីសាលា (Events)</p>
            <p className="text-2xl font-bold text-emerald-700">{eventCount}</p>
          </div>
          <div className="w-9 h-9 rounded-lg bg-emerald-100 text-emerald-600 flex items-center justify-center font-bold text-xs">
            កម្មវិធី
          </div>
        </div>
      </div>

      {activeView === 'calendar' ? (
        /* Calendar Month View */
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-6 space-y-4">
          {/* Navigation Bar */}
          <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-4 border-b border-gray-100">
            <div className="flex items-center gap-3">
              <h2 className="text-lg font-bold text-gray-900">
                ខែ{KHMER_MONTHS[month]} ឆ្នាំ {year}
              </h2>
              <button
                onClick={handleToday}
                className="px-2.5 py-1 text-xs font-medium text-gray-600 bg-gray-100 hover:bg-gray-200 rounded-lg transition-colors"
              >
                ថ្ងៃនេះ
              </button>
            </div>

            <div className="flex items-center gap-2">
              <button
                onClick={handlePrevMonth}
                className="p-2 border border-gray-200 rounded-xl hover:bg-gray-50 text-gray-600 transition-colors"
                title="ខែមុន"
              >
                <ChevronLeft className="w-4 h-4" />
              </button>
              <button
                onClick={handleNextMonth}
                className="p-2 border border-gray-200 rounded-xl hover:bg-gray-50 text-gray-600 transition-colors"
                title="ខែបន្ទាប់"
              >
                <ChevronRight className="w-4 h-4" />
              </button>
            </div>
          </div>

          {/* Calendar Grid Header */}
          <div className="grid grid-cols-7 gap-px bg-gray-100 rounded-xl overflow-hidden border border-gray-100">
            {KHMER_DAYS.map((day, idx) => (
              <div
                key={day}
                className={`py-2 text-center text-xs font-semibold ${
                  idx === 6 ? 'bg-rose-50 text-rose-600' : 'bg-gray-50 text-gray-600'
                }`}
              >
                {day}
              </div>
            ))}
          </div>

          {/* Calendar Days Cells */}
          <div className="grid grid-cols-7 gap-px bg-gray-200 rounded-xl overflow-hidden border border-gray-200">
            {calendarDays.map((cell, idx) => {
              // Find events that fall on this day
              const dayEvents = events.filter((ev) => {
                return cell.dateStr >= ev.startDate && cell.dateStr <= ev.endDate;
              });

              return (
                <div
                  key={`${cell.dateStr}-${idx}`}
                  onClick={() => cell.isCurrentMonth && handleOpenCreateWithDate(cell.dateStr)}
                  className={`min-h-[105px] p-2 flex flex-col justify-between transition-colors cursor-pointer group ${
                    cell.isCurrentMonth ? 'bg-white hover:bg-blue-50/30' : 'bg-gray-50/70 text-gray-400'
                  } ${cell.isToday ? 'ring-2 ring-blue-500 ring-inset bg-blue-50/20' : ''}`}
                >
                  <div className="flex items-center justify-between">
                    <span
                      className={`text-xs font-semibold w-6 h-6 flex items-center justify-center rounded-full ${
                        cell.isToday
                          ? 'bg-blue-600 text-white'
                          : cell.isCurrentMonth
                          ? 'text-gray-800'
                          : 'text-gray-400'
                      }`}
                    >
                      {cell.dayNum}
                    </span>
                    {cell.isCurrentMonth && (
                      <span className="opacity-0 group-hover:opacity-100 text-blue-500 text-[10px] font-bold">
                        +
                      </span>
                    )}
                  </div>

                  {/* Event Badges in Cell */}
                  <div className="space-y-1 mt-1 overflow-y-auto max-h-[70px]">
                    {dayEvents.slice(0, 3).map((ev) => {
                      const style = EVENT_TYPE_LABELS[ev.type] || EVENT_TYPE_LABELS.EVENT;
                      return (
                        <div
                          key={ev.id}
                          onClick={(e) => {
                            e.stopPropagation();
                            setSelectedEvent(ev);
                            setIsDetailModalOpen(true);
                          }}
                          style={{ borderLeftColor: ev.color || style.color }}
                          className={`text-[11px] truncate px-1.5 py-0.5 rounded border-l-2 ${style.bg} ${style.text} hover:opacity-85 font-medium transition-all shadow-2xs`}
                          title={`${ev.title} (${style.labelKm})`}
                        >
                          {ev.title}
                        </div>
                      );
                    })}
                    {dayEvents.length > 3 && (
                      <div className="text-[10px] text-gray-500 font-semibold px-1">
                        + {dayEvents.length - 3} ទៀត
                      </div>
                    )}
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      ) : (
        /* Event List View */
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-6 space-y-4">
          <div className="flex flex-col sm:flex-row items-center justify-between gap-4">
            <div className="relative w-full sm:w-80">
              <Search className="w-4 h-4 absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
              <input
                type="text"
                placeholder="ស្វែងរកតាមចំណងជើងព្រឹត្តិការណ៍..."
                value={searchKeyword}
                onChange={(e) => setSearchKeyword(e.target.value)}
                className="w-full pl-9 pr-4 py-2 border border-gray-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
            </div>

            <div className="flex items-center gap-2">
              <span className="text-xs text-gray-500">ប្រភេទ៖</span>
              <select
                value={typeFilter}
                onChange={(e) => setTypeFilter(e.target.value)}
                className="border border-gray-200 rounded-xl px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white"
              >
                <option value="ALL">ទាំងអស់ (All Types)</option>
                <option value="HOLIDAY">ឈប់សម្រាក (Holiday)</option>
                <option value="EXAM">ការប្រឡង (Exam)</option>
                <option value="MEETING">កិច្ចប្រជុំ (Meeting)</option>
                <option value="EVENT">កម្មវិធីសាលា (Event)</option>
              </select>
            </div>
          </div>

          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-gray-200 bg-gray-50/50 text-xs text-gray-600 font-semibold">
                  <th className="py-3 px-4">កាលបរិច្ឆេទ</th>
                  <th className="py-3 px-4">ប្រភេទ</th>
                  <th className="py-3 px-4">ចំណងជើងព្រឹត្តិការណ៍</th>
                  <th className="py-3 px-4">កម្រិតថ្នាក់</th>
                  <th className="py-3 px-4">ការពិពណ៌នា</th>
                  <th className="py-3 px-4 text-right">សកម្មភាព</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100 text-sm">
                {filteredEvents.length === 0 ? (
                  <tr>
                    <td colSpan={6} className="py-8 text-center text-gray-400">
                      មិនមានទិន្នន័យព្រឹត្តិការណ៍ក្នុងចន្លោះពេលនេះឡើយ
                    </td>
                  </tr>
                ) : (
                  filteredEvents.map((ev) => {
                    const style = EVENT_TYPE_LABELS[ev.type] || EVENT_TYPE_LABELS.EVENT;
                    return (
                      <tr key={ev.id} className="hover:bg-gray-50/60 transition-colors">
                        <td className="py-3 px-4 text-xs font-mono text-gray-600 whitespace-nowrap">
                          {ev.startDate === ev.endDate ? ev.startDate : `${ev.startDate} ដល់ ${ev.endDate}`}
                        </td>
                        <td className="py-3 px-4 whitespace-nowrap">
                          <span className={`inline-flex px-2 py-0.5 rounded-full text-xs font-medium ${style.bg} ${style.text}`}>
                            {style.labelKm}
                          </span>
                        </td>
                        <td className="py-3 px-4 font-medium text-gray-900">{ev.title}</td>
                        <td className="py-3 px-4 text-xs text-gray-600">
                          {ev.gradeNameKm || 'ទូទាំងសាលា (All)'}
                        </td>
                        <td className="py-3 px-4 text-xs text-gray-500 max-w-xs truncate">
                          {ev.description || '—'}
                        </td>
                        <td className="py-3 px-4 text-right whitespace-nowrap">
                          <button
                            onClick={() => {
                              setSelectedEvent(ev);
                              setIsDetailModalOpen(true);
                            }}
                            className="p-1.5 text-gray-500 hover:text-blue-600 hover:bg-blue-50 rounded-lg transition-colors"
                            title="មើលព័ត៌មានលម្អិត"
                          >
                            <Info className="w-4 h-4" />
                          </button>
                        </td>
                      </tr>
                    );
                  })
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* CREATE EVENT MODAL */}
      {isCreateModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-xs p-4">
          <div className="bg-white rounded-2xl shadow-xl w-full max-w-md overflow-hidden animate-in fade-in zoom-in-95 duration-150">
            <div className="flex items-center justify-between px-6 py-4 border-b border-gray-100">
              <h3 className="font-bold text-gray-900 text-base">បន្ថែមព្រឹត្តិការណ៍ ឬថ្ងៃឈប់សម្រាក</h3>
              <button
                onClick={() => setIsCreateModalOpen(false)}
                className="text-gray-400 hover:text-gray-600 p-1 rounded-lg"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <form
              onSubmit={(e) => {
                e.preventDefault();
                createMutation.mutate(formData);
              }}
              className="p-6 space-y-4"
            >
              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">
                  ចំណងជើងព្រឹត្តិការណ៍ <span className="text-red-500">*</span>
                </label>
                <input
                  type="text"
                  required
                  placeholder="ឧ. បុណ្យចូលឆ្នាំខ្មែរ ឬ ការប្រឡងឆមាសទី១"
                  value={formData.title}
                  onChange={(e) => setFormData({ ...formData, title: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">
                  ប្រភេទព្រឹត្តិការណ៍ <span className="text-red-500">*</span>
                </label>
                <select
                  value={formData.type}
                  onChange={(e) => {
                    const t = e.target.value as SchoolEventType;
                    const c = EVENT_TYPE_LABELS[t]?.color || '#EF4444';
                    setFormData({ ...formData, type: t, color: c });
                  }}
                  className="w-full px-3 py-2 border border-gray-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white"
                >
                  <option value="HOLIDAY">ឈប់សម្រាក (Holiday) — រំលងវត្តមាន & កាលវិភាគ</option>
                  <option value="EXAM">ការប្រឡង (Exam)</option>
                  <option value="EVENT">កម្មវិធីសាលា (Event)</option>
                  <option value="MEETING">កិច្ចប្រជុំ (Meeting)</option>
                </select>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-semibold text-gray-700 mb-1">
                    កាលបរិច្ឆេទចាប់ផ្តើម <span className="text-red-500">*</span>
                  </label>
                  <input
                    type="date"
                    required
                    value={formData.startDate}
                    onChange={(e) => setFormData({ ...formData, startDate: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold text-gray-700 mb-1">
                    កាលបរិច្ឆេទបញ្ចប់ <span className="text-red-500">*</span>
                  </label>
                  <input
                    type="date"
                    required
                    value={formData.endDate}
                    onChange={(e) => setFormData({ ...formData, endDate: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                </div>
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">ពណ៌សម្គាល់ (Color)</label>
                <div className="flex items-center gap-3">
                  <input
                    type="color"
                    value={formData.color}
                    onChange={(e) => setFormData({ ...formData, color: e.target.value })}
                    className="w-10 h-10 p-0.5 rounded-lg border border-gray-200 cursor-pointer"
                  />
                  <div className="flex gap-2">
                    {['#EF4444', '#3B82F6', '#10B981', '#8B5CF6', '#F59E0B'].map((col) => (
                      <button
                        type="button"
                        key={col}
                        onClick={() => setFormData({ ...formData, color: col })}
                        style={{ backgroundColor: col }}
                        className={`w-6 h-6 rounded-full border ${formData.color === col ? 'ring-2 ring-offset-2 ring-gray-400' : ''}`}
                      />
                    ))}
                  </div>
                </div>
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">ការពិពណ៌នាបន្ថែម</label>
                <textarea
                  rows={2}
                  placeholder="ព័ត៌មានលម្អិតនៃព្រឹត្តិការណ៍..."
                  value={formData.description}
                  onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                />
              </div>

              <div className="flex items-center justify-end gap-3 pt-3 border-t border-gray-100">
                <button
                  type="button"
                  onClick={() => setIsCreateModalOpen(false)}
                  className="px-4 py-2 border border-gray-200 rounded-xl text-sm font-medium text-gray-600 hover:bg-gray-50"
                >
                  បោះបង់
                </button>
                <button
                  type="submit"
                  disabled={createMutation.isPending}
                  className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-xl text-sm font-medium transition-colors shadow-sm disabled:opacity-50"
                >
                  {createMutation.isPending ? 'កំពុងរក្សាទុក...' : 'រក្សាទុក'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* EVENT DETAIL MODAL */}
      {isDetailModalOpen && selectedEvent && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-xs p-4">
          <div className="bg-white rounded-2xl shadow-xl w-full max-w-md overflow-hidden animate-in fade-in zoom-in-95 duration-150">
            <div className="flex items-center justify-between px-6 py-4 border-b border-gray-100">
              <div className="flex items-center gap-2">
                <span
                  style={{ backgroundColor: selectedEvent.color || '#3B82F6' }}
                  className="w-3 h-3 rounded-full"
                />
                <h3 className="font-bold text-gray-900 text-base">ព័ត៌មានលម្អិតព្រឹត្តិការណ៍</h3>
              </div>
              <button
                onClick={() => setIsDetailModalOpen(false)}
                className="text-gray-400 hover:text-gray-600 p-1 rounded-lg"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <div className="p-6 space-y-4">
              <div>
                <span className={`inline-flex px-2 py-0.5 rounded-full text-xs font-semibold ${
                  EVENT_TYPE_LABELS[selectedEvent.type]?.bg || 'bg-gray-100'
                } ${EVENT_TYPE_LABELS[selectedEvent.type]?.text || 'text-gray-800'}`}>
                  {EVENT_TYPE_LABELS[selectedEvent.type]?.labelKm || selectedEvent.type}
                </span>
                <h2 className="text-lg font-bold text-gray-900 mt-1">{selectedEvent.title}</h2>
              </div>

              <div className="bg-gray-50 p-4 rounded-xl space-y-2 text-xs text-gray-600">
                <div className="flex items-center gap-2">
                  <Clock className="w-4 h-4 text-gray-400" />
                  <span>
                    កាលបរិច្ឆេទ៖{' '}
                    <strong className="text-gray-800">
                      {selectedEvent.startDate === selectedEvent.endDate
                        ? selectedEvent.startDate
                        : `${selectedEvent.startDate} ដល់ ${selectedEvent.endDate}`}
                    </strong>
                  </span>
                </div>
                <div className="flex items-center gap-2">
                  <Tag className="w-4 h-4 text-gray-400" />
                  <span>
                    កម្រិតថ្នាក់អនុវត្ត៖{' '}
                    <strong className="text-gray-800">
                      {selectedEvent.gradeNameKm || 'ទូទាំងសាលា (All Grades)'}
                    </strong>
                  </span>
                </div>
              </div>

              {selectedEvent.description && (
                <div>
                  <h4 className="text-xs font-semibold text-gray-500 mb-1">ការពិពណ៌នា៖</h4>
                  <p className="text-sm text-gray-700 bg-white p-3 rounded-xl border border-gray-100">
                    {selectedEvent.description}
                  </p>
                </div>
              )}

              {selectedEvent.type === 'HOLIDAY' && (
                <div className="flex items-start gap-2 bg-rose-50 border border-rose-200 p-3 rounded-xl text-xs text-rose-700">
                  <AlertTriangle className="w-4 h-4 text-rose-500 shrink-0 mt-0.5" />
                  <span>
                    ថ្ងៃនេះត្រូវបានកំណត់ជាថ្ងៃឈប់សម្រាក។ ការកត់ត្រាវត្តមាន និងកាលវិភាគនឹងរំលងកាលបរិច្ឆេទនេះដោយស្វ័យប្រវត្តិ។
                  </span>
                </div>
              )}

              <div className="flex items-center justify-between pt-4 border-t border-gray-100">
                <button
                  type="button"
                  onClick={() => {
                    if (window.confirm('តើអ្នកពិតជាចង់លុបព្រឹត្តិការណ៍នេះមែនទេ?')) {
                      deleteMutation.mutate(selectedEvent.id);
                    }
                  }}
                  className="flex items-center gap-1.5 px-3 py-2 text-xs font-medium text-rose-600 hover:bg-rose-50 rounded-xl transition-colors"
                >
                  <Trash2 className="w-4 h-4" />
                  លុបចេញ
                </button>

                <button
                  type="button"
                  onClick={() => setIsDetailModalOpen(false)}
                  className="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-semibold rounded-xl transition-colors"
                >
                  បិទ
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
