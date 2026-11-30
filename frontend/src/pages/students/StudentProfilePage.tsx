import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { studentsApi } from '../../api/students';
import { StudentModal } from './StudentModal';
import { EnrollmentModal } from './EnrollmentModal';
import { TransferModal } from './TransferModal';
import { IdCardBatchPrintModal } from './IdCardBatchPrintModal';
import QRCode from 'qrcode';
import {
  ArrowLeft,
  User,
  Users,
  GraduationCap,
  CreditCard,
  Edit2,
  Calendar,
  MapPin,
  Phone,
  Briefcase,
  Clock,
  ArrowRightLeft,
  Printer,
  CheckCircle2,
  AlertCircle,
} from 'lucide-react';

export const StudentProfilePage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const studentId = Number(id);

  const [isEditModalOpen, setIsEditModalOpen] = useState(false);
  const [isEnrollModalOpen, setIsEnrollModalOpen] = useState(false);
  const [isTransferModalOpen, setIsTransferModalOpen] = useState(false);
  const [isPrintModalOpen, setIsPrintModalOpen] = useState(false);
  const [cardQrUrl, setCardQrUrl] = useState<string>('');

  const {
    data: detail,
    isLoading,
    isError,
    refetch,
  } = useQuery({
    queryKey: ['studentDetail', studentId],
    queryFn: () => studentsApi.getStudentDetail(studentId),
    enabled: !isNaN(studentId),
  });

  const updateMutation = useMutation({
    mutationFn: (data: any) => studentsApi.updateStudent(studentId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['studentDetail', studentId] });
      queryClient.invalidateQueries({ queryKey: ['students'] });
      setIsEditModalOpen(false);
    },
  });

  useEffect(() => {
    if (detail?.student?.code) {
      QRCode.toDataURL(detail.student.code, { width: 120, margin: 1 })
        .then(setCardQrUrl)
        .catch(console.error);
    }
  }, [detail]);

  if (isLoading) {
    return (
      <div className="flex items-center justify-center min-h-[60vh] text-gray-500">
        <div className="text-center space-y-2">
          <div className="w-8 h-8 border-4 border-indigo-600 border-t-transparent rounded-full animate-spin mx-auto" />
          <p>កំពុងទាញយកព័ត៌មានលម្អិតរបស់សិស្ស...</p>
        </div>
      </div>
    );
  }

  if (isError || !detail) {
    return (
      <div className="p-6 max-w-4xl mx-auto">
        <div className="bg-red-50 border border-red-200 rounded-xl p-6 text-center">
          <AlertCircle className="w-12 h-12 text-red-500 mx-auto mb-2" />
          <h3 className="text-lg font-bold text-red-800">រកមិនឃើញព័ត៌មានសិស្សឡើយ</h3>
          <p className="text-sm text-red-600 mt-1">សិស្សនេះប្រហែលជាត្រូវបានលុប ឬមិនមានក្នុងប្រព័ន្ធ</p>
          <button
            onClick={() => navigate('/school-admin/students')}
            className="mt-4 px-4 py-2 bg-red-600 text-white rounded-lg text-sm font-medium hover:bg-red-700"
          >
            ត្រឡប់ទៅបញ្ជីសិស្ស
          </button>
        </div>
      </div>
    );
  }

  const { student, guardians, enrollmentHistory, activeIdCard } = detail;

  const formatDate = (dateStr?: string) => {
    if (!dateStr) return 'មិនទាន់កំណត់';
    try {
      const [y, m, d] = dateStr.split('-');
      return `${d}/${m}/${y}`;
    } catch {
      return dateStr;
    }
  };

  const getStatusBadge = (status: string) => {
    switch (status) {
      case 'ACTIVE':
        return (
          <span className="px-3 py-1 text-xs font-semibold rounded-full bg-emerald-100 text-emerald-800 border border-emerald-200">
            កំពុងសិក្សា (ACTIVE)
          </span>
        );
      case 'TRANSFERRED':
        return (
          <span className="px-3 py-1 text-xs font-semibold rounded-full bg-amber-100 text-amber-800 border border-amber-200">
            បានផ្ទេរចេញ (TRANSFERRED)
          </span>
        );
      case 'GRADUATED':
        return (
          <span className="px-3 py-1 text-xs font-semibold rounded-full bg-blue-100 text-blue-800 border border-blue-200">
            បានបញ្ចប់ការសិក្សា (GRADUATED)
          </span>
        );
      case 'DROPPED':
        return (
          <span className="px-3 py-1 text-xs font-semibold rounded-full bg-red-100 text-red-800 border border-red-200">
            បោះបង់ការសិក្សា (DROPPED)
          </span>
        );
      default:
        return (
          <span className="px-3 py-1 text-xs font-semibold rounded-full bg-gray-100 text-gray-800">
            {status}
          </span>
        );
    }
  };

  return (
    <div className="space-y-6 pb-12">
      {/* Top Navigation */}
      <div className="flex items-center justify-between">
        <button
          onClick={() => navigate('/school-admin/students')}
          className="inline-flex items-center space-x-2 text-sm font-medium text-gray-600 hover:text-indigo-600 transition-colors"
        >
          <ArrowLeft className="w-4 h-4" />
          <span>ត្រឡប់ទៅបញ្ជីសិស្សានុសិស្ស</span>
        </button>

        <div className="flex items-center space-x-2">
          <button
            onClick={() => setIsEditModalOpen(true)}
            className="inline-flex items-center space-x-1.5 px-3 py-1.5 bg-white border border-gray-300 rounded-lg text-sm font-medium text-gray-700 hover:bg-gray-50 shadow-sm"
          >
            <Edit2 className="w-4 h-4 text-gray-500" />
            <span>កែប្រែព័ត៌មាន</span>
          </button>

          {student.currentClassId ? (
            <button
              onClick={() => setIsTransferModalOpen(true)}
              className="inline-flex items-center space-x-1.5 px-3 py-1.5 bg-amber-600 text-white rounded-lg text-sm font-medium hover:bg-amber-700 shadow-sm"
            >
              <ArrowRightLeft className="w-4 h-4" />
              <span>ផ្ទេរថ្នាក់</span>
            </button>
          ) : (
            <button
              onClick={() => setIsEnrollModalOpen(true)}
              className="inline-flex items-center space-x-1.5 px-3 py-1.5 bg-indigo-600 text-white rounded-lg text-sm font-medium hover:bg-indigo-700 shadow-sm"
            >
              <GraduationCap className="w-4 h-4" />
              <span>ចុះឈ្មោះចូលថ្នាក់</span>
            </button>
          )}

          {student.currentClassId && (
            <button
              onClick={() => setIsPrintModalOpen(true)}
              className="inline-flex items-center space-x-1.5 px-3 py-1.5 bg-emerald-600 text-white rounded-lg text-sm font-medium hover:bg-emerald-700 shadow-sm"
            >
              <Printer className="w-4 h-4" />
              <span>បោះពុម្ពកាត</span>
            </button>
          )}
        </div>
      </div>

      {/* Main Student Header Card */}
      <div className="bg-white rounded-2xl shadow-sm border border-gray-200 p-6">
        <div className="flex flex-col md:flex-row items-start md:items-center justify-between gap-6">
          <div className="flex items-center space-x-5">
            {student.photo ? (
              <img
                src={student.photo}
                alt={student.nameKm}
                className="w-24 h-28 object-cover rounded-xl border-2 border-indigo-200 shadow"
              />
            ) : (
              <div className="w-24 h-28 rounded-xl bg-indigo-50 border-2 border-indigo-100 flex flex-col items-center justify-center text-indigo-400">
                <User className="w-12 h-12" />
                <span className="text-[10px] text-indigo-400 mt-1">គ្មានរូបថត</span>
              </div>
            )}

            <div className="space-y-1">
              <div className="flex items-center space-x-3">
                <h1 className="text-2xl font-bold text-gray-900">{student.nameKm}</h1>
                {getStatusBadge(student.status)}
              </div>
              {student.nameEn && (
                <p className="text-base text-gray-500 font-semibold">{student.nameEn}</p>
              )}
              <div className="flex flex-wrap items-center gap-3 text-sm text-gray-600 pt-1">
                <span className="font-mono bg-gray-100 px-2.5 py-0.5 rounded-md font-bold text-indigo-700">
                  {student.code}
                </span>
                <span>•</span>
                <span>ភេទ៖ <b>{student.gender === 'MALE' ? 'ប្រុស' : 'ស្រី'}</b></span>
                <span>•</span>
                <span>ថ្ងៃកំណើត៖ <b>{formatDate(student.dob)}</b></span>
                <span>•</span>
                <span>
                  ថ្នាក់បច្ចុប្បន្ន៖{' '}
                  <b className="text-indigo-600">
                    {student.currentClassName || 'មិនទាន់បានចុះឈ្មោះ'}
                  </b>
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Grid: Details & Guardians */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Col 1 & 2: Personal Details & Enrollment History */}
        <div className="lg:col-span-2 space-y-6">
          {/* Personal Info Card */}
          <div className="bg-white rounded-2xl shadow-sm border border-gray-200 p-6">
            <h3 className="text-base font-bold text-gray-800 mb-4 flex items-center space-x-2">
              <User className="w-5 h-5 text-indigo-600" />
              <span>ព័ត៌មានលម្អិតផ្ទាល់ខ្លួន</span>
            </h3>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4 text-sm">
              <div className="p-3 bg-gray-50 rounded-xl space-y-1">
                <span className="text-xs text-gray-500">ទីកន្លែងកំណើត</span>
                <p className="font-medium text-gray-800">{student.pob || 'មិនទាន់កំណត់'}</p>
              </div>

              <div className="p-3 bg-gray-50 rounded-xl space-y-1">
                <span className="text-xs text-gray-500">សញ្ជាតិ</span>
                <p className="font-medium text-gray-800">{student.nationality || 'ខ្មែរ'}</p>
              </div>

              <div className="p-3 bg-gray-50 rounded-xl space-y-1">
                <span className="text-xs text-gray-500">សាខាសិក្សា</span>
                <p className="font-medium text-gray-800">{student.branchName || 'ទីស្នាក់ការកណ្តាល'}</p>
              </div>

              <div className="p-3 bg-gray-50 rounded-xl space-y-1">
                <span className="text-xs text-gray-500">កាលបរិច្ឆេទបង្កើតក្នុងប្រព័ន្ធ</span>
                <p className="font-medium text-gray-800">{formatDate(student.createdAt?.split('T')[0])}</p>
              </div>

              <div className="md:col-span-2 p-3 bg-gray-50 rounded-xl space-y-1">
                <span className="text-xs text-gray-500">អាសយដ្ឋានបច្ចុប្បន្ន</span>
                <p className="font-medium text-gray-800">{student.address || 'មិនទាន់កំណត់'}</p>
              </div>
            </div>
          </div>

          {/* Enrollment History Timeline Card */}
          <div className="bg-white rounded-2xl shadow-sm border border-gray-200 p-6">
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-base font-bold text-gray-800 flex items-center space-x-2">
                <GraduationCap className="w-5 h-5 text-indigo-600" />
                <span>ប្រវត្តិចុះឈ្មោះចូលរៀន (Enrollment History)</span>
              </h3>
              <button
                onClick={() => setIsEnrollModalOpen(true)}
                className="text-xs text-indigo-600 hover:text-indigo-800 font-semibold inline-flex items-center space-x-1"
              >
                <span>+ ចុះឈ្មោះឆ្នាំសិក្សាថ្មី</span>
              </button>
            </div>

            {enrollmentHistory.length === 0 ? (
              <div className="text-center py-8 text-gray-400 text-sm">
                មិនទាន់មានប្រវត្តិចុះឈ្មោះចូលរៀននៅឡើយទេ
              </div>
            ) : (
              <div className="space-y-4">
                {enrollmentHistory.map((enroll, idx) => (
                  <div
                    key={enroll.id}
                    className="p-4 border border-gray-200 rounded-xl bg-gray-50 hover:bg-indigo-50/40 transition-colors flex flex-col md:flex-row md:items-center justify-between gap-3"
                  >
                    <div className="space-y-1">
                      <div className="flex items-center space-x-2">
                        <span className="font-bold text-gray-900 text-base">{enroll.className}</span>
                        <span className="text-xs bg-indigo-100 text-indigo-800 font-semibold px-2 py-0.5 rounded-full">
                          ឆ្នាំសិក្សា {enroll.academicYearName}
                        </span>
                        {enroll.status === 'ACTIVE' && (
                          <span className="text-xs bg-emerald-100 text-emerald-800 font-semibold px-2 py-0.5 rounded-full">
                            សកម្ម (ACTIVE)
                          </span>
                        )}
                        {enroll.status === 'TRANSFERRED' && (
                          <span className="text-xs bg-amber-100 text-amber-800 font-semibold px-2 py-0.5 rounded-full">
                            បានផ្ទេរ (TRANSFERRED)
                          </span>
                        )}
                      </div>
                      <div className="text-xs text-gray-500">
                        កាលបរិច្ឆេទចុះឈ្មោះ៖ <b>{formatDate(enroll.enrolledDate)}</b>
                        {enroll.notes && <span className="ml-2 italic text-gray-600">({enroll.notes})</span>}
                      </div>
                    </div>

                    {enroll.status === 'ACTIVE' && (
                      <button
                        onClick={() => setIsTransferModalOpen(true)}
                        className="self-start md:self-center px-3 py-1.5 text-xs font-semibold text-amber-700 bg-amber-50 border border-amber-200 rounded-lg hover:bg-amber-100 inline-flex items-center space-x-1"
                      >
                        <ArrowRightLeft className="w-3.5 h-3.5" />
                        <span>ផ្ទេរចេញពីថ្នាក់នេះ</span>
                      </button>
                    )}
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>

        {/* Col 3: Guardians & ID Card Preview */}
        <div className="space-y-6">
          {/* Guardians Card */}
          <div className="bg-white rounded-2xl shadow-sm border border-gray-200 p-6">
            <h3 className="text-base font-bold text-gray-800 mb-4 flex items-center space-x-2">
              <Users className="w-5 h-5 text-indigo-600" />
              <span>ព័ត៌មានអាណាព្យាបាល ({guardians.length})</span>
            </h3>

            {guardians.length === 0 ? (
              <p className="text-sm text-gray-400">មិនទាន់មានព័ត៌មានអាណាព្យាបាល</p>
            ) : (
              <div className="space-y-3">
                {guardians.map((g) => (
                  <div
                    key={g.id}
                    className={`p-3 rounded-xl border ${
                      g.isPrimary === 1
                        ? 'border-indigo-200 bg-indigo-50/50'
                        : 'border-gray-200 bg-gray-50'
                    }`}
                  >
                    <div className="flex items-center justify-between">
                      <div className="font-semibold text-gray-900 text-sm">{g.name}</div>
                      <div className="flex items-center space-x-1">
                        <span className="text-xs px-2 py-0.5 bg-gray-200 text-gray-700 rounded-md">
                          {g.relation}
                        </span>
                        {g.isPrimary === 1 && (
                          <span className="text-[10px] font-bold px-1.5 py-0.5 bg-indigo-600 text-white rounded">
                            ចម្បង
                          </span>
                        )}
                      </div>
                    </div>

                    <div className="mt-2 space-y-1 text-xs text-gray-600">
                      {g.phone && (
                        <div className="flex items-center space-x-1.5">
                          <Phone className="w-3.5 h-3.5 text-gray-400" />
                          <span>{g.phone}</span>
                        </div>
                      )}
                      {g.occupation && (
                        <div className="flex items-center space-x-1.5">
                          <Briefcase className="w-3.5 h-3.5 text-gray-400" />
                          <span>មុខរបរ៖ {g.occupation}</span>
                        </div>
                      )}
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>

          {/* Student ID Card Preview */}
          <div className="bg-white rounded-2xl shadow-sm border border-gray-200 p-6">
            <div className="flex items-center justify-between mb-3">
              <h3 className="text-base font-bold text-gray-800 flex items-center space-x-2">
                <CreditCard className="w-5 h-5 text-indigo-600" />
                <span>កាតសិស្ស (ID Card)</span>
              </h3>
              {student.currentClassId && (
                <button
                  onClick={() => setIsPrintModalOpen(true)}
                  className="text-xs text-indigo-600 hover:text-indigo-800 font-semibold inline-flex items-center space-x-1"
                >
                  <Printer className="w-3.5 h-3.5" />
                  <span>បោះពុម្ព</span>
                </button>
              )}
            </div>

            {/* Visual Mini Card */}
            <div className="rounded-xl border border-gray-300 p-3 bg-gradient-to-br from-indigo-900 to-blue-900 text-white shadow-md relative overflow-hidden">
              <div className="flex items-center justify-between pb-2 border-b border-indigo-700/60">
                <span className="font-bold text-xs tracking-wide">កាតសិស្ស / ID CARD</span>
                <span className="text-[10px] font-mono text-indigo-200">
                  {activeIdCard?.cardNo || 'CARD-2026-XXXX'}
                </span>
              </div>

              <div className="flex items-center space-x-3 my-3">
                {student.photo ? (
                  <img
                    src={student.photo}
                    alt={student.nameKm}
                    className="w-14 h-16 object-cover rounded-md border border-white/40 shadow-sm"
                  />
                ) : (
                  <div className="w-14 h-16 rounded-md bg-white/20 border border-white/30 flex items-center justify-center text-white/60">
                    <User className="w-7 h-7" />
                  </div>
                )}

                <div className="flex-1 min-w-0">
                  <div className="font-bold text-sm truncate">{student.nameKm}</div>
                  <div className="text-[11px] text-indigo-200 truncate">{student.nameEn || ''}</div>
                  <div className="text-[10px] text-indigo-300 mt-1 font-mono font-semibold">
                    {student.code}
                  </div>
                  <div className="text-[10px] text-gray-200">
                    ថ្នាក់៖ {student.currentClassName || 'N/A'}
                  </div>
                </div>

                {cardQrUrl && (
                  <div className="flex-shrink-0">
                    <img
                      src={cardQrUrl}
                      alt="QR"
                      className="w-14 h-14 bg-white p-0.5 rounded border border-white/50"
                    />
                  </div>
                )}
              </div>

              <div className="pt-2 border-t border-indigo-700/60 flex items-center justify-between text-[9px] text-indigo-200">
                <span>សុពលភាព៖ {activeIdCard?.expiryDate ? formatDate(activeIdCard.expiryDate) : '១ ឆ្នាំ'}</span>
                <span>ការិយាល័យរដ្ឋបាល</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Modals */}
      <StudentModal
        isOpen={isEditModalOpen}
        onClose={() => setIsEditModalOpen(false)}
        student={student}
        onSubmit={async (data) => {
          await updateMutation.mutateAsync(data);
        }}
      />

      <EnrollmentModal
        isOpen={isEnrollModalOpen}
        onClose={() => setIsEnrollModalOpen(false)}
        student={student}
        onSuccess={() => {
          refetch();
          queryClient.invalidateQueries({ queryKey: ['students'] });
        }}
      />

      <TransferModal
        isOpen={isTransferModalOpen}
        onClose={() => setIsTransferModalOpen(false)}
        student={student}
        onSuccess={() => {
          refetch();
          queryClient.invalidateQueries({ queryKey: ['students'] });
        }}
      />

      <IdCardBatchPrintModal
        isOpen={isPrintModalOpen}
        onClose={() => setIsPrintModalOpen(false)}
        defaultClassId={student.currentClassId}
      />
    </div>
  );
};
