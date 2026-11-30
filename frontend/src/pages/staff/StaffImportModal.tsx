import React, { useState } from 'react';
import { staffApi } from '../../api/staff';
import { ImportStaffResult } from '../../types';
import { X, FileSpreadsheet, Upload, Download, AlertCircle, CheckCircle2 } from 'lucide-react';

interface StaffImportModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSuccess: () => void;
}

export const StaffImportModal: React.FC<StaffImportModalProps> = ({ isOpen, onClose, onSuccess }) => {
  const [file, setFile] = useState<File | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [result, setResult] = useState<ImportStaffResult | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  if (!isOpen) return null;

  const handleDownloadTemplate = async () => {
    try {
      const blob = await staffApi.downloadImportTemplate();
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = 'staff_import_template.xlsx';
      document.body.appendChild(a);
      a.click();
      a.remove();
      window.URL.revokeObjectURL(url);
    } catch {
      setErrorMessage('មិនអាចទាញយកគំរូ Excel បានឡើយ');
    }
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (e.target.files && e.target.files[0]) {
      setFile(e.target.files[0]);
      setErrorMessage(null);
      setResult(null);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!file) {
      setErrorMessage('សូមជ្រើសរើសឯកសារ Excel (.xlsx) ជាមុនសិន');
      return;
    }

    setIsLoading(true);
    setErrorMessage(null);
    try {
      const res = await staffApi.importStaff(file);
      setResult(res);
      setIsLoading(false);
      onSuccess();
    } catch (err: any) {
      setIsLoading(false);
      setErrorMessage(err.response?.data?.messageKh || 'មានបញ្ហាក្នុងការ Import ឯកសារ Excel');
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs">
      <div className="w-full max-w-lg rounded-2xl bg-white p-6 shadow-xl animate-scaleUp">
        <div className="flex items-center justify-between border-b border-slate-100 pb-4">
          <div className="flex items-center gap-2">
            <FileSpreadsheet className="h-5 w-5 text-emerald-600" />
            <h3 className="text-lg font-bold text-slate-800">
              នាំចូលបុគ្គលិកពី Excel (Import Staff)
            </h3>
          </div>
          <button
            onClick={onClose}
            className="rounded-lg p-1.5 text-slate-400 hover:bg-slate-100 hover:text-slate-600"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        {errorMessage && (
          <div className="mt-4 flex items-center gap-2 rounded-lg border border-rose-200 bg-rose-50 p-3 text-sm text-rose-800">
            <AlertCircle className="h-4 w-4 text-rose-600 shrink-0" />
            <span>{errorMessage}</span>
          </div>
        )}

        {result && (
          <div className="mt-4 rounded-lg border border-emerald-200 bg-emerald-50 p-4 text-sm text-emerald-800">
            <div className="flex items-center gap-2 font-bold mb-1">
              <CheckCircle2 className="h-4 w-4 text-emerald-600" />
              <span>ការនាំចូលបានជោគជ័យ!</span>
            </div>
            <p>
              បានបញ្ចូលបុគ្គលិកថ្មី៖ <span className="font-bold">{result.importedCount}</span> នាក់
            </p>
            {result.skippedCount > 0 && (
              <p className="text-amber-700 mt-1">
                ជួរដែលបានរំលង (មិនត្រឹមត្រូវ/ស្ទួន)៖ {result.skippedCount} ជួរ
              </p>
            )}
            {result.errors.length > 0 && (
              <div className="mt-2 text-xs text-rose-700 bg-white/70 p-2 rounded-md max-h-28 overflow-y-auto">
                {result.errors.map((err, idx) => (
                  <div key={idx}>• {err}</div>
                ))}
              </div>
            )}
          </div>
        )}

        <form onSubmit={handleSubmit} className="mt-4 space-y-4">
          <div className="rounded-xl border border-dashed border-slate-300 bg-slate-50 p-6 text-center">
            <Upload className="mx-auto h-8 w-8 text-slate-400" />
            <p className="mt-2 text-sm font-medium text-slate-700">
              ជ្រើសរើសឯកសារ Excel (.xlsx) ពីកុំព្យូទ័ររបស់អ្នក
            </p>
            <p className="text-xs text-slate-400 mt-0.5">
              គាំទ្រទម្រង់ Microsoft Excel (.xlsx, .xls)
            </p>

            <input
              type="file"
              accept=".xlsx, .xls"
              onChange={handleFileChange}
              className="mt-3 block w-full text-xs text-slate-500 file:mr-4 file:py-2 file:px-4 file:rounded-lg file:border-0 file:text-xs file:font-semibold file:bg-indigo-50 file:text-indigo-700 hover:file:bg-indigo-100"
            />
          </div>

          <div className="flex items-center justify-between rounded-lg bg-indigo-50/60 p-3 text-xs text-indigo-900 border border-indigo-100">
            <span>មិនទាន់មានទម្រង់ Excel មែនទេ?</span>
            <button
              type="button"
              onClick={handleDownloadTemplate}
              className="inline-flex items-center gap-1 font-semibold text-indigo-700 hover:text-indigo-800 underline"
            >
              <Download className="h-3.5 w-3.5" />
              <span>ទាញយកគំរូ (.xlsx)</span>
            </button>
          </div>

          <div className="mt-6 flex justify-end gap-3 border-t border-slate-100 pt-4">
            <button
              type="button"
              onClick={onClose}
              className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
            >
              {result ? 'បិទ' : 'បោះបង់'}
            </button>
            <button
              type="submit"
              disabled={isLoading || !file}
              className="rounded-lg bg-emerald-600 px-5 py-2 text-sm font-medium text-white hover:bg-emerald-700 focus:outline-hidden focus:ring-2 focus:ring-emerald-500 disabled:opacity-50"
            >
              {isLoading ? 'កំពុងនាំចូល...' : 'ចាប់ផ្តើមនាំចូល'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
