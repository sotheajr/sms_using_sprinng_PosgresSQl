import React, { useState } from 'react';
import { AcademicYearDto, CopyClassesRequest, CopyClassesResultDto } from '../../types';
import { classroomApi } from '../../api/classroom';
import { X, Copy, AlertCircle, CheckCircle2 } from 'lucide-react';

interface CopyClassesModalProps {
  isOpen: boolean;
  onClose: () => void;
  academicYears: AcademicYearDto[];
  onSuccess: () => void;
}

export const CopyClassesModal: React.FC<CopyClassesModalProps> = ({
  isOpen,
  onClose,
  academicYears,
  onSuccess,
}) => {
  const currentYear = academicYears.find((y) => y.isCurrent === 1);
  const otherYears = academicYears.filter((y) => y.isCurrent !== 1);

  const [sourceYearId, setSourceYearId] = useState<number | ''>(otherYears[0]?.id || '');
  const [targetYearId, setTargetYearId] = useState<number | ''>(
    currentYear?.id || academicYears[0]?.id || ''
  );
  const [copyRooms, setCopyRooms] = useState(true);
  const [copyTeachers, setCopyTeachers] = useState(true);

  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [result, setResult] = useState<CopyClassesResultDto | null>(null);

  if (!isOpen) return null;

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setResult(null);

    if (!sourceYearId) {
      setError('សូមជ្រើសរើសឆ្នាំសិក្សាប្រភព');
      return;
    }
    if (!targetYearId) {
      setError('សូមជ្រើសរើសឆ្នាំសិក្សាគោលដៅ');
      return;
    }
    if (sourceYearId === targetYearId) {
      setError('ឆ្នាំសិក្សាប្រភព និងឆ្នាំសិក្សាគោលដៅមិនអាចដូចគ្នាបានឡើយ');
      return;
    }

    setIsLoading(true);
    try {
      const payload: CopyClassesRequest = {
        sourceAcademicYearId: Number(sourceYearId),
        targetAcademicYearId: Number(targetYearId),
        copyRooms,
        copyTeachers,
      };
      const res = await classroomApi.copyClassesFromPreviousYear(payload);
      setResult(res);
      onSuccess();
    } catch (err: any) {
      const msg = err.response?.data?.messageKh || err.message || 'មានបញ្ហាក្នុងការចម្លងថ្នាក់រៀន';
      setError(msg);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center overflow-y-auto bg-black bg-opacity-50 p-4">
      <div className="relative w-full max-w-lg rounded-2xl bg-white shadow-2xl">
        {/* Header */}
        <div className="flex items-center justify-between border-b border-gray-100 px-6 py-4">
          <div className="flex items-center space-x-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-indigo-50 text-indigo-600">
              <Copy className="h-5 w-5" />
            </div>
            <div>
              <h2 className="text-lg font-bold text-gray-800">ចម្លងថ្នាក់ពីឆ្នាំសិក្សាមុន</h2>
              <p className="text-xs text-gray-500">បង្កើតថ្នាក់រៀនឡើងវិញដោយស្វ័យប្រវត្តិពីឆ្នាំចាស់</p>
            </div>
          </div>
          <button
            onClick={onClose}
            className="rounded-lg p-1.5 text-gray-400 hover:bg-gray-100 hover:text-gray-600"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        {/* Content */}
        <form onSubmit={handleSubmit} className="p-6">
          {error && (
            <div className="mb-4 flex items-center space-x-2 rounded-xl border border-red-200 bg-red-50 p-3 text-sm text-red-600">
              <AlertCircle className="h-4 w-4 shrink-0" />
              <span>{error}</span>
            </div>
          )}

          {result ? (
            <div className="space-y-4">
              <div className="rounded-xl border border-emerald-200 bg-emerald-50 p-4 text-emerald-800">
                <div className="flex items-center space-x-2 font-bold text-emerald-900">
                  <CheckCircle2 className="h-5 w-5 text-emerald-600" />
                  <span>ការចម្លងថ្នាក់ត្រូវបានបញ្ចប់ដោយជោគជ័យ!</span>
                </div>
                <div className="mt-3 grid grid-cols-3 gap-2 text-center text-xs">
                  <div className="rounded-lg bg-white p-2 shadow-xs">
                    <div className="text-lg font-bold text-emerald-600">{result.copiedClassesCount}</div>
                    <div className="text-gray-500">ថ្នាក់បានចម្លង</div>
                  </div>
                  <div className="rounded-lg bg-white p-2 shadow-xs">
                    <div className="text-lg font-bold text-amber-600">{result.skippedClassesCount}</div>
                    <div className="text-gray-500">ថ្នាក់រំលង (មានរួច)</div>
                  </div>
                  <div className="rounded-lg bg-white p-2 shadow-xs">
                    <div className="text-lg font-bold text-indigo-600">
                      {result.copiedSubjectAssignmentsCount}
                    </div>
                    <div className="text-gray-500">មុខវិជ្ជាបានចាត់ចែង</div>
                  </div>
                </div>
              </div>

              {result.details && result.details.length > 0 && (
                <div className="max-h-36 overflow-y-auto rounded-xl border border-gray-100 bg-gray-50 p-3 text-xs text-gray-600">
                  <div className="font-semibold mb-1 text-gray-700">កំណត់សម្គាល់បន្ថែម៖</div>
                  <ul className="list-disc pl-4 space-y-0.5">
                    {result.details.map((d, idx) => (
                      <li key={idx}>{d}</li>
                    ))}
                  </ul>
                </div>
              )}

              <div className="mt-6 flex justify-end">
                <button
                  type="button"
                  onClick={onClose}
                  className="rounded-xl bg-indigo-600 px-5 py-2 text-sm font-medium text-white hover:bg-indigo-700"
                >
                  បិទផ្ទាំង
                </button>
              </div>
            </div>
          ) : (
            <div className="space-y-4">
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="mb-1 block text-sm font-semibold text-gray-700">
                    ឆ្នាំសិក្សាប្រភព (ពី) <span className="text-red-500">*</span>
                  </label>
                  <select
                    value={sourceYearId}
                    onChange={(e) => setSourceYearId(e.target.value ? Number(e.target.value) : '')}
                    className="w-full rounded-xl border border-gray-200 px-3.5 py-2 text-sm focus:border-indigo-500 focus:outline-none"
                    required
                  >
                    <option value="">-- ជ្រើសរើសឆ្នាំប្រភព --</option>
                    {academicYears.map((y) => (
                      <option key={y.id} value={y.id}>
                        {y.name} {y.isCurrent === 1 ? '(បច្ចុប្បន្ន)' : ''}
                      </option>
                    ))}
                  </select>
                </div>

                <div>
                  <label className="mb-1 block text-sm font-semibold text-gray-700">
                    ឆ្នាំសិក្សាគោលដៅ (ទៅ) <span className="text-red-500">*</span>
                  </label>
                  <select
                    value={targetYearId}
                    onChange={(e) => setTargetYearId(e.target.value ? Number(e.target.value) : '')}
                    className="w-full rounded-xl border border-gray-200 px-3.5 py-2 text-sm focus:border-indigo-500 focus:outline-none"
                    required
                  >
                    <option value="">-- ជ្រើសរើសឆ្នាំគោលដៅ --</option>
                    {academicYears.map((y) => (
                      <option key={y.id} value={y.id}>
                        {y.name} {y.isCurrent === 1 ? '(បច្ចុប្បន្ន)' : ''}
                      </option>
                    ))}
                  </select>
                </div>
              </div>

              <div className="rounded-xl border border-gray-100 bg-gray-50 p-4 space-y-3">
                <div className="text-xs font-semibold uppercase tracking-wider text-gray-500">
                  ជម្រើសនៃការចម្លង
                </div>

                <label className="flex cursor-pointer items-center space-x-2 text-sm text-gray-700">
                  <input
                    type="checkbox"
                    checked={copyRooms}
                    onChange={(e) => setCopyRooms(e.target.checked)}
                    className="h-4 w-4 rounded border-gray-300 text-indigo-600 focus:ring-indigo-500"
                  />
                  <span>ចម្លងបន្ទប់រៀន (ប្រព័ន្ធនឹងរំលងបន្ទប់ដែលជាន់វេនសិក្សា)</span>
                </label>

                <label className="flex cursor-pointer items-center space-x-2 text-sm text-gray-700">
                  <input
                    type="checkbox"
                    checked={copyTeachers}
                    onChange={(e) => setCopyTeachers(e.target.checked)}
                    className="h-4 w-4 rounded border-gray-300 text-indigo-600 focus:ring-indigo-500"
                  />
                  <span>ចម្លងគ្រូបន្ទុកថ្នាក់ និងគ្រូបង្រៀនមុខវិជ្ជា</span>
                </label>
              </div>

              <div className="mt-6 flex items-center justify-end space-x-3 border-t border-gray-100 pt-4">
                <button
                  type="button"
                  onClick={onClose}
                  disabled={isLoading}
                  className="rounded-xl border border-gray-200 px-4 py-2 text-sm font-medium text-gray-600 hover:bg-gray-50"
                >
                  បោះបង់
                </button>
                <button
                  type="submit"
                  disabled={isLoading}
                  className="flex items-center space-x-2 rounded-xl bg-indigo-600 px-5 py-2 text-sm font-medium text-white shadow-sm hover:bg-indigo-700 disabled:opacity-50"
                >
                  {isLoading && (
                    <div className="h-4 w-4 animate-spin rounded-full border-2 border-white border-t-transparent" />
                  )}
                  <span>ចាប់ផ្តើមចម្លងថ្នាក់</span>
                </button>
              </div>
            </div>
          )}
        </form>
      </div>
    </div>
  );
};
