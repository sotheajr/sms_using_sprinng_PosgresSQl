export type RoleCode =
  | 'DEVELOPER'
  | 'SCHOOL_DIRECTOR'
  | 'ACADEMIC_ADMIN'
  | 'TEACHER'
  | 'ACCOUNTANT'
  | 'CASHIER'
  | 'HR_OFFICER'
  | 'LIBRARIAN'
  | 'STOREKEEPER'
  | 'IT_LAB_MANAGER';

export interface ApiResponse<T> {
  success: boolean;
  messageKh: string;
  data: T;
  timestamp: string;
}

export interface PageResponse<T> {
  content: T[];
  pageNumber: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
  first: boolean;
}

export interface RoleDto {
  id: number;
  code: RoleCode;
  nameKh: string;
  nameEn: string;
  description?: string;
}

export interface UserDto {
  id: number;
  username: string;
  fullNameKh: string;
  fullNameEn?: string;
  email?: string;
  phoneNumber?: string;
  avatarUrl?: string;
  branchId?: number;
  isActive: number;
  isLocked: number;
  failedLoginAttempts: number;
  lockedAt?: string;
  lastLoginAt?: string;
  createdAt: string;
  roles: RoleDto[];
}

export interface UserProfile {
  id: number;
  username: string;
  fullNameKh: string;
  fullNameEn?: string;
  email?: string;
  phoneNumber?: string;
  avatarUrl?: string;
  branchId: number;
  roles: RoleCode[];
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  user: UserProfile;
}

export interface UserLoginHistoryDto {
  id: number;
  userId?: number;
  username: string;
  loginStatus: 'SUCCESS' | 'FAILED' | 'LOCKED';
  ipAddress?: string;
  userAgent?: string;
  failureReason?: string;
  loginTime: string;
}

export type MenuCounts = Record<string, number>;

// ============================================================================
// STEP 2 TYPES: INSTITUTION & STRUCTURE
// ============================================================================

export interface SchoolInfoDto {
  id: number;
  nameKm: string;
  nameEn?: string;
  logo?: string;
  address?: string;
  phone?: string;
  email?: string;
  directorName?: string;
  stampImage?: string;
  signatureImage?: string;
  updatedAt: string;
  updatedBy: string;
}

export interface UpdateSchoolInfoRequest {
  nameKm: string;
  nameEn?: string;
  address?: string;
  phone?: string;
  email?: string;
  directorName?: string;
}

export interface BranchDto {
  id: number;
  nameKm: string;
  nameEn?: string;
  code: string;
  address?: string;
  phone?: string;
  email?: string;
  isActive: number;
  isMain: number;
  createdAt: string;
  createdBy: string;
  updatedAt: string;
  updatedBy: string;
}

export interface CreateBranchRequest {
  nameKm: string;
  nameEn?: string;
  code: string;
  address?: string;
  phone?: string;
  email?: string;
  isActive?: number;
  isMain?: number;
}

export interface UpdateBranchRequest {
  nameKm: string;
  nameEn?: string;
  code: string;
  address?: string;
  phone?: string;
  email?: string;
  isActive?: number;
  isMain?: number;
}

export interface TermDto {
  id: number;
  academicYearId: number;
  name: string;
  startDate: string;
  endDate: string;
  termOrder: number;
  createdAt: string;
  createdBy: string;
  updatedAt: string;
  updatedBy: string;
}

export interface CreateTermRequest {
  name: string;
  startDate: string;
  endDate: string;
  termOrder: number;
}

export interface UpdateTermRequest {
  name: string;
  startDate: string;
  endDate: string;
  termOrder: number;
}

export interface AcademicYearDto {
  id: number;
  name: string;
  startDate: string;
  endDate: string;
  isCurrent: number;
  terms: TermDto[];
  createdAt: string;
  createdBy: string;
  updatedAt: string;
  updatedBy: string;
}

export interface CreateAcademicYearRequest {
  name: string;
  startDate: string;
  endDate: string;
  isCurrent?: number;
}

export interface UpdateAcademicYearRequest {
  name: string;
  startDate: string;
  endDate: string;
  isCurrent?: number;
}

export interface GradeDto {
  id: number;
  eduLevelId: number;
  eduLevelNameKm?: string;
  nameKm: string;
  sortOrder: number;
  nextGradeId?: number;
  nextGradeNameKm?: string;
  createdAt: string;
  createdBy: string;
  updatedAt: string;
  updatedBy: string;
}

export interface CreateGradeRequest {
  nameKm: string;
  sortOrder: number;
  nextGradeId?: number | null;
}

export interface UpdateGradeRequest {
  nameKm: string;
  sortOrder: number;
  nextGradeId?: number | null;
}

export interface EduLevelDto {
  id: number;
  nameKm: string;
  nameEn?: string;
  sortOrder: number;
  gradeCount: number;
  grades: GradeDto[];
  createdAt: string;
  createdBy: string;
  updatedAt: string;
  updatedBy: string;
}

export interface CreateEduLevelRequest {
  nameKm: string;
  nameEn?: string;
  sortOrder: number;
}

export interface UpdateEduLevelRequest {
  nameKm: string;
  nameEn?: string;
  sortOrder: number;
}

// ============================================================================
// STEP 3 TYPES: STAFF & TEACHER MANAGEMENT
// ============================================================================

export interface StaffDto {
  id: number;
  code: string;
  nameKm: string;
  nameEn?: string;
  gender: string;
  dob?: string;
  phone: string;
  email?: string;
  position: string;
  department?: string;
  hireDate: string;
  status: string;
  photo?: string;
  branchId: number;
  branchNameKm?: string;
  sysUserId?: number;
  sysUsername?: string;
  createdAt: string;
  createdBy: string;
  updatedAt: string;
  updatedBy: string;
}

export interface StaffContractDto {
  id: number;
  staffId: number;
  contractType: string;
  startDate: string;
  endDate?: string;
  salary: number;
  currency: string;
  status: string;
  createdAt: string;
  createdBy: string;
  updatedAt: string;
  updatedBy: string;
}

export interface StaffEducationDto {
  id: number;
  staffId: number;
  degree: string;
  institution: string;
  major?: string;
  graduatedYear?: number;
  createdAt: string;
  createdBy: string;
  updatedAt: string;
  updatedBy: string;
}

export interface StaffExperienceDto {
  id: number;
  staffId: number;
  institutionName: string;
  position: string;
  startDate?: string;
  endDate?: string;
  description?: string;
  createdAt: string;
  createdBy: string;
  updatedAt: string;
  updatedBy: string;
}

export interface StaffDocumentDto {
  id: number;
  staffId: number;
  documentName: string;
  fileUrl: string;
  fileType?: string;
  fileSize?: number;
  createdAt: string;
  createdBy: string;
  updatedAt: string;
  updatedBy: string;
}

export interface StaffDetailDto {
  id: number;
  code: string;
  nameKm: string;
  nameEn?: string;
  gender: string;
  dob?: string;
  phone: string;
  email?: string;
  position: string;
  department?: string;
  hireDate: string;
  status: string;
  photo?: string;
  branchId: number;
  branchNameKm?: string;
  sysUserId?: number;
  sysUsername?: string;
  sysUserRole?: string;
  contracts: StaffContractDto[];
  educations: StaffEducationDto[];
  experiences: StaffExperienceDto[];
  documents: StaffDocumentDto[];
  createdAt: string;
  createdBy: string;
  updatedAt: string;
  updatedBy: string;
}

export interface CreateStaffRequest {
  code?: string;
  nameKm: string;
  nameEn?: string;
  gender: string;
  dob?: string;
  phone: string;
  email?: string;
  position: string;
  department?: string;
  hireDate: string;
  branchId?: number;
}

export interface UpdateStaffRequest {
  nameKm: string;
  nameEn?: string;
  gender: string;
  dob?: string;
  phone: string;
  email?: string;
  position: string;
  department?: string;
  hireDate: string;
  status: string;
  branchId?: number;
}

export interface CreateStaffContractRequest {
  contractType: string;
  startDate: string;
  endDate?: string;
  salary: number;
  currency: string;
  status?: string;
}

export interface CreateStaffEducationRequest {
  degree: string;
  institution: string;
  major?: string;
  graduatedYear?: number;
}

export interface CreateStaffExperienceRequest {
  institutionName: string;
  position: string;
  startDate?: string;
  endDate?: string;
  description?: string;
}

export interface CreateStaffAccountRequest {
  username: string;
  password: string;
  roleCode: string;
}

export interface ImportStaffResult {
  importedCount: number;
  skippedCount: number;
  errors: string[];
}

// ==========================================
// ជំហានទី ៤ (Step 4): មុខវិជ្ជា, ថ្នាក់រៀន & បន្ទប់ (Subjects, Classes, Rooms)
// ==========================================

export interface SubjectDto {
  id: number;
  code: string;
  nameKm: string;
  nameEn?: string;
  coefficient: number;
  maxScore: number;
  branchId: number;
  gradeIds?: number[];
  gradeNames?: string[];
  createdAt: string;
  updatedAt: string;
}

export interface CreateSubjectRequest {
  code: string;
  nameKm: string;
  nameEn?: string;
  coefficient: number;
  maxScore: number;
  gradeIds?: number[];
  branchId?: number;
}

export interface UpdateSubjectRequest {
  code: string;
  nameKm: string;
  nameEn?: string;
  coefficient: number;
  maxScore: number;
  gradeIds?: number[];
  branchId?: number;
}

export interface RoomDto {
  id: number;
  name: string;
  capacity: number;
  type: 'CLASSROOM' | 'LAB' | 'LIBRARY' | 'OTHER';
  branchId: number;
  isActive: number;
  createdAt: string;
  updatedAt: string;
}

export interface CreateRoomRequest {
  name: string;
  capacity: number;
  type: string;
  branchId?: number;
  isActive?: number;
}

export interface UpdateRoomRequest {
  name: string;
  capacity: number;
  type: string;
  branchId?: number;
  isActive?: number;
}

export interface SchoolClassDto {
  id: number;
  name: string;
  gradeId: number;
  gradeName?: string;
  academicYearId: number;
  academicYearName?: string;
  branchId: number;
  branchName?: string;
  roomId?: number;
  roomName?: string;
  homeroomTeacherId?: number;
  homeroomTeacherName?: string;
  capacity: number;
  shift: 'MORNING' | 'AFTERNOON' | 'EVENING';
  subjectCount?: number;
  createdAt: string;
  updatedAt: string;
}

export interface ClassSubjectTeacherDto {
  id: number;
  classId: number;
  subjectId: number;
  subjectCode: string;
  subjectNameKm: string;
  subjectNameEn?: string;
  coefficient: number;
  maxScore: number;
  teacherId?: number;
  teacherCode?: string;
  teacherNameKm?: string;
  hoursPerWeek: number;
  createdAt?: string;
}

export interface ClassDetailDto {
  schoolClass: SchoolClassDto;
  subjects: ClassSubjectTeacherDto[];
}

export interface CreateClassRequest {
  name: string;
  gradeId: number;
  academicYearId: number;
  branchId?: number;
  roomId?: number;
  homeroomTeacherId?: number;
  capacity: number;
  shift: string;
}

export interface UpdateClassRequest {
  name: string;
  gradeId: number;
  academicYearId: number;
  branchId?: number;
  roomId?: number;
  homeroomTeacherId?: number;
  capacity: number;
  shift: string;
}

export interface AssignSubjectTeacherItem {
  subjectId: number;
  teacherId?: number;
  hoursPerWeek: number;
}

export interface AssignSubjectTeacherRequest {
  assignments: AssignSubjectTeacherItem[];
}

export interface CopyClassesRequest {
  sourceAcademicYearId: number;
  targetAcademicYearId: number;
  copyRooms: boolean;
  copyTeachers: boolean;
}

export interface CopyClassesResultDto {
  copiedClassesCount: number;
  skippedClassesCount: number;
  copiedSubjectAssignmentsCount: number;
  details: string[];
}

// ==========================================
// ជំហានទី ៥ (Step 5): កាលវិភាគបង្រៀន & រៀន (Timetable)
// ==========================================

export interface TimeSlotDto {
  id: number;
  name: string;
  startTime: string;
  endTime: string;
  shift: 'MORNING' | 'AFTERNOON' | 'EVENING' | string;
  isBreak: number;
  sortOrder: number;
  branchId: number;
  createdAt?: string;
  updatedAt?: string;
}

export interface CreateTimeSlotRequest {
  name: string;
  startTime: string;
  endTime: string;
  shift: string;
  isBreak: number;
  sortOrder: number;
  branchId?: number;
}

export interface UpdateTimeSlotRequest {
  name: string;
  startTime: string;
  endTime: string;
  shift: string;
  isBreak: number;
  sortOrder: number;
  branchId?: number;
}

export interface TimetableEntryDto {
  id: number;
  classId: number;
  className: string;
  dayOfWeek: string;
  dayOfWeekKm: string;
  timeSlotId: number;
  timeSlotName: string;
  startTime: string;
  endTime: string;
  shift: string;
  isBreak: number;
  subjectId: number;
  subjectCode: string;
  subjectNameKm: string;
  teacherId: number;
  teacherCode: string;
  teacherNameKm: string;
  roomId?: number;
  roomName?: string;
  warning?: string;
  branchId?: number;
  createdAt?: string;
  updatedAt?: string;
}

export interface CreateTimetableEntryRequest {
  classId: number;
  dayOfWeek: string;
  timeSlotId: number;
  subjectId: number;
  teacherId: number;
  roomId?: number | null;
  branchId?: number;
}

export interface UpdateTimetableEntryRequest {
  dayOfWeek?: string;
  timeSlotId?: number;
  subjectId: number;
  teacherId: number;
  roomId?: number | null;
}

export interface TimetableGridDto {
  title: string;
  targetType: 'CLASS' | 'TEACHER' | 'ROOM' | string;
  targetId: number;
  targetName: string;
  academicYearId?: number;
  academicYearName?: string;
  shift?: string;
  days: string[];
  timeSlots: TimeSlotDto[];
  entries: TimetableEntryDto[];
  warnings: string[];
  holidayInfo: Record<string, string>;
}

// ============================================================================
// STEP 6 TYPES: STUDENTS, GUARDIANS, ENROLLMENT & ID CARDS
// ============================================================================

export type StudentStatus = 'ACTIVE' | 'TRANSFERRED' | 'GRADUATED' | 'DROPPED';

export interface StudentDto {
  id: number;
  code: string;
  nameKm: string;
  nameEn?: string;
  gender: 'MALE' | 'FEMALE';
  dob: string;
  pob?: string;
  nationality?: string;
  address?: string;
  photo?: string;
  status: StudentStatus;
  branchId?: number;
  branchName?: string;
  currentClassName?: string;
  currentClassId?: number;
  primaryGuardianName?: string;
  primaryGuardianPhone?: string;
  createdAt: string;
  updatedAt: string;
}

export interface GuardianDto {
  id: number;
  studentId: number;
  name: string;
  relation: string;
  phone?: string;
  occupation?: string;
  isPrimary: number;
}

export interface CreateGuardianRequest {
  name: string;
  relation: string;
  phone?: string;
  occupation?: string;
  isPrimary: number;
}

export interface CreateStudentRequest {
  code?: string;
  nameKm: string;
  nameEn?: string;
  gender: 'MALE' | 'FEMALE';
  dob: string;
  pob?: string;
  nationality?: string;
  address?: string;
  photo?: string;
  status?: StudentStatus;
  branchId?: number;
  guardians?: CreateGuardianRequest[];
  enrollmentClassId?: number;
  academicYearId?: number;
}

export interface UpdateStudentRequest {
  nameKm: string;
  nameEn?: string;
  gender: 'MALE' | 'FEMALE';
  dob: string;
  pob?: string;
  nationality?: string;
  address?: string;
  photo?: string;
  status?: StudentStatus;
  branchId?: number;
  guardians?: CreateGuardianRequest[];
}

export interface EnrollmentDto {
  id: number;
  studentId: number;
  studentCode: string;
  studentNameKm: string;
  studentNameEn?: string;
  classId: number;
  className: string;
  academicYearId: number;
  academicYearName: string;
  enrolledDate: string;
  status: 'ACTIVE' | 'TRANSFERRED' | 'COMPLETED' | 'DROPPED';
  notes?: string;
}

export interface CreateEnrollmentRequest {
  studentId: number;
  classId: number;
  academicYearId: number;
  enrolledDate?: string;
  notes?: string;
}

export interface TransferStudentRequest {
  studentId: number;
  targetClassId: number;
  reason?: string;
}

export interface IdCardTemplateDto {
  id: number;
  name: string;
  schoolNameKm: string;
  schoolNameEn?: string;
  logoUrl?: string;
  backgroundColor?: string;
  headerColor?: string;
  footerText?: string;
  isDefault: number;
}

export interface IdCardIssueDto {
  id: number;
  studentId: number;
  studentCode: string;
  studentNameKm: string;
  cardNo: string;
  issuedDate: string;
  expiryDate?: string;
  templateId?: number;
}

export interface StudentCardItem {
  studentId: number;
  studentCode: string;
  nameKm: string;
  nameEn?: string;
  gender: 'MALE' | 'FEMALE';
  dob: string;
  photo?: string;
  cardNo: string;
  issuedDate: string;
  expiryDate?: string;
}

export interface StudentCardBatchDto {
  classId: number;
  className: string;
  academicYearName: string;
  template: IdCardTemplateDto;
  cards: StudentCardItem[];
}

export interface StudentDetailDto {
  student: StudentDto;
  guardians: GuardianDto[];
  enrollmentHistory: EnrollmentDto[];
  activeIdCard?: IdCardIssueDto;
}

export interface ExcelImportResultDto {
  totalRows: number;
  importedCount: number;
  skippedCount: number;
  errors: string[];
}

// ============================================================================
// STEP 7 TYPES: ATTENDANCE MANAGEMENT
// ============================================================================

export type AttendanceStatus = 'PRESENT' | 'ABSENT' | 'PERMISSION' | 'LATE';

export interface AttendanceItemDto {
  enrollmentId: number;
  studentId: number;
  studentCode: string;
  studentNameKm: string;
  studentNameEn?: string;
  gender: 'MALE' | 'FEMALE';
  photo?: string;
  status: AttendanceStatus;
  note?: string;
  attendanceId?: number;
  recordedBy?: string;
}

export interface AttendanceSummary {
  totalStudents: number;
  presentCount: number;
  absentCount: number;
  permissionCount: number;
  lateCount: number;
  attendancePercentage: number;
}

export interface DailyAttendanceDto {
  classId: number;
  className: string;
  attendanceDate: string;
  locked: boolean;
  holidayWarning?: string;
  items: AttendanceItemDto[];
  summary: AttendanceSummary;
}

export interface SaveAttendanceItem {
  enrollmentId: number;
  status: AttendanceStatus;
  note?: string;
}

export interface SaveAttendanceRequest {
  classId: number;
  attendanceDate: string;
  items: SaveAttendanceItem[];
}

export interface StudentMonthlySummaryDto {
  enrollmentId: number;
  studentId: number;
  studentCode: string;
  studentNameKm: string;
  studentNameEn?: string;
  gender: 'MALE' | 'FEMALE';
  presentCount: number;
  absentCount: number;
  permissionCount: number;
  lateCount: number;
  totalDays: number;
  attendancePercentage: number;
  dailyStatusMap: Record<number, AttendanceStatus | string>;
}

export interface MonthlySummaryDto {
  classId: number;
  className: string;
  academicYearName?: string;
  year: number;
  month: number;
  totalDaysInMonth: number;
  recordedSchoolDays: number;
  students: StudentMonthlySummaryDto[];
}

export interface AbsentStudentDto {
  attendanceId: number;
  enrollmentId: number;
  studentId: number;
  studentCode: string;
  studentNameKm: string;
  studentNameEn?: string;
  gender: 'MALE' | 'FEMALE';
  classId: number;
  className: string;
  attendanceDate: string;
  status: AttendanceStatus;
  note?: string;
  guardianName?: string;
  guardianPhone?: string;
}

// =============================================================================
// STEP 8: Scores & Ranking Management (ពិន្ទុ & ចំណាត់ថ្នាក់)
// =============================================================================

export type ExamType = 'MONTHLY' | 'TERM' | 'FINAL';

export interface ExamDto {
  id: number;
  name: string;
  examType: ExamType;
  academicYearId: number;
  academicYearName?: string;
  termId?: number;
  termName?: string;
  examMonth?: number;
  startDate?: string;
  endDate?: string;
  description?: string;
  isActive: number;
}

export interface CreateExamRequest {
  name: string;
  examType: ExamType;
  academicYearId: number;
  termId?: number;
  examMonth?: number;
  startDate?: string;
  endDate?: string;
  description?: string;
}

export interface GradingScaleDto {
  id: number;
  minScore: number;
  maxScore: number;
  gradeLetter: string;
  descriptionKm: string;
  gpaValue: number;
  sortOrder: number;
}

export interface ScoreEntryItemDto {
  enrollmentId: number;
  studentId: number;
  studentCode: string;
  studentNameKm: string;
  studentNameEn?: string;
  gender: 'MALE' | 'FEMALE';
  photoUrl?: string;
  scoreValue?: number | null;
  notes?: string;
}

export interface ScoreGridDto {
  examId: number;
  examName: string;
  classId: number;
  className: string;
  subjectId: number;
  subjectNameKm: string;
  subjectCode: string;
  maxScore: number;
  coefficient: number;
  isLocked: boolean;
  locked?: boolean;
  lockedBy?: string;
  lockedAt?: string;
  students: ScoreEntryItemDto[];
}

export interface ScoreInputItem {
  enrollmentId: number;
  scoreValue?: number | null;
  notes?: string;
}

export interface SaveScoresRequest {
  examId: number;
  classId: number;
  subjectId: number;
  items: ScoreInputItem[];
}

export interface LockStatusDto {
  isLocked: boolean;
  lockedBy?: string;
  lockedAt?: string;
  unlockedBy?: string;
  unlockedAt?: string;
  unlockReason?: string;
}

export interface LockScoreRequest {
  examId: number;
  classId: number;
}

export interface UnlockScoreRequest {
  examId: number;
  classId: number;
  reason: string;
}

export interface SubjectHeaderDto {
  subjectId: number;
  code: string;
  nameKm: string;
  coefficient: number;
  maxScore: number;
}

export interface StudentResultRowDto {
  enrollmentId: number;
  studentId: number;
  studentCode: string;
  studentNameKm: string;
  studentNameEn?: string;
  gender: 'MALE' | 'FEMALE';
  photoUrl?: string;
  subjectScores: Record<number, number>;
  totalScore?: number;
  totalCoefficient?: number;
  averageScore?: number;
  rankPosition?: number;
  gradeLetter?: string;
  passed: boolean;
}

export interface ClassResultSheetDto {
  examId: number;
  examName: string;
  examType: string;
  classId: number;
  className: string;
  academicYearName?: string;
  termName?: string;
  isLocked: boolean;
  subjects: SubjectHeaderDto[];
  rows: StudentResultRowDto[];
}

export interface HonorRollItemDto {
  id: number;
  examId: number;
  examName: string;
  classId: number;
  className: string;
  enrollmentId: number;
  studentId: number;
  studentCode: string;
  studentNameKm: string;
  studentNameEn?: string;
  gender: 'MALE' | 'FEMALE';
  photoUrl?: string;
  rankPosition: number;
  totalScore: number;
  averageScore: number;
  gradeLetter: string;
  honorTitleKm: string;
  honorType: string;
}

export interface ReportCardSubjectDto {
  subjectId: number;
  subjectNameKm: string;
  coefficient: number;
  maxScore: number;
  scoreValue?: number;
  weightedScore?: number;
  gradeLetter?: string;
  teacherName?: string;
}

export interface ReportCardDto {
  schoolNameKm?: string;
  schoolNameEn?: string;
  address?: string;
  phone?: string;
  directorName?: string;
  logoUrl?: string;
  stampUrl?: string;
  signatureUrl?: string;

  studentId: number;
  enrollmentId: number;
  studentCode: string;
  studentNameKm: string;
  studentNameEn?: string;
  gender: 'MALE' | 'FEMALE';
  dob?: string;
  className: string;
  gradeNameKm?: string;
  academicYearName?: string;
  termName?: string;
  examName: string;
  homeroomTeacherName?: string;

  subjects: ReportCardSubjectDto[];

  totalScore?: number;
  totalCoefficient?: number;
  averageScore?: number;
  rankPosition?: number;
  totalStudentsInClass?: number;
  gradeLetter?: string;
  descriptionKm?: string;
  passed: boolean;

  attendancePresentCount: number;
  attendanceAbsentCount: number;
  attendancePermissionCount: number;
  attendanceLateCount: number;
}

// ==========================================
// ជំហានទី ៩ (Step 9): សៀវភៅតាមដាន, សៀវភៅសិក្ខាគារិក & ប័ណ្ណសរសើរ
// ==========================================

export interface SubjectScoreItemDto {
  subjectId: number;
  subjectCode: string;
  subjectNameKm: string;
  coefficient: number;
  maxScore: number;
  score?: number;
  weightedScore?: number;
}

export interface StudyTrackingDto {
  id?: number;
  enrollmentId: number;
  studentId: number;
  studentCode: string;
  studentNameKm: string;
  studentNameEn?: string;
  gender: string;
  photo?: string;
  classId: number;
  className: string;
  academicYearName: string;
  trackingMonth: string; // e.g. "2026-11"
  teacherRemark?: string;
  guardianSigned?: number;
  signedDate?: string;

  // Auto-pulled attendance stats
  daysPresent: number;
  daysAbsent: number;
  daysPermission: number;
  daysLate: number;
  totalSchoolDays: number;
  attendancePercentage: number;

  // Auto-pulled scores & ranking
  examId?: number;
  examName?: string;
  totalScore?: number;
  averageScore?: number;
  rankPosition?: number;
  gradeLetter?: string;
  passed?: boolean;
  subjectScores?: SubjectScoreItemDto[];

  // School metadata
  schoolNameKm?: string;
  schoolNameEn?: string;
  schoolLogo?: string;
  directorName?: string;
}

export interface SaveStudyTrackingRequest {
  enrollmentId: number;
  trackingMonth: string;
  teacherRemark?: string;
  guardianSigned?: number;
  signedDate?: string;
}

export interface ClassTrackingListDto {
  classId: number;
  className: string;
  trackingMonth: string;
  totalStudents: number;
  signedCount: number;
  students: StudyTrackingDto[];
}

export interface StudentRecordEntryDto {
  id: number;
  studentId: number;
  entryType: 'CONDUCT' | 'ACADEMIC' | 'TRANSFER' | 'AWARD' | 'DISCIPLINE' | 'HEALTH' | string;
  entryTypeLabel: string;
  entryDate: string;
  description: string;
  recordedByName?: string;
  createdAt?: string;
}

export interface CreateRecordEntryRequest {
  studentId: number;
  entryType: string;
  entryDate: string;
  description: string;
}

export interface EnrollmentHistoryItemDto {
  enrollmentId: number;
  academicYearId?: number;
  academicYearName: string;
  gradeId?: number;
  gradeName: string;
  classId?: number;
  className: string;
  status: string;
  enrolledDate: string;
  homeroomTeacherName?: string;

  yearlyTotal?: number;
  yearlyAverage?: number;
  yearlyRank?: number;
  yearlyGradeLetter?: string;
  passed?: boolean;
}

export interface CumulativeRecordBookDto {
  schoolNameKm?: string;
  schoolNameEn?: string;
  schoolLogo?: string;
  schoolAddress?: string;
  schoolPhone?: string;
  directorName?: string;
  stampImage?: string;
  signatureImage?: string;

  studentId: number;
  studentCode: string;
  nameKm: string;
  nameEn?: string;
  gender: string;
  dob?: string;
  pob?: string;
  nationality?: string;
  address?: string;
  photo?: string;
  status: string;
  guardians: GuardianDto[];

  enrollmentHistory: EnrollmentHistoryItemDto[];
  recordEntries: StudentRecordEntryDto[];
  certificates: CertificateIssueDto[];
}

export interface CertificateTemplateDto {
  id: number;
  name: string;
  titleKm: string;
  backgroundImage?: string;
  layoutJson?: string;
  textKm: string;
  includeStamp: number;
  includeSignature: number;
  isActive: number;
}

export interface CreateCertificateTemplateRequest {
  name: string;
  titleKm: string;
  backgroundImage?: string;
  layoutJson?: string;
  textKm: string;
  includeStamp?: number;
  includeSignature?: number;
  isActive?: number;
}

export interface CertificateIssueDto {
  id?: number;
  templateId?: number;
  templateName?: string;
  studentId: number;
  studentCode: string;
  studentNameKm: string;
  studentNameEn?: string;
  gender?: string;
  className?: string;
  academicYearName?: string;
  examId?: number;
  examName?: string;
  reason: string;
  issuedDate: string;
  serialNo: string;
  status?: string;

  titleKm?: string;
  textResolved?: string;
  schoolNameKm?: string;
  directorName?: string;
  stampImage?: string;
  signatureImage?: string;
  includeStamp?: number;
  includeSignature?: number;
  layoutJson?: string;
}

export interface BatchIssueCertificateRequest {
  templateId: number;
  examId?: number;
  academicYearId?: number;
  reason: string;
  issuedDate?: string;
  studentIds: number[];
}

export interface CertificatePreviewRequest {
  templateId?: number;
  studentId?: number;
  examId?: number;
  customTitle?: string;
  customText?: string;
  reason?: string;
  includeStamp?: number;
  includeSignature?: number;
}







// ==========================================
// ជំហានទី ១០ (Step 10): បង់ថ្លៃសិក្សា & សេវាកម្ម (Tuition Fees & Payments)
// ==========================================

export interface ExchangeRateDto {
  id: number;
  rateDate: string;
  usdToKhr: number;
}

export interface FeeItemDto {
  id: number;
  code: string;
  nameKm: string;
  nameEn?: string;
  feeType: 'TUITION' | 'SERVICE' | 'UNIFORM' | 'BOOK' | 'OTHER';
  amount: number;
  currency: string;
  gradeId?: number;
  gradeName?: string;
  frequency: 'MONTHLY' | 'TERM' | 'YEARLY' | 'ONE_TIME';
  isActive: number;
}

export interface CreateFeeItemRequest {
  code: string;
  nameKm: string;
  nameEn?: string;
  feeType: string;
  amount: number;
  currency?: string;
  gradeId?: number;
  frequency?: string;
  isActive?: number;
}

export interface DiscountRuleDto {
  id: number;
  code: string;
  name: string;
  discountType: 'PERCENT' | 'FIXED';
  discountValue: number;
  currency: string;
  description?: string;
  isActive: number;
}

export interface CreateDiscountRuleRequest {
  code: string;
  name: string;
  discountType: string;
  discountValue: number;
  currency?: string;
  description?: string;
  isActive?: number;
}

export interface InvoiceLineDto {
  id: number;
  feeItemId?: number;
  feeItemCode?: string;
  serviceType: string;
  referenceId?: number;
  description: string;
  quantity: number;
  unitPrice: number;
  amount: number;
  currency: string;
}

export interface InvoiceDto {
  id: number;
  invoiceNo: string;
  enrollmentId: number;
  studentId: number;
  studentCode: string;
  studentNameKm: string;
  studentNameEn?: string;
  studentGender?: string;
  classId?: number;
  className?: string;
  academicYearId: number;
  academicYearName?: string;
  billingMonth: string;
  issueDate: string;
  dueDate: string;
  subtotal: number;
  discountId?: number;
  discountName?: string;
  discountAmount: number;
  totalAmount: number;
  paidAmount: number;
  balanceAmount: number;
  currency: string;
  status: 'UNPAID' | 'PARTIAL' | 'PAID' | 'CANCELLED';
  cancellationReason?: string;
  cancelledByName?: string;
  cancelledAt?: string;
  lines: InvoiceLineDto[];
  payments: PaymentDto[];
  overdue: boolean;
}

export interface CreateInvoiceRequest {
  enrollmentId: number;
  academicYearId: number;
  billingMonth: string;
  issueDate?: string;
  dueDate?: string;
  discountId?: number;
  feeItemIds: number[];
}

export interface BulkGenerateInvoicesRequest {
  classId: number;
  academicYearId: number;
  billingMonth: string;
  issueDate?: string;
  dueDate?: string;
  feeItemIds?: number[];
}

export interface BulkGenerateInvoicesResultDto {
  generatedCount: number;
  skippedCount: number;
  generatedInvoiceNos: string[];
  skippedStudentNames: string[];
  message: string;
}

export interface CancelInvoiceRequest {
  reason: string;
}

export interface PaymentDto {
  id: number;
  receiptNo: string;
  invoiceId: number;
  invoiceNo: string;
  studentNameKm?: string;
  studentCode?: string;
  className?: string;
  amount: number;
  currency: string;
  exchangeRate: number;
  amountKhr?: number;
  paymentMethod: 'CASH' | 'BANK' | 'QR';
  paidAt: string;
  receivedByName?: string;
  note?: string;
}

export interface CreatePaymentRequest {
  invoiceId: number;
  amount: number;
  currency?: string;
  paymentMethod: string;
  note?: string;
}

export interface CashierStudentDto {
  studentId: number;
  studentCode: string;
  studentNameKm: string;
  studentNameEn?: string;
  gender?: string;
  className?: string;
  phone?: string;
  totalOutstandingBalance: number;
  outstandingInvoices: InvoiceDto[];
}

export interface ReceiptDto {
  receiptNo: string;
  invoiceNo: string;
  schoolNameKm: string;
  schoolPhone: string;
  schoolAddress: string;
  studentCode: string;
  studentNameKm: string;
  studentNameEn?: string;
  className?: string;
  paidAt: string;
  paymentMethod: string;
  amountPaid: number;
  currency: string;
  exchangeRate: number;
  amountKhr?: number;
  invoiceTotal: number;
  previousPaid: number;
  remainingBalance: number;
  receivedByName?: string;
  note?: string;
  invoiceLines: InvoiceLineDto[];
}

export interface StudentStatementDto {
  studentId: number;
  studentCode: string;
  studentNameKm: string;
  studentNameEn?: string;
  className?: string;
  totalInvoiced: number;
  totalPaid: number;
  currentBalance: number;
  invoices: InvoiceDto[];
  payments: PaymentDto[];
}

// ==========================================
// ជំហានទី ១១ (Step 11): សេវាដឹកជញ្ជូនរថយន្តក្រុង & Day Care
// (School Bus Transportation & Day Care Services)
// ==========================================

export interface BusStopDto {
  id: number;
  routeId?: number;
  name: string;
  sortOrder: number;
  pickupTime?: string;
  dropoffTime?: string;
}

export interface CreateBusStopRequest {
  name: string;
  sortOrder?: number;
  pickupTime?: string;
  dropoffTime?: string;
}

export interface BusRouteDto {
  id: number;
  name: string;
  vehiclePlate: string;
  driverStaffId: number;
  driverNameKm?: string;
  driverPhone?: string;
  capacity: number;
  assignedCount: number;
  remainingSeats: number;
  monthlyFee: number;
  isActive: number;
  stops: BusStopDto[];
}

export interface CreateBusRouteRequest {
  name: string;
  vehiclePlate: string;
  driverStaffId: number;
  capacity: number;
  monthlyFee: number;
  isActive?: number;
  stops?: CreateBusStopRequest[];
}

export interface BusAssignmentDto {
  id: number;
  studentId: number;
  studentCode: string;
  studentNameKm: string;
  studentNameEn?: string;
  className?: string;
  routeId: number;
  routeName: string;
  vehiclePlate: string;
  stopId: number;
  stopName: string;
  pickupTime?: string;
  dropoffTime?: string;
  startDate: string;
  endDate?: string;
  status: 'ACTIVE' | 'ENDED' | 'CANCELLED';
  monthlyFee: number;
}

export interface AssignStudentBusRequest {
  studentId: number;
  routeId: number;
  stopId: number;
  startDate: string;
  endDate?: string;
}

export interface BulkAssignBusRequest {
  studentIds: number[];
  routeId: number;
  stopId: number;
  startDate: string;
  endDate?: string;
}

export interface BulkAssignBusResultDto {
  assignedCount: number;
  skippedCount: number;
  skippedStudentNames: string[];
  message: string;
}

export interface DaycareEnrollmentDto {
  id: number;
  studentId: number;
  studentCode: string;
  studentNameKm: string;
  studentNameEn?: string;
  className?: string;
  careType: 'DAY' | 'OVERNIGHT';
  startDate: string;
  endDate?: string;
  monthlyFee: number;
  status: 'ACTIVE' | 'ENDED' | 'CANCELLED';
}

export interface CreateDaycareEnrollmentRequest {
  studentId: number;
  careType: string;
  startDate: string;
  endDate?: string;
  monthlyFee: number;
}

export interface DaycareLogDto {
  id?: number;
  studentId: number;
  studentCode: string;
  studentNameKm: string;
  studentNameEn?: string;
  className?: string;
  careType?: string;
  logDate: string;
  checkIn?: string;
  checkOut?: string;
  pickedUpBy?: string;
  note?: string;
  status: 'CHECKED_IN' | 'CHECKED_OUT' | 'NOT_ARRIVED';
}

export interface SaveDaycareLogRequest {
  studentId: number;
  logDate: string;
  checkIn?: string;
  checkOut?: string;
  pickedUpBy?: string;
  note?: string;
}

export interface BatchSaveDaycareLogRequest {
  logs: SaveDaycareLogRequest[];
}

export interface DaycareDailyBoardDto {
  logDate: string;
  totalEnrolled: number;
  checkedInCount: number;
  checkedOutCount: number;
  records: DaycareLogDto[];
}

// ============================================================================
// STEP 12: POS, INVENTORY & FINANCIAL REPORTS
// ============================================================================

export interface ItemCategoryDto {
  id: number;
  code: string;
  nameKm: string;
  nameEn?: string;
  description?: string;
  isActive: number;
}

export interface CreateItemCategoryRequest {
  code: string;
  nameKm: string;
  nameEn?: string;
  description?: string;
  isActive?: number;
}

export interface SupplierDto {
  id: number;
  code: string;
  nameKm: string;
  contactPerson?: string;
  phone?: string;
  email?: string;
  address?: string;
  isActive: number;
}

export interface CreateSupplierRequest {
  code: string;
  nameKm: string;
  contactPerson?: string;
  phone?: string;
  email?: string;
  address?: string;
  isActive?: number;
}

export interface ItemDto {
  id: number;
  sku: string;
  barcode?: string;
  nameKm: string;
  nameEn?: string;
  categoryId: number;
  categoryNameKm?: string;
  unit: string;
  costPrice: number;
  price: number;
  stockQty: number;
  minQty: number;
  lowStock: boolean;
  imageUrl?: string;
  isActive: number;
}

export interface CreateItemRequest {
  sku: string;
  barcode?: string;
  nameKm: string;
  nameEn?: string;
  categoryId: number;
  unit: string;
  costPrice: number;
  price: number;
  initialStock?: number;
  minQty?: number;
  imageUrl?: string;
  isActive?: number;
}

export interface UpdateItemRequest {
  barcode?: string;
  nameKm: string;
  nameEn?: string;
  categoryId: number;
  unit: string;
  costPrice: number;
  price: number;
  minQty?: number;
  imageUrl?: string;
  isActive?: number;
}

export interface StockMovementDto {
  id: number;
  itemId: number;
  itemSku: string;
  itemNameKm: string;
  movementType: 'IN' | 'OUT' | 'ADJUST' | 'POS_SALE' | 'VOID';
  qty: number;
  supplierId?: number;
  supplierNameKm?: string;
  refNo?: string;
  movedAt: string;
  movedBy: string;
  note?: string;
}

export interface CreateStockMovementRequest {
  itemId: number;
  movementType: 'IN' | 'OUT' | 'ADJUST';
  qty: number;
  supplierId?: number;
  refNo?: string;
  note?: string;
}

export interface CashShiftDto {
  id: number;
  cashierId: number;
  cashierName?: string;
  openedAt: string;
  openingCash: number;
  closedAt?: string;
  countedCash?: number;
  expectedCash?: number;
  cashSales?: number;
  differenceAmount?: number;
  shiftStatus: 'OPEN' | 'CLOSED';
  note?: string;
}

export interface OpenCashShiftRequest {
  openingCash: number;
  note?: string;
}

export interface CloseCashShiftRequest {
  countedCash: number;
  note?: string;
}

export interface PosSaleLineDto {
  id?: number;
  itemId: number;
  itemSku?: string;
  itemName: string;
  unitPrice: number;
  qty: number;
  subtotal: number;
  discount: number;
  total: number;
}

export interface CreatePosSaleLineRequest {
  itemId: number;
  qty: number;
  discount?: number;
}

export interface PosSaleDto {
  id: number;
  saleNo: string;
  cashierId: number;
  cashierName?: string;
  shiftId?: number;
  studentId?: number;
  studentCode?: string;
  studentNameKm?: string;
  subtotal: number;
  discount: number;
  total: number;
  paid: number;
  changeAmount: number;
  paymentMethod: 'CASH' | 'BANK' | 'QR';
  saleStatus: 'COMPLETED' | 'VOIDED';
  voidReason?: string;
  createdAt: string;
  notes?: string;
  lines: PosSaleLineDto[];
}

export interface CreatePosSaleRequest {
  shiftId?: number;
  studentId?: number;
  items: CreatePosSaleLineRequest[];
  discount?: number;
  paid: number;
  paymentMethod?: 'CASH' | 'BANK' | 'QR';
  notes?: string;
}

export interface VoidSaleRequest {
  reason: string;
}

export interface PosReceiptDto {
  schoolNameKm: string;
  schoolNameEn: string;
  schoolAddress: string;
  schoolPhone: string;
  saleNo: string;
  cashierName: string;
  studentCode?: string;
  studentNameKm?: string;
  saleDate: string;
  paymentMethod: string;
  items: PosSaleLineDto[];
  subtotal: number;
  discount: number;
  total: number;
  paid: number;
  changeAmount: number;
  totalKhr: number;
}

export interface ExpenseDto {
  id: number;
  expenseNo: string;
  category: string;
  categoryNameKm?: string;
  amount: number;
  currency: string;
  expenseDate: string;
  description: string;
  attachment?: string;
  approvedBy?: string;
}

export interface CreateExpenseRequest {
  category: string;
  amount: number;
  currency?: string;
  expenseDate: string;
  description: string;
  attachment?: string;
  approvedBy?: string;
}

export interface CategoryBreakdownDto {
  category: string;
  categoryNameKm: string;
  amount: number;
  percentage: number;
}

export interface PeriodTrendDto {
  label: string;
  tuitionIncome: number;
  posIncome: number;
  totalIncome: number;
  expense: number;
  netProfit: number;
}

export interface IncomeExpenseReportDto {
  startDate: string;
  endDate: string;
  periodType: string;
  totalTuitionIncome: number;
  totalPosIncome: number;
  totalIncome: number;
  totalExpense: number;
  netProfit: number;
  totalTuitionTransactions: number;
  totalPosSalesCount: number;
  totalExpenseCount: number;
  categoryExpenses: CategoryBreakdownDto[];
  trendData: PeriodTrendDto[];
}

// ============================================================================
// STEP 13 TYPES: LETTERS, LIBRARY, AND COMPUTER LAB
// ============================================================================

export interface LetterTemplateDto {
  id: number;
  code: string;
  type: string;
  titleKm: string;
  titleEn?: string;
  bodyKm: string;
  bodyEn?: string;
  placeholders?: string;
  isActive: number;
  branchId?: number;
  createdAt: string;
  updatedAt: string;
}

export interface CreateLetterTemplateRequest {
  code: string;
  type: string;
  titleKm: string;
  titleEn?: string;
  bodyKm: string;
  bodyEn?: string;
  placeholders?: string;
  isActive?: number;
  branchId?: number;
}

export interface LetterIssueDto {
  id: number;
  letterNo: string;
  templateId: number;
  templateTitleKm: string;
  templateCode: string;
  studentId?: number;
  studentNameKm?: string;
  studentCode?: string;
  staffId?: number;
  staffNameKm?: string;
  staffCode?: string;
  issuedDate: string;
  issuedBy: string;
  contentSnapshot: string;
  status: 'ISSUED' | 'CANCELLED';
  cancelReason?: string;
  branchId?: number;
  createdAt: string;
}

export interface IssueLetterRequest {
  templateId: number;
  studentId?: number;
  staffId?: number;
  customPlaceholders?: Record<string, string>;
  branchId?: number;
}

export interface CancelLetterRequest {
  reason: string;
}

export interface BookDto {
  id: number;
  isbn?: string;
  title: string;
  author?: string;
  category?: string;
  publisher?: string;
  publishYear?: number;
  totalCopies: number;
  availableCopies: number;
  shelfLocation?: string;
  price?: number;
  isActive: number;
  branchId?: number;
  createdAt: string;
  updatedAt: string;
}

export interface CreateBookRequest {
  isbn?: string;
  title: string;
  author?: string;
  category?: string;
  publisher?: string;
  publishYear?: number;
  totalCopies: number;
  shelfLocation?: string;
  price?: number;
  isActive?: number;
  branchId?: number;
}

export interface LibraryMemberDto {
  id: number;
  memberNo: string;
  memberType: 'STUDENT' | 'STAFF';
  studentId?: number;
  studentNameKm?: string;
  studentCode?: string;
  staffId?: number;
  staffNameKm?: string;
  staffCode?: string;
  status: 'ACTIVE' | 'EXPIRED' | 'SUSPENDED';
  joinedDate: string;
  expiryDate?: string;
  maxBorrowLimit: number;
  branchId?: number;
  activeBorrowsCount: number;
  createdAt: string;
}

export interface CreateLibraryMemberRequest {
  memberType: 'STUDENT' | 'STAFF';
  studentId?: number;
  staffId?: number;
  joinedDate?: string;
  expiryDate?: string;
  maxBorrowLimit?: number;
  branchId?: number;
}

export interface BorrowDto {
  id: number;
  bookId: number;
  bookTitle: string;
  bookIsbn?: string;
  memberId: number;
  memberNo: string;
  borrowerNameKm: string;
  borrowerType: string;
  borrowedAt: string;
  dueAt: string;
  returnedAt?: string;
  fineAmount: number;
  status: 'BORROWED' | 'RETURNED' | 'OVERDUE' | 'LOST';
  note?: string;
  branchId?: number;
  daysOverdue: number;
  createdAt: string;
}

export interface BorrowBookRequest {
  bookId: number;
  memberId: number;
  durationDays?: number;
  note?: string;
  branchId?: number;
}

export interface ReturnBookRequest {
  fineAmount?: number;
  note?: string;
}

export interface ComputerDto {
  id: number;
  roomId: number;
  roomName: string;
  code: string;
  specs?: string;
  status: 'AVAILABLE' | 'IN_USE' | 'MAINTENANCE' | 'BROKEN';
  ipAddress?: string;
  note?: string;
  isActive: number;
  branchId?: number;
  createdAt: string;
  updatedAt: string;
}

export interface CreateComputerRequest {
  roomId: number;
  code: string;
  specs?: string;
  status?: string;
  ipAddress?: string;
  note?: string;
  isActive?: number;
  branchId?: number;
}

export interface LabBookingDto {
  id: number;
  roomId: number;
  roomName: string;
  classId: number;
  className: string;
  teacherId: number;
  teacherName: string;
  bookingDate: string;
  timeSlotId: number;
  timeSlotName: string;
  timeSlotRange: string;
  purpose?: string;
  status: 'CONFIRMED' | 'CANCELLED';
  branchId?: number;
  createdAt: string;
}

export interface CreateLabBookingRequest {
  roomId: number;
  classId: number;
  teacherId: number;
  bookingDate: string;
  timeSlotId: number;
  purpose?: string;
  branchId?: number;
}

export interface LabUsageLogDto {
  id: number;
  bookingId?: number;
  roomId: number;
  roomName: string;
  computerId?: number;
  computerCode?: string;
  userName: string;
  startedAt: string;
  endedAt?: string;
  activityNote?: string;
  branchId?: number;
  createdAt: string;
}

export interface CreateLabUsageLogRequest {
  bookingId?: number;
  roomId: number;
  computerId?: number;
  userName: string;
  startedAt?: string;
  endedAt?: string;
  activityNote?: string;
  branchId?: number;
}

export interface LabIssueDto {
  id: number;
  computerId: number;
  computerCode: string;
  roomName: string;
  description: string;
  status: 'REPORTED' | 'IN_PROGRESS' | 'RESOLVED';
  reportedAt: string;
  reportedBy: string;
  resolvedAt?: string;
  resolvedBy?: string;
  resolutionNotes?: string;
  branchId?: number;
  createdAt: string;
}

export interface CreateLabIssueRequest {
  computerId: number;
  description: string;
  reportedBy?: string;
  branchId?: number;
}

export interface ResolveLabIssueRequest {
  resolvedBy?: string;
  resolutionNotes: string;
}



// ============================================================================
// STEP 14: ផែនការណ៍ប្រចាំឆ្នាំសិក្សា និងការឡើងថ្នាក់ (Calendar & Promotion)
// ============================================================================

export type SchoolEventType = 'HOLIDAY' | 'EXAM' | 'EVENT' | 'MEETING';

export interface SchoolEventDto {
  id: number;
  title: string;
  type: SchoolEventType;
  startDate: string;
  endDate: string;
  gradeId?: number;
  gradeNameKm?: string;
  description?: string;
  color?: string;
  branchId?: number;
  branchName?: string;
  isActive: number;
  createdAt: string;
}

export interface CreateSchoolEventRequest {
  title: string;
  type: string;
  startDate: string;
  endDate: string;
  gradeId?: number;
  description?: string;
  color?: string;
  branchId?: number;
}

export interface UpdateSchoolEventRequest {
  title?: string;
  type?: string;
  startDate?: string;
  endDate?: string;
  gradeId?: number;
  description?: string;
  color?: string;
  isActive?: number;
}

export type PromotionDecision = 'PROMOTE' | 'RETAIN' | 'GRADUATE';
export type PromotionBatchStatus = 'DRAFT' | 'APPROVED' | 'CANCELLED';

export interface PromotionItemDto {
  id: number;
  batchId: number;
  enrollmentId?: number;
  studentId: number;
  studentCode: string;
  studentNameKm: string;
  studentNameEn?: string;
  gender?: string;
  fromClassId?: number;
  fromClassName?: string;
  yearlyAverage?: number;
  yearlyRank?: number;
  decision: PromotionDecision;
  targetClassId?: number;
  targetClassName?: string;
  notes?: string;
}

export interface PromotionBatchDto {
  id: number;
  fromYearId: number;
  fromYearName: string;
  toYearId: number;
  toYearName: string;
  passMark: number;
  status: PromotionBatchStatus;
  approvedBy?: string;
  approvedAt?: string;
  notes?: string;
  branchId: number;
  totalStudents: number;
  promoteCount: number;
  retainCount: number;
  graduateCount: number;
  items?: PromotionItemDto[];
  createdAt: string;
  createdBy?: string;
}

export interface CreatePromotionBatchRequest {
  fromYearId: number;
  toYearId: number;
  passMark?: number;
  notes?: string;
  branchId?: number;
}

export interface UpdatePromotionItemRequest {
  decision: string;
  targetClassId?: number;
  notes?: string;
}

export interface ClassPromotionGroupDto {
  classId: number;
  className: string;
  gradeId: number;
  gradeName: string;
  totalStudents: number;
  promoteCount: number;
  retainCount: number;
  graduateCount: number;
  items: PromotionItemDto[];
}


// ==========================================
// Step 15: Dashboard & Developer Panel Types
// ==========================================

export interface LevelStudentDistributionDto {
  levelId: number;
  levelNameKm: string;
  levelCode: string;
  studentCount: number;
}

export interface DashboardHonorRollDto {
  studentId: number;
  studentCode: string;
  studentNameKm: string;
  studentNameEn?: string;
  className: string;
  averageScore: number;
  rankPosition: number;
}

export interface DashboardEventDto {
  id: number;
  title: string;
  type: string;
  startDate: string;
  endDate: string;
  color?: string;
  description?: string;
}

export interface ExecutiveDashboardDto {
  totalStudents: number;
  totalStaff: number;
  totalClasses: number;
  todayAttendancePercentage: number;
  todayPresentCount: number;
  todayLateCount: number;
  todayAbsentCount: number;
  thisMonthIncome: number;
  thisMonthExpense: number;
  thisMonthNetProfit: number;
  unpaidInvoiceAmount: number;
  unpaidInvoiceCount: number;
  studentsPerLevel: LevelStudentDistributionDto[];
  honorRollHighlights: DashboardHonorRollDto[];
  upcomingEvents: DashboardEventDto[];
}

export interface TeacherClassSummaryDto {
  classId: number;
  className: string;
  gradeName?: string;
  studentCount: number;
  shift?: string;
  roomName?: string;
  homeroom: boolean;
}

export interface TeacherTimetableSlotDto {
  periodNumber?: number;
  startTime?: string;
  endTime?: string;
  subjectName?: string;
  className?: string;
  roomName?: string;
}

export interface TeacherDashboardDto {
  teacherStaffId?: number;
  teacherName?: string;
  myClassesCount: number;
  myStudentsCount: number;
  myClassesTodayAttendancePercentage: number;
  myClasses: TeacherClassSummaryDto[];
  todayTimetable: TeacherTimetableSlotDto[];
  upcomingEvents: DashboardEventDto[];
}

export interface CashierRecentPaymentDto {
  id: number;
  receiptNo: string;
  invoiceNo?: string;
  studentName?: string;
  amount: number;
  currency: string;
  method: string;
  paidAt: string;
}

export interface CashierDashboardDto {
  todayCollectionTotal: number;
  todayCashAmount: number;
  todayBankAmount: number;
  todayQrAmount: number;
  todayTransactionCount: number;
  unpaidInvoicesCount: number;
  unpaidInvoicesTotal: number;
  recentPayments: CashierRecentPaymentDto[];
}

export interface DashboardSummaryResponse {
  viewType: 'EXECUTIVE' | 'TEACHER' | 'CASHIER';
  data: ExecutiveDashboardDto | TeacherDashboardDto | CashierDashboardDto;
}

export interface AuditLogItemDto {
  id: number;
  performedBy: string;
  actionType: string;
  entityName?: string;
  entityId?: string;
  actionDetailKh?: string;
  oldValueJson?: string;
  newValueJson?: string;
  ipAddress?: string;
  branchId?: number;
  createdAt: string;
}

export interface AuditLogEntry {
  id: number;
  userId?: number;
  username: string;
  action: string;
  entityTable?: string;
  entityId?: string;
  actionDetailKh?: string;
  oldValue?: string;
  newValue?: string;
  ipAddress?: string;
  userAgent?: string;
  branchId?: number;
  createdAt: string;
}

export interface SystemHealthDto {
  dbStatus: string;
  dbVersion: string;
  dbLatencyMs: number;
  appVersion: string;
  uptimeSeconds: number;
  uptimeFormatted: string;
  jvmMemoryUsedMb: number;
  jvmMemoryMaxMb: number;
  jvmMemoryFreeMb: number;
  activeDbConnections?: number;
  errorLogCount?: number;
}

export interface SystemErrorLogItemDto {
  id: number;
  errorType: string;
  errorMessage: string;
  stackTrace?: string;
  requestUri?: string;
  httpMethod?: string;
  username?: string;
  ipAddress?: string;
  createdAt: string;
}

export interface SupportCardDto {
  supportName: string;
  supportPhone: string;
  supportTelegram: string;
}

export interface SystemSettingsDto {
  passMark: number;
  receiptPrefix: string;
  defaultExchangeRate: number;
}
