import React, { useState, useEffect } from 'react';
import { useQuery } from '@tanstack/react-query';
import { classroomApi } from '../../api/classroom';
import { studentsApi } from '../../api/students';
import { StudentCardBatchDto, StudentCardItem } from '../../types';
import QRCode from 'qrcode';
import { X, Printer, CreditCard, Building2, User, RefreshCw, Calendar, Sparkles } from 'lucide-react';

interface IdCardBatchPrintModalProps {
  isOpen: boolean;
  onClose: () => void;
  defaultClassId?: number;
}

export const IdCardBatchPrintModal: React.FC<IdCardBatchPrintModalProps> = ({
  isOpen,
  onClose,
  defaultClassId,
}) => {
  const [selectedClassId, setSelectedClassId] = useState<number | undefined>(defaultClassId);
  const [qrCodes, setQrCodes] = useState<Record<string, string>>({});

  // Fetch classes
  const { data: classesPage } = useQuery({
    queryKey: ['classes'],
    queryFn: () => classroomApi.getClasses({ size: 100 }),
    enabled: isOpen,
  });
  const classes = classesPage?.content || [];

  // Fetch ID card batch for selected class
  const {
    data: batchData,
    isLoading: isBatchLoading,
    refetch,
  } = useQuery({
    queryKey: ['idCardsBatch', selectedClassId],
    queryFn: () => studentsApi.getCardBatchForClass(selectedClassId!),
    enabled: isOpen && !!selectedClassId,
  });

  useEffect(() => {
    if (defaultClassId) {
      setSelectedClassId(defaultClassId);
    } else if (classesPage?.content && classesPage.content.length > 0 && !selectedClassId) {
      setSelectedClassId(classesPage.content[0].id);
    }
  }, [defaultClassId, classesPage]);

  // Generate QR codes for all students in the batch
  useEffect(() => {
    if (batchData?.cards && batchData.cards.length > 0) {
      const generateAllQrs = async () => {
        const qrMap: Record<string, string> = {};
        for (const card of batchData.cards) {
          try {
            const dataUrl = await QRCode.toDataURL(card.studentCode, {
              width: 100,
              margin: 1,
              color: {
                dark: '#0f172a',
                light: '#ffffff',
              },
            });
            qrMap[card.studentCode] = dataUrl;
          } catch (e) {
            console.error('Error generating QR for', card.studentCode, e);
          }
        }
        setQrCodes(qrMap);
      };
      generateAllQrs();
    }
  }, [batchData]);

  if (!isOpen) return null;

  const handlePrint = () => {
    window.print();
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

  const template = batchData?.template;

  return (
    <div className="fixed inset-0 z-50 overflow-y-auto bg-black bg-opacity-60 flex items-center justify-center p-2 sm:p-4 print:p-0 print:bg-white print:static print:inset-auto">
      {/* Print Stylesheet */}
      <style>{`
        @media print {
          body * {
            visibility: hidden;
          }
          #idcard-print-container, #idcard-print-container * {
            visibility: visible;
          }
          #idcard-print-container {
            position: absolute;
            left: 0;
            top: 0;
            width: 100%;
            padding: 0;
            margin: 0;
            background: white !important;
          }
          .no-print {
            display: none !important;
          }
          .a4-page {
            box-shadow: none !important;
            margin: 0 auto !important;
            page-break-after: always;
            border: none !important;
          }
        }
        @page {
          size: A4 portrait;
          margin: 10mm 8mm;
        }
      `}</style>

      <div className="bg-white rounded-2xl shadow-2xl max-w-5xl w-full max-h-[95vh] flex flex-col print:shadow-none print:max-w-none print:h-auto print:rounded-none">
        {/* Header - Non-printable */}
        <div className="no-print flex items-center justify-between px-6 py-4 border-b border-gray-200 bg-gray-50 rounded-t-2xl">
          <div className="flex items-center space-x-3">
            <CreditCard className="w-6 h-6 text-indigo-600" />
            <div>
              <h2 className="text-lg font-bold text-gray-800">បោះពុម្ពកាតសិស្សជាបាច់តាមថ្នាក់រៀន</h2>
              <p className="text-xs text-gray-500">A4 Layout មានបន្ទាត់កាត់ (Cut Marks) និង QR Code</p>
            </div>
          </div>

          <div className="flex items-center space-x-3">
            <select
              value={selectedClassId || ''}
              onChange={(e) => setSelectedClassId(e.target.value ? Number(e.target.value) : undefined)}
              className="px-3 py-1.5 border border-gray-300 rounded-lg text-sm bg-white font-medium focus:ring-2 focus:ring-indigo-500"
            >
              <option value="">-- ជ្រើសរើសថ្នាក់រៀន --</option>
              {classes.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name} ({c.academicYearName || ''})
                </option>
              ))}
            </select>

            <button
              onClick={handlePrint}
              disabled={!batchData || batchData.cards.length === 0}
              className="inline-flex items-center space-x-2 px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-semibold hover:bg-indigo-700 disabled:opacity-50 shadow-sm transition-colors"
            >
              <Printer className="w-4 h-4" />
              <span>បោះពុម្ព (Print)</span>
            </button>

            <button
              onClick={onClose}
              className="text-gray-400 hover:text-gray-600 p-1.5 rounded-lg hover:bg-gray-200 transition-colors"
            >
              <X className="w-5 h-5" />
            </button>
          </div>
        </div>

        {/* Modal Body / Print Preview Container */}
        <div id="idcard-print-container" className="flex-1 overflow-y-auto p-6 bg-gray-100 print:bg-white print:p-0">
          {isBatchLoading && (
            <div className="no-print flex items-center justify-center py-20 text-gray-500 space-x-2">
              <RefreshCw className="w-6 h-6 animate-spin text-indigo-600" />
              <span>កំពុងរៀបចំទិន្នន័យកាតសិស្ស និងបង្កើត QR Code...</span>
            </div>
          )}

          {!isBatchLoading && (!batchData || batchData.cards.length === 0) && (
            <div className="no-print text-center py-20 bg-white rounded-xl border border-gray-200">
              <CreditCard className="w-12 h-12 text-gray-300 mx-auto mb-3" />
              <p className="text-gray-600 font-medium">មិនមានសិស្សសកម្មក្នុងថ្នាក់នេះដើម្បីបោះពុម្ពកាតឡើយ</p>
              <p className="text-xs text-gray-400 mt-1">សូមជ្រើសរើសថ្នាក់រៀនផ្សេង ឬចុះឈ្មោះសិស្សចូលរៀនជាមុន</p>
            </div>
          )}

          {!isBatchLoading && batchData && batchData.cards.length > 0 && (
            <div className="space-y-6">
              {/* Batch Stats Toolbar - Non-printable */}
              <div className="no-print flex items-center justify-between p-3 bg-white border border-gray-200 rounded-xl text-sm">
                <div className="flex items-center space-x-4">
                  <span className="font-semibold text-gray-700">
                    ថ្នាក់រៀន៖ <span className="text-indigo-600 font-bold">{batchData.className}</span>
                  </span>
                  <span className="text-gray-400">|</span>
                  <span className="text-gray-600">
                    ឆ្នាំសិក្សា៖ <span className="font-medium text-gray-800">{batchData.academicYearName}</span>
                  </span>
                  <span className="text-gray-400">|</span>
                  <span className="text-gray-600">
                    ចំនួនកាតសរុប៖ <span className="font-bold text-emerald-600">{batchData.cards.length} សន្លឹក</span>
                  </span>
                </div>
                <div className="text-xs text-gray-500">
                  រៀបចំលើទំព័រ A4 (៨ កាតក្នុងមួយទំព័រ)
                </div>
              </div>

              {/* A4 Printable Grid Sheet */}
              <div className="a4-page bg-white p-4 shadow-lg rounded-xl border border-gray-200 mx-auto max-w-[210mm] min-h-[297mm]">
                {/* 2 columns grid for standard CR80 ID cards */}
                <div className="grid grid-cols-2 gap-4">
                  {batchData.cards.map((card, index) => (
                    <div
                      key={card.studentId}
                      className="relative border-2 border-dashed border-gray-300 rounded-xl p-3 bg-white overflow-hidden shadow-sm flex flex-col justify-between"
                      style={{ height: '68mm' }} // calibrated for 4 rows per A4 page with margins
                    >
                      {/* Corner Cut Marks */}
                      <div className="absolute top-0 left-0 w-2 h-2 border-t-2 border-l-2 border-gray-400 -m-0.5 pointer-events-none" />
                      <div className="absolute top-0 right-0 w-2 h-2 border-t-2 border-r-2 border-gray-400 -m-0.5 pointer-events-none" />
                      <div className="absolute bottom-0 left-0 w-2 h-2 border-b-2 border-l-2 border-gray-400 -m-0.5 pointer-events-none" />
                      <div className="absolute bottom-0 right-0 w-2 h-2 border-b-2 border-r-2 border-gray-400 -m-0.5 pointer-events-none" />

                      {/* Card Content Top: Header */}
                      <div
                        className="rounded-lg p-2 text-white flex items-center justify-between"
                        style={{ backgroundColor: template?.backgroundColor || '#1e3a8a' }}
                      >
                        <div className="flex items-center space-x-2">
                          {template?.logoUrl ? (
                            <img
                              src={template.logoUrl}
                              alt="Logo"
                              className="w-7 h-7 object-contain rounded-full bg-white p-0.5"
                            />
                          ) : (
                            <div className="w-7 h-7 rounded-full bg-white text-indigo-900 flex items-center justify-center font-bold text-xs">
                              SMS
                            </div>
                          )}
                          <div className="leading-tight">
                            <h3 className="font-bold text-xs text-white">
                              {template?.schoolNameKm || 'សាលារៀនគំរូ'}
                            </h3>
                            <p className="text-[9px] text-gray-200">
                              {template?.schoolNameEn || 'MODEL SCHOOL'}
                            </p>
                          </div>
                        </div>
                        <span className="text-[10px] uppercase font-bold tracking-wider px-2 py-0.5 bg-white/20 rounded">
                          កាតសិស្ស
                        </span>
                      </div>

                      {/* Card Middle: Photo + Info + QR */}
                      <div className="grid grid-cols-12 gap-2 my-1 items-center flex-1">
                        {/* Photo (3 cols) */}
                        <div className="col-span-3 flex flex-col items-center">
                          {card.photo ? (
                            <img
                              src={card.photo}
                              alt={card.nameKm}
                              className="w-16 h-20 object-cover rounded-lg border-2 border-indigo-200 shadow-sm"
                            />
                          ) : (
                            <div className="w-16 h-20 rounded-lg bg-gray-100 border-2 border-gray-200 flex flex-col items-center justify-center text-gray-400">
                              <User className="w-8 h-8" />
                              <span className="text-[9px] mt-1 text-gray-400">គ្មានរូបថត</span>
                            </div>
                          )}
                        </div>

                        {/* Student Details (6 cols) */}
                        <div className="col-span-6 space-y-0.5 text-left text-gray-800">
                          <div className="font-bold text-xs text-indigo-900 truncate">
                            {card.nameKm}
                          </div>
                          {card.nameEn && (
                            <div className="text-[10px] text-gray-500 font-semibold truncate">
                              {card.nameEn}
                            </div>
                          )}
                          <div className="text-[10px] text-gray-600 mt-1">
                            <span className="font-medium text-gray-500">អត្តលេខ៖</span>{' '}
                            <span className="font-mono font-bold text-indigo-700">{card.studentCode}</span>
                          </div>
                          <div className="text-[10px] text-gray-600">
                            <span className="font-medium text-gray-500">ថ្នាក់៖</span>{' '}
                            <span className="font-bold">{batchData.className}</span>
                          </div>
                          <div className="text-[9px] text-gray-500">
                            <span>ភេទ៖ {card.gender === 'MALE' ? 'ប្រុស' : 'ស្រី'}</span>
                            <span className="mx-1">|</span>
                            <span>ថ្ងៃកំណើត៖ {formatDate(card.dob)}</span>
                          </div>
                          <div className="text-[9px] text-gray-500 font-mono">
                            កាតលេខ៖ {card.cardNo}
                          </div>
                        </div>

                        {/* QR Code (3 cols) */}
                        <div className="col-span-3 flex flex-col items-center justify-center">
                          {qrCodes[card.studentCode] ? (
                            <img
                              src={qrCodes[card.studentCode]}
                              alt={`QR ${card.studentCode}`}
                              className="w-16 h-16 object-contain border border-gray-200 rounded p-0.5"
                            />
                          ) : (
                            <div className="w-16 h-16 bg-gray-50 border border-gray-200 rounded flex items-center justify-center text-[8px] text-gray-400">
                              QR Code
                            </div>
                          )}
                          <span className="text-[8px] text-gray-400 mt-0.5 font-mono">SCAN ME</span>
                        </div>
                      </div>

                      {/* Card Bottom: Footer */}
                      <div className="pt-1 border-t border-gray-200 flex items-center justify-between text-[8px] text-gray-500">
                        <span className="truncate max-w-[65%]">
                          {template?.footerText || 'កាតនេះជាកម្មសិទ្ធិរបស់សាលា'}
                        </span>
                        <span>
                          សុពលភាព៖ {formatDate(card.expiryDate)}
                        </span>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
