import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { classroomApi } from '../../api/classroom';
import { academicYearsApi } from '../../api/academicYears';
import { levelsApi } from '../../api/levels';
import {
  SchoolClassDto,
  RoomDto,
  CreateClassRequest,
  UpdateClassRequest,
  CreateRoomRequest,
  UpdateRoomRequest,
  GradeDto,
} from '../../types';
import { ClassModal } from './ClassModal';
import { RoomModal } from './RoomModal';
import { SubjectAssignmentModal } from './SubjectAssignmentModal';
import { CopyClassesModal } from './CopyClassesModal';
import {
  School,
  DoorOpen,
  Plus,
  Search,
  Edit2,
  Trash2,
  AlertCircle,
  CheckCircle2,
  Copy,
  Layers,
  Users,
  Clock,
  Sparkles,
} from 'lucide-react';

export const ClassRoomPage: React.FC = () => {
  const queryClient = useQueryClient();

  // Active Tab: 'classes' | 'rooms'
  const [activeTab, setActiveTab] = useState<'classes' | 'rooms'>('classes');

  // Filters for Classes
  const [classKeyword, setClassKeyword] = useState('');
  const [selectedYearId, setSelectedYearId] = useState<number | undefined>(undefined);
  const [selectedGradeId, setSelectedGradeId] = useState<number | undefined>(undefined);
  const [selectedShift, setSelectedShift] = useState<string>('');
  const [classPage, setClassPage] = useState(0);

  // Filters for Rooms
  const [roomKeyword, setRoomKeyword] = useState('');
  const [roomTypeFilter, setRoomTypeFilter] = useState('');
  const [roomPage, setRoomPage] = useState(0);

  // Class Modals
  const [isClassModalOpen, setIsClassModalOpen] = useState(false);
  const [classToEdit, setClassToEdit] = useState<SchoolClassDto | null>(null);
  const [classModalError, setClassModalError] = useState<string | null>(null);
  const [deleteConfirmClass, setDeleteConfirmClass] = useState<SchoolClassDto | null>(null);

  // Room Modals
  const [isRoomModalOpen, setIsRoomModalOpen] = useState(false);
  const [roomToEdit, setRoomToEdit] = useState<RoomDto | null>(null);
  const [roomModalError, setRoomModalError] = useState<string | null>(null);
  const [deleteConfirmRoom, setDeleteConfirmRoom] = useState<RoomDto | null>(null);

  // Assignment Matrix Modal
  const [assignmentModalClass, setAssignmentModalClass] = useState<SchoolClassDto | null>(null);

  // Copy Classes Modal
  const [isCopyModalOpen, setIsCopyModalOpen] = useState(false);

  // Feedback Toasts
  const [actionSuccess, setActionSuccess] = useState<string | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);

  // Fetch Academic Years
  const { data: yearsData } = useQuery({
    queryKey: ['academic-years-all'],
    queryFn: () => academicYearsApi.searchAcademicYears({ size: 100 }),
  });
  const academicYears = yearsData?.content || [];

  // Fetch Grades
  const { data: gradesData } = useQuery({
    queryKey: ['grades-all'],
    queryFn: async () => {
      const levels = await levelsApi.getAllLevels();
      const allGrades: GradeDto[] = [];
      for (const lvl of levels) {
        if (lvl.grades) {
          allGrades.push(...lvl.grades);
        }
      }
      return allGrades;
    },
  });
  const grades = gradesData || [];

  // Fetch Active Rooms for dropdown
  const { data: activeRoomsData } = useQuery({
    queryKey: ['rooms-active'],
    queryFn: () => classroomApi.getActiveRooms(),
  });
  const activeRooms = activeRoomsData || [];

  // Fetch Teachers for dropdown
  const { data: teachersData } = useQuery({
    queryKey: ['teachers-active'],
    queryFn: () => classroomApi.getActiveTeachers(),
  });
  const teachers = teachersData || [];

  // Fetch All Subjects for assignment matrix
  const { data: allSubjectsData } = useQuery({
    queryKey: ['subjects-all'],
    queryFn: () => classroomApi.getAllSubjects(),
  });
  const allSubjects = allSubjectsData || [];

  // Fetch Classes
  const { data: classesData, isLoading: isClassesLoading } = useQuery({
    queryKey: ['classes', classKeyword, selectedYearId, selectedGradeId, selectedShift, classPage],
    queryFn: () =>
      classroomApi.getClasses({
        keyword: classKeyword,
        academicYearId: selectedYearId,
        gradeId: selectedGradeId,
        shift: selectedShift || undefined,
        page: classPage,
        size: 15,
      }),
    enabled: activeTab === 'classes',
  });
  const classesList = classesData?.content || [];
  const classTotalPages = classesData?.totalPages || 0;
  const classTotalElements = classesData?.totalElements || 0;

  // Fetch Rooms
  const { data: roomsData, isLoading: isRoomsLoading } = useQuery({
    queryKey: ['rooms', roomKeyword, roomTypeFilter, roomPage],
    queryFn: () =>
      classroomApi.getRooms({
        keyword: roomKeyword,
        type: roomTypeFilter || undefined,
        page: roomPage,
        size: 15,
      }),
    enabled: activeTab === 'rooms',
  });
  const roomsList = roomsData?.content || [];
  const roomTotalPages = roomsData?.totalPages || 0;
  const roomTotalElements = roomsData?.totalElements || 0;

  // Set default selected year to current year if unset
  React.useEffect(() => {
    if (academicYears.length > 0 && selectedYearId === undefined) {
      const current = academicYears.find((y) => y.isCurrent === 1);
      if (current) {
        setSelectedYearId(current.id);
      }
    }
  }, [academicYears, selectedYearId]);

  // Mutations for Class
  const createClassMutation = useMutation({
    mutationFn: (data: CreateClassRequest) => classroomApi.createClass(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['classes'] });
      queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
      setIsClassModalOpen(false);
      setActionSuccess('បានបង្កើតថ្នាក់រៀនថ្មីដោយជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      const msg = err.response?.data?.messageKh || err.message || 'មានបញ្ហាក្នុងការបង្កើតថ្នាក់រៀន';
      setClassModalError(msg);
    },
  });

  const updateClassMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: UpdateClassRequest }) =>
      classroomApi.updateClass(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['classes'] });
      setIsClassModalOpen(false);
      setClassToEdit(null);
      setActionSuccess('បានកែប្រែព័ត៌មានថ្នាក់រៀនដោយជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      const msg = err.response?.data?.messageKh || err.message || 'មានបញ្ហាក្នុងការកែប្រែថ្នាក់រៀន';
      setClassModalError(msg);
    },
  });

  const deleteClassMutation = useMutation({
    mutationFn: (id: number) => classroomApi.deleteClass(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['classes'] });
      queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
      setDeleteConfirmClass(null);
      setActionSuccess('បានលុបថ្នាក់រៀនដោយជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      const msg = err.response?.data?.messageKh || err.message || 'មិនអាចលុបថ្នាក់រៀនបានឡើយ';
      setActionError(msg);
      setDeleteConfirmClass(null);
      setTimeout(() => setActionError(null), 5000);
    },
  });

  // Mutations for Room
  const createRoomMutation = useMutation({
    mutationFn: (data: CreateRoomRequest) => classroomApi.createRoom(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['rooms'] });
      queryClient.invalidateQueries({ queryKey: ['rooms-active'] });
      queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
      setIsRoomModalOpen(false);
      setActionSuccess('បានបង្កើតបន្ទប់ថ្មីដោយជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      const msg = err.response?.data?.messageKh || err.message || 'មានបញ្ហាក្នុងការបង្កើតបន្ទប់';
      setRoomModalError(msg);
    },
  });

  const updateRoomMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: UpdateRoomRequest }) =>
      classroomApi.updateRoom(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['rooms'] });
      queryClient.invalidateQueries({ queryKey: ['rooms-active'] });
      setIsRoomModalOpen(false);
      setRoomToEdit(null);
      setActionSuccess('បានកែប្រែព័ត៌មានបន្ទប់ដោយជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      const msg = err.response?.data?.messageKh || err.message || 'មានបញ្ហាក្នុងការកែប្រែបន្ទប់';
      setRoomModalError(msg);
    },
  });

  const deleteRoomMutation = useMutation({
    mutationFn: (id: number) => classroomApi.deleteRoom(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['rooms'] });
      queryClient.invalidateQueries({ queryKey: ['rooms-active'] });
      queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
      setDeleteConfirmRoom(null);
      setActionSuccess('បានលុបបន្ទប់ដោយជោគជ័យ!');
      setTimeout(() => setActionSuccess(null), 4000);
    },
    onError: (err: any) => {
      const msg = err.response?.data?.messageKh || err.message || 'មិនអាចលុបបន្ទប់នេះបានឡើយ';
      setActionError(msg);
      setDeleteConfirmRoom(null);
      setTimeout(() => setActionError(null), 5000);
    },
  });

  const handleClassSubmit = async (data: CreateClassRequest | UpdateClassRequest) => {
    setClassModalError(null);
    if (classToEdit) {
      await updateClassMutation.mutateAsync({ id: classToEdit.id, data: data as UpdateClassRequest });
    } else {
      await createClassMutation.mutateAsync(data as CreateClassRequest);
    }
  };

  const handleRoomSubmit = async (data: CreateRoomRequest | UpdateRoomRequest) => {
    setRoomModalError(null);
    if (roomToEdit) {
      await updateRoomMutation.mutateAsync({ id: roomToEdit.id, data: data as UpdateRoomRequest });
    } else {
      await createRoomMutation.mutateAsync(data as CreateRoomRequest);
    }
  };

  const getShiftBadge = (shift: string) => {
    switch (shift) {
      case 'MORNING':
        return (
          <span className="inline-flex items-center space-x-1 rounded-full bg-amber-50 px-2.5 py-0.5 text-xs font-semibold text-amber-700">
            <Clock className="h-3 w-3" />
            <span>ព្រឹក</span>
          </span>
        );
      case 'AFTERNOON':
        return (
          <span className="inline-flex items-center space-x-1 rounded-full bg-blue-50 px-2.5 py-0.5 text-xs font-semibold text-blue-700">
            <Clock className="h-3 w-3" />
            <span>រសៀល</span>
          </span>
        );
      case 'EVENING':
        return (
          <span className="inline-flex items-center space-x-1 rounded-full bg-purple-50 px-2.5 py-0.5 text-xs font-semibold text-purple-700">
            <Clock className="h-3 w-3" />
            <span>យប់</span>
          </span>
        );
      default:
        return <span>{shift}</span>;
    }
  };

  const getRoomTypeBadge = (type: string) => {
    switch (type) {
      case 'CLASSROOM':
        return <span className="rounded bg-indigo-50 px-2 py-0.5 text-xs font-medium text-indigo-700">បន្ទប់រៀនទូទៅ</span>;
      case 'LAB':
        return <span className="rounded bg-emerald-50 px-2 py-0.5 text-xs font-medium text-emerald-700">បន្ទប់ពិសោធន៍</span>;
      case 'LIBRARY':
        return <span className="rounded bg-amber-50 px-2 py-0.5 text-xs font-medium text-amber-700">បណ្ណាល័យ</span>;
      default:
        return <span className="rounded bg-gray-100 px-2 py-0.5 text-xs font-medium text-gray-700">ផ្សេងៗ</span>;
    }
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col justify-between gap-4 md:flex-row md:items-center">
        <div>
          <h1 className="flex items-center space-x-2 text-2xl font-bold text-gray-800">
            <School className="h-7 w-7 text-indigo-600" />
            <span>ថ្នាក់រៀន & បន្ទប់ (Classes & Rooms)</span>
          </h1>
          <p className="mt-1 text-sm text-gray-500">
            គ្រប់គ្រងថ្នាក់រៀនតាមឆ្នាំសិក្សា បន្ទប់រៀន និងចាត់ចែងមុខវិជ្ជា/គ្រូបង្រៀន
          </p>
        </div>

        {/* Action Buttons based on active tab */}
        <div className="flex items-center space-x-3">
          {activeTab === 'classes' ? (
            <>
              <button
                onClick={() => setIsCopyModalOpen(true)}
                className="flex items-center space-x-2 rounded-xl border border-indigo-200 bg-indigo-50/50 px-4 py-2.5 text-sm font-medium text-indigo-700 hover:bg-indigo-100 transition-colors"
              >
                <Copy className="h-4 w-4" />
                <span>ចម្លងថ្នាក់ពីឆ្នាំមុន</span>
              </button>
              <button
                onClick={() => {
                  setClassToEdit(null);
                  setClassModalError(null);
                  setIsClassModalOpen(true);
                }}
                className="flex items-center space-x-2 rounded-xl bg-indigo-600 px-4 py-2.5 text-sm font-medium text-white shadow-sm hover:bg-indigo-700 transition-colors"
              >
                <Plus className="h-4 w-4" />
                <span>បន្ថែមថ្នាក់ថ្មី</span>
              </button>
            </>
          ) : (
            <button
              onClick={() => {
                setRoomToEdit(null);
                setRoomModalError(null);
                setIsRoomModalOpen(true);
              }}
              className="flex items-center space-x-2 rounded-xl bg-indigo-600 px-4 py-2.5 text-sm font-medium text-white shadow-sm hover:bg-indigo-700 transition-colors"
            >
              <Plus className="h-4 w-4" />
              <span>បន្ថែមបន្ទប់ថ្មី</span>
            </button>
          )}
        </div>
      </div>

      {/* Tabs */}
      <div className="flex border-b border-gray-200">
        <button
          onClick={() => setActiveTab('classes')}
          className={`flex items-center space-x-2 border-b-2 px-6 py-3 text-sm font-semibold transition-colors ${
            activeTab === 'classes'
              ? 'border-indigo-600 text-indigo-600'
              : 'border-transparent text-gray-500 hover:text-gray-700'
          }`}
        >
          <School className="h-4 w-4" />
          <span>ថ្នាក់រៀន (Classes)</span>
          <span className="rounded-full bg-indigo-100 px-2 py-0.5 text-xs text-indigo-700 font-bold">
            {classTotalElements}
          </span>
        </button>

        <button
          onClick={() => setActiveTab('rooms')}
          className={`flex items-center space-x-2 border-b-2 px-6 py-3 text-sm font-semibold transition-colors ${
            activeTab === 'rooms'
              ? 'border-indigo-600 text-indigo-600'
              : 'border-transparent text-gray-500 hover:text-gray-700'
          }`}
        >
          <DoorOpen className="h-4 w-4" />
          <span>បន្ទប់រៀន (Rooms)</span>
          <span className="rounded-full bg-gray-100 px-2 py-0.5 text-xs text-gray-700 font-bold">
            {roomTotalElements}
          </span>
        </button>
      </div>

      {/* Alerts */}
      {actionSuccess && (
        <div className="flex items-center space-x-2 rounded-xl border border-emerald-200 bg-emerald-50 p-4 text-sm text-emerald-700 shadow-sm">
          <CheckCircle2 className="h-5 w-5 shrink-0" />
          <span>{actionSuccess}</span>
        </div>
      )}

      {actionError && (
        <div className="flex items-center space-x-2 rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700 shadow-sm">
          <AlertCircle className="h-5 w-5 shrink-0" />
          <span>{actionError}</span>
        </div>
      )}

      {/* TAB 1: CLASSES */}
      {activeTab === 'classes' && (
        <div className="space-y-4">
          {/* Filters Bar */}
          <div className="grid grid-cols-1 gap-3 rounded-2xl border border-gray-100 bg-white p-4 shadow-sm sm:grid-cols-2 lg:grid-cols-4">
            <div className="relative">
              <Search className="absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-gray-400" />
              <input
                type="text"
                value={classKeyword}
                onChange={(e) => {
                  setClassKeyword(e.target.value);
                  setClassPage(0);
                }}
                placeholder="ស្វែងរកឈ្មោះថ្នាក់..."
                className="w-full rounded-xl border border-gray-200 pl-10 pr-4 py-2 text-sm focus:border-indigo-500 focus:outline-none"
              />
            </div>

            <select
              value={selectedYearId || ''}
              onChange={(e) => {
                setSelectedYearId(e.target.value ? Number(e.target.value) : undefined);
                setClassPage(0);
              }}
              className="w-full rounded-xl border border-gray-200 px-3.5 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            >
              <option value="">-- គ្រប់ឆ្នាំសិក្សា --</option>
              {academicYears.map((y) => (
                <option key={y.id} value={y.id}>
                  {y.name} {y.isCurrent === 1 ? '(ឆ្នាំបច្ចុប្បន្ន)' : ''}
                </option>
              ))}
            </select>

            <select
              value={selectedGradeId || ''}
              onChange={(e) => {
                setSelectedGradeId(e.target.value ? Number(e.target.value) : undefined);
                setClassPage(0);
              }}
              className="w-full rounded-xl border border-gray-200 px-3.5 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            >
              <option value="">-- គ្រប់កម្រិតថ្នាក់ --</option>
              {grades.map((g) => (
                <option key={g.id} value={g.id}>
                  {g.nameKm}
                </option>
              ))}
            </select>

            <select
              value={selectedShift}
              onChange={(e) => {
                setSelectedShift(e.target.value);
                setClassPage(0);
              }}
              className="w-full rounded-xl border border-gray-200 px-3.5 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            >
              <option value="">-- គ្រប់វេនសិក្សា --</option>
              <option value="MORNING">ពេលព្រឹក</option>
              <option value="AFTERNOON">ពេលរសៀល</option>
              <option value="EVENING">ពេលយប់</option>
            </select>
          </div>

          {/* Classes Table */}
          <div className="overflow-hidden rounded-2xl border border-gray-100 bg-white shadow-sm">
            <div className="overflow-x-auto">
              <table className="w-full text-left text-sm text-gray-600">
                <thead className="border-b border-gray-100 bg-gray-50/75 text-xs font-semibold uppercase text-gray-500">
                  <tr>
                    <th className="px-6 py-4">ឈ្មោះថ្នាក់រៀន</th>
                    <th className="px-6 py-4">កម្រិតថ្នាក់</th>
                    <th className="px-6 py-4">ឆ្នាំសិក្សា</th>
                    <th className="px-6 py-4">បន្ទប់រៀន</th>
                    <th className="px-6 py-4">គ្រូបន្ទុកថ្នាក់</th>
                    <th className="px-6 py-4 text-center">ចំណុះ</th>
                    <th className="px-6 py-4 text-center">វេន</th>
                    <th className="px-6 py-4 text-center">មុខវិជ្ជា</th>
                    <th className="px-6 py-4 text-right">សកម្មភាព</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100">
                  {isClassesLoading ? (
                    <tr>
                      <td colSpan={9} className="py-12 text-center text-gray-400">
                        <div className="flex items-center justify-center space-x-2">
                          <div className="h-5 w-5 animate-spin rounded-full border-2 border-indigo-600 border-t-transparent" />
                          <span>កំពុងទាញយកទិន្នន័យ...</span>
                        </div>
                      </td>
                    </tr>
                  ) : classesList.length === 0 ? (
                    <tr>
                      <td colSpan={9} className="py-12 text-center text-gray-400">
                        <School className="mx-auto mb-2 h-8 w-8 text-gray-300" />
                        <span>មិនមានទិន្នន័យថ្នាក់រៀនឡើយ</span>
                      </td>
                    </tr>
                  ) : (
                    classesList.map((cls) => (
                      <tr key={cls.id} className="hover:bg-gray-50/50 transition-colors">
                        <td className="px-6 py-4">
                          <div className="font-bold text-gray-900">{cls.name}</div>
                        </td>
                        <td className="px-6 py-4">
                          <span className="font-medium text-gray-700">{cls.gradeName}</span>
                        </td>
                        <td className="px-6 py-4 text-xs text-gray-500">{cls.academicYearName}</td>
                        <td className="px-6 py-4">
                          {cls.roomName ? (
                            <span className="inline-flex items-center space-x-1 rounded-md bg-gray-100 px-2.5 py-1 text-xs font-medium text-gray-700">
                              <DoorOpen className="h-3 w-3 text-gray-500" />
                              <span>{cls.roomName}</span>
                            </span>
                          ) : (
                            <span className="text-xs text-gray-400 italic">មិនទាន់កំណត់</span>
                          )}
                        </td>
                        <td className="px-6 py-4">
                          {cls.homeroomTeacherName ? (
                            <span className="font-medium text-indigo-700">
                              {cls.homeroomTeacherName}
                            </span>
                          ) : (
                            <span className="text-xs text-gray-400 italic">មិនទាន់ចាត់តាំង</span>
                          )}
                        </td>
                        <td className="px-6 py-4 text-center">
                          <span className="rounded bg-gray-100 px-2 py-0.5 text-xs font-semibold text-gray-700">
                            {cls.capacity} នាក់
                          </span>
                        </td>
                        <td className="px-6 py-4 text-center">{getShiftBadge(cls.shift)}</td>
                        <td className="px-6 py-4 text-center">
                          <button
                            onClick={() => setAssignmentModalClass(cls)}
                            className="inline-flex items-center space-x-1 rounded-full bg-indigo-50 px-2.5 py-1 text-xs font-semibold text-indigo-700 hover:bg-indigo-100"
                          >
                            <Layers className="h-3 w-3" />
                            <span>{cls.subjectCount || 0} មុខវិជ្ជា</span>
                          </button>
                        </td>
                        <td className="px-6 py-4 text-right">
                          <div className="flex items-center justify-end space-x-1">
                            <button
                              onClick={() => setAssignmentModalClass(cls)}
                              title="ចាត់ចែងមុខវិជ្ជា & គ្រូ"
                              className="rounded-lg p-1.5 text-indigo-600 hover:bg-indigo-50"
                            >
                              <Layers className="h-4 w-4" />
                            </button>
                            <button
                              onClick={() => {
                                setClassToEdit(cls);
                                setClassModalError(null);
                                setIsClassModalOpen(true);
                              }}
                              title="កែប្រែ"
                              className="rounded-lg p-1.5 text-gray-400 hover:bg-indigo-50 hover:text-indigo-600"
                            >
                              <Edit2 className="h-4 w-4" />
                            </button>
                            <button
                              onClick={() => setDeleteConfirmClass(cls)}
                              title="លុប"
                              className="rounded-lg p-1.5 text-gray-400 hover:bg-red-50 hover:text-red-600"
                            >
                              <Trash2 className="h-4 w-4" />
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>

            {/* Pagination */}
            {classTotalPages > 1 && (
              <div className="flex items-center justify-between border-t border-gray-100 px-6 py-3 text-sm text-gray-500">
                <span>
                  បង្ហាញ {classesList.length} ក្នុងចំណោម {classTotalElements} ថ្នាក់
                </span>
                <div className="flex items-center space-x-2">
                  <button
                    onClick={() => setClassPage((p) => Math.max(p - 1, 0))}
                    disabled={classPage === 0}
                    className="rounded-lg border border-gray-200 px-3 py-1 text-xs font-medium hover:bg-gray-50 disabled:opacity-40"
                  >
                    មុន
                  </button>
                  <span className="text-xs">
                    ទំព័រ {classPage + 1} នៃ {classTotalPages}
                  </span>
                  <button
                    onClick={() => setClassPage((p) => Math.min(p + 1, classTotalPages - 1))}
                    disabled={classPage >= classTotalPages - 1}
                    className="rounded-lg border border-gray-200 px-3 py-1 text-xs font-medium hover:bg-gray-50 disabled:opacity-40"
                  >
                    បន្ទាប់
                  </button>
                </div>
              </div>
            )}
          </div>
        </div>
      )}

      {/* TAB 2: ROOMS */}
      {activeTab === 'rooms' && (
        <div className="space-y-4">
          {/* Filters Bar */}
          <div className="grid grid-cols-1 gap-3 rounded-2xl border border-gray-100 bg-white p-4 shadow-sm sm:grid-cols-2 lg:grid-cols-3">
            <div className="relative">
              <Search className="absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-gray-400" />
              <input
                type="text"
                value={roomKeyword}
                onChange={(e) => {
                  setRoomKeyword(e.target.value);
                  setRoomPage(0);
                }}
                placeholder="ស្វែងរកឈ្មោះបន្ទប់..."
                className="w-full rounded-xl border border-gray-200 pl-10 pr-4 py-2 text-sm focus:border-indigo-500 focus:outline-none"
              />
            </div>

            <select
              value={roomTypeFilter}
              onChange={(e) => {
                setRoomTypeFilter(e.target.value);
                setRoomPage(0);
              }}
              className="w-full rounded-xl border border-gray-200 px-3.5 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            >
              <option value="">-- គ្រប់ប្រភេទបន្ទប់ --</option>
              <option value="CLASSROOM">បន្ទប់រៀនទូទៅ</option>
              <option value="LAB">បន្ទប់ពិសោធន៍</option>
              <option value="LIBRARY">បណ្ណាល័យ</option>
              <option value="OTHER">ផ្សេងៗ</option>
            </select>
          </div>

          {/* Rooms Table */}
          <div className="overflow-hidden rounded-2xl border border-gray-100 bg-white shadow-sm">
            <div className="overflow-x-auto">
              <table className="w-full text-left text-sm text-gray-600">
                <thead className="border-b border-gray-100 bg-gray-50/75 text-xs font-semibold uppercase text-gray-500">
                  <tr>
                    <th className="px-6 py-4">ឈ្មោះបន្ទប់</th>
                    <th className="px-6 py-4">ប្រភេទ</th>
                    <th className="px-6 py-4 text-center">ចំណុះ (សិស្ស)</th>
                    <th className="px-6 py-4 text-center">ស្ថានភាព</th>
                    <th className="px-6 py-4 text-right">សកម្មភាព</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100">
                  {isRoomsLoading ? (
                    <tr>
                      <td colSpan={5} className="py-12 text-center text-gray-400">
                        <div className="flex items-center justify-center space-x-2">
                          <div className="h-5 w-5 animate-spin rounded-full border-2 border-indigo-600 border-t-transparent" />
                          <span>កំពុងទាញយកទិន្នន័យ...</span>
                        </div>
                      </td>
                    </tr>
                  ) : roomsList.length === 0 ? (
                    <tr>
                      <td colSpan={5} className="py-12 text-center text-gray-400">
                        <DoorOpen className="mx-auto mb-2 h-8 w-8 text-gray-300" />
                        <span>មិនមានទិន្នន័យបន្ទប់រៀនឡើយ</span>
                      </td>
                    </tr>
                  ) : (
                    roomsList.map((room) => (
                      <tr key={room.id} className="hover:bg-gray-50/50 transition-colors">
                        <td className="px-6 py-4 font-semibold text-gray-900">{room.name}</td>
                        <td className="px-6 py-4">{getRoomTypeBadge(room.type)}</td>
                        <td className="px-6 py-4 text-center">
                          <span className="rounded bg-gray-100 px-2 py-0.5 text-xs font-semibold text-gray-700">
                            {room.capacity} នាក់
                          </span>
                        </td>
                        <td className="px-6 py-4 text-center">
                          {room.isActive === 1 ? (
                            <span className="rounded-full bg-emerald-50 px-2.5 py-0.5 text-xs font-semibold text-emerald-700">
                              ដំណើរការ
                            </span>
                          ) : (
                            <span className="rounded-full bg-gray-100 px-2.5 py-0.5 text-xs font-semibold text-gray-600">
                              ផ្អាក
                            </span>
                          )}
                        </td>
                        <td className="px-6 py-4 text-right">
                          <div className="flex items-center justify-end space-x-2">
                            <button
                              onClick={() => {
                                setRoomToEdit(room);
                                setRoomModalError(null);
                                setIsRoomModalOpen(true);
                              }}
                              title="កែប្រែ"
                              className="rounded-lg p-1.5 text-gray-400 hover:bg-indigo-50 hover:text-indigo-600"
                            >
                              <Edit2 className="h-4 w-4" />
                            </button>
                            <button
                              onClick={() => setDeleteConfirmRoom(room)}
                              title="លុប"
                              className="rounded-lg p-1.5 text-gray-400 hover:bg-red-50 hover:text-red-600"
                            >
                              <Trash2 className="h-4 w-4" />
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>

            {/* Pagination */}
            {roomTotalPages > 1 && (
              <div className="flex items-center justify-between border-t border-gray-100 px-6 py-3 text-sm text-gray-500">
                <span>
                  បង្ហាញ {roomsList.length} ក្នុងចំណោម {roomTotalElements} បន្ទប់
                </span>
                <div className="flex items-center space-x-2">
                  <button
                    onClick={() => setRoomPage((p) => Math.max(p - 1, 0))}
                    disabled={roomPage === 0}
                    className="rounded-lg border border-gray-200 px-3 py-1 text-xs font-medium hover:bg-gray-50 disabled:opacity-40"
                  >
                    មុន
                  </button>
                  <span className="text-xs">
                    ទំព័រ {roomPage + 1} នៃ {roomTotalPages}
                  </span>
                  <button
                    onClick={() => setRoomPage((p) => Math.min(p + 1, roomTotalPages - 1))}
                    disabled={roomPage >= roomTotalPages - 1}
                    className="rounded-lg border border-gray-200 px-3 py-1 text-xs font-medium hover:bg-gray-50 disabled:opacity-40"
                  >
                    បន្ទាប់
                  </button>
                </div>
              </div>
            )}
          </div>
        </div>
      )}

      {/* Class Modal */}
      <ClassModal
        isOpen={isClassModalOpen}
        onClose={() => setIsClassModalOpen(false)}
        onSubmit={handleClassSubmit}
        classToEdit={classToEdit}
        academicYears={academicYears}
        grades={grades}
        rooms={activeRooms}
        teachers={teachers}
        isLoading={createClassMutation.isPending || updateClassMutation.isPending}
        error={classModalError}
      />

      {/* Room Modal */}
      <RoomModal
        isOpen={isRoomModalOpen}
        onClose={() => setIsRoomModalOpen(false)}
        onSubmit={handleRoomSubmit}
        roomToEdit={roomToEdit}
        isLoading={createRoomMutation.isPending || updateRoomMutation.isPending}
        error={roomModalError}
      />

      {/* Subject Assignment Matrix Modal */}
      <SubjectAssignmentModal
        isOpen={!!assignmentModalClass}
        onClose={() => setAssignmentModalClass(null)}
        schoolClass={assignmentModalClass}
        allSubjects={allSubjects}
        teachers={teachers}
        onSaved={() => {
          queryClient.invalidateQueries({ queryKey: ['classes'] });
        }}
      />

      {/* Copy Classes Modal */}
      <CopyClassesModal
        isOpen={isCopyModalOpen}
        onClose={() => setIsCopyModalOpen(false)}
        academicYears={academicYears}
        onSuccess={() => {
          queryClient.invalidateQueries({ queryKey: ['classes'] });
          queryClient.invalidateQueries({ queryKey: ['menu-counts'] });
        }}
      />

      {/* Delete Class Confirmation Modal */}
      {deleteConfirmClass && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-50 p-4">
          <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-2xl">
            <div className="flex items-center space-x-3 text-red-600">
              <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-red-100">
                <Trash2 className="h-5 w-5" />
              </div>
              <h3 className="text-lg font-bold text-gray-800">បញ្ជាក់ការលុបថ្នាក់រៀន</h3>
            </div>
            <p className="mt-3 text-sm text-gray-600">
              តើអ្នកពិតជាចង់លុបថ្នាក់{' '}
              <strong className="text-gray-900">{deleteConfirmClass.name}</strong> នេះមែនឬទេ?
            </p>
            <div className="mt-6 flex items-center justify-end space-x-3">
              <button
                onClick={() => setDeleteConfirmClass(null)}
                className="rounded-xl border border-gray-200 px-4 py-2 text-sm font-medium text-gray-600 hover:bg-gray-50"
              >
                បោះបង់
              </button>
              <button
                onClick={() => deleteClassMutation.mutate(deleteConfirmClass.id)}
                disabled={deleteClassMutation.isPending}
                className="rounded-xl bg-red-600 px-4 py-2 text-sm font-medium text-white hover:bg-red-700 disabled:opacity-50"
              >
                {deleteClassMutation.isPending ? 'កំពុងលុប...' : 'យល់ព្រមលុប'}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Delete Room Confirmation Modal */}
      {deleteConfirmRoom && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-50 p-4">
          <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-2xl">
            <div className="flex items-center space-x-3 text-red-600">
              <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-red-100">
                <Trash2 className="h-5 w-5" />
              </div>
              <h3 className="text-lg font-bold text-gray-800">បញ្ជាក់ការលុបបន្ទប់រៀន</h3>
            </div>
            <p className="mt-3 text-sm text-gray-600">
              តើអ្នកពិតជាចង់លុបបន្ទប់{' '}
              <strong className="text-gray-900">{deleteConfirmRoom.name}</strong> នេះមែនឬទេ?
            </p>
            <div className="mt-6 flex items-center justify-end space-x-3">
              <button
                onClick={() => setDeleteConfirmRoom(null)}
                className="rounded-xl border border-gray-200 px-4 py-2 text-sm font-medium text-gray-600 hover:bg-gray-50"
              >
                បោះបង់
              </button>
              <button
                onClick={() => deleteRoomMutation.mutate(deleteConfirmRoom.id)}
                disabled={deleteRoomMutation.isPending}
                className="rounded-xl bg-red-600 px-4 py-2 text-sm font-medium text-white hover:bg-red-700 disabled:opacity-50"
              >
                {deleteRoomMutation.isPending ? 'កំពុងលុប...' : 'យល់ព្រមលុប'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
