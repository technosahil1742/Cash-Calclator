import React, { useState, useRef } from 'react';
import { 
  X, 
  Settings as SettingsIcon, 
  Moon, 
  Sun, 
  Globe, 
  Volume2, 
  Shield, 
  Lock, 
  Download, 
  Upload, 
  Trash2, 
  SlidersHorizontal, 
  Info, 
  Store, 
  Instagram,
  Check
} from 'lucide-react';
import { AppSettings, Denomination } from '../types';
import { exportAllDataJSON, importAllDataJSON, clearAllLocalData } from '../utils/storage';

interface SettingsModalProps {
  settings: AppSettings;
  onUpdateSettings: (newSettings: AppSettings) => void;
  onOpenManageDenominations: () => void;
  onOpenAbout: () => void;
  onClose: () => void;
  onSuccessMessage: (msg: string) => void;
}

export const SettingsModal: React.FC<SettingsModalProps> = ({
  settings,
  onUpdateSettings,
  onOpenManageDenominations,
  onOpenAbout,
  onClose,
  onSuccessMessage
}) => {
  const [localSettings, setLocalSettings] = useState<AppSettings>({ ...settings });
  const [pinInput, setPinInput] = useState<string>(settings.pinCode || '');
  const fileInputRef = useRef<HTMLInputElement>(null);

  const handleSave = () => {
    onUpdateSettings({
      ...localSettings,
      pinCode: pinInput
    });
    onSuccessMessage('Settings saved successfully!');
    onClose();
  };

  const handleExportBackup = () => {
    const jsonStr = exportAllDataJSON();
    const blob = new Blob([jsonStr], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `CashCalculator_Backup_${new Date().toISOString().slice(0, 10)}.json`;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);
    onSuccessMessage('Backup downloaded successfully!');
  };

  const handleImportBackup = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    const reader = new FileReader();
    reader.onload = event => {
      const content = event.target?.result as string;
      if (content) {
        const result = importAllDataJSON(content);
        if (result.success) {
          onSuccessMessage(result.message);
          setTimeout(() => window.location.reload(), 800);
        } else {
          alert(result.message);
        }
      }
    };
    reader.readAsText(file);
  };

  const handleClearAllData = () => {
    if (confirm('DANGER: This will delete all your cash counts, bills, and khata records. Are you sure?')) {
      if (confirm('Confirm permanent deletion? This cannot be undone.')) {
        clearAllLocalData();
        onSuccessMessage('All data erased');
        setTimeout(() => window.location.reload(), 600);
      }
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-3 sm:p-4 bg-black/85 backdrop-blur-sm animate-in fade-in duration-200">
      <div className="bg-slate-900 border border-slate-700 rounded-3xl w-full max-w-lg shadow-2xl overflow-hidden flex flex-col max-h-[92vh]">
        {/* Header */}
        <div className="px-4 py-3.5 bg-emerald-950/90 border-b border-emerald-800/40 flex items-center justify-between">
          <div className="flex items-center gap-2">
            <SettingsIcon className="w-5 h-5 text-emerald-400" />
            <h2 className="text-base font-extrabold text-white uppercase tracking-tight">
              App Settings
            </h2>
          </div>

          <button
            onClick={onClose}
            className="p-1.5 rounded-lg text-slate-400 hover:text-white hover:bg-slate-800"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Settings Body */}
        <div className="p-4 overflow-y-auto flex-1 space-y-4 text-xs sm:text-sm">
          {/* Shop / Business Branding */}
          <div className="bg-slate-850 border border-slate-750 rounded-2xl p-3.5 space-y-2.5">
            <div className="text-xs font-bold text-slate-300 uppercase tracking-wider flex items-center gap-1.5">
              <Store className="w-4 h-4 text-emerald-400" />
              <span>Business & Receipt Profile</span>
            </div>

            <div>
              <label className="text-slate-400 block mb-1 text-[11px]">Shop / Store Name</label>
              <input
                type="text"
                value={localSettings.shopName}
                onChange={e => setLocalSettings({ ...localSettings, shopName: e.target.value })}
                className="w-full px-3 py-1.5 bg-slate-900 border border-slate-700 rounded-xl text-white font-medium"
              />
            </div>

            <div>
              <label className="text-slate-400 block mb-1 text-[11px]">Receipt Title Header</label>
              <input
                type="text"
                value={localSettings.receiptHeader}
                onChange={e => setLocalSettings({ ...localSettings, receiptHeader: e.target.value })}
                className="w-full px-3 py-1.5 bg-slate-900 border border-slate-700 rounded-xl text-white font-medium"
              />
            </div>

            <div>
              <label className="text-slate-400 block mb-1 text-[11px]">Receipt Footer Note</label>
              <input
                type="text"
                value={localSettings.receiptFooter}
                onChange={e => setLocalSettings({ ...localSettings, receiptFooter: e.target.value })}
                className="w-full px-3 py-1.5 bg-slate-900 border border-slate-700 rounded-xl text-white font-medium"
              />
            </div>

            {/* Instagram toggle */}
            <div className="flex items-center justify-between pt-1 border-t border-slate-800">
              <div className="flex items-center gap-1.5">
                <Instagram className="w-4 h-4 text-pink-400" />
                <span className="text-slate-300">Show Instagram Handle on Receipts</span>
              </div>
              <input
                type="checkbox"
                checked={localSettings.showInstagramOnReceipt}
                onChange={e => setLocalSettings({ ...localSettings, showInstagramOnReceipt: e.target.checked })}
                className="w-4 h-4 rounded text-emerald-600 focus:ring-emerald-500 bg-slate-800 border-slate-700"
              />
            </div>
          </div>

          {/* Voice & Currency Preferences */}
          <div className="bg-slate-850 border border-slate-750 rounded-2xl p-3.5 space-y-2.5">
            <div className="text-xs font-bold text-slate-300 uppercase tracking-wider flex items-center gap-1.5">
              <Volume2 className="w-4 h-4 text-amber-400" />
              <span>Voice & Currency</span>
            </div>

            <div>
              <label className="text-slate-400 block mb-1 text-[11px]">Voice Amount Language (बोलकर बताएं)</label>
              <div className="grid grid-cols-3 gap-1.5">
                {[
                  { id: 'hi-IN', label: 'Hindi (हिंदी)' },
                  { id: 'en-IN', label: 'Indian English' },
                  { id: 'en-US', label: 'US English' }
                ].map(v => (
                  <button
                    key={v.id}
                    type="button"
                    onClick={() => setLocalSettings({ ...localSettings, voiceLanguage: v.id as any })}
                    className={`py-1.5 px-2 rounded-xl text-xs font-bold transition-all ${
                      localSettings.voiceLanguage === v.id
                        ? 'bg-emerald-600 text-white shadow-sm'
                        : 'bg-slate-900 text-slate-400 border border-slate-700'
                    }`}
                  >
                    {v.label}
                  </button>
                ))}
              </div>
            </div>

            <div className="grid grid-cols-2 gap-2 pt-1">
              <div>
                <label className="text-slate-400 block mb-1 text-[11px]">Currency Symbol</label>
                <select
                  value={localSettings.currencySymbol}
                  onChange={e => setLocalSettings({ ...localSettings, currencySymbol: e.target.value })}
                  className="w-full px-3 py-1.5 bg-slate-900 border border-slate-700 rounded-xl text-white font-mono"
                >
                  <option value="₹">₹ (INR Rupee)</option>
                  <option value="$">$ (USD Dollar)</option>
                  <option value="€">€ (Euro)</option>
                  <option value="£">£ (Pound)</option>
                  <option value="AED ">AED (Dirham)</option>
                </select>
              </div>

              <div>
                <label className="text-slate-400 block mb-1 text-[11px]">App Theme</label>
                <select
                  value={localSettings.theme}
                  onChange={e => setLocalSettings({ ...localSettings, theme: e.target.value as any })}
                  className="w-full px-3 py-1.5 bg-slate-900 border border-slate-700 rounded-xl text-white"
                >
                  <option value="emerald">Deep Emerald Green (Indian Cashier)</option>
                  <option value="dark">Charcoal Dark Mode</option>
                  <option value="light">Clean Light Mode</option>
                </select>
              </div>
            </div>
          </div>

          {/* Security & PIN Lock */}
          <div className="bg-slate-850 border border-slate-750 rounded-2xl p-3.5 space-y-2.5">
            <div className="text-xs font-bold text-slate-300 uppercase tracking-wider flex items-center justify-between">
              <div className="flex items-center gap-1.5">
                <Lock className="w-4 h-4 text-rose-400" />
                <span>App Security Lock (PIN)</span>
              </div>
              <input
                type="checkbox"
                checked={localSettings.isPinLockEnabled}
                onChange={e => setLocalSettings({ ...localSettings, isPinLockEnabled: e.target.checked })}
                className="w-4 h-4 rounded text-emerald-600 focus:ring-emerald-500 bg-slate-800 border-slate-700"
              />
            </div>

            {localSettings.isPinLockEnabled && (
              <div className="pt-2">
                <label className="text-slate-400 block mb-1 text-[11px]">Set 4-Digit Security PIN</label>
                <input
                  type="password"
                  maxLength={4}
                  placeholder="Enter 4-digit PIN (e.g. 1234)"
                  value={pinInput}
                  onChange={e => setPinInput(e.target.value.replace(/[^0-9]/g, ''))}
                  className="w-full px-3 py-2 bg-slate-900 border border-slate-700 rounded-xl text-white font-mono text-center tracking-widest text-base font-bold focus:outline-none focus:border-rose-500"
                />
              </div>
            )}
          </div>

          {/* Denominations shortcut & Backup */}
          <div className="space-y-2">
            <button
              type="button"
              onClick={() => {
                onClose();
                onOpenManageDenominations();
              }}
              className="w-full py-2.5 px-3 bg-slate-850 hover:bg-slate-800 border border-slate-750 rounded-xl flex items-center justify-between text-slate-200 transition-colors"
            >
              <div className="flex items-center gap-2">
                <SlidersHorizontal className="w-4 h-4 text-amber-400" />
                <span className="font-bold">Manage Active Currency Notes / Coins</span>
              </div>
              <span className="text-slate-400 text-xs">Configure →</span>
            </button>

            <div className="grid grid-cols-2 gap-2">
              <button
                type="button"
                onClick={handleExportBackup}
                className="py-2.5 px-3 bg-slate-850 hover:bg-slate-800 border border-slate-750 rounded-xl flex items-center justify-center gap-1.5 text-slate-200 transition-colors font-bold text-xs"
              >
                <Download className="w-4 h-4 text-emerald-400" />
                <span>Backup Data</span>
              </button>

              <button
                type="button"
                onClick={() => fileInputRef.current?.click()}
                className="py-2.5 px-3 bg-slate-850 hover:bg-slate-800 border border-slate-750 rounded-xl flex items-center justify-center gap-1.5 text-slate-200 transition-colors font-bold text-xs"
              >
                <Upload className="w-4 h-4 text-teal-400" />
                <span>Restore Data</span>
              </button>
              <input
                ref={fileInputRef}
                type="file"
                accept=".json"
                onChange={handleImportBackup}
                className="hidden"
              />
            </div>

            <button
              type="button"
              onClick={() => {
                onClose();
                onOpenAbout();
              }}
              className="w-full py-2.5 px-3 bg-slate-850 hover:bg-slate-800 border border-slate-750 rounded-xl flex items-center justify-between text-slate-200 transition-colors"
            >
              <div className="flex items-center gap-2">
                <Info className="w-4 h-4 text-sky-400" />
                <span className="font-bold">About App & Developer</span>
              </div>
              <span className="text-slate-400 text-xs">v1.0.0 →</span>
            </button>

            <button
              type="button"
              onClick={handleClearAllData}
              className="w-full py-2 px-3 bg-rose-950/30 hover:bg-rose-950/60 border border-rose-800/40 rounded-xl flex items-center justify-center gap-1.5 text-rose-400 transition-colors text-xs font-bold"
            >
              <Trash2 className="w-3.5 h-3.5" />
              <span>Erase All Stored Data</span>
            </button>
          </div>
        </div>

        {/* Footer */}
        <div className="p-3.5 bg-slate-950 border-t border-slate-800 flex gap-2">
          <button
            type="button"
            onClick={onClose}
            className="flex-1 py-2.5 bg-slate-800 hover:bg-slate-700 text-slate-300 font-bold rounded-xl text-xs sm:text-sm"
          >
            Cancel
          </button>
          <button
            type="button"
            onClick={handleSave}
            className="flex-1 py-2.5 bg-emerald-600 hover:bg-emerald-500 text-white font-bold rounded-xl text-xs sm:text-sm flex items-center justify-center gap-1.5 shadow-md shadow-emerald-950/40"
          >
            <Check className="w-4 h-4" /> Save Settings
          </button>
        </div>
      </div>
    </div>
  );
};
