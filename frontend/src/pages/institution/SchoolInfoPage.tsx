import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { institutionApi } from '../../api/institution';
import { UpdateSchoolInfoRequest } from '../../types';
import {
  Building2,
  Save,
  Upload,
  CheckCircle2,
  AlertCircle,
  FileCheck,
  PenTool,
  Image as ImageIcon,
} from 'lucide-react';

export const SchoolInfoPage: React.FC = () => {
  const queryClient = useQueryClient();
  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const { data: schoolInfo, isLoading, isError } = useQuery({
    queryKey: ['school-info'],
    queryFn: institutionApi.getSchoolInfo,
  });

  const [formData, setFormData] = useState<UpdateSchoolInfoRequest>({
    nameKm: '',
    nameEn: '',
    address: '',
    phone: '',
    email: '',
    directorName: '',
  });

  // Sync form data when fetched
  React.useEffect(() => {
    if (schoolInfo) {
      setFormData({
        nameKm: schoolInfo.nameKm || '',
        nameEn: schoolInfo.nameEn || '',
        address: schoolInfo.address || '',
        phone: schoolInfo.phone || '',
        email: schoolInfo.email || '',
        directorName: schoolInfo.directorName || '',
      });
    }
  }, [schoolInfo]);

  const updateMutation = useMutation({
    mutationFn: institutionApi.updateSchoolInfo,
    onSuccess: (data) => {
      queryClient.setQueryData(['school-info'], data);
      setSuccessMessage('បានកែប្រែព័ត៌មានសាលារៀនដោយជោគជ័យ!');
      setErrorMessage(null);
      setTimeout(() => setSuccessMessage(null), 4000);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.messageKh || 'មានបញ្ហាក្នុងការកែប្រែព័ត៌មានសាលា');
      setSuccessMessage(null);
    },
  });

  const uploadLogoMutation = useMutation({
    mutationFn: institutionApi.uploadLogo,
    onSuccess: (data) => {
      queryClient.setQueryData(['school-info'], data);
      setSuccessMessage('បានផ្លាស់ប្តូររូបសញ្ញាសាលា (Logo) ជោគជ័យ!');
      setTimeout(() => setSuccessMessage(null), 4000);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.messageKh || 'មិនអាច Upload រូបសញ្ញាបានឡើយ');
    },
  });

  const uploadStampMutation = useMutation({
    mutationFn: institutionApi.uploadStamp,
    onSuccess: (data) => {
      queryClient.setQueryData(['school-info'], data);
      setSuccessMessage('បានផ្លាស់ប្តូររូបត្រាសាលា (Stamp) ជោគជ័យ!');
      setTimeout(() => setSuccessMessage(null), 4000);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.messageKh || 'មិនអាច Upload រូបត្រាបានឡើយ');
    },
  });

  const uploadSignatureMutation = useMutation({
    mutationFn: institutionApi.uploadSignature,
    onSuccess: (data) => {
      queryClient.setQueryData(['school-info'], data);
      setSuccessMessage('បានផ្លាស់ប្តូរហត្ថលេខានាយកសាលាជោគជ័យ!');
      setTimeout(() => setSuccessMessage(null), 4000);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.messageKh || 'មិនអាច Upload ហត្ថលេខាបានឡើយ');
    },
  });

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!formData.nameKm.trim()) {
      setErrorMessage('សូមបញ្ចូលឈ្មោះសាលារៀនជាភាសាខ្មែរ');
      return;
    }
    updateMutation.mutate(formData);
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>, type: 'logo' | 'stamp' | 'signature') => {
    const file = e.target.files?.[0];
    if (!file) return;

    if (type === 'logo') uploadLogoMutation.mutate(file);
    if (type === 'stamp') uploadStampMutation.mutate(file);
    if (type === 'signature') uploadSignatureMutation.mutate(file);
  };

  if (isLoading) {
    return (
      <div className="flex h-64 items-center justify-center">
        <div className="h-8 w-8 animate-spin rounded-full border-4 border-indigo-600 border-t-transparent" />
      </div>
    );
  }

  if (isError) {
    return (
      <div className="rounded-xl border border-rose-200 bg-rose-50 p-6 text-center text-rose-700">
        <AlertCircle className="mx-auto mb-2 h-8 w-8" />
        <p className="font-medium">មិនអាចទាញយកព័ត៌មានសាលារៀនបានឡើយ</p>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Title Header */}
      <div className="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="flex items-center gap-2 text-2xl font-bold text-slate-800">
            <Building2 className="h-7 w-7 text-indigo-600" />
            ព័ត៌មានទូទៅនៃសាលារៀន (School Information)
          </h1>
          <p className="text-sm text-slate-500">
            កំណត់ និងគ្រប់គ្រងព័ត៌មានស្នូល រូបសញ្ញាសាលា ត្រាផ្លូវការ និងហត្ថលេខានាយក
          </p>
        </div>
      </div>

      {/* Notifications */}
      {successMessage && (
        <div className="flex items-center gap-2 rounded-lg border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-800 animate-fadeIn">
          <CheckCircle2 className="h-5 w-5 text-emerald-600 shrink-0" />
          <span>{successMessage}</span>
        </div>
      )}
      {errorMessage && (
        <div className="flex items-center gap-2 rounded-lg border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-800 animate-fadeIn">
          <AlertCircle className="h-5 w-5 text-rose-600 shrink-0" />
          <span>{errorMessage}</span>
        </div>
      )}

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
        {/* Left Column: Form Details */}
        <div className="lg:col-span-2">
          <form onSubmit={handleSubmit} className="rounded-xl border border-slate-200 bg-white p-6 shadow-xs">
            <h2 className="mb-4 text-lg font-semibold text-slate-800 border-b border-slate-100 pb-2">
              ព័ត៌មានទូទៅ (General Details)
            </h2>

            <div className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">
                  ឈ្មោះសាលារៀន (ភាសាខ្មែរ) <span className="text-rose-500">*</span>
                </label>
                <input
                  type="text"
                  name="nameKm"
                  value={formData.nameKm}
                  onChange={handleInputChange}
                  required
                  placeholder="ឧ. សាលារៀន ជំនាន់ថ្មី"
                  className="w-full rounded-lg border border-slate-300 px-3.5 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">
                  ឈ្មោះសាលារៀន (ភាសាអង់គ្លេស)
                </label>
                <input
                  type="text"
                  name="nameEn"
                  value={formData.nameEn || ''}
                  onChange={handleInputChange}
                  placeholder="e.g. New Generation School"
                  className="w-full rounded-lg border border-slate-300 px-3.5 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
                />
              </div>

              <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">
                    លេខទូរស័ព្ទទំនាក់ទំនង
                  </label>
                  <input
                    type="text"
                    name="phone"
                    value={formData.phone || ''}
                    onChange={handleInputChange}
                    placeholder="ឧ. 012 345 678"
                    className="w-full rounded-lg border border-slate-300 px-3.5 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
                  />
                </div>

                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">
                    អ៊ីមែលផ្លូវការ
                  </label>
                  <input
                    type="email"
                    name="email"
                    value={formData.email || ''}
                    onChange={handleInputChange}
                    placeholder="info@school.edu.kh"
                    className="w-full rounded-lg border border-slate-300 px-3.5 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
                  />
                </div>
              </div>

              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">
                  ឈ្មោះនាយកសាលា / ប្រធានស្ថាប័ន
                </label>
                <input
                  type="text"
                  name="directorName"
                  value={formData.directorName || ''}
                  onChange={handleInputChange}
                  placeholder="ឧ. ឯកឧត្តម បណ្ឌិត នាយកសាលា"
                  className="w-full rounded-lg border border-slate-300 px-3.5 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">
                  អាសយដ្ឋាន
                </label>
                <textarea
                  name="address"
                  rows={3}
                  value={formData.address || ''}
                  onChange={handleInputChange}
                  placeholder="រាជធានីភ្នំពេញ ព្រះរាជាណាចក្រកម្ពុជា"
                  className="w-full rounded-lg border border-slate-300 px-3.5 py-2 text-sm text-slate-800 focus:border-indigo-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-100"
                />
              </div>
            </div>

            <div className="mt-6 flex justify-end">
              <button
                type="submit"
                disabled={updateMutation.isPending}
                className="flex items-center gap-2 rounded-lg bg-indigo-600 px-5 py-2.5 text-sm font-medium text-white shadow-xs hover:bg-indigo-700 focus:outline-hidden focus:ring-2 focus:ring-indigo-500 focus:ring-offset-2 disabled:opacity-50"
              >
                <Save className="h-4 w-4" />
                {updateMutation.isPending ? 'កំពុងរក្សាទុក...' : 'រក្សាទុកការកែប្រែ'}
              </button>
            </div>
          </form>
        </div>

        {/* Right Column: Logo, Stamp, Signature Uploads */}
        <div className="space-y-6">
          {/* Logo Card */}
          <div className="rounded-xl border border-slate-200 bg-white p-5 shadow-xs">
            <h3 className="flex items-center gap-2 text-base font-semibold text-slate-800">
              <ImageIcon className="h-5 w-5 text-indigo-600" />
              រូបសញ្ញាសាលា (School Logo)
            </h3>
            <p className="mt-1 text-xs text-slate-500">
              សម្រាប់បង្ហាញលើក្បាលទំព័រ កាតសិស្ស និងលិខិតផ្លូវការ
            </p>

            <div className="mt-4 flex flex-col items-center justify-center rounded-lg border-2 border-dashed border-slate-200 bg-slate-50 p-4">
              {schoolInfo?.logo ? (
                <img
                  src={schoolInfo.logo}
                  alt="School Logo"
                  className="h-28 w-28 object-contain rounded-md"
                />
              ) : (
                <div className="flex h-28 w-28 items-center justify-center rounded-md bg-slate-200 text-slate-400">
                  <ImageIcon className="h-12 w-12" />
                </div>
              )}

              <label className="mt-4 inline-flex cursor-pointer items-center gap-2 rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-xs font-medium text-slate-700 shadow-xs hover:bg-slate-50">
                <Upload className="h-3.5 w-3.5 text-slate-500" />
                <span>{uploadLogoMutation.isPending ? 'កំពុង Upload...' : 'ជ្រើសរើសរូបសញ្ញា'}</span>
                <input
                  type="file"
                  accept="image/*"
                  onChange={(e) => handleFileChange(e, 'logo')}
                  className="hidden"
                />
              </label>
            </div>
          </div>

          {/* Official Stamp Card */}
          <div className="rounded-xl border border-slate-200 bg-white p-5 shadow-xs">
            <h3 className="flex items-center gap-2 text-base font-semibold text-slate-800">
              <FileCheck className="h-5 w-5 text-indigo-600" />
              រូបត្រាសាលា (Official Stamp)
            </h3>
            <p className="mt-1 text-xs text-slate-500">
              សម្រាប់បោះត្រាលើវិញ្ញាបនបត្រ បង្កាន់ដៃ និងសៀវភៅតាមដាន
            </p>

            <div className="mt-4 flex flex-col items-center justify-center rounded-lg border-2 border-dashed border-slate-200 bg-slate-50 p-4">
              {schoolInfo?.stampImage ? (
                <img
                  src={schoolInfo.stampImage}
                  alt="Official Stamp"
                  className="h-28 w-28 object-contain rounded-md"
                />
              ) : (
                <div className="flex h-28 w-28 items-center justify-center rounded-md bg-slate-200 text-slate-400">
                  <FileCheck className="h-12 w-12" />
                </div>
              )}

              <label className="mt-4 inline-flex cursor-pointer items-center gap-2 rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-xs font-medium text-slate-700 shadow-xs hover:bg-slate-50">
                <Upload className="h-3.5 w-3.5 text-slate-500" />
                <span>{uploadStampMutation.isPending ? 'កំពុង Upload...' : 'ជ្រើសរើសរូបត្រា'}</span>
                <input
                  type="file"
                  accept="image/*"
                  onChange={(e) => handleFileChange(e, 'stamp')}
                  className="hidden"
                />
              </label>
            </div>
          </div>

          {/* Director Signature Card */}
          <div className="rounded-xl border border-slate-200 bg-white p-5 shadow-xs">
            <h3 className="flex items-center gap-2 text-base font-semibold text-slate-800">
              <PenTool className="h-5 w-5 text-indigo-600" />
              ហត្ថលេខានាយក (Signature)
            </h3>
            <p className="mt-1 text-xs text-slate-500">
              សម្រាប់ចុះហត្ថលេខាលើឯកសារឌីជីថល និងវិញ្ញាបនបត្រ
            </p>

            <div className="mt-4 flex flex-col items-center justify-center rounded-lg border-2 border-dashed border-slate-200 bg-slate-50 p-4">
              {schoolInfo?.signatureImage ? (
                <img
                  src={schoolInfo.signatureImage}
                  alt="Director Signature"
                  className="h-24 w-36 object-contain rounded-md"
                />
              ) : (
                <div className="flex h-24 w-36 items-center justify-center rounded-md bg-slate-200 text-slate-400">
                  <PenTool className="h-10 w-10" />
                </div>
              )}

              <label className="mt-4 inline-flex cursor-pointer items-center gap-2 rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-xs font-medium text-slate-700 shadow-xs hover:bg-slate-50">
                <Upload className="h-3.5 w-3.5 text-slate-500" />
                <span>{uploadSignatureMutation.isPending ? 'កំពុង Upload...' : 'ជ្រើសរើសហត្ថលេខា'}</span>
                <input
                  type="file"
                  accept="image/*"
                  onChange={(e) => handleFileChange(e, 'signature')}
                  className="hidden"
                />
              </label>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
