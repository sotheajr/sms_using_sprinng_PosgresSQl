import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { AuthProvider } from './context/AuthContext';
import { ProtectedRoute } from './components/common/ProtectedRoute';
import { AppShell } from './components/layout/AppShell';
import { LoginPage } from './pages/auth/LoginPage';
import { UserListPage } from './pages/users/UserListPage';
import { SchoolInfoPage } from './pages/institution/SchoolInfoPage';
import { BranchListPage } from './pages/branches/BranchListPage';
import { AcademicYearPage } from './pages/academicyears/AcademicYearPage';
import { LevelGradePage } from './pages/levels/LevelGradePage';
import { StaffListPage } from './pages/staff/StaffListPage';
import { StaffProfilePage } from './pages/staff/StaffProfilePage';
import { StaffAttendancePage } from './pages/staff/StaffAttendancePage';
import { SubjectListPage } from './pages/classroom/SubjectListPage';
import { ClassRoomPage } from './pages/classroom/ClassRoomPage';
import { TimetablePage } from './pages/classroom/TimetablePage';
import { AttendancePage } from './pages/classroom/AttendancePage';
import { ScoresPage } from './pages/classroom/ScoresPage';
import { StudyRecordsPage } from './pages/classroom/StudyRecordsPage';
import { CertificatesPage } from './pages/classroom/CertificatesPage';
import { StudentListPage } from './pages/students/StudentListPage';
import { StudentProfilePage } from './pages/students/StudentProfilePage';
import { FeesPage } from './pages/finance/FeesPage';
import { PaymentsPage } from './pages/finance/PaymentsPage';
import { SchoolServicesPage } from './pages/services/SchoolServicesPage';
import { InventoryPosPage } from './pages/inventory/InventoryPosPage';
import { FinancialReportsPage } from './pages/finance/FinancialReportsPage';
import { AdministrativeLettersPage } from './pages/letters/AdministrativeLettersPage';
import { LibraryPage } from './pages/library/LibraryPage';
import { ComputerLabPage } from './pages/lab/ComputerLabPage';
import { SchoolCalendarPage } from './pages/calendar/SchoolCalendarPage';
import { PromotionWizardPage } from './pages/promotion/PromotionWizardPage';
import { DashboardPage } from './pages/dashboard/DashboardPage';
import { DeveloperPanelPage } from './pages/developer/DeveloperPanelPage';
import { AuditLogsPage } from './pages/system/AuditLogsPage';
import { ComingSoonPage } from './pages/coming-soon/ComingSoonPage';

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 1000 * 60 * 2, // 2 minutes
      retry: 1,
      refetchOnWindowFocus: false,
    },
  },
});

export const App: React.FC = () => {
  return (
    <QueryClientProvider client={queryClient}>
      <AuthProvider>
        <BrowserRouter>
          <Routes>
            {/* Public route */}
            <Route path="/login" element={<LoginPage />} />

            {/* Protected routes */}
            <Route
              path="/"
              element={
                <ProtectedRoute>
                  <AppShell />
                </ProtectedRoute>
              }
            >
              {/* Default redirect to Dashboard */}
              <Route index element={<Navigate to="/dashboard" replace />} />

              {/* Step 15: Dashboard */}
              <Route path="/dashboard" element={<DashboardPage />} />

              {/* Step 1: User Management */}
              <Route
                path="/system/users"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN']}>
                    <UserListPage />
                  </ProtectedRoute>
                }
              />

              {/* Step 15: Developer Panel */}
              <Route
                path="/system/developer"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER']}>
                    <DeveloperPanelPage />
                  </ProtectedRoute>
                }
              />

              {/* ADD-ON B: Audit Logs */}
              <Route
                path="/system/audit-logs"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR']}>
                    <AuditLogsPage />
                  </ProtectedRoute>
                }
              />

              {/* Step 2: Institution & Structure */}
              <Route
                path="/institution/school-info"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN']}>
                    <SchoolInfoPage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/institution/branches"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR']}>
                    <BranchListPage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/institution/academic-years"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN']}>
                    <AcademicYearPage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/institution/levels"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN']}>
                    <LevelGradePage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/institution/calendar"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER', 'ACCOUNTANT', 'CASHIER', 'HR_OFFICER', 'LIBRARIAN', 'STOREKEEPER', 'IT_LAB_MANAGER']}>
                    <SchoolCalendarPage />
                  </ProtectedRoute>
                }
              />

              {/* Step 3: Staff & Teachers Management */}
              <Route
                path="/hr/staff"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER', 'ACADEMIC_ADMIN']}>
                    <StaffListPage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/hr/staff/:id"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER', 'ACADEMIC_ADMIN', 'TEACHER']}>
                    <StaffProfilePage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/hr/attendance"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER', 'ACADEMIC_ADMIN']}>
                    <StaffAttendancePage />
                  </ProtectedRoute>
                }
              />

              {/* Step 4: Subjects, Classes & Rooms */}
              <Route
                path="/classroom/subjects"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER']}>
                    <SubjectListPage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/classroom/classes"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN']}>
                    <ClassRoomPage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/classroom/timetable"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER']}>
                    <TimetablePage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/classroom/attendance"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER']}>
                    <AttendancePage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/classroom/scores"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER']}>
                    <ScoresPage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/classroom/tracking"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER']}>
                    <StudyRecordsPage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/classroom/certificates"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER']}>
                    <CertificatesPage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/classroom/promotions"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN']}>
                    <PromotionWizardPage />
                  </ProtectedRoute>
                }
              />

              {/* Step 6: Students, Guardians & ID Cards */}
              <Route
                path="/school-admin/students"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER']}>
                    <StudentListPage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/school-admin/students/:id"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER']}>
                    <StudentProfilePage />
                  </ProtectedRoute>
                }
              />

              {/* Step 10: Tuition Fees & Payments (Accounting & Finance) */}
              <Route
                path="/finance/fees"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'ACCOUNTANT']}>
                    <FeesPage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/finance/payments"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'ACCOUNTANT', 'CASHIER']}>
                    <PaymentsPage />
                  </ProtectedRoute>
                }
              />

              {/* Step 11: School Services (Bus Transportation & Day Care) */}
              <Route
                path="/school-admin/services"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN']}>
                    <SchoolServicesPage />
                  </ProtectedRoute>
                }
              />

              {/* Step 12: Inventory & POS, Income-Expense Reports */}
              <Route
                path="/school-admin/inventory"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'STOREKEEPER', 'CASHIER', 'ACCOUNTANT']}>
                    <InventoryPosPage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/finance/reports"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT']}>
                    <FinancialReportsPage />
                  </ProtectedRoute>
                }
              />

              {/* Step 13: Administrative Letters, Library Management, Computer Lab */}
              <Route
                path="/school-admin/letters"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'HR_OFFICER']}>
                    <AdministrativeLettersPage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/school-admin/library"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'LIBRARIAN', 'TEACHER']}>
                    <LibraryPage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/school-admin/lab"
                element={
                  <ProtectedRoute allowedRoles={['DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER', 'IT_LAB_MANAGER']}>
                    <ComputerLabPage />
                  </ProtectedRoute>
                }
              />

              {/* All other modules render the Coming Soon Page */}
              <Route path="*" element={<ComingSoonPage />} />
            </Route>
          </Routes>
        </BrowserRouter>
      </AuthProvider>
    </QueryClientProvider>
  );
};

export default App;
