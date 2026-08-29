import React, { useState, useRef } from 'react';
import { 
  X, 
  Download, 
  Printer, 
  Share2, 
  Instagram, 
  FileText, 
  FileCheck,
  Smartphone,
  Copy,
  Check
} from 'lucide-react';
import { CashCounterEntry, BillingEntry, AppSettings } from '../types';
import { formatIndianCurrency, formatDateTime, numberToWordsEnglish, numberToWordsHindi } from '../utils/formatters';
import { generateCounterPDF, generateCounterReceiptText, generateBillingReceiptText } from '../utils/receiptGenerator';
import { NOTE_CONFIGS } from './CurrencyNoteGraphic';

interface ReceiptModalProps {
  data: CashCounterEntry | BillingEntry;
  settings: AppSettings;
  onClose: () => void;
  onSuccessMessage: (msg: string) => void;
}

export const ReceiptModal: React.FC<ReceiptModalProps> = ({
  data,
  settings,
  onClose,
  onSuccessMessage
}) => {
  const [format, setFormat] = useState<'thermal' | 'a4'>('thermal');
  const [copied, setCopied] = useState<boolean>(false);
  const receiptRef = useRef<HTMLDivElement>(null);

  const isCounter = data.type === 'COUNTER';
  const counterData = isCounter ? (data as CashCounterEntry) : null;
  const billingData = !isCounter ? (data as BillingEntry) : null;

  const handleDownloadPDF = () => {
    if (isCounter && counterData) {
      generateCounterPDF(counterData, settings, format);
      onSuccessMessage(`Generated ${format.toUpperCase()} PDF Receipt!`);
    } else {
      window.print();
    }
  };

  const handlePrint = () => {
    window.print();
  };

  const handleShareWhatsApp = async () => {
    let text = '';
    if (isCounter && counterData) {
      text = generateCounterReceiptText(counterData, settings);
    } else if (billingData) {
      text = generateBillingReceiptText(billingData, settings);
    }

    if (navigator.share) {
      try {
        await navigator.share({
          title: `Receipt - ${settings.receiptHeader}`,
          text
        });
        return;
      } catch {}
    }

    try {
      await navigator.clipboard.writeText(text);
      setCopied(true);
      onSuccessMessage('Receipt text copied! You can paste in WhatsApp/SMS.');
      setTimeout(() => setCopied(false), 2000);
    } catch {
      window.open(`https://wa.me/?text=${encodeURIComponent(text)}`, '_blank');
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-3 sm:p-4 bg-black/85 backdrop-blur-sm overflow-y-auto animate-in fade-in duration-200 print:p-0 print:bg-white">
      <div className="bg-slate-900 border border-slate-700 rounded-3xl w-full max-w-lg shadow-2xl overflow-hidden flex flex-col my-auto max-h-[92vh] print:max-h-none print:border-none print:shadow-none print:w-full print:bg-white print:text-black">
        {/* Modal Top Control Bar (Hidden on print) */}
        <div className="px-4 py-3 bg-emerald-950/90 border-b border-emerald-800/40 flex items-center justify-between print:hidden">
          <div className="flex items-center gap-2">
            <span className="text-xs font-bold uppercase tracking-wider text-emerald-300">
              Receipt Preview
            </span>
            <div className="flex bg-slate-800 p-0.5 rounded-lg border border-slate-700">
              <button
                type="button"
                onClick={() => setFormat('thermal')}
                className={`px-2 py-0.5 rounded text-[11px] font-bold transition-all ${
                  format === 'thermal'
                    ? 'bg-emerald-600 text-white shadow-sm'
                    : 'text-slate-400 hover:text-white'
                }`}
              >
                Thermal (POS)
              </button>
              <button
                type="button"
                onClick={() => setFormat('a4')}
                className={`px-2 py-0.5 rounded text-[11px] font-bold transition-all ${
                  format === 'a4'
                    ? 'bg-emerald-600 text-white shadow-sm'
                    : 'text-slate-400 hover:text-white'
                }`}
              >
                A4 Sheet
              </button>
            </div>
          </div>

          <button
            onClick={onClose}
            className="p-1 rounded-lg text-slate-400 hover:text-white hover:bg-slate-800"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Scrollable Printable Receipt Content */}
        <div className="p-4 sm:p-6 overflow-y-auto flex-1 bg-slate-950/70 print:p-0 print:bg-white">
          <div 
            ref={receiptRef}
            className={`mx-auto bg-white text-slate-900 shadow-xl transition-all ${
              format === 'thermal'
                ? 'w-full max-w-[320px] p-4 rounded-xl border border-dashed border-slate-300 font-mono text-xs'
                : 'w-full max-w-[460px] p-6 rounded-xl border border-slate-300 font-sans text-sm'
            } print:w-full print:max-w-none print:border-none print:shadow-none print:p-4`}
          >
            {/* Header */}
            <div className="text-center pb-3 border-b-2 border-dashed border-slate-300">
              <h2 className="text-base sm:text-lg font-black tracking-tight uppercase text-emerald-900 leading-tight">
                {settings.receiptHeader}
              </h2>
              <div className="text-[11px] font-bold text-slate-600 mt-0.5">
                BY {settings.ownerName}
              </div>
              <div className="text-[10px] font-semibold text-slate-500 uppercase tracking-wider mt-1">
                {isCounter ? 'CASH DENOMINATION MEMO' : 'RETAIL INVOICE / CASH MEMO'}
              </div>
            </div>

            {/* Metadata Info */}
            <div className="py-2.5 border-b border-dashed border-slate-300 text-[11px] space-y-1">
              <div className="flex justify-between">
                <span className="text-slate-500">Date & Time:</span>
                <span className="font-bold">{formatDateTime(data.timestamp)}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-slate-500">Receipt Ref:</span>
                <span className="font-mono font-bold">
                  {billingData ? billingData.billNumber : `CS-${data.id.slice(-6).toUpperCase()}`}
                </span>
              </div>
              {data.customerName && (
                <div className="flex justify-between">
                  <span className="text-slate-500">Customer:</span>
                  <span className="font-bold">{data.customerName}</span>
                </div>
              )}
              {data.mobileNumber && (
                <div className="flex justify-between">
                  <span className="text-slate-500">Mobile:</span>
                  <span className="font-mono font-bold">{data.mobileNumber}</span>
                </div>
              )}
              {counterData?.remark && (
                <div className="flex justify-between">
                  <span className="text-slate-500">Remark:</span>
                  <span className="italic">{counterData.remark}</span>
                </div>
              )}
            </div>

            {/* COUNTER DENOMINATIONS TABLE */}
            {isCounter && counterData && (
              <div className="py-2.5 border-b border-dashed border-slate-300">
                <div className="flex justify-between font-bold text-[10px] uppercase text-slate-500 pb-1">
                  <span>Denomination</span>
                  <span className="text-center">Qty</span>
                  <span className="text-right">Amount</span>
                </div>

                <div className="space-y-1">
                  {Object.entries(counterData.quantities)
                    .filter(([_, q]) => q > 0)
                    .sort(([a], [b]) => Number(b) - Number(a))
                    .map(([denom, qty]) => {
                      const amt = Number(denom) * qty;
                      const numDenom = Number(denom);
                      const noteCfg = NOTE_CONFIGS[numDenom];
                      return (
                        <div key={denom} className="flex justify-between items-center text-xs font-mono">
                          <div className="flex items-center gap-1.5 w-20">
                            <span 
                              className="w-2.5 h-2 rounded-sm inline-block shadow-xs"
                              style={{ backgroundColor: noteCfg?.borderColor || '#64748b' }}
                            />
                            <span className="font-bold">₹{denom}</span>
                          </div>
                          <span className="text-center flex-1">× {qty}</span>
                          <span className="font-bold text-right w-20">₹{amt.toLocaleString('en-IN')}</span>
                        </div>
                      );
                    })}

                  {Object.values(counterData.quantities).every(q => !q || q === 0) && (
                    <div className="text-center text-slate-400 italic py-1 text-xs">
                      No denomination notes recorded
                    </div>
                  )}
                </div>

                {/* Subtotals & Adjustments */}
                <div className="mt-2 pt-2 border-t border-slate-200 space-y-1 text-xs">
                  <div className="flex justify-between">
                    <span className="text-slate-600">Total Notes:</span>
                    <span className="font-bold font-mono">{counterData.totalNotes}</span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-slate-600">Notes Amount:</span>
                    <span className="font-bold font-mono">{formatIndianCurrency(counterData.denominationTotal)}</span>
                  </div>
                  {counterData.otherPlus > 0 && (
                    <div className="flex justify-between text-emerald-700 font-mono">
                      <span>Other Plus (+):</span>
                      <span className="font-bold">+{formatIndianCurrency(counterData.otherPlus)}</span>
                    </div>
                  )}
                  {counterData.otherMinus > 0 && (
                    <div className="flex justify-between text-rose-700 font-mono">
                      <span>Other Minus (-):</span>
                      <span className="font-bold">-{formatIndianCurrency(counterData.otherMinus)}</span>
                    </div>
                  )}
                </div>
              </div>
            )}

            {/* BILLING ITEMS TABLE */}
            {billingData && (
              <div className="py-2.5 border-b border-dashed border-slate-300">
                <div className="flex justify-between font-bold text-[10px] uppercase text-slate-500 pb-1">
                  <span>Item</span>
                  <span className="text-center">Qty × Rate</span>
                  <span className="text-right">Total</span>
                </div>
                <div className="space-y-1 text-xs font-mono">
                  {billingData.items.map((item, i) => (
                    <div key={i} className="flex justify-between items-center">
                      <span className="truncate max-w-[120px] font-sans font-medium">{item.name || `Item ${i + 1}`}</span>
                      <span className="text-center">{item.quantity} × ₹{item.rate}</span>
                      <span className="font-bold text-right">{formatIndianCurrency(item.total)}</span>
                    </div>
                  ))}
                </div>

                <div className="mt-2 pt-2 border-t border-slate-200 space-y-1 text-xs">
                  <div className="flex justify-between">
                    <span>Subtotal:</span>
                    <span className="font-bold font-mono">{formatIndianCurrency(billingData.subtotal)}</span>
                  </div>
                  {billingData.discountAmount > 0 && (
                    <div className="flex justify-between text-rose-700">
                      <span>Discount:</span>
                      <span className="font-bold font-mono">-{formatIndianCurrency(billingData.discountAmount)}</span>
                    </div>
                  )}
                  {billingData.taxAmount > 0 && (
                    <div className="flex justify-between text-emerald-700">
                      <span>Tax ({billingData.taxPercent}%):</span>
                      <span className="font-bold font-mono">+{formatIndianCurrency(billingData.taxAmount)}</span>
                    </div>
                  )}
                  <div className="flex justify-between text-slate-700">
                    <span>Paid Amount:</span>
                    <span className="font-bold font-mono">{formatIndianCurrency(billingData.paidAmount)}</span>
                  </div>
                  {billingData.balanceAmount > 0 && (
                    <div className="flex justify-between text-rose-700 font-bold">
                      <span>Balance Due:</span>
                      <span className="font-mono">{formatIndianCurrency(billingData.balanceAmount)}</span>
                    </div>
                  )}
                </div>
              </div>
            )}

            {/* GRAND TOTAL HIGHLIGHT */}
            <div className="py-3 bg-amber-50 rounded-lg p-2.5 my-2.5 border border-amber-200 flex justify-between items-center">
              <span className="font-black text-sm uppercase text-slate-800">
                FINAL TOTAL:
              </span>
              <span className="font-black text-lg sm:text-xl font-mono text-emerald-900">
                {formatIndianCurrency(isCounter ? counterData!.finalTotal : billingData!.grandTotal)}
              </span>
            </div>

            {/* Words */}
            <div className="text-[10px] text-slate-600 italic pb-2.5 border-b border-dashed border-slate-300">
              <div>Amount in words: {numberToWordsEnglish(isCounter ? counterData!.finalTotal : billingData!.grandTotal)}</div>
              <div className="text-[9px] mt-0.5 text-slate-500">
                {numberToWordsHindi(isCounter ? counterData!.finalTotal : billingData!.grandTotal)}
              </div>
            </div>

            {/* Footer & Instagram */}
            <div className="text-center pt-3 space-y-1">
              <p className="font-bold text-xs text-slate-800">{settings.receiptFooter}</p>
              {settings.showInstagramOnReceipt && (
                <div className="flex items-center justify-center gap-1 text-[11px] font-bold text-pink-700 pt-0.5">
                  <Instagram className="w-3.5 h-3.5" />
                  <span>Instagram: @{settings.instagramHandle}</span>
                </div>
              )}
              <div className="text-[9px] text-slate-400 font-mono pt-1">
                Generated with CASH CALCULATOR BY SAHIL
              </div>
            </div>
          </div>
        </div>

        {/* Action Buttons Bar (Hidden on print) */}
        <div className="p-3 sm:p-4 bg-slate-950 border-t border-slate-800 grid grid-cols-3 gap-2 print:hidden">
          <button
            onClick={handleDownloadPDF}
            className="py-2.5 px-2 bg-emerald-700 hover:bg-emerald-600 active:scale-95 text-white font-bold text-xs rounded-xl flex items-center justify-center gap-1.5 shadow-md transition-all"
          >
            <Download className="w-4 h-4" />
            <span>SAVE PDF</span>
          </button>

          <button
            onClick={handlePrint}
            className="py-2.5 px-2 bg-slate-800 hover:bg-slate-700 active:scale-95 text-slate-200 font-bold text-xs rounded-xl flex items-center justify-center gap-1.5 border border-slate-700 transition-all"
          >
            <Printer className="w-4 h-4" />
            <span>PRINT</span>
          </button>

          <button
            onClick={handleShareWhatsApp}
            className="py-2.5 px-2 bg-sky-700 hover:bg-sky-600 active:scale-95 text-white font-bold text-xs rounded-xl flex items-center justify-center gap-1.5 shadow-md transition-all"
          >
            {copied ? <Check className="w-4 h-4 text-emerald-300" /> : <Share2 className="w-4 h-4" />}
            <span>SHARE</span>
          </button>
        </div>
      </div>
    </div>
  );
};
