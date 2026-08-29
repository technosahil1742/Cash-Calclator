import React, { useState, useMemo } from 'react';
import { 
  Plus, 
  Trash2, 
  Save, 
  Receipt, 
  Share2, 
  User, 
  Phone, 
  Hash, 
  CheckCircle2, 
  RotateCcw,
  Sparkles,
  ShoppingBag
} from 'lucide-react';
import confetti from 'canvas-confetti';
import { BillItem, BillingEntry, AppSettings } from '../types';
import { formatIndianCurrency, numberToWordsEnglish } from '../utils/formatters';
import { saveBillingEntry } from '../utils/storage';
import { generateBillingReceiptText } from '../utils/receiptGenerator';

interface BillingScreenProps {
  settings: AppSettings;
  onOpenReceipt: (bill: BillingEntry) => void;
  onSuccessMessage: (msg: string) => void;
}

export const BillingScreen: React.FC<BillingScreenProps> = ({
  settings,
  onOpenReceipt,
  onSuccessMessage
}) => {
  const [customerName, setCustomerName] = useState<string>('');
  const [mobileNumber, setMobileNumber] = useState<string>('');
  const [billNumber, setBillNumber] = useState<string>(() => `INV-${Math.floor(1000 + Math.random() * 9000)}`);
  const [paidAmount, setPaidAmount] = useState<string>('');
  const [taxPercent, setTaxPercent] = useState<number>(0); // e.g. 0%, 5%, 12%, 18%
  const [remark, setRemark] = useState<string>('');

  const [items, setItems] = useState<BillItem[]>([
    { id: '1', name: '', quantity: 1, rate: 0, discountPercent: 0, total: 0 }
  ]);

  // Handle single item field update
  const handleUpdateItem = (id: string, field: keyof BillItem, val: any) => {
    setItems(prev => prev.map(item => {
      if (item.id !== id) return item;
      const updated = { ...item, [field]: val };
      
      const qty = field === 'quantity' ? Number(val) : item.quantity;
      const rate = field === 'rate' ? Number(val) : item.rate;
      const disc = field === 'discountPercent' ? Number(val) : item.discountPercent;

      const raw = (qty || 0) * (rate || 0);
      const discountVal = (raw * (disc || 0)) / 100;
      updated.total = Math.max(0, raw - discountVal);
      return updated;
    }));
  };

  const handleAddItem = () => {
    const newItem: BillItem = {
      id: `item_${Date.now()}_${Math.random()}`,
      name: '',
      quantity: 1,
      rate: 0,
      discountPercent: 0,
      total: 0
    };
    setItems(prev => [...prev, newItem]);
  };

  const handleRemoveItem = (id: string) => {
    if (items.length <= 1) {
      setItems([{ id: '1', name: '', quantity: 1, rate: 0, discountPercent: 0, total: 0 }]);
      return;
    }
    setItems(prev => prev.filter(i => i.id !== id));
  };

  // Calculations
  const { subtotal, discountAmount, taxAmount, grandTotal, paid, balanceAmount } = useMemo(() => {
    let sub = 0;
    let disc = 0;

    items.forEach(i => {
      const raw = (i.quantity || 0) * (i.rate || 0);
      const d = (raw * (i.discountPercent || 0)) / 100;
      sub += raw;
      disc += d;
    });

    const afterDisc = Math.max(0, sub - disc);
    const tax = (afterDisc * taxPercent) / 100;
    const grand = afterDisc + tax;
    const paidVal = parseFloat(paidAmount) || 0;
    const bal = Math.max(0, grand - paidVal);

    return {
      subtotal: sub,
      discountAmount: disc,
      taxAmount: tax,
      grandTotal: grand,
      paid: paidVal,
      balanceAmount: bal
    };
  }, [items, taxPercent, paidAmount]);

  const currentBill = useMemo<BillingEntry>(() => {
    return {
      id: `bill_${Date.now()}`,
      billNumber: billNumber || `INV-${Date.now().toString().slice(-4)}`,
      timestamp: Date.now(),
      type: 'BILLING',
      customerName: customerName.trim() || 'Cash Customer',
      mobileNumber: mobileNumber.trim() || '',
      items: items.filter(i => i.name.trim() !== '' || i.rate > 0),
      subtotal,
      discountAmount,
      taxPercent,
      taxAmount,
      grandTotal,
      paidAmount: paid,
      balanceAmount,
      remark: remark.trim() || undefined
    };
  }, [billNumber, customerName, mobileNumber, items, subtotal, discountAmount, taxPercent, taxAmount, grandTotal, paid, balanceAmount, remark]);

  const handleSaveBill = () => {
    if (currentBill.items.length === 0 && grandTotal === 0) {
      alert('Please add at least one item before saving.');
      return;
    }
    saveBillingEntry(currentBill);
    try {
      confetti({ particleCount: 40, spread: 50, origin: { y: 0.8 } });
    } catch {}
    onSuccessMessage(`Invoice ${currentBill.billNumber} saved successfully!`);
    // increment invoice
    setBillNumber(`INV-${Math.floor(1000 + Math.random() * 9000)}`);
  };

  const handleResetBill = () => {
    if (confirm('Reset this billing form?')) {
      setCustomerName('');
      setMobileNumber('');
      setPaidAmount('');
      setTaxPercent(0);
      setRemark('');
      setItems([{ id: '1', name: '', quantity: 1, rate: 0, discountPercent: 0, total: 0 }]);
      onSuccessMessage('Bill cleared');
    }
  };

  const handleShareWhatsApp = async () => {
    const text = generateBillingReceiptText(currentBill, settings);
    if (navigator.share) {
      try {
        await navigator.share({
          title: `Invoice ${currentBill.billNumber}`,
          text
        });
        return;
      } catch {}
    }

    if (mobileNumber) {
      const cleanPhone = mobileNumber.replace(/[^0-9]/g, '');
      const formattedPhone = cleanPhone.length === 10 ? `91${cleanPhone}` : cleanPhone;
      window.open(`https://wa.me/${formattedPhone}?text=${encodeURIComponent(text)}`, '_blank');
    } else {
      window.open(`https://wa.me/?text=${encodeURIComponent(text)}`, '_blank');
    }
  };

  return (
    <div className="pb-36 pt-1 max-w-2xl mx-auto space-y-3">
      {/* Top Customer & Invoice Metadata */}
      <div className="bg-slate-900/90 border border-slate-800 rounded-2xl p-3 sm:p-4 shadow-sm space-y-3">
        <div className="flex items-center justify-between border-b border-slate-800 pb-2">
          <div className="flex items-center gap-2">
            <ShoppingBag className="w-4 h-4 text-emerald-400" />
            <h2 className="text-sm font-bold text-white uppercase tracking-wide">
              New Bill / Cash Memo
            </h2>
          </div>
          <div className="flex items-center gap-1">
            <span className="text-[11px] text-slate-400 font-mono">Bill No:</span>
            <input
              type="text"
              value={billNumber}
              onChange={e => setBillNumber(e.target.value)}
              className="w-24 px-1.5 py-0.5 bg-slate-800 border border-slate-700 rounded text-amber-300 font-mono text-xs font-bold text-right"
            />
          </div>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
          <div className="relative">
            <User className="w-4 h-4 absolute left-3 top-2.5 text-slate-400" />
            <input
              type="text"
              placeholder="Customer Name (e.g. Ramesh Patel)"
              value={customerName}
              onChange={e => setCustomerName(e.target.value)}
              className="w-full pl-9 pr-3 py-2 bg-slate-800/90 border border-slate-700 rounded-xl text-white placeholder-slate-500 text-sm focus:outline-none focus:border-emerald-500"
            />
          </div>
          <div className="relative">
            <Phone className="w-4 h-4 absolute left-3 top-2.5 text-slate-400" />
            <input
              type="tel"
              placeholder="Customer Mobile (10 Digits)"
              value={mobileNumber}
              onChange={e => setMobileNumber(e.target.value)}
              className="w-full pl-9 pr-3 py-2 bg-slate-800/90 border border-slate-700 rounded-xl text-white placeholder-slate-500 text-sm focus:outline-none focus:border-emerald-500"
            />
          </div>
        </div>
      </div>

      {/* Items Section */}
      <div className="bg-slate-900/90 border border-slate-800 rounded-2xl p-3 sm:p-4 shadow-sm space-y-3">
        <div className="flex items-center justify-between">
          <span className="text-xs font-bold text-slate-400 uppercase tracking-wider">
            Bill Items ({items.length})
          </span>
          <button
            type="button"
            onClick={handleAddItem}
            className="flex items-center gap-1 text-xs font-bold text-emerald-400 hover:text-emerald-300 bg-emerald-950/60 border border-emerald-700/50 px-2.5 py-1 rounded-lg transition-all"
          >
            <Plus className="w-3.5 h-3.5" /> Add Item
          </button>
        </div>

        {/* Item Rows */}
        <div className="space-y-2.5">
          {items.map((item, idx) => (
            <div
              key={item.id}
              className="p-2.5 sm:p-3 bg-slate-850 border border-slate-750 rounded-xl space-y-2"
            >
              <div className="flex items-center justify-between gap-2">
                <span className="text-xs font-bold text-slate-400 font-mono w-5">
                  #{idx + 1}
                </span>
                <input
                  type="text"
                  placeholder="Item Name / Description"
                  value={item.name}
                  onChange={e => handleUpdateItem(item.id, 'name', e.target.value)}
                  className="flex-1 px-2.5 py-1.5 bg-slate-800 border border-slate-700 rounded-lg text-white text-sm focus:outline-none focus:border-emerald-500 placeholder-slate-500"
                />
                <button
                  type="button"
                  onClick={() => handleRemoveItem(item.id)}
                  className="p-1.5 text-slate-500 hover:text-rose-400 hover:bg-rose-950/30 rounded-lg transition-colors"
                  title="Delete item"
                >
                  <Trash2 className="w-4 h-4" />
                </button>
              </div>

              {/* Quantities, Rate, Disc %, Total */}
              <div className="grid grid-cols-4 gap-2 items-center text-xs">
                <div>
                  <label className="text-[10px] text-slate-400 block mb-0.5">Qty</label>
                  <input
                    type="number"
                    min="1"
                    value={item.quantity || ''}
                    placeholder="1"
                    onChange={e => handleUpdateItem(item.id, 'quantity', Math.max(1, parseInt(e.target.value, 10) || 0))}
                    className="w-full h-8 px-1.5 text-center font-mono font-bold bg-white text-slate-950 rounded-lg border border-slate-300 focus:outline-none"
                  />
                </div>

                <div>
                  <label className="text-[10px] text-slate-400 block mb-0.5">Rate (₹)</label>
                  <input
                    type="number"
                    min="0"
                    value={item.rate === 0 ? '' : item.rate}
                    placeholder="0"
                    onChange={e => handleUpdateItem(item.id, 'rate', parseFloat(e.target.value) || 0)}
                    className="w-full h-8 px-1.5 text-center font-mono font-bold bg-white text-slate-950 rounded-lg border border-slate-300 focus:outline-none"
                  />
                </div>

                <div>
                  <label className="text-[10px] text-slate-400 block mb-0.5">Disc %</label>
                  <input
                    type="number"
                    min="0"
                    max="100"
                    value={item.discountPercent === 0 ? '' : item.discountPercent}
                    placeholder="0%"
                    onChange={e => handleUpdateItem(item.id, 'discountPercent', parseFloat(e.target.value) || 0)}
                    className="w-full h-8 px-1.5 text-center font-mono font-medium bg-slate-800 text-slate-200 rounded-lg border border-slate-700 focus:outline-none"
                  />
                </div>

                <div className="text-right">
                  <label className="text-[10px] text-slate-400 block mb-0.5">Total</label>
                  <div className="h-8 flex items-center justify-end font-mono font-bold text-amber-300 text-sm">
                    {formatIndianCurrency(item.total, settings.currencySymbol)}
                  </div>
                </div>
              </div>
            </div>
          ))}
        </div>

        {/* Tax selection (GST) */}
        <div className="pt-2 border-t border-slate-800 flex items-center justify-between text-xs">
          <span className="text-slate-400 font-medium">Add GST / Tax:</span>
          <div className="flex gap-1">
            {[0, 5, 12, 18, 28].map(tax => (
              <button
                key={tax}
                type="button"
                onClick={() => setTaxPercent(tax)}
                className={`px-2 py-1 rounded-lg text-[11px] font-mono font-bold transition-all ${
                  taxPercent === tax
                    ? 'bg-emerald-600 text-white shadow-sm'
                    : 'bg-slate-800 text-slate-400 hover:text-slate-200 border border-slate-700'
                }`}
              >
                {tax === 0 ? 'None' : `${tax}%`}
              </button>
            ))}
          </div>
        </div>
      </div>

      {/* Bill Calculation Summary Card */}
      <div className="bg-slate-900/90 border border-slate-800 rounded-2xl p-3 sm:p-4 shadow-sm space-y-2">
        <div className="flex justify-between text-xs text-slate-300">
          <span>Items Subtotal:</span>
          <span className="font-mono font-bold">{formatIndianCurrency(subtotal, settings.currencySymbol)}</span>
        </div>

        {discountAmount > 0 && (
          <div className="flex justify-between text-xs text-rose-400">
            <span>Total Discount:</span>
            <span className="font-mono font-bold">-{formatIndianCurrency(discountAmount, settings.currencySymbol)}</span>
          </div>
        )}

        {taxAmount > 0 && (
          <div className="flex justify-between text-xs text-emerald-400">
            <span>Tax ({taxPercent}%):</span>
            <span className="font-mono font-bold">+{formatIndianCurrency(taxAmount, settings.currencySymbol)}</span>
          </div>
        )}

        <div className="pt-2 border-t border-slate-800 flex justify-between items-center">
          <span className="text-sm font-extrabold text-white uppercase">Grand Total:</span>
          <span className="text-xl font-mono font-black text-amber-300">
            {formatIndianCurrency(grandTotal, settings.currencySymbol)}
          </span>
        </div>

        {/* Paid and Balance Due */}
        <div className="pt-2 border-t border-slate-800/80 grid grid-cols-2 gap-2 text-xs">
          <div>
            <label className="text-[10px] text-slate-400 block mb-1 font-bold">PAID AMOUNT (₹)</label>
            <input
              type="number"
              value={paidAmount}
              placeholder="0.00"
              onChange={e => setPaidAmount(e.target.value)}
              className="w-full h-8 px-2 font-mono font-bold text-slate-950 bg-white rounded-lg border border-slate-300 focus:outline-none"
            />
          </div>
          <div className="text-right">
            <label className="text-[10px] text-slate-400 block mb-1 font-bold">BALANCE / DUE</label>
            <div className={`h-8 flex items-center justify-end font-mono font-black text-base ${
              balanceAmount > 0 ? 'text-rose-400' : 'text-emerald-400'
            }`}>
              {formatIndianCurrency(balanceAmount, settings.currencySymbol)}
            </div>
          </div>
        </div>

        <div className="text-[11px] text-slate-400 italic pt-1 truncate">
          {numberToWordsEnglish(grandTotal)}
        </div>
      </div>

      {/* Action Buttons */}
      <div className="grid grid-cols-4 gap-2">
        <button
          onClick={handleResetBill}
          className="py-2.5 rounded-xl bg-slate-800 hover:bg-slate-700 active:scale-95 text-slate-300 font-bold text-xs flex flex-col items-center justify-center border border-slate-700"
        >
          <RotateCcw className="w-4 h-4 text-rose-400 mb-1" />
          <span>RESET</span>
        </button>

        <button
          onClick={handleSaveBill}
          className="py-2.5 rounded-xl bg-emerald-700 hover:bg-emerald-600 active:scale-95 text-white font-extrabold text-xs flex flex-col items-center justify-center border border-emerald-500/40 shadow-lg shadow-emerald-950/40"
        >
          <Save className="w-4 h-4 text-emerald-200 mb-1" />
          <span>SAVE BILL</span>
        </button>

        <button
          onClick={() => onOpenReceipt(currentBill)}
          className="py-2.5 rounded-xl bg-teal-700 hover:bg-teal-600 active:scale-95 text-white font-extrabold text-xs flex flex-col items-center justify-center border border-teal-500/40 shadow-md"
        >
          <Receipt className="w-4 h-4 text-teal-200 mb-1" />
          <span>VIEW RECEIPT</span>
        </button>

        <button
          onClick={handleShareWhatsApp}
          className="py-2.5 rounded-xl bg-sky-700 hover:bg-sky-600 active:scale-95 text-white font-extrabold text-xs flex flex-col items-center justify-center border border-sky-500/40 shadow-md"
        >
          <Share2 className="w-4 h-4 text-sky-200 mb-1" />
          <span>SHARE</span>
        </button>
      </div>
    </div>
  );
};
