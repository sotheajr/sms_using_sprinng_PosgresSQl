import React, { useState, useEffect } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  TimetableGridDto,
  TimeSlotDto,
  SchoolClassDto,
  StaffDto,
  RoomDto,
  AcademicYearDto,
  ClassDetailDto,
  CreateTimeSlotRequest,
  UpdateTimeSlotRequest,
  CreateTimetableEntryRequest,
  UpdateTimetableEntryRequest,
  TimetableEntryDto,
} from '../../types';
import { timetableApi } from '../../api/timetable';
import { classroomApi } from '../../api/classroom';
import { academicYearsApi } from '../../api/academicYears';
import { TimeSlotModal } from './TimeSlotModal';
import { TimetableEntryModal } from './TimetableEntryModal';
import { TimetablePrintModal } from './TimetablePrintModal';
import {
  Calendar,
  Clock,
  User,
  DoorOpen,
  Plus,
  Printer,
  Edit2,
  Trash2,
  AlertTriangle,
  CheckCircle2,
  Coffee,
  School,
  Layers,
} from 'lucide-react';

const dayNamesKm: Record<string, string> = {
  MONDAY: 'ថ្ងៃច័ន្ទ',
  TUESDAY: 'ថ្ងៃអង្គារ',
  WEDNESDAY: 'ថ្ងៃពុធ',
  THURSDAY: 'ថ្ងៃព្រហស្បតិ៍',
  FRIDAY: 'ថ្ងៃសុក្រ',
  SATURDAY: 'ថ្ងៃសៅរ៍',
  SUNDAY: 'ថ្ងៃអាទិត្យ',
};

export const TimetablePage: React.FC = () => {
  const queryClient = useQueryClient();
  const [activeTab, setActiveTab] = useState<'CLASS' | 'TEACHER' | 'ROOM' | 'SLOTS'>('CLASS');

  // Filters
  const [selectedYearId, setSelectedYearId] = useState<number | ''>('');
  const [selectedClassId, setSelectedClassId] = useState<number | ''>('');
  const [selectedTeacherId, setSelectedTeacherId] = useState<number | ''>('');
  const [selectedRoomId, setSelectedRoomId] = useState<number | ''>('');
  const [slotShiftFilter, setSlotShiftFilter] = useState<string>('ALL');

  // Feedback notifications
  const [toastMessage, setToastMessage] = useState<{ type: 'success' | 'warning' | 'error'; text: string } | null>(null);

  // Modals state
  const [isTimeSlotModalOpen, setIsTimeSlotModalOpen] = useState(false);
  const [slotToEdit, setSlotToEdit] = useState<TimeSlotDto | null>(null);

  const [isEntryModalOpen, setIsEntryModalOpen] = useState(false);
  const [entryToEdit, setEntryToEdit] = useState<TimetableEntryDto | null>(null);
  const [selectedDay, setSelectedDay] = useState<string>('MONDAY');
  const [selectedSlot, setSelectedSlot] = useState<TimeSlotDto | null>(null);

  const [isPrintModalOpen, setIsPrintModalOpen] = useState(false);

  const showToast = (type: 'success' | 'warning' | 'error', text: string) => {
    setToastMessage({ type, text });
    setTimeout(() => setToastMessage(null), 5000);
  };

  // 1. Fetch Academic Years
  const { data: academicYears = [] } = useQuery<AcademicYearDto[]>({
    queryKey: ['academic-years-all'],
    queryFn: async () => {
      const res = await academicYearsApi.searchAcademicYears({ size: 100 });
      return res.content;
    },
  });

  // Set default current year
  useEffect(() => {
    if (academicYears.length > 0 && !selectedYearId) {
      const current = academicYears.find((y) => y.isCurrent === 1);
      if (current) {
        setSelectedYearId(current.id);
      } else {
        setSelectedYearId(academicYears[0].id);
      }
    }
  }, [academicYears, selectedYearId]);

  // 2. Fetch Classes
  const { data: classesResponse } = useQuery({
    queryKey: ['classes-list', selectedYearId],
    queryFn: () => classroomApi.getClasses({ academicYearId: selectedYearId ? Number(selectedYearId) : undefined, size: 100 }),
    enabled: !!selectedYearId,
  });
  const classesList: SchoolClassDto[] = classesResponse?.content || [];

  // Set default class
  useEffect(() => {
    if (classesList.length > 0 && !selectedClassId) {
      setSelectedClassId(classesList[0].id);
    }
  }, [classesList, selectedClassId]);

  // 3. Fetch Teachers
  const { data: teachers = [] } = useQuery({
    queryKey: ['teachers-active'],
    queryFn: () => classroomApi.getActiveTeachers(),
  });

  // Set default teacher
  useEffect(() => {
    if (teachers.length > 0 && !selectedTeacherId) {
      setSelectedTeacherId(teachers[0].id);
    }
  }, [teachers, selectedTeacherId]);

  // 4. Fetch Rooms
  const { data: rooms = [] } = useQuery({
    queryKey: ['rooms-active'],
    queryFn: () => classroomApi.getActiveRooms(),
  });

  // Set default room
  useEffect(() => {
    if (rooms.length > 0 && !selectedRoomId) {
      setSelectedRoomId(rooms[0].id);
    }
  }, [rooms, selectedRoomId]);

  // 5. Fetch Class Details (for assigned subjects & teachers)
  const { data: classDetail } = useQuery<ClassDetailDto>({
    queryKey: ['class-detail', selectedClassId],
    queryFn: () => classroomApi.getClassById(Number(selectedClassId)),
    enabled: !!selectedClassId,
  });

  // 6. Fetch Timetable Grid based on activeTab
  const { data: timetableGrid, isLoading: isGridLoading } = useQuery<TimetableGridDto>({
    queryKey: ['timetable-grid', activeTab, selectedClassId, selectedTeacherId, selectedRoomId, selectedYearId],
    queryFn: () => {
      if (activeTab === 'CLASS' && selectedClassId) {
        return timetableApi.getClassTimetable(Number(selectedClassId));
      }
      if (activeTab === 'TEACHER' && selectedTeacherId) {
        return timetableApi.getTeacherTimetable(Number(selectedTeacherId), selectedYearId ? Number(selectedYearId) : undefined);
      }
      if (activeTab === 'ROOM' && selectedRoomId) {
        return timetableApi.getRoomTimetable(Number(selectedRoomId), selectedYearId ? Number(selectedYearId) : undefined);
      }
      return Promise.resolve({
        title: '',
        targetType: '',
        targetId: 0,
        targetName: '',
        days: [],
        timeSlots: [],
        entries: [],
        warnings: [],
        holidayInfo: {},
      });
    },
    enabled:
      (activeTab === 'CLASS' && !!selectedClassId) ||
      (activeTab === 'TEACHER' && !!selectedTeacherId) ||
      (activeTab === 'ROOM' && !!selectedRoomId),
  });

  // 7. Fetch Time Slots for the Setup Tab
  const { data: allTimeSlots = [], isLoading: isSlotsLoading } = useQuery({
    queryKey: ['time-slots-all', slotShiftFilter],
    queryFn: () => timetableApi.getTimeSlots(slotShiftFilter === 'ALL' ? undefined : slotShiftFilter),
    enabled: activeTab === 'SLOTS',
  });

  // =====================
  // Mutations
  // =====================

  // Save / Update Time Slot
  const saveTimeSlotMutation = useMutation({
    mutationFn: (data: CreateTimeSlotRequest | UpdateTimeSlotRequest) => {
      if (slotToEdit) {
        return timetableApi.updateTimeSlot(slotToEdit.id, data as UpdateTimeSlotRequest);
      }
      return timetableApi.createTimeSlot(data as CreateTimeSlotRequest);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['time-slots-all'] });
      queryClient.invalidateQueries({ queryKey: ['timetable-grid'] });
      setIsTimeSlotModalOpen(false);
      setSlotToEdit(null);
      showToast('success', slotToEdit ? 'បានកែប្រែម៉ោងសិក្សាជោគជ័យ' : 'បានបង្កើតម៉ោងសិក្សាថ្មីជោគជ័យ');
    },
    onError: (err: any) => {
      showToast('error', err?.response?.data?.messageKh || 'មានបញ្ហាក្នុងការរក្សាទុកម៉ោងសិក្សា');
    },
  });

  // Delete Time Slot
  const deleteTimeSlotMutation = useMutation({
    mutationFn: (id: number) => timetableApi.deleteTimeSlot(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['time-slots-all'] });
      queryClient.invalidateQueries({ queryKey: ['timetable-grid'] });
      showToast('success', 'បានលុបម៉ោងសិក្សាដោយជោគជ័យ');
    },
    onError: (err: any) => {
      showToast('error', err?.response?.data?.messageKh || 'មិនអាចលុបម៉ោងសិក្សាបានឡើយ');
    },
  });

  // Save / Update Timetable Entry
  const saveEntryMutation = useMutation({
    mutationFn: (data: CreateTimetableEntryRequest | UpdateTimetableEntryRequest) => {
      if (entryToEdit) {
        return timetableApi.updateEntry(entryToEdit.id, data as UpdateTimetableEntryRequest);
      }
      return timetableApi.createEntry(data as CreateTimetableEntryRequest);
    },
    onSuccess: (res) => {
      queryClient.invalidateQueries({ queryKey: ['timetable-grid'] });
      queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
      setIsEntryModalOpen(false);
      setEntryToEdit(null);

      if (res.warning) {
        showToast('warning', res.warning);
      } else {
        showToast('success', 'បានចាត់ចែងក្រឡាកាលវិភាគដោយជោគជ័យ');
      }
    },
    onError: (err: any) => {
      showToast('error', err?.response?.data?.messageKh || 'មានបញ្ហាក្នុងការចាត់ចែងក្រឡាកាលវិភាគ');
    },
  });

  // Delete Timetable Entry
  const deleteEntryMutation = useMutation({
    mutationFn: (id: number) => timetableApi.deleteEntry(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['timetable-grid'] });
      queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
      setIsEntryModalOpen(false);
      setEntryToEdit(null);
      showToast('success', 'បានលុបក្រឡាកាលវិភាគដោយជោគជ័យ');
    },
    onError: (err: any) => {
      showToast('error', err?.response?.data?.messageKh || 'មិនអាចលុបក្រឡាកាលវិភាគបានឡើយ');
    },
  });

  // Cell click handler for Class View
  const handleCellClick = (day: string, slot: TimeSlotDto, existingEntry?: TimetableEntryDto) => {
    if (slot.isBreak === 1) {
      showToast('warning', `ម៉ោងនេះជា "${slot.name}" មិនអាចចាត់ចែងមុខវិជ្ជាបានឡើយ`);
      return;
    }
    if (activeTab !== 'CLASS') {
      return; // only direct edit on Class view
    }
    setSelectedDay(day);
    setSelectedSlot(slot);
    setEntryToEdit(existingEntry || null);
    setIsEntryModalOpen(true);
  };

  const getCellEntry = (day: string, slotId: number): TimetableEntryDto | undefined => {
    if (!timetableGrid?.entries) return undefined;
    return timetableGrid.entries.find(
      (e) => e.dayOfWeek.toUpperCase() === day.toUpperCase() && e.timeSlotId === slotId
    );
  };

  const currentClassName = classesList.find((c) => c.id === Number(selectedClassId))?.name || 'ថ្នាក់រៀន';

  return (
    <div className="space-y-6">
      {/* Toast Notification */}
      {toastMessage && (
        <div
          className={`flex items-start justify-between gap-3 rounded-2xl p-4 shadow-lg transition-all border ${
            toastMessage.type === 'success'
              ? 'bg-emerald-50 text-emerald-800 border-emerald-200'
              : toastMessage.type === 'warning'
              ? 'bg-amber-50 text-amber-800 border-amber-200'
              : 'bg-red-50 text-red-800 border-red-200'
          }`}
        >
          <div className="flex items-center gap-2">
            {toastMessage.type === 'success' && <CheckCircle2 className="h-5 w-5 shrink-0 text-emerald-600" />}
            {toastMessage.type === 'warning' && <AlertTriangle className="h-5 w-5 shrink-0 text-amber-600" />}
            {toastMessage.type === 'error' && <AlertTriangle className="h-5 w-5 shrink-0 text-red-600" />}
            <span className="text-sm font-medium">{toastMessage.text}</span>
          </div>
          <button
            onClick={() => setToastMessage(null)}
            className="text-xs font-semibold opacity-70 hover:opacity-100"
          >
            បិទ
          </button>
        </div>
      )}

      {/* Page Header */}
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-gray-900">
            កាលវិភាគបង្រៀន & រៀន (Timetable Management)
          </h1>
          <p className="text-sm text-gray-500 mt-1">
            ចាត់ចែងកាលវិភាគប្រចាំសប្តាហ៍ ត្រួតពិនិត្យភាពមិនជាន់ម៉ោងគ្នា និងបោះពុម្ព
          </p>
        </div>

        {/* Action Buttons */}
        <div className="flex items-center gap-3">
          {activeTab !== 'SLOTS' && timetableGrid && (
            <button
              onClick={() => setIsPrintModalOpen(true)}
              className="flex items-center gap-2 rounded-xl border border-gray-200 bg-white px-4 py-2.5 text-sm font-medium text-gray-700 shadow-sm hover:bg-gray-50 transition-colors"
            >
              <Printer className="h-4 w-4 text-indigo-600" />
              <span>បោះពុម្ពកាលវិភាគ</span>
            </button>
          )}

          {activeTab === 'SLOTS' && (
            <button
              onClick={() => {
                setSlotToEdit(null);
                setIsTimeSlotModalOpen(true);
              }}
              className="flex items-center gap-2 rounded-xl bg-indigo-600 px-4 py-2.5 text-sm font-medium text-white shadow-sm hover:bg-indigo-700 transition-colors"
            >
              <Plus className="h-4 w-4" />
              <span>បន្ថែមម៉ោងសិក្សាថ្មី</span>
            </button>
          )}
        </div>
      </div>

      {/* Tabs Navigation */}
      <div className="border-b border-gray-200">
        <nav className="flex space-x-6">
          <button
            onClick={() => setActiveTab('CLASS')}
            className={`flex items-center gap-2 border-b-2 py-3 px-1 text-sm font-medium transition-colors ${
              activeTab === 'CLASS'
                ? 'border-indigo-600 text-indigo-600'
                : 'border-transparent text-gray-500 hover:border-gray-300 hover:text-gray-700'
            }`}
          >
            <School className="h-4 w-4" />
            <span>កាលវិភាគតាមថ្នាក់ (Class View)</span>
          </button>

          <button
            onClick={() => setActiveTab('TEACHER')}
            className={`flex items-center gap-2 border-b-2 py-3 px-1 text-sm font-medium transition-colors ${
              activeTab === 'TEACHER'
                ? 'border-indigo-600 text-indigo-600'
                : 'border-transparent text-gray-500 hover:border-gray-300 hover:text-gray-700'
            }`}
          >
            <User className="h-4 w-4" />
            <span>កាលវិភាគតាមគ្រូបង្រៀន (Teacher View)</span>
          </button>

          <button
            onClick={() => setActiveTab('ROOM')}
            className={`flex items-center gap-2 border-b-2 py-3 px-1 text-sm font-medium transition-colors ${
              activeTab === 'ROOM'
                ? 'border-indigo-600 text-indigo-600'
                : 'border-transparent text-gray-500 hover:border-gray-300 hover:text-gray-700'
            }`}
          >
            <DoorOpen className="h-4 w-4" />
            <span>កាលវិភាគតាមបន្ទប់រៀន (Room View)</span>
          </button>

          <button
            onClick={() => setActiveTab('SLOTS')}
            className={`flex items-center gap-2 border-b-2 py-3 px-1 text-sm font-medium transition-colors ${
              activeTab === 'SLOTS'
                ? 'border-indigo-600 text-indigo-600'
                : 'border-transparent text-gray-500 hover:border-gray-300 hover:text-gray-700'
            }`}
          >
            <Clock className="h-4 w-4" />
            <span>កំណត់ម៉ោងសិក្សា (Time Slots)</span>
          </button>
        </nav>
      </div>

      {/* Filters Bar for Timetable Views */}
      {activeTab !== 'SLOTS' && (
        <div className="rounded-2xl border border-gray-200 bg-white p-4 shadow-sm flex flex-wrap items-center gap-4">
          {/* Academic Year Filter */}
          <div className="flex items-center gap-2">
            <span className="text-xs font-medium text-gray-500">ឆ្នាំសិក្សា៖</span>
            <select
              value={selectedYearId}
              onChange={(e) => setSelectedYearId(Number(e.target.value))}
              className="rounded-xl border border-gray-300 px-3 py-2 text-xs font-medium text-gray-800 focus:border-indigo-500 focus:outline-none"
            >
              {academicYears.map((y) => (
                <option key={y.id} value={y.id}>
                  {y.name} {y.isCurrent === 1 ? '(ឆ្នាំបច្ចុប្បន្ន)' : ''}
                </option>
              ))}
            </select>
          </div>

          {/* Class Filter (Class View) */}
          {activeTab === 'CLASS' && (
            <div className="flex items-center gap-2">
              <span className="text-xs font-medium text-gray-500">ជ្រើសរើសថ្នាក់៖</span>
              <select
                value={selectedClassId}
                onChange={(e) => setSelectedClassId(Number(e.target.value))}
                className="rounded-xl border border-gray-300 px-3 py-2 text-xs font-medium text-gray-800 focus:border-indigo-500 focus:outline-none"
              >
                {classesList.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.name} ({c.gradeName || ''} - {c.shift === 'MORNING' ? 'ព្រឹក' : 'រសៀល'})
                  </option>
                ))}
              </select>
            </div>
          )}

          {/* Teacher Filter (Teacher View) */}
          {activeTab === 'TEACHER' && (
            <div className="flex items-center gap-2">
              <span className="text-xs font-medium text-gray-500">ជ្រើសរើសគ្រូបង្រៀន៖</span>
              <select
                value={selectedTeacherId}
                onChange={(e) => setSelectedTeacherId(Number(e.target.value))}
                className="rounded-xl border border-gray-300 px-3 py-2 text-xs font-medium text-gray-800 focus:border-indigo-500 focus:outline-none"
              >
                {teachers.map((t) => (
                  <option key={t.id} value={t.id}>
                    {t.nameKm} ({t.code}) - {t.department || 'គ្រូបង្រៀន'}
                  </option>
                ))}
              </select>
            </div>
          )}

          {/* Room Filter (Room View) */}
          {activeTab === 'ROOM' && (
            <div className="flex items-center gap-2">
              <span className="text-xs font-medium text-gray-500">ជ្រើសរើសបន្ទប់រៀន៖</span>
              <select
                value={selectedRoomId}
                onChange={(e) => setSelectedRoomId(Number(e.target.value))}
                className="rounded-xl border border-gray-300 px-3 py-2 text-xs font-medium text-gray-800 focus:border-indigo-500 focus:outline-none"
              >
                {rooms.map((r) => (
                  <option key={r.id} value={r.id}>
                    {r.name} ({r.type} - ចំណុះ {r.capacity} នាក់)
                  </option>
                ))}
              </select>
            </div>
          )}

          {activeTab === 'CLASS' && (
            <div className="ml-auto text-xs text-indigo-600 bg-indigo-50 px-3 py-1.5 rounded-lg border border-indigo-100">
              💡 ចុចលើក្រឡាដើម្បីបន្ថែម ឬកែប្រែមុខវិជ្ជានិងគ្រូបង្រៀន
            </div>
          )}
        </div>
      )}

      {/* Warnings Banner if any */}
      {timetableGrid?.warnings && timetableGrid.warnings.length > 0 && (
        <div className="rounded-2xl bg-amber-50 p-4 border border-amber-200 text-amber-800 space-y-1">
          <div className="flex items-center gap-2 font-semibold text-sm text-amber-900">
            <AlertTriangle className="h-4 w-4" />
            <span>ការព្រមានម៉ោងសិក្សាលើសកម្រិតកំណត់ (Weekly Hours Limit Exceeded)</span>
          </div>
          <ul className="list-disc list-inside text-xs space-y-0.5 text-amber-700 pl-6">
            {timetableGrid.warnings.map((w, idx) => (
              <li key={idx}>{w}</li>
            ))}
          </ul>
        </div>
      )}

      {/* ========================================================================= */}
      {/* VIEW: Weekly Timetable Grid (Class, Teacher, Room) */}
      {/* ========================================================================= */}
      {activeTab !== 'SLOTS' && (
        <div className="rounded-2xl border border-gray-200 bg-white shadow-sm overflow-hidden">
          {isGridLoading ? (
            <div className="flex items-center justify-center p-16 text-gray-400">
              <Clock className="h-8 w-8 animate-spin text-indigo-600 mr-2" />
              <span>កំពុងទាញយកទិន្នន័យកាលវិភាគ...</span>
            </div>
          ) : !timetableGrid || timetableGrid.timeSlots.length === 0 ? (
            <div className="p-12 text-center text-gray-400 space-y-2">
              <Calendar className="h-10 w-10 mx-auto text-gray-300" />
              <p className="text-sm font-medium text-gray-600">មិនទាន់មានម៉ោងសិក្សាឡើយ</p>
              <p className="text-xs text-gray-400">
                សូមចូលទៅកាន់ផ្ទាំង "កំណត់ម៉ោងសិក្សា" ដើម្បីបង្កើត Time Slots ជាមុន។
              </p>
            </div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full border-collapse text-left text-sm">
                <thead>
                  <tr className="bg-gray-50/80 text-gray-700 border-b border-gray-200">
                    <th className="p-3.5 font-bold text-center border-r border-gray-200 w-32 bg-gray-100/60">
                      ម៉ោងសិក្សា
                    </th>
                    {timetableGrid.days.map((day) => (
                      <th key={day} className="p-3.5 font-bold text-center border-r border-gray-200">
                        {dayNamesKm[day] || day}
                        {timetableGrid.holidayInfo?.[day] && (
                          <div className="text-[10px] text-amber-600 font-normal mt-0.5">
                            ({timetableGrid.holidayInfo[day]})
                          </div>
                        )}
                      </th>
                    ))}
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-200">
                  {timetableGrid.timeSlots.map((slot) => {
                    if (slot.isBreak === 1) {
                      return (
                        <tr key={slot.id} className="bg-amber-50/50">
                          <td className="p-2.5 text-center border-r border-gray-200 font-medium text-amber-900 bg-amber-100/40">
                            <div className="flex items-center justify-center gap-1.5 text-xs font-semibold">
                              <Coffee className="h-3.5 w-3.5" />
                              <span>{slot.name}</span>
                            </div>
                            <div className="text-[10px] text-amber-700 font-mono mt-0.5">
                              {slot.startTime} - {slot.endTime}
                            </div>
                          </td>
                          <td
                            colSpan={timetableGrid.days.length}
                            className="p-2.5 text-center text-xs font-semibold text-amber-800 tracking-wider"
                          >
                            --- {slot.name} ({slot.startTime} - {slot.endTime}) ---
                          </td>
                        </tr>
                      );
                    }

                    return (
                      <tr key={slot.id} className="hover:bg-gray-50/30 transition-colors">
                        {/* Time Slot Header Column */}
                        <td className="p-3 text-center border-r border-gray-200 bg-gray-50/50">
                          <div className="font-semibold text-gray-900 text-xs">{slot.name}</div>
                          <div className="text-[11px] text-gray-500 font-mono mt-0.5">
                            {slot.startTime} - {slot.endTime}
                          </div>
                        </td>

                        {/* Days Columns */}
                        {timetableGrid.days.map((day) => {
                          const entry = getCellEntry(day, slot.id);

                          return (
                            <td
                              key={day}
                              onClick={() => handleCellClick(day, slot, entry)}
                              className={`p-2 border-r border-gray-200 align-top transition-all ${
                                activeTab === 'CLASS'
                                  ? 'cursor-pointer hover:bg-indigo-50/40'
                                  : ''
                              }`}
                            >
                              {entry ? (
                                <div className="group relative rounded-xl bg-indigo-50/90 p-2.5 border border-indigo-200/80 shadow-xs hover:border-indigo-300 hover:shadow-sm transition-all space-y-1">
                                  <div className="flex items-center justify-between">
                                    <span className="font-bold text-indigo-950 text-xs">
                                      {entry.subjectNameKm}
                                    </span>
                                    <span className="text-[10px] bg-indigo-200/60 text-indigo-800 font-mono px-1.5 py-0.5 rounded">
                                      {entry.subjectCode}
                                    </span>
                                  </div>

                                  {activeTab !== 'TEACHER' && entry.teacherNameKm && (
                                    <div className="text-xs text-gray-700 flex items-center gap-1">
                                      <User className="h-3 w-3 text-gray-400 shrink-0" />
                                      <span className="truncate">{entry.teacherNameKm}</span>
                                    </div>
                                  )}

                                  {activeTab !== 'CLASS' && entry.className && (
                                    <div className="text-xs text-indigo-700 font-semibold flex items-center gap-1">
                                      <School className="h-3 w-3 text-indigo-500 shrink-0" />
                                      <span>{entry.className}</span>
                                    </div>
                                  )}

                                  {activeTab !== 'ROOM' && entry.roomName && (
                                    <div className="text-[11px] text-gray-500 flex items-center gap-1">
                                      <DoorOpen className="h-3 w-3 text-gray-400 shrink-0" />
                                      <span>{entry.roomName}</span>
                                    </div>
                                  )}

                                  {activeTab === 'CLASS' && (
                                    <div className="absolute top-1 right-1 opacity-0 group-hover:opacity-100 transition-opacity bg-white/90 rounded p-1 shadow-xs">
                                      <Edit2 className="h-3 w-3 text-indigo-600" />
                                    </div>
                                  )}
                                </div>
                              ) : activeTab === 'CLASS' ? (
                                <div className="flex h-16 w-full items-center justify-center rounded-xl border border-dashed border-gray-200 bg-gray-50/30 text-gray-300 opacity-60 hover:opacity-100 hover:border-indigo-300 hover:bg-indigo-50/20 transition-all">
                                  <Plus className="h-4 w-4" />
                                </div>
                              ) : (
                                <div className="h-16 w-full flex items-center justify-center text-xs text-gray-300">
                                  -
                                </div>
                              )}
                            </td>
                          );
                        })}
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {/* ========================================================================= */}
      {/* VIEW: Time Slots Setup Tab */}
      {/* ========================================================================= */}
      {activeTab === 'SLOTS' && (
        <div className="space-y-4">
          {/* Sub-filter by shift */}
          <div className="flex items-center gap-2">
            <span className="text-xs font-medium text-gray-500">ច្រោះតាមវេន៖</span>
            <div className="flex rounded-xl bg-gray-100 p-1 text-xs">
              {['ALL', 'MORNING', 'AFTERNOON', 'EVENING'].map((shiftKey) => (
                <button
                  key={shiftKey}
                  onClick={() => setSlotShiftFilter(shiftKey)}
                  className={`rounded-lg px-3 py-1 font-medium transition-colors ${
                    slotShiftFilter === shiftKey
                      ? 'bg-white text-indigo-600 shadow-xs'
                      : 'text-gray-600 hover:text-gray-900'
                  }`}
                >
                  {shiftKey === 'ALL'
                    ? 'ទាំងអស់'
                    : shiftKey === 'MORNING'
                    ? 'ពេលព្រឹក'
                    : shiftKey === 'AFTERNOON'
                    ? 'ពេលរសៀល'
                    : 'ពេលល្ងាច'}
                </button>
              ))}
            </div>
          </div>

          <div className="rounded-2xl border border-gray-200 bg-white shadow-sm overflow-hidden">
            {isSlotsLoading ? (
              <div className="flex items-center justify-center p-12 text-gray-400">
                <Clock className="h-6 w-6 animate-spin text-indigo-600 mr-2" />
                <span>កំពុងទាញយកបញ្ជីម៉ោងសិក្សា...</span>
              </div>
            ) : allTimeSlots.length === 0 ? (
              <div className="p-12 text-center text-gray-400 space-y-2">
                <Clock className="h-10 w-10 mx-auto text-gray-300" />
                <p className="text-sm font-medium text-gray-600">មិនមានម៉ោងសិក្សាក្នុងវេននេះឡើយ</p>
              </div>
            ) : (
              <table className="w-full border-collapse text-left text-sm">
                <thead>
                  <tr className="bg-gray-50 text-gray-700 border-b border-gray-200">
                    <th className="p-3.5 font-bold text-center w-16">លំដាប់</th>
                    <th className="p-3.5 font-bold">ឈ្មោះម៉ោងសិក្សា</th>
                    <th className="p-3.5 font-bold">ម៉ោងចាប់ផ្តើម - បញ្ចប់</th>
                    <th className="p-3.5 font-bold">វេនសិក្សា</th>
                    <th className="p-3.5 font-bold text-center">ប្រភេទ</th>
                    <th className="p-3.5 font-bold text-right">សកម្មភាព</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-200">
                  {allTimeSlots.map((slot) => (
                    <tr key={slot.id} className="hover:bg-gray-50/50 transition-colors">
                      <td className="p-3.5 text-center font-mono text-gray-500 text-xs">
                        {slot.sortOrder}
                      </td>
                      <td className="p-3.5 font-semibold text-gray-900">
                        {slot.name}
                      </td>
                      <td className="p-3.5 font-mono text-xs text-gray-600">
                        {slot.startTime} - {slot.endTime}
                      </td>
                      <td className="p-3.5">
                        <span
                          className={`inline-flex items-center rounded-lg px-2.5 py-0.5 text-xs font-medium ${
                            slot.shift === 'MORNING'
                              ? 'bg-sky-50 text-sky-700 border border-sky-200'
                              : slot.shift === 'AFTERNOON'
                              ? 'bg-amber-50 text-amber-700 border border-amber-200'
                              : 'bg-purple-50 text-purple-700 border border-purple-200'
                          }`}
                        >
                          {slot.shift === 'MORNING'
                            ? 'ពេលព្រឹក'
                            : slot.shift === 'AFTERNOON'
                            ? 'ពេលរសៀល'
                            : 'ពេលល្ងាច'}
                        </span>
                      </td>
                      <td className="p-3.5 text-center">
                        {slot.isBreak === 1 ? (
                          <span className="inline-flex items-center gap-1 rounded-lg bg-orange-50 px-2 py-0.5 text-xs font-medium text-orange-700 border border-orange-200">
                            <Coffee className="h-3 w-3" />
                            <span>ម៉ោងសម្រាក</span>
                          </span>
                        ) : (
                          <span className="inline-flex items-center rounded-lg bg-emerald-50 px-2 py-0.5 text-xs font-medium text-emerald-700 border border-emerald-200">
                            ម៉ោងសិក្សា
                          </span>
                        )}
                      </td>
                      <td className="p-3.5 text-right">
                        <div className="flex items-center justify-end gap-2">
                          <button
                            onClick={() => {
                              setSlotToEdit(slot);
                              setIsTimeSlotModalOpen(true);
                            }}
                            className="rounded-lg p-1.5 text-gray-400 hover:bg-gray-100 hover:text-indigo-600 transition-colors"
                            title="កែប្រែ"
                          >
                            <Edit2 className="h-4 w-4" />
                          </button>
                          <button
                            onClick={() => {
                              if (confirm(`តើអ្នកប្រាកដជាចង់លុប "${slot.name}" ដែរឬទេ?`)) {
                                deleteTimeSlotMutation.mutate(slot.id);
                              }
                            }}
                            className="rounded-lg p-1.5 text-gray-400 hover:bg-red-50 hover:text-red-600 transition-colors"
                            title="លុប"
                          >
                            <Trash2 className="h-4 w-4" />
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        </div>
      )}

      {/* ===================== */}
      {/* Modals */}
      {/* ===================== */}

      {/* 1. Time Slot Setup Modal */}
      <TimeSlotModal
        isOpen={isTimeSlotModalOpen}
        onClose={() => {
          setIsTimeSlotModalOpen(false);
          setSlotToEdit(null);
        }}
        onSubmit={async (data) => {
          await saveTimeSlotMutation.mutateAsync(data);
        }}
        slotToEdit={slotToEdit}
        defaultShift={slotShiftFilter !== 'ALL' ? slotShiftFilter : 'MORNING'}
        isLoading={saveTimeSlotMutation.isPending}
        error={saveTimeSlotMutation.error ? (saveTimeSlotMutation.error as any)?.response?.data?.messageKh : null}
      />

      {/* 2. Assign / Edit Timetable Entry Modal */}
      <TimetableEntryModal
        isOpen={isEntryModalOpen}
        onClose={() => {
          setIsEntryModalOpen(false);
          setEntryToEdit(null);
        }}
        onSubmit={async (data) => {
          await saveEntryMutation.mutateAsync(data);
        }}
        onDelete={async (id) => {
          await deleteEntryMutation.mutateAsync(id);
        }}
        entryToEdit={entryToEdit}
        selectedDay={selectedDay}
        selectedSlot={selectedSlot}
        classId={Number(selectedClassId)}
        className={currentClassName}
        assignedSubjects={classDetail?.subjects || []}
        teachers={teachers}
        rooms={rooms}
        isLoading={saveEntryMutation.isPending || deleteEntryMutation.isPending}
        error={saveEntryMutation.error ? (saveEntryMutation.error as any)?.response?.data?.messageKh : null}
      />

      {/* 3. Print Timetable Modal */}
      <TimetablePrintModal
        isOpen={isPrintModalOpen}
        onClose={() => setIsPrintModalOpen(false)}
        gridData={timetableGrid || null}
      />
    </div>
  );
};
