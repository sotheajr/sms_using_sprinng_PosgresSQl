import React, { useState, useEffect } from 'react';
import { RoomDto, CreateRoomRequest, UpdateRoomRequest } from '../../types';
import { X, DoorOpen, AlertCircle } from 'lucide-react';

interface RoomModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSubmit: (data: CreateRoomRequest | UpdateRoomRequest) => Promise<void>;
  roomToEdit: RoomDto | null;
  isLoading: boolean;
  error: string | null;
}

export const RoomModal: React.FC<RoomModalProps> = ({
  isOpen,
  onClose,
  onSubmit,
  roomToEdit,
  isLoading,
  error,
}) => {
  const [name, setName] = useState('');
  const [capacity, setCapacity] = useState<number>(40);
  const [type, setType] = useState('CLASSROOM');
  const [isActive, setIsActive] = useState<number>(1);
  const [validationError, setValidationError] = useState<string | null>(null);

  useEffect(() => {
    if (roomToEdit) {
      setName(roomToEdit.name || '');
      setCapacity(roomToEdit.capacity || 40);
      setType(roomToEdit.type || 'CLASSROOM');
      setIsActive(roomToEdit.isActive !== undefined ? roomToEdit.isActive : 1);
    } else {
      setName('');
      setCapacity(40);
      setType('CLASSROOM');
      setIsActive(1);
    }
    setValidationError(null);
  }, [roomToEdit, isOpen]);

  if (!isOpen) return null;

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setValidationError(null);

    if (!name.trim()) {
      setValidationError('សូមបញ្ចូលឈ្មោះបន្ទប់រៀន');
      return;
    }
    if (capacity <= 0) {
      setValidationError('ចំណុះបន្ទប់ត្រូវតែធំជាង 0');
      return;
    }

    const payload: CreateRoomRequest | UpdateRoomRequest = {
      name: name.trim(),
      capacity: Number(capacity),
      type,
      isActive,
    };

    await onSubmit(payload);
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center overflow-y-auto bg-black bg-opacity-50 p-4">
      <div className="relative w-full max-w-lg rounded-2xl bg-white shadow-2xl">
        <div className="flex items-center justify-between border-b border-gray-100 px-6 py-4">
          <div className="flex items-center space-x-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-indigo-50 text-indigo-600">
              <DoorOpen className="h-5 w-5" />
            </div>
            <div>
              <h2 className="text-lg font-bold text-gray-800">
                {roomToEdit ? 'កែប្រែព័ត៌មានបន្ទប់' : 'បន្ថែមបន្ទប់ថ្មី'}
              </h2>
              <p className="text-xs text-gray-500">កំណត់ឈ្មោះ ប្រភេទ និងចំណុះបន្ទប់</p>
            </div>
          </div>
          <button
            onClick={onClose}
            className="rounded-lg p-1.5 text-gray-400 hover:bg-gray-100 hover:text-gray-600"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="p-6">
          {(error || validationError) && (
            <div className="mb-4 flex items-center space-x-2 rounded-xl border border-red-200 bg-red-50 p-3 text-sm text-red-600">
              <AlertCircle className="h-4 w-4 shrink-0" />
              <span>{error || validationError}</span>
            </div>
          )}

          <div className="space-y-4">
            <div>
              <label className="mb-1 block text-sm font-semibold text-gray-700">
                ឈ្មោះបន្ទប់ <span className="text-red-500">*</span>
              </label>
              <input
                type="text"
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder="ឧ. បន្ទប់ ១០១, បន្ទប់ពិសោធន៍ A"
                className="w-full rounded-xl border border-gray-200 px-3.5 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
                required
              />
            </div>

            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="mb-1 block text-sm font-semibold text-gray-700">
                  ចំណុះ (សិស្ស) <span className="text-red-500">*</span>
                </label>
                <input
                  type="number"
                  min="1"
                  value={capacity}
                  onChange={(e) => setCapacity(parseInt(e.target.value) || 0)}
                  className="w-full rounded-xl border border-gray-200 px-3.5 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
                  required
                />
              </div>

              <div>
                <label className="mb-1 block text-sm font-semibold text-gray-700">
                  ប្រភេទបន្ទប់ <span className="text-red-500">*</span>
                </label>
                <select
                  value={type}
                  onChange={(e) => setType(e.target.value)}
                  className="w-full rounded-xl border border-gray-200 px-3.5 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
                >
                  <option value="CLASSROOM">បន្ទប់រៀនទូទៅ (Classroom)</option>
                  <option value="LAB">បន្ទប់ពិសោធន៍ (Lab)</option>
                  <option value="LIBRARY">បណ្ណាល័យ (Library)</option>
                  <option value="OTHER">ផ្សេងៗ (Other)</option>
                </select>
              </div>
            </div>

            <div className="flex items-center space-x-2 pt-2">
              <input
                type="checkbox"
                id="isActiveRoom"
                checked={isActive === 1}
                onChange={(e) => setIsActive(e.target.checked ? 1 : 0)}
                className="h-4 w-4 rounded border-gray-300 text-indigo-600 focus:ring-indigo-500"
              />
              <label htmlFor="isActiveRoom" className="text-sm font-medium text-gray-700 cursor-pointer">
                បើកដំណើរការបន្ទប់នេះ (Active)
              </label>
            </div>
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
              <span>{roomToEdit ? 'រក្សាទុកការកែប្រែ' : 'បង្កើតបន្ទប់'}</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
