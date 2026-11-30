import { RoleCode } from '../types';

export interface MenuItemConfig {
  id: string;
  labelKh: string;
  labelEn?: string;
  route: string;
  iconName: string;
  allowedRoles: RoleCode[];
  countKey?: string;
  badgeStatus?: 'active' | 'beta' | 'new' | 'soon';
  isImplemented?: boolean;
}

export interface MenuGroupConfig {
  id: string;
  groupNameKh: string;
  groupNameEn?: string;
  iconName: string;
  items: MenuItemConfig[];
}

export const ALL_ROLES: RoleCode[] = [
  'DEVELOPER',
  'SCHOOL_DIRECTOR',
  'ACADEMIC_ADMIN',
  'TEACHER',
  'ACCOUNTANT',
  'CASHIER',
  'HR_OFFICER',
  'LIBRARIAN',
  'STOREKEEPER',
  'IT_LAB_MANAGER',
];

export const MENU_CONFIG: MenuGroupConfig[] = [
  {
    id: 'institution_overview',
    groupNameKh: 'ស្ថាប័ន & ទិដ្ឋភាពទូទៅ',
    groupNameEn: 'Institution & Overview',
    iconName: 'Building2',
    items: [
      {
        id: 'dashboard',
        labelKh: 'ផ្ទាំងគ្រប់គ្រង (Dashboard)',
        route: '/dashboard',
        iconName: 'LayoutDashboard',
        allowedRoles: ALL_ROLES,
        isImplemented: true,
      },
      {
        id: 'school_info',
        labelKh: 'ព័ត៌មានសាលា (School Info)',
        route: '/institution/school-info',
        iconName: 'GraduationCap',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN'],
        isImplemented: true,
      },
      {
        id: 'branches',
        labelKh: 'សាខាសាលា (Branches)',
        route: '/institution/branches',
        iconName: 'Building',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR'],
        countKey: 'branches',
        isImplemented: true,
      },
      {
        id: 'academic_years',
        labelKh: 'ឆ្នាំសិក្សា (Academic Years)',
        route: '/institution/academic-years',
        iconName: 'CalendarDays',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN'],
        countKey: 'academic-years',
        isImplemented: true,
      },
      {
        id: 'education_levels',
        labelKh: 'កម្រិតថ្នាក់ (Education Levels)',
        route: '/institution/levels',
        iconName: 'Layers',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN'],
        countKey: 'levels',
        isImplemented: true,
      },
      {
        id: 'academic_calendar',
        labelKh: 'ផែនការណ៍ & ប្រតិទិន (Academic Calendar)',
        route: '/institution/calendar',
        iconName: 'Calendar',
        allowedRoles: ALL_ROLES,
        countKey: 'events',
        isImplemented: true,
      },
    ],
  },
  {
    id: 'classroom_admin',
    groupNameKh: 'រដ្ឋបាលថ្នាក់រៀន',
    groupNameEn: 'Classroom Administration',
    iconName: 'School',
    items: [
      {
        id: 'subjects',
        labelKh: 'មុខវិជ្ជា (Subjects)',
        route: '/classroom/subjects',
        iconName: 'BookOpen',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER'],
        countKey: 'subjects',
        isImplemented: true,
      },
      {
        id: 'classes_rooms',
        labelKh: 'ថ្នាក់ & បន្ទប់រៀន (Classes & Rooms)',
        route: '/classroom/classes',
        iconName: 'DoorOpen',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN'],
        countKey: 'classes',
        isImplemented: true,
      },
      {
        id: 'timetable',
        labelKh: 'កាលវិភាគបង្រៀន (Timetable)',
        route: '/classroom/timetable',
        iconName: 'Clock',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER'],
        countKey: 'timetable',
        isImplemented: true,
      },
      {
        id: 'attendance',
        labelKh: 'វត្តមានសិស្ស (Attendance)',
        route: '/classroom/attendance',
        iconName: 'CheckSquare',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER'],
        countKey: 'attendance',
        isImplemented: true,
      },
      {
        id: 'scores_ranking',
        labelKh: 'ពិន្ទុ & ចំណាត់ថ្នាក់ (Scores & Ranking)',
        route: '/classroom/scores',
        iconName: 'Award',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER'],
        countKey: 'scores',
        isImplemented: true,
      },
      {
        id: 'study_records',
        labelKh: 'សៀវភៅតាមដាន & សិក្ខាគារិក (Tracking & Record Book)',
        route: '/classroom/tracking',
        iconName: 'BookMarked',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER'],
        countKey: 'tracking',
        isImplemented: true,
      },
      {
        id: 'certificates',
        labelKh: 'រៀបចំប័ណ្ណសរសើរ (Certificates)',
        route: '/classroom/certificates',
        iconName: 'Medal',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER'],
        countKey: 'certificates',
        isImplemented: true,
      },
      {
        id: 'promotion_wizard',
        labelKh: 'ការឡើងថ្នាក់សិស្ស (Promotion Wizard)',
        route: '/classroom/promotions',
        iconName: 'GraduationCap',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN'],
        countKey: 'promotions',
        isImplemented: true,
      },
    ],
  },
  {
    id: 'accounting_finance',
    groupNameKh: 'គណនេយ្យ & ហិរញ្ញវត្ថុ',
    groupNameEn: 'Accounting & Finance',
    iconName: 'DollarSign',
    items: [
      {
        id: 'fees_structure',
        labelKh: 'កំណត់តម្លៃសិក្សា (Fees Setup)',
        route: '/finance/fees',
        iconName: 'FileText',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'ACCOUNTANT'],
        countKey: 'fees',
        isImplemented: true,
      },
      {
        id: 'payments_cashier',
        labelKh: 'ទូទាត់ប្រាក់ & ចេញវិក្កយបត្រ (POS / Cashier)',
        route: '/finance/payments',
        iconName: 'Receipt',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'ACCOUNTANT', 'CASHIER'],
        countKey: 'payments',
        isImplemented: true,
      },
      {
        id: 'income_expense_reports',
        labelKh: 'របាយការណ៍ចំណូល-ចំណាយ (Financial Reports)',
        route: '/finance/reports',
        iconName: 'TrendingUp',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT'],
        countKey: 'reports',
        isImplemented: true,
      },
    ],
  },
  {
    id: 'admin_hr',
    groupNameKh: 'រដ្ឋបាល & ធនធានមនុស្ស',
    groupNameEn: 'Administration & HR',
    iconName: 'Users2',
    items: [
      {
        id: 'staff_management',
        labelKh: 'បុគ្គលិក & គ្រូបង្រៀន (Staff & Teachers)',
        route: '/hr/staff',
        iconName: 'UserCheck',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER', 'ACADEMIC_ADMIN'],
        countKey: 'staff',
        isImplemented: true,
      },
      {
        id: 'staff_attendance',
        labelKh: 'វត្តមានបុគ្គលិក (Staff Attendance)',
        route: '/hr/attendance',
        iconName: 'CalendarCheck',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER', 'ACADEMIC_ADMIN'],
        countKey: 'staff_attendance',
        isImplemented: true,
      },
    ],
  },
  {
    id: 'school_admin_tasks',
    groupNameKh: 'ការងាររដ្ឋបាលសាលា',
    groupNameEn: 'School Administration Tasks',
    iconName: 'Briefcase',
    items: [
      {
        id: 'students_enrollment',
        labelKh: 'សិស្ស & ការចុះឈ្មោះ (Students & Enrollment)',
        route: '/school-admin/students',
        iconName: 'UserPlus',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER'],
        countKey: 'students',
        isImplemented: true,
      },
      {
        id: 'admin_letters',
        labelKh: 'ចេញលិខិតរដ្ឋបាលផ្សេងៗ (Letters)',
        route: '/school-admin/letters',
        iconName: 'FileText',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'HR_OFFICER'],
        countKey: 'letters',
        isImplemented: true,
      },
      {
        id: 'library_books',
        labelKh: 'បណ្ណាល័យ & សៀវភៅ (Library)',
        route: '/school-admin/library',
        iconName: 'Library',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'LIBRARIAN', 'TEACHER'],
        countKey: 'books',
        isImplemented: true,
      },
      {
        id: 'computer_lab',
        labelKh: 'បន្ទប់កុំព្យូទ័រ (Computer Lab)',
        route: '/school-admin/lab',
        iconName: 'Monitor',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER', 'IT_LAB_MANAGER'],
        countKey: 'computers',
        isImplemented: true,
      },
      {
        id: 'inventory_pos',
        labelKh: 'ឃ្លាំង & សម្ភារៈសាលា (Inventory & POS)',
        route: '/school-admin/inventory',
        iconName: 'Package',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR', 'STOREKEEPER', 'CASHIER', 'ACCOUNTANT'],
        countKey: 'inventory',
        isImplemented: true,
      },
      {
        id: 'bus_daycare',
        labelKh: 'រថយន្តសាលា & ថែទាំកុមារ (Bus & Day Care)',
        route: '/school-admin/services',
        iconName: 'Bus',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN'],
        countKey: 'bus',
        isImplemented: true,
      },
    ],
  },
  {
    id: 'account_system',
    groupNameKh: 'គណនី & ប្រព័ន្ធ',
    groupNameEn: 'Account & System',
    iconName: 'ShieldAlert',
    items: [
      {
        id: 'user_management',
        labelKh: 'គ្រប់គ្រងអ្នកប្រើប្រាស់ (User Management)',
        route: '/system/users',
        iconName: 'UserCog',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN'],
        countKey: 'users',
        isImplemented: true, // Step 1 is implemented!
      },
      {
        id: 'audit_logs',
        labelKh: 'កំណត់ត្រាសវនកម្ម (Audit Logs)',
        route: '/system/audit-logs',
        iconName: 'ScrollText',
        allowedRoles: ['DEVELOPER', 'SCHOOL_DIRECTOR'],
        countKey: 'audit_logs',
        isImplemented: true,
      },
      {
        id: 'developer_panel',
        labelKh: 'ផ្ទាំងអ្នកអភិវឌ្ឍន៍ (Developer Panel)',
        route: '/system/developer',
        iconName: 'Terminal',
        allowedRoles: ['DEVELOPER'],
        isImplemented: true,
      },
    ],
  },
];
