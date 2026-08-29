import React, { useState, useMemo } from 'react';
import { 
  RotateCcw, 
  Save, 
  Receipt, 
  Share2, 
  History as HistoryIcon,
  SlidersHorizontal, 
  Volume2, 
  PlusCircle, 
  MinusCircle, 
  User, 
  Phone, 
  FileText,
  CheckCircle2,
  Sparkles
} from 'lucide-react';
import confetti from 'canvas-confetti';
import { Denomination, CashCounterEntry, AppSettings } from '../types';
import { DenominationRow } from './DenominationRow';
import { ManageDenominationsModal } from './ManageDenominationsModal';
import { formatIndianCurrency, formatIndianNumber, numberToWordsEnglish, numberToWordsHindi } from '../utils/formatters';
import { speakAmount } from '../utils/speech';
import { saveCounterEntry } from '../utils/storage';

interface CounterScreenProps {
  settings: AppSettings;
  onUpdateSettings: (newSettings: AppSettings) => void;
  onOpenReceipt: (entry: CashCounterEntry) => void;
  onOpenHistory: () => void;
  onSuccessMessage: (msg: string) => void;
}

export const CounterScreen: React.FC<CounterScreenProps> = ({
  settings,
  onUpdateSettings,
  onOpenReceipt,
  onOpenHistory,
  onSuccessMessage
}) => {
  // Quantities state
  const [quantities, setQuantities] = useState<Record<string, number>>({});
  const [otherPlus, setOtherPlus] = useState<string>('');
  const [otherMinus, setOtherMinus] = useState<string>('');
  const [customerName, setCustomerName] = useState<string>('');
  const [mobileNumber, setMobileNumber] = useState<string>('');
  const [remark, setRemark] = useState<string>('');
  
  // Show metadata accordion
  const [showCustomerMeta, setShowCustomerMeta] = useState<boolean>(false);
  const [showManageModal, setShowManageModal] = useState<boolean>(false);

  // Active denominations
  const activeDenominations = useMemo(() => {
    return settings.customDenominations.filter(d => d.enabled);
  }, [settings.customDenominations]);

  // Handle single denomination quantity change
  const handleQuantityChange = (denomId: string, qty: number) => {
    setQuantities(prev => ({
      ...prev,
      [denomId]: qty
    }));
  };

  // Calculations
  const { totalNotes, denominationTotal, finalTotal, numOtherPlus, numOtherMinus } = useMemo(() => {
    let notes = 0;
    let sum = 0;

    activeDenominations.forEach(d => {
      const q = quantities[d.id] || 0;
      notes += q;
      sum += q * d.value;
    });

    const parsedPlus = parseFloat(otherPlus) || 0;
    const parsedMinus = parseFloat(otherMinus) || 0;
    const finalAmt = sum + parsedPlus - parsedMinus;

    return {
      totalNotes: notes,
      denominationTotal: sum,
      finalTotal: finalAmt,
      numOtherPlus: parsedPlus,
      numOtherMinus: parsedMinus
    };
  }, [activeDenominations, quantities, otherPlus, otherMinus]);

  // Current current entry snapshot
  const currentEntry = useMemo<CashCounterEntry>(() => {
    return {
      id: `cash_${Date.now()}`,
      timestamp: Date.now(),
      type: 'COUNTER',
      customerName: customerName.trim() || undefined,
      mobileNumber: mobileNumber.trim() || undefined,
      quantities: { ...quantities },
      denominationTotal,
      otherPlus: numOtherPlus,
      otherMinus: numOtherMinus,
      finalTotal,
      totalNotes,
      remark: remark.trim() || undefined
    };
  }, [customerName, mobileNumber, quantities, denominationTotal, numOtherPlus, numOtherMinus, finalTotal, totalNotes, remark]);

  // Reset with confirmation
  const handleReset = () => {
    if (totalNotes > 0 || numOtherPlus > 0 || numOtherMinus > 0 || customerName || remark) {
      if (window.confirm('Are you sure you want to reset all quantities and notes?')) {
        setQuantities({});
        setOtherPlus('');
        setOtherMinus('');
        setCustomerName('');
        setMobileNumber('');
        setRemark('');
        onSuccessMessage('Counter reset to zero');
      }
    }
  };

  // Save entry to local history
  const handleSave = () => {
    if (finalTotal === 0 && totalNotes === 0) {
      alert('Please enter note quantities or amounts before saving.');
      return;
    }

    saveCounterEntry(currentEntry);
    try {
      confetti({ particleCount: 50, spread: 60, origin: { y: 0.85 } });
    } catch {
      // safe fallback
    }
    onSuccessMessage(`Saved cash count of ${formatIndianCurrency(finalTotal)}!`);
  };

  // Open Receipt
  const handleReceipt = () => {
    onOpenReceipt(currentEntry);
  };

  // Share via WhatsApp / Native Share
  const handleShare = async () => {
    const sorted = Object.entries(quantities)
      .filter(([_, q]) => Number(q) > 0)
      .map(([id, q]) => {
        const d = activeDenominations.find(x => x.id === id);
        const val = d ? d.value : parseInt(id, 10);
        const count = Number(q);
        return `₹${val} × ${count} = ₹${(val * count).toLocaleString('en-IN')}`;
      })
      .join('\n');

    let shareText = `*CASH CALCULATOR BY SAHIL*\nBrand: SAHIL | @${settings.instagramHandle}\n📅 ${new Date().toLocaleString('en-IN')}\n\n`;
    if (customerName) shareText += `*Customer:* ${customerName}\n`;
    if (mobileNumber) shareText += `*Mobile:* ${mobileNumber}\n`;
    shareText += `-------------------------\n*DENOMINATIONS:*\n${sorted || '(No notes entered)'}\n-------------------------\n`;
    shareText += `*Total Notes:* ${totalNotes}\n*Notes Total:* ${formatIndianCurrency(denominationTotal)}\n`;
    if (numOtherPlus > 0) shareText += `*Other (+):* ${formatIndianCurrency(numOtherPlus)}\n`;
    if (numOtherMinus > 0) shareText += `*Other (-):* ${formatIndianCurrency(numOtherMinus)}\n`;
    shareText += `-------------------------\n*FINAL CASH: ${formatIndianCurrency(finalTotal)}*\n`;
    shareText += `_In Words: ${numberToWordsEnglish(finalTotal)}_\n\nThank you!`;

    if (navigator.share) {
      try {
        await navigator.share({
          title: 'Cash Count Summary - CASH CALCULATOR BY SAHIL',
          text: shareText
        });
        return;
      } catch {
        // Fallback to clipboard
      }
    }

    try {
      await navigator.clipboard.writeText(shareText);
      alert('Cash summary copied to clipboard! You can paste it into WhatsApp or SMS.');
    } catch {
      window.open(`https://wa.me/?text=${encodeURIComponent(shareText)}`, '_blank');
    }
  };

  // Voice speaker handler
  const handleSpeak = () => {
    speakAmount(finalTotal, settings.voiceLanguage);
  };

  return (
    <div className="pb-28 pt-0.5">
      {/* Top Banner / Customer Info Bar */}
      <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-2 mb-2 shadow-xs">
        <div className="flex items-center justify-between">
          <button
            onClick={() => setShowCustomerMeta(!showCustomerMeta)}
            className="flex items-center gap-1 text-[11px] font-semibold text-emerald-400 hover:text-emerald-300 transition-colors truncate"
          >
            <User className="w-3 h-3 flex-shrink-0" />
            <span className="truncate">{customerName ? `Customer: ${customerName}` : '+ Customer / Remarks (Optional)'}</span>
          </button>

          <button
            onClick={() => setShowManageModal(true)}
            className="flex items-center gap-1 text-[10.5px] font-medium text-slate-400 hover:text-slate-200 bg-slate-800/80 px-2 py-0.5 rounded-md border border-slate-700 transition-all flex-shrink-0"
            title="Add or remove denominations"
          >
            <SlidersHorizontal className="w-2.5 h-2.5 text-amber-400" />
            <span>Manage</span>
          </button>
        </div>

        {/* Collapsible Customer Fields */}
        {showCustomerMeta && (
          <div className="mt-2 pt-2 border-t border-slate-800 grid grid-cols-1 sm:grid-cols-2 gap-1.5 text-xs">
            <div className="relative">
              <User className="w-3.5 h-3.5 absolute left-2.5 top-2 text-slate-400" />
              <input
                type="text"
                placeholder="Customer / Party Name"
                value={customerName}
                onChange={e => setCustomerName(e.target.value)}
                className="w-full pl-8 pr-2 py-1 bg-slate-800/90 border border-slate-700 rounded-lg text-white placeholder-slate-500 text-xs focus:outline-none focus:border-emerald-500"
              />
            </div>
            <div className="relative">
              <Phone className="w-3.5 h-3.5 absolute left-2.5 top-2 text-slate-400" />
              <input
                type="tel"
                placeholder="Mobile Number"
                value={mobileNumber}
                onChange={e => setMobileNumber(e.target.value)}
                className="w-full pl-8 pr-2 py-1 bg-slate-800/90 border border-slate-700 rounded-lg text-white placeholder-slate-500 text-xs focus:outline-none focus:border-emerald-500"
              />
            </div>
            <div className="sm:col-span-2 relative">
              <FileText className="w-3.5 h-3.5 absolute left-2.5 top-2 text-slate-400" />
              <input
                type="text"
                placeholder="Remark (e.g. Opening Cash, Shop Closing, Deposit)"
                value={remark}
                onChange={e => setRemark(e.target.value)}
                className="w-full pl-8 pr-2 py-1 bg-slate-800/90 border border-slate-700 rounded-lg text-white placeholder-slate-500 text-xs focus:outline-none focus:border-emerald-500"
              />
            </div>
          </div>
        )}
      </div>

      {/* Denominations Table Header */}
      <div className="flex items-center justify-between px-2 py-1 text-[10px] font-bold text-slate-400 uppercase tracking-wider select-none">
        <span className="w-[76px] sm:w-24 text-emerald-400 flex items-center gap-0.5">
          <span>Indian Note</span>
        </span>
        <span className="text-center flex-1 max-w-[125px] sm:max-w-[160px]">Count / Qty</span>
        <span className="w-[76px] sm:w-24 text-right text-amber-300">Total (₹)</span>
      </div>

      {/* Denominations List Rows */}
      <div className="space-y-1">
        {activeDenominations.map(denom => (
          <DenominationRow
            key={denom.id}
            denomination={denom}
            quantity={quantities[denom.id] || 0}
            currencySymbol={settings.currencySymbol}
            onChangeQuantity={handleQuantityChange}
          />
        ))}
      </div>

      {/* OTHER PLUS / OTHER MINUS SECTION */}
      <div className="mt-2.5 bg-slate-900/90 border border-slate-800 rounded-xl p-2 shadow-xs space-y-1.5">
        <div className="text-[10.5px] font-bold text-slate-400 uppercase tracking-wider flex items-center justify-between">
          <span>Other Cash Adjustments</span>
          <span className="text-[9px] text-slate-500 font-mono">Notes + Plus - Minus</span>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-1.5">
          {/* Other Plus */}
          <div className="flex items-center gap-1.5 bg-slate-850 px-2 py-1 rounded-lg border border-emerald-900/40">
            <div className="flex items-center gap-1 text-[10.5px] font-bold text-emerald-400 w-24 flex-shrink-0">
              <PlusCircle className="w-3.5 h-3.5 text-emerald-400" />
              <span>OTHER (+)</span>
            </div>
            <div className="relative flex-1">
              <span className="absolute left-2 top-1 text-slate-400 text-xs font-bold font-mono">₹</span>
              <input
                type="number"
                inputMode="decimal"
                value={otherPlus}
                placeholder="0.00"
                onChange={e => setOtherPlus(e.target.value)}
                className="w-full h-6 sm:h-7 pl-5 pr-1.5 text-right font-mono font-bold text-xs text-slate-950 bg-white rounded border border-emerald-500/40 focus:ring-1 focus:ring-emerald-500/30 focus:outline-none"
              />
            </div>
          </div>

          {/* Other Minus */}
          <div className="flex items-center gap-1.5 bg-slate-850 px-2 py-1 rounded-lg border border-rose-900/40">
            <div className="flex items-center gap-1 text-[10.5px] font-bold text-rose-400 w-24 flex-shrink-0">
              <MinusCircle className="w-3.5 h-3.5 text-rose-400" />
              <span>OTHER (-)</span>
            </div>
            <div className="relative flex-1">
              <span className="absolute left-2 top-1 text-slate-400 text-xs font-bold font-mono">₹</span>
              <input
                type="number"
                inputMode="decimal"
                value={otherMinus}
                placeholder="0.00"
                onChange={e => setOtherMinus(e.target.value)}
                className="w-full h-6 sm:h-7 pl-5 pr-1.5 text-right font-mono font-bold text-xs text-slate-950 bg-white rounded border border-rose-500/40 focus:ring-1 focus:ring-rose-500/30 focus:outline-none"
              />
            </div>
          </div>
        </div>

        {/* Calculation summary pills */}
        {(numOtherPlus > 0 || numOtherMinus > 0) && (
          <div className="flex flex-wrap items-center justify-between text-[10px] font-mono bg-slate-950/60 p-1.5 rounded-md text-slate-300 border border-slate-800">
            <span>Notes: {formatIndianCurrency(denominationTotal)}</span>
            {numOtherPlus > 0 && <span className="text-emerald-400">+ {formatIndianCurrency(numOtherPlus)}</span>}
            {numOtherMinus > 0 && <span className="text-rose-400">- {formatIndianCurrency(numOtherMinus)}</span>}
            <span className="font-bold text-amber-300">= {formatIndianCurrency(finalTotal)}</span>
          </div>
        )}
      </div>

      {/* QUICK ACTIONS BUTTONS (Reset, Save, Receipt, Share, History) */}
      <div className="mt-2.5 grid grid-cols-5 gap-1 select-none">
        {/* RESET */}
        <button
          onClick={handleReset}
          className="flex flex-col items-center justify-center py-1.5 px-0.5 rounded-lg bg-slate-800/80 hover:bg-slate-700 active:scale-95 text-slate-200 border border-slate-700 transition-all shadow-xs"
          title="Reset Counter"
        >
          <RotateCcw className="w-3.5 h-3.5 text-rose-400 mb-0.5" />
          <span className="text-[9px] font-bold tracking-tight">RESET</span>
        </button>

        {/* SAVE */}
        <button
          onClick={handleSave}
          className="flex flex-col items-center justify-center py-1.5 px-0.5 rounded-lg bg-emerald-800/90 hover:bg-emerald-700 active:scale-95 text-white border border-emerald-600/50 transition-all shadow-xs"
          title="Save to History"
        >
          <Save className="w-3.5 h-3.5 text-emerald-200 mb-0.5" />
          <span className="text-[9px] font-extrabold tracking-tight">SAVE</span>
        </button>

        {/* RECEIPT */}
        <button
          onClick={handleReceipt}
          className="flex flex-col items-center justify-center py-1.5 px-0.5 rounded-lg bg-teal-800/90 hover:bg-teal-700 active:scale-95 text-white border border-teal-600/50 transition-all shadow-xs"
          title="Generate & Print Receipt"
        >
          <Receipt className="w-3.5 h-3.5 text-teal-200 mb-0.5" />
          <span className="text-[9px] font-extrabold tracking-tight">RECEIPT</span>
        </button>

        {/* SHARE */}
        <button
          onClick={handleShare}
          className="flex flex-col items-center justify-center py-1.5 px-0.5 rounded-lg bg-sky-800/80 hover:bg-sky-700 active:scale-95 text-white border border-sky-600/50 transition-all shadow-xs"
          title="Share on WhatsApp / SMS"
        >
          <Share2 className="w-3.5 h-3.5 text-sky-300 mb-0.5" />
          <span className="text-[9px] font-bold tracking-tight">SHARE</span>
        </button>

        {/* HISTORY */}
        <button
          onClick={onOpenHistory}
          className="flex flex-col items-center justify-center py-1.5 px-0.5 rounded-lg bg-slate-800/80 hover:bg-slate-700 active:scale-95 text-slate-200 border border-slate-700 transition-all shadow-xs"
          title="View Saved Calculations"
        >
          <HistoryIcon className="w-3.5 h-3.5 text-amber-400 mb-0.5" />
          <span className="text-[9px] font-bold tracking-tight">HISTORY</span>
        </button>
      </div>

      {/* STICKY BOTTOM SUMMARY PANEL */}
      <div className="fixed bottom-11 left-0 right-0 z-30 bg-slate-950/95 backdrop-blur-md border-t border-emerald-500/40 shadow-2xl">
        <div className="max-w-2xl mx-auto px-3 py-1.5">
          {/* Main Numbers Bar */}
          <div className="flex items-center justify-between gap-2">
            {/* TOTAL NOTES */}
            <div className="flex flex-col">
              <span className="text-[9px] font-bold text-slate-400 uppercase tracking-wider">
                TOTAL NOTES
              </span>
              <span className="font-mono font-black text-base sm:text-lg text-white leading-tight">
                {formatIndianNumber(totalNotes)}
              </span>
            </div>

            {/* SPEAKER BUTTON */}
            <button
              onClick={handleSpeak}
              className="flex items-center gap-1 px-2 py-0.5 rounded-full bg-emerald-900/60 hover:bg-emerald-800 border border-emerald-500/40 text-emerald-200 text-[10px] font-semibold active:scale-90 transition-all shadow-xs"
              title="Voice speak amount"
            >
              <Volume2 className="w-3 h-3 text-amber-300" />
              <span>Voice</span>
            </button>

            {/* TOTAL CASH */}
            <div className="text-right">
              <span className="text-[9px] font-bold text-slate-400 uppercase tracking-wider block">
                TOTAL CASH
              </span>
              <span className="font-mono font-black text-lg sm:text-2xl text-amber-300 drop-shadow-[0_1px_6px_rgba(252,211,77,0.3)] leading-tight">
                {formatIndianCurrency(finalTotal, settings.currencySymbol)}
              </span>
            </div>
          </div>

          {/* Amount In Words (English & Hindi) */}
          <div className="mt-0.5 pt-0.5 border-t border-slate-800/70 flex items-center justify-between text-[10px] text-slate-300 font-medium truncate">
            <span className="truncate" title={numberToWordsEnglish(finalTotal)}>
              {numberToWordsEnglish(finalTotal) || 'Zero Rupees Only'}
            </span>
            <span className="text-emerald-400 text-[9px] hidden sm:inline ml-2 flex-shrink-0">
              {numberToWordsHindi(finalTotal)}
            </span>
          </div>
        </div>
      </div>

      {/* Modal for Managing Custom Denominations */}
      {showManageModal && (
        <ManageDenominationsModal
          denominations={settings.customDenominations}
          onSave={newDenoms => {
            onUpdateSettings({ ...settings, customDenominations: newDenoms });
            onSuccessMessage('Denominations updated!');
          }}
          onClose={() => setShowManageModal(false)}
        />
      )}
    </div>
  );
};
