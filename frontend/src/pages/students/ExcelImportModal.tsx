import React, { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { branchesApi } from '../../api/branches';
import { academicYearsApi } from '../../api/academicYears';
import { classroomApi } from '../../api/classroom';
import { studentsApi } from '../../api/students';
import { ExcelImportResultDto } from '../../types';
import { X, Upload, FileSpreadsheet, Download, AlertCircle, CheckCircle2, AlertTriangle } from 'lucide-react';

interface ExcelImportModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSuccess: () => void;
}

export const ExcelImportModal: React.FC<ExcelImportModalProps> = ({
  isOpen,
  onClose,
  onSuccess,
}) => {
  const [file, setFile] = useState<File | null>(null);
  const [branchId, setBranchId] = useState<number | undefined>(undefined);
  const [academicYearId, setAcademicYearId] = useState<number | undefined>(undefined);
  const [classId, setClassId] = useState<number | undefined>(undefined);

  const [isSubmitting, setIsSubmitting] = useState(false);
  const [result, setResult] = useState<ExcelImportResultDto | null>(null);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  // Fetch branches
  const { data: branchesPage } = useQuery({
    queryKey: ['branches'],
    queryFn: () => branchesApi.searchBranches({ size: 100 }),
    enabled: isOpen,
  });
  const branches = branchesPage?.content || [];

  // Fetch academic years
  const { data: yearsPage } = useQuery({
    queryKey: ['academicYears'],
    queryFn: () => academicYearsApi.searchAcademicYears({ size: 100 }),
    enabled: isOpen,
  });
  const academicYears = yearsPage?.content || [];

  // Fetch classes
  const { data: classesPage } = useQuery({
    queryKey: ['classes', branchId, academicYearId],
    queryFn: () => classroomApi.getClasses({ branchId, academicYearId, size: 100 }),
    enabled: isOpen && !!academicYearId,
  });
  const classes = classesPage?.content || [];

  if (!isOpen) return null;

  const handleDownloadTemplate = async () => {
    try {
      const blob = await studentsApi.downloadTemplate();
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = 'student_import_template.xlsx';
      document.body.appendChild(a);
      a.click();
      window.URL.revokeObjectURL(url);
      document.body.removeChild(a);
    } catch (err: any) {
      alert('បរាជ័យក្នុងការទាញយកគំរូ Excel');
    }
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (e.target.files && e.target.files[0]) {
      setFile(e.target.files[0]);
      setResult(null);
      setErrorMsg(null);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!file) {
      setErrorMsg('សូមជ្រើសរើសឯកសារ Excel (.xlsx)');
      return;
    }

    setIsSubmitting(true);
    setErrorMsg(null);
    setResult(null);

    try {
      const res = await studentsApi.importFromExcel(file, branchId, classId, academicYearId);
      setResult(res);
      if (res.importedCount > 0) {
        onSuccess();
      }
    } catch (err: any) {
      const msg = err.response?.data?.messageKh || err.message || 'មានបញ្ហាក្នុងការនាំចូលឯកសារ Excel';
      setErrorMsg(msg);
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 overflow-y-auto bg-black bg-opacity-50 flex items-center justify-center p-4">
      <div className="bg-white rounded-xl shadow-2xl max-w-2xl w-full max-h-[90vh] flex flex-col">
        {/* Header */}
        <div className="flex items-center justify-between px-6 py-4 border-b border-gray-200 bg-gray-50 rounded-t-xl">
          <div className="flex items-center space-x-2">
            <FileSpreadsheet className="w-6 h-6 text-emerald-600" />
            <h2 className="text-lg font-bold text-gray-800">នាំចូលបញ្ជីសិស្សពី Excel (Import Students)</h2>
          </div>
          <button
            onClick={onClose}
            className="text-gray-400 hover:text-gray-600 p-1.5 rounded-lg hover:bg-gray-200 transition-colors"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Content */}
        <div className="flex-1 overflow-y-auto p-6 space-y-6">
          {errorMsg && (
            <div className="p-3 bg-red-50 border border-red-200 rounded-lg flex items-center space-x-2 text-red-700 text-sm">
              <AlertCircle className="w-5 h-5 flex-shrink-0" />
              <span>{errorMsg}</span>
            </div>
          )}

          {/* Download Template Banner */}
          <div className="flex items-center justify-between p-4 bg-emerald-50 border border-emerald-200 rounded-xl">
            <div className="space-y-0.5">
              <p className="text-sm font-semibold text-emerald-900">ទាញយកគំរូនាំចូលជា Excel</p>
              <p className="text-xs text-emerald-700">
                ប្រើគំរូនេះដើម្បីរៀបចំទិន្នន័យឱ្យត្រូវតាមទម្រង់ដែលប្រព័ន្ធទាមទារ
              </p>
            </div>
            <button
              type="button"
              onClick={handleDownloadTemplate}
              className="inline-flex items-center space-x-1.5 px-3 py-1.5 bg-emerald-600 text-white rounded-lg text-xs font-medium hover:bg-emerald-700 shadow-sm"
            >
              <Download className="w-4 h-4" />
              <span>ទាញយកគំរូ (.xlsx)</span>
            </button>
          </div>

          <form onSubmit={handleSubmit} className="space-y-4">
            {/* File Input */}
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                ជ្រើសរើសឯកសារ Excel <span className="text-red-500">*</span>
              </label>
              <div className="mt-1 flex justify-center px-6 pt-5 pb-6 border-2 border-gray-300 border-dashed rounded-lg hover:border-emerald-400 transition-colors">
                <div className="space-y-1 text-center">
                  <Upload className="mx-auto h-10 w-10 text-gray-400" />
                  <div className="flex text-sm text-gray-600">
                    <label className="relative cursor-pointer bg-white rounded-md font-medium text-emerald-600 hover:text-emerald-500">
                      <span>ជ្រើសរើសឯកសារ</span>
                      <input
                        type="file"
                        accept=".xlsx, .xls"
                        onChange={handleFileChange}
                        className="sr-only"
                      />
                    </label>
                    <p className="pl-1">ឬទាញទម្លាក់ចូលទីនេះ</p>
                  </div>
                  <p className="text-xs text-gray-500">ឯកសារ Excel (.xlsx) ទំហំអតិបរមា 10MB</p>
                  {file && (
                    <p className="text-sm font-semibold text-emerald-600 mt-2">
                      ឯកសារដែលបានជ្រើស៖ {file.name} ({(file.size / 1024).toFixed(1)} KB)
                    </p>
                  )}
                </div>
              </div>
            </div>

            {/* Optional Enrollment assignment */}
            <div className="p-4 bg-gray-50 rounded-xl border border-gray-200 space-y-3">
              <h4 className="text-xs font-semibold text-gray-500 uppercase tracking-wider">
                កំណត់សាខា និងថ្នាក់រៀនសម្រាប់សិស្សនាំចូល (ស្រេចចិត្ត)
              </h4>
              <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
                <div>
                  <label className="block text-xs font-medium text-gray-700 mb-1">សាខា</label>
                  <select
                    value={branchId || ''}
                    onChange={(e) => setBranchId(e.target.value ? Number(e.target.value) : undefined)}
                    className="w-full px-2.5 py-1.5 border border-gray-300 rounded-lg text-sm"
                  >
                    <option value="">-- សាខាទាំងអស់ --</option>
                    {branches.map((b) => (
                      <option key={b.id} value={b.id}>{b.nameKm}</option>
                    ))}
                  </select>
                </div>

                <div>
                  <label className="block text-xs font-medium text-gray-700 mb-1">ឆ្នាំសិក្សា</label>
                  <select
                    value={academicYearId || ''}
                    onChange={(e) => {
                      setAcademicYearId(e.target.value ? Number(e.target.value) : undefined);
                      setClassId(undefined);
                    }}
                    className="w-full px-2.5 py-1.5 border border-gray-300 rounded-lg text-sm"
                  >
                    <option value="">-- ជ្រើសរើសឆ្នាំសិក្សា --</option>
                    {academicYears.map((y) => (
                      <option key={y.id} value={y.id}>{y.name} {y.isCurrent ? '(បច្ចុប្បន្ន)' : ''}</option>
                    ))}
                  </select>
                </div>

                <div>
                  <label className="block text-xs font-medium text-gray-700 mb-1">ថ្នាក់រៀន</label>
                  <select
                    value={classId || ''}
                    onChange={(e) => setClassId(e.target.value ? Number(e.target.value) : undefined)}
                    disabled={!academicYearId}
                    className="w-full px-2.5 py-1.5 border border-gray-300 rounded-lg text-sm disabled:bg-gray-100"
                  >
                    <option value="">-- ជ្រើសរើសថ្នាក់ --</option>
                    {classes.map((c) => (
                      <option key={c.id} value={c.id}>{c.name} ({c.capacity} នាក់)</option>
                    ))}
                  </select>
                </div>
              </div>
            </div>

            <div className="flex justify-end space-x-3">
              <button
                type="submit"
                disabled={isSubmitting || !file}
                className="px-5 py-2 text-sm font-medium text-white bg-emerald-600 rounded-lg hover:bg-emerald-700 disabled:opacity-50 inline-flex items-center space-x-2"
              >
                <Upload className="w-4 h-4" />
                <span>{isSubmitting ? 'កំពុងដំណើរការនាំចូល...' : 'ចាប់ផ្តើមនាំចូល'}</span>
              </button>
            </div>
          </form>

          {/* Import Result & Error Report */}
          {result && (
            <div className="space-y-4 pt-4 border-t border-gray-200">
              <h3 className="text-sm font-bold text-gray-800">របាយការណ៍លទ្ធផលនាំចូល</h3>
              
              <div className="grid grid-cols-3 gap-3">
                <div className="p-3 bg-blue-50 border border-blue-200 rounded-lg text-center">
                  <div className="text-2xl font-bold text-blue-700">{result.totalRows}</div>
                  <div className="text-xs text-blue-600 mt-1">ជួរសរុប</div>
                </div>
                <div className="p-3 bg-emerald-50 border border-emerald-200 rounded-lg text-center">
                  <div className="text-2xl font-bold text-emerald-700">{result.importedCount}</div>
                  <div className="text-xs text-emerald-600 mt-1">ជោគជ័យ (នាក់)</div>
                </div>
                <div className="p-3 bg-red-50 border border-red-200 rounded-lg text-center">
                  <div className="text-2xl font-bold text-red-700">{result.skippedCount}</div>
                  <div className="text-xs text-red-600 mt-1">រំលង/បរាជ័យ (ជួរ)</div>
                </div>
              </div>

              {/* Error Detail Report List */}
              {result.errors.length > 0 && (
                <div className="space-y-2">
                  <div className="flex items-center space-x-1 text-sm font-semibold text-red-700">
                    <AlertTriangle className="w-4 h-4" />
                    <span>បញ្ជីកំហុសដែលបានរកឃើញ ({result.errors.length} កំហុស)៖</span>
                  </div>
                  <div className="max-h-56 overflow-y-auto p-3 bg-red-50 border border-red-200 rounded-lg space-y-1.5 text-xs text-red-800 font-mono">
                    {result.errors.map((err, idx) => (
                      <div key={idx} className="flex items-start space-x-2 py-0.5 border-b border-red-100 last:border-0">
                        <span className="font-bold text-red-600">•</span>
                        <span>{err}</span>
                      </div>
                    ))}
                  </div>
                </div>
              )}

              {result.errors.length === 0 && result.importedCount > 0 && (
                <div className="p-3 bg-emerald-50 border border-emerald-200 rounded-lg flex items-center space-x-2 text-emerald-800 text-sm">
                  <CheckCircle2 className="w-5 h-5 text-emerald-600" />
                  <span>ទិន្នន័យសិស្សទាំងអស់ត្រូវបាននាំចូលដោយជោគជ័យ ១០០%!</span>
                </div>
              )}
            </div>
          )}
        </div>

        {/* Footer */}
        <div className="flex justify-end px-6 py-4 border-t border-gray-200 bg-gray-50 rounded-b-xl">
          <button
            type="button"
            onClick={onClose}
            className="px-5 py-2 text-sm font-medium text-gray-700 bg-white border border-gray-300 rounded-lg hover:bg-gray-100"
          >
            បិទផ្ទាំង
          </button>
        </div>
      </div>
    </div>
  );
};
