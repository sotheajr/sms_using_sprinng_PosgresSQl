import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  BookOpen,
  Plus,
  Search,
  Users,
  Clock,
  AlertTriangle,
  CheckCircle2,
  AlertCircle,
  X,
  Bookmark,
  RotateCcw,
  DollarSign,
  Library,
  BookMarked,
  Filter,
} from 'lucide-react';
import { libraryApi } from '../../api/library';
import { studentsApi } from '../../api/students';
import { staffApi } from '../../api/staff';
import {
  BookDto,
  CreateBookRequest,
  LibraryMemberDto,
  CreateLibraryMemberRequest,
  BorrowDto,
  BorrowBookRequest,
  ReturnBookRequest,
  StudentDto,
  StaffDto,
} from '../../types';

export const LibraryPage: React.FC = () => {
  const queryClient = useQueryClient();

  // Active Tab: 'books' | 'borrows' | 'overdue' | 'members'
  const [activeTab, setActiveTab] = useState<'books' | 'borrows' | 'overdue' | 'members'>('books');

  // Search & Filters
  const [bookKeyword, setBookKeyword] = useState('');
  const [categoryFilter, setCategoryFilter] = useState('');
  const [borrowStatusFilter, setBorrowStatusFilter] = useState('');
  const [memberTypeFilter, setMemberTypeFilter] = useState('');

  // Modals
  const [isAddBookModalOpen, setIsAddBookModalOpen] = useState(false);
  const [isBorrowModalOpen, setIsBorrowModalOpen] = useState(false);
  const [isAddMemberModalOpen, setIsAddMemberModalOpen] = useState(false);
  const [returningBorrow, setReturningBorrow] = useState<BorrowDto | null>(null);
  const [returnFine, setReturnFine] = useState<number>(0);
  const [returnNote, setReturnNote] = useState<string>('');

  // Notifications
  const [notification, setNotification] = useState<{ type: 'success' | 'error'; message: string } | null>(null);
  const showNotification = (type: 'success' | 'error', message: string) => {
    setNotification({ type, message });
    setTimeout(() => setNotification(null), 4000);
  };

  // Queries
  const { data: books = [], isLoading: isLoadingBooks } = useQuery({
    queryKey: ['libraryBooks', categoryFilter],
    queryFn: () => libraryApi.getAllBooks({ category: categoryFilter || undefined }),
  });

  const { data: borrows = [], isLoading: isLoadingBorrows } = useQuery({
    queryKey: ['libraryBorrows', borrowStatusFilter],
    queryFn: () => libraryApi.getAllBorrows({ status: borrowStatusFilter || undefined }),
  });

  const { data: overdueBorrows = [], isLoading: isLoadingOverdue } = useQuery({
    queryKey: ['libraryOverdueBorrows'],
    queryFn: () => libraryApi.getOverdueBorrows(),
  });

  const { data: members = [], isLoading: isLoadingMembers } = useQuery({
    queryKey: ['libraryMembers', memberTypeFilter],
    queryFn: () => libraryApi.getAllMembers({ memberType: memberTypeFilter || undefined }),
  });

  const { data: studentsData } = useQuery({
    queryKey: ['studentsForLibrary'],
    queryFn: () => studentsApi.searchStudents({ size: 100 }),
  });
  const studentsList: StudentDto[] = studentsData?.content || [];

  const { data: staffData } = useQuery({
    queryKey: ['staffForLibrary'],
    queryFn: () => staffApi.searchStaff({ size: 100 }),
  });
  const staffList: StaffDto[] = staffData?.content || [];

  // Mutations
  const createBookMutation = useMutation({
    mutationFn: (req: CreateBookRequest) => libraryApi.createBook(req),
    onSuccess: (newBook) => {
      queryClient.invalidateQueries({ queryKey: ['libraryBooks'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      showNotification('success', `បានបញ្ចូលសៀវភៅ "${newBook.title}" ដោយជោគជ័យ`);
      setIsAddBookModalOpen(false);
      resetNewBookForm();
    },
    onError: (err: any) => {
      showNotification('error', err?.response?.data?.messageKh || 'មិនអាចបញ្ចូលសៀវភៅបានទេ');
    },
  });

  const borrowMutation = useMutation({
    mutationFn: (req: BorrowBookRequest) => libraryApi.borrowBook(req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['libraryBooks'] });
      queryClient.invalidateQueries({ queryKey: ['libraryBorrows'] });
      queryClient.invalidateQueries({ queryKey: ['libraryMembers'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      showNotification('success', 'បានកត់ត្រាការខ្ចីសៀវភៅដោយជោគជ័យ');
      setIsBorrowModalOpen(false);
      resetBorrowForm();
    },
    onError: (err: any) => {
      showNotification('error', err?.response?.data?.messageKh || 'មិនអាចខ្ចីសៀវភៅបានទេ');
    },
  });

  const returnMutation = useMutation({
    mutationFn: ({ id, req }: { id: number; req?: ReturnBookRequest }) =>
      libraryApi.returnBook(id, req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['libraryBooks'] });
      queryClient.invalidateQueries({ queryKey: ['libraryBorrows'] });
      queryClient.invalidateQueries({ queryKey: ['libraryOverdueBorrows'] });
      queryClient.invalidateQueries({ queryKey: ['libraryMembers'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      showNotification('success', 'បានកត់ត្រាការសងសៀវភៅត្រឡប់មកវិញដោយជោគជ័យ');
      setReturningBorrow(null);
    },
    onError: (err: any) => {
      showNotification('error', err?.response?.data?.messageKh || 'មិនអាចសងសៀវភៅបានទេ');
    },
  });

  const createMemberMutation = useMutation({
    mutationFn: (req: CreateLibraryMemberRequest) => libraryApi.createMember(req),
    onSuccess: (newMember) => {
      queryClient.invalidateQueries({ queryKey: ['libraryMembers'] });
      showNotification('success', `បានចុះឈ្មោះសមាជិកបណ្ណាល័យ ${newMember.memberNo} ដោយជោគជ័យ`);
      setIsAddMemberModalOpen(false);
      resetMemberForm();
    },
    onError: (err: any) => {
      showNotification('error', err?.response?.data?.messageKh || 'មិនអាចចុះឈ្មោះសមាជិកបានទេ');
    },
  });

  // Form states
  const [newBook, setNewBook] = useState<CreateBookRequest>({
    title: '',
    isbn: '',
    author: '',
    category: 'ទូទៅ',
    publisher: '',
    publishYear: new Date().getFullYear(),
    totalCopies: 1,
    shelfLocation: '',
    price: 0,
  });

  const resetNewBookForm = () => {
    setNewBook({
      title: '',
      isbn: '',
      author: '',
      category: 'ទូទៅ',
      publisher: '',
      publishYear: new Date().getFullYear(),
      totalCopies: 1,
      shelfLocation: '',
      price: 0,
    });
  };

  const [borrowForm, setBorrowForm] = useState<BorrowBookRequest>({
    bookId: 0,
    memberId: 0,
    durationDays: 14,
    note: '',
  });

  const resetBorrowForm = () => {
    setBorrowForm({
      bookId: 0,
      memberId: 0,
      durationDays: 14,
      note: '',
    });
  };

  const [memberForm, setMemberForm] = useState<CreateLibraryMemberRequest>({
    memberType: 'STUDENT',
    studentId: undefined,
    staffId: undefined,
    maxBorrowLimit: 3,
  });

  const resetMemberForm = () => {
    setMemberForm({
      memberType: 'STUDENT',
      studentId: undefined,
      staffId: undefined,
      maxBorrowLimit: 3,
    });
  };

  // Filtered Books
  const filteredBooks = books.filter((b) => {
    const kw = bookKeyword.toLowerCase();
    return (
      !bookKeyword ||
      b.title.toLowerCase().includes(kw) ||
      (b.isbn && b.isbn.toLowerCase().includes(kw)) ||
      (b.author && b.author.toLowerCase().includes(kw)) ||
      (b.category && b.category.toLowerCase().includes(kw))
    );
  });

  // Quick stats
  const totalBooks = books.reduce((acc, b) => acc + b.totalCopies, 0);
  const totalAvailable = books.reduce((acc, b) => acc + b.availableCopies, 0);
  const activeBorrowsCount = borrows.filter((b) => b.status === 'BORROWED').length;
  const overdueCount = overdueBorrows.length;

  return (
    <div className="p-6 max-w-7xl mx-auto space-y-6">
      {/* Header */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 bg-white p-6 rounded-2xl shadow-sm border border-gray-100">
        <div className="flex items-center gap-4">
          <div className="p-3 bg-emerald-50 text-emerald-600 rounded-xl">
            <Library className="w-8 h-8" />
          </div>
          <div>
            <h1 className="text-2xl font-bold text-gray-900 font-battambang">
              គ្រប់គ្រងបណ្ណាល័យសាលា
            </h1>
            <p className="text-sm text-gray-500 font-battambang mt-1">
              គ្រប់គ្រងស្តុកសៀវភៅ ការខ្ចី-សង កំណត់កាលបរិច្ឆេទ គណនាប្រាក់ពិន័យហួសកំណត់ និងសមាជិកបណ្ណាល័យ
            </p>
          </div>
        </div>

        <div className="flex items-center gap-3">
          <button
            onClick={() => setIsBorrowModalOpen(true)}
            className="flex items-center gap-2 px-4 py-2.5 bg-blue-600 hover:bg-blue-700 text-white rounded-xl text-sm font-medium font-battambang shadow-sm transition"
          >
            <Bookmark className="w-4 h-4" />
            ខ្ចីសៀវភៅ
          </button>
          <button
            onClick={() => setIsAddBookModalOpen(true)}
            className="flex items-center gap-2 px-4 py-2.5 bg-emerald-600 hover:bg-emerald-700 text-white rounded-xl text-sm font-medium font-battambang shadow-sm transition"
          >
            <Plus className="w-4 h-4" />
            បន្ថែមសៀវភៅ
          </button>
        </div>
      </div>

      {/* Notifications */}
      {notification && (
        <div
          className={`p-4 rounded-xl flex items-center justify-between ${
            notification.type === 'success'
              ? 'bg-emerald-50 text-emerald-800 border border-emerald-200'
              : 'bg-rose-50 text-rose-800 border border-rose-200'
          }`}
        >
          <div className="flex items-center gap-3">
            {notification.type === 'success' ? (
              <CheckCircle2 className="w-5 h-5 text-emerald-600" />
            ) : (
              <AlertCircle className="w-5 h-5 text-rose-600" />
            )}
            <span className="text-sm font-battambang">{notification.message}</span>
          </div>
          <button
            onClick={() => setNotification(null)}
            className="text-gray-400 hover:text-gray-600"
          >
            <X className="w-4 h-4" />
          </button>
        </div>
      )}

      {/* Stats Cards */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <div className="bg-white p-5 rounded-2xl border border-gray-100 shadow-sm font-battambang">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-gray-500 uppercase">សៀវភៅសរុប</span>
            <BookOpen className="w-5 h-5 text-blue-500" />
          </div>
          <p className="text-2xl font-bold text-gray-900 mt-2">{books.length} ចំណងជើង</p>
          <p className="text-xs text-gray-400 mt-1">ស្មើនឹង {totalBooks} ក្បាល</p>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-gray-100 shadow-sm font-battambang">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-gray-500 uppercase">អាចខ្ចីបាន</span>
            <BookMarked className="w-5 h-5 text-emerald-500" />
          </div>
          <p className="text-2xl font-bold text-emerald-600 mt-2">{totalAvailable} ក្បាល</p>
          <p className="text-xs text-emerald-600/70 mt-1">កំពុងមានក្នុងស្តុក</p>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-gray-100 shadow-sm font-battambang">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-gray-500 uppercase">កំពុងខ្ចី</span>
            <Clock className="w-5 h-5 text-amber-500" />
          </div>
          <p className="text-2xl font-bold text-amber-600 mt-2">{activeBorrowsCount} ក្បាល</p>
          <p className="text-xs text-gray-400 mt-1">មិនទាន់សង</p>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-gray-100 shadow-sm font-battambang">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-gray-500 uppercase">ហួសកាលកំណត់</span>
            <AlertTriangle className="w-5 h-5 text-rose-500" />
          </div>
          <p className="text-2xl font-bold text-rose-600 mt-2">{overdueCount} ករណី</p>
          <p className="text-xs text-rose-600/70 mt-1">ត្រូវគិតប្រាក់ពិន័យ</p>
        </div>
      </div>

      {/* Tabs */}
      <div className="flex border-b border-gray-200 gap-8">
        <button
          onClick={() => setActiveTab('books')}
          className={`pb-4 text-sm font-medium font-battambang transition-colors relative flex items-center gap-2 ${
            activeTab === 'books'
              ? 'text-blue-600 border-b-2 border-blue-600 font-semibold'
              : 'text-gray-500 hover:text-gray-700'
          }`}
        >
          <BookOpen className="w-4 h-4" />
          បញ្ជីសៀវភៅ ({books.length})
        </button>

        <button
          onClick={() => setActiveTab('borrows')}
          className={`pb-4 text-sm font-medium font-battambang transition-colors relative flex items-center gap-2 ${
            activeTab === 'borrows'
              ? 'text-blue-600 border-b-2 border-blue-600 font-semibold'
              : 'text-gray-500 hover:text-gray-700'
          }`}
        >
          <RotateCcw className="w-4 h-4" />
          កំណត់ត្រាខ្ចី-សង ({borrows.length})
        </button>

        <button
          onClick={() => setActiveTab('overdue')}
          className={`pb-4 text-sm font-medium font-battambang transition-colors relative flex items-center gap-2 ${
            activeTab === 'overdue'
              ? 'text-rose-600 border-b-2 border-rose-600 font-semibold'
              : 'text-gray-500 hover:text-gray-700'
          }`}
        >
          <AlertTriangle className="w-4 h-4" />
          សៀវភៅហួសកាលកំណត់ ({overdueCount})
        </button>

        <button
          onClick={() => setActiveTab('members')}
          className={`pb-4 text-sm font-medium font-battambang transition-colors relative flex items-center gap-2 ${
            activeTab === 'members'
              ? 'text-blue-600 border-b-2 border-blue-600 font-semibold'
              : 'text-gray-500 hover:text-gray-700'
          }`}
        >
          <Users className="w-4 h-4" />
          សមាជិកបណ្ណាល័យ ({members.length})
        </button>
      </div>

      {/* TAB 1: BOOKS CATALOG */}
      {activeTab === 'books' && (
        <div className="space-y-4 font-battambang">
          {/* Filters */}
          <div className="bg-white p-4 rounded-xl border border-gray-200 shadow-sm flex flex-col md:flex-row gap-4 items-center justify-between">
            <div className="relative flex-1 w-full">
              <Search className="w-4 h-4 text-gray-400 absolute left-3 top-1/2 -translate-y-1/2" />
              <input
                type="text"
                placeholder="ស្វែងរកតាមចំណងជើងសៀវភៅ អ្នកនិពន្ធ ឬ ISBN..."
                value={bookKeyword}
                onChange={(e) => setBookKeyword(e.target.value)}
                className="w-full pl-9 pr-4 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
            </div>

            <div className="flex items-center gap-3 w-full md:w-auto">
              <select
                value={categoryFilter}
                onChange={(e) => setCategoryFilter(e.target.value)}
                className="px-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
              >
                <option value="">គ្រប់ជំពូក/ប្រភេទ</option>
                <option value="អក្សរសាស្ត្រ">អក្សរសាស្ត្រ</option>
                <option value="វិទ្យាសាស្ត្រ">វិទ្យាសាស្ត្រ</option>
                <option value="ប្រវត្តិវិទ្យា">ប្រវត្តិវិទ្យា</option>
                <option value="គណិតវិទ្យា">គណិតវិទ្យា</option>
                <option value="បច្ចេកវិទ្យា">បច្ចេកវិទ្យា</option>
              </select>
            </div>
          </div>

          {/* Books Table */}
          <div className="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="bg-gray-50 border-b border-gray-200 text-xs font-semibold text-gray-600 uppercase tracking-wider font-battambang">
                    <th className="py-3 px-4">ISBN</th>
                    <th className="py-3 px-4">ចំណងជើងសៀវភៅ</th>
                    <th className="py-3 px-4">អ្នកនិពន្ធ</th>
                    <th className="py-3 px-4">ប្រភេទ</th>
                    <th className="py-3 px-4 text-center">សរុប</th>
                    <th className="py-3 px-4 text-center">អាចខ្ចីបាន</th>
                    <th className="py-3 px-4">ទីតាំងធ្នើរ</th>
                    <th className="py-3 px-4 text-center">សកម្មភាព</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100 text-sm">
                  {isLoadingBooks ? (
                    <tr>
                      <td colSpan={8} className="text-center py-8 text-gray-500">
                        កំពុងផ្ទុកទិន្នន័យ...
                      </td>
                    </tr>
                  ) : filteredBooks.length === 0 ? (
                    <tr>
                      <td colSpan={8} className="text-center py-8 text-gray-500">
                        ពុំមានសៀវភៅត្រូវនឹងការស្វែងរកទេ
                      </td>
                    </tr>
                  ) : (
                    filteredBooks.map((book) => (
                      <tr key={book.id} className="hover:bg-gray-50 transition">
                        <td className="py-3 px-4 font-mono text-xs text-gray-500">
                          {book.isbn || '-'}
                        </td>
                        <td className="py-3 px-4">
                          <span className="font-semibold text-gray-900">{book.title}</span>
                          {book.publisher && (
                            <span className="block text-xs text-gray-400">
                              បោះពុម្ព: {book.publisher} ({book.publishYear || '-'})
                            </span>
                          )}
                        </td>
                        <td className="py-3 px-4 text-gray-600">{book.author || '-'}</td>
                        <td className="py-3 px-4">
                          <span className="inline-flex items-center px-2 py-0.5 rounded text-xs font-medium bg-gray-100 text-gray-700">
                            {book.category || 'ទូទៅ'}
                          </span>
                        </td>
                        <td className="py-3 px-4 text-center font-bold text-gray-700">
                          {book.totalCopies}
                        </td>
                        <td className="py-3 px-4 text-center">
                          {book.availableCopies > 0 ? (
                            <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-bold bg-emerald-100 text-emerald-800">
                              {book.availableCopies} ក្បាល
                            </span>
                          ) : (
                            <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-bold bg-rose-100 text-rose-800">
                              អស់ពីស្តុក (0)
                            </span>
                          )}
                        </td>
                        <td className="py-3 px-4 font-mono text-xs text-gray-500">
                          {book.shelfLocation || '-'}
                        </td>
                        <td className="py-3 px-4 text-center">
                          <button
                            disabled={book.availableCopies === 0}
                            onClick={() => {
                              setBorrowForm({ ...borrowForm, bookId: book.id });
                              setIsBorrowModalOpen(true);
                            }}
                            className="px-3 py-1 bg-blue-50 text-blue-600 hover:bg-blue-100 rounded-lg text-xs font-medium transition disabled:opacity-40 disabled:cursor-not-allowed"
                          >
                            {book.availableCopies > 0 ? 'ខ្ចីសៀវភៅនេះ' : 'អស់ពីស្តុក'}
                          </button>
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {/* TAB 2: BORROW / RETURN LOG */}
      {activeTab === 'borrows' && (
        <div className="space-y-4 font-battambang">
          <div className="bg-white p-4 rounded-xl border border-gray-200 shadow-sm flex justify-between items-center">
            <h2 className="text-base font-bold text-gray-900">
              កំណត់ត្រាខ្ចី-សងសៀវភៅទាំងអស់
            </h2>
            <select
              value={borrowStatusFilter}
              onChange={(e) => setBorrowStatusFilter(e.target.value)}
              className="px-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              <option value="">គ្រប់ស្ថានភាព</option>
              <option value="BORROWED">កំពុងខ្ចី (BORROWED)</option>
              <option value="RETURNED">បានសងរួច (RETURNED)</option>
              <option value="OVERDUE">ហួសកាលកំណត់ (OVERDUE)</option>
            </select>
          </div>

          <div className="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="bg-gray-50 border-b border-gray-200 text-xs font-semibold text-gray-600 uppercase tracking-wider font-battambang">
                    <th className="py-3 px-4">សៀវភៅ</th>
                    <th className="py-3 px-4">អ្នកខ្ចី (សមាជិក)</th>
                    <th className="py-3 px-4">ថ្ងៃខ្ចី</th>
                    <th className="py-3 px-4">ថ្ងៃកំណត់សង</th>
                    <th className="py-3 px-4">ថ្ងៃបានសង</th>
                    <th className="py-3 px-4">ស្ថានភាព</th>
                    <th className="py-3 px-4 text-center">សកម្មភាព</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100 text-sm">
                  {isLoadingBorrows ? (
                    <tr>
                      <td colSpan={7} className="text-center py-8 text-gray-500">
                        កំពុងផ្ទុកទិន្នន័យ...
                      </td>
                    </tr>
                  ) : borrows.length === 0 ? (
                    <tr>
                      <td colSpan={7} className="text-center py-8 text-gray-500">
                        ពុំមានកំណត់ត្រាខ្ចី-សងនៅឡើយទេ
                      </td>
                    </tr>
                  ) : (
                    borrows.map((b) => (
                      <tr key={b.id} className="hover:bg-gray-50 transition">
                        <td className="py-3 px-4">
                          <span className="font-semibold text-gray-900">{b.bookTitle}</span>
                          {b.bookIsbn && (
                            <span className="block text-xs text-gray-400 font-mono">
                              {b.bookIsbn}
                            </span>
                          )}
                        </td>
                        <td className="py-3 px-4">
                          <span className="font-medium text-gray-900">{b.borrowerNameKm}</span>
                          <span className="block text-xs text-gray-500 font-mono">
                            {b.memberNo} ({b.borrowerType})
                          </span>
                        </td>
                        <td className="py-3 px-4 font-mono text-xs text-gray-600">
                          {b.borrowedAt ? b.borrowedAt.split('T')[0] : '-'}
                        </td>
                        <td className="py-3 px-4 font-mono text-xs font-semibold text-gray-700">
                          {b.dueAt ? b.dueAt.split('T')[0] : '-'}
                        </td>
                        <td className="py-3 px-4 font-mono text-xs text-gray-500">
                          {b.returnedAt ? b.returnedAt.split('T')[0] : '-'}
                        </td>
                        <td className="py-3 px-4">
                          {b.status === 'BORROWED' ? (
                            <span className="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium bg-blue-100 text-blue-800">
                              កំពុងខ្ចី
                            </span>
                          ) : b.status === 'RETURNED' ? (
                            <span className="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium bg-emerald-100 text-emerald-800">
                              បានសង
                            </span>
                          ) : (
                            <span className="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium bg-rose-100 text-rose-800">
                              ហួសកំណត់ ({b.daysOverdue} ថ្ងៃ)
                            </span>
                          )}
                        </td>
                        <td className="py-3 px-4 text-center">
                          {b.status === 'BORROWED' || b.status === 'OVERDUE' ? (
                            <button
                              onClick={() => {
                                setReturningBorrow(b);
                                setReturnFine(b.fineAmount || 0);
                                setReturnNote('');
                              }}
                              className="px-3 py-1 bg-emerald-600 hover:bg-emerald-700 text-white rounded-lg text-xs font-medium transition"
                            >
                              សងសៀវភៅ
                            </button>
                          ) : (
                            <span className="text-xs text-gray-400">រួចរាល់</span>
                          )}
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {/* TAB 3: OVERDUE LIST */}
      {activeTab === 'overdue' && (
        <div className="space-y-4 font-battambang">
          <div className="bg-rose-50 border border-rose-200 p-4 rounded-xl flex items-center justify-between">
            <div className="flex items-center gap-3">
              <AlertTriangle className="w-6 h-6 text-rose-600" />
              <div>
                <h3 className="font-bold text-rose-900">
                  បញ្ជីសៀវភៅហួសកាលកំណត់សង ({overdueBorrows.length} ករណី)
                </h3>
                <p className="text-xs text-rose-700">
                  ការផាកពិន័យត្រូវបានគណនាដោយស្វ័យប្រវត្តិតាមអត្រា $0.50 ក្នុងមួយថ្ងៃ
                </p>
              </div>
            </div>
          </div>

          <div className="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="bg-gray-50 border-b border-gray-200 text-xs font-semibold text-gray-600 uppercase tracking-wider">
                    <th className="py-3 px-4">សៀវភៅ</th>
                    <th className="py-3 px-4">អ្នកខ្ចី</th>
                    <th className="py-3 px-4">កាលបរិច្ឆេទកំណត់សង</th>
                    <th className="py-3 px-4 text-center">ចំនួនថ្ងៃហួសកំណត់</th>
                    <th className="py-3 px-4 text-center">ប្រាក់ពិន័យ ($)</th>
                    <th className="py-3 px-4 text-center">សកម្មភាព</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100 text-sm">
                  {isLoadingOverdue ? (
                    <tr>
                      <td colSpan={6} className="text-center py-8 text-gray-500">
                        កំពុងផ្ទុកទិន្នន័យ...
                      </td>
                    </tr>
                  ) : overdueBorrows.length === 0 ? (
                    <tr>
                      <td colSpan={6} className="text-center py-8 text-gray-500">
                        អបអរសាទរ! ពុំមានសៀវភៅហួសកាលកំណត់សងឡើយ។
                      </td>
                    </tr>
                  ) : (
                    overdueBorrows.map((b) => (
                      <tr key={b.id} className="hover:bg-gray-50 transition">
                        <td className="py-3 px-4 font-semibold text-gray-900">
                          {b.bookTitle}
                        </td>
                        <td className="py-3 px-4">
                          <span className="font-medium text-gray-900">{b.borrowerNameKm}</span>
                          <span className="block text-xs text-gray-500 font-mono">
                            {b.memberNo}
                          </span>
                        </td>
                        <td className="py-3 px-4 font-mono text-xs text-rose-600 font-bold">
                          {b.dueAt ? b.dueAt.split('T')[0] : '-'}
                        </td>
                        <td className="py-3 px-4 text-center font-bold text-rose-600">
                          {b.daysOverdue} ថ្ងៃ
                        </td>
                        <td className="py-3 px-4 text-center font-bold text-rose-700">
                          ${(b.fineAmount || 0).toFixed(2)}
                        </td>
                        <td className="py-3 px-4 text-center">
                          <button
                            onClick={() => {
                              setReturningBorrow(b);
                              setReturnFine(b.fineAmount || 0);
                              setReturnNote('');
                            }}
                            className="px-3 py-1 bg-rose-600 hover:bg-rose-700 text-white rounded-lg text-xs font-semibold transition"
                          >
                            សង & គិតប្រាក់ពិន័យ
                          </button>
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {/* TAB 4: LIBRARY MEMBERS */}
      {activeTab === 'members' && (
        <div className="space-y-4 font-battambang">
          <div className="bg-white p-4 rounded-xl border border-gray-200 shadow-sm flex flex-col md:flex-row justify-between items-center gap-4">
            <div>
              <h2 className="text-base font-bold text-gray-900">
                បញ្ជីសមាជិកបណ្ណាល័យ (Library Members)
              </h2>
              <p className="text-xs text-gray-500">
                សិស្ស និងបុគ្គលិកដែលមានសិទ្ធិខ្ចីសៀវភៅតាមកម្រិតកំណត់ (Borrow Limit)
              </p>
            </div>
            <div className="flex items-center gap-3 w-full md:w-auto">
              <select
                value={memberTypeFilter}
                onChange={(e) => setMemberTypeFilter(e.target.value)}
                className="px-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
              >
                <option value="">គ្រប់ប្រភេទសមាជិក</option>
                <option value="STUDENT">សិស្ស (STUDENT)</option>
                <option value="STAFF">បុគ្គលិក (STAFF)</option>
              </select>
              <button
                onClick={() => setIsAddMemberModalOpen(true)}
                className="flex items-center gap-2 px-3.5 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-lg text-sm font-medium transition shadow-sm"
              >
                <Plus className="w-4 h-4" />
                ចុះឈ្មោះសមាជិកថ្មី
              </button>
            </div>
          </div>

          <div className="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="bg-gray-50 border-b border-gray-200 text-xs font-semibold text-gray-600 uppercase tracking-wider">
                    <th className="py-3 px-4">លេខកូដសមាជិក</th>
                    <th className="py-3 px-4">ប្រភេទ</th>
                    <th className="py-3 px-4">ឈ្មោះសមាជិក</th>
                    <th className="py-3 px-4 text-center">កម្រិតខ្ចីអតិបរមា</th>
                    <th className="py-3 px-4 text-center">កំពុងខ្ចីជាក់ស្តែង</th>
                    <th className="py-3 px-4">ថ្ងៃចូលជាសមាជិក</th>
                    <th className="py-3 px-4">ស្ថានភាព</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100 text-sm">
                  {isLoadingMembers ? (
                    <tr>
                      <td colSpan={7} className="text-center py-8 text-gray-500">
                        កំពុងផ្ទុកទិន្នន័យ...
                      </td>
                    </tr>
                  ) : members.length === 0 ? (
                    <tr>
                      <td colSpan={7} className="text-center py-8 text-gray-500">
                        ពុំទាន់មានសមាជិកបណ្ណាល័យនៅឡើយទេ
                      </td>
                    </tr>
                  ) : (
                    members.map((m) => (
                      <tr key={m.id} className="hover:bg-gray-50 transition">
                        <td className="py-3 px-4 font-mono font-bold text-blue-600">
                          {m.memberNo}
                        </td>
                        <td className="py-3 px-4">
                          <span
                            className={`inline-flex items-center px-2 py-0.5 rounded text-xs font-medium ${
                              m.memberType === 'STUDENT'
                                ? 'bg-indigo-50 text-indigo-700'
                                : 'bg-amber-50 text-amber-700'
                            }`}
                          >
                            {m.memberType === 'STUDENT' ? 'សិស្ស' : 'បុគ្គលិក'}
                          </span>
                        </td>
                        <td className="py-3 px-4">
                          <span className="font-semibold text-gray-900">
                            {m.studentNameKm || m.staffNameKm || '-'}
                          </span>
                          <span className="block text-xs text-gray-500 font-mono">
                            {m.studentCode || m.staffCode || ''}
                          </span>
                        </td>
                        <td className="py-3 px-4 text-center font-bold text-gray-700">
                          {m.maxBorrowLimit} ក្បាល
                        </td>
                        <td className="py-3 px-4 text-center font-bold text-blue-600">
                          {m.activeBorrowsCount} ក្បាល
                        </td>
                        <td className="py-3 px-4 font-mono text-xs text-gray-600">
                          {m.joinedDate}
                        </td>
                        <td className="py-3 px-4">
                          <span className="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium bg-emerald-100 text-emerald-800">
                            {m.status}
                          </span>
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {/* MODAL: ADD BOOK */}
      {isAddBookModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm p-4 overflow-y-auto">
          <div className="bg-white rounded-2xl max-w-lg w-full p-6 shadow-xl space-y-4 font-battambang">
            <div className="flex items-center justify-between border-b border-gray-200 pb-3">
              <h3 className="font-bold text-gray-900">បន្ថែមសៀវភៅថ្មីក្នុងបណ្ណាល័យ</h3>
              <button
                onClick={() => setIsAddBookModalOpen(false)}
                className="text-gray-400 hover:text-gray-600"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <form
              onSubmit={(e) => {
                e.preventDefault();
                createBookMutation.mutate(newBook);
              }}
              className="space-y-3"
            >
              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">
                  ចំណងជើងសៀវភៅ *
                </label>
                <input
                  type="text"
                  required
                  placeholder="e.g. គណិតវិទ្យាថ្នាក់ទី១២"
                  value={newBook.title}
                  onChange={(e) => setNewBook({ ...newBook, title: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-semibold text-gray-700 mb-1">
                    ISBN
                  </label>
                  <input
                    type="text"
                    placeholder="978-99950-..."
                    value={newBook.isbn || ''}
                    onChange={(e) => setNewBook({ ...newBook, isbn: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm font-mono focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold text-gray-700 mb-1">
                    អ្នកនិពន្ធ
                  </label>
                  <input
                    type="text"
                    placeholder="e.g. ក្រសួងអប់រំ"
                    value={newBook.author || ''}
                    onChange={(e) => setNewBook({ ...newBook, author: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                </div>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-semibold text-gray-700 mb-1">
                    ប្រភេទ / ជំពូក
                  </label>
                  <input
                    type="text"
                    placeholder="e.g. វិទ្យាសាស្ត្រ"
                    value={newBook.category || ''}
                    onChange={(e) => setNewBook({ ...newBook, category: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold text-gray-700 mb-1">
                    ចំនួនក្បាលសរុប *
                  </label>
                  <input
                    type="number"
                    min={1}
                    required
                    value={newBook.totalCopies}
                    onChange={(e) =>
                      setNewBook({ ...newBook, totalCopies: parseInt(e.target.value) || 1 })
                    }
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                </div>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-semibold text-gray-700 mb-1">
                    ទីតាំងធ្នើរ (Shelf)
                  </label>
                  <input
                    type="text"
                    placeholder="e.g. A1-03"
                    value={newBook.shelfLocation || ''}
                    onChange={(e) => setNewBook({ ...newBook, shelfLocation: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold text-gray-700 mb-1">
                    តម្លៃប៉ាន់ស្មាន ($)
                  </label>
                  <input
                    type="number"
                    step="0.01"
                    value={newBook.price || 0}
                    onChange={(e) =>
                      setNewBook({ ...newBook, price: parseFloat(e.target.value) || 0 })
                    }
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                </div>
              </div>

              <div className="flex justify-end gap-3 pt-3">
                <button
                  type="button"
                  onClick={() => setIsAddBookModalOpen(false)}
                  className="px-4 py-2 border border-gray-300 text-gray-700 rounded-xl text-sm font-medium hover:bg-gray-50 transition"
                >
                  បោះបង់
                </button>
                <button
                  type="submit"
                  disabled={createBookMutation.isPending}
                  className="px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white rounded-xl text-sm font-semibold transition disabled:opacity-50"
                >
                  {createBookMutation.isPending ? 'កំពុងបញ្ចូល...' : 'រក្សាទុកសៀវភៅ'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* MODAL: BORROW BOOK */}
      {isBorrowModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm p-4 overflow-y-auto">
          <div className="bg-white rounded-2xl max-w-lg w-full p-6 shadow-xl space-y-4 font-battambang">
            <div className="flex items-center justify-between border-b border-gray-200 pb-3">
              <h3 className="font-bold text-gray-900 flex items-center gap-2">
                <Bookmark className="w-5 h-5 text-blue-600" />
                កត់ត្រាការខ្ចីសៀវភៅថ្មី
              </h3>
              <button
                onClick={() => setIsBorrowModalOpen(false)}
                className="text-gray-400 hover:text-gray-600"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <form
              onSubmit={(e) => {
                e.preventDefault();
                borrowMutation.mutate(borrowForm);
              }}
              className="space-y-4"
            >
              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">
                  ជ្រើសរើសសមាជិកបណ្ណាល័យ *
                </label>
                <select
                  required
                  value={borrowForm.memberId || ''}
                  onChange={(e) =>
                    setBorrowForm({ ...borrowForm, memberId: Number(e.target.value) })
                  }
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                >
                  <option value="">-- ជ្រើសរើសសមាជិក --</option>
                  {members.map((m) => (
                    <option key={m.id} value={m.id}>
                      {m.memberNo} - {m.studentNameKm || m.staffNameKm} (កំពុងខ្ចី:{' '}
                      {m.activeBorrowsCount}/{m.maxBorrowLimit})
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">
                  ជ្រើសរើសសៀវភៅដែលត្រូវខ្ចី *
                </label>
                <select
                  required
                  value={borrowForm.bookId || ''}
                  onChange={(e) =>
                    setBorrowForm({ ...borrowForm, bookId: Number(e.target.value) })
                  }
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                >
                  <option value="">-- ជ្រើសរើសសៀវភៅ --</option>
                  {books.map((b) => (
                    <option key={b.id} value={b.id} disabled={b.availableCopies === 0}>
                      {b.title} {b.availableCopies === 0 ? '(អស់ពីស្តុក)' : `(សល់ ${b.availableCopies})`}
                    </option>
                  ))}
                </select>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-semibold text-gray-700 mb-1">
                    រយៈពេលខ្ចី (ថ្ងៃ) *
                  </label>
                  <input
                    type="number"
                    min={1}
                    max={60}
                    required
                    value={borrowForm.durationDays || 14}
                    onChange={(e) =>
                      setBorrowForm({
                        ...borrowForm,
                        durationDays: parseInt(e.target.value) || 14,
                      })
                    }
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold text-gray-700 mb-1">
                    កត់សម្គាល់បន្ថែម
                  </label>
                  <input
                    type="text"
                    placeholder="e.g. ខ្ចីស្រាវជ្រាវ"
                    value={borrowForm.note || ''}
                    onChange={(e) => setBorrowForm({ ...borrowForm, note: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                </div>
              </div>

              <div className="p-3 bg-amber-50 rounded-xl border border-amber-200 text-xs text-amber-800">
                <p>
                  * ការខ្ចីសៀវភៅនឹងកាត់បន្ថយចំនួនស្តុកសៀវភៅដែលអាចខ្ចីបាន (Available Copies) ដោយស្វ័យប្រវត្តិ។
                </p>
                <p className="mt-1">
                  * ប្រសិនបើសៀវភៅអស់ពីស្តុក ឬសមាជិកខ្ចីដល់កម្រិតកំណត់ ប្រព័ន្ធនឹងបដិសេធ។
                </p>
              </div>

              <div className="flex justify-end gap-3 pt-3">
                <button
                  type="button"
                  onClick={() => setIsBorrowModalOpen(false)}
                  className="px-4 py-2 border border-gray-300 text-gray-700 rounded-xl text-sm font-medium hover:bg-gray-50 transition"
                >
                  បោះបង់
                </button>
                <button
                  type="submit"
                  disabled={borrowMutation.isPending}
                  className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-xl text-sm font-semibold transition disabled:opacity-50"
                >
                  {borrowMutation.isPending ? 'កំពុងរក្សាទុក...' : 'យល់ព្រមខ្ចី'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* MODAL: RETURN BOOK */}
      {returningBorrow && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm p-4">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-xl space-y-4 font-battambang">
            <h3 className="text-base font-bold text-gray-900 flex items-center gap-2">
              <RotateCcw className="w-5 h-5 text-emerald-600" />
              កត់ត្រាការសងសៀវភៅត្រឡប់មកវិញ
            </h3>

            <div className="p-3 bg-gray-50 rounded-xl text-sm space-y-1">
              <p>
                សៀវភៅ: <span className="font-semibold">{returningBorrow.bookTitle}</span>
              </p>
              <p>
                អ្នកខ្ចី: <span className="font-semibold">{returningBorrow.borrowerNameKm}</span>
              </p>
              <p className="text-xs text-gray-500">
                ថ្ងៃកំណត់សង: {returningBorrow.dueAt ? returningBorrow.dueAt.split('T')[0] : '-'}
              </p>
              {returningBorrow.daysOverdue > 0 && (
                <p className="text-xs text-rose-600 font-bold">
                  ហួសកំណត់ {returningBorrow.daysOverdue} ថ្ងៃ (ប្រាក់ពិន័យ: ${returningBorrow.fineAmount.toFixed(2)})
                </p>
              )}
            </div>

            <div>
              <label className="block text-xs font-semibold text-gray-700 mb-1">
                ប្រាក់ពិន័យសរុបដែលបានទទួល ($)
              </label>
              <input
                type="number"
                step="0.01"
                min="0"
                value={returnFine}
                onChange={(e) => setReturnFine(parseFloat(e.target.value) || 0)}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-emerald-500"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold text-gray-700 mb-1">
                កំណត់សម្គាល់ពេលសង (Note)
              </label>
              <input
                type="text"
                placeholder="e.g. សៀវភៅនៅល្អ គ្មានខូចខាត"
                value={returnNote}
                onChange={(e) => setReturnNote(e.target.value)}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-emerald-500"
              />
            </div>

            <div className="flex justify-end gap-3 pt-2">
              <button
                type="button"
                onClick={() => setReturningBorrow(null)}
                className="px-4 py-2 border border-gray-300 text-gray-700 rounded-xl text-sm font-medium hover:bg-gray-50 transition"
              >
                បោះបង់
              </button>
              <button
                type="button"
                disabled={returnMutation.isPending}
                onClick={() =>
                  returnMutation.mutate({
                    id: returningBorrow.id,
                    req: { fineAmount: returnFine, note: returnNote },
                  })
                }
                className="px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white rounded-xl text-sm font-semibold transition disabled:opacity-50"
              >
                {returnMutation.isPending ? 'កំពុងរក្សាទុក...' : 'យល់ព្រមទទួលសង'}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* MODAL: ADD MEMBER */}
      {isAddMemberModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm p-4 overflow-y-auto">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-xl space-y-4 font-battambang">
            <div className="flex items-center justify-between border-b border-gray-200 pb-3">
              <h3 className="font-bold text-gray-900">ចុះឈ្មោះសមាជិកបណ្ណាល័យថ្មី</h3>
              <button
                onClick={() => setIsAddMemberModalOpen(false)}
                className="text-gray-400 hover:text-gray-600"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <form
              onSubmit={(e) => {
                e.preventDefault();
                createMemberMutation.mutate(memberForm);
              }}
              className="space-y-4"
            >
              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">
                  ប្រភេទសមាជិក *
                </label>
                <div className="flex gap-4">
                  <label className="flex items-center gap-2 cursor-pointer">
                    <input
                      type="radio"
                      name="mType"
                      checked={memberForm.memberType === 'STUDENT'}
                      onChange={() =>
                        setMemberForm({ ...memberForm, memberType: 'STUDENT', staffId: undefined })
                      }
                      className="text-blue-600"
                    />
                    <span className="text-sm">សិស្ស (Student)</span>
                  </label>
                  <label className="flex items-center gap-2 cursor-pointer">
                    <input
                      type="radio"
                      name="mType"
                      checked={memberForm.memberType === 'STAFF'}
                      onChange={() =>
                        setMemberForm({ ...memberForm, memberType: 'STAFF', studentId: undefined })
                      }
                      className="text-blue-600"
                    />
                    <span className="text-sm">បុគ្គលិក (Staff)</span>
                  </label>
                </div>
              </div>

              {memberForm.memberType === 'STUDENT' ? (
                <div>
                  <label className="block text-xs font-semibold text-gray-700 mb-1">
                    ជ្រើសរើសសិស្ស *
                  </label>
                  <select
                    required
                    value={memberForm.studentId || ''}
                    onChange={(e) =>
                      setMemberForm({ ...memberForm, studentId: Number(e.target.value) })
                    }
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                  >
                    <option value="">-- ជ្រើសរើសសិស្ស --</option>
                    {studentsList.map((s) => (
                      <option key={s.id} value={s.id}>
                        {s.code} - {s.nameKm}
                      </option>
                    ))}
                  </select>
                </div>
              ) : (
                <div>
                  <label className="block text-xs font-semibold text-gray-700 mb-1">
                    ជ្រើសរើសបុគ្គលិក *
                  </label>
                  <select
                    required
                    value={memberForm.staffId || ''}
                    onChange={(e) =>
                      setMemberForm({ ...memberForm, staffId: Number(e.target.value) })
                    }
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                  >
                    <option value="">-- ជ្រើសរើសបុគ្គលិក --</option>
                    {staffList.map((st) => (
                      <option key={st.id} value={st.id}>
                        {st.code} - {st.nameKm}
                      </option>
                    ))}
                  </select>
                </div>
              )}

              <div>
                <label className="block text-xs font-semibold text-gray-700 mb-1">
                  ចំនួនអតិបរមាដែលអាចខ្ចីបាន (Max Borrow Limit) *
                </label>
                <input
                  type="number"
                  min={1}
                  max={10}
                  required
                  value={memberForm.maxBorrowLimit || 3}
                  onChange={(e) =>
                    setMemberForm({
                      ...memberForm,
                      maxBorrowLimit: parseInt(e.target.value) || 3,
                    })
                  }
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                />
              </div>

              <div className="flex justify-end gap-3 pt-3">
                <button
                  type="button"
                  onClick={() => setIsAddMemberModalOpen(false)}
                  className="px-4 py-2 border border-gray-300 text-gray-700 rounded-xl text-sm font-medium hover:bg-gray-50 transition"
                >
                  បោះបង់
                </button>
                <button
                  type="submit"
                  disabled={createMemberMutation.isPending}
                  className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-xl text-sm font-semibold transition disabled:opacity-50"
                >
                  {createMemberMutation.isPending ? 'កំពុងចុះឈ្មោះ...' : 'ចុះឈ្មោះសមាជិក'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
export default LibraryPage;
