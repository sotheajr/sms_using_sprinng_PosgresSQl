import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  Monitor,
  Calendar,
  Clock,
  Wrench,
  AlertTriangle,
  Plus,
  CheckCircle2,
  AlertCircle,
  X,
  User,
  Activity,
  Layers,
  Filter,
  Trash2,
  Check,
} from 'lucide-react';
import { labApi } from '../../api/lab';
import { classroomApi } from '../../api/classroom';
import { timetableApi } from '../../api/timetable';
import { staffApi } from '../../api/staff';
import {
  ComputerDto,
  CreateComputerRequest,
  LabBookingDto,
  CreateLabBookingRequest,
  LabUsageLogDto,
  CreateLabUsageLogRequest,
  LabIssueDto,
  CreateLabIssueRequest,
  ResolveLabIssueRequest,
  RoomDto,
  SchoolClassDto,
  TimeSlotDto,
  StaffDto,
} from '../../types';

export const ComputerLabPage: React.FC = () => {
  const queryClient = useQueryClient();

  // Active Tab: 'grid' | 'bookings' | 'usage' | 'issues'
  const [activeTab, setActiveTab] = useState<'grid' | 'bookings' | 'usage' | 'issues'>('grid');

  // Filters & Selected State
  const [selectedRoomId, setSelectedRoomId] = useState<number | ''>('');
  const [bookingDate, setBookingDate] = useState<string>(
    new Date().toISOString().split('T')[0]
  );
  const [issueStatusFilter, setIssueStatusFilter] = useState<string>('');

  // Modals
  const [isAddPcModalOpen, setIsAddPcModalOpen] = useState(false);
  const [isBookLabModalOpen, setIsBookLabModalOpen] = useState(false);
  const [isLogUsageModalOpen, setIsLogUsageModalOpen] = useState(false);
  const [isReportIssueModalOpen, setIsReportIssueModalOpen] = useState(false);
  const [resolvingIssue, setResolvingIssue] = useState<LabIssueDto | null>(null);
  const [resolutionNotes, setResolutionNotes] = useState('');
  const [selectedPcForStatus, setSelectedPcForStatus] = useState<ComputerDto | null>(null);

  // Notification
  const [notification, setNotification] = useState<{ type: 'success' | 'error'; message: string } | null>(null);
  const showNotification = (type: 'success' | 'error', message: string) => {
    setNotification({ type, message });
    setTimeout(() => setNotification(null), 4000);
  };

  // Queries
  const { data: allRooms = [] } = useQuery<RoomDto[]>({
    queryKey: ['activeRoomsForLab'],
    queryFn: () => classroomApi.getActiveRooms(),
  });
  // Filter for Lab rooms
  const labRooms = allRooms.filter(
    (r) => r.type === 'LAB' || r.name.toLowerCase().includes('កុំព្យូទ័រ') || r.name.toLowerCase().includes('lab')
  );

  const activeRoomId = selectedRoomId || (labRooms.length > 0 ? labRooms[0].id : undefined);

  const { data: computers = [], isLoading: isLoadingPcs } = useQuery({
    queryKey: ['labComputers', activeRoomId],
    queryFn: () => labApi.getAllComputers({ roomId: activeRoomId ? Number(activeRoomId) : undefined }),
    enabled: !!activeRoomId,
  });

  const { data: bookings = [], isLoading: isLoadingBookings } = useQuery({
    queryKey: ['labBookings', activeRoomId, bookingDate],
    queryFn: () =>
      labApi.getBookingsByDate(bookingDate, activeRoomId ? Number(activeRoomId) : undefined),
    enabled: !!activeRoomId,
  });

  const { data: usageLogs = [], isLoading: isLoadingLogs } = useQuery({
    queryKey: ['labUsageLogs', activeRoomId],
    queryFn: () => labApi.getUsageLogs({ roomId: activeRoomId ? Number(activeRoomId) : undefined }),
  });

  const { data: issues = [], isLoading: isLoadingIssues } = useQuery({
    queryKey: ['labIssues', issueStatusFilter],
    queryFn: () => labApi.getIssues({ status: issueStatusFilter || undefined }),
  });

  const { data: classesData } = useQuery({
    queryKey: ['classesForLab'],
    queryFn: () => classroomApi.getClasses({ size: 100 }),
  });
  const classesList: SchoolClassDto[] = classesData?.content || [];

  const { data: timeSlots = [] } = useQuery<TimeSlotDto[]>({
    queryKey: ['timeSlotsForLab'],
    queryFn: () => timetableApi.getTimeSlots(),
  });

  const { data: staffData } = useQuery({
    queryKey: ['staffForLab'],
    queryFn: () => staffApi.searchStaff({ size: 100 }),
  });
  const staffList: StaffDto[] = staffData?.content || [];

  // Mutations
  const createPcMutation = useMutation({
    mutationFn: (req: CreateComputerRequest) => labApi.createComputer(req),
    onSuccess: (pc) => {
      queryClient.invalidateQueries({ queryKey: ['labComputers'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      showNotification('success', `បានបន្ថែមម៉ាស៊ីន ${pc.code} ដោយជោគជ័យ`);
      setIsAddPcModalOpen(false);
      resetPcForm();
    },
    onError: (err: any) => {
      showNotification('error', err?.response?.data?.messageKh || 'មិនអាចបន្ថែមម៉ាស៊ីនបានទេ');
    },
  });

  const updateStatusMutation = useMutation({
    mutationFn: ({ id, status }: { id: number; status: string }) =>
      labApi.updateComputerStatus(id, status),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['labComputers'] });
      showNotification('success', 'បានធ្វើបច្ចុប្បន្នភាពស្ថានភាពកុំព្យូទ័រដោយជោគជ័យ');
      setSelectedPcForStatus(null);
    },
    onError: (err: any) => {
      showNotification('error', err?.response?.data?.messageKh || 'មិនអាចកែប្រែស្ថានភាពបានទេ');
    },
  });

  const createBookingMutation = useMutation({
    mutationFn: (req: CreateLabBookingRequest) => labApi.createBooking(req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['labBookings'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      showNotification('success', 'បានកក់បន្ទប់កុំព្យូទ័រដោយជោគជ័យ');
      setIsBookLabModalOpen(false);
      resetBookingForm();
    },
    onError: (err: any) => {
      showNotification('error', err?.response?.data?.messageKh || 'មិនអាចកក់បន្ទប់បានទេ (ជាន់កាលវិភាគ ឬមានការកក់រួច)');
    },
  });

  const cancelBookingMutation = useMutation({
    mutationFn: (id: number) => labApi.cancelBooking(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['labBookings'] });
      showNotification('success', 'បានលុបចោលការកក់បន្ទប់ដោយជោគជ័យ');
    },
    onError: (err: any) => {
      showNotification('error', err?.response?.data?.messageKh || 'មិនអាចលុបចោលការកក់បានទេ');
    },
  });

  const createLogMutation = useMutation({
    mutationFn: (req: CreateLabUsageLogRequest) => labApi.createUsageLog(req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['labUsageLogs'] });
      showNotification('success', 'បានកត់ត្រាការប្រើប្រាស់បន្ទប់កុំព្យូទ័រដោយជោគជ័យ');
      setIsLogUsageModalOpen(false);
      resetLogForm();
    },
    onError: (err: any) => {
      showNotification('error', err?.response?.data?.messageKh || 'មិនអាចកត់ត្រាការប្រើប្រាស់បានទេ');
    },
  });

  const reportIssueMutation = useMutation({
    mutationFn: (req: CreateLabIssueRequest) => labApi.reportIssue(req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['labIssues'] });
      queryClient.invalidateQueries({ queryKey: ['labComputers'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      showNotification('success', 'បានរាយការណ៍បញ្ហាបច្ចេកទេសដោយជោគជ័យ');
      setIsReportIssueModalOpen(false);
      resetIssueForm();
    },
    onError: (err: any) => {
      showNotification('error', err?.response?.data?.messageKh || 'មិនអាចរាយការណ៍បញ្ហាបានទេ');
    },
  });

  const resolveIssueMutation = useMutation({
    mutationFn: ({ id, req }: { id: number; req: ResolveLabIssueRequest }) =>
      labApi.resolveIssue(id, req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['labIssues'] });
      queryClient.invalidateQueries({ queryKey: ['labComputers'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      showNotification('success', 'បានដោះស្រាយបញ្ហាបច្ចេកទេស និងកំណត់កុំព្យូទ័រជាធម្មតាវិញ');
      setResolvingIssue(null);
      setResolutionNotes('');
    },
    onError: (err: any) => {
      showNotification('error', err?.response?.data?.messageKh || 'មិនអាចដោះស្រាយបញ្ហាបានទេ');
    },
  });

  // Forms State
  const [pcForm, setPcForm] = useState<CreateComputerRequest>({
    roomId: activeRoomId ? Number(activeRoomId) : 0,
    code: '',
    specs: 'Core i5-12400, 16GB RAM, 512GB SSD',
    status: 'AVAILABLE',
    ipAddress: '192.168.10.10',
    note: '',
  });

  const resetPcForm = () => {
    setPcForm({
      roomId: activeRoomId ? Number(activeRoomId) : 0,
      code: '',
      specs: 'Core i5-12400, 16GB RAM, 512GB SSD',
      status: 'AVAILABLE',
      ipAddress: '192.168.10.10',
      note: '',
    });
  };

  const [bookingForm, setBookingForm] = useState<CreateLabBookingRequest>({
    roomId: activeRoomId ? Number(activeRoomId) : 0,
    classId: 0,
    teacherId: 0,
    bookingDate: new Date().toISOString().split('T')[0],
    timeSlotId: 0,
    purpose: 'រៀនកុំព្យូទ័រ',
  });

  const resetBookingForm = () => {
    setBookingForm({
      roomId: activeRoomId ? Number(activeRoomId) : 0,
      classId: 0,
      teacherId: 0,
      bookingDate: new Date().toISOString().split('T')[0],
      timeSlotId: 0,
      purpose: 'រៀនកុំព្យូទ័រ',
    });
  };

  const [logForm, setLogForm] = useState<CreateLabUsageLogRequest>({
    roomId: activeRoomId ? Number(activeRoomId) : 0,
    computerId: undefined,
    userName: '',
    activityNote: '',
  });

  const resetLogForm = () => {
    setLogForm({
      roomId: activeRoomId ? Number(activeRoomId) : 0,
      computerId: undefined,
      userName: '',
      activityNote: '',
    });
  };

  const [issueForm, setIssueForm] = useState<CreateLabIssueRequest>({
    computerId: 0,
    description: '',
    reportedBy: 'គ្រូបង្រៀន',
  });

  const resetIssueForm = () => {
    setIssueForm({
      computerId: 0,
      description: '',
      reportedBy: 'គ្រូបង្រៀន',
    });
  };

  // Stats
  const totalPcs = computers.length;
  const availablePcs = computers.filter((c) => c.status === 'AVAILABLE').length;
  const inUsePcs = computers.filter((c) => c.status === 'IN_USE').length;
  const issuePcs = computers.filter((c) => c.status === 'BROKEN' || c.status === 'MAINTENANCE').length;
  const openIssuesCount = issues.filter((i) => i.status !== 'RESOLVED').length;

  return (
    <div className="p-6 max-w-7xl mx-auto space-y-6">
      {/* Header */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 bg-white p-6 rounded-2xl shadow-sm border border-gray-100 font-battambang">
        <div className="flex items-center gap-4">
          <div className="p-3 bg-indigo-50 text-indigo-600 rounded-xl">
            <Monitor className="w-8 h-8" />
          </div>
          <div>
            <h1 className="text-2xl font-bold text-gray-900">
              គ្រប់គ្រងបន្ទប់កុំព្យូទ័រ (Computer Lab)
            </h1>
            <p className="text-sm text-gray-500 mt-1">
              គ្រប់គ្រងស្ថានីយម៉ាស៊ីនកុំព្យូទ័រ កក់បន្ទប់អនុវត្តន៍ និងតាមដានបញ្ហាបច្ចេកទេស/ជួសជុល
            </p>
          </div>
        </div>

        <div className="flex items-center gap-3">
          <button
            onClick={() => {
              setBookingForm({
                ...bookingForm,
                roomId: activeRoomId ? Number(activeRoomId) : 0,
              });
              setIsBookLabModalOpen(true);
            }}
            className="flex items-center gap-2 px-4 py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl text-sm font-medium shadow-sm transition"
          >
            <Calendar className="w-4 h-4" />
            កក់បន្ទប់កុំព្យូទ័រ
          </button>
          <button
            onClick={() => {
              setPcForm({ ...pcForm, roomId: activeRoomId ? Number(activeRoomId) : 0 });
              setIsAddPcModalOpen(true);
            }}
            className="flex items-center gap-2 px-4 py-2.5 bg-blue-600 hover:bg-blue-700 text-white rounded-xl text-sm font-medium shadow-sm transition"
          >
            <Plus className="w-4 h-4" />
            បន្ថែមម៉ាស៊ីន
          </button>
        </div>
      </div>

      {/* Notifications */}
      {notification && (
        <div
          className={`p-4 rounded-xl flex items-center justify-between font-battambang ${
            notification.type === 'success'
              ? 'bg-emerald-50 text-emerald-800 border border-emerald-200'
              : 'bg-rose-50 text-rose-800 border border-rose-200'
          }`}
        >
          <div className="flex items-center gap-3">
            {notification.type === 'success' ? (
              <CheckCircle2 className="w-5 h-5 text-emerald-600" />
            ) : (
              <AlertCircle className="w-5 h-5 text-rose-600" />
            )}
            <span className="text-sm">{notification.message}</span>
          </div>
          <button onClick={() => setNotification(null)} className="text-gray-400 hover:text-gray-600">
            <X className="w-4 h-4" />
          </button>
        </div>
      )}

      {/* Lab Room Selector Bar */}
      <div className="bg-white p-4 rounded-xl border border-gray-200 shadow-sm flex flex-col md:flex-row items-center justify-between gap-4 font-battambang">
        <div className="flex items-center gap-3 w-full md:w-auto">
          <Layers className="w-5 h-5 text-indigo-600" />
          <span className="text-sm font-semibold text-gray-700">ជ្រើសរើសបន្ទប់កុំព្យូទ័រ:</span>
          <select
            value={activeRoomId || ''}
            onChange={(e) => setSelectedRoomId(Number(e.target.value))}
            className="px-3 py-1.5 border border-gray-300 rounded-lg text-sm font-medium focus:outline-none focus:ring-2 focus:ring-indigo-500"
          >
            {labRooms.length === 0 ? (
              <option value="">-- ពុំមានបន្ទប់ប្រភេទ LAB ឡើយ --</option>
            ) : (
              labRooms.map((r) => (
                <option key={r.id} value={r.id}>
                  {r.name}
                </option>
              ))
            )}
          </select>
        </div>

        <div className="flex items-center gap-3 w-full md:w-auto">
          <button
            onClick={() => {
              setIssueForm({ ...issueForm, computerId: computers[0]?.id || 0 });
              setIsReportIssueModalOpen(true);
            }}
            className="flex items-center gap-1.5 px-3 py-1.5 bg-rose-50 hover:bg-rose-100 text-rose-700 rounded-lg text-xs font-semibold transition"
          >
            <AlertTriangle className="w-4 h-4" />
            រាយការណ៍បញ្ហាបច្ចេកទេស
          </button>
          <button
            onClick={() => {
              setLogForm({ ...logForm, roomId: activeRoomId ? Number(activeRoomId) : 0 });
              setIsLogUsageModalOpen(true);
            }}
            className="flex items-center gap-1.5 px-3 py-1.5 bg-gray-100 hover:bg-gray-200 text-gray-700 rounded-lg text-xs font-semibold transition"
          >
            <Activity className="w-4 h-4" />
            កត់ត្រាការប្រើប្រាស់
          </button>
        </div>
      </div>

      {/* Stats Cards */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4 font-battambang">
        <div className="bg-white p-5 rounded-2xl border border-gray-100 shadow-sm">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-gray-500 uppercase">ម៉ាស៊ីនសរុប</span>
            <Monitor className="w-5 h-5 text-indigo-500" />
          </div>
          <p className="text-2xl font-bold text-gray-900 mt-2">{totalPcs} គ្រឿង</p>
          <p className="text-xs text-gray-400 mt-1">ក្នុងបន្ទប់បច្ចុប្បន្ន</p>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-gray-100 shadow-sm">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-gray-500 uppercase">ដំណើរការធម្មតា</span>
            <CheckCircle2 className="w-5 h-5 text-emerald-500" />
          </div>
          <p className="text-2xl font-bold text-emerald-600 mt-2">{availablePcs} គ្រឿង</p>
          <p className="text-xs text-emerald-600/70 mt-1">ទំនេរ អាចប្រើប្រាស់បាន</p>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-gray-100 shadow-sm">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-gray-500 uppercase">កំពុងប្រើប្រាស់</span>
            <Activity className="w-5 h-5 text-blue-500" />
          </div>
          <p className="text-2xl font-bold text-blue-600 mt-2">{inUsePcs} គ្រឿង</p>
          <p className="text-xs text-blue-600/70 mt-1">កំពុងដំណើរការ</p>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-gray-100 shadow-sm">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-gray-500 uppercase">បញ្ហាបច្ចេកទេស</span>
            <AlertTriangle className="w-5 h-5 text-rose-500" />
          </div>
          <p className="text-2xl font-bold text-rose-600 mt-2">{openIssuesCount} ករណី</p>
          <p className="text-xs text-rose-600/70 mt-1">រង់ចាំជួសជុល ({issuePcs} ម៉ាស៊ីន)</p>
        </div>
      </div>

      {/* Tabs */}
      <div className="flex border-b border-gray-200 gap-8 font-battambang">
        <button
          onClick={() => setActiveTab('grid')}
          className={`pb-4 text-sm font-medium transition-colors relative flex items-center gap-2 ${
            activeTab === 'grid'
              ? 'text-indigo-600 border-b-2 border-indigo-600 font-semibold'
              : 'text-gray-500 hover:text-gray-700'
          }`}
        >
          <Monitor className="w-4 h-4" />
          ប្លង់ និងស្ថានភាពកុំព្យូទ័រ ({computers.length})
        </button>

        <button
          onClick={() => setActiveTab('bookings')}
          className={`pb-4 text-sm font-medium transition-colors relative flex items-center gap-2 ${
            activeTab === 'bookings'
              ? 'text-indigo-600 border-b-2 border-indigo-600 font-semibold'
              : 'text-gray-500 hover:text-gray-700'
          }`}
        >
          <Calendar className="w-4 h-4" />
          កាលវិភាគកក់បន្ទប់ ({bookings.length})
        </button>

        <button
          onClick={() => setActiveTab('usage')}
          className={`pb-4 text-sm font-medium transition-colors relative flex items-center gap-2 ${
            activeTab === 'usage'
              ? 'text-indigo-600 border-b-2 border-indigo-600 font-semibold'
              : 'text-gray-500 hover:text-gray-700'
          }`}
        >
          <Clock className="w-4 h-4" />
          កំណត់ត្រាប្រើប្រាស់ ({usageLogs.length})
        </button>

        <button
          onClick={() => setActiveTab('issues')}
          className={`pb-4 text-sm font-medium transition-colors relative flex items-center gap-2 ${
            activeTab === 'issues'
              ? 'text-rose-600 border-b-2 border-rose-600 font-semibold'
              : 'text-gray-500 hover:text-gray-700'
          }`}
        >
          <Wrench className="w-4 h-4" />
          បញ្ហាបច្ចេកទេស & ជួសជុល ({issues.length})
        </button>
      </div>

      {/* TAB 1: WORKSTATION GRID */}
      {activeTab === 'grid' && (
        <div className="space-y-4 font-battambang">
          <div className="flex items-center justify-between text-xs text-gray-500 bg-white p-3 rounded-xl border border-gray-200">
            <span>ចុចលើម៉ាស៊ីនកុំព្យូទ័រដើម្បីផ្លាស់ប្តូរស្ថានភាព ឬរាយការណ៍ខូច</span>
            <div className="flex items-center gap-4">
              <span className="flex items-center gap-1.5">
                <span className="w-3 h-3 rounded-full bg-emerald-500"></span> ទំនេរ (AVAILABLE)
              </span>
              <span className="flex items-center gap-1.5">
                <span className="w-3 h-3 rounded-full bg-blue-500"></span> កំពុងរៀន (IN_USE)
              </span>
              <span className="flex items-center gap-1.5">
                <span className="w-3 h-3 rounded-full bg-amber-500"></span> ថែទាំ (MAINTENANCE)
              </span>
              <span className="flex items-center gap-1.5">
                <span className="w-3 h-3 rounded-full bg-rose-500"></span> ខូច (BROKEN)
              </span>
            </div>
          </div>

          {isLoadingPcs ? (
            <div className="text-center py-12 text-gray-500">កំពុងផ្ទុកបញ្ជីកុំព្យូទ័រ...</div>
          ) : computers.length === 0 ? (
            <div className="text-center py-12 bg-white rounded-2xl border border-gray-200 text-gray-500">
              ពុំទាន់មានកុំព្យូទ័រក្នុងបន្ទប់នេះនៅឡើយទេ។ សូមចុច "បន្ថែមម៉ាស៊ីន" ដើម្បីបង្កើត។
            </div>
          ) : (
            <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5 gap-4">
              {computers.map((pc) => {
                const isAvailable = pc.status === 'AVAILABLE';
                const isInUse = pc.status === 'IN_USE';
                const isMaint = pc.status === 'MAINTENANCE';
                const isBroken = pc.status === 'BROKEN';

                return (
                  <div
                    key={pc.id}
                    onClick={() => setSelectedPcForStatus(pc)}
                    className={`p-4 rounded-2xl border cursor-pointer transition-all hover:scale-105 shadow-sm flex flex-col justify-between ${
                      isAvailable
                        ? 'bg-emerald-50/40 border-emerald-200 hover:border-emerald-400'
                        : isInUse
                        ? 'bg-blue-50/40 border-blue-200 hover:border-blue-400'
                        : isMaint
                        ? 'bg-amber-50/40 border-amber-200 hover:border-amber-400'
                        : 'bg-rose-50/40 border-rose-200 hover:border-rose-400'
                    }`}
                  >
                    <div>
                      <div className="flex items-center justify-between mb-2">
                        <span className="font-mono text-xs font-bold text-gray-700">{pc.code}</span>
                        <span
                          className={`w-2.5 h-2.5 rounded-full ${
                            isAvailable
                              ? 'bg-emerald-500'
                              : isInUse
                              ? 'bg-blue-500'
                              : isMaint
                              ? 'bg-amber-500'
                              : 'bg-rose-500'
                          }`}
                        />
                      </div>

                      <div className="flex justify-center py-3">
                        <Monitor
                          className={`w-12 h-12 ${
                            isAvailable
                              ? 'text-emerald-600'
                              : isInUse
                              ? 'text-blue-600'
                              : isMaint
                              ? 'text-amber-600'
                              : 'text-rose-600'
                          }`}
                        />
                      </div>

                      <p className="text-xs text-gray-600 font-sans line-clamp-1 text-center">
                        {pc.specs || 'Core i5 / 16GB RAM'}
                      </p>
                      {pc.ipAddress && (
                        <p className="text-[11px] font-mono text-gray-400 text-center mt-0.5">
                          {pc.ipAddress}
                        </p>
                      )}
                    </div>

                    <div className="mt-3 pt-2 border-t border-gray-200/60 text-center">
                      <span
                        className={`inline-block px-2 py-0.5 rounded-full text-[11px] font-semibold ${
                          isAvailable
                            ? 'bg-emerald-100 text-emerald-800'
                            : isInUse
                            ? 'bg-blue-100 text-blue-800'
                            : isMaint
                            ? 'bg-amber-100 text-amber-800'
                            : 'bg-rose-100 text-rose-800'
                        }`}
                      >
                        {isAvailable
                          ? 'ទំនេរ'
                          : isInUse
                          ? 'កំពុងប្រើ'
                          : isMaint
                          ? 'កំពុងថែទាំ'
                          : 'ខូច'}
                      </span>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>
      )}

      {/* TAB 2: BOOKING SCHEDULE */}
      {activeTab === 'bookings' && (
        <div className="space-y-4 font-battambang">
          <div className="bg-white p-4 rounded-xl border border-gray-200 shadow-sm flex flex-col md:flex-row justify-between items-center gap-4">
            <div className="flex items-center gap-3">
              <span className="text-sm font-semibold text-gray-700">កាលបរិច្ឆេទ:</span>
              <input
                type="date"
                value={bookingDate}
                onChange={(e) => setBookingDate(e.target.value)}
                className="px-3 py-1.5 border border-gray-300 rounded-lg text-sm font-medium focus:outline-none focus:ring-2 focus:ring-indigo-500"
              />
            </div>
            <button
              onClick={() => {
                setBookingForm({
                  ...bookingForm,
                  roomId: activeRoomId ? Number(activeRoomId) : 0,
                  bookingDate,
                });
                setIsBookLabModalOpen(true);
              }}
              className="flex items-center gap-2 px-3.5 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg text-sm font-medium shadow-sm transition"
            >
              <Plus className="w-4 h-4" />
              កក់បន្ទប់សម្រាប់ថ្ងៃនេះ
            </button>
          </div>

          <div className="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="bg-gray-50 border-b border-gray-200 text-xs font-semibold text-gray-600 uppercase tracking-wider">
                    <th className="py-3 px-4">ម៉ោងសិក្សា (Time Slot)</th>
                    <th className="py-3 px-4">ថ្នាក់រៀន</th>
                    <th className="py-3 px-4">គ្រូបង្រៀន</th>
                    <th className="py-3 px-4">គោលបំណង</th>
                    <th className="py-3 px-4">ស្ថានភាព</th>
                    <th className="py-3 px-4 text-center">សកម្មភាព</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100 text-sm">
                  {isLoadingBookings ? (
                    <tr>
                      <td colSpan={6} className="text-center py-8 text-gray-500">
                        កំពុងផ្ទុកកាលវិភាគ...
                      </td>
                    </tr>
                  ) : bookings.length === 0 ? (
                    <tr>
                      <td colSpan={6} className="text-center py-8 text-gray-500">
                        ពុំទាន់មានការកក់បន្ទប់សម្រាប់ថ្ងៃ {bookingDate} នៅឡើយទេ (បន្ទប់ទំនេរពេញមួយថ្ងៃ)
                      </td>
                    </tr>
                  ) : (
                    bookings.map((b) => (
                      <tr key={b.id} className="hover:bg-gray-50 transition">
                        <td className="py-3 px-4">
                          <span className="font-semibold text-gray-900">{b.timeSlotName}</span>
                          <span className="block text-xs text-gray-500 font-mono">
                            {b.timeSlotRange}
                          </span>
                        </td>
                        <td className="py-3 px-4 font-bold text-gray-900">{b.className}</td>
                        <td className="py-3 px-4 text-gray-700">{b.teacherName}</td>
                        <td className="py-3 px-4 text-gray-600">{b.purpose || '-'}</td>
                        <td className="py-3 px-4">
                          {b.status === 'CONFIRMED' ? (
                            <span className="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium bg-emerald-100 text-emerald-800">
                              បានយល់ព្រម
                            </span>
                          ) : (
                            <span className="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium bg-rose-100 text-rose-800">
                              បានលុបចោល
                            </span>
                          )}
                        </td>
                        <td className="py-3 px-4 text-center">
                          {b.status === 'CONFIRMED' && (
                            <button
                              onClick={() => cancelBookingMutation.mutate(b.id)}
                              className="px-2.5 py-1 text-xs text-rose-600 hover:bg-rose-50 rounded-lg transition"
                            >
                              លុបចោល
                            </button>
                          )}
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {/* TAB 3: USAGE LOGS */}
      {activeTab === 'usage' && (
        <div className="space-y-4 font-battambang">
          <div className="bg-white p-4 rounded-xl border border-gray-200 shadow-sm flex justify-between items-center">
            <h2 className="text-base font-bold text-gray-900">
              ប្រវត្តិនៃការប្រើប្រាស់បន្ទប់កុំព្យូទ័រ
            </h2>
            <button
              onClick={() => {
                setLogForm({ ...logForm, roomId: activeRoomId ? Number(activeRoomId) : 0 });
                setIsLogUsageModalOpen(true);
              }}
              className="flex items-center gap-2 px-3.5 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg text-sm font-medium shadow-sm transition"
            >
              <Plus className="w-4 h-4" />
              កត់ត្រាការប្រើប្រាស់
            </button>
          </div>

          <div className="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="bg-gray-50 border-b border-gray-200 text-xs font-semibold text-gray-600 uppercase tracking-wider">
                    <th className="py-3 px-4">អ្នកប្រើប្រាស់</th>
                    <th className="py-3 px-4">ម៉ាស៊ីន (PC Code)</th>
                    <th className="py-3 px-4">បន្ទប់</th>
                    <th className="py-3 px-4">ចាប់ផ្តើម</th>
                    <th className="py-3 px-4">បញ្ចប់</th>
                    <th className="py-3 px-4">សកម្មភាព / កត់សម្គាល់</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100 text-sm">
                  {isLoadingLogs ? (
                    <tr>
                      <td colSpan={6} className="text-center py-8 text-gray-500">
                        កំពុងផ្ទុកប្រវត្តិប្រើប្រាស់...
                      </td>
                    </tr>
                  ) : usageLogs.length === 0 ? (
                    <tr>
                      <td colSpan={6} className="text-center py-8 text-gray-500">
                        ពុំទាន់មានកំណត់ត្រាប្រើប្រាស់នៅឡើយទេ
                      </td>
                    </tr>
                  ) : (
                    usageLogs.map((log) => (
                      <tr key={log.id} className="hover:bg-gray-50 transition">
                        <td className="py-3 px-4 font-semibold text-gray-900">
                          {log.userName}
                        </td>
                        <td className="py-3 px-4 font-mono text-xs text-blue-600">
                          {log.computerCode || 'គ្រប់ម៉ាស៊ីន'}
                        </td>
                        <td className="py-3 px-4 text-gray-700">{log.roomName}</td>
                        <td className="py-3 px-4 font-mono text-xs text-gray-500">
                          {log.startedAt?.replace('T', ' ')}
                        </td>
                        <td className="py-3 px-4 font-mono text-xs text-gray-500">
                          {log.endedAt?.replace('T', ' ') || 'កំពុងប្រើ'}
                        </td>
                        <td className="py-3 px-4 text-gray-600">{log.activityNote || '-'}</td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {/* TAB 4: ISSUES & MAINTENANCE */}
      {activeTab === 'issues' && (
        <div className="space-y-4 font-battambang">
          <div className="bg-white p-4 rounded-xl border border-gray-200 shadow-sm flex flex-col md:flex-row justify-between items-center gap-4">
            <div>
              <h2 className="text-base font-bold text-gray-900">
                បញ្ហាបច្ចេកទេស និងកំណត់ត្រាជួសជុលកុំព្យូទ័រ
              </h2>
              <p className="text-xs text-gray-500">
                តាមដានម៉ាស៊ីនខូច ដំណើរការយឺត ឬត្រូវការជួសជុលផ្នែករឹង/ទន់
              </p>
            </div>
            <div className="flex items-center gap-3 w-full md:w-auto">
              <select
                value={issueStatusFilter}
                onChange={(e) => setIssueStatusFilter(e.target.value)}
                className="px-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-rose-500"
              >
                <option value="">គ្រប់ស្ថានភាពបញ្ហា</option>
                <option value="REPORTED">ទើបតែរាយការណ៍ (REPORTED)</option>
                <option value="IN_PROGRESS">កំពុងជួសជុល (IN_PROGRESS)</option>
                <option value="RESOLVED">បានដោះស្រាយរួច (RESOLVED)</option>
              </select>
              <button
                onClick={() => {
                  setIssueForm({ ...issueForm, computerId: computers[0]?.id || 0 });
                  setIsReportIssueModalOpen(true);
                }}
                className="flex items-center gap-2 px-3.5 py-2 bg-rose-600 hover:bg-rose-700 text-white rounded-lg text-sm font-medium shadow-sm transition"
              >
                <Plus className="w-4 h-4" />
                រាយការណ៍បញ្ហាថ្មី
              </button>
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {isLoadingIssues ? (
              <div className="col-span-2 text-center py-8 text-gray-500">កំពុងផ្ទុកបញ្ជីបញ្ហា...</div>
            ) : issues.length === 0 ? (
              <div className="col-span-2 text-center py-12 bg-white rounded-2xl border border-gray-200 text-gray-500">
                ពុំមានបញ្ហាបច្ចេកទេសដែលត្រូវបានរាយការណ៍ឡើយ!
              </div>
            ) : (
              issues.map((iss) => (
                <div
                  key={iss.id}
                  className="bg-white p-5 rounded-xl border border-gray-200 shadow-sm flex flex-col justify-between"
                >
                  <div>
                    <div className="flex items-center justify-between mb-2">
                      <span className="px-2.5 py-0.5 rounded-full text-xs font-mono font-bold bg-indigo-50 text-indigo-700">
                        {iss.computerCode} ({iss.roomName})
                      </span>
                      <span
                        className={`px-2 py-0.5 rounded-full text-xs font-semibold ${
                          iss.status === 'REPORTED'
                            ? 'bg-rose-100 text-rose-800'
                            : iss.status === 'IN_PROGRESS'
                            ? 'bg-amber-100 text-amber-800'
                            : 'bg-emerald-100 text-emerald-800'
                        }`}
                      >
                        {iss.status}
                      </span>
                    </div>

                    <p className="font-semibold text-gray-900 mt-2 text-sm">{iss.description}</p>
                    <p className="text-xs text-gray-500 mt-1">
                      រាយការណ៍ដោយ: <span className="font-medium text-gray-700">{iss.reportedBy}</span> កាលពី {iss.reportedAt?.replace('T', ' ')}
                    </p>

                    {iss.resolutionNotes && (
                      <div className="mt-3 p-3 bg-emerald-50 rounded-lg border border-emerald-200 text-xs text-emerald-800">
                        <span className="font-bold block">ដំណោះស្រាយ:</span>
                        <p>{iss.resolutionNotes}</p>
                        <span className="text-[11px] text-emerald-600 block mt-1">
                          ដោះស្រាយដោយ: {iss.resolvedBy || 'IT'} ថ្ងៃ {iss.resolvedAt?.replace('T', ' ')}
                        </span>
                      </div>
                    )}
                  </div>

                  {iss.status !== 'RESOLVED' && (
                    <div className="mt-4 pt-3 border-t border-gray-100 flex justify-end">
                      <button
                        onClick={() => {
                          setResolvingIssue(iss);
                          setResolutionNotes('');
                        }}
                        className="flex items-center gap-1.5 px-3 py-1.5 bg-emerald-600 hover:bg-emerald-700 text-white rounded-lg text-xs font-semibold transition"
                      >
                        <Check className="w-3.5 h-3.5" />
                        ដោះស្រាយ និងដាក់ដំណើរការវិញ
                      </button>
                    </div>
                  )}
                </div>
              ))
            )}
          </div>
        </div>
      )}

      {/* MODAL: ADD COMPUTER */}
      {isAddPcModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm p-4 overflow-y-auto">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-xl space-y-4 font-battambang">
            <div className="flex items-center justify-between border-b border-gray-200 pb-3">
              <h3 className="font-bold text-gray-900">បន្ថែមម៉ាស៊ីនកុំព្យូទ័រថ្មី</h3>
              <button onClick={() => setIsAddPcModalOpen(false)} className="text-gray-400 hover:text-gray-600">
                <X className="w-5 h-5" />
              </button>
            </div>

            <form
              onSubmit={(e) => {
                e.preventDefault();
                createPcMutation.mutate(pcForm);
              }}
              className="space-y-3"
            >
              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">បន្ទប់កុំព្យូទ័រ *</label>
                <select
                  required
                  value={pcForm.roomId || ''}
                  onChange={(e) => setPcForm({ ...pcForm, roomId: Number(e.target.value) })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
                >
                  {labRooms.map((r) => (
                    <option key={r.id} value={r.id}>
                      {r.name}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">លេខសម្គាល់ម៉ាស៊ីន (Code) *</label>
                <input
                  type="text"
                  required
                  placeholder="e.g. PC-LAB1-06"
                  value={pcForm.code}
                  onChange={(e) => setPcForm({ ...pcForm, code: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm font-mono focus:outline-none focus:ring-2 focus:ring-indigo-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">លក្ខណៈបច្ចេកទេស (Specs)</label>
                <input
                  type="text"
                  placeholder="Core i5-12400, 16GB RAM, 512GB SSD"
                  value={pcForm.specs || ''}
                  onChange={(e) => setPcForm({ ...pcForm, specs: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">អាសយដ្ឋាន IP (IP Address)</label>
                <input
                  type="text"
                  placeholder="192.168.10.X"
                  value={pcForm.ipAddress || ''}
                  onChange={(e) => setPcForm({ ...pcForm, ipAddress: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm font-mono focus:outline-none focus:ring-2 focus:ring-indigo-500"
                />
              </div>

              <div className="flex justify-end gap-3 pt-3">
                <button
                  type="button"
                  onClick={() => setIsAddPcModalOpen(false)}
                  className="px-4 py-2 border border-gray-300 text-gray-700 rounded-xl text-sm font-medium hover:bg-gray-50 transition"
                >
                  បោះបង់
                </button>
                <button
                  type="submit"
                  disabled={createPcMutation.isPending}
                  className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-xl text-sm font-semibold transition disabled:opacity-50"
                >
                  {createPcMutation.isPending ? 'កំពុងបញ្ចូល...' : 'រក្សាទុកម៉ាស៊ីន'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* MODAL: BOOK LAB */}
      {isBookLabModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm p-4 overflow-y-auto">
          <div className="bg-white rounded-2xl max-w-lg w-full p-6 shadow-xl space-y-4 font-battambang">
            <div className="flex items-center justify-between border-b border-gray-200 pb-3">
              <h3 className="font-bold text-gray-900 flex items-center gap-2">
                <Calendar className="w-5 h-5 text-indigo-600" />
                កក់បន្ទប់កុំព្យូទ័រ
              </h3>
              <button onClick={() => setIsBookLabModalOpen(false)} className="text-gray-400 hover:text-gray-600">
                <X className="w-5 h-5" />
              </button>
            </div>

            <form
              onSubmit={(e) => {
                e.preventDefault();
                createBookingMutation.mutate(bookingForm);
              }}
              className="space-y-3"
            >
              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">បន្ទប់កុំព្យូទ័រ *</label>
                <select
                  required
                  value={bookingForm.roomId || ''}
                  onChange={(e) => setBookingForm({ ...bookingForm, roomId: Number(e.target.value) })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
                >
                  {labRooms.map((r) => (
                    <option key={r.id} value={r.id}>
                      {r.name}
                    </option>
                  ))}
                </select>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-semibold text-gray-700 mb-1">កាលបរិច្ឆេទ *</label>
                  <input
                    type="date"
                    required
                    value={bookingForm.bookingDate}
                    onChange={(e) => setBookingForm({ ...bookingForm, bookingDate: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold text-gray-700 mb-1">ម៉ោងសិក្សា (Slot) *</label>
                  <select
                    required
                    value={bookingForm.timeSlotId || ''}
                    onChange={(e) => setBookingForm({ ...bookingForm, timeSlotId: Number(e.target.value) })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
                  >
                    <option value="">-- ជ្រើសរើសម៉ោង --</option>
                    {timeSlots
                      .filter((ts) => !ts.isBreak)
                      .map((ts) => (
                        <option key={ts.id} value={ts.id}>
                          {ts.name} ({ts.startTime} - {ts.endTime})
                        </option>
                      ))}
                  </select>
                </div>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-semibold text-gray-700 mb-1">ថ្នាក់រៀន *</label>
                  <select
                    required
                    value={bookingForm.classId || ''}
                    onChange={(e) => setBookingForm({ ...bookingForm, classId: Number(e.target.value) })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
                  >
                    <option value="">-- ជ្រើសរើសថ្នាក់ --</option>
                    {classesList.map((c) => (
                      <option key={c.id} value={c.id}>
                        {c.name}
                      </option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-xs font-semibold text-gray-700 mb-1">គ្រូបង្រៀនទទួលបន្ទុក *</label>
                  <select
                    required
                    value={bookingForm.teacherId || ''}
                    onChange={(e) => setBookingForm({ ...bookingForm, teacherId: Number(e.target.value) })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
                  >
                    <option value="">-- ជ្រើសរើសគ្រូ --</option>
                    {staffList.map((st) => (
                      <option key={st.id} value={st.id}>
                        {st.nameKm}
                      </option>
                    ))}
                  </select>
                </div>
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">គោលបំណង / មេរៀន</label>
                <input
                  type="text"
                  placeholder="e.g. អនុវត្តសរសេរកូដ Python ឬ Microsoft Word"
                  value={bookingForm.purpose || ''}
                  onChange={(e) => setBookingForm({ ...bookingForm, purpose: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
                />
              </div>

              <div className="p-3 bg-amber-50 rounded-xl border border-amber-200 text-xs text-amber-800">
                * ប្រព័ន្ធនឹងពិនិត្យដោយស្វ័យប្រវត្តិ។ ប្រសិនបើជាន់ម៉ោងជាមួយកាលវិភាគធម្មតា ឬមានការកក់រួច ប្រព័ន្ធនឹងបដិសេធភ្លាមៗ។
              </div>

              <div className="flex justify-end gap-3 pt-3">
                <button
                  type="button"
                  onClick={() => setIsBookLabModalOpen(false)}
                  className="px-4 py-2 border border-gray-300 text-gray-700 rounded-xl text-sm font-medium hover:bg-gray-50 transition"
                >
                  បោះបង់
                </button>
                <button
                  type="submit"
                  disabled={createBookingMutation.isPending}
                  className="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl text-sm font-semibold transition disabled:opacity-50"
                >
                  {createBookingMutation.isPending ? 'កំពុងកក់...' : 'យល់ព្រមកក់បន្ទប់'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* MODAL: REPORT ISSUE */}
      {isReportIssueModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm p-4 overflow-y-auto">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-xl space-y-4 font-battambang">
            <div className="flex items-center justify-between border-b border-gray-200 pb-3">
              <h3 className="font-bold text-gray-900 flex items-center gap-2">
                <AlertTriangle className="w-5 h-5 text-rose-600" />
                រាយការណ៍បញ្ហាបច្ចេកទេស
              </h3>
              <button onClick={() => setIsReportIssueModalOpen(false)} className="text-gray-400 hover:text-gray-600">
                <X className="w-5 h-5" />
              </button>
            </div>

            <form
              onSubmit={(e) => {
                e.preventDefault();
                reportIssueMutation.mutate(issueForm);
              }}
              className="space-y-3"
            >
              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">ម៉ាស៊ីនកុំព្យូទ័រ *</label>
                <select
                  required
                  value={issueForm.computerId || ''}
                  onChange={(e) => setIssueForm({ ...issueForm, computerId: Number(e.target.value) })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-rose-500"
                >
                  {computers.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.code} - {c.specs || 'PC'}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">បរិយាយអំពីបញ្ហា *</label>
                <textarea
                  required
                  rows={3}
                  placeholder="e.g. ម៉ាស៊ីនបើកមិនចេញរូបភាព ឬ Keyboard ខូចអក្សរ A"
                  value={issueForm.description}
                  onChange={(e) => setIssueForm({ ...issueForm, description: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-rose-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">ឈ្មោះអ្នករាយការណ៍</label>
                <input
                  type="text"
                  value={issueForm.reportedBy || ''}
                  onChange={(e) => setIssueForm({ ...issueForm, reportedBy: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-rose-500"
                />
              </div>

              <div className="flex justify-end gap-3 pt-3">
                <button
                  type="button"
                  onClick={() => setIsReportIssueModalOpen(false)}
                  className="px-4 py-2 border border-gray-300 text-gray-700 rounded-xl text-sm font-medium hover:bg-gray-50 transition"
                >
                  បោះបង់
                </button>
                <button
                  type="submit"
                  disabled={reportIssueMutation.isPending}
                  className="px-4 py-2 bg-rose-600 hover:bg-rose-700 text-white rounded-xl text-sm font-semibold transition disabled:opacity-50"
                >
                  {reportIssueMutation.isPending ? 'កំពុងរាយការណ៍...' : 'ផ្ញើរបាយការណ៍បញ្ហា'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* MODAL: LOG USAGE */}
      {isLogUsageModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm p-4 overflow-y-auto">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-xl space-y-4 font-battambang">
            <div className="flex items-center justify-between border-b border-gray-200 pb-3">
              <h3 className="font-bold text-gray-900">កត់ត្រាការប្រើប្រាស់បន្ទប់កុំព្យូទ័រ</h3>
              <button onClick={() => setIsLogUsageModalOpen(false)} className="text-gray-400 hover:text-gray-600">
                <X className="w-5 h-5" />
              </button>
            </div>

            <form
              onSubmit={(e) => {
                e.preventDefault();
                createLogMutation.mutate(logForm);
              }}
              className="space-y-3"
            >
              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">ឈ្មោះអ្នកប្រើប្រាស់ / សិស្ស *</label>
                <input
                  type="text"
                  required
                  placeholder="e.g. សិស្សថ្នាក់ទី១២A ឬ កែវ វិចិត្រ"
                  value={logForm.userName}
                  onChange={(e) => setLogForm({ ...logForm, userName: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">ម៉ាស៊ីនកុំព្យូទ័រ</label>
                <select
                  value={logForm.computerId || ''}
                  onChange={(e) =>
                    setLogForm({ ...logForm, computerId: e.target.value ? Number(e.target.value) : undefined })
                  }
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
                >
                  <option value="">-- ប្រើប្រាស់រួម (ទាំងបន្ទប់) --</option>
                  {computers.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.code}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">សកម្មភាព / កត់សម្គាល់</label>
                <input
                  type="text"
                  placeholder="e.g. ធ្វើស្វ័យសិក្សា និងស្រាវជ្រាវ"
                  value={logForm.activityNote || ''}
                  onChange={(e) => setLogForm({ ...logForm, activityNote: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
                />
              </div>

              <div className="flex justify-end gap-3 pt-3">
                <button
                  type="button"
                  onClick={() => setIsLogUsageModalOpen(false)}
                  className="px-4 py-2 border border-gray-300 text-gray-700 rounded-xl text-sm font-medium hover:bg-gray-50 transition"
                >
                  បោះបង់
                </button>
                <button
                  type="submit"
                  disabled={createLogMutation.isPending}
                  className="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl text-sm font-semibold transition disabled:opacity-50"
                >
                  {createLogMutation.isPending ? 'កំពុងកត់ត្រា...' : 'រក្សាទុក'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* MODAL: RESOLVE ISSUE */}
      {resolvingIssue && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm p-4">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-xl space-y-4 font-battambang">
            <h3 className="text-base font-bold text-gray-900 flex items-center gap-2">
              <CheckCircle2 className="w-5 h-5 text-emerald-600" />
              ដោះស្រាយបញ្ហាបច្ចេកទេស
            </h3>

            <div className="p-3 bg-gray-50 rounded-xl text-sm space-y-1">
              <p>
                ម៉ាស៊ីន: <span className="font-bold text-indigo-700">{resolvingIssue.computerCode}</span>
              </p>
              <p>
                បញ្ហា: <span className="text-gray-700">{resolvingIssue.description}</span>
              </p>
            </div>

            <div>
              <label className="block text-xs font-semibold text-gray-700 mb-1">
                កំណត់ត្រាដំណោះស្រាយ (Resolution Notes) *
              </label>
              <textarea
                required
                rows={3}
                placeholder="e.g. បានដូរ Keyboard ថ្មី និងតេស្តឃើញដំណើរការល្អធម្មតា"
                value={resolutionNotes}
                onChange={(e) => setResolutionNotes(e.target.value)}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-emerald-500"
              />
            </div>

            <div className="flex justify-end gap-3 pt-2">
              <button
                type="button"
                onClick={() => setResolvingIssue(null)}
                className="px-4 py-2 border border-gray-300 text-gray-700 rounded-xl text-sm font-medium hover:bg-gray-50 transition"
              >
                បោះបង់
              </button>
              <button
                type="button"
                disabled={!resolutionNotes.trim() || resolveIssueMutation.isPending}
                onClick={() =>
                  resolveIssueMutation.mutate({
                    id: resolvingIssue.id,
                    req: { resolutionNotes, resolvedBy: 'IT Officer' },
                  })
                }
                className="px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white rounded-xl text-sm font-semibold transition disabled:opacity-50"
              >
                {resolveIssueMutation.isPending ? 'កំពុងដោះស្រាយ...' : 'ដោះស្រាយរួចរាល់'}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* MODAL: QUICK STATUS TOGGLE FOR PC */}
      {selectedPcForStatus && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm p-4">
          <div className="bg-white rounded-2xl max-w-sm w-full p-6 shadow-xl space-y-4 font-battambang">
            <h3 className="text-base font-bold text-gray-900 flex items-center gap-2">
              <Monitor className="w-5 h-5 text-indigo-600" />
              ស្ថានភាពម៉ាស៊ីន: {selectedPcForStatus.code}
            </h3>

            <div className="space-y-2">
              {[
                { status: 'AVAILABLE', label: 'ទំនេរ / ដំណើរការធម្មតា (AVAILABLE)', color: 'text-emerald-700 bg-emerald-50' },
                { status: 'IN_USE', label: 'កំពុងប្រើប្រាស់ (IN_USE)', color: 'text-blue-700 bg-blue-50' },
                { status: 'MAINTENANCE', label: 'កំពុងថែទាំ (MAINTENANCE)', color: 'text-amber-700 bg-amber-50' },
                { status: 'BROKEN', label: 'ខូច / ផ្អាកដំណើរការ (BROKEN)', color: 'text-rose-700 bg-rose-50' },
              ].map((opt) => (
                <button
                  key={opt.status}
                  onClick={() =>
                    updateStatusMutation.mutate({
                      id: selectedPcForStatus.id,
                      status: opt.status,
                    })
                  }
                  className={`w-full text-left px-3.5 py-2.5 rounded-xl text-xs font-semibold transition flex items-center justify-between ${
                    opt.color
                  } ${selectedPcForStatus.status === opt.status ? 'ring-2 ring-indigo-500' : ''}`}
                >
                  <span>{opt.label}</span>
                  {selectedPcForStatus.status === opt.status && <Check className="w-4 h-4" />}
                </button>
              ))}
            </div>

            <div className="flex justify-end pt-2">
              <button
                type="button"
                onClick={() => setSelectedPcForStatus(null)}
                className="px-4 py-1.5 border border-gray-300 text-gray-700 rounded-lg text-xs font-medium hover:bg-gray-50 transition"
              >
                បិទ
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
export default ComputerLabPage;
