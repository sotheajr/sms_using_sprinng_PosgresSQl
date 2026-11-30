import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import { studentsApi } from '../../api/students';
import { branchesApi } from '../../api/branches';
import { classroomApi } from '../../api/classroom';
import { levelsApi } from '../../api/levels';
import { StudentDto } from '../../types';
import { StudentModal } from './StudentModal';
import { EnrollmentModal } from './EnrollmentModal';
import { TransferModal } from './TransferModal';
import { ExcelImportModal } from './ExcelImportModal';
import { IdCardBatchPrintModal } from './IdCardBatchPrintModal';
import {
  Users,
  Plus,
  Search,
  FileSpreadsheet,
  Download,
  Upload,
  Edit2,
  Trash2,
  AlertCircle,
  CheckCircle2,
  User,
  Eye,
  Phone,
  GraduationCap,
  ArrowRightLeft,
  Printer,
  ChevronLeft,
  ChevronRight,
  Filter,
} from 'lucide-react';

export const StudentListPage: React.FC = () => {
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const [keyword, setKeyword] = useState('');
  const [status, setStatus] = useState<string>('');
  const [branchId, setBranchId] = useState<number | undefined>(undefined);
  const [classId, setClassId] = useState<number | undefined>(undefined);
  const [gradeId, setGradeId] = useState<number | undefined>(undefined);
  const [page, setPage] = useState(0);
  const pageSize = 15;

  // Modals state
  const [isStudentModalOpen, setIsStudentModalOpen] = useState(false);
  const [selectedStudentForEdit, setSelectedStudentForEdit] = useState<StudentDto | null>(null);

  const [isEnrollModalOpen, setIsEnrollModalOpen] = useState(false);
  const [selectedStudentForEnroll, setSelectedStudentForEnroll] = useState<StudentDto | null>(null);

  const [isTransferModalOpen, setIsTransferModalOpen] = useState(false);
  const [selectedStudentForTransfer, setSelectedStudentForTransfer] = useState<StudentDto | null>(null);

  const [isImportModalOpen, setIsImportModalOpen] = useState(false);
  const [isPrintModalOpen, setIsPrintModalOpen] = useState(false);

  // Queries for filters
  const { data: branchesPage } = useQuery({
    queryKey: ['branches'],
    queryFn: () => branchesApi.searchBranches({ size: 100 }),
  });
  const branches = branchesPage?.content || [];

  const { data: levels = [] } = useQuery({
    queryKey: ['levels'],
    queryFn: levelsApi.getAllLevels,
  });

  const { data: classesPage } = useQuery({
    queryKey: ['classes', branchId],
    queryFn: () => classroomApi.getClasses({ branchId, size: 100 }),
  });
  const classes = classesPage?.content || [];

  // Students query
  const {
    data: pageData,
    isLoading,
    refetch,
  } = useQuery({
    queryKey: ['students', keyword, status, branchId, classId, gradeId, page, pageSize],
    queryFn: () =>
      studentsApi.searchStudents({
        keyword: keyword.trim() || undefined,
        status: status || undefined,
        branchId,
        classId,
        gradeId,
        page,
        size: pageSize,
      }),
  });

  // Create/Update Student Mutation
  const saveStudentMutation = useMutation({
    mutationFn: (data: any) => {
      if (selectedStudentForEdit) {
        return studentsApi.updateStudent(selectedStudentForEdit.id, data);
      }
      return studentsApi.createStudent(data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['students'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      setIsStudentModalOpen(false);
      setSelectedStudentForEdit(null);
    },
  });

  // Delete Student Mutation
  const deleteStudentMutation = useMutation({
    mutationFn: (id: number) => studentsApi.deleteStudent(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['students'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
    },
  });

  const handleDelete = async (student: StudentDto) => {
    if (window.confirm(`តើអ្នកពិតជាចង់លុបសិស្ស "${student.nameKm}" (${student.code}) មែនឬទេ?`)) {
      try {
        await deleteStudentMutation.mutateAsync(student.id);
      } catch (err: any) {
        alert(err.response?.data?.messageKh || 'មានបញ្ហាក្នុងការលុបសិស្ស');
      }
    }
  };

  const handleExportExcel = async () => {
    try {
      const blob = await studentsApi.exportToExcel({
        keyword: keyword.trim() || undefined,
        status: status || undefined,
        branchId,
        classId,
        gradeId,
      });
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `students_${new Date().toISOString().split('T')[0]}.xlsx`;
      document.body.appendChild(a);
      a.click();
      window.URL.revokeObjectURL(url);
      document.body.removeChild(a);
    } catch (err: any) {
      alert('បរាជ័យក្នុងការទាញយកបញ្ជី Excel');
    }
  };

  const formatDate = (dateStr?: string) => {
    if (!dateStr) return '';
    try {
      const [y, m, d] = dateStr.split('-');
      return `${d}/${m}/${y}`;
    } catch {
      return dateStr;
    }
  };

  const getStatusBadge = (s: string) => {
    switch (s) {
      case 'ACTIVE':
        return (
          <span className="px-2 py-0.5 text-xs font-semibold rounded-full bg-emerald-100 text-emerald-800">
            កំពុងសិក្សា
          </span>
        );
      case 'TRANSFERRED':
        return (
          <span className="px-2 py-0.5 text-xs font-semibold rounded-full bg-amber-100 text-amber-800">
            បានផ្ទេរ
          </span>
        );
      case 'GRADUATED':
        return (
          <span className="px-2 py-0.5 text-xs font-semibold rounded-full bg-blue-100 text-blue-800">
            បញ្ចប់ការសិក្សា
          </span>
        );
      case 'DROPPED':
        return (
          <span className="px-2 py-0.5 text-xs font-semibold rounded-full bg-red-100 text-red-800">
            បោះបង់
          </span>
        );
      default:
        return <span className="px-2 py-0.5 text-xs rounded-full bg-gray-100">{s}</span>;
    }
  };

  const students = pageData?.content || [];
  const totalElements = pageData?.totalElements || 0;
  const totalPages = pageData?.totalPages || 0;

  // Flatten grades from levels
  const allGrades = levels.flatMap((lvl) => (lvl as any).grades || []);

  return (
    <div className="space-y-6 pb-12">
      {/* Page Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-gray-900 flex items-center space-x-2">
            <Users className="w-7 h-7 text-indigo-600" />
            <span>គ្រប់គ្រងសិស្សានុសិស្ស (Student Management)</span>
          </h1>
          <p className="text-sm text-gray-500 mt-1">
            បញ្ជីឈ្មោះសិស្ស ព័ត៌មានអាណាព្យាបាល ការចុះឈ្មោះចូលរៀន និងបោះពុម្ពកាតសិស្ស
          </p>
        </div>

        {/* Action Buttons */}
        <div className="flex flex-wrap items-center gap-2">
          <button
            onClick={() => setIsPrintModalOpen(true)}
            className="inline-flex items-center space-x-1.5 px-3.5 py-2 bg-indigo-50 border border-indigo-200 text-indigo-700 rounded-lg text-sm font-semibold hover:bg-indigo-100 transition-colors shadow-sm"
          >
            <Printer className="w-4 h-4" />
            <span>បោះពុម្ពកាតសិស្ស</span>
          </button>

          <button
            onClick={handleExportExcel}
            className="inline-flex items-center space-x-1.5 px-3.5 py-2 bg-white border border-gray-300 text-gray-700 rounded-lg text-sm font-semibold hover:bg-gray-50 transition-colors shadow-sm"
          >
            <Download className="w-4 h-4 text-emerald-600" />
            <span>នាំចេញ Excel</span>
          </button>

          <button
            onClick={() => setIsImportModalOpen(true)}
            className="inline-flex items-center space-x-1.5 px-3.5 py-2 bg-emerald-600 text-white rounded-lg text-sm font-semibold hover:bg-emerald-700 transition-colors shadow-sm"
          >
            <Upload className="w-4 h-4" />
            <span>នាំចូល Excel</span>
          </button>

          <button
            onClick={() => {
              setSelectedStudentForEdit(null);
              setIsStudentModalOpen(true);
            }}
            className="inline-flex items-center space-x-1.5 px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-semibold hover:bg-indigo-700 transition-colors shadow-sm"
          >
            <Plus className="w-4 h-4" />
            <span>ចុះឈ្មោះសិស្សថ្មី</span>
          </button>
        </div>
      </div>

      {/* Search & Filters Card */}
      <div className="bg-white p-4 rounded-xl shadow-sm border border-gray-200 space-y-3">
        <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-5 gap-3">
          {/* Keyword Search */}
          <div className="relative md:col-span-2">
            <Search className="w-4 h-4 text-gray-400 absolute left-3 top-3" />
            <input
              type="text"
              placeholder="ស្វែងរកតាមឈ្មោះ, អត្តលេខ..."
              value={keyword}
              onChange={(e) => {
                setKeyword(e.target.value);
                setPage(0);
              }}
              className="w-full pl-9 pr-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
            />
          </div>

          {/* Grade Filter */}
          <div>
            <select
              value={gradeId || ''}
              onChange={(e) => {
                setGradeId(e.target.value ? Number(e.target.value) : undefined);
                setPage(0);
              }}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500"
            >
              <option value="">-- កម្រិត/ថ្នាក់ទីទាំងអស់ --</option>
              {allGrades.map((g: any) => (
                <option key={g.id} value={g.id}>
                  {g.nameKm}
                </option>
              ))}
            </select>
          </div>

          {/* Class Filter */}
          <div>
            <select
              value={classId || ''}
              onChange={(e) => {
                setClassId(e.target.value ? Number(e.target.value) : undefined);
                setPage(0);
              }}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500"
            >
              <option value="">-- ថ្នាក់រៀនទាំងអស់ --</option>
              {classes.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name}
                </option>
              ))}
            </select>
          </div>

          {/* Status Filter */}
          <div>
            <select
              value={status}
              onChange={(e) => {
                setStatus(e.target.value);
                setPage(0);
              }}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500"
            >
              <option value="">-- ស្ថានភាពទាំងអស់ --</option>
              <option value="ACTIVE">កំពុងសិក្សា (ACTIVE)</option>
              <option value="TRANSFERRED">បានផ្ទេរ (TRANSFERRED)</option>
              <option value="GRADUATED">បញ្ចប់ការសិក្សា (GRADUATED)</option>
              <option value="DROPPED">បោះបង់ (DROPPED)</option>
            </select>
          </div>
        </div>
      </div>

      {/* Students Data Table */}
      <div className="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden">
        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-gray-200 text-sm">
            <thead className="bg-gray-50 font-semibold text-gray-700">
              <tr>
                <th className="px-4 py-3 text-center w-12">ល.រ</th>
                <th className="px-4 py-3 text-left">អត្តលេខ</th>
                <th className="px-4 py-3 text-left">ឈ្មោះសិស្ស</th>
                <th className="px-4 py-3 text-center">ភេទ</th>
                <th className="px-4 py-3 text-center">ថ្ងៃខែឆ្នាំកំណើត</th>
                <th className="px-4 py-3 text-left">ថ្នាក់បច្ចុប្បន្ន</th>
                <th className="px-4 py-3 text-left">អាណាព្យាបាល</th>
                <th className="px-4 py-3 text-center">ស្ថានភាព</th>
                <th className="px-4 py-3 text-center w-36">សកម្មភាព</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100 bg-white">
              {isLoading && (
                <tr>
                  <td colSpan={9} className="px-4 py-12 text-center text-gray-500">
                    <div className="flex items-center justify-center space-x-2">
                      <div className="w-5 h-5 border-2 border-indigo-600 border-t-transparent rounded-full animate-spin" />
                      <span>កំពុងទាញយកទិន្នន័យ...</span>
                    </div>
                  </td>
                </tr>
              )}

              {!isLoading && students.length === 0 && (
                <tr>
                  <td colSpan={9} className="px-4 py-12 text-center text-gray-500">
                    <User className="w-10 h-10 text-gray-300 mx-auto mb-2" />
                    <span>មិនមានទិន្នន័យសិស្សត្រូវនឹងលក្ខខណ្ឌស្វែងរកឡើយ</span>
                  </td>
                </tr>
              )}

              {!isLoading &&
                students.map((student, idx) => (
                  <tr key={student.id} className="hover:bg-indigo-50/30 transition-colors">
                    <td className="px-4 py-3 text-center text-gray-500">
                      {page * pageSize + idx + 1}
                    </td>

                    <td className="px-4 py-3 font-mono font-bold text-indigo-700">
                      {student.code}
                    </td>

                    <td className="px-4 py-3">
                      <div className="flex items-center space-x-3">
                        {student.photo ? (
                          <img
                            src={student.photo}
                            alt={student.nameKm}
                            className="w-9 h-11 object-cover rounded shadow-sm border border-gray-200"
                          />
                        ) : (
                          <div className="w-9 h-11 rounded bg-indigo-50 border border-indigo-100 flex items-center justify-center text-indigo-400">
                            <User className="w-5 h-5" />
                          </div>
                        )}
                        <div>
                          <div
                            onClick={() => navigate(`/school-admin/students/${student.id}`)}
                            className="font-bold text-gray-900 hover:text-indigo-600 cursor-pointer"
                          >
                            {student.nameKm}
                          </div>
                          {student.nameEn && (
                            <div className="text-xs text-gray-500">{student.nameEn}</div>
                          )}
                        </div>
                      </div>
                    </td>

                    <td className="px-4 py-3 text-center">
                      <span
                        className={`text-xs px-2 py-0.5 rounded-full font-medium ${
                          student.gender === 'MALE'
                            ? 'bg-blue-50 text-blue-700'
                            : 'bg-pink-50 text-pink-700'
                        }`}
                      >
                        {student.gender === 'MALE' ? 'ប្រុស' : 'ស្រី'}
                      </span>
                    </td>

                    <td className="px-4 py-3 text-center text-gray-600">
                      {formatDate(student.dob)}
                    </td>

                    <td className="px-4 py-3">
                      {student.currentClassName ? (
                        <span className="font-semibold text-indigo-900 bg-indigo-50 px-2.5 py-1 rounded-md text-xs">
                          {student.currentClassName}
                        </span>
                      ) : (
                        <span className="text-xs text-gray-400 italic">មិនទាន់មានថ្នាក់</span>
                      )}
                    </td>

                    <td className="px-4 py-3">
                      {student.primaryGuardianName ? (
                        <div className="text-xs space-y-0.5">
                          <div className="font-medium text-gray-800">
                            {student.primaryGuardianName}
                          </div>
                          {student.primaryGuardianPhone && (
                            <div className="text-gray-500 font-mono">
                              {student.primaryGuardianPhone}
                            </div>
                          )}
                        </div>
                      ) : (
                        <span className="text-xs text-gray-400">--</span>
                      )}
                    </td>

                    <td className="px-4 py-3 text-center">
                      {getStatusBadge(student.status)}
                    </td>

                    {/* Actions */}
                    <td className="px-4 py-3 text-center">
                      <div className="flex items-center justify-center space-x-1">
                        <button
                          onClick={() => navigate(`/school-admin/students/${student.id}`)}
                          className="p-1.5 text-gray-500 hover:text-indigo-600 hover:bg-indigo-50 rounded-lg transition-colors"
                          title="មើលប្រវត្តិរូបពេញលេញ"
                        >
                          <Eye className="w-4 h-4" />
                        </button>

                        <button
                          onClick={() => {
                            setSelectedStudentForEdit(student);
                            setIsStudentModalOpen(true);
                          }}
                          className="p-1.5 text-gray-500 hover:text-indigo-600 hover:bg-indigo-50 rounded-lg transition-colors"
                          title="កែប្រែព័ត៌មាន"
                        >
                          <Edit2 className="w-4 h-4" />
                        </button>

                        {student.currentClassId ? (
                          <button
                            onClick={() => {
                              setSelectedStudentForTransfer(student);
                              setIsTransferModalOpen(true);
                            }}
                            className="p-1.5 text-gray-500 hover:text-amber-600 hover:bg-amber-50 rounded-lg transition-colors"
                            title="ផ្ទេរថ្នាក់"
                          >
                            <ArrowRightLeft className="w-4 h-4" />
                          </button>
                        ) : (
                          <button
                            onClick={() => {
                              setSelectedStudentForEnroll(student);
                              setIsEnrollModalOpen(true);
                            }}
                            className="p-1.5 text-gray-500 hover:text-indigo-600 hover:bg-indigo-50 rounded-lg transition-colors"
                            title="ចុះឈ្មោះចូលថ្នាក់"
                          >
                            <GraduationCap className="w-4 h-4" />
                          </button>
                        )}

                        <button
                          onClick={() => handleDelete(student)}
                          className="p-1.5 text-gray-500 hover:text-red-600 hover:bg-red-50 rounded-lg transition-colors"
                          title="លុបសិស្ស"
                        >
                          <Trash2 className="w-4 h-4" />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
            </tbody>
          </table>
        </div>

        {/* Pagination Footer */}
        {totalPages > 1 && (
          <div className="px-6 py-3 border-t border-gray-200 bg-gray-50 flex items-center justify-between text-sm">
            <span className="text-gray-600">
              សរុប <b>{totalElements}</b> នាក់ (ទំព័រ {page + 1} នៃ {totalPages})
            </span>
            <div className="flex items-center space-x-2">
              <button
                onClick={() => setPage((p) => Math.max(0, p - 1))}
                disabled={page === 0}
                className="p-1.5 border border-gray-300 rounded-lg bg-white disabled:opacity-40 hover:bg-gray-100"
              >
                <ChevronLeft className="w-4 h-4" />
              </button>
              <span className="font-semibold text-gray-700 px-2">{page + 1}</span>
              <button
                onClick={() => setPage((p) => Math.min(totalPages - 1, p + 1))}
                disabled={page >= totalPages - 1}
                className="p-1.5 border border-gray-300 rounded-lg bg-white disabled:opacity-40 hover:bg-gray-100"
              >
                <ChevronRight className="w-4 h-4" />
              </button>
            </div>
          </div>
        )}
      </div>

      {/* Modals */}
      <StudentModal
        isOpen={isStudentModalOpen}
        onClose={() => {
          setIsStudentModalOpen(false);
          setSelectedStudentForEdit(null);
        }}
        student={selectedStudentForEdit}
        onSubmit={async (data) => {
          await saveStudentMutation.mutateAsync(data);
        }}
      />

      <EnrollmentModal
        isOpen={isEnrollModalOpen}
        onClose={() => {
          setIsEnrollModalOpen(false);
          setSelectedStudentForEnroll(null);
        }}
        student={selectedStudentForEnroll}
        onSuccess={() => {
          refetch();
          queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
        }}
      />

      <TransferModal
        isOpen={isTransferModalOpen}
        onClose={() => {
          setIsTransferModalOpen(false);
          setSelectedStudentForTransfer(null);
        }}
        student={selectedStudentForTransfer}
        onSuccess={() => {
          refetch();
          queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
        }}
      />

      <ExcelImportModal
        isOpen={isImportModalOpen}
        onClose={() => setIsImportModalOpen(false)}
        onSuccess={() => {
          refetch();
          queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
        }}
      />

      <IdCardBatchPrintModal
        isOpen={isPrintModalOpen}
        onClose={() => setIsPrintModalOpen(false)}
        defaultClassId={classId}
      />
    </div>
  );
};
