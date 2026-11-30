import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  Bus,
  Baby,
  Clock,
  Printer,
  Plus,
  Trash2,
  Users,
  Search,
  CheckCircle2,
  AlertCircle,
  X,
  RefreshCw,
  MapPin,
  Calendar,
  DollarSign,
  UserCheck,
  ShieldAlert,
  ArrowRight,
  Sparkles,
} from 'lucide-react';
import { servicesApi } from '../../api/services';
import { staffApi } from '../../api/staff';
import { studentsApi } from '../../api/students';
import { classroomApi } from '../../api/classroom';
import {
  BusRouteDto,
  CreateBusRouteRequest,
  CreateBusStopRequest,
  BusAssignmentDto,
  AssignStudentBusRequest,
  BulkAssignBusRequest,
  DaycareEnrollmentDto,
  CreateDaycareEnrollmentRequest,
  DaycareLogDto,
  SaveDaycareLogRequest,
  SchoolClassDto,
  StaffDto,
  StudentDto,
} from '../../types';

export const SchoolServicesPage: React.FC = () => {
  const queryClient = useQueryClient();

  // Tabs: 'routes' | 'assignments' | 'daycare' | 'daily-board' | 'print'
  const [activeTab, setActiveTab] = useState<'routes' | 'assignments' | 'daycare' | 'daily-board' | 'print'>('routes');

  // Notification Banner
  const [notification, setNotification] = useState<{ type: 'success' | 'error'; message: string } | null>(null);

  // --------------------------------------------------------------------------
  // COMMON QUERIES: Staff, Students & Classes
  // --------------------------------------------------------------------------
  const { data: staffData } = useQuery({
    queryKey: ['staff', 'list'],
    queryFn: () => staffApi.searchStaff({ size: 100 }),
  });
  const staffList: StaffDto[] = staffData?.content || [];

  const { data: studentsData } = useQuery({
    queryKey: ['students', 'all'],
    queryFn: () => studentsApi.searchStudents({ size: 100 }),
  });
  const studentList: StudentDto[] = studentsData?.content || [];

  const { data: classesData } = useQuery({
    queryKey: ['classroom', 'classes'],
    queryFn: () => classroomApi.getClasses(),
  });
  const classList: SchoolClassDto[] = classesData?.content || [];

  // ==========================================================================
  // TAB 1: BUS ROUTES & STOPS
  // ==========================================================================
  const { data: routes = [], isLoading: isLoadingRoutes } = useQuery({
    queryKey: ['transport', 'routes'],
    queryFn: () => servicesApi.getRoutes(),
  });

  const [showRouteModal, setShowRouteModal] = useState<boolean>(false);
  const [editingRouteId, setEditingRouteId] = useState<number | null>(null);
  const [routeForm, setRouteForm] = useState<CreateBusRouteRequest>({
    name: '',
    vehiclePlate: '',
    driverStaffId: 1,
    capacity: 15,
    monthlyFee: 35.0,
    isActive: 1,
    stops: [
      { name: 'ចំណតទី ១', sortOrder: 1, pickupTime: '06:30', dropoffTime: '17:30' },
      { name: 'ចំណតទី ២', sortOrder: 2, pickupTime: '06:50', dropoffTime: '17:10' },
    ],
  });

  const openCreateRouteModal = () => {
    setEditingRouteId(null);
    setRouteForm({
      name: '',
      vehiclePlate: '',
      driverStaffId: staffList.length > 0 ? staffList[0].id : 1,
      capacity: 15,
      monthlyFee: 35.0,
      isActive: 1,
      stops: [
        { name: 'ចំណតទី ១', sortOrder: 1, pickupTime: '06:30', dropoffTime: '17:30' },
        { name: 'ចំណតទី ២', sortOrder: 2, pickupTime: '06:50', dropoffTime: '17:10' },
      ],
    });
    setShowRouteModal(true);
  };

  const handleAddStopToForm = () => {
    const nextOrder = (routeForm.stops?.length || 0) + 1;
    setRouteForm({
      ...routeForm,
      stops: [
        ...(routeForm.stops || []),
        { name: `ចំណតទី ${nextOrder}`, sortOrder: nextOrder, pickupTime: '07:00', dropoffTime: '17:00' },
      ],
    });
  };

  const handleRemoveStopFromForm = (idx: number) => {
    const updated = (routeForm.stops || []).filter((_, i) => i !== idx);
    setRouteForm({ ...routeForm, stops: updated });
  };

  const routeMutation = useMutation({
    mutationFn: (req: CreateBusRouteRequest) => {
      if (editingRouteId) {
        return servicesApi.updateRoute(editingRouteId, req);
      }
      return servicesApi.createRoute(req);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['transport'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      setShowRouteModal(false);
      setNotification({
        type: 'success',
        message: editingRouteId ? 'កែប្រែខ្សែរត់រថយន្តបានជោគជ័យ' : 'បង្កើតខ្សែរត់រថយន្តថ្មីបានជោគជ័យ',
      });
    },
    onError: (err: any) => {
      setNotification({
        type: 'error',
        message: err.response?.data?.messageKh || 'មានបញ្ហាក្នុងការរក្សាទុកខ្សែរត់រថយន្ត',
      });
    },
  });

  // ==========================================================================
  // TAB 2: BUS STUDENT ASSIGNMENTS
  // ==========================================================================
  const [selectedRouteFilter, setSelectedRouteFilter] = useState<string>('ALL');
  const [assignmentSearch, setAssignmentSearch] = useState<string>('');

  const { data: assignments = [], isLoading: isLoadingAssignments } = useQuery({
    queryKey: ['transport', 'assignments'],
    queryFn: () => servicesApi.getAssignments(),
  });

  const filteredAssignments = assignments.filter((a) => {
    if (selectedRouteFilter !== 'ALL' && a.routeId.toString() !== selectedRouteFilter) return false;
    if (assignmentSearch.trim()) {
      const term = assignmentSearch.toLowerCase();
      const codeMatch = a.studentCode?.toLowerCase().includes(term);
      const nameMatch = a.studentNameKm?.toLowerCase().includes(term);
      const stopMatch = a.stopName?.toLowerCase().includes(term);
      return codeMatch || nameMatch || stopMatch;
    }
    return true;
  });

  // Single Assign Modal
  const [showAssignModal, setShowAssignModal] = useState<boolean>(false);
  const [assignForm, setAssignForm] = useState<AssignStudentBusRequest>({
    studentId: 1,
    routeId: 1,
    stopId: 1,
    startDate: new Date().toISOString().substring(0, 10),
  });
  const [assignError, setAssignError] = useState<string | null>(null);

  const selectedRouteForAssign = routes.find((r) => r.id === assignForm.routeId);
  const routeStops = selectedRouteForAssign?.stops || [];

  const openSingleAssignModal = () => {
    setAssignError(null);
    const defaultRoute = routes[0];
    const defaultStop = defaultRoute?.stops?.[0];
    setAssignForm({
      studentId: studentList.length > 0 ? studentList[0].id : 1,
      routeId: defaultRoute ? defaultRoute.id : 1,
      stopId: defaultStop ? defaultStop.id : 1,
      startDate: new Date().toISOString().substring(0, 10),
    });
    setShowAssignModal(true);
  };

  const assignMutation = useMutation({
    mutationFn: (req: AssignStudentBusRequest) => servicesApi.assignStudent(req),
    onSuccess: (res: BusAssignmentDto) => {
      queryClient.invalidateQueries({ queryKey: ['transport'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      setShowAssignModal(false);
      setNotification({
        type: 'success',
        message: `បានចាត់ចែងសិស្ស '${res.studentNameKm}' ជិះខ្សែរត់ '${res.routeName}' ដោយជោគជ័យ!`,
      });
    },
    onError: (err: any) => {
      setAssignError(err.response?.data?.messageKh || 'មានបញ្ហាក្នុងការចាត់ចែងសិស្ស');
    },
  });

  // Bulk Assign Modal
  const [showBulkAssignModal, setShowBulkAssignModal] = useState<boolean>(false);
  const [bulkClassId, setBulkClassId] = useState<number>(classList.length > 0 ? classList[0].id : 1);
  const [bulkRouteId, setBulkRouteId] = useState<number>(routes.length > 0 ? routes[0].id : 1);
  const [bulkStopId, setBulkStopId] = useState<number>(1);
  const [selectedStudentIds, setSelectedStudentIds] = useState<number[]>([]);
  const [bulkStartDate, setBulkStartDate] = useState<string>(new Date().toISOString().substring(0, 10));

  const bulkRoute = routes.find((r) => r.id === bulkRouteId);
  const bulkRouteStops = bulkRoute?.stops || [];

  const { data: classEnrollments = [] } = useQuery({
    queryKey: ['classEnrollments', bulkClassId],
    queryFn: () => studentsApi.getClassEnrollments(bulkClassId),
    enabled: showBulkAssignModal && bulkClassId > 0,
  });

  const openBulkAssignModal = () => {
    const defaultRoute = routes[0];
    setBulkRouteId(defaultRoute ? defaultRoute.id : 1);
    setBulkStopId(defaultRoute?.stops?.[0]?.id || 1);
    setSelectedStudentIds([]);
    setShowBulkAssignModal(true);
  };

  const handleToggleSelectAllClass = () => {
    if (selectedStudentIds.length === classEnrollments.length) {
      setSelectedStudentIds([]);
    } else {
      setSelectedStudentIds(classEnrollments.map((e) => e.studentId));
    }
  };

  const handleToggleStudent = (sId: number) => {
    if (selectedStudentIds.includes(sId)) {
      setSelectedStudentIds(selectedStudentIds.filter((id) => id !== sId));
    } else {
      setSelectedStudentIds([...selectedStudentIds, sId]);
    }
  };

  const bulkAssignMutation = useMutation({
    mutationFn: (req: BulkAssignBusRequest) => servicesApi.bulkAssignStudents(req),
    onSuccess: (res) => {
      queryClient.invalidateQueries({ queryKey: ['transport'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      setShowBulkAssignModal(false);
      setNotification({
        type: 'success',
        message: res.message,
      });
    },
    onError: (err: any) => {
      setNotification({
        type: 'error',
        message: err.response?.data?.messageKh || 'មានបញ្ហាក្នុងការចាត់ចែងសិស្សជាក្រុម',
      });
    },
  });

  // End Assignment Action
  const handleEndAssignment = async (id: number) => {
    if (!window.confirm('តើអ្នកពិតជាចង់បញ្ចប់ការជិះរថយន្តរបស់សិស្សនេះមែនទេ? (វិក្កយបត្រខែបន្ទាប់នឹងលែងគិតថ្លៃឡាន)')) {
      return;
    }
    try {
      await servicesApi.endAssignment(id);
      queryClient.invalidateQueries({ queryKey: ['transport'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      setNotification({ type: 'success', message: 'បានបញ្ចប់ការជិះរថយន្តដោយជោគជ័យ' });
    } catch (err: any) {
      setNotification({ type: 'error', message: err.response?.data?.messageKh || 'មិនអាចបញ្ចប់ការជិះបានទេ' });
    }
  };

  // ==========================================================================
  // TAB 3: DAY CARE ENROLLMENTS
  // ==========================================================================
  const { data: daycareEnrollments = [], isLoading: isLoadingDaycare } = useQuery({
    queryKey: ['daycare', 'enrollments'],
    queryFn: () => servicesApi.getDaycareEnrollments(),
  });

  const [showDaycareModal, setShowDaycareModal] = useState<boolean>(false);
  const [daycareForm, setDaycareForm] = useState<CreateDaycareEnrollmentRequest>({
    studentId: studentList.length > 0 ? studentList[0].id : 1,
    careType: 'DAY',
    startDate: new Date().toISOString().substring(0, 10),
    monthlyFee: 50.0,
  });
  const [daycareError, setDaycareError] = useState<string | null>(null);

  const openDaycareModal = () => {
    setDaycareError(null);
    setDaycareForm({
      studentId: studentList.length > 0 ? studentList[0].id : 1,
      careType: 'DAY',
      startDate: new Date().toISOString().substring(0, 10),
      monthlyFee: 50.0,
    });
    setShowDaycareModal(true);
  };

  const handleCareTypeChange = (type: string) => {
    setDaycareForm({
      ...daycareForm,
      careType: type,
      monthlyFee: type === 'DAY' ? 50.0 : 100.0,
    });
  };

  const daycareEnrollMutation = useMutation({
    mutationFn: (req: CreateDaycareEnrollmentRequest) => servicesApi.enrollDaycareStudent(req),
    onSuccess: (res) => {
      queryClient.invalidateQueries({ queryKey: ['daycare'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      setShowDaycareModal(false);
      setNotification({
        type: 'success',
        message: `បានចុះឈ្មោះសិស្ស '${res.studentNameKm}' ចូល Day Care ដោយជោគជ័យ!`,
      });
    },
    onError: (err: any) => {
      setDaycareError(err.response?.data?.messageKh || 'មានបញ្ហាក្នុងការចុះឈ្មោះ Day Care');
    },
  });

  const handleEndDaycareEnrollment = async (id: number) => {
    if (!window.confirm('តើអ្នកពិតជាចង់បញ្ចប់ការចុះឈ្មោះ Day Care របស់សិស្សនេះមែនទេ? (វិក្កយបត្រខែបន្ទាប់នឹងលែងគិតថ្លៃ Day Care)')) {
      return;
    }
    try {
      await servicesApi.endDaycareEnrollment(id);
      queryClient.invalidateQueries({ queryKey: ['daycare'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      setNotification({ type: 'success', message: 'បានបញ្ចប់ការចុះឈ្មោះ Day Care ដោយជោគជ័យ' });
    } catch (err: any) {
      setNotification({ type: 'error', message: err.response?.data?.messageKh || 'មិនអាចបញ្ចប់បានទេ' });
    }
  };

  // ==========================================================================
  // TAB 4: DAY CARE DAILY CHECK-IN/OUT BOARD
  // ==========================================================================
  const [boardDate, setBoardDate] = useState<string>(new Date().toISOString().substring(0, 10));

  const { data: dailyBoard, isLoading: isLoadingBoard, refetch: refetchBoard } = useQuery({
    queryKey: ['daycare', 'dailyBoard', boardDate],
    queryFn: () => servicesApi.getDaycareDailyBoard(boardDate),
    enabled: activeTab === 'daily-board',
  });

  // Local state for editable daily board rows
  const [boardRows, setBoardRows] = useState<Record<number, { checkIn: string; checkOut: string; pickedUpBy: string; note: string }>>({});

  React.useEffect(() => {
    if (dailyBoard?.records) {
      const initial: Record<number, { checkIn: string; checkOut: string; pickedUpBy: string; note: string }> = {};
      dailyBoard.records.forEach((r) => {
        initial[r.studentId] = {
          checkIn: r.checkIn || '',
          checkOut: r.checkOut || '',
          pickedUpBy: r.pickedUpBy || '',
          note: r.note || '',
        };
      });
      setBoardRows(initial);
    }
  }, [dailyBoard]);

  const handleRowChange = (studentId: number, field: string, val: string) => {
    setBoardRows((prev) => ({
      ...prev,
      [studentId]: {
        ...(prev[studentId] || { checkIn: '', checkOut: '', pickedUpBy: '', note: '' }),
        [field]: val,
      },
    }));
  };

  const handleQuickCheckIn = (studentId: number) => {
    const now = new Date();
    const timeStr = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;
    handleRowChange(studentId, 'checkIn', timeStr);
  };

  const handleQuickCheckOut = (studentId: number) => {
    const now = new Date();
    const timeStr = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;
    handleRowChange(studentId, 'checkOut', timeStr);
  };

  const saveLogMutation = useMutation({
    mutationFn: (req: SaveDaycareLogRequest) => servicesApi.saveDaycareLog(req),
    onSuccess: (res: DaycareLogDto) => {
      refetchBoard();
      setNotification({
        type: 'success',
        message: `កត់ត្រាវត្តមានសិស្ស '${res.studentNameKm}' ជោគជ័យ`,
      });
    },
    onError: (err: any) => {
      setNotification({
        type: 'error',
        message: err.response?.data?.messageKh || 'មិនអាចរក្សាទុកវត្តមានបានទេ',
      });
    },
  });

  const handleSaveSingleRow = (studentId: number) => {
    const row = boardRows[studentId];
    if (!row) return;
    saveLogMutation.mutate({
      studentId,
      logDate: boardDate,
      checkIn: row.checkIn,
      checkOut: row.checkOut,
      pickedUpBy: row.pickedUpBy,
      note: row.note,
    });
  };

  const handleSaveAllRows = async () => {
    const logsToSave: SaveDaycareLogRequest[] = Object.entries(boardRows).map(([sId, r]) => ({
      studentId: parseInt(sId),
      logDate: boardDate,
      checkIn: r.checkIn,
      checkOut: r.checkOut,
      pickedUpBy: r.pickedUpBy,
      note: r.note,
    }));

    if (logsToSave.length === 0) return;

    try {
      await servicesApi.batchSaveDaycareLogs({ logs: logsToSave });
      refetchBoard();
      setNotification({
        type: 'success',
        message: 'រក្សាទុកវត្តមាន Check-in/out ទាំងអស់ជោគជ័យ!',
      });
    } catch (err: any) {
      setNotification({
        type: 'error',
        message: err.response?.data?.messageKh || 'មានបញ្ហាក្នុងការរក្សាទុកវត្តមានទាំងអស់',
      });
    }
  };

  // ==========================================================================
  // TAB 5: PRINTABLE MANIFESTS
  // ==========================================================================
  const [printType, setPrintType] = useState<'bus' | 'daycare'>('bus');
  const [printRouteId, setPrintRouteId] = useState<number>(routes.length > 0 ? routes[0].id : 1);
  const selectedPrintRoute = routes.find((r) => r.id === printRouteId);
  const printAssignments = assignments.filter((a) => a.routeId === printRouteId && a.status === 'ACTIVE');
  const activeDaycareStudents = daycareEnrollments.filter((d) => d.status === 'ACTIVE');

  return (
    <div className="space-y-6">
      {/* Top Banner */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 bg-white p-6 rounded-2xl shadow-sm border border-gray-100 print:hidden">
        <div>
          <div className="flex items-center gap-3 mb-1">
            <div className="p-2.5 bg-blue-100 text-blue-700 rounded-xl">
              <Bus className="w-6 h-6" />
            </div>
            <div>
              <h1 className="text-xl font-bold font-moul text-gray-800">
                សេវាដឹកជញ្ជូនរថយន្ត & ថែទាំកុមារ Day Care
              </h1>
              <p className="text-sm font-khmer text-gray-500">
                គ្រប់គ្រងខ្សែរត់រថយន្តក្រុង ចំណត ការចាត់ចែងសិស្សជិះឡាន ការចុះឈ្មោះ Day Care និងវត្តមាន Check-in/out
              </p>
            </div>
          </div>
        </div>

        {/* Quick Actions */}
        <div className="flex items-center gap-2">
          {activeTab === 'routes' && (
            <button
              onClick={openCreateRouteModal}
              className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white font-khmer font-semibold text-xs rounded-xl shadow-sm transition flex items-center gap-1.5"
            >
              <Plus className="w-4 h-4" />
              <span>បង្កើតខ្សែរត់ថ្មី</span>
            </button>
          )}

          {activeTab === 'assignments' && (
            <div className="flex items-center gap-2">
              <button
                onClick={openSingleAssignModal}
                className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white font-khmer font-semibold text-xs rounded-xl shadow-sm transition flex items-center gap-1.5"
              >
                <Plus className="w-4 h-4" />
                <span>ចាត់ចែងសិស្ស</span>
              </button>
              <button
                onClick={openBulkAssignModal}
                className="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white font-khmer font-semibold text-xs rounded-xl shadow-sm transition flex items-center gap-1.5"
              >
                <Users className="w-4 h-4" />
                <span>ចាត់ចែងជាក្រុម</span>
              </button>
            </div>
          )}

          {activeTab === 'daycare' && (
            <button
              onClick={openDaycareModal}
              className="px-4 py-2 bg-purple-600 hover:bg-purple-700 text-white font-khmer font-semibold text-xs rounded-xl shadow-sm transition flex items-center gap-1.5"
            >
              <Plus className="w-4 h-4" />
              <span>ចុះឈ្មោះ Day Care</span>
            </button>
          )}

          {activeTab === 'daily-board' && (
            <button
              onClick={handleSaveAllRows}
              className="px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white font-khmer font-semibold text-xs rounded-xl shadow-sm transition flex items-center gap-1.5"
            >
              <CheckCircle2 className="w-4 h-4" />
              <span>រក្សាទុកវត្តមានទាំងអស់</span>
            </button>
          )}

          {activeTab === 'print' && (
            <button
              onClick={() => window.print()}
              className="px-4 py-2 bg-gray-800 hover:bg-gray-900 text-white font-khmer font-semibold text-xs rounded-xl shadow-sm transition flex items-center gap-1.5"
            >
              <Printer className="w-4 h-4" />
              <span>បោះពុម្ព</span>
            </button>
          )}
        </div>
      </div>

      {/* Notification */}
      {notification && (
        <div
          className={`flex items-center justify-between p-4 rounded-xl border print:hidden ${
            notification.type === 'success'
              ? 'bg-emerald-50 border-emerald-200 text-emerald-800'
              : 'bg-red-50 border-red-200 text-red-800'
          }`}
        >
          <div className="flex items-center gap-3">
            {notification.type === 'success' ? (
              <CheckCircle2 className="w-5 h-5 text-emerald-600" />
            ) : (
              <AlertCircle className="w-5 h-5 text-red-600" />
            )}
            <span className="text-sm font-khmer">{notification.message}</span>
          </div>
          <button
            onClick={() => setNotification(null)}
            className="text-gray-400 hover:text-gray-600 transition"
          >
            <X className="w-4 h-4" />
          </button>
        </div>
      )}

      {/* Navigation Tabs */}
      <div className="flex border-b border-gray-200 bg-white px-6 rounded-t-2xl shadow-sm print:hidden overflow-x-auto">
        <button
          onClick={() => setActiveTab('routes')}
          className={`py-4 px-4 font-khmer font-semibold text-sm border-b-2 transition flex items-center gap-2 whitespace-nowrap ${
            activeTab === 'routes'
              ? 'border-blue-600 text-blue-700'
              : 'border-transparent text-gray-500 hover:text-gray-700'
          }`}
        >
          <Bus className="w-4 h-4" />
          <span>ខ្សែរត់ & ចំណតរថយន្ត ({routes.length})</span>
        </button>

        <button
          onClick={() => setActiveTab('assignments')}
          className={`py-4 px-4 font-khmer font-semibold text-sm border-b-2 transition flex items-center gap-2 whitespace-nowrap ${
            activeTab === 'assignments'
              ? 'border-blue-600 text-blue-700'
              : 'border-transparent text-gray-500 hover:text-gray-700'
          }`}
        >
          <Users className="w-4 h-4" />
          <span>ចាត់ចែងសិស្សជិះឡាន ({assignments.length})</span>
        </button>

        <button
          onClick={() => setActiveTab('daycare')}
          className={`py-4 px-4 font-khmer font-semibold text-sm border-b-2 transition flex items-center gap-2 whitespace-nowrap ${
            activeTab === 'daycare'
              ? 'border-blue-600 text-blue-700'
              : 'border-transparent text-gray-500 hover:text-gray-700'
          }`}
        >
          <Baby className="w-4 h-4" />
          <span>ចុះឈ្មោះ Day Care ({daycareEnrollments.length})</span>
        </button>

        <button
          onClick={() => setActiveTab('daily-board')}
          className={`py-4 px-4 font-khmer font-semibold text-sm border-b-2 transition flex items-center gap-2 whitespace-nowrap ${
            activeTab === 'daily-board'
              ? 'border-blue-600 text-blue-700'
              : 'border-transparent text-gray-500 hover:text-gray-700'
          }`}
        >
          <Clock className="w-4 h-4" />
          <span>វត្តមាន Check-in/out ប្រចាំថ្ងៃ</span>
        </button>

        <button
          onClick={() => setActiveTab('print')}
          className={`py-4 px-4 font-khmer font-semibold text-sm border-b-2 transition flex items-center gap-2 whitespace-nowrap ${
            activeTab === 'print'
              ? 'border-blue-600 text-blue-700'
              : 'border-transparent text-gray-500 hover:text-gray-700'
          }`}
        >
          <Printer className="w-4 h-4" />
          <span>បោះពុម្ពបញ្ជីសិស្ស</span>
        </button>
      </div>

      {/* ==================================================================== */}
      {/* TAB 1: BUS ROUTES & STOPS                                            */}
      {/* ==================================================================== */}
      {activeTab === 'routes' && (
        <div className="space-y-6">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            {routes.map((route) => {
              const isFull = route.remainingSeats <= 0;
              return (
                <div
                  key={route.id}
                  className="bg-white rounded-2xl shadow-sm border border-gray-100 p-6 flex flex-col justify-between hover:border-blue-200 transition"
                >
                  <div>
                    {/* Header: Name + Badge */}
                    <div className="flex justify-between items-start mb-3">
                      <div>
                        <div className="flex items-center gap-2">
                          <span className="p-1.5 bg-blue-50 text-blue-700 rounded-lg">
                            <Bus className="w-4 h-4" />
                          </span>
                          <h3 className="font-khmer font-bold text-gray-800 text-base">{route.name}</h3>
                        </div>
                        <div className="text-xs font-mono text-gray-500 mt-1">
                          ស្លាកលេខ៖ <span className="font-bold text-gray-700">{route.vehiclePlate}</span>
                        </div>
                      </div>

                      <span
                        className={`px-3 py-1 text-xs font-khmer font-semibold rounded-full border ${
                          isFull
                            ? 'bg-red-50 text-red-700 border-red-200'
                            : 'bg-emerald-50 text-emerald-700 border-emerald-200'
                        }`}
                      >
                        {isFull ? 'ពេញចំណុះ (Full)' : `នៅសល់ ${route.remainingSeats} កន្លែង`}
                      </span>
                    </div>

                    {/* Driver & Fee info */}
                    <div className="grid grid-cols-2 gap-3 py-3 border-y border-gray-100 text-xs font-khmer">
                      <div>
                        <span className="text-gray-400 block">អ្នកបើកបរ៖</span>
                        <span className="font-semibold text-gray-800">{route.driverNameKm || '—'}</span>
                        {route.driverPhone && <span className="text-[11px] text-gray-500 block font-mono">{route.driverPhone}</span>}
                      </div>
                      <div>
                        <span className="text-gray-400 block">ថ្លៃសេវាប្រចាំខែ៖</span>
                        <span className="font-bold font-mono text-blue-700 text-sm">${route.monthlyFee.toFixed(2)}</span>
                        <span className="text-[11px] text-gray-400 block">/ សិស្ស ១ នាក់</span>
                      </div>
                    </div>

                    {/* Capacity Progress Bar */}
                    <div className="py-3">
                      <div className="flex justify-between text-xs font-khmer text-gray-500 mb-1.5">
                        <span>ចំណុះសរុប៖ {route.capacity} នាក់</span>
                        <span className="font-semibold text-gray-700">
                          {route.assignedCount} / {route.capacity} កន្លែង
                        </span>
                      </div>
                      <div className="w-full h-2.5 bg-gray-100 rounded-full overflow-hidden">
                        <div
                          className={`h-full transition-all duration-500 ${
                            isFull ? 'bg-red-500' : route.assignedCount / route.capacity > 0.8 ? 'bg-amber-500' : 'bg-blue-600'
                          }`}
                          style={{ width: `${Math.min(100, (route.assignedCount / route.capacity) * 100)}%` }}
                        />
                      </div>
                    </div>

                    {/* Stops Timeline */}
                    <div className="pt-2">
                      <div className="text-xs font-khmer font-semibold text-gray-600 mb-2 flex items-center gap-1.5">
                        <MapPin className="w-3.5 h-3.5 text-blue-600" />
                        <span>ចំណតរថយន្ត ({route.stops?.length || 0})</span>
                      </div>
                      <div className="space-y-1.5 pl-2 border-l-2 border-blue-100">
                        {route.stops?.map((stop, sIdx) => (
                          <div key={stop.id || sIdx} className="text-xs font-khmer flex justify-between items-center">
                            <span className="text-gray-700">
                              {stop.sortOrder}. {stop.name}
                            </span>
                            <span className="text-[11px] font-mono text-gray-400">
                              {stop.pickupTime} - {stop.dropoffTime}
                            </span>
                          </div>
                        ))}
                      </div>
                    </div>
                  </div>

                  {/* Actions */}
                  <div className="pt-4 mt-4 border-t border-gray-100 flex justify-end gap-2">
                    <button
                      onClick={() => {
                        setEditingRouteId(route.id);
                        setRouteForm({
                          name: route.name,
                          vehiclePlate: route.vehiclePlate,
                          driverStaffId: route.driverStaffId,
                          capacity: route.capacity,
                          monthlyFee: route.monthlyFee,
                          isActive: route.isActive,
                          stops: route.stops.map((s) => ({
                            name: s.name,
                            sortOrder: s.sortOrder,
                            pickupTime: s.pickupTime,
                            dropoffTime: s.dropoffTime,
                          })),
                        });
                        setShowRouteModal(true);
                      }}
                      className="px-3 py-1.5 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-khmer rounded-lg transition"
                    >
                      កែប្រែ
                    </button>
                    <button
                      onClick={() => {
                        setSelectedRouteFilter(route.id.toString());
                        setActiveTab('assignments');
                      }}
                      className="px-3 py-1.5 bg-blue-50 hover:bg-blue-100 text-blue-700 text-xs font-khmer font-semibold rounded-lg transition flex items-center gap-1"
                    >
                      <span>មើលសិស្សជិះ</span>
                      <ArrowRight className="w-3 h-3" />
                    </button>
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      )}

      {/* ==================================================================== */}
      {/* TAB 2: BUS ASSIGNMENTS                                               */}
      {/* ==================================================================== */}
      {activeTab === 'assignments' && (
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden space-y-4">
          {/* Filters & Search */}
          <div className="p-6 border-b border-gray-100 flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
            <div className="flex flex-wrap items-center gap-3 w-full sm:w-auto">
              {/* Route filter */}
              <div className="flex items-center gap-2">
                <span className="text-xs font-khmer text-gray-500">ខ្សែរត់៖</span>
                <select
                  value={selectedRouteFilter}
                  onChange={(e) => setSelectedRouteFilter(e.target.value)}
                  className="px-3 py-1.5 bg-gray-50 border border-gray-200 rounded-xl text-xs font-khmer focus:outline-none focus:ring-2 focus:ring-blue-500"
                >
                  <option value="ALL">ទាំងអស់ ({assignments.length})</option>
                  {routes.map((r) => (
                    <option key={r.id} value={r.id.toString()}>
                      {r.name} ({r.assignedCount}/{r.capacity})
                    </option>
                  ))}
                </select>
              </div>

              {/* Search */}
              <div className="relative flex-1 sm:w-64">
                <input
                  type="text"
                  value={assignmentSearch}
                  onChange={(e) => setAssignmentSearch(e.target.value)}
                  placeholder="ស្វែងរកតាមអត្តលេខ, ឈ្មោះ..."
                  className="w-full pl-8 pr-3 py-1.5 bg-gray-50 border border-gray-200 rounded-xl text-xs font-khmer focus:outline-none focus:ring-2 focus:ring-blue-500"
                />
                <Search className="w-3.5 h-3.5 text-gray-400 absolute left-2.5 top-2" />
              </div>
            </div>

            <div className="text-xs font-khmer text-gray-500">
              សរុប៖ <span className="font-bold text-gray-800">{filteredAssignments.length}</span> សិស្ស
            </div>
          </div>

          {/* Table */}
          {isLoadingAssignments ? (
            <div className="p-12 text-center font-khmer text-gray-500 flex items-center justify-center gap-2">
              <RefreshCw className="w-4 h-4 animate-spin text-blue-600" />
              <span>កំពុងទាញយកបញ្ជីចាត់ចែងសិស្ស...</span>
            </div>
          ) : filteredAssignments.length === 0 ? (
            <div className="p-16 text-center font-khmer text-gray-500 text-sm">
              មិនទាន់មានសិស្សចាត់ចែងជិះរថយន្តនៅឡើយទេ
            </div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="bg-gray-50/80 border-b border-gray-100 text-xs font-khmer text-gray-600">
                    <th className="py-3.5 px-6">សិស្ស</th>
                    <th className="py-3.5 px-6">ខ្សែរត់រថយន្ត</th>
                    <th className="py-3.5 px-6">ចំណតឡើង/ចុះ</th>
                    <th className="py-3.5 px-6">ម៉ោងទៅ/មក</th>
                    <th className="py-3.5 px-6 text-right">ថ្លៃសេវា/ខែ</th>
                    <th className="py-3.5 px-6">កាលបរិច្ឆេទចាប់ផ្តើម</th>
                    <th className="py-3.5 px-6 text-center">ស្ថានភាព</th>
                    <th className="py-3.5 px-6 text-right">សកម្មភាព</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100 text-sm font-khmer">
                  {filteredAssignments.map((a) => (
                    <tr key={a.id} className="hover:bg-blue-50/30 transition">
                      <td className="py-4 px-6">
                        <div className="font-bold text-gray-800">{a.studentNameKm}</div>
                        <div className="text-xs font-mono text-gray-400">{a.studentCode}</div>
                      </td>
                      <td className="py-4 px-6">
                        <div className="font-semibold text-gray-800">{a.routeName}</div>
                        <div className="text-xs font-mono text-gray-500">{a.vehiclePlate}</div>
                      </td>
                      <td className="py-4 px-6 text-gray-700">
                        {a.stopName}
                      </td>
                      <td className="py-4 px-6 text-xs font-mono text-gray-600">
                        {a.pickupTime || '—'} - {a.dropoffTime || '—'}
                      </td>
                      <td className="py-4 px-6 text-right font-mono font-bold text-blue-700">
                        ${a.monthlyFee ? a.monthlyFee.toFixed(2) : '0.00'}
                      </td>
                      <td className="py-4 px-6 text-xs text-gray-500 font-mono">
                        {a.startDate}
                      </td>
                      <td className="py-4 px-6 text-center">
                        <span
                          className={`px-2.5 py-1 text-xs font-semibold rounded-full ${
                            a.status === 'ACTIVE'
                              ? 'bg-emerald-100 text-emerald-800'
                              : 'bg-gray-100 text-gray-600'
                          }`}
                        >
                          {a.status === 'ACTIVE' ? 'សកម្ម (Active)' : 'បានបញ្ចប់'}
                        </span>
                      </td>
                      <td className="py-4 px-6 text-right">
                        {a.status === 'ACTIVE' && (
                          <button
                            onClick={() => handleEndAssignment(a.id)}
                            className="px-3 py-1 bg-red-50 hover:bg-red-100 text-red-600 text-xs font-khmer font-medium rounded-lg transition"
                          >
                            បញ្ចប់ការជិះ
                          </button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {/* ==================================================================== */}
      {/* TAB 3: DAY CARE ENROLLMENTS                                          */}
      {/* ==================================================================== */}
      {activeTab === 'daycare' && (
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden space-y-4">
          <div className="p-6 border-b border-gray-100 flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
            <div>
              <h2 className="font-khmer font-bold text-gray-800 text-lg flex items-center gap-2">
                <Baby className="w-5 h-5 text-purple-600" />
                <span>បញ្ជីសិស្សចុះឈ្មោះថែទាំកុមារ (Day Care Enrollments)</span>
              </h2>
              <p className="text-xs font-khmer text-gray-500">
                សេវាថែទាំកុមារពេលថ្ងៃ (Day) និងស្នាក់នៅគេងពេលយប់ (Overnight)
              </p>
            </div>

            <div className="px-4 py-2 bg-purple-50 text-purple-700 text-xs font-khmer font-semibold rounded-xl border border-purple-200">
              សរុប៖ {daycareEnrollments.length} នាក់
            </div>
          </div>

          {isLoadingDaycare ? (
            <div className="p-12 text-center font-khmer text-gray-500 flex items-center justify-center gap-2">
              <RefreshCw className="w-4 h-4 animate-spin text-purple-600" />
              <span>កំពុងទាញយកបញ្ជី Day Care...</span>
            </div>
          ) : daycareEnrollments.length === 0 ? (
            <div className="p-16 text-center font-khmer text-gray-500 text-sm">
              មិនទាន់មានសិស្សចុះឈ្មោះ Day Care នៅឡើយទេ
            </div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="bg-gray-50/80 border-b border-gray-100 text-xs font-khmer text-gray-600">
                    <th className="py-3.5 px-6">សិស្ស</th>
                    <th className="py-3.5 px-6 text-center">ប្រភេទ Day Care</th>
                    <th className="py-3.5 px-6 text-right">តម្លៃសេវា/ខែ</th>
                    <th className="py-3.5 px-6">កាលបរិច្ឆេទចាប់ផ្តើម</th>
                    <th className="py-3.5 px-6">កាលបរិច្ឆេទបញ្ចប់</th>
                    <th className="py-3.5 px-6 text-center">ស្ថានភាព</th>
                    <th className="py-3.5 px-6 text-right">សកម្មភាព</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100 text-sm font-khmer">
                  {daycareEnrollments.map((dc) => (
                    <tr key={dc.id} className="hover:bg-purple-50/30 transition">
                      <td className="py-4 px-6">
                        <div className="font-bold text-gray-800">{dc.studentNameKm}</div>
                        <div className="text-xs font-mono text-gray-400">{dc.studentCode}</div>
                      </td>
                      <td className="py-4 px-6 text-center">
                        <span
                          className={`px-3 py-1 text-xs font-semibold rounded-full ${
                            dc.careType === 'OVERNIGHT'
                              ? 'bg-indigo-100 text-indigo-700'
                              : 'bg-purple-100 text-purple-700'
                          }`}
                        >
                          {dc.careType === 'OVERNIGHT' ? 'ស្នាក់នៅយប់ (Overnight)' : 'ពេលថ្ងៃ (Day)'}
                        </span>
                      </td>
                      <td className="py-4 px-6 text-right font-mono font-bold text-purple-700">
                        ${dc.monthlyFee.toFixed(2)}
                      </td>
                      <td className="py-4 px-6 text-xs text-gray-600 font-mono">
                        {dc.startDate}
                      </td>
                      <td className="py-4 px-6 text-xs text-gray-500 font-mono">
                        {dc.endDate || '—'}
                      </td>
                      <td className="py-4 px-6 text-center">
                        <span
                          className={`px-2.5 py-1 text-xs font-semibold rounded-full ${
                            dc.status === 'ACTIVE'
                              ? 'bg-emerald-100 text-emerald-800'
                              : 'bg-gray-100 text-gray-600'
                          }`}
                        >
                          {dc.status === 'ACTIVE' ? 'សកម្ម (Active)' : 'បានបញ្ចប់'}
                        </span>
                      </td>
                      <td className="py-4 px-6 text-right">
                        {dc.status === 'ACTIVE' && (
                          <button
                            onClick={() => handleEndDaycareEnrollment(dc.id)}
                            className="px-3 py-1 bg-red-50 hover:bg-red-100 text-red-600 text-xs font-khmer font-medium rounded-lg transition"
                          >
                            បញ្ចប់ការចុះឈ្មោះ
                          </button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {/* ==================================================================== */}
      {/* TAB 4: DAILY DAYCARE BOARD & LOGS                                    */}
      {/* ==================================================================== */}
      {activeTab === 'daily-board' && (
        <div className="space-y-6">
          {/* Header Controls & Summary Stats */}
          <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100 flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
            <div className="flex items-center gap-3">
              <label className="text-xs font-khmer font-semibold text-gray-600">កាលបរិច្ឆេទ៖</label>
              <input
                type="date"
                value={boardDate}
                onChange={(e) => setBoardDate(e.target.value)}
                className="px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs font-mono font-medium focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
              <button
                type="button"
                onClick={() => setBoardDate(new Date().toISOString().substring(0, 10))}
                className="px-3 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-khmer rounded-xl transition"
              >
                ថ្ងៃនេះ
              </button>
            </div>

            {/* Metrics */}
            <div className="flex items-center gap-3">
              <div className="px-3 py-1.5 bg-blue-50 border border-blue-200 rounded-xl text-xs font-khmer text-blue-700">
                សរុប៖ <span className="font-bold">{dailyBoard?.totalEnrolled || 0}</span> នាក់
              </div>
              <div className="px-3 py-1.5 bg-emerald-50 border border-emerald-200 rounded-xl text-xs font-khmer text-emerald-700">
                បាន Check-in៖ <span className="font-bold">{dailyBoard?.checkedInCount || 0}</span> នាក់
              </div>
              <div className="px-3 py-1.5 bg-purple-50 border border-purple-200 rounded-xl text-xs font-khmer text-purple-700">
                បាន Check-out៖ <span className="font-bold">{dailyBoard?.checkedOutCount || 0}</span> នាក់
              </div>
            </div>
          </div>

          {/* Table */}
          <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
            {isLoadingBoard ? (
              <div className="p-12 text-center font-khmer text-gray-500 flex items-center justify-center gap-2">
                <RefreshCw className="w-4 h-4 animate-spin text-blue-600" />
                <span>កំពុងទាញយកតារាង Check-in/out...</span>
              </div>
            ) : !dailyBoard?.records || dailyBoard.records.length === 0 ? (
              <div className="p-16 text-center font-khmer text-gray-500 text-sm">
                គ្មានសិស្សសកម្ម Day Care នៅកាលបរិច្ឆេទនេះឡើយ
              </div>
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full text-left border-collapse">
                  <thead>
                    <tr className="bg-gray-50/80 border-b border-gray-100 text-xs font-khmer text-gray-600">
                      <th className="py-3.5 px-6">សិស្ស</th>
                      <th className="py-3.5 px-6">ប្រភេទ</th>
                      <th className="py-3.5 px-6 text-center">ស្ថានភាព</th>
                      <th className="py-3.5 px-6">ម៉ោង Check-in</th>
                      <th className="py-3.5 px-6">ម៉ោង Check-out</th>
                      <th className="py-3.5 px-6">អ្នកមកទទួល</th>
                      <th className="py-3.5 px-6">កំណត់ចំណាំ</th>
                      <th className="py-3.5 px-6 text-right">រក្សាទុក</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-gray-100 text-sm font-khmer">
                    {dailyBoard.records.map((r) => {
                      const rowState = boardRows[r.studentId] || { checkIn: '', checkOut: '', pickedUpBy: '', note: '' };
                      return (
                        <tr key={r.studentId} className="hover:bg-gray-50/50 transition">
                          <td className="py-4 px-6">
                            <div className="font-bold text-gray-800">{r.studentNameKm}</div>
                            <div className="text-xs font-mono text-gray-400">{r.studentCode}</div>
                          </td>
                          <td className="py-4 px-6 text-xs text-gray-600">
                            {r.careType === 'OVERNIGHT' ? 'ស្នាក់នៅយប់' : 'ពេលថ្ងៃ'}
                          </td>
                          <td className="py-4 px-6 text-center">
                            <span
                              className={`px-2.5 py-1 text-xs font-semibold rounded-full ${
                                r.status === 'CHECKED_OUT'
                                  ? 'bg-purple-100 text-purple-700'
                                  : r.status === 'CHECKED_IN'
                                  ? 'bg-emerald-100 text-emerald-700'
                                  : 'bg-gray-100 text-gray-500'
                              }`}
                            >
                              {r.status === 'CHECKED_OUT'
                                ? 'បានចេញ (Out)'
                                : r.status === 'CHECKED_IN'
                                ? 'បានចូល (In)'
                                : 'មិនទាន់មក'}
                            </span>
                          </td>
                          <td className="py-4 px-6">
                            <div className="flex items-center gap-1">
                              <input
                                type="text"
                                placeholder="07:30"
                                value={rowState.checkIn}
                                onChange={(e) => handleRowChange(r.studentId, 'checkIn', e.target.value)}
                                className="w-16 px-1.5 py-1 bg-white border border-gray-200 rounded-lg text-xs font-mono focus:ring-1 focus:ring-blue-500"
                              />
                              <button
                                type="button"
                                onClick={() => handleRowChange(r.studentId, 'checkIn', '08:00')}
                                className="px-1.5 py-1 bg-gray-100 hover:bg-gray-200 text-gray-700 rounded text-[10px] font-mono"
                                title="08:00 AM"
                              >
                                08:00
                              </button>
                              <button
                                type="button"
                                onClick={() => handleQuickCheckIn(r.studentId)}
                                className="px-1.5 py-1 bg-emerald-50 hover:bg-emerald-100 text-emerald-700 rounded text-[10px] font-khmer font-semibold"
                                title="ដាក់ម៉ោងបច្ចុប្បន្ន"
                              >
                                ឥឡូវ
                              </button>
                            </div>
                          </td>
                          <td className="py-4 px-6">
                            <div className="flex items-center gap-1">
                              <input
                                type="text"
                                placeholder="17:00"
                                value={rowState.checkOut}
                                onChange={(e) => handleRowChange(r.studentId, 'checkOut', e.target.value)}
                                className="w-16 px-1.5 py-1 bg-white border border-gray-200 rounded-lg text-xs font-mono focus:ring-1 focus:ring-blue-500"
                              />
                              <button
                                type="button"
                                onClick={() => handleRowChange(r.studentId, 'checkOut', '17:00')}
                                className="px-1.5 py-1 bg-gray-100 hover:bg-gray-200 text-gray-700 rounded text-[10px] font-mono"
                                title="17:00 PM"
                              >
                                17:00
                              </button>
                              <button
                                type="button"
                                onClick={() => handleQuickCheckOut(r.studentId)}
                                className="px-1.5 py-1 bg-purple-50 hover:bg-purple-100 text-purple-700 rounded text-[10px] font-khmer font-semibold"
                                title="ដាក់ម៉ោងបច្ចុប្បន្ន"
                              >
                                ឥឡូវ
                              </button>
                            </div>
                          </td>
                          <td className="py-4 px-6">
                            <input
                              type="text"
                              placeholder="ឧ. ម្តាយ, ឪពុក..."
                              value={rowState.pickedUpBy}
                              onChange={(e) => handleRowChange(r.studentId, 'pickedUpBy', e.target.value)}
                              className="w-36 px-2 py-1 bg-white border border-gray-200 rounded-lg text-xs font-khmer focus:ring-1 focus:ring-blue-500"
                            />
                          </td>
                          <td className="py-4 px-6">
                            <input
                              type="text"
                              placeholder="កំណត់ចំណាំ..."
                              value={rowState.note}
                              onChange={(e) => handleRowChange(r.studentId, 'note', e.target.value)}
                              className="w-40 px-2 py-1 bg-white border border-gray-200 rounded-lg text-xs font-khmer focus:ring-1 focus:ring-blue-500"
                            />
                          </td>
                          <td className="py-4 px-6 text-right">
                            <button
                              type="button"
                              onClick={() => handleSaveSingleRow(r.studentId)}
                              className="px-3 py-1 bg-blue-50 hover:bg-blue-100 text-blue-700 text-xs font-khmer font-semibold rounded-lg transition"
                            >
                              រក្សាទុក
                            </button>
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      )}

      {/* ==================================================================== */}
      {/* TAB 5: PRINTABLE MANIFESTS                                           */}
      {/* ==================================================================== */}
      {activeTab === 'print' && (
        <div className="space-y-6">
          {/* Controls Bar */}
          <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100 flex flex-col md:flex-row items-start md:items-center justify-between gap-4 print:hidden">
            <div className="flex flex-wrap items-center gap-3">
              {/* Type Switcher */}
              <div className="flex p-1 bg-gray-100 rounded-xl">
                <button
                  type="button"
                  onClick={() => setPrintType('bus')}
                  className={`px-3 py-1.5 rounded-lg text-xs font-khmer font-semibold transition flex items-center gap-1.5 ${
                    printType === 'bus' ? 'bg-white text-blue-700 shadow-sm' : 'text-gray-600 hover:text-gray-900'
                  }`}
                >
                  <Bus className="w-3.5 h-3.5" />
                  <span>បញ្ជីសិស្សជិះឡាន</span>
                </button>
                <button
                  type="button"
                  onClick={() => setPrintType('daycare')}
                  className={`px-3 py-1.5 rounded-lg text-xs font-khmer font-semibold transition flex items-center gap-1.5 ${
                    printType === 'daycare' ? 'bg-white text-purple-700 shadow-sm' : 'text-gray-600 hover:text-gray-900'
                  }`}
                >
                  <Baby className="w-3.5 h-3.5" />
                  <span>បញ្ជីសិស្ស Day Care</span>
                </button>
              </div>

              {printType === 'bus' && (
                <div className="flex items-center gap-2">
                  <label className="text-xs font-khmer font-semibold text-gray-600">ខ្សែរត់៖</label>
                  <select
                    value={printRouteId}
                    onChange={(e) => setPrintRouteId(parseInt(e.target.value))}
                    className="px-3 py-1.5 bg-gray-50 border border-gray-200 rounded-xl text-xs font-khmer focus:outline-none focus:ring-2 focus:ring-blue-500"
                  >
                    {routes.map((r) => (
                      <option key={r.id} value={r.id}>
                        {r.name} ({r.vehiclePlate}) - សិស្ស {r.assignedCount} នាក់
                      </option>
                    ))}
                  </select>
                </div>
              )}
            </div>

            <button
              onClick={() => window.print()}
              className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white font-khmer font-semibold text-xs rounded-xl shadow-sm transition flex items-center gap-1.5"
            >
              <Printer className="w-4 h-4" />
              <span>{printType === 'bus' ? 'បោះពុម្ពបញ្ជីរថយន្ត' : 'បោះពុម្ពបញ្ជី Day Care'}</span>
            </button>
          </div>

          {/* Printable Sheet */}
          {printType === 'bus' ? (
            <div className="bg-white p-8 rounded-2xl shadow-sm border border-gray-100 font-khmer" id="printable-bus-manifest">
              {/* National Header */}
              <div className="text-center mb-6">
                <div className="font-moul text-sm text-gray-800 tracking-wider mb-1">ព្រះរាជាណាចក្រកម្ពុជា</div>
                <div className="font-moul text-xs text-gray-700 tracking-wider">ជាតិ សាសនា ព្រះមហាក្សត្រ</div>
                <div className="w-24 h-0.5 bg-blue-600 mx-auto mt-2 mb-4"></div>
                <h2 className="font-moul text-base text-gray-900 mb-1">
                  បញ្ជីឈ្មោះសិស្សានុសិស្សជិះរថយន្តសាលា (BUS PASSENGER MANIFEST)
                </h2>
                <p className="text-xs text-gray-600">
                  {selectedPrintRoute?.name} • ស្លាកលេខ៖ <span className="font-mono font-bold">{selectedPrintRoute?.vehiclePlate}</span> • អ្នកបើកបរ៖ <span className="font-bold">{selectedPrintRoute?.driverNameKm}</span>
                </p>
              </div>

              {/* Table */}
              <table className="w-full text-left border-collapse border border-gray-300 text-xs">
                <thead>
                  <tr className="bg-gray-100 text-gray-800 border-b border-gray-300 font-bold">
                    <th className="py-2.5 px-3 border-r border-gray-300 text-center w-12">ល.រ</th>
                    <th className="py-2.5 px-4 border-r border-gray-300">អត្តលេខ</th>
                    <th className="py-2.5 px-4 border-r border-gray-300">ឈ្មោះសិស្ស</th>
                    <th className="py-2.5 px-4 border-r border-gray-300">ចំណតឡើង/ចុះ</th>
                    <th className="py-2.5 px-3 border-r border-gray-300 text-center">ម៉ោងទៅ</th>
                    <th className="py-2.5 px-3 border-r border-gray-300 text-center">ម៉ោងមក</th>
                    <th className="py-2.5 px-4 text-center">ហត្ថលេខាអ្នកបើកបរ</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-200">
                  {printAssignments.length === 0 ? (
                    <tr>
                      <td colSpan={7} className="py-8 text-center text-gray-400">
                        គ្មានសិស្សជិះក្នុងខ្សែរត់នេះឡើយ
                      </td>
                    </tr>
                  ) : (
                    printAssignments.map((a, idx) => (
                      <tr key={a.id}>
                        <td className="py-2.5 px-3 border-r border-gray-200 text-center font-mono">{idx + 1}</td>
                        <td className="py-2.5 px-4 border-r border-gray-200 font-mono font-bold">{a.studentCode}</td>
                        <td className="py-2.5 px-4 border-r border-gray-200 font-bold text-gray-800">{a.studentNameKm}</td>
                        <td className="py-2.5 px-4 border-r border-gray-200">{a.stopName}</td>
                        <td className="py-2.5 px-3 border-r border-gray-200 text-center font-mono">{a.pickupTime || '—'}</td>
                        <td className="py-2.5 px-3 border-r border-gray-200 text-center font-mono">{a.dropoffTime || '—'}</td>
                        <td className="py-2.5 px-4 text-center"></td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>

              {/* Signatures */}
              <div className="grid grid-cols-2 gap-8 pt-10 text-xs">
                <div className="text-center">
                  <div className="font-semibold text-gray-700">អ្នកបើកបររថយន្ត</div>
                  <div className="mt-16 text-gray-600">{selectedPrintRoute?.driverNameKm || 'ហត្ថលេខា'}</div>
                </div>
                <div className="text-center">
                  <div>រាជធានីភ្នំពេញ, ថ្ងៃទី....... ខែ....... ឆ្នាំ២០២៦</div>
                  <div className="font-semibold text-gray-700 mt-1">ប្រធានផ្នែកដឹកជញ្ជូន និងសេវាកម្ម</div>
                  <div className="mt-16 text-gray-600">ហត្ថលេខា និងត្រា</div>
                </div>
              </div>
            </div>
          ) : (
            <div className="bg-white p-8 rounded-2xl shadow-sm border border-gray-100 font-khmer" id="printable-daycare-manifest">
              {/* National Header */}
              <div className="text-center mb-6">
                <div className="font-moul text-sm text-gray-800 tracking-wider mb-1">ព្រះរាជាណាចក្រកម្ពុជា</div>
                <div className="font-moul text-xs text-gray-700 tracking-wider">ជាតិ សាសនា ព្រះមហាក្សត្រ</div>
                <div className="w-24 h-0.5 bg-purple-600 mx-auto mt-2 mb-4"></div>
                <h2 className="font-moul text-base text-gray-900 mb-1">
                  បញ្ជីឈ្មោះសិស្សានុសិស្សថែទាំកុមារ (DAY CARE ATTENDANCE MANIFEST)
                </h2>
                <p className="text-xs text-gray-600">
                  កាលបរិច្ឆេទ៖ <span className="font-mono font-bold">{boardDate}</span> • សិស្សសរុប៖ <span className="font-bold">{activeDaycareStudents.length} នាក់</span>
                </p>
              </div>

              {/* Table */}
              <table className="w-full text-left border-collapse border border-gray-300 text-xs">
                <thead>
                  <tr className="bg-gray-100 text-gray-800 border-b border-gray-300 font-bold">
                    <th className="py-2.5 px-3 border-r border-gray-300 text-center w-12">ល.រ</th>
                    <th className="py-2.5 px-4 border-r border-gray-300">អត្តលេខ</th>
                    <th className="py-2.5 px-4 border-r border-gray-300">ឈ្មោះសិស្ស</th>
                    <th className="py-2.5 px-4 border-r border-gray-300">ប្រភេទ Day Care</th>
                    <th className="py-2.5 px-3 border-r border-gray-300 text-center">ម៉ោងចូល</th>
                    <th className="py-2.5 px-3 border-r border-gray-300 text-center">ម៉ោងចេញ</th>
                    <th className="py-2.5 px-4 border-r border-gray-300">អ្នកមកទទួល</th>
                    <th className="py-2.5 px-4 text-center">ហត្ថលេខាអាណាព្យាបាល</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-200">
                  {activeDaycareStudents.length === 0 ? (
                    <tr>
                      <td colSpan={8} className="py-8 text-center text-gray-400">
                        គ្មានសិស្សចុះឈ្មោះ Day Care សកម្មឡើយ
                      </td>
                    </tr>
                  ) : (
                    activeDaycareStudents.map((d, idx) => {
                      const logRow = boardRows[d.studentId];
                      return (
                        <tr key={d.id}>
                          <td className="py-2.5 px-3 border-r border-gray-200 text-center font-mono">{idx + 1}</td>
                          <td className="py-2.5 px-4 border-r border-gray-200 font-mono font-bold">{d.studentCode}</td>
                          <td className="py-2.5 px-4 border-r border-gray-200 font-bold text-gray-800">{d.studentNameKm}</td>
                          <td className="py-2.5 px-4 border-r border-gray-200">
                            {d.careType === 'DAY' ? 'ពេលថ្ងៃ (Day)' : 'គេងយប់ (Overnight)'} (${d.monthlyFee}/ខែ)
                          </td>
                          <td className="py-2.5 px-3 border-r border-gray-200 text-center font-mono">{logRow?.checkIn || '—'}</td>
                          <td className="py-2.5 px-3 border-r border-gray-200 text-center font-mono">{logRow?.checkOut || '—'}</td>
                          <td className="py-2.5 px-4 border-r border-gray-200">{logRow?.pickedUpBy || '—'}</td>
                          <td className="py-2.5 px-4 text-center"></td>
                        </tr>
                      );
                    })
                  )}
                </tbody>
              </table>

              {/* Signatures */}
              <div className="grid grid-cols-2 gap-8 pt-10 text-xs">
                <div className="text-center">
                  <div className="font-semibold text-gray-700">គ្រូទទួលបន្ទុក Day Care</div>
                  <div className="mt-16 text-gray-600">ហត្ថលេខា</div>
                </div>
                <div className="text-center">
                  <div>រាជធានីភ្នំពេញ, ថ្ងៃទី....... ខែ....... ឆ្នាំ២០២៦</div>
                  <div className="font-semibold text-gray-700 mt-1">នាយកសាលា / ប្រធានផ្នែករដ្ឋបាល</div>
                  <div className="mt-16 text-gray-600">ហត្ថលេខា និងត្រា</div>
                </div>
              </div>
            </div>
          )}
        </div>
      )}

      {/* ==================================================================== */}
      {/* MODAL: CREATE / EDIT BUS ROUTE                                       */}
      {/* ==================================================================== */}
      {showRouteModal && (
        <div className="fixed inset-0 z-50 overflow-y-auto bg-black/60 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl shadow-2xl max-w-xl w-full overflow-hidden">
            <div className="flex items-center justify-between px-6 py-4 bg-blue-700 text-white">
              <div className="flex items-center gap-2">
                <Bus className="w-5 h-5 text-blue-200" />
                <h3 className="font-khmer font-bold text-base">
                  {editingRouteId ? 'កែប្រែខ្សែរត់រថយន្តក្រុង' : 'បង្កើតខ្សែរត់រថយន្តក្រុងថ្មី'}
                </h3>
              </div>
              <button onClick={() => setShowRouteModal(false)} className="text-white/80 hover:text-white transition">
                <X className="w-5 h-5" />
              </button>
            </div>

            <div className="p-6 space-y-4 max-h-[75vh] overflow-y-auto font-khmer text-xs">
              <div>
                <label className="block text-gray-700 font-semibold mb-1">ឈ្មោះខ្សែរត់ *</label>
                <input
                  type="text"
                  value={routeForm.name}
                  onChange={(e) => setRouteForm({ ...routeForm, name: e.target.value })}
                  placeholder="ឧ. ខ្សែរត់ទី ៣ - ចោមចៅ & ពោធិ៍សែនជ័យ"
                  className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-gray-700 font-semibold mb-1">ស្លាកលេខរថយន្ត *</label>
                  <input
                    type="text"
                    value={routeForm.vehiclePlate}
                    onChange={(e) => setRouteForm({ ...routeForm, vehiclePlate: e.target.value })}
                    placeholder="ឧ. ភ្នំពេញ 2C-9988"
                    className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                  />
                </div>
                <div>
                  <label className="block text-gray-700 font-semibold mb-1">អ្នកបើកបរ *</label>
                  <select
                    value={routeForm.driverStaffId}
                    onChange={(e) => setRouteForm({ ...routeForm, driverStaffId: parseInt(e.target.value) })}
                    className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                  >
                    {staffList.map((s) => (
                      <option key={s.id} value={s.id}>
                        {s.nameKm} ({s.position})
                      </option>
                    ))}
                  </select>
                </div>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-gray-700 font-semibold mb-1">ចំណុះកៅអីសរុប *</label>
                  <input
                    type="number"
                    min="1"
                    value={routeForm.capacity}
                    onChange={(e) => setRouteForm({ ...routeForm, capacity: parseInt(e.target.value) || 1 })}
                    className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs font-mono font-bold"
                  />
                </div>
                <div>
                  <label className="block text-gray-700 font-semibold mb-1">ថ្លៃសេវាប្រចាំខែ ($ USD) *</label>
                  <input
                    type="number"
                    step="0.01"
                    value={routeForm.monthlyFee}
                    onChange={(e) => setRouteForm({ ...routeForm, monthlyFee: parseFloat(e.target.value) || 0 })}
                    className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs font-mono font-bold text-blue-700"
                  />
                </div>
              </div>

              {/* Stops Setup */}
              <div className="pt-2">
                <div className="flex justify-between items-center mb-2">
                  <label className="font-semibold text-gray-800 flex items-center gap-1.5">
                    <MapPin className="w-3.5 h-3.5 text-blue-600" />
                    <span>ចំណតរថយន្តតាមខ្សែរត់</span>
                  </label>
                  <button
                    type="button"
                    onClick={handleAddStopToForm}
                    className="px-2.5 py-1 bg-blue-50 hover:bg-blue-100 text-blue-700 rounded-lg text-xs font-semibold flex items-center gap-1"
                  >
                    <Plus className="w-3 h-3" />
                    <span>បន្ថែមចំណត</span>
                  </button>
                </div>

                <div className="space-y-2">
                  {routeForm.stops?.map((stop, idx) => (
                    <div key={idx} className="flex items-center gap-2 bg-gray-50 p-2.5 rounded-xl border border-gray-200">
                      <span className="text-gray-400 font-mono text-xs w-5">{idx + 1}.</span>
                      <input
                        type="text"
                        value={stop.name}
                        onChange={(e) => {
                          const updated = [...(routeForm.stops || [])];
                          updated[idx].name = e.target.value;
                          setRouteForm({ ...routeForm, stops: updated });
                        }}
                        placeholder="ឈ្មោះចំណត..."
                        className="flex-1 px-2 py-1 bg-white border border-gray-200 rounded-lg text-xs"
                      />
                      <input
                        type="text"
                        value={stop.pickupTime}
                        onChange={(e) => {
                          const updated = [...(routeForm.stops || [])];
                          updated[idx].pickupTime = e.target.value;
                          setRouteForm({ ...routeForm, stops: updated });
                        }}
                        placeholder="06:30"
                        className="w-16 px-1.5 py-1 bg-white border border-gray-200 rounded-lg text-xs font-mono text-center"
                        title="ម៉ោងទៅ"
                      />
                      <input
                        type="text"
                        value={stop.dropoffTime}
                        onChange={(e) => {
                          const updated = [...(routeForm.stops || [])];
                          updated[idx].dropoffTime = e.target.value;
                          setRouteForm({ ...routeForm, stops: updated });
                        }}
                        placeholder="17:30"
                        className="w-16 px-1.5 py-1 bg-white border border-gray-200 rounded-lg text-xs font-mono text-center"
                        title="ម៉ោងមក"
                      />
                      {(routeForm.stops?.length || 0) > 1 && (
                        <button
                          type="button"
                          onClick={() => handleRemoveStopFromForm(idx)}
                          className="p-1 text-red-500 hover:bg-red-50 rounded"
                        >
                          <Trash2 className="w-3.5 h-3.5" />
                        </button>
                      )}
                    </div>
                  ))}
                </div>
              </div>
            </div>

            <div className="px-6 py-4 bg-gray-50 border-t border-gray-100 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setShowRouteModal(false)}
                className="px-4 py-2 border border-gray-300 text-gray-700 text-xs font-khmer rounded-xl hover:bg-gray-100 transition"
              >
                បោះបង់
              </button>
              <button
                type="button"
                onClick={() => routeMutation.mutate(routeForm)}
                disabled={routeMutation.isPending || !routeForm.name || !routeForm.vehiclePlate}
                className="px-5 py-2 bg-blue-600 hover:bg-blue-700 text-white text-xs font-khmer font-semibold rounded-xl transition shadow-sm"
              >
                {routeMutation.isPending ? 'កំពុងរក្សាទុក...' : 'រក្សាទុកខ្សែរត់'}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* ==================================================================== */}
      {/* MODAL: ASSIGN SINGLE STUDENT TO BUS                                  */}
      {/* ==================================================================== */}
      {showAssignModal && (
        <div className="fixed inset-0 z-50 overflow-y-auto bg-black/60 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl shadow-2xl max-w-md w-full overflow-hidden">
            <div className="flex items-center justify-between px-6 py-4 bg-blue-700 text-white">
              <div className="flex items-center gap-2">
                <Bus className="w-5 h-5 text-blue-200" />
                <h3 className="font-khmer font-bold text-base">ចាត់ចែងសិស្សជិះរថយន្ត</h3>
              </div>
              <button onClick={() => setShowAssignModal(false)} className="text-white/80 hover:text-white transition">
                <X className="w-5 h-5" />
              </button>
            </div>

            <div className="p-6 space-y-4 font-khmer text-xs">
              {/* Capacity warning if route full */}
              {selectedRouteForAssign && selectedRouteForAssign.remainingSeats <= 0 && (
                <div className="p-3 bg-red-50 border border-red-200 rounded-xl text-red-700 flex items-center gap-2">
                  <AlertCircle className="w-4 h-4 flex-shrink-0" />
                  <span>
                    រថយន្ត '{selectedRouteForAssign.name}' ពេញចំណុះហើយ (ចំណុះអតិបរមា {selectedRouteForAssign.capacity} នាក់) មិនអាចបន្ថែមសិស្សបានឡើយ!
                  </span>
                </div>
              )}

              {assignError && (
                <div className="p-3 bg-red-50 border border-red-200 rounded-xl text-red-700 flex items-center gap-2">
                  <AlertCircle className="w-4 h-4 flex-shrink-0" />
                  <span>{assignError}</span>
                </div>
              )}

              <div>
                <label className="block text-gray-700 font-semibold mb-1">ជ្រើសរើសសិស្ស *</label>
                <select
                  value={assignForm.studentId}
                  onChange={(e) => setAssignForm({ ...assignForm, studentId: parseInt(e.target.value) })}
                  className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                >
                  {studentList.map((s) => (
                    <option key={s.id} value={s.id}>
                      {s.code} - {s.nameKm} ({s.currentClassName || 'មិនទាន់មានថ្នាក់'})
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-gray-700 font-semibold mb-1">ជ្រើសរើសខ្សែរត់រថយន្ត *</label>
                <select
                  value={assignForm.routeId}
                  onChange={(e) => {
                    const rId = parseInt(e.target.value);
                    const r = routes.find((x) => x.id === rId);
                    setAssignForm({
                      ...assignForm,
                      routeId: rId,
                      stopId: r?.stops?.[0]?.id || 1,
                    });
                  }}
                  className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                >
                  {routes.map((r) => (
                    <option key={r.id} value={r.id}>
                      {r.name} - នៅសល់ {r.remainingSeats}/{r.capacity} កន្លែង (${r.monthlyFee}/ខែ)
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-gray-700 font-semibold mb-1">ជ្រើសរើសចំណតឡើង/ចុះ *</label>
                <select
                  value={assignForm.stopId}
                  onChange={(e) => setAssignForm({ ...assignForm, stopId: parseInt(e.target.value) })}
                  className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                >
                  {routeStops.map((st) => (
                    <option key={st.id} value={st.id}>
                      {st.sortOrder}. {st.name} ({st.pickupTime} - {st.dropoffTime})
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-gray-700 font-semibold mb-1">កាលបរិច្ឆេទចាប់ផ្តើម *</label>
                <input
                  type="date"
                  value={assignForm.startDate}
                  onChange={(e) => setAssignForm({ ...assignForm, startDate: e.target.value })}
                  className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs font-mono"
                />
              </div>
            </div>

            <div className="px-6 py-4 bg-gray-50 border-t border-gray-100 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setShowAssignModal(false)}
                className="px-4 py-2 border border-gray-300 text-gray-700 text-xs font-khmer rounded-xl hover:bg-gray-100 transition"
              >
                បោះបង់
              </button>
              <button
                type="button"
                onClick={() => assignMutation.mutate(assignForm)}
                disabled={assignMutation.isPending || (selectedRouteForAssign ? selectedRouteForAssign.remainingSeats <= 0 : false)}
                className="px-5 py-2 bg-blue-600 hover:bg-blue-700 disabled:bg-gray-300 text-white text-xs font-khmer font-semibold rounded-xl transition shadow-sm"
              >
                {assignMutation.isPending ? 'កំពុងចាត់ចែង...' : 'បញ្ជាក់ការចាត់ចែង'}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* ==================================================================== */}
      {/* MODAL: BULK ASSIGN STUDENTS                                          */}
      {/* ==================================================================== */}
      {showBulkAssignModal && (
        <div className="fixed inset-0 z-50 overflow-y-auto bg-black/60 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl shadow-2xl max-w-xl w-full overflow-hidden">
            <div className="flex items-center justify-between px-6 py-4 bg-indigo-700 text-white">
              <div className="flex items-center gap-2">
                <Users className="w-5 h-5 text-indigo-200" />
                <h3 className="font-khmer font-bold text-base">ចាត់ចែងសិស្សជាក្រុមឱ្យជិះរថយន្ត</h3>
              </div>
              <button onClick={() => setShowBulkAssignModal(false)} className="text-white/80 hover:text-white transition">
                <X className="w-5 h-5" />
              </button>
            </div>

            <div className="p-6 space-y-4 font-khmer text-xs max-h-[75vh] overflow-y-auto">
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-gray-700 font-semibold mb-1">ជ្រើសរើសថ្នាក់រៀន *</label>
                  <select
                    value={bulkClassId}
                    onChange={(e) => {
                      setBulkClassId(parseInt(e.target.value));
                      setSelectedStudentIds([]);
                    }}
                    className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                  >
                    {classList.map((c) => (
                      <option key={c.id} value={c.id}>
                        {c.name}
                      </option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-gray-700 font-semibold mb-1">កាលបរិច្ឆេទចាប់ផ្តើម *</label>
                  <input
                    type="date"
                    value={bulkStartDate}
                    onChange={(e) => setBulkStartDate(e.target.value)}
                    className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs font-mono"
                  />
                </div>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-gray-700 font-semibold mb-1">ជ្រើសរើសខ្សែរត់រថយន្ត *</label>
                  <select
                    value={bulkRouteId}
                    onChange={(e) => {
                      const rId = parseInt(e.target.value);
                      const r = routes.find((x) => x.id === rId);
                      setBulkRouteId(rId);
                      setBulkStopId(r?.stops?.[0]?.id || 1);
                    }}
                    className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                  >
                    {routes.map((r) => (
                      <option key={r.id} value={r.id}>
                        {r.name} (នៅសល់ {r.remainingSeats}/{r.capacity})
                      </option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-gray-700 font-semibold mb-1">ជ្រើសរើសចំណត *</label>
                  <select
                    value={bulkStopId}
                    onChange={(e) => setBulkStopId(parseInt(e.target.value))}
                    className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                  >
                    {bulkRouteStops.map((st) => (
                      <option key={st.id} value={st.id}>
                        {st.sortOrder}. {st.name}
                      </option>
                    ))}
                  </select>
                </div>
              </div>

              {/* Student checkboxes */}
              <div>
                <div className="flex justify-between items-center mb-2">
                  <label className="font-semibold text-gray-800">
                    ជ្រើសរើសសិស្ស ({selectedStudentIds.length}/{classEnrollments.length} នាក់)
                  </label>
                  <button
                    type="button"
                    onClick={handleToggleSelectAllClass}
                    className="text-xs text-indigo-600 hover:text-indigo-800 font-medium"
                  >
                    {selectedStudentIds.length === classEnrollments.length ? 'ដោះចេញទាំងអស់' : 'ជ្រើសរើសទាំងអស់'}
                  </button>
                </div>

                <div className="border border-gray-200 rounded-xl p-3 max-h-48 overflow-y-auto space-y-1.5 bg-gray-50">
                  {classEnrollments.map((enr) => (
                    <label
                      key={enr.studentId}
                      className="flex items-center gap-2.5 p-1.5 hover:bg-white rounded-lg transition cursor-pointer"
                    >
                      <input
                        type="checkbox"
                        checked={selectedStudentIds.includes(enr.studentId)}
                        onChange={() => handleToggleStudent(enr.studentId)}
                        className="rounded text-indigo-600 focus:ring-indigo-500"
                      />
                      <span className="font-mono text-xs text-gray-500">{enr.studentCode}</span>
                      <span className="font-semibold text-gray-800">{enr.studentNameKm}</span>
                    </label>
                  ))}
                </div>
              </div>
            </div>

            <div className="px-6 py-4 bg-gray-50 border-t border-gray-100 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setShowBulkAssignModal(false)}
                className="px-4 py-2 border border-gray-300 text-gray-700 text-xs font-khmer rounded-xl hover:bg-gray-100 transition"
              >
                បោះបង់
              </button>
              <button
                type="button"
                onClick={() =>
                  bulkAssignMutation.mutate({
                    studentIds: selectedStudentIds,
                    routeId: bulkRouteId,
                    stopId: bulkStopId,
                    startDate: bulkStartDate,
                  })
                }
                disabled={bulkAssignMutation.isPending || selectedStudentIds.length === 0}
                className="px-5 py-2 bg-indigo-600 hover:bg-indigo-700 disabled:bg-gray-300 text-white text-xs font-khmer font-semibold rounded-xl transition shadow-sm"
              >
                {bulkAssignMutation.isPending ? 'កំពុងចាត់ចែង...' : `ចាត់ចែង (${selectedStudentIds.length} នាក់)`}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* ==================================================================== */}
      {/* MODAL: ENROLL STUDENT INTO DAY CARE                                  */}
      {/* ==================================================================== */}
      {showDaycareModal && (
        <div className="fixed inset-0 z-50 overflow-y-auto bg-black/60 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl shadow-2xl max-w-md w-full overflow-hidden">
            <div className="flex items-center justify-between px-6 py-4 bg-purple-700 text-white">
              <div className="flex items-center gap-2">
                <Baby className="w-5 h-5 text-purple-200" />
                <h3 className="font-khmer font-bold text-base">ចុះឈ្មោះសិស្សចូល Day Care</h3>
              </div>
              <button onClick={() => setShowDaycareModal(false)} className="text-white/80 hover:text-white transition">
                <X className="w-5 h-5" />
              </button>
            </div>

            <div className="p-6 space-y-4 font-khmer text-xs">
              {daycareError && (
                <div className="p-3 bg-red-50 border border-red-200 rounded-xl text-red-700 flex items-center gap-2">
                  <AlertCircle className="w-4 h-4 flex-shrink-0" />
                  <span>{daycareError}</span>
                </div>
              )}

              <div>
                <label className="block text-gray-700 font-semibold mb-1">ជ្រើសរើសសិស្ស *</label>
                <select
                  value={daycareForm.studentId}
                  onChange={(e) => setDaycareForm({ ...daycareForm, studentId: parseInt(e.target.value) })}
                  className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                >
                  {studentList.map((s) => (
                    <option key={s.id} value={s.id}>
                      {s.code} - {s.nameKm} ({s.currentClassName || 'មិនទាន់មានថ្នាក់'})
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-gray-700 font-semibold mb-1.5">ប្រភេទ Day Care *</label>
                <div className="grid grid-cols-2 gap-3">
                  {[
                    { id: 'DAY', label: 'ពេលថ្ងៃ (Day)', fee: 50.0 },
                    { id: 'OVERNIGHT', label: 'ស្នាក់នៅយប់ (Overnight)', fee: 100.0 },
                  ].map((t) => (
                    <button
                      key={t.id}
                      type="button"
                      onClick={() => handleCareTypeChange(t.id)}
                      className={`p-3 rounded-xl border text-center transition ${
                        daycareForm.careType === t.id
                          ? 'border-purple-600 bg-purple-50 text-purple-800 font-semibold'
                          : 'border-gray-200 bg-white text-gray-600 hover:border-gray-300'
                      }`}
                    >
                      <div>{t.label}</div>
                      <div className="text-xs font-mono font-bold text-purple-700 mt-1">${t.fee}/ខែ</div>
                    </button>
                  ))}
                </div>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-gray-700 font-semibold mb-1">កាលបរិច្ឆេទចាប់ផ្តើម *</label>
                  <input
                    type="date"
                    value={daycareForm.startDate}
                    onChange={(e) => setDaycareForm({ ...daycareForm, startDate: e.target.value })}
                    className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs font-mono"
                  />
                </div>
                <div>
                  <label className="block text-gray-700 font-semibold mb-1">តម្លៃសេវាប្រចាំខែ ($ USD) *</label>
                  <input
                    type="number"
                    step="0.01"
                    value={daycareForm.monthlyFee}
                    onChange={(e) => setDaycareForm({ ...daycareForm, monthlyFee: parseFloat(e.target.value) || 0 })}
                    className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs font-mono font-bold text-purple-700"
                  />
                </div>
              </div>
            </div>

            <div className="px-6 py-4 bg-gray-50 border-t border-gray-100 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setShowDaycareModal(false)}
                className="px-4 py-2 border border-gray-300 text-gray-700 text-xs font-khmer rounded-xl hover:bg-gray-100 transition"
              >
                បោះបង់
              </button>
              <button
                type="button"
                onClick={() => daycareEnrollMutation.mutate(daycareForm)}
                disabled={daycareEnrollMutation.isPending}
                className="px-5 py-2 bg-purple-600 hover:bg-purple-700 text-white text-xs font-khmer font-semibold rounded-xl transition shadow-sm"
              >
                {daycareEnrollMutation.isPending ? 'កំពុងចុះឈ្មោះ...' : 'បញ្ជាក់ការចុះឈ្មោះ'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
