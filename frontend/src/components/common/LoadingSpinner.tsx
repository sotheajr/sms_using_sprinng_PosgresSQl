import React from 'react';

export const LoadingSpinner: React.FC<{ message?: string }> = ({ message = 'កំពុងដំណើរការ...' }) => {
  return (
    <div className="flex flex-col items-center justify-center min-h-[250px] p-6 space-y-3">
      <div className="w-10 h-10 border-4 border-indigo-200 border-t-indigo-600 rounded-full animate-spin"></div>
      <p className="text-sm font-medium text-slate-500 animate-pulse">{message}</p>
    </div>
  );
};
