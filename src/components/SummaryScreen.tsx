import React, { useState, useMemo } from 'react';
import { 
  BarChart3, 
  X, 
  Calendar, 
  TrendingUp, 
  TrendingDown, 
  Coins, 
  ShoppingBag, 
  Wallet,
  Clock
} from 'lucide-react';
import { CashCounterEntry, BillingEntry, KhataTransaction, AppSettings } from '../types';
import { getCounterHistory, getBillingHistory, getKhataTransactions } from '../utils/storage';
import { formatIndianCurrency, formatIndianNumber } from '../utils/formatters';

interface SummaryScreenProps {
  settings: AppSettings;
  onClose: () => void;
}

export const SummaryScreen: React.FC<SummaryScreenProps> = ({
  settings,
  onClose
}) => {
  const [period, setPeriod] = useState<'today' | 'week' | 'month' | 'all'>('today');

  const counterHistory = useMemo(() => getCounterHistory(), []);
  const billingHistory = useMemo(() => getBillingHistory(), []);
  const khataTransactions = useMemo(() => getKhataTransactions(), []);

  // Filter by timeframe
  const now = Date.now();
  const getCutoff = () => {
    const d = new Date();
    if (period === 'today') {
      d.setHours(0, 0, 0, 0);
      return d.getTime();
    }
    if (period === 'week') {
      return now - 7 * 86400000;
    }
    if (period === 'month') {
      return now - 30 * 86400000;
    }
    return 0; // all
  };

  const cutoff = getCutoff();

  const filteredCounters = useMemo(() => counterHistory.filter(c => c.timestamp >= cutoff), [counterHistory, cutoff]);
  const filteredBills = useMemo(() => billingHistory.filter(b => b.timestamp >= cutoff), [billingHistory, cutoff]);
  const filteredKhata = useMemo(() => khataTransactions.filter(k => k.timestamp >= cutoff), [khataTransactions, cutoff]);

  // Aggregate Metrics
  const stats = useMemo(() => {
    // Total cash counted in counter sheets
    const counterCashTotal = filteredCounters.reduce((acc, c) => acc + c.finalTotal, 0);
    const counterNotesCount = filteredCounters.reduce((acc, c) => acc + c.totalNotes, 0);

    // Total billing revenue
    const billingTotal = filteredBills.reduce((acc, b) => acc + b.grandTotal, 0);
    const billingPaid = filteredBills.reduce((acc, b) => acc + b.paidAmount, 0);
    const billingDue = filteredBills.reduce((acc, b) => acc + b.balanceAmount, 0);

    // Khata credit & debit
    const khataJama = filteredKhata.filter(k => k.type === 'JAMA').reduce((acc, k) => acc + k.amount, 0);
    const khataUdhar = filteredKhata.filter(k => k.type === 'UDHAR').reduce((acc, k) => acc + k.amount, 0);

    const totalTxCount = filteredCounters.length + filteredBills.length + filteredKhata.length;

    // Denomination breakdown aggregated across counted sheets
    const noteBreakdown: Record<string, number> = {};
    filteredCounters.forEach(c => {
      Object.entries(c.quantities).forEach(([denom, qty]) => {
        const numQty = Number(qty) || 0;
        noteBreakdown[denom] = (noteBreakdown[denom] || 0) + numQty;
      });
    });

    return {
      counterCashTotal,
      counterNotesCount,
      billingTotal,
      billingPaid,
      billingDue,
      khataJama,
      khataUdhar,
      totalTxCount,
      noteBreakdown
    };
  }, [filteredCounters, filteredBills, filteredKhata]);

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-3 sm:p-4 bg-black/85 backdrop-blur-sm animate-in fade-in duration-200">
      <div className="bg-slate-900 border border-slate-700 rounded-3xl w-full max-w-2xl shadow-2xl overflow-hidden flex flex-col max-h-[92vh]">
        {/* Header */}
        <div className="px-4 py-3.5 bg-emerald-950/90 border-b border-emerald-800/40 flex items-center justify-between">
          <div className="flex items-center gap-2">
            <BarChart3 className="w-5 h-5 text-emerald-400" />
            <h2 className="text-base font-extrabold text-white uppercase tracking-tight">
              Cash Summary & Analytics
            </h2>
          </div>

          <button
            onClick={onClose}
            className="p-1.5 rounded-lg text-slate-400 hover:text-white hover:bg-slate-800"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Time Period Tabs */}
        <div className="p-3 bg-slate-850 border-b border-slate-800 flex justify-center gap-1.5">
          {[
            { id: 'today', label: "Today's Summary" },
            { id: 'week', label: 'Last 7 Days' },
            { id: 'month', label: 'Last 30 Days' },
            { id: 'all', label: 'All Time' }
          ].map(tab => (
            <button
              key={tab.id}
              onClick={() => setPeriod(tab.id as any)}
              className={`px-3 py-1.5 rounded-xl text-xs font-bold transition-all ${
                period === tab.id
                  ? 'bg-emerald-600 text-white shadow-md'
                  : 'bg-slate-800 text-slate-400 hover:text-slate-200 border border-slate-700'
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>

        {/* Analytics Body */}
        <div className="p-4 overflow-y-auto flex-1 space-y-4">
          {/* Main Key Figures Grid */}
          <div className="grid grid-cols-2 sm:grid-cols-3 gap-2.5">
            {/* Total Counter Cash */}
            <div className="p-3 bg-emerald-950/50 border border-emerald-700/40 rounded-2xl">
              <div className="flex items-center gap-1.5 text-xs font-bold text-emerald-400 mb-1">
                <Coins className="w-4 h-4 text-amber-300" />
                <span>Cash In Hand</span>
              </div>
              <div className="font-mono font-black text-lg sm:text-xl text-amber-300">
                {formatIndianCurrency(stats.counterCashTotal, settings.currencySymbol)}
              </div>
              <span className="text-[10px] text-slate-400 font-mono">
                {stats.counterNotesCount} Total Notes Counted
              </span>
            </div>

            {/* Total Invoices */}
            <div className="p-3 bg-teal-950/40 border border-teal-700/40 rounded-2xl">
              <div className="flex items-center gap-1.5 text-xs font-bold text-teal-400 mb-1">
                <ShoppingBag className="w-4 h-4 text-teal-300" />
                <span>Total Bills Made</span>
              </div>
              <div className="font-mono font-black text-lg sm:text-xl text-teal-300">
                {formatIndianCurrency(stats.billingTotal, settings.currencySymbol)}
              </div>
              <span className="text-[10px] text-slate-400 font-mono">
                {filteredBills.length} Invoices Generated
              </span>
            </div>

            {/* Total Transactions Activity */}
            <div className="p-3 bg-slate-850 border border-slate-700 rounded-2xl col-span-2 sm:col-span-1">
              <div className="flex items-center gap-1.5 text-xs font-bold text-slate-300 mb-1">
                <Clock className="w-4 h-4 text-sky-400" />
                <span>Activity Count</span>
              </div>
              <div className="font-mono font-black text-lg sm:text-xl text-white">
                {stats.totalTxCount} Entries
              </div>
              <span className="text-[10px] text-slate-400">
                Sheets, Bills & Khata
              </span>
            </div>
          </div>

          {/* Khata Cashflow Breakdown Card */}
          <div className="bg-slate-850 border border-slate-750 rounded-2xl p-3.5 space-y-3">
            <div className="text-xs font-bold text-slate-300 uppercase tracking-wider flex items-center justify-between">
              <span>Customer Khata Cashflow</span>
              <span className="text-[11px] text-slate-400 font-mono">{filteredKhata.length} entries</span>
            </div>

            <div className="grid grid-cols-2 gap-2">
              <div className="p-2.5 rounded-xl bg-emerald-950/40 border border-emerald-800/40 flex items-center justify-between">
                <div>
                  <span className="text-[10px] font-bold text-emerald-400 uppercase block">Total Jama</span>
                  <span className="font-mono font-extrabold text-sm sm:text-base text-emerald-300">
                    +{formatIndianCurrency(stats.khataJama)}
                  </span>
                </div>
                <TrendingUp className="w-5 h-5 text-emerald-400" />
              </div>

              <div className="p-2.5 rounded-xl bg-rose-950/40 border border-rose-800/40 flex items-center justify-between">
                <div>
                  <span className="text-[10px] font-bold text-rose-400 uppercase block">Total Udhar</span>
                  <span className="font-mono font-extrabold text-sm sm:text-base text-rose-300">
                    -{formatIndianCurrency(stats.khataUdhar)}
                  </span>
                </div>
                <TrendingDown className="w-5 h-5 text-rose-400" />
              </div>
            </div>
          </div>

          {/* Aggregated Denomination Distribution */}
          {Object.keys(stats.noteBreakdown).length > 0 && (
            <div className="bg-slate-850 border border-slate-750 rounded-2xl p-3.5 space-y-2.5">
              <div className="text-xs font-bold text-slate-300 uppercase tracking-wider">
                Denomination Notes Count Distribution
              </div>
              <div className="grid grid-cols-3 sm:grid-cols-4 gap-2">
                {Object.entries(stats.noteBreakdown)
                  .sort(([a], [b]) => Number(b) - Number(a))
                  .map(([denom, count]) => (
                    <div key={denom} className="p-2 bg-slate-900 border border-slate-750 rounded-xl text-center">
                      <span className="text-[11px] font-mono font-bold text-emerald-400 block">₹{denom}</span>
                      <span className="text-xs font-mono font-black text-white">{formatIndianNumber(Number(count))}</span>
                      <span className="text-[9px] text-slate-400 block">notes</span>
                    </div>
                  ))}
              </div>
            </div>
          )}
        </div>

        {/* Close Button */}
        <div className="p-3 bg-slate-950 border-t border-slate-800 flex justify-end">
          <button
            onClick={onClose}
            className="w-full sm:w-auto px-6 py-2.5 bg-slate-800 hover:bg-slate-700 text-slate-200 font-bold rounded-xl text-sm"
          >
            Close Dashboard
          </button>
        </div>
      </div>
    </div>
  );
};
