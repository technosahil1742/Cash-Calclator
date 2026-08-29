import React, { useState, useEffect, useMemo } from 'react';
import { 
  History as HistoryIcon, 
  Search, 
  Trash2, 
  Receipt, 
  Coins, 
  ShoppingBag, 
  ArrowDownLeft, 
  ArrowUpRight, 
  X, 
  Calendar,
  Filter
} from 'lucide-react';
import { CashCounterEntry, BillingEntry, KhataTransaction, AppSettings } from '../types';
import { 
  getCounterHistory, 
  getBillingHistory, 
  getKhataTransactions, 
  deleteCounterEntry, 
  deleteBillingEntry, 
  getKhataCustomers
} from '../utils/storage';
import { formatIndianCurrency, formatDateTime } from '../utils/formatters';

interface HistoryScreenProps {
  settings: AppSettings;
  onOpenReceipt: (entry: CashCounterEntry | BillingEntry) => void;
  onClose: () => void;
  onSuccessMessage: (msg: string) => void;
}

export const HistoryScreen: React.FC<HistoryScreenProps> = ({
  settings,
  onOpenReceipt,
  onClose,
  onSuccessMessage
}) => {
  const [filterType, setFilterType] = useState<'ALL' | 'COUNTER' | 'BILLING' | 'KHATA'>('ALL');
  const [searchQuery, setSearchQuery] = useState<string>('');
  
  const [counterEntries, setCounterEntries] = useState<CashCounterEntry[]>([]);
  const [billingEntries, setBillingEntries] = useState<BillingEntry[]>([]);
  const [khataEntries, setKhataEntries] = useState<KhataTransaction[]>([]);
  const [customersMap, setCustomersMap] = useState<Record<string, string>>({});

  useEffect(() => {
    setCounterEntries(getCounterHistory());
    setBillingEntries(getBillingHistory());
    const txs = getKhataTransactions();
    setKhataEntries(txs);

    const custs = getKhataCustomers();
    const map: Record<string, string> = {};
    custs.forEach(c => { map[c.id] = c.name; });
    setCustomersMap(map);
  }, []);

  // Combined and sorted entries
  const allItems = useMemo(() => {
    let items: any[] = [];
    
    if (filterType === 'ALL' || filterType === 'COUNTER') {
      items.push(...counterEntries.map(e => ({ ...e, source: 'COUNTER' })));
    }
    if (filterType === 'ALL' || filterType === 'BILLING') {
      items.push(...billingEntries.map(e => ({ ...e, source: 'BILLING' })));
    }
    if (filterType === 'ALL' || filterType === 'KHATA') {
      items.push(...khataEntries.map(e => ({ 
        ...e, 
        source: 'KHATA', 
        customerName: customersMap[e.customerId] || 'Khata Customer',
        finalTotal: e.amount
      })));
    }

    items.sort((a, b) => b.timestamp - a.timestamp);

    if (searchQuery.trim()) {
      const q = searchQuery.toLowerCase();
      items = items.filter(item => 
        (item.customerName && item.customerName.toLowerCase().includes(q)) ||
        (item.mobileNumber && item.mobileNumber.includes(q)) ||
        (item.billNumber && item.billNumber.toLowerCase().includes(q)) ||
        (item.remark && item.remark.toLowerCase().includes(q))
      );
    }

    return items;
  }, [counterEntries, billingEntries, khataEntries, filterType, searchQuery, customersMap]);

  const handleDeleteEntry = (entry: any) => {
    if (confirm('Are you sure you want to permanently delete this record?')) {
      if (entry.source === 'COUNTER') {
        deleteCounterEntry(entry.id);
        setCounterEntries(prev => prev.filter(e => e.id !== entry.id));
      } else if (entry.source === 'BILLING') {
        deleteBillingEntry(entry.id);
        setBillingEntries(prev => prev.filter(e => e.id !== entry.id));
      }
      onSuccessMessage('Record deleted');
    }
  };

  const totalSum = useMemo(() => {
    return allItems.reduce((acc, item) => {
      const val = item.finalTotal || item.grandTotal || item.amount || 0;
      return acc + val;
    }, 0);
  }, [allItems]);

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-3 sm:p-4 bg-black/85 backdrop-blur-sm animate-in fade-in duration-200">
      <div className="bg-slate-900 border border-slate-700 rounded-3xl w-full max-w-2xl shadow-2xl overflow-hidden flex flex-col max-h-[92vh]">
        {/* Header */}
        <div className="px-4 py-3.5 bg-emerald-950/90 border-b border-emerald-800/40 flex items-center justify-between">
          <div className="flex items-center gap-2">
            <HistoryIcon className="w-5 h-5 text-amber-300" />
            <h2 className="text-base font-extrabold text-white uppercase tracking-tight">
              Transaction History
            </h2>
          </div>

          <button
            onClick={onClose}
            className="p-1.5 rounded-lg text-slate-400 hover:text-white hover:bg-slate-800"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Filter Pills & Search */}
        <div className="p-3 bg-slate-850 border-b border-slate-800 space-y-2.5">
          {/* Search bar */}
          <div className="relative">
            <Search className="w-4 h-4 absolute left-3 top-2.5 text-slate-400" />
            <input
              type="text"
              placeholder="Search by customer, bill #, mobile or remark..."
              value={searchQuery}
              onChange={e => setSearchQuery(e.target.value)}
              className="w-full pl-9 pr-3 py-1.5 bg-slate-900 border border-slate-700 rounded-xl text-white placeholder-slate-500 text-xs sm:text-sm focus:outline-none focus:border-emerald-500"
            />
          </div>

          {/* Filter Type Pills */}
          <div className="flex items-center justify-between gap-1 overflow-x-auto pb-0.5 scrollbar-none">
            <div className="flex gap-1.5">
              {(['ALL', 'COUNTER', 'BILLING', 'KHATA'] as const).map(type => (
                <button
                  key={type}
                  type="button"
                  onClick={() => setFilterType(type)}
                  className={`px-3 py-1 rounded-xl text-xs font-bold transition-all ${
                    filterType === type
                      ? 'bg-emerald-600 text-white shadow-sm'
                      : 'bg-slate-800 text-slate-400 hover:text-slate-200 border border-slate-700'
                  }`}
                >
                  {type === 'ALL' ? 'All Entries' : type === 'COUNTER' ? 'Cash Counter' : type === 'BILLING' ? 'Bills' : 'Khata'}
                </button>
              ))}
            </div>

            <span className="text-[11px] font-mono font-bold text-slate-400 hidden sm:inline">
              {allItems.length} records
            </span>
          </div>
        </div>

        {/* List Content */}
        <div className="p-3 sm:p-4 overflow-y-auto flex-1 space-y-2.5">
          {allItems.length === 0 ? (
            <div className="text-center py-12 text-slate-500 text-sm">
              No transaction history found for selected filter.
            </div>
          ) : (
            allItems.map((item, idx) => {
              const isCounter = item.source === 'COUNTER';
              const isBilling = item.source === 'BILLING';
              const isKhata = item.source === 'KHATA';

              const amount = isCounter ? item.finalTotal : isBilling ? item.grandTotal : item.amount;

              return (
                <div
                  key={item.id || idx}
                  className="p-3 bg-slate-850 hover:bg-slate-800 border border-slate-750 rounded-2xl flex items-center justify-between transition-colors shadow-sm"
                >
                  <div className="flex items-center gap-3">
                    {/* Badge Icon */}
                    <div className={`p-2.5 rounded-xl border ${
                      isCounter 
                        ? 'bg-emerald-950/60 border-emerald-700/50 text-emerald-300' 
                        : isBilling 
                          ? 'bg-teal-950/60 border-teal-700/50 text-teal-300' 
                          : item.type === 'JAMA' 
                            ? 'bg-emerald-950/60 border-emerald-700/50 text-emerald-400' 
                            : 'bg-rose-950/60 border-rose-700/50 text-rose-400'
                    }`}>
                      {isCounter ? (
                        <Coins className="w-5 h-5" />
                      ) : isBilling ? (
                        <ShoppingBag className="w-5 h-5" />
                      ) : item.type === 'JAMA' ? (
                        <ArrowDownLeft className="w-5 h-5" />
                      ) : (
                        <ArrowUpRight className="w-5 h-5" />
                      )}
                    </div>

                    <div>
                      <div className="flex items-center gap-2">
                        <span className="text-xs sm:text-sm font-bold text-white">
                          {item.customerName || (isCounter ? 'Cash Counter Entry' : isBilling ? item.billNumber : 'Khata Entry')}
                        </span>
                        <span className="text-[9px] font-bold uppercase px-1.5 py-0.2 rounded bg-slate-800 text-slate-300 border border-slate-700">
                          {isCounter ? 'Counter' : isBilling ? 'Bill' : item.type}
                        </span>
                      </div>

                      <div className="text-[10px] sm:text-[11px] text-slate-400 font-mono mt-0.5">
                        {formatDateTime(item.timestamp)}
                        {isCounter && item.totalNotes > 0 && ` • ${item.totalNotes} Notes`}
                        {item.remark && ` • "${item.remark}"`}
                      </div>
                    </div>
                  </div>

                  <div className="flex items-center gap-2">
                    <div className="text-right">
                      <div className="font-mono font-black text-sm sm:text-base text-amber-300">
                        {formatIndianCurrency(amount, settings.currencySymbol)}
                      </div>
                    </div>

                    {/* Receipt & Delete Actions */}
                    <div className="flex items-center gap-1">
                      {(isCounter || isBilling) && (
                        <button
                          onClick={() => onOpenReceipt(item)}
                          className="p-1.5 rounded-lg bg-slate-800 hover:bg-emerald-900/60 text-slate-300 hover:text-emerald-300 border border-slate-700 transition-colors"
                          title="View Receipt"
                        >
                          <Receipt className="w-4 h-4" />
                        </button>
                      )}

                      {(isCounter || isBilling) && (
                        <button
                          onClick={() => handleDeleteEntry(item)}
                          className="p-1.5 rounded-lg bg-slate-800 hover:bg-rose-950 text-slate-400 hover:text-rose-300 border border-slate-700 transition-colors"
                          title="Delete Record"
                        >
                          <Trash2 className="w-4 h-4" />
                        </button>
                      )}
                    </div>
                  </div>
                </div>
              );
            })
          )}
        </div>

        {/* Footer Summary */}
        <div className="p-3 bg-slate-950 border-t border-slate-800 flex items-center justify-between text-xs">
          <span className="text-slate-400 font-medium">Total for shown records:</span>
          <span className="font-mono font-black text-base text-amber-300">
            {formatIndianCurrency(totalSum, settings.currencySymbol)}
          </span>
        </div>
      </div>
    </div>
  );
};
