import React from 'react';
import { Printer, X, CheckCircle2, Building, DollarSign } from 'lucide-react';
import { ReceiptDto } from '../../types';

interface ReceiptModalProps {
  receipt: ReceiptDto | null;
  onClose: () => void;
}

export const ReceiptModal: React.FC<ReceiptModalProps> = ({ receipt, onClose }) => {
  if (!receipt) return null;

  const handlePrint = () => {
    window.print();
  };

  const formatCurrency = (amount: number, currency: string = 'USD') => {
    if (currency === 'KHR') {
      return `${amount.toLocaleString()} ៛`;
    }
    return `$${amount.toFixed(2)}`;
  };

  return (
    <div className="fixed inset-0 z-50 overflow-y-auto bg-black/60 flex items-center justify-center p-4">
      {/* Container */}
      <div className="bg-white rounded-2xl shadow-2xl max-w-2xl w-full overflow-hidden flex flex-col max-h-[90vh]">
        {/* Modal Action Bar (Hidden when printing) */}
        <div className="flex items-center justify-between px-6 py-3.5 bg-gray-50 border-b border-gray-200 print:hidden">
          <div className="flex items-center gap-2 text-emerald-700">
            <CheckCircle2 className="w-5 h-5" />
            <span className="font-khmer font-semibold text-sm">ការទូទាត់ប្រាក់ជោគជ័យ</span>
          </div>
          <div className="flex items-center gap-2">
            <button
              onClick={handlePrint}
              className="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-khmer font-medium rounded-lg flex items-center gap-2 shadow-sm transition"
            >
              <Printer className="w-4 h-4" />
              <span>បោះពុម្ពបង្កាន់ដៃ</span>
            </button>
            <button
              onClick={onClose}
              className="p-2 text-gray-400 hover:text-gray-600 hover:bg-gray-100 rounded-lg transition"
            >
              <X className="w-5 h-5" />
            </button>
          </div>
        </div>

        {/* Printable Receipt Content */}
        <div className="p-8 overflow-y-auto font-khmer text-gray-800 print:p-0 print:m-0" id="printable-receipt">
          {/* Header */}
          <div className="text-center mb-6">
            <div className="font-moul text-sm text-gray-800 tracking-wider mb-1">ព្រះរាជាណាចក្រកម្ពុជា</div>
            <div className="font-moul text-xs text-gray-700 tracking-wider">ជាតិ សាសនា ព្រះមហាក្សត្រ</div>
            <div className="w-24 h-0.5 bg-amber-600 mx-auto mt-2 mb-4"></div>

            <div className="font-moul text-lg text-indigo-900 mb-0.5">{receipt.schoolNameKm || 'សាលារៀន ជំនាន់ថ្មី'}</div>
            <div className="text-xs text-gray-500 font-sans">NEW GENERATION SCHOOL</div>
            <div className="text-xs text-gray-600 mt-1">
              អាសយដ្ឋាន៖ {receipt.schoolAddress || 'រាជធានីភ្នំពេញ'} | ទូរស័ព្ទ៖ {receipt.schoolPhone || '012 345 678'}
            </div>
          </div>

          <div className="text-center my-4 py-2 border-y-2 border-indigo-900/40">
            <h2 className="font-moul text-base text-indigo-950">បង្កាន់ដៃទទួលប្រាក់</h2>
            <div className="text-[11px] font-semibold tracking-widest text-gray-600 uppercase font-sans">OFFICIAL RECEIPT</div>
          </div>

          {/* Meta Information Grid */}
          <div className="grid grid-cols-2 gap-4 text-xs mb-6 bg-gray-50/80 p-3.5 rounded-xl border border-gray-100">
            <div className="space-y-1.5">
              <div className="flex">
                <span className="w-28 text-gray-500">លេខបង្កាន់ដៃ (No):</span>
                <span className="font-mono font-bold text-indigo-700">{receipt.receiptNo}</span>
              </div>
              <div className="flex">
                <span className="w-28 text-gray-500">លេខវិក្កយបត្រ:</span>
                <span className="font-mono font-medium text-gray-800">{receipt.invoiceNo}</span>
              </div>
              <div className="flex">
                <span className="w-28 text-gray-500">កាលបរិច្ឆេទ:</span>
                <span className="font-medium text-gray-800">
                  {receipt.paidAt ? new Date(receipt.paidAt).toLocaleString('km-KH') : 'ថ្ងៃនេះ'}
                </span>
              </div>
              <div className="flex">
                <span className="w-28 text-gray-500">វិធីសាស្ត្រទូទាត់:</span>
                <span className="font-semibold text-emerald-700">
                  {receipt.paymentMethod === 'CASH'
                    ? 'សាច់ប្រាក់ (CASH)'
                    : receipt.paymentMethod === 'BANK'
                    ? 'ផ្ទេរធនាគារ (BANK)'
                    : 'KHQR (Scan to Pay)'}
                </span>
              </div>
            </div>

            <div className="space-y-1.5">
              <div className="flex">
                <span className="w-28 text-gray-500">អត្តលេខសិស្ស:</span>
                <span className="font-mono font-bold text-gray-900">{receipt.studentCode}</span>
              </div>
              <div className="flex">
                <span className="w-28 text-gray-500">ឈ្មោះសិស្ស:</span>
                <span className="font-semibold text-gray-900">{receipt.studentNameKm}</span>
              </div>
              {receipt.studentNameEn && (
                <div className="flex">
                  <span className="w-28 text-gray-500">ជាអក្សរឡាតាំង:</span>
                  <span className="font-sans font-medium text-gray-800 uppercase">{receipt.studentNameEn}</span>
                </div>
              )}
              <div className="flex">
                <span className="w-28 text-gray-500">ថ្នាក់រៀន:</span>
                <span className="font-medium text-indigo-800">{receipt.className || 'ថ្នាក់រៀន'}</span>
              </div>
            </div>
          </div>

          {/* Table of Lines */}
          <div className="mb-6 overflow-hidden rounded-lg border border-gray-200">
            <table className="w-full text-xs">
              <thead className="bg-indigo-900 text-white font-khmer">
                <tr>
                  <th className="py-2 px-3 text-center w-12">ល.រ</th>
                  <th className="py-2 px-3 text-left">បរិយាយមុខទំនិញ / សេវាកម្ម</th>
                  <th className="py-2 px-3 text-center w-16">ចំនួន</th>
                  <th className="py-2 px-3 text-right w-24">តម្លៃឯកតា</th>
                  <th className="py-2 px-3 text-right w-28">សរុប</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {receipt.invoiceLines && receipt.invoiceLines.length > 0 ? (
                  receipt.invoiceLines.map((line, idx) => (
                    <tr key={line.id || idx} className="hover:bg-gray-50/50">
                      <td className="py-2 px-3 text-center text-gray-500">{idx + 1}</td>
                      <td className="py-2 px-3 font-medium text-gray-800">{line.description}</td>
                      <td className="py-2 px-3 text-center font-mono">{line.quantity}</td>
                      <td className="py-2 px-3 text-right font-mono text-gray-600">
                        {formatCurrency(line.unitPrice, line.currency)}
                      </td>
                      <td className="py-2 px-3 text-right font-mono font-semibold text-gray-900">
                        {formatCurrency(line.amount, line.currency)}
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td className="py-2 px-3 text-center text-gray-500">1</td>
                    <td className="py-2 px-3 font-medium text-gray-800">ថ្លៃសិក្សា & សេវាកម្មប្រចាំខែ</td>
                    <td className="py-2 px-3 text-center font-mono">1</td>
                    <td className="py-2 px-3 text-right font-mono text-gray-600">
                      {formatCurrency(receipt.invoiceTotal, receipt.currency)}
                    </td>
                    <td className="py-2 px-3 text-right font-mono font-semibold text-gray-900">
                      {formatCurrency(receipt.invoiceTotal, receipt.currency)}
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>

          {/* Financial Breakdown Summary */}
          <div className="flex justify-end mb-8">
            <div className="w-72 bg-gray-50 rounded-xl p-3.5 border border-gray-200 text-xs space-y-1.5 font-khmer">
              <div className="flex justify-between text-gray-600">
                <span>សរុបវិក្កយបត្រ (Total):</span>
                <span className="font-mono font-medium">{formatCurrency(receipt.invoiceTotal, receipt.currency)}</span>
              </div>
              {receipt.previousPaid > 0 && (
                <div className="flex justify-between text-gray-600">
                  <span>ប្រាក់បានបង់ពីមុន (Previous):</span>
                  <span className="font-mono text-emerald-700">-{formatCurrency(receipt.previousPaid, receipt.currency)}</span>
                </div>
              )}
              <div className="border-t border-gray-200 pt-1.5 flex justify-between font-bold text-sm text-indigo-950">
                <span>ប្រាក់បានបង់លើកនេះ:</span>
                <span className="font-mono text-indigo-600">{formatCurrency(receipt.amountPaid, receipt.currency)}</span>
              </div>
              {receipt.amountKhr && (
                <div className="flex justify-between text-[11px] text-gray-500 font-sans">
                  <span>គិតជាប្រាក់រៀល (KHR):</span>
                  <span className="font-mono font-semibold text-gray-700">{receipt.amountKhr.toLocaleString()} ៛</span>
                </div>
              )}
              <div className="border-t border-gray-200 pt-1.5 flex justify-between font-semibold">
                <span className={receipt.remainingBalance > 0 ? 'text-amber-800' : 'text-emerald-700'}>
                  សមតុល្យនៅខ្វះ (Balance):
                </span>
                <span className={`font-mono ${receipt.remainingBalance > 0 ? 'text-amber-700 font-bold' : 'text-emerald-700'}`}>
                  {formatCurrency(receipt.remainingBalance, receipt.currency)}
                </span>
              </div>
            </div>
          </div>

          {receipt.note && (
            <div className="text-xs text-gray-500 italic mb-6">
              កំណត់សម្គាល់៖ {receipt.note}
            </div>
          )}

          {/* Signature Areas */}
          <div className="grid grid-cols-2 gap-8 text-center text-xs pt-4 border-t border-gray-200">
            <div>
              <div className="font-medium text-gray-700 mb-16">ហត្ថលេខាអ្នកបង់ប្រាក់</div>
              <div className="border-b border-gray-300 w-44 mx-auto mb-1"></div>
              <div className="text-gray-400 text-[11px]">(ហត្ថលេខា ឬស្នាមមេដៃ)</div>
            </div>
            <div>
              <div className="font-medium text-gray-700 mb-16">អ្នកទទួលប្រាក់ / បេឡាធិការ</div>
              <div className="border-b border-gray-300 w-44 mx-auto mb-1"></div>
              <div className="font-medium text-gray-900">{receipt.receivedByName || 'អ្នកគិតលុយ'}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
