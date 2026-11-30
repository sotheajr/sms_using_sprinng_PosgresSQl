import React from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { RoleCode } from '../../types';
import { LoadingSpinner } from './LoadingSpinner';

interface ProtectedRouteProps {
  children: React.ReactNode;
  allowedRoles?: RoleCode[];
}

export const ProtectedRoute: React.FC<ProtectedRouteProps> = ({ children, allowedRoles }) => {
  const { isAuthenticated, isLoading, user } = useAuth();
  const location = useLocation();

  if (isLoading) {
    return (
      <div className="flex h-screen w-screen items-center justify-center bg-slate-900 text-white">
        <LoadingSpinner message="កំពុងផ្ទៀងផ្ទាត់សិទ្ធិចូលប្រព័ន្ធ..." />
      </div>
    );
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  if (allowedRoles && allowedRoles.length > 0 && user) {
    const hasPermission = allowedRoles.some((role) => user.roles.includes(role));
    if (!hasPermission) {
      return (
        <div className="flex flex-col items-center justify-center min-h-[60vh] p-8 text-center">
          <div className="w-16 h-16 bg-rose-100 text-rose-600 rounded-full flex items-center justify-center mb-4">
            <svg className="w-8 h-8" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
            </svg>
          </div>
          <h2 className="text-xl font-bold text-slate-800 mb-2">គ្មានសិទ្ធិចូលដំណើរការ (Access Denied)</h2>
          <p className="text-slate-600 max-w-md mb-6">
            គណនីរបស់អ្នកមិនមានសិទ្ធិចូលមើលទំព័រនេះឡើយ។ សូមទាក់ទងអ្នកគ្រប់គ្រងបច្ចេកវិទ្យា (Developer) ប្រសិនបើអ្នកគិតថានេះជាកំហុស។
          </p>
        </div>
      );
    }
  }

  return <>{children}</>;
};
