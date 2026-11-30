import React, { useState, useMemo } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  ShoppingCart,
  Package,
  Layers,
  ArrowRightLeft,
  Clock,
  DollarSign,
  Plus,
  Minus,
  Trash2,
  Search,
  CheckCircle2,
  AlertCircle,
  X,
  Printer,
  Barcode,
  Users,
  CreditCard,
  QrCode,
  Banknote,
  RotateCcw,
  Sparkles,
  TrendingDown,
  Building2,
  Tag,
} from 'lucide-react';
import { inventoryApi } from '../../api/inventory';
import { posApi } from '../../api/pos';
import { reportsApi } from '../../api/reports';
import { studentsApi } from '../../api/students';
import {
  ItemDto,
  ItemCategoryDto,
  SupplierDto,
  StockMovementDto,
  CashShiftDto,
  PosSaleDto,
  PosReceiptDto,
  CreateItemRequest,
  CreateStockMovementRequest,
  OpenCashShiftRequest,
  CloseCashShiftRequest,
  CreateExpenseRequest,
  StudentDto,
} from '../../types';

interface CartItem {
  item: ItemDto;
  qty: number;
  discount: number;
}

export const InventoryPosPage: React.FC = () => {
  const queryClient = useQueryClient();

  // Tabs: 'pos' | 'warehouse' | 'movements' | 'shifts' | 'expenses'
  const [activeTab, setActiveTab] = useState<'pos' | 'warehouse' | 'movements' | 'shifts' | 'expenses'>('pos');

  // Notification Banner
  const [notification, setNotification] = useState<{ type: 'success' | 'error'; message: string } | null>(null);

  // --------------------------------------------------------------------------
  // QUERIES: Items, Categories, Suppliers, Shifts, Students
  // --------------------------------------------------------------------------
  const { data: items = [], refetch: refetchItems } = useQuery({
    queryKey: ['inventory', 'items'],
    queryFn: () => inventoryApi.getItems(),
  });

  const { data: categories = [] } = useQuery({
    queryKey: ['inventory', 'categories'],
    queryFn: () => inventoryApi.getCategories(),
  });

  const { data: suppliers = [] } = useQuery({
    queryKey: ['inventory', 'suppliers'],
    queryFn: () => inventoryApi.getSuppliers(),
  });

  const { data: currentShift, refetch: refetchShift } = useQuery({
    queryKey: ['pos', 'currentShift'],
    queryFn: () => posApi.getCurrentShift(),
  });

  const { data: allShifts = [] } = useQuery({
    queryKey: ['pos', 'shifts'],
    queryFn: () => posApi.getAllShifts(),
    enabled: activeTab === 'shifts',
  });

  const { data: salesHistory = [], refetch: refetchSales } = useQuery({
    queryKey: ['pos', 'sales'],
    queryFn: () => posApi.getAllSales(),
    enabled: activeTab === 'pos',
  });

  const { data: movements = [], refetch: refetchMovements } = useQuery({
    queryKey: ['inventory', 'movements'],
    queryFn: () => inventoryApi.getMovements(),
    enabled: activeTab === 'movements',
  });

  const { data: expenses = [], refetch: refetchExpenses } = useQuery({
    queryKey: ['finance', 'expenses'],
    queryFn: () => reportsApi.getExpenses(),
    enabled: activeTab === 'expenses',
  });

  const { data: studentsData } = useQuery({
    queryKey: ['students', 'pos'],
    queryFn: () => studentsApi.searchStudents({ size: 100 }),
    enabled: activeTab === 'pos',
  });
  const studentsList: StudentDto[] = studentsData?.content || [];

  // ==========================================================================
  // TAB 1: POS STATE & CART
  // ==========================================================================
  const [cart, setCart] = useState<CartItem[]>([]);
  const [selectedStudentId, setSelectedStudentId] = useState<number | null>(null);
  const [posSearch, setPosSearch] = useState<string>('');
  const [posCategoryFilter, setPosCategoryFilter] = useState<number | null>(null);
  const [extraDiscount, setExtraDiscount] = useState<number>(0);

  // Pay Modal State
  const [showPayModal, setShowPayModal] = useState<boolean>(false);
  const [payMethod, setPayMethod] = useState<'CASH' | 'BANK' | 'QR'>('CASH');
  const [amountPaidInput, setAmountPaidInput] = useState<string>('');
  const [saleNotes, setSaleNotes] = useState<string>('');

  // Receipt Modal State
  const [receiptData, setReceiptData] = useState<PosReceiptDto | null>(null);

  // Void Sale Modal State
  const [voidingSaleId, setVoidingSaleId] = useState<number | null>(null);
  const [voidReason, setVoidReason] = useState<string>('');

  // Filtered Items for POS
  const filteredPosItems = useMemo(() => {
    return items.filter((i) => {
      if (posCategoryFilter && i.categoryId !== posCategoryFilter) return false;
      if (posSearch.trim()) {
        const q = posSearch.toLowerCase();
        const matchName = i.nameKm.toLowerCase().includes(q) || (i.nameEn && i.nameEn.toLowerCase().includes(q));
        const matchSku = i.sku.toLowerCase().includes(q);
        const matchBarcode = i.barcode && i.barcode.includes(q);
        return matchName || matchSku || matchBarcode;
      }
      return true;
    });
  }, [items, posCategoryFilter, posSearch]);

  // Cart Calculations
  const cartSubtotal = useMemo(() => {
    return cart.reduce((sum, ci) => sum + ci.item.price * ci.qty, 0);
  }, [cart]);

  const cartTotalDiscount = useMemo(() => {
    const lineDiscounts = cart.reduce((sum, ci) => sum + (ci.discount || 0), 0);
    return lineDiscounts + (extraDiscount || 0);
  }, [cart, extraDiscount]);

  const cartTotal = useMemo(() => {
    const t = cartSubtotal - cartTotalDiscount;
    return t > 0 ? t : 0;
  }, [cartSubtotal, cartTotalDiscount]);

  const cartTotalKhr = useMemo(() => {
    return Math.round(cartTotal * 4100);
  }, [cartTotal]);

  const addToCart = (item: ItemDto) => {
    if (item.stockQty <= 0) {
      setNotification({ type: 'error', message: `ទំនិញ '${item.nameKm}' អស់ពីស្តុកហើយ!` });
      return;
    }

    setCart((prev) => {
      const idx = prev.findIndex((ci) => ci.item.id === item.id);
      if (idx >= 0) {
        const cur = prev[idx];
        if (cur.qty >= item.stockQty) {
          setNotification({
            type: 'error',
            message: `មិនអាចបន្ថែមលើសពីចំនួនក្នុងស្តុក (${item.stockQty} ${item.unit}) បានទេ!`,
          });
          return prev;
        }
        const updated = [...prev];
        updated[idx] = { ...cur, qty: cur.qty + 1 };
        return updated;
      } else {
        return [...prev, { item, qty: 1, discount: 0 }];
      }
    });
  };

  const updateCartQty = (itemId: number, newQty: number) => {
    if (newQty <= 0) {
      removeFromCart(itemId);
      return;
    }
    const cartItem = cart.find((ci) => ci.item.id === itemId);
    if (cartItem && newQty > cartItem.item.stockQty) {
      setNotification({
        type: 'error',
        message: `មិនអាចបន្ថែមលើសពីចំនួនក្នុងស្តុក (${cartItem.item.stockQty} ${cartItem.item.unit}) បានទេ!`,
      });
      return;
    }
    setCart((prev) =>
      prev.map((ci) => (ci.item.id === itemId ? { ...ci, qty: newQty } : ci))
    );
  };

  const removeFromCart = (itemId: number) => {
    setCart((prev) => prev.filter((ci) => ci.item.id !== itemId));
  };

  const clearCart = () => {
    setCart([]);
    setExtraDiscount(0);
    setSelectedStudentId(null);
    setSaleNotes('');
  };

  // Open Pay Modal
  const handleOpenPayModal = () => {
    if (cart.length === 0) {
      setNotification({ type: 'error', message: 'សូមជ្រើសរើសទំនិញដាក់ក្នុងកន្ត្រកជាមុនសិន!' });
      return;
    }
    setAmountPaidInput(cartTotal.toFixed(2));
    setShowPayModal(true);
  };

  // Submit Sale Mutation
  const saleMutation = useMutation({
    mutationFn: (req: any) => posApi.createSale(req),
    onSuccess: (savedSale: PosSaleDto) => {
      queryClient.invalidateQueries({ queryKey: ['inventory'] });
      queryClient.invalidateQueries({ queryKey: ['pos'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      clearCart();
      setShowPayModal(false);
      setNotification({
        type: 'success',
        message: `ការលក់ ${savedSale.saleNo} ទទួលបានជោគជ័យ! ស្តុកត្រូវបានកាត់ស្វ័យប្រវត្តិ។`,
      });
      // Fetch receipt for display
      posApi.getReceipt(savedSale.id).then((receipt) => {
        setReceiptData(receipt);
      });
    },
    onError: (err: any) => {
      setNotification({
        type: 'error',
        message: err.response?.data?.messageKh || 'មិនអាចកត់ត្រាការលក់បានឡើយ!',
      });
    },
  });

  const handleConfirmPayment = () => {
    const paidVal = parseFloat(amountPaidInput);
    if (isNaN(paidVal) || paidVal < cartTotal) {
      setNotification({
        type: 'error',
        message: `ចំនួនទឹកប្រាក់បង់ ($${paidVal || 0}) មិនគ្រប់គ្រាន់នឹងតម្លៃសរុប ($${cartTotal.toFixed(2)}) ឡើយ!`,
      });
      return;
    }

    const payload = {
      shiftId: currentShift ? currentShift.id : undefined,
      studentId: selectedStudentId || undefined,
      items: cart.map((ci) => ({
        itemId: ci.item.id,
        qty: ci.qty,
        discount: ci.discount || 0,
      })),
      discount: extraDiscount || 0,
      paid: paidVal,
      paymentMethod: payMethod,
      notes: saleNotes,
    };

    saleMutation.mutate(payload);
  };

  // Void Sale Mutation
  const voidMutation = useMutation({
    mutationFn: ({ id, reason }: { id: number; reason: string }) =>
      posApi.voidSale(id, { reason }),
    onSuccess: (res: PosSaleDto) => {
      queryClient.invalidateQueries({ queryKey: ['inventory'] });
      queryClient.invalidateQueries({ queryKey: ['pos'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      setVoidingSaleId(null);
      setVoidReason('');
      setNotification({
        type: 'success',
        message: `លុបចោលវិក្កយបត្រ ${res.saleNo} ជោគជ័យ! ស្តុកត្រូវបានសងត្រឡប់មកវិញ។`,
      });
    },
    onError: (err: any) => {
      setNotification({
        type: 'error',
        message: err.response?.data?.messageKh || 'មិនអាចលុបចោលវិក្កយបត្របានទេ!',
      });
    },
  });

  // ==========================================
  // TAB 2: WAREHOUSE & ITEMS STATE
  // ==========================================
  const [itemSearch, setItemSearch] = useState<string>('');
  const [selectedCatFilter, setSelectedCatFilter] = useState<number | null>(null);
  const [onlyLowStock, setOnlyLowStock] = useState<boolean>(false);
  const [showItemModal, setShowItemModal] = useState<boolean>(false);
  const [itemForm, setItemForm] = useState<CreateItemRequest>({
    sku: '',
    barcode: '',
    nameKm: '',
    nameEn: '',
    categoryId: 1,
    unit: 'កំប្លេ',
    costPrice: 0,
    price: 0,
    initialStock: 0,
    minQty: 5,
    isActive: 1,
  });

  const filteredWarehouseItems = useMemo(() => {
    return items.filter((i) => {
      if (onlyLowStock && !i.lowStock) return false;
      if (selectedCatFilter && i.categoryId !== selectedCatFilter) return false;
      if (itemSearch.trim()) {
        const q = itemSearch.toLowerCase();
        return (
          i.nameKm.toLowerCase().includes(q) ||
          (i.nameEn && i.nameEn.toLowerCase().includes(q)) ||
          i.sku.toLowerCase().includes(q) ||
          (i.barcode && i.barcode.includes(q))
        );
      }
      return true;
    });
  }, [items, onlyLowStock, selectedCatFilter, itemSearch]);

  const itemMutation = useMutation({
    mutationFn: (req: CreateItemRequest) => inventoryApi.createItem(req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['inventory'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      setShowItemModal(false);
      setNotification({ type: 'success', message: 'បង្កើតទំនិញថ្មីជោគជ័យ!' });
    },
    onError: (err: any) => {
      setNotification({
        type: 'error',
        message: err.response?.data?.messageKh || 'មិនអាចបង្កើតទំនិញបានទេ!',
      });
    },
  });

  // ==========================================
  // TAB 3: STOCK MOVEMENTS MODAL
  // ==========================================
  const [showMovementModal, setShowMovementModal] = useState<boolean>(false);
  const [movementForm, setMovementForm] = useState<CreateStockMovementRequest>({
    itemId: items.length > 0 ? items[0].id : 1,
    movementType: 'IN',
    qty: 10,
    note: '',
  });

  const movementMutation = useMutation({
    mutationFn: (req: CreateStockMovementRequest) => inventoryApi.recordMovement(req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['inventory'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      setShowMovementModal(false);
      setNotification({ type: 'success', message: 'កត់ត្រាចលនាស្តុកជោគជ័យ!' });
    },
    onError: (err: any) => {
      setNotification({
        type: 'error',
        message: err.response?.data?.messageKh || 'មិនអាចកត់ត្រាចលនាស្តុកបានទេ!',
      });
    },
  });

  // ==========================================
  // TAB 4: CASH SHIFTS MODALS
  // ==========================================
  const [showOpenShiftModal, setShowOpenShiftModal] = useState<boolean>(false);
  const [openShiftForm, setOpenShiftForm] = useState<OpenCashShiftRequest>({
    openingCash: 50.0,
    note: '',
  });

  const [showCloseShiftModal, setShowCloseShiftModal] = useState<boolean>(false);
  const [closeCountedCash, setCloseCountedCash] = useState<string>('');
  const [closeShiftNote, setCloseShiftNote] = useState<string>('');

  const openShiftMutation = useMutation({
    mutationFn: (req: OpenCashShiftRequest) => posApi.openShift(req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['pos'] });
      setShowOpenShiftModal(false);
      setNotification({ type: 'success', message: 'បើកវេនគិតលុយថ្មីជោគជ័យ!' });
    },
    onError: (err: any) => {
      setNotification({
        type: 'error',
        message: err.response?.data?.messageKh || 'មិនអាចបើកវេនបានទេ!',
      });
    },
  });

  const closeShiftMutation = useMutation({
    mutationFn: ({ id, req }: { id: number; req: CloseCashShiftRequest }) =>
      posApi.closeShift(id, req),
    onSuccess: (res: CashShiftDto) => {
      queryClient.invalidateQueries({ queryKey: ['pos'] });
      setShowCloseShiftModal(false);
      const diff = res.differenceAmount || 0;
      const diffText =
        diff === 0
          ? 'ប្រាក់រាប់ត្រូវគ្នាឥតខ្ចោះ!'
          : diff > 0
          ? `ប្រាក់រាប់លើសចំនួន $${diff.toFixed(2)}`
          : `ប្រាក់រាប់ខ្វះចំនួន $${Math.abs(diff).toFixed(2)}`;
      setNotification({
        type: 'success',
        message: `បិទវេនគិតលុយជោគជ័យ! (${diffText})`,
      });
    },
    onError: (err: any) => {
      setNotification({
        type: 'error',
        message: err.response?.data?.messageKh || 'មិនអាចបិទវេនបានទេ!',
      });
    },
  });

  // ==========================================
  // TAB 5: EXPENSES STATE
  // ==========================================
  const [showExpenseModal, setShowExpenseModal] = useState<boolean>(false);
  const [expenseForm, setExpenseForm] = useState<CreateExpenseRequest>({
    category: 'UTILITY',
    amount: 10.0,
    currency: 'USD',
    expenseDate: new Date().toISOString().split('T')[0],
    description: '',
    approvedBy: 'នាយកសាលា',
  });

  const expenseMutation = useMutation({
    mutationFn: (req: CreateExpenseRequest) => reportsApi.createExpense(req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['finance'] });
      queryClient.invalidateQueries({ queryKey: ['menuCounts'] });
      setShowExpenseModal(false);
      setNotification({ type: 'success', message: 'កត់ត្រាចំណាយថ្មីជោគជ័យ!' });
    },
    onError: (err: any) => {
      setNotification({
        type: 'error',
        message: err.response?.data?.messageKh || 'មិនអាចកត់ត្រាចំណាយបានទេ!',
      });
    },
  });

  return (
    <div className="space-y-6">
      {/* Top Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 bg-white p-6 rounded-2xl shadow-sm border border-gray-100 print:hidden">
        <div>
          <div className="flex items-center gap-3 mb-1">
            <span className="p-2.5 bg-blue-50 text-blue-700 rounded-xl">
              <Package className="w-6 h-6" />
            </span>
            <div>
              <h1 className="text-xl font-khmer font-bold text-gray-900">
                ផ្ទាំងគិតលុយ & គ្រប់គ្រងឃ្លាំងសាលារៀន (POS & Inventory)
              </h1>
              <p className="text-xs text-gray-500 font-khmer">
                លក់សម្ភារៈសាលា កាត់ស្តុកស្វ័យប្រវត្តិ គ្រប់គ្រងវេនគិតលុយ និងចលនាស្តុក
              </p>
            </div>
          </div>
        </div>

        {/* Current Shift Pill & Quick Actions */}
        <div className="flex flex-wrap items-center gap-3">
          {currentShift ? (
            <div className="flex items-center gap-2 px-3 py-1.5 bg-emerald-50 border border-emerald-200 rounded-xl text-xs font-khmer">
              <span className="w-2.5 h-2.5 rounded-full bg-emerald-500 animate-pulse"></span>
              <span className="font-semibold text-emerald-800">
                វេនកំពុងបើក៖ លុយដើមគ្រា ${currentShift.openingCash.toFixed(2)}
              </span>
              <button
                onClick={() => {
                  setCloseCountedCash(
                    (currentShift.openingCash + (currentShift.cashSales || 0)).toFixed(2)
                  );
                  setShowCloseShiftModal(true);
                }}
                className="ml-2 px-2 py-0.5 bg-emerald-600 hover:bg-emerald-700 text-white rounded-lg text-[11px] font-semibold transition"
              >
                បិទវេន
              </button>
            </div>
          ) : (
            <button
              onClick={() => setShowOpenShiftModal(true)}
              className="px-3.5 py-2 bg-amber-500 hover:bg-amber-600 text-white font-khmer font-semibold text-xs rounded-xl shadow-sm transition flex items-center gap-1.5"
            >
              <Clock className="w-4 h-4" />
              <span>បើកវេនគិតលុយថ្មី</span>
            </button>
          )}

          {activeTab === 'warehouse' && (
            <button
              onClick={() => {
                setItemForm({
                  sku: `SKU-${Date.now().toString().slice(-6)}`,
                  barcode: '',
                  nameKm: '',
                  nameEn: '',
                  categoryId: categories.length > 0 ? categories[0].id : 1,
                  unit: 'កំប្លេ',
                  costPrice: 0,
                  price: 0,
                  initialStock: 10,
                  minQty: 5,
                  isActive: 1,
                });
                setShowItemModal(true);
              }}
              className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white font-khmer font-semibold text-xs rounded-xl shadow-sm transition flex items-center gap-1.5"
            >
              <Plus className="w-4 h-4" />
              <span>បង្កើតទំនិញថ្មី</span>
            </button>
          )}

          {activeTab === 'movements' && (
            <button
              onClick={() => {
                setMovementForm({
                  itemId: items.length > 0 ? items[0].id : 1,
                  movementType: 'IN',
                  qty: 10,
                  note: '',
                });
                setShowMovementModal(true);
              }}
              className="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white font-khmer font-semibold text-xs rounded-xl shadow-sm transition flex items-center gap-1.5"
            >
              <Plus className="w-4 h-4" />
              <span>កត់ត្រាចលនាស្តុក</span>
            </button>
          )}

          {activeTab === 'expenses' && (
            <button
              onClick={() => {
                setExpenseForm({
                  category: 'UTILITY',
                  amount: 25.0,
                  currency: 'USD',
                  expenseDate: new Date().toISOString().split('T')[0],
                  description: '',
                  approvedBy: 'នាយកសាលា',
                });
                setShowExpenseModal(true);
              }}
              className="px-4 py-2 bg-purple-600 hover:bg-purple-700 text-white font-khmer font-semibold text-xs rounded-xl shadow-sm transition flex items-center gap-1.5"
            >
              <Plus className="w-4 h-4" />
              <span>កត់ត្រាចំណាយថ្មី</span>
            </button>
          )}
        </div>
      </div>

      {/* Notification */}
      {notification && (
        <div
          className={`flex items-center justify-between p-4 rounded-xl border print:hidden ${
            notification.type === 'success'
              ? 'bg-emerald-50 border-emerald-200 text-emerald-800'
              : 'bg-red-50 border-red-200 text-red-800'
          }`}
        >
          <div className="flex items-center gap-3">
            {notification.type === 'success' ? (
              <CheckCircle2 className="w-5 h-5 text-emerald-600" />
            ) : (
              <AlertCircle className="w-5 h-5 text-red-600" />
            )}
            <span className="text-sm font-khmer">{notification.message}</span>
          </div>
          <button
            onClick={() => setNotification(null)}
            className="text-gray-400 hover:text-gray-600 transition"
          >
            <X className="w-4 h-4" />
          </button>
        </div>
      )}

      {/* Navigation Tabs */}
      <div className="flex border-b border-gray-200 bg-white px-6 rounded-t-2xl shadow-sm print:hidden overflow-x-auto">
        <button
          onClick={() => setActiveTab('pos')}
          className={`py-4 px-4 font-khmer font-semibold text-sm border-b-2 transition flex items-center gap-2 whitespace-nowrap ${
            activeTab === 'pos'
              ? 'border-blue-600 text-blue-700'
              : 'border-transparent text-gray-500 hover:text-gray-700'
          }`}
        >
          <ShoppingCart className="w-4 h-4" />
          <span>ផ្ទាំងគិតលុយ (POS Screen)</span>
        </button>

        <button
          onClick={() => setActiveTab('warehouse')}
          className={`py-4 px-4 font-khmer font-semibold text-sm border-b-2 transition flex items-center gap-2 whitespace-nowrap ${
            activeTab === 'warehouse'
              ? 'border-blue-600 text-blue-700'
              : 'border-transparent text-gray-500 hover:text-gray-700'
          }`}
        >
          <Package className="w-4 h-4" />
          <span>ទំនិញ & ស្តុក ({items.length})</span>
        </button>

        <button
          onClick={() => setActiveTab('movements')}
          className={`py-4 px-4 font-khmer font-semibold text-sm border-b-2 transition flex items-center gap-2 whitespace-nowrap ${
            activeTab === 'movements'
              ? 'border-blue-600 text-blue-700'
              : 'border-transparent text-gray-500 hover:text-gray-700'
          }`}
        >
          <ArrowRightLeft className="w-4 h-4" />
          <span>ចលនាស្តុក (Movements)</span>
        </button>

        <button
          onClick={() => setActiveTab('shifts')}
          className={`py-4 px-4 font-khmer font-semibold text-sm border-b-2 transition flex items-center gap-2 whitespace-nowrap ${
            activeTab === 'shifts'
              ? 'border-blue-600 text-blue-700'
              : 'border-transparent text-gray-500 hover:text-gray-700'
          }`}
        >
          <Clock className="w-4 h-4" />
          <span>វេនគិតលុយ (Cash Shifts)</span>
        </button>

        <button
          onClick={() => setActiveTab('expenses')}
          className={`py-4 px-4 font-khmer font-semibold text-sm border-b-2 transition flex items-center gap-2 whitespace-nowrap ${
            activeTab === 'expenses'
              ? 'border-blue-600 text-blue-700'
              : 'border-transparent text-gray-500 hover:text-gray-700'
          }`}
        >
          <TrendingDown className="w-4 h-4" />
          <span>ការចំណាយទូទៅ (Expenses)</span>
        </button>
      </div>

      {/* ==================================================================== */}
      {/* TAB 1: POS SCREEN                                                    */}
      {/* ==================================================================== */}
      {activeTab === 'pos' && (
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
          {/* Left Column: Items Catalog (8 Cols) */}
          <div className="lg:col-span-7 xl:col-span-8 space-y-4">
            {/* Search and Category Filter Bar */}
            <div className="bg-white p-4 rounded-2xl shadow-sm border border-gray-100 space-y-3 font-khmer">
              <div className="relative">
                <Search className="w-4 h-4 absolute left-3 top-3 text-gray-400" />
                <input
                  type="text"
                  placeholder="ស្កេន Barcode ឬស្វែងរកទំនិញតាមឈ្មោះ/SKU..."
                  value={posSearch}
                  onChange={(e) => setPosSearch(e.target.value)}
                  onKeyDown={(e) => {
                    if (e.key === 'Enter' && filteredPosItems.length > 0) {
                      addToCart(filteredPosItems[0]);
                      setPosSearch('');
                    }
                  }}
                  className="w-full pl-9 pr-4 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs focus:outline-none focus:ring-2 focus:ring-blue-500"
                />
              </div>

              {/* Category Pills */}
              <div className="flex items-center gap-2 overflow-x-auto pb-1 text-xs">
                <button
                  type="button"
                  onClick={() => setPosCategoryFilter(null)}
                  className={`px-3 py-1.5 rounded-xl font-semibold transition whitespace-nowrap ${
                    posCategoryFilter === null
                      ? 'bg-blue-600 text-white shadow-sm'
                      : 'bg-gray-100 text-gray-600 hover:bg-gray-200'
                  }`}
                >
                  ទាំងអស់ ({items.length})
                </button>
                {categories.map((c) => (
                  <button
                    key={c.id}
                    type="button"
                    onClick={() => setPosCategoryFilter(c.id)}
                    className={`px-3 py-1.5 rounded-xl font-semibold transition whitespace-nowrap ${
                      posCategoryFilter === c.id
                        ? 'bg-blue-600 text-white shadow-sm'
                        : 'bg-gray-100 text-gray-600 hover:bg-gray-200'
                    }`}
                  >
                    {c.nameKm}
                  </button>
                ))}
              </div>
            </div>

            {/* Items Grid */}
            <div className="grid grid-cols-2 sm:grid-cols-3 xl:grid-cols-4 gap-4 font-khmer">
              {filteredPosItems.map((item) => (
                <div
                  key={item.id}
                  onClick={() => addToCart(item)}
                  className={`bg-white p-4 rounded-2xl border transition text-left cursor-pointer flex flex-col justify-between select-none ${
                    item.stockQty <= 0
                      ? 'border-gray-200 opacity-50 cursor-not-allowed'
                      : 'border-gray-100 hover:border-blue-400 hover:shadow-md'
                  }`}
                >
                  <div>
                    <div className="flex items-center justify-between mb-2">
                      <span className="text-[10px] font-mono text-gray-500 bg-gray-100 px-2 py-0.5 rounded-md">
                        {item.sku}
                      </span>
                      {item.lowStock ? (
                        <span className="text-[10px] bg-red-50 text-red-700 font-semibold px-2 py-0.5 rounded-md">
                          សល់ {item.stockQty} {item.unit}
                        </span>
                      ) : (
                        <span className="text-[10px] bg-emerald-50 text-emerald-700 font-semibold px-2 py-0.5 rounded-md">
                          ស្តុក {item.stockQty}
                        </span>
                      )}
                    </div>
                    <h3 className="font-bold text-gray-800 text-xs line-clamp-2 mb-1">
                      {item.nameKm}
                    </h3>
                    <p className="text-[11px] text-gray-400">{item.categoryNameKm || 'ទូទៅ'}</p>
                  </div>

                  <div className="mt-3 pt-3 border-t border-gray-50 flex items-center justify-between">
                    <span className="text-sm font-bold text-blue-700 font-mono">
                      ${item.price.toFixed(2)}
                    </span>
                    <button
                      type="button"
                      disabled={item.stockQty <= 0}
                      className="p-1.5 bg-blue-50 hover:bg-blue-600 hover:text-white text-blue-700 rounded-lg transition"
                    >
                      <Plus className="w-4 h-4" />
                    </button>
                  </div>
                </div>
              ))}
            </div>

            {filteredPosItems.length === 0 && (
              <div className="bg-white p-12 text-center rounded-2xl border border-gray-100 font-khmer text-gray-400">
                រកមិនឃើញទំនិញដែលត្រូវនឹងការស្វែងរកឡើយ
              </div>
            )}
          </div>

          {/* Right Column: Cart & Checkout (4 Cols) */}
          <div className="lg:col-span-5 xl:col-span-4 space-y-4">
            <div className="bg-white p-5 rounded-2xl shadow-sm border border-gray-100 font-khmer flex flex-col justify-between h-full min-h-[500px]">
              <div>
                <div className="flex items-center justify-between pb-3 border-b border-gray-100 mb-4">
                  <div className="flex items-center gap-2">
                    <ShoppingCart className="w-5 h-5 text-blue-600" />
                    <h2 className="font-bold text-gray-800 text-sm">កន្ត្រកទំនិញ ({cart.length})</h2>
                  </div>
                  {cart.length > 0 && (
                    <button
                      onClick={clearCart}
                      className="text-xs text-red-500 hover:text-red-700 flex items-center gap-1"
                    >
                      <Trash2 className="w-3.5 h-3.5" />
                      <span>សម្អាត</span>
                    </button>
                  )}
                </div>

                {/* Customer / Student Selector (Optional) */}
                <div className="mb-4">
                  <label className="block text-[11px] font-semibold text-gray-600 mb-1">
                    អតិថិជន / សិស្ស (ជម្រើសបន្ថែម)៖
                  </label>
                  <select
                    value={selectedStudentId || ''}
                    onChange={(e) => setSelectedStudentId(e.target.value ? parseInt(e.target.value) : null)}
                    className="w-full px-3 py-1.5 bg-gray-50 border border-gray-200 rounded-xl text-xs font-khmer focus:outline-none focus:ring-1 focus:ring-blue-500"
                  >
                    <option value="">-- ភ្ញៀវទូទៅ (Walk-in Customer) --</option>
                    {studentsList.map((s) => (
                      <option key={s.id} value={s.id}>
                        {s.code} - {s.nameKm} ({s.currentClassName || 'គ្មានថ្នាក់'})
                      </option>
                    ))}
                  </select>
                </div>

                {/* Cart Items List */}
                <div className="space-y-2 max-h-[320px] overflow-y-auto pr-1">
                  {cart.length === 0 ? (
                    <div className="py-12 text-center text-gray-400 text-xs">
                      <ShoppingCart className="w-8 h-8 mx-auto mb-2 text-gray-300" />
                      កន្ត្រកទទេស្អាត! សូមចុចលើទំនិញដើម្បីបន្ថែម
                    </div>
                  ) : (
                    cart.map((ci) => (
                      <div
                        key={ci.item.id}
                        className="p-2.5 bg-gray-50 border border-gray-100 rounded-xl flex items-center justify-between text-xs"
                      >
                        <div className="flex-1 pr-2">
                          <div className="font-bold text-gray-800 line-clamp-1">{ci.item.nameKm}</div>
                          <div className="text-gray-400 font-mono text-[11px]">
                            ${ci.item.price.toFixed(2)} / {ci.item.unit}
                          </div>
                        </div>

                        {/* Quantity Controls */}
                        <div className="flex items-center gap-1.5">
                          <button
                            type="button"
                            onClick={() => updateCartQty(ci.item.id, ci.qty - 1)}
                            className="p-1 bg-white border border-gray-200 hover:bg-gray-100 rounded-lg text-gray-700"
                          >
                            <Minus className="w-3 h-3" />
                          </button>
                          <span className="w-7 text-center font-bold font-mono text-xs">{ci.qty}</span>
                          <button
                            type="button"
                            onClick={() => updateCartQty(ci.item.id, ci.qty + 1)}
                            className="p-1 bg-white border border-gray-200 hover:bg-gray-100 rounded-lg text-gray-700"
                          >
                            <Plus className="w-3 h-3" />
                          </button>
                          <span className="w-16 text-right font-bold text-gray-900 font-mono">
                            ${(ci.item.price * ci.qty).toFixed(2)}
                          </span>
                          <button
                            type="button"
                            onClick={() => removeFromCart(ci.item.id)}
                            className="p-1 text-gray-400 hover:text-red-600 rounded-lg ml-1"
                          >
                            <X className="w-3.5 h-3.5" />
                          </button>
                        </div>
                      </div>
                    ))
                  )}
                </div>
              </div>

              {/* Order Summary & Checkout */}
              <div className="pt-4 border-t border-gray-100 mt-4 space-y-3">
                <div className="flex items-center justify-between text-xs text-gray-600">
                  <span>តម្លៃសរុបដើម៖</span>
                  <span className="font-mono font-bold">${cartSubtotal.toFixed(2)}</span>
                </div>

                <div className="flex items-center justify-between text-xs text-gray-600">
                  <div className="flex items-center gap-1">
                    <span>បញ្ចុះតម្លៃបន្ថែម ($)៖</span>
                  </div>
                  <input
                    type="number"
                    min="0"
                    step="0.5"
                    value={extraDiscount}
                    onChange={(e) => setExtraDiscount(parseFloat(e.target.value) || 0)}
                    className="w-20 px-2 py-1 bg-gray-50 border border-gray-200 rounded-lg text-right text-xs font-mono"
                  />
                </div>

                <div className="p-3 bg-blue-50 border border-blue-100 rounded-xl flex items-center justify-between">
                  <div>
                    <span className="text-xs font-bold text-blue-900 block">សរុបត្រូវបង់៖</span>
                    <span className="text-[11px] text-blue-600 font-mono">
                      ≈ {cartTotalKhr.toLocaleString()} ៛
                    </span>
                  </div>
                  <div className="text-right">
                    <span className="text-xl font-black text-blue-700 font-mono">
                      ${cartTotal.toFixed(2)}
                    </span>
                  </div>
                </div>

                <button
                  type="button"
                  disabled={cart.length === 0}
                  onClick={handleOpenPayModal}
                  className={`w-full py-3 text-white rounded-xl font-khmer font-bold text-sm shadow transition flex items-center justify-center gap-2 ${
                    cart.length === 0
                      ? 'bg-gray-300 cursor-not-allowed'
                      : 'bg-emerald-600 hover:bg-emerald-700'
                  }`}
                >
                  <DollarSign className="w-4 h-4" />
                  <span>គិតលុយ & ចេញបង្កាន់ដៃ</span>
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* ==================================================================== */}
      {/* TAB 2: WAREHOUSE & ITEMS                                             */}
      {/* ==================================================================== */}
      {activeTab === 'warehouse' && (
        <div className="space-y-4 font-khmer">
          {/* Controls Bar */}
          <div className="bg-white p-4 rounded-2xl shadow-sm border border-gray-100 flex flex-col sm:flex-row items-center justify-between gap-3 text-xs">
            <div className="flex flex-wrap items-center gap-2 w-full sm:w-auto">
              <div className="relative flex-1 sm:w-64">
                <Search className="w-4 h-4 absolute left-3 top-2.5 text-gray-400" />
                <input
                  type="text"
                  placeholder="ស្វែងរកតាម SKU, Barcode, ឈ្មោះ..."
                  value={itemSearch}
                  onChange={(e) => setItemSearch(e.target.value)}
                  className="w-full pl-9 pr-3 py-1.5 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                />
              </div>

              <select
                value={selectedCatFilter || ''}
                onChange={(e) => setSelectedCatFilter(e.target.value ? parseInt(e.target.value) : null)}
                className="px-3 py-1.5 bg-gray-50 border border-gray-200 rounded-xl text-xs"
              >
                <option value="">-- គ្រប់ប្រភេទទាំងអស់ --</option>
                {categories.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.nameKm}
                  </option>
                ))}
              </select>

              <button
                type="button"
                onClick={() => setOnlyLowStock(!onlyLowStock)}
                className={`px-3 py-1.5 rounded-xl font-semibold transition border ${
                  onlyLowStock
                    ? 'bg-red-50 border-red-200 text-red-700'
                    : 'bg-gray-50 border-gray-200 text-gray-600 hover:bg-gray-100'
                }`}
              >
                {onlyLowStock ? 'បង្ហាញទាំងអស់' : 'បង្ហាញតែទំនិញជិតអស់ស្តុក'}
              </button>
            </div>
          </div>

          {/* Table */}
          <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
            <table className="w-full text-left border-collapse text-xs">
              <thead>
                <tr className="bg-gray-50 text-gray-600 border-b border-gray-100 font-bold">
                  <th className="py-3 px-4">SKU / Barcode</th>
                  <th className="py-3 px-4">ឈ្មោះទំនិញ</th>
                  <th className="py-3 px-4">ប្រភេទ</th>
                  <th className="py-3 px-4 text-center">ឯកតា</th>
                  <th className="py-3 px-4 text-right">ថ្លៃដើម</th>
                  <th className="py-3 px-4 text-right">តម្លៃលក់</th>
                  <th className="py-3 px-4 text-center">ស្តុកជាក់ស្តែង</th>
                  <th className="py-3 px-4 text-center">កម្រិតប្រកាសអាសន្ន</th>
                  <th className="py-3 px-4 text-center">ស្ថានភាព</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {filteredWarehouseItems.length === 0 ? (
                  <tr>
                    <td colSpan={9} className="py-12 text-center text-gray-400">
                      គ្មានទំនិញត្រូវនឹងលក្ខខណ្ឌចម្រោះឡើយ
                    </td>
                  </tr>
                ) : (
                  filteredWarehouseItems.map((item) => (
                    <tr key={item.id} className="hover:bg-gray-50/60 transition">
                      <td className="py-3 px-4">
                        <div className="font-mono font-bold text-gray-800">{item.sku}</div>
                        {item.barcode && <div className="font-mono text-[11px] text-gray-400">{item.barcode}</div>}
                      </td>
                      <td className="py-3 px-4">
                        <div className="font-bold text-gray-800">{item.nameKm}</div>
                        {item.nameEn && <div className="text-[11px] text-gray-400">{item.nameEn}</div>}
                      </td>
                      <td className="py-3 px-4 text-gray-600">{item.categoryNameKm || '—'}</td>
                      <td className="py-3 px-4 text-center text-gray-600">{item.unit}</td>
                      <td className="py-3 px-4 text-right font-mono text-gray-500">${item.costPrice.toFixed(2)}</td>
                      <td className="py-3 px-4 text-right font-mono font-bold text-blue-700">
                        ${item.price.toFixed(2)}
                      </td>
                      <td className="py-3 px-4 text-center">
                        <span
                          className={`inline-block px-2.5 py-0.5 rounded-full font-mono font-bold ${
                            item.lowStock
                              ? 'bg-red-50 text-red-700 border border-red-200'
                              : 'bg-emerald-50 text-emerald-700'
                          }`}
                        >
                          {item.stockQty}
                        </span>
                      </td>
                      <td className="py-3 px-4 text-center font-mono text-gray-500">{item.minQty}</td>
                      <td className="py-3 px-4 text-center">
                        {item.lowStock ? (
                          <span className="px-2 py-0.5 bg-red-100 text-red-800 rounded-md text-[11px] font-semibold">
                            ជិតអស់ស្តុក
                          </span>
                        ) : (
                          <span className="px-2 py-0.5 bg-emerald-100 text-emerald-800 rounded-md text-[11px] font-semibold">
                            គ្រប់គ្រាន់
                          </span>
                        )}
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* ==================================================================== */}
      {/* TAB 3: STOCK MOVEMENTS                                               */}
      {/* ==================================================================== */}
      {activeTab === 'movements' && (
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden font-khmer">
          <div className="p-4 border-b border-gray-100 flex items-center justify-between text-xs">
            <span className="font-bold text-gray-800">ប្រវត្តិចលនាស្តុកទាំងអស់</span>
            <span className="text-gray-400">សរុប {movements.length} កំណត់ត្រា</span>
          </div>

          <table className="w-full text-left border-collapse text-xs">
            <thead>
              <tr className="bg-gray-50 text-gray-600 border-b border-gray-100 font-bold">
                <th className="py-3 px-4">កាលបរិច្ឆេទ</th>
                <th className="py-3 px-4">ទំនិញ (Item)</th>
                <th className="py-3 px-4 text-center">ប្រភេទចលនា</th>
                <th className="py-3 px-4 text-center">ចំនួន (Qty)</th>
                <th className="py-3 px-4">អ្នកផ្គត់ផ្គង់</th>
                <th className="py-3 px-4">លេខយោង (Ref No)</th>
                <th className="py-3 px-4">អ្នកកត់ត្រា</th>
                <th className="py-3 px-4">កំណត់ចំណាំ</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {movements.length === 0 ? (
                <tr>
                  <td colSpan={8} className="py-12 text-center text-gray-400">
                    គ្មានប្រវត្តិចលនាស្តុកឡើយ
                  </td>
                </tr>
              ) : (
                movements.map((m) => (
                  <tr key={m.id} className="hover:bg-gray-50/60 transition">
                    <td className="py-3 px-4 font-mono text-gray-500">
                      {new Date(m.movedAt).toLocaleString('km-KH')}
                    </td>
                    <td className="py-3 px-4">
                      <div className="font-bold text-gray-800">{m.itemNameKm}</div>
                      <div className="text-[11px] font-mono text-gray-400">{m.itemSku}</div>
                    </td>
                    <td className="py-3 px-4 text-center">
                      <span
                        className={`px-2.5 py-0.5 rounded-full text-[11px] font-bold ${
                          m.movementType === 'IN'
                            ? 'bg-emerald-100 text-emerald-800'
                            : m.movementType === 'POS_SALE'
                            ? 'bg-blue-100 text-blue-800'
                            : m.movementType === 'VOID'
                            ? 'bg-purple-100 text-purple-800'
                            : m.movementType === 'OUT'
                            ? 'bg-amber-100 text-amber-800'
                            : 'bg-gray-100 text-gray-800'
                        }`}
                      >
                        {m.movementType}
                      </span>
                    </td>
                    <td className="py-3 px-4 text-center font-mono font-bold text-gray-800">{m.qty}</td>
                    <td className="py-3 px-4 text-gray-600">{m.supplierNameKm || '—'}</td>
                    <td className="py-3 px-4 font-mono text-gray-600">{m.refNo || '—'}</td>
                    <td className="py-3 px-4 text-gray-600">{m.movedBy}</td>
                    <td className="py-3 px-4 text-gray-500">{m.note || '—'}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      )}

      {/* ==================================================================== */}
      {/* TAB 4: CASH SHIFTS                                                   */}
      {/* ==================================================================== */}
      {activeTab === 'shifts' && (
        <div className="space-y-6 font-khmer">
          {/* Current Shift Card */}
          <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100">
            <h2 className="text-sm font-bold text-gray-800 mb-4 flex items-center gap-2">
              <Clock className="w-5 h-5 text-blue-600" />
              <span>ស្ថានភាពវេនគិតលុយបច្ចុប្បន្ន</span>
            </h2>

            {currentShift ? (
              <div className="grid grid-cols-1 sm:grid-cols-4 gap-4">
                <div className="p-4 bg-gray-50 border border-gray-100 rounded-xl">
                  <span className="text-xs text-gray-500 block mb-1">អ្នកគិតលុយ៖</span>
                  <span className="text-sm font-bold text-gray-800">{currentShift.cashierName || 'អ្នកគិតលុយ'}</span>
                </div>
                <div className="p-4 bg-gray-50 border border-gray-100 rounded-xl">
                  <span className="text-xs text-gray-500 block mb-1">ប្រាក់ដើមគ្រា (Opening Cash)៖</span>
                  <span className="text-sm font-bold text-blue-700 font-mono">
                    ${currentShift.openingCash.toFixed(2)}
                  </span>
                </div>
                <div className="p-4 bg-gray-50 border border-gray-100 rounded-xl">
                  <span className="text-xs text-gray-500 block mb-1">ការលក់ជាសាច់ប្រាក់ (Cash Sales)៖</span>
                  <span className="text-sm font-bold text-emerald-700 font-mono">
                    ${(currentShift.cashSales || 0).toFixed(2)}
                  </span>
                </div>
                <div className="p-4 bg-blue-50 border border-blue-100 rounded-xl">
                  <span className="text-xs text-blue-700 block mb-1">ប្រាក់រំពឹងទុក (Expected)៖</span>
                  <span className="text-sm font-bold text-blue-900 font-mono">
                    ${(currentShift.openingCash + (currentShift.cashSales || 0)).toFixed(2)}
                  </span>
                </div>
              </div>
            ) : (
              <div className="p-6 text-center text-gray-400 bg-gray-50 rounded-xl">
                អ្នកពុំទាន់បានបើកវេនគិតលុយនៅឡើយទេ។ សូមចុចប៊ូតុង "បើកវេនគិតលុយថ្មី" ដើម្បីចាប់ផ្តើម។
              </div>
            )}
          </div>

          {/* Shifts History */}
          <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
            <div className="p-4 border-b border-gray-100 font-bold text-xs text-gray-800">
              ប្រវត្តិវេនគិតលុយទាំងអស់
            </div>
            <table className="w-full text-left border-collapse text-xs">
              <thead>
                <tr className="bg-gray-50 text-gray-600 border-b border-gray-100 font-bold">
                  <th className="py-3 px-4">កាលបរិច្ឆេទបើក</th>
                  <th className="py-3 px-4">អ្នកគិតលុយ</th>
                  <th className="py-3 px-4 text-right">ប្រាក់ដើមគ្រា</th>
                  <th className="py-3 px-4 text-right">ការលក់សាច់ប្រាក់</th>
                  <th className="py-3 px-4 text-right">ប្រាក់រំពឹងទុក</th>
                  <th className="py-3 px-4 text-right">ប្រាក់រាប់ជាក់ស្តែង</th>
                  <th className="py-3 px-4 text-right">ភាពខុសគ្នា (Diff)</th>
                  <th className="py-3 px-4 text-center">ស្ថានភាព</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {allShifts.map((s) => (
                  <tr key={s.id} className="hover:bg-gray-50/60 transition">
                    <td className="py-3 px-4 font-mono text-gray-500">
                      {new Date(s.openedAt).toLocaleString('km-KH')}
                    </td>
                    <td className="py-3 px-4 font-semibold text-gray-800">{s.cashierName || 'អ្នកគិតលុយ'}</td>
                    <td className="py-3 px-4 text-right font-mono">${s.openingCash.toFixed(2)}</td>
                    <td className="py-3 px-4 text-right font-mono">${(s.cashSales || 0).toFixed(2)}</td>
                    <td className="py-3 px-4 text-right font-mono font-bold text-gray-800">
                      ${s.expectedCash ? s.expectedCash.toFixed(2) : '—'}
                    </td>
                    <td className="py-3 px-4 text-right font-mono font-bold text-emerald-700">
                      ${s.countedCash ? s.countedCash.toFixed(2) : '—'}
                    </td>
                    <td className="py-3 px-4 text-right font-mono">
                      {s.differenceAmount != null ? (
                        <span
                          className={`font-bold ${
                            s.differenceAmount === 0
                              ? 'text-gray-400'
                              : s.differenceAmount > 0
                              ? 'text-emerald-600'
                              : 'text-red-600'
                          }`}
                        >
                          {s.differenceAmount > 0 ? `+${s.differenceAmount.toFixed(2)}` : s.differenceAmount.toFixed(2)}
                        </span>
                      ) : (
                        '—'
                      )}
                    </td>
                    <td className="py-3 px-4 text-center">
                      <span
                        className={`px-2 py-0.5 rounded text-[11px] font-bold ${
                          s.shiftStatus === 'OPEN' ? 'bg-emerald-100 text-emerald-800' : 'bg-gray-100 text-gray-700'
                        }`}
                      >
                        {s.shiftStatus}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* ==================================================================== */}
      {/* TAB 5: EXPENSES                                                      */}
      {/* ==================================================================== */}
      {activeTab === 'expenses' && (
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden font-khmer">
          <div className="p-4 border-b border-gray-100 flex items-center justify-between text-xs">
            <span className="font-bold text-gray-800">បញ្ជីចំណាយទូទៅទាំងអស់</span>
            <span className="text-gray-400">សរុប {expenses.length} កំណត់ត្រា</span>
          </div>

          <table className="w-full text-left border-collapse text-xs">
            <thead>
              <tr className="bg-gray-50 text-gray-600 border-b border-gray-100 font-bold">
                <th className="py-3 px-4">លេខយោង</th>
                <th className="py-3 px-4">ប្រភេទចំណាយ</th>
                <th className="py-3 px-4">បរិយាយ</th>
                <th className="py-3 px-4 text-right">ទឹកប្រាក់ ($)</th>
                <th className="py-3 px-4 text-center">កាលបរិច្ឆេទ</th>
                <th className="py-3 px-4">អនុម័តដោយ</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {expenses.length === 0 ? (
                <tr>
                  <td colSpan={6} className="py-12 text-center text-gray-400">
                    គ្មានកំណត់ត្រាចំណាយឡើយ
                  </td>
                </tr>
              ) : (
                expenses.map((exp) => (
                  <tr key={exp.id} className="hover:bg-gray-50/60 transition">
                    <td className="py-3 px-4 font-mono font-bold text-gray-800">{exp.expenseNo}</td>
                    <td className="py-3 px-4">
                      <span className="px-2.5 py-0.5 rounded-full text-[11px] font-bold bg-purple-50 text-purple-700">
                        {exp.categoryNameKm || exp.category}
                      </span>
                    </td>
                    <td className="py-3 px-4 text-gray-700">{exp.description}</td>
                    <td className="py-3 px-4 text-right font-mono font-bold text-red-600">
                      ${exp.amount.toFixed(2)}
                    </td>
                    <td className="py-3 px-4 text-center font-mono text-gray-500">{exp.expenseDate}</td>
                    <td className="py-3 px-4 text-gray-600">{exp.approvedBy || 'នាយកសាលា'}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      )}

      {/* ==================================================================== */}
      {/* MODAL: PAY MODAL                                                     */}
      {/* ==================================================================== */}
      {showPayModal && (
        <div className="fixed inset-0 z-50 overflow-y-auto bg-black/60 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl shadow-2xl max-w-md w-full overflow-hidden font-khmer">
            <div className="flex items-center justify-between px-6 py-4 bg-emerald-600 text-white">
              <div className="flex items-center gap-2">
                <DollarSign className="w-5 h-5 text-emerald-200" />
                <h3 className="font-bold text-base">ទូទាត់ប្រាក់ការលក់</h3>
              </div>
              <button onClick={() => setShowPayModal(false)} className="text-white/80 hover:text-white transition">
                <X className="w-5 h-5" />
              </button>
            </div>

            <div className="p-6 space-y-4 text-xs">
              {/* Total Due Display */}
              <div className="p-4 bg-gray-50 border border-gray-100 rounded-xl text-center">
                <span className="text-gray-500 block mb-1">ចំនួនទឹកប្រាក់ត្រូវទូទាត់សរុប</span>
                <span className="text-2xl font-black text-gray-900 font-mono">
                  ${cartTotal.toFixed(2)}
                </span>
                <span className="text-xs text-blue-600 font-mono block mt-0.5">
                  ≈ {cartTotalKhr.toLocaleString()} ៛
                </span>
              </div>

              {/* Payment Method Selector */}
              <div>
                <label className="block text-gray-700 font-semibold mb-2">វិធីសាស្ត្រទូទាត់ប្រាក់ *</label>
                <div className="grid grid-cols-3 gap-2">
                  <button
                    type="button"
                    onClick={() => setPayMethod('CASH')}
                    className={`py-2 px-3 rounded-xl border text-center font-semibold transition flex flex-col items-center gap-1 ${
                      payMethod === 'CASH'
                        ? 'border-emerald-500 bg-emerald-50 text-emerald-800'
                        : 'border-gray-200 text-gray-600 hover:bg-gray-50'
                    }`}
                  >
                    <Banknote className="w-4 h-4 text-emerald-600" />
                    <span>សាច់ប្រាក់ (Cash)</span>
                  </button>

                  <button
                    type="button"
                    onClick={() => setPayMethod('QR')}
                    className={`py-2 px-3 rounded-xl border text-center font-semibold transition flex flex-col items-center gap-1 ${
                      payMethod === 'QR'
                        ? 'border-emerald-500 bg-emerald-50 text-emerald-800'
                        : 'border-gray-200 text-gray-600 hover:bg-gray-50'
                    }`}
                  >
                    <QrCode className="w-4 h-4 text-purple-600" />
                    <span>KHQR</span>
                  </button>

                  <button
                    type="button"
                    onClick={() => setPayMethod('BANK')}
                    className={`py-2 px-3 rounded-xl border text-center font-semibold transition flex flex-col items-center gap-1 ${
                      payMethod === 'BANK'
                        ? 'border-emerald-500 bg-emerald-50 text-emerald-800'
                        : 'border-gray-200 text-gray-600 hover:bg-gray-50'
                    }`}
                  >
                    <CreditCard className="w-4 h-4 text-blue-600" />
                    <span>ផ្ទេរប្រាក់ (Bank)</span>
                  </button>
                </div>
              </div>

              {/* Amount Received Input */}
              <div>
                <label className="block text-gray-700 font-semibold mb-1">ចំនួនទឹកប្រាក់បានទទួល ($) *</label>
                <input
                  type="number"
                  step="0.01"
                  value={amountPaidInput}
                  onChange={(e) => setAmountPaidInput(e.target.value)}
                  className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-sm font-mono font-bold focus:ring-2 focus:ring-emerald-500"
                />

                {/* Quick Cash Buttons */}
                <div className="flex items-center gap-1.5 mt-2">
                  <button
                    type="button"
                    onClick={() => setAmountPaidInput(cartTotal.toFixed(2))}
                    className="px-2.5 py-1 bg-gray-100 hover:bg-gray-200 rounded-lg text-gray-700 font-mono text-[11px]"
                  >
                    គ្រប់ចំនួន (${cartTotal.toFixed(2)})
                  </button>
                  {[5, 10, 20, 50, 100]
                    .filter((v) => v >= cartTotal)
                    .map((val) => (
                      <button
                        key={val}
                        type="button"
                        onClick={() => setAmountPaidInput(val.toFixed(2))}
                        className="px-2.5 py-1 bg-gray-100 hover:bg-gray-200 rounded-lg text-gray-700 font-mono text-[11px]"
                      >
                        ${val}
                      </button>
                    ))}
                </div>
              </div>

              {/* Change Calculation */}
              {parseFloat(amountPaidInput) >= cartTotal && (
                <div className="p-3 bg-emerald-50 border border-emerald-100 rounded-xl flex items-center justify-between">
                  <span className="text-emerald-800 font-semibold">ប្រាក់អាប់ជូនវិញ (Change)៖</span>
                  <div className="text-right">
                    <span className="text-base font-black text-emerald-700 font-mono block">
                      ${(parseFloat(amountPaidInput) - cartTotal).toFixed(2)}
                    </span>
                    <span className="text-[11px] text-emerald-600 font-mono">
                      ≈ {Math.round((parseFloat(amountPaidInput) - cartTotal) * 4100).toLocaleString()} ៛
                    </span>
                  </div>
                </div>
              )}

              {/* Notes */}
              <div>
                <label className="block text-gray-700 font-semibold mb-1">កំណត់ចំណាំ (ជម្រើសបន្ថែម)</label>
                <input
                  type="text"
                  placeholder="ឧ. សិស្សទិញឯកសណ្ឋានបន្ថែម..."
                  value={saleNotes}
                  onChange={(e) => setSaleNotes(e.target.value)}
                  className="w-full px-3 py-1.5 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                />
              </div>

              <div className="pt-2 flex items-center justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setShowPayModal(false)}
                  className="px-4 py-2 border border-gray-200 rounded-xl text-gray-600 hover:bg-gray-50"
                >
                  បោះបង់
                </button>
                <button
                  type="button"
                  disabled={saleMutation.isPending || parseFloat(amountPaidInput) < cartTotal}
                  onClick={handleConfirmPayment}
                  className="px-5 py-2 bg-emerald-600 hover:bg-emerald-700 text-white font-bold rounded-xl shadow-sm transition disabled:opacity-50"
                >
                  {saleMutation.isPending ? 'កំពុងដំណើរការ...' : 'បញ្ជាក់ការបង់ប្រាក់'}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* ==================================================================== */}
      {/* MODAL: POS RECEIPT MODAL                                             */}
      {/* ==================================================================== */}
      {receiptData && (
        <div className="fixed inset-0 z-50 overflow-y-auto bg-black/60 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl shadow-2xl max-w-md w-full overflow-hidden font-khmer">
            <div className="flex items-center justify-between px-6 py-4 bg-gray-800 text-white print:hidden">
              <div className="flex items-center gap-2">
                <Printer className="w-5 h-5 text-gray-300" />
                <h3 className="font-bold text-sm">បង្កាន់ដៃគិតលុយ POS (POS Receipt)</h3>
              </div>
              <button onClick={() => setReceiptData(null)} className="text-white/80 hover:text-white transition">
                <X className="w-5 h-5" />
              </button>
            </div>

            <div className="p-6 space-y-4 text-xs font-khmer bg-white" id="printable-pos-receipt">
              {/* Header */}
              <div className="text-center pb-3 border-b border-gray-200">
                <h2 className="font-bold text-sm text-gray-900">{receiptData.schoolNameKm}</h2>
                <p className="text-[11px] text-gray-500">{receiptData.schoolNameEn}</p>
                <p className="text-[10px] text-gray-400 mt-1">{receiptData.schoolAddress} • ទូរស័ព្ទ៖ {receiptData.schoolPhone}</p>
                <div className="font-bold text-xs text-gray-800 mt-2 font-mono">
                  វិក្កយបត្រ៖ {receiptData.saleNo}
                </div>
                <div className="text-[11px] text-gray-500 font-mono">
                  {new Date(receiptData.saleDate).toLocaleString('km-KH')}
                </div>
              </div>

              {/* Cashier & Student */}
              <div className="flex justify-between text-[11px] text-gray-600 border-b border-gray-100 pb-2">
                <span>អ្នកគិតលុយ៖ <strong className="text-gray-800">{receiptData.cashierName}</strong></span>
                {receiptData.studentNameKm && (
                  <span>សិស្ស៖ <strong className="text-gray-800">{receiptData.studentNameKm}</strong></span>
                )}
              </div>

              {/* Items Table */}
              <table className="w-full text-left text-[11px]">
                <thead>
                  <tr className="border-b border-gray-200 text-gray-600 font-bold">
                    <th className="py-1">មុខទំនិញ</th>
                    <th className="py-1 text-center">ចំនួន</th>
                    <th className="py-1 text-right">តម្លៃ</th>
                    <th className="py-1 text-right">សរុប</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100">
                  {receiptData.items.map((it, idx) => (
                    <tr key={idx}>
                      <td className="py-1 text-gray-800">{it.itemName}</td>
                      <td className="py-1 text-center font-mono">{it.qty}</td>
                      <td className="py-1 text-right font-mono">${it.unitPrice.toFixed(2)}</td>
                      <td className="py-1 text-right font-mono font-bold text-gray-900">
                        ${it.total.toFixed(2)}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>

              {/* Totals */}
              <div className="pt-2 border-t border-gray-200 space-y-1 text-xs">
                <div className="flex justify-between text-gray-600">
                  <span>តម្លៃសរុបដើម៖</span>
                  <span className="font-mono">${receiptData.subtotal.toFixed(2)}</span>
                </div>
                {receiptData.discount > 0 && (
                  <div className="flex justify-between text-red-600">
                    <span>បញ្ចុះតម្លៃ៖</span>
                    <span className="font-mono">-${receiptData.discount.toFixed(2)}</span>
                  </div>
                )}
                <div className="flex justify-between font-bold text-sm text-gray-900 pt-1 border-t border-gray-100">
                  <span>សរុបត្រូវទូទាត់ ($)៖</span>
                  <span className="font-mono">${receiptData.total.toFixed(2)}</span>
                </div>
                <div className="flex justify-between text-blue-700 text-xs font-bold">
                  <span>សរុបជាប្រាក់រៀល (៛)៖</span>
                  <span className="font-mono">{receiptData.totalKhr.toLocaleString()} ៛</span>
                </div>
                <div className="flex justify-between text-gray-600 text-[11px] pt-1">
                  <span>ប្រាក់បានទទួល ({receiptData.paymentMethod})៖</span>
                  <span className="font-mono font-bold">${receiptData.paid.toFixed(2)}</span>
                </div>
                <div className="flex justify-between text-gray-600 text-[11px]">
                  <span>ប្រាក់អាប់ជូនវិញ៖</span>
                  <span className="font-mono font-bold text-emerald-700">
                    ${receiptData.changeAmount.toFixed(2)}
                  </span>
                </div>
              </div>

              {/* Footer */}
              <div className="text-center pt-4 border-t border-gray-100 text-[11px] text-gray-500">
                <p>សូមអរគុណសម្រាប់ការគាំទ្រ!</p>
                <p className="text-[10px] text-gray-400 mt-0.5">ទំនិញដែលបានទិញរួចមិនអាចប្តូរប្រាក់វិញបានឡើយ</p>
              </div>

              <div className="pt-2 flex items-center justify-end gap-2 print:hidden">
                <button
                  type="button"
                  onClick={() => window.print()}
                  className="w-full py-2 bg-gray-800 hover:bg-gray-900 text-white rounded-xl font-bold flex items-center justify-center gap-2"
                >
                  <Printer className="w-4 h-4" />
                  <span>បោះពុម្ពបង្កាន់ដៃ</span>
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* ==================================================================== */}
      {/* MODAL: CREATE ITEM                                                   */}
      {/* ==================================================================== */}
      {showItemModal && (
        <div className="fixed inset-0 z-50 overflow-y-auto bg-black/60 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl shadow-2xl max-w-lg w-full overflow-hidden font-khmer">
            <div className="flex items-center justify-between px-6 py-4 bg-blue-700 text-white">
              <h3 className="font-bold text-base">បង្កើតទំនិញថ្មី</h3>
              <button onClick={() => setShowItemModal(false)} className="text-white/80 hover:text-white transition">
                <X className="w-5 h-5" />
              </button>
            </div>

            <div className="p-6 space-y-3 text-xs">
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-gray-700 font-semibold mb-1">លេខសម្គាល់ SKU *</label>
                  <input
                    type="text"
                    value={itemForm.sku}
                    onChange={(e) => setItemForm({ ...itemForm, sku: e.target.value })}
                    className="w-full px-3 py-1.5 bg-gray-50 border border-gray-200 rounded-xl font-mono text-xs"
                  />
                </div>
                <div>
                  <label className="block text-gray-700 font-semibold mb-1">Barcode (បាកូដ)</label>
                  <input
                    type="text"
                    placeholder="8841..."
                    value={itemForm.barcode}
                    onChange={(e) => setItemForm({ ...itemForm, barcode: e.target.value })}
                    className="w-full px-3 py-1.5 bg-gray-50 border border-gray-200 rounded-xl font-mono text-xs"
                  />
                </div>
              </div>

              <div>
                <label className="block text-gray-700 font-semibold mb-1">ឈ្មោះទំនិញជាភាសាខ្មែរ *</label>
                <input
                  type="text"
                  placeholder="ឧ. ឯកសណ្ឋានសិស្ស..."
                  value={itemForm.nameKm}
                  onChange={(e) => setItemForm({ ...itemForm, nameKm: e.target.value })}
                  className="w-full px-3 py-1.5 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-gray-700 font-semibold mb-1">ប្រភេទសម្ភារៈ *</label>
                  <select
                    value={itemForm.categoryId}
                    onChange={(e) => setItemForm({ ...itemForm, categoryId: parseInt(e.target.value) })}
                    className="w-full px-3 py-1.5 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                  >
                    {categories.map((c) => (
                      <option key={c.id} value={c.id}>
                        {c.nameKm}
                      </option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-gray-700 font-semibold mb-1">ឯកតា *</label>
                  <input
                    type="text"
                    placeholder="កំប្លេ, ក្បាល, ប្រអប់..."
                    value={itemForm.unit}
                    onChange={(e) => setItemForm({ ...itemForm, unit: e.target.value })}
                    className="w-full px-3 py-1.5 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                  />
                </div>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-gray-700 font-semibold mb-1">ថ្លៃដើម ($) *</label>
                  <input
                    type="number"
                    step="0.1"
                    min="0"
                    value={itemForm.costPrice}
                    onChange={(e) => setItemForm({ ...itemForm, costPrice: parseFloat(e.target.value) || 0 })}
                    className="w-full px-3 py-1.5 bg-gray-50 border border-gray-200 rounded-xl font-mono text-xs"
                  />
                </div>
                <div>
                  <label className="block text-gray-700 font-semibold mb-1">តម្លៃលក់ ($) *</label>
                  <input
                    type="number"
                    step="0.1"
                    min="0"
                    value={itemForm.price}
                    onChange={(e) => setItemForm({ ...itemForm, price: parseFloat(e.target.value) || 0 })}
                    className="w-full px-3 py-1.5 bg-gray-50 border border-gray-200 rounded-xl font-mono text-xs"
                  />
                </div>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-gray-700 font-semibold mb-1">ស្តុកដំបូង (Initial Stock)</label>
                  <input
                    type="number"
                    min="0"
                    value={itemForm.initialStock}
                    onChange={(e) => setItemForm({ ...itemForm, initialStock: parseInt(e.target.value) || 0 })}
                    className="w-full px-3 py-1.5 bg-gray-50 border border-gray-200 rounded-xl font-mono text-xs"
                  />
                </div>
                <div>
                  <label className="block text-gray-700 font-semibold mb-1">កម្រិតប្រកាសអាសន្ន (Min Qty)</label>
                  <input
                    type="number"
                    min="0"
                    value={itemForm.minQty}
                    onChange={(e) => setItemForm({ ...itemForm, minQty: parseInt(e.target.value) || 5 })}
                    className="w-full px-3 py-1.5 bg-gray-50 border border-gray-200 rounded-xl font-mono text-xs"
                  />
                </div>
              </div>

              <div className="pt-2 flex items-center justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setShowItemModal(false)}
                  className="px-4 py-2 border border-gray-200 rounded-xl text-gray-600 hover:bg-gray-50"
                >
                  បោះបង់
                </button>
                <button
                  type="button"
                  disabled={itemMutation.isPending || !itemForm.nameKm || !itemForm.sku}
                  onClick={() => itemMutation.mutate(itemForm)}
                  className="px-5 py-2 bg-blue-600 hover:bg-blue-700 text-white font-bold rounded-xl shadow-sm transition disabled:opacity-50"
                >
                  {itemMutation.isPending ? 'កំពុងបង្កើត...' : 'រក្សាទុកទំនិញ'}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* ==================================================================== */}
      {/* MODAL: STOCK MOVEMENT                                                */}
      {/* ==================================================================== */}
      {showMovementModal && (
        <div className="fixed inset-0 z-50 overflow-y-auto bg-black/60 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl shadow-2xl max-w-md w-full overflow-hidden font-khmer">
            <div className="flex items-center justify-between px-6 py-4 bg-indigo-700 text-white">
              <h3 className="font-bold text-base">កត់ត្រាចលនាស្តុក (Stock Movement)</h3>
              <button onClick={() => setShowMovementModal(false)} className="text-white/80 hover:text-white transition">
                <X className="w-5 h-5" />
              </button>
            </div>

            <div className="p-6 space-y-3 text-xs">
              <div>
                <label className="block text-gray-700 font-semibold mb-1">ជ្រើសរើសទំនិញ *</label>
                <select
                  value={movementForm.itemId}
                  onChange={(e) => setMovementForm({ ...movementForm, itemId: parseInt(e.target.value) })}
                  className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                >
                  {items.map((i) => (
                    <option key={i.id} value={i.id}>
                      {i.nameKm} ({i.sku}) - ស្តុកបច្ចុប្បន្ន: {i.stockQty} {i.unit}
                    </option>
                  ))}
                </select>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-gray-700 font-semibold mb-1">ប្រភេទចលនា *</label>
                  <select
                    value={movementForm.movementType}
                    onChange={(e) => setMovementForm({ ...movementForm, movementType: e.target.value as any })}
                    className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                  >
                    <option value="IN">ចូលស្តុក (IN)</option>
                    <option value="OUT">ចេញស្តុក (OUT)</option>
                    <option value="ADJUST">កែតម្រូវ (ADJUST)</option>
                  </select>
                </div>
                <div>
                  <label className="block text-gray-700 font-semibold mb-1">ចំនួន (Qty) *</label>
                  <input
                    type="number"
                    min="1"
                    value={movementForm.qty}
                    onChange={(e) => setMovementForm({ ...movementForm, qty: parseInt(e.target.value) || 1 })}
                    className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl font-mono text-xs"
                  />
                </div>
              </div>

              <div>
                <label className="block text-gray-700 font-semibold mb-1">អ្នកផ្គត់ផ្គង់ (សម្រាប់ចូលស្តុក)</label>
                <select
                  value={movementForm.supplierId || ''}
                  onChange={(e) =>
                    setMovementForm({ ...movementForm, supplierId: e.target.value ? parseInt(e.target.value) : undefined })
                  }
                  className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                >
                  <option value="">-- គ្មាន / មិនជ្រើសរើស --</option>
                  {suppliers.map((s) => (
                    <option key={s.id} value={s.id}>
                      {s.nameKm}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-gray-700 font-semibold mb-1">កំណត់ចំណាំ</label>
                <input
                  type="text"
                  placeholder="ឧ. បញ្ចូលស្តុកបន្ថែមពីអ្នកផ្គត់ផ្គង់..."
                  value={movementForm.note || ''}
                  onChange={(e) => setMovementForm({ ...movementForm, note: e.target.value })}
                  className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                />
              </div>

              <div className="pt-2 flex items-center justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setShowMovementModal(false)}
                  className="px-4 py-2 border border-gray-200 rounded-xl text-gray-600 hover:bg-gray-50"
                >
                  បោះបង់
                </button>
                <button
                  type="button"
                  disabled={movementMutation.isPending}
                  onClick={() => movementMutation.mutate(movementForm)}
                  className="px-5 py-2 bg-indigo-600 hover:bg-indigo-700 text-white font-bold rounded-xl shadow-sm transition"
                >
                  {movementMutation.isPending ? 'កំពុងកត់ត្រា...' : 'រក្សាទុកចលនា'}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* ==================================================================== */}
      {/* MODAL: OPEN SHIFT                                                    */}
      {/* ==================================================================== */}
      {showOpenShiftModal && (
        <div className="fixed inset-0 z-50 overflow-y-auto bg-black/60 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl shadow-2xl max-w-sm w-full overflow-hidden font-khmer">
            <div className="flex items-center justify-between px-6 py-4 bg-amber-600 text-white">
              <h3 className="font-bold text-base">បើកវេនគិតលុយថ្មី</h3>
              <button onClick={() => setShowOpenShiftModal(false)} className="text-white/80 hover:text-white transition">
                <X className="w-5 h-5" />
              </button>
            </div>

            <div className="p-6 space-y-3 text-xs">
              <div>
                <label className="block text-gray-700 font-semibold mb-1">ប្រាក់ដើមគ្រា ($) *</label>
                <input
                  type="number"
                  step="1"
                  min="0"
                  value={openShiftForm.openingCash}
                  onChange={(e) => setOpenShiftForm({ ...openShiftForm, openingCash: parseFloat(e.target.value) || 0 })}
                  className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl font-mono text-sm font-bold"
                />
              </div>

              <div>
                <label className="block text-gray-700 font-semibold mb-1">កំណត់ចំណាំ</label>
                <input
                  type="text"
                  placeholder="ឧ. វេនព្រឹក..."
                  value={openShiftForm.note || ''}
                  onChange={(e) => setOpenShiftForm({ ...openShiftForm, note: e.target.value })}
                  className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                />
              </div>

              <div className="pt-2 flex items-center justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setShowOpenShiftModal(false)}
                  className="px-4 py-2 border border-gray-200 rounded-xl text-gray-600 hover:bg-gray-50"
                >
                  បោះបង់
                </button>
                <button
                  type="button"
                  disabled={openShiftMutation.isPending}
                  onClick={() => openShiftMutation.mutate(openShiftForm)}
                  className="px-5 py-2 bg-amber-600 hover:bg-amber-700 text-white font-bold rounded-xl shadow-sm transition"
                >
                  {openShiftMutation.isPending ? 'កំពុងបើក...' : 'បើកវេន'}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* ==================================================================== */}
      {/* MODAL: CLOSE SHIFT (COMPARE COUNTED VS EXPECTED CASH)                */}
      {/* ==================================================================== */}
      {showCloseShiftModal && currentShift && (
        <div className="fixed inset-0 z-50 overflow-y-auto bg-black/60 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl shadow-2xl max-w-md w-full overflow-hidden font-khmer">
            <div className="flex items-center justify-between px-6 py-4 bg-gray-800 text-white">
              <h3 className="font-bold text-base">បិទវេនគិតលុយ</h3>
              <button onClick={() => setShowCloseShiftModal(false)} className="text-white/80 hover:text-white transition">
                <X className="w-5 h-5" />
              </button>
            </div>

            <div className="p-6 space-y-4 text-xs">
              <div className="p-4 bg-gray-50 border border-gray-100 rounded-xl space-y-2">
                <div className="flex justify-between text-gray-600">
                  <span>ប្រាក់ដើមគ្រា (Opening Cash)៖</span>
                  <span className="font-mono font-bold">${currentShift.openingCash.toFixed(2)}</span>
                </div>
                <div className="flex justify-between text-gray-600">
                  <span>ការលក់ជាសាច់ប្រាក់ (Cash Sales)៖</span>
                  <span className="font-mono font-bold text-emerald-700">
                    +${(currentShift.cashSales || 0).toFixed(2)}
                  </span>
                </div>
                <div className="flex justify-between text-gray-900 font-bold border-t border-gray-200 pt-2 text-sm">
                  <span>ប្រាក់រំពឹងទុកសរុប (Expected Cash)៖</span>
                  <span className="font-mono text-blue-700">
                    ${(currentShift.openingCash + (currentShift.cashSales || 0)).toFixed(2)}
                  </span>
                </div>
              </div>

              <div>
                <label className="block text-gray-700 font-semibold mb-1">
                  ចំនួនប្រាក់រាប់ជាក់ស្តែងក្នុងថត (Counted Cash $) *
                </label>
                <input
                  type="number"
                  step="0.01"
                  value={closeCountedCash}
                  onChange={(e) => setCloseCountedCash(e.target.value)}
                  className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl font-mono text-base font-bold text-gray-900"
                />
              </div>

              {/* Difference Indicator */}
              {closeCountedCash && (
                <div
                  className={`p-3 rounded-xl border text-xs font-khmer flex items-center justify-between ${
                    parseFloat(closeCountedCash) === currentShift.openingCash + (currentShift.cashSales || 0)
                      ? 'bg-emerald-50 border-emerald-200 text-emerald-800'
                      : parseFloat(closeCountedCash) > currentShift.openingCash + (currentShift.cashSales || 0)
                      ? 'bg-blue-50 border-blue-200 text-blue-800'
                      : 'bg-red-50 border-red-200 text-red-800'
                  }`}
                >
                  <span>ភាពខុសគ្នារវាងប្រាក់ជាក់ស្តែង និងរំពឹងទុក៖</span>
                  <span className="font-mono font-bold text-sm">
                    {parseFloat(closeCountedCash) - (currentShift.openingCash + (currentShift.cashSales || 0)) >= 0 ? '+' : ''}
                    {(parseFloat(closeCountedCash) - (currentShift.openingCash + (currentShift.cashSales || 0))).toFixed(2)} $
                  </span>
                </div>
              )}

              <div>
                <label className="block text-gray-700 font-semibold mb-1">កំណត់ចំណាំបិទវេន</label>
                <input
                  type="text"
                  placeholder="បញ្ជាក់មូលហេតុប្រសិនបើមានខ្វះ ឬលើស..."
                  value={closeShiftNote}
                  onChange={(e) => setCloseShiftNote(e.target.value)}
                  className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                />
              </div>

              <div className="pt-2 flex items-center justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setShowCloseShiftModal(false)}
                  className="px-4 py-2 border border-gray-200 rounded-xl text-gray-600 hover:bg-gray-50"
                >
                  បោះបង់
                </button>
                <button
                  type="button"
                  disabled={closeShiftMutation.isPending || !closeCountedCash}
                  onClick={() =>
                    closeShiftMutation.mutate({
                      id: currentShift.id,
                      req: { countedCash: parseFloat(closeCountedCash) || 0, note: closeShiftNote },
                    })
                  }
                  className="px-5 py-2 bg-red-600 hover:bg-red-700 text-white font-bold rounded-xl shadow-sm transition disabled:opacity-50"
                >
                  {closeShiftMutation.isPending ? 'កំពុងបិទ...' : 'បញ្ជាក់បិទវេន'}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* ==================================================================== */}
      {/* MODAL: CREATE EXPENSE                                                */}
      {/* ==================================================================== */}
      {showExpenseModal && (
        <div className="fixed inset-0 z-50 overflow-y-auto bg-black/60 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl shadow-2xl max-w-md w-full overflow-hidden font-khmer">
            <div className="flex items-center justify-between px-6 py-4 bg-purple-700 text-white">
              <h3 className="font-bold text-base">កត់ត្រាចំណាយថ្មី</h3>
              <button onClick={() => setShowExpenseModal(false)} className="text-white/80 hover:text-white transition">
                <X className="w-5 h-5" />
              </button>
            </div>

            <div className="p-6 space-y-3 text-xs">
              <div>
                <label className="block text-gray-700 font-semibold mb-1">ប្រភេទចំណាយ *</label>
                <select
                  value={expenseForm.category}
                  onChange={(e) => setExpenseForm({ ...expenseForm, category: e.target.value })}
                  className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                >
                  <option value="UTILITY">ទឹក ភ្លើង & អ៊ីនធឺណិត (Utility)</option>
                  <option value="MAINTENANCE">ជួសជុល & ថែទាំ (Maintenance)</option>
                  <option value="OFFICE_SUPPLIES">សម្ភារៈការិយាល័យ (Office Supplies)</option>
                  <option value="SALARY">ប្រាក់បៀវត្ស & ប្រាក់ឧបត្ថម្ភ (Salary)</option>
                  <option value="EVENT">កម្មវិធី & ពិធីបុណ្យសាលា (Events)</option>
                  <option value="TRANSPORT">ប្រេងឥន្ធនៈ & យានយន្ត (Transport)</option>
                  <option value="OTHER">ចំណាយផ្សេងៗ (Other)</option>
                </select>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-gray-700 font-semibold mb-1">ទឹកប្រាក់ ($) *</label>
                  <input
                    type="number"
                    step="0.01"
                    min="0.01"
                    value={expenseForm.amount}
                    onChange={(e) => setExpenseForm({ ...expenseForm, amount: parseFloat(e.target.value) || 0 })}
                    className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl font-mono text-xs"
                  />
                </div>
                <div>
                  <label className="block text-gray-700 font-semibold mb-1">កាលបរិច្ឆេទ *</label>
                  <input
                    type="date"
                    value={expenseForm.expenseDate}
                    onChange={(e) => setExpenseForm({ ...expenseForm, expenseDate: e.target.value })}
                    className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs font-mono"
                  />
                </div>
              </div>

              <div>
                <label className="block text-gray-700 font-semibold mb-1">បរិយាយនៃការចំណាយ *</label>
                <textarea
                  rows={3}
                  placeholder="បញ្ជាក់ព័ត៌មានលម្អិត..."
                  value={expenseForm.description}
                  onChange={(e) => setExpenseForm({ ...expenseForm, description: e.target.value })}
                  className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                />
              </div>

              <div>
                <label className="block text-gray-700 font-semibold mb-1">អនុម័តដោយ</label>
                <input
                  type="text"
                  placeholder="នាយកសាលា..."
                  value={expenseForm.approvedBy || ''}
                  onChange={(e) => setExpenseForm({ ...expenseForm, approvedBy: e.target.value })}
                  className="w-full px-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs"
                />
              </div>

              <div className="pt-2 flex items-center justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setShowExpenseModal(false)}
                  className="px-4 py-2 border border-gray-200 rounded-xl text-gray-600 hover:bg-gray-50"
                >
                  បោះបង់
                </button>
                <button
                  type="button"
                  disabled={expenseMutation.isPending || !expenseForm.description || expenseForm.amount <= 0}
                  onClick={() => expenseMutation.mutate(expenseForm)}
                  className="px-5 py-2 bg-purple-600 hover:bg-purple-700 text-white font-bold rounded-xl shadow-sm transition disabled:opacity-50"
                >
                  {expenseMutation.isPending ? 'កំពុងកត់ត្រា...' : 'រក្សាទុកចំណាយ'}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
