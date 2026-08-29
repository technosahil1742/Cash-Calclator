import React, { useState } from 'react';
import { X, Plus, Trash2, RotateCcw, Check } from 'lucide-react';
import { Denomination } from '../types';
import { DEFAULT_DENOMINATIONS } from '../utils/storage';
import { CurrencyNoteGraphic } from './CurrencyNoteGraphic';

interface ManageDenominationsModalProps {
  denominations: Denomination[];
  onSave: (denoms: Denomination[]) => void;
  onClose: () => void;
}

export const ManageDenominationsModal: React.FC<ManageDenominationsModalProps> = ({
  denominations,
  onSave,
  onClose
}) => {
  const [list, setList] = useState<Denomination[]>([...denominations]);
  const [newValue, setNewValue] = useState<string>('');

  const handleToggle = (id: string) => {
    setList(prev => prev.map(d => d.id === id ? { ...d, enabled: !d.enabled } : d));
  };

  const handleAddCustom = (e: React.FormEvent) => {
    e.preventDefault();
    const val = parseInt(newValue, 10);
    if (!val || val <= 0) return;

    if (list.some(d => d.value === val)) {
      alert(`Denomination ₹${val} already exists!`);
      return;
    }

    const newDenom: Denomination = {
      id: `custom_${val}`,
      value: val,
      label: `₹${val}`,
      enabled: true,
      isCustom: true,
      color: 'border-teal-600/40 bg-teal-950/30 text-teal-300'
    };

    // Keep sorted descending
    const updated = [...list, newDenom].sort((a, b) => b.value - a.value);
    setList(updated);
    setNewValue('');
  };

  const handleRemove = (id: string) => {
    setList(prev => prev.filter(d => d.id !== id));
  };

  const handleResetToDefault = () => {
    if (confirm('Reset denominations to standard Indian currency notes?')) {
      setList(DEFAULT_DENOMINATIONS);
    }
  };

  const handleSaveAndClose = () => {
    onSave(list);
    onClose();
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/80 backdrop-blur-sm animate-in fade-in duration-200">
      <div className="bg-slate-900 border border-slate-700 rounded-2xl w-full max-w-md shadow-2xl overflow-hidden flex flex-col max-h-[90vh]">
        {/* Header */}
        <div className="px-5 py-4 bg-emerald-950/80 border-b border-emerald-800/40 flex items-center justify-between">
          <h2 className="text-lg font-bold text-white flex items-center gap-2">
            Manage Denominations
          </h2>
          <button
            onClick={onClose}
            className="p-1 rounded-lg text-slate-400 hover:text-white hover:bg-slate-800 transition-colors"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Content */}
        <div className="p-4 space-y-4 overflow-y-auto flex-1">
          {/* Add custom denomination form */}
          <form onSubmit={handleAddCustom} className="flex gap-2">
            <div className="relative flex-1">
              <span className="absolute left-3 top-2.5 text-slate-400 font-bold">₹</span>
              <input
                type="number"
                placeholder="e.g. 2000 or custom coin"
                value={newValue}
                onChange={e => setNewValue(e.target.value)}
                className="w-full pl-8 pr-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white placeholder-slate-500 focus:outline-none focus:border-emerald-500 text-sm font-mono"
              />
            </div>
            <button
              type="submit"
              disabled={!newValue}
              className="px-4 py-2 bg-emerald-600 hover:bg-emerald-500 disabled:opacity-40 text-white rounded-xl font-bold text-sm flex items-center gap-1 transition-all"
            >
              <Plus className="w-4 h-4" /> Add
            </button>
          </form>

          {/* List */}
          <div className="space-y-2">
            <div className="text-xs font-semibold text-slate-400 uppercase tracking-wider px-1">
              Active Notes & Coins
            </div>
            {list.map(denom => (
              <div
                key={denom.id}
                className="flex items-center justify-between p-2 bg-slate-800/60 border border-slate-700/60 rounded-2xl"
              >
                <div className="flex items-center gap-3">
                  <input
                    type="checkbox"
                    checked={denom.enabled}
                    onChange={() => handleToggle(denom.id)}
                    className="w-4 h-4 rounded text-emerald-600 focus:ring-emerald-500 bg-slate-700 border-slate-600 cursor-pointer"
                  />
                  <CurrencyNoteGraphic
                    value={denom.value}
                    label={denom.label}
                    size="sm"
                  />
                  <span className="font-mono font-bold text-sm text-white">
                    {denom.label}
                  </span>
                  {denom.isCustom && (
                    <span className="text-[10px] bg-teal-900/60 text-teal-300 px-1.5 py-0.5 rounded border border-teal-500/30">
                      Custom
                    </span>
                  )}
                </div>

                {denom.isCustom && (
                  <button
                    onClick={() => handleRemove(denom.id)}
                    className="p-1.5 text-rose-400 hover:bg-rose-950/40 rounded-lg transition-colors"
                    title="Remove custom note"
                  >
                    <Trash2 className="w-4 h-4" />
                  </button>
                )}
              </div>
            ))}
          </div>

          <button
            type="button"
            onClick={handleResetToDefault}
            className="w-full py-2 flex items-center justify-center gap-1.5 text-xs text-slate-400 hover:text-slate-200 border border-dashed border-slate-700 rounded-xl hover:bg-slate-800/40 transition-colors"
          >
            <RotateCcw className="w-3.5 h-3.5" /> Reset to Indian Standard Notes
          </button>
        </div>

        {/* Footer actions */}
        <div className="p-4 bg-slate-950 border-t border-slate-800 flex gap-2">
          <button
            type="button"
            onClick={onClose}
            className="flex-1 py-2.5 bg-slate-800 hover:bg-slate-700 text-slate-300 font-bold rounded-xl text-sm transition-colors"
          >
            Cancel
          </button>
          <button
            type="button"
            onClick={handleSaveAndClose}
            className="flex-1 py-2.5 bg-emerald-600 hover:bg-emerald-500 text-white font-bold rounded-xl text-sm flex items-center justify-center gap-1.5 shadow-lg shadow-emerald-900/30 transition-all"
          >
            <Check className="w-4 h-4" /> Apply Changes
          </button>
        </div>
      </div>
    </div>
  );
};
