import React from 'react';
import { TimetableGridDto, TimeSlotDto, TimetableEntryDto } from '../../types';
import { X, Printer } from 'lucide-react';

interface TimetablePrintModalProps {
  isOpen: boolean;
  onClose: () => void;
  gridData: TimetableGridDto | null;
}

const dayNamesKm: Record<string, string> = {
  MONDAY: 'ថ្ងៃច័ន្ទ',
  TUESDAY: 'ថ្ងៃអង្គារ',
  WEDNESDAY: 'ថ្ងៃពុធ',
  THURSDAY: 'ថ្ងៃព្រហស្បតិ៍',
  FRIDAY: 'ថ្ងៃសុក្រ',
  SATURDAY: 'ថ្ងៃសៅរ៍',
  SUNDAY: 'ថ្ងៃអាទិត្យ',
};

export const TimetablePrintModal: React.FC<TimetablePrintModalProps> = ({
  isOpen,
  onClose,
  gridData,
}) => {
  if (!isOpen || !gridData) return null;

  const handlePrint = () => {
    window.print();
  };

  // Helper to find entry in a cell
  const getCellEntry = (day: string, slotId: number): TimetableEntryDto | undefined => {
    return gridData.entries.find(
      (e) => e.dayOfWeek.toUpperCase() === day.toUpperCase() && e.timeSlotId === slotId
    );
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center overflow-y-auto bg-black/60 p-4 backdrop-blur-sm print:p-0 print:bg-white">
      <div className="relative w-full max-w-5xl rounded-2xl bg-white shadow-2xl transition-all print:shadow-none print:w-full print:max-w-none">
        {/* Modal Toolbar (hidden when printing) */}
        <div className="flex items-center justify-between border-b border-gray-100 px-6 py-4 print:hidden">
          <div className="flex items-center gap-2">
            <Printer className="h-5 w-5 text-indigo-600" />
            <span className="font-semibold text-gray-900">ទម្រង់បោះពុម្ពកាលវិភាគសិក្សា</span>
          </div>
          <div className="flex items-center gap-3">
            <button
              onClick={handlePrint}
              className="flex items-center gap-2 rounded-xl bg-indigo-600 px-4 py-2 text-sm font-medium text-white shadow hover:bg-indigo-700 transition-colors"
            >
              <Printer className="h-4 w-4" />
              <span>បោះពុម្ព (Print)</span>
            </button>
            <button
              onClick={onClose}
              className="rounded-lg p-1.5 text-gray-400 hover:bg-gray-100 hover:text-gray-600"
            >
              <X className="h-5 w-5" />
            </button>
          </div>
        </div>

        {/* Printable Sheet */}
        <div className="p-8 text-gray-900 print:p-6" id="printable-timetable">
          {/* Official Cambodian Header */}
          <div className="flex items-start justify-between border-b-2 border-double border-gray-300 pb-4 mb-6">
            <div className="text-left space-y-1">
              <p className="text-sm font-semibold tracking-wider">ក្រសួងអប់រំ យុវជន និងកីឡា</p>
              <p className="text-sm font-semibold text-indigo-900">សាលារៀន ជំនាន់ថ្មី</p>
              <p className="text-xs text-gray-500">ប្រព័ន្ធគ្រប់គ្រងសាលារៀន (SMS)</p>
            </div>

            <div className="text-center space-y-1">
              <p className="text-base font-bold tracking-wider">ព្រះរាជាណាចក្រកម្ពុជា</p>
              <p className="text-sm font-medium tracking-wide">ជាតិ សាសនា ព្រះមហាក្សត្រ</p>
              <div className="mx-auto w-16 border-b border-gray-400 pt-1" />
            </div>
          </div>

          {/* Timetable Title */}
          <div className="text-center mb-6 space-y-1.5">
            <h2 className="text-xl font-bold tracking-wide text-indigo-950 uppercase">
              {gridData.title}
            </h2>
            <div className="flex items-center justify-center gap-6 text-xs text-gray-600 font-medium">
              {gridData.academicYearName && (
                <span>ឆ្នាំសិក្សា៖ <strong className="text-gray-900">{gridData.academicYearName}</strong></span>
              )}
              {gridData.shift && (
                <span>វេនសិក្សា៖ <strong className="text-gray-900">{gridData.shift === 'MORNING' ? 'ពេលព្រឹក' : gridData.shift === 'AFTERNOON' ? 'ពេលរសៀល' : 'ពេលល្ងាច'}</strong></span>
              )}
              <span>ប្រភេទ៖ <strong className="text-gray-900">{gridData.targetType === 'CLASS' ? 'ថ្នាក់រៀន' : gridData.targetType === 'TEACHER' ? 'គ្រូបង្រៀន' : 'បន្ទប់រៀន'}</strong></span>
            </div>
          </div>

          {/* Timetable Grid Table */}
          <div className="overflow-x-auto rounded-xl border border-gray-300">
            <table className="w-full border-collapse text-left text-xs">
              <thead>
                <tr className="bg-gray-100 text-gray-800 border-b border-gray-300">
                  <th className="border-r border-gray-300 p-2.5 font-bold text-center w-28">
                    ម៉ោងសិក្សា
                  </th>
                  {gridData.days.map((day) => (
                    <th key={day} className="border-r border-gray-300 p-2.5 font-bold text-center">
                      {dayNamesKm[day] || day}
                    </th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {gridData.timeSlots.map((slot) => {
                  if (slot.isBreak === 1) {
                    return (
                      <tr key={slot.id} className="bg-amber-50/60 border-b border-gray-200">
                        <td className="border-r border-gray-300 p-2 font-medium text-center text-amber-900">
                          <div>{slot.name}</div>
                          <div className="text-[10px] text-amber-700">({slot.startTime} - {slot.endTime})</div>
                        </td>
                        <td
                          colSpan={gridData.days.length}
                          className="p-2 text-center font-semibold text-amber-800 tracking-wider text-xs"
                        >
                          --- {slot.name} ({slot.startTime} - {slot.endTime}) ---
                        </td>
                      </tr>
                    );
                  }

                  return (
                    <tr key={slot.id} className="border-b border-gray-200 hover:bg-gray-50/50">
                      <td className="border-r border-gray-300 p-2.5 font-medium text-center bg-gray-50/80">
                        <div className="font-semibold text-gray-900">{slot.name}</div>
                        <div className="text-[10px] text-gray-500 font-mono">
                          {slot.startTime} - {slot.endTime}
                        </div>
                      </td>

                      {gridData.days.map((day) => {
                        const entry = getCellEntry(day, slot.id);
                        return (
                          <td
                            key={day}
                            className="border-r border-gray-300 p-2 align-top text-center"
                          >
                            {entry ? (
                              <div className="rounded-lg bg-indigo-50/80 p-2 border border-indigo-200/80 space-y-1">
                                <p className="font-bold text-indigo-950 text-xs">
                                  {entry.subjectNameKm}
                                </p>
                                {gridData.targetType !== 'TEACHER' && entry.teacherNameKm && (
                                  <p className="text-[11px] text-gray-700 font-medium">
                                    គ្រូ៖ {entry.teacherNameKm}
                                  </p>
                                )}
                                {gridData.targetType !== 'CLASS' && entry.className && (
                                  <p className="text-[11px] text-indigo-700 font-semibold">
                                    ថ្នាក់៖ {entry.className}
                                  </p>
                                )}
                                {gridData.targetType !== 'ROOM' && entry.roomName && (
                                  <p className="text-[10px] text-gray-500">
                                    បន្ទប់៖ {entry.roomName}
                                  </p>
                                )}
                              </div>
                            ) : (
                              <span className="text-gray-300">-</span>
                            )}
                          </td>
                        );
                      })}
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>

          {/* Signatures */}
          <div className="grid grid-cols-3 gap-6 pt-10 text-center text-xs">
            <div className="space-y-1">
              <p className="font-bold text-gray-800">បានឃើញ និងឯកភាព</p>
              <p className="font-semibold text-gray-700">នាយកសាលា</p>
              <div className="h-16" />
              <p className="text-gray-400 font-light">[ ហត្ថលេខា និងត្រា ]</p>
            </div>

            <div className="space-y-1">
              <p className="font-bold text-gray-800">ការិយាល័យសិក្សា</p>
              <p className="font-semibold text-gray-700">ប្រធានផ្នែកបច្ចេកទេស</p>
              <div className="h-16" />
              <p className="text-gray-400 font-light">[ ហត្ថលេខា ]</p>
            </div>

            <div className="space-y-1">
              <p className="text-gray-600 font-medium">
                រាជធានីភ្នំពេញ ថ្ងៃទី........ ខែ........ ឆ្នាំ២០២...
              </p>
              <p className="font-semibold text-gray-700">
                {gridData.targetType === 'CLASS' ? 'គ្រូបន្ទុកថ្នាក់' : 'អ្នករៀបចំកាលវិភាគ'}
              </p>
              <div className="h-16" />
              <p className="text-gray-400 font-light">[ ហត្ថលេខា ]</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
