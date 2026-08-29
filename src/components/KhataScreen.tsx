import React, { useState, useEffect, useMemo } from 'react';
import { 
  Plus, 
  Search, 
  User, 
  Phone, 
  ArrowDownLeft, 
  ArrowUpRight, 
  Send, 
  Trash2, 
  Calendar, 
  CreditCard, 
  FileText, 
  X, 
  Check, 
  ChevronRight,
  TrendingDown,
  TrendingUp,
  UserPlus
} from 'lucide-react';
import confetti from 'canvas-confetti';
import { KhataCustomer, KhataTransaction, KhataTransactionType, AppSettings } from '../types';
import { 
  getKhataCustomers, 
  saveKhataCustomers, 
  getKhataTransactions, 
  saveKhataTransactions 
} from '../utils/storage';
import { formatIndianCurrency, formatDateTime, formatDate, formatTime } from '../utils/formatters';

interface KhataScreenProps {
  settings: AppSettings;
  onSuccessMessage: (msg: string) => void;
}

export const KhataScreen: React.FC<KhataScreenProps> = ({
  settings,
  onSuccessMessage
}) => {
  const [customers, setCustomers] = useState<KhataCustomer[]>([]);
  const [transactions, setTransactions] = useState<KhataTransaction[]>([]);
  const [searchQuery, setSearchQuery] = useState<string>('');
  const [selectedCustomerId, setSelectedCustomerId] = useState<string | null>(null);

  // Modals
  const [showAddCustomerModal, setShowAddCustomerModal] = useState<boolean>(false);
  const [showAddTxModal, setShowAddTxModal] = useState<boolean>(false);
  const [txType, setTxType] = useState<KhataTransactionType>('UDHAR');

  // New Customer Form State
  const [newCustName, setNewCustName] = useState<string>('');
  const [newCustPhone, setNewCustPhone] = useState<string>('');
  const [newCustAcc, setNewCustAcc] = useState<string>('');
  const [newCustAddress, setNewCustAddress] = useState<string>('');

  // New Transaction Form State
  const [txAmount, setTxAmount] = useState<string>('');
  const [txPaymentMode, setTxPaymentMode] = useState<'CASH' | 'UPI' | 'BANK' | 'OTHER'>('CASH');
  const [txRemark, setTxRemark] = useState<string>('');

  useEffect(() => {
    setCustomers(getKhataCustomers());
    setTransactions(getKhataTransactions());
  }, []);

  // Filtered customers
  const filteredCustomers = useMemo(() => {
    if (!searchQuery.trim()) return customers;
    const q = searchQuery.toLowerCase();
    return customers.filter(c => 
      c.name.toLowerCase().includes(q) || 
      c.mobile.includes(q) || 
      (c.accountNumber && c.accountNumber.toLowerCase().includes(q))
    );
  }, [customers, searchQuery]);

  // Total ledger stats
  const totals = useMemo(() => {
    let totalJama = 0;
    let totalUdhar = 0;
    customers.forEach(c => {
      totalJama += c.totalJama || 0;
      totalUdhar += c.totalUdhar || 0;
    });
    const netBalance = totalUdhar - totalJama; // Positive means market owes you
    return { totalJama, totalUdhar, netBalance };
  }, [customers]);

  const selectedCustomer = customers.find(c => c.id === selectedCustomerId);

  const customerTransactions = useMemo(() => {
    if (!selectedCustomerId) return [];
    return transactions
      .filter(t => t.customerId === selectedCustomerId)
      .sort((a, b) => b.timestamp - a.timestamp);
  }, [transactions, selectedCustomerId]);

  // Add new customer
  const handleCreateCustomer = (e: React.FormEvent) => {
    e.preventDefault();
    if (!newCustName.trim()) {
      alert('Please enter customer name');
      return;
    }

    const newCust: KhataCustomer = {
      id: `cust_${Date.now()}`,
      name: newCustName.trim(),
      mobile: newCustPhone.trim() || '',
      accountNumber: newCustAcc.trim() || `KH-${Math.floor(100 + Math.random() * 900)}`,
      address: newCustAddress.trim() || '',
      createdAt: Date.now(),
      totalJama: 0,
      totalUdhar: 0,
      balance: 0
    };

    const updated = [newCust, ...customers];
    setCustomers(updated);
    saveKhataCustomers(updated);

    setNewCustName('');
    setNewCustPhone('');
    setNewCustAcc('');
    setNewCustAddress('');
    setShowAddCustomerModal(false);
    setSelectedCustomerId(newCust.id);
    onSuccessMessage(`Customer ${newCust.name} added!`);
  };

  // Add transaction (Jama / Udhar)
  const handleCreateTransaction = (e: React.FormEvent) => {
    e.preventDefault();
    const amt = parseFloat(txAmount);
    if (!amt || amt <= 0 || !selectedCustomerId) {
      alert('Please enter a valid amount');
      return;
    }

    const newTx: KhataTransaction = {
      id: `tx_${Date.now()}`,
      customerId: selectedCustomerId,
      type: txType,
      amount: amt,
      timestamp: Date.now(),
      paymentMode: txPaymentMode,
      remark: txRemark.trim() || (txType === 'JAMA' ? 'Payment Received' : 'Credit / Goods Given')
    };

    const updatedTransactions = [newTx, ...transactions];
    setTransactions(updatedTransactions);
    saveKhataTransactions(updatedTransactions);

    // Update customer balance
    const updatedCustomers = customers.map(c => {
      if (c.id !== selectedCustomerId) return c;
      const jama = txType === 'JAMA' ? c.totalJama + amt : c.totalJama;
      const udhar = txType === 'UDHAR' ? c.totalUdhar + amt : c.totalUdhar;
      return {
        ...c,
        totalJama: jama,
        totalUdhar: udhar,
        balance: udhar - jama
      };
    });

    setCustomers(updatedCustomers);
    saveKhataCustomers(updatedCustomers);

    setTxAmount('');
    setTxRemark('');
    setShowAddTxModal(false);
    try {
      confetti({ particleCount: 30, spread: 40 });
    } catch {}
    onSuccessMessage(`Recorded ${txType} of ${formatIndianCurrency(amt)}!`);
  };

  // Delete customer
  const handleDeleteCustomer = (id: string, name: string) => {
    if (confirm(`Are you sure you want to delete customer "${name}" and all their ledger history?`)) {
      const updatedCusts = customers.filter(c => c.id !== id);
      const updatedTxs = transactions.filter(t => t.customerId !== id);
      setCustomers(updatedCusts);
      saveKhataCustomers(updatedCusts);
      setTransactions(updatedTxs);
      saveKhataTransactions(updatedTxs);
      setSelectedCustomerId(null);
      onSuccessMessage(`Deleted ${name}`);
    }
  };

  // Send WhatsApp Reminder / Statement
  const handleSendWhatsApp = (cust: KhataCustomer) => {
    let msg = `*KHATA STATEMENT - ${settings.shopName.toUpperCase()}*\n`;
    msg += `Brand: ${settings.ownerName} | @${settings.instagramHandle}\n`;
    msg += `Dear ${cust.name},\nHere is your Khata / Account summary as of ${new Date().toLocaleDateString('en-IN')}:\n\n`;
    msg += `Total Goods / Udhar: ${formatIndianCurrency(cust.totalUdhar)}\n`;
    msg += `Total Payment / Jama: ${formatIndianCurrency(cust.totalJama)}\n`;
    msg += `--------------------------\n`;
    if (cust.balance > 0) {
      msg += `*PENDING BALANCE DUE: ${formatIndianCurrency(cust.balance)}*\n`;
      msg += `Please clear your pending dues at the earliest. Thank you!`;
    } else if (cust.balance < 0) {
      msg += `*ADVANCE BALANCE: ${formatIndianCurrency(Math.abs(cust.balance))}*\n`;
    } else {
      msg += `*STATUS: ALL DUES CLEARED (₹0)*\n`;
    }

    const cleanPhone = cust.mobile.replace(/[^0-9]/g, '');
    const phone = cleanPhone.length === 10 ? `91${cleanPhone}` : cleanPhone;
    if (phone) {
      window.open(`https://wa.me/${phone}?text=${encodeURIComponent(msg)}`, '_blank');
    } else {
      window.open(`https://wa.me/?text=${encodeURIComponent(msg)}`, '_blank');
    }
  };

  return (
    <div className="pb-36 pt-1 max-w-2xl mx-auto space-y-3">
      {/* KHATA DASHBOARD STATS CARD */}
      <div className="bg-slate-900/90 border border-slate-800 rounded-2xl p-3 sm:p-4 shadow-sm">
        <div className="text-xs font-bold text-slate-400 uppercase tracking-wider mb-2.5 flex items-center justify-between">
          <span>Khata Ledger Overview</span>
          <span className="text-[10px] text-emerald-400 font-mono">{customers.length} Accounts</span>
        </div>

        <div className="grid grid-cols-3 gap-2">
          {/* TOTAL JAMA (Credit received) */}
          <div className="bg-emerald-950/40 border border-emerald-800/40 rounded-xl p-2.5 text-center">
            <div className="flex items-center justify-center gap-1 text-[11px] font-bold text-emerald-400 mb-0.5">
              <TrendingUp className="w-3.5 h-3.5" />
              <span>TOTAL JAMA</span>
            </div>
            <div className="font-mono font-black text-sm sm:text-base text-emerald-300">
              {formatIndianCurrency(totals.totalJama, settings.currencySymbol)}
            </div>
            <span className="text-[9px] text-emerald-500/80 block">Received</span>
          </div>

          {/* TOTAL UDHAR (Debit given) */}
          <div className="bg-rose-950/40 border border-rose-800/40 rounded-xl p-2.5 text-center">
            <div className="flex items-center justify-center gap-1 text-[11px] font-bold text-rose-400 mb-0.5">
              <TrendingDown className="w-3.5 h-3.5" />
              <span>TOTAL UDHAR</span>
            </div>
            <div className="font-mono font-black text-sm sm:text-base text-rose-300">
              {formatIndianCurrency(totals.totalUdhar, settings.currencySymbol)}
            </div>
            <span className="text-[9px] text-rose-500/80 block">Given Credit</span>
          </div>

          {/* NET BALANCE */}
          <div className="bg-amber-950/30 border border-amber-800/40 rounded-xl p-2.5 text-center">
            <div className="text-[11px] font-bold text-amber-300 mb-0.5">
              NET MARKET DUE
            </div>
            <div className="font-mono font-black text-sm sm:text-base text-amber-300">
              {formatIndianCurrency(totals.netBalance, settings.currencySymbol)}
            </div>
            <span className="text-[9px] text-amber-400/80 block">You Will Get</span>
          </div>
        </div>
      </div>

      {/* Customer Detailed View Modal or Section */}
      {selectedCustomer ? (
        <div className="bg-slate-900/90 border border-slate-800 rounded-2xl p-4 shadow-lg space-y-3 animate-in fade-in duration-150">
          {/* Top customer header */}
          <div className="flex items-start justify-between border-b border-slate-800 pb-3">
            <div>
              <div className="flex items-center gap-2">
                <button
                  onClick={() => setSelectedCustomerId(null)}
                  className="text-xs text-slate-400 hover:text-white underline font-semibold mr-1"
                >
                  ← All Customers
                </button>
                <h3 className="text-base font-extrabold text-white">
                  {selectedCustomer.name}
                </h3>
              </div>
              <div className="flex items-center gap-3 text-xs text-slate-400 mt-1 font-mono">
                {selectedCustomer.mobile && (
                  <span className="flex items-center gap-1">
                    <Phone className="w-3 h-3 text-slate-400" />
                    {selectedCustomer.mobile}
                  </span>
                )}
                {selectedCustomer.accountNumber && (
                  <span className="text-slate-400">
                    A/C: {selectedCustomer.accountNumber}
                  </span>
                )}
              </div>
            </div>

            <div className="flex items-center gap-1.5">
              <button
                onClick={() => handleSendWhatsApp(selectedCustomer)}
                className="p-2 rounded-xl bg-emerald-800/80 hover:bg-emerald-700 text-white transition-all"
                title="Send WhatsApp Reminder"
              >
                <Send className="w-4 h-4" />
              </button>
              <button
                onClick={() => handleDeleteCustomer(selectedCustomer.id, selectedCustomer.name)}
                className="p-2 rounded-xl bg-rose-900/40 hover:bg-rose-800 text-rose-300 transition-all"
                title="Delete Customer"
              >
                <Trash2 className="w-4 h-4" />
              </button>
            </div>
          </div>

          {/* Customer Balance Banner */}
          <div className={`p-3 rounded-xl border flex items-center justify-between ${
            selectedCustomer.balance > 0 
              ? 'bg-rose-950/40 border-rose-800/50' 
              : selectedCustomer.balance < 0 
                ? 'bg-emerald-950/40 border-emerald-800/50' 
                : 'bg-slate-850 border-slate-700'
          }`}>
            <div>
              <span className="text-xs font-bold text-slate-400 uppercase tracking-wider block">
                {selectedCustomer.balance > 0 ? "Customer Will Give You (Due)" : selectedCustomer.balance < 0 ? "You Will Give Customer" : "Account Settled"}
              </span>
              <span className="font-mono font-black text-2xl text-amber-300">
                {formatIndianCurrency(Math.abs(selectedCustomer.balance), settings.currencySymbol)}
              </span>
            </div>

            <div className="text-right text-xs space-y-0.5">
              <div className="text-emerald-400 font-mono">
                Jama: {formatIndianCurrency(selectedCustomer.totalJama)}
              </div>
              <div className="text-rose-400 font-mono">
                Udhar: {formatIndianCurrency(selectedCustomer.totalUdhar)}
              </div>
            </div>
          </div>

          {/* JAMA / UDHAR Action Buttons */}
          <div className="grid grid-cols-2 gap-2.5">
            <button
              onClick={() => {
                setTxType('JAMA');
                setShowAddTxModal(true);
              }}
              className="py-3 rounded-xl bg-emerald-700 hover:bg-emerald-600 active:scale-95 text-white font-extrabold text-sm flex items-center justify-center gap-2 shadow-lg shadow-emerald-950/50 transition-all border border-emerald-500/40"
            >
              <ArrowDownLeft className="w-5 h-5 text-emerald-200" />
              <span>+ JAMA / YOU RECEIVED</span>
            </button>

            <button
              onClick={() => {
                setTxType('UDHAR');
                setShowAddTxModal(true);
              }}
              className="py-3 rounded-xl bg-rose-700 hover:bg-rose-600 active:scale-95 text-white font-extrabold text-sm flex items-center justify-center gap-2 shadow-lg shadow-rose-950/50 transition-all border border-rose-500/40"
            >
              <ArrowUpRight className="w-5 h-5 text-rose-200" />
              <span>- UDHAR / YOU GAVE</span>
            </button>
          </div>

          {/* Transaction History for Customer */}
          <div className="space-y-2 pt-2">
            <div className="text-xs font-bold text-slate-400 uppercase tracking-wider">
              Ledger Transactions ({customerTransactions.length})
            </div>

            {customerTransactions.length === 0 ? (
              <div className="text-center py-6 text-xs text-slate-500 bg-slate-850 rounded-xl">
                No entries yet for this customer. Tap + JAMA or - UDHAR above.
              </div>
            ) : (
              <div className="space-y-2 max-h-72 overflow-y-auto pr-1">
                {customerTransactions.map(tx => (
                  <div
                    key={tx.id}
                    className="p-2.5 bg-slate-850 border border-slate-750 rounded-xl flex items-center justify-between"
                  >
                    <div className="flex items-center gap-2.5">
                      <div className={`p-2 rounded-lg ${
                        tx.type === 'JAMA' ? 'bg-emerald-950 text-emerald-400' : 'bg-rose-950 text-rose-400'
                      }`}>
                        {tx.type === 'JAMA' ? <ArrowDownLeft className="w-4 h-4" /> : <ArrowUpRight className="w-4 h-4" />}
                      </div>
                      <div>
                        <div className="text-xs font-bold text-white">
                          {tx.remark || (tx.type === 'JAMA' ? 'Jama' : 'Udhar')}
                        </div>
                        <div className="text-[10px] text-slate-400 font-mono">
                          {formatDateTime(tx.timestamp)} • <span className="text-slate-300 font-semibold">{tx.paymentMode}</span>
                        </div>
                      </div>
                    </div>

                    <div className="text-right">
                      <div className={`font-mono font-bold text-sm ${
                        tx.type === 'JAMA' ? 'text-emerald-400' : 'text-rose-400'
                      }`}>
                        {tx.type === 'JAMA' ? '+' : '-'} {formatIndianCurrency(tx.amount, settings.currencySymbol)}
                      </div>
                      <span className={`text-[9px] uppercase font-bold px-1.5 py-0.2 rounded ${
                        tx.type === 'JAMA' ? 'bg-emerald-900/40 text-emerald-300' : 'bg-rose-900/40 text-rose-300'
                      }`}>
                        {tx.type}
                      </span>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      ) : (
        /* Customer List View */
        <div className="space-y-3">
          {/* Search bar & Add Customer button */}
          <div className="flex gap-2">
            <div className="relative flex-1">
              <Search className="w-4 h-4 absolute left-3 top-3 text-slate-400" />
              <input
                type="text"
                placeholder="Search by customer name, phone, or A/C..."
                value={searchQuery}
                onChange={e => setSearchQuery(e.target.value)}
                className="w-full pl-9 pr-3 py-2 bg-slate-900 border border-slate-800 rounded-xl text-white placeholder-slate-500 text-sm focus:outline-none focus:border-emerald-500"
              />
            </div>

            <button
              onClick={() => setShowAddCustomerModal(true)}
              className="px-3.5 py-2 bg-emerald-700 hover:bg-emerald-600 active:scale-95 text-white font-bold text-xs rounded-xl flex items-center gap-1.5 shadow-md shadow-emerald-950/40 transition-all flex-shrink-0"
            >
              <UserPlus className="w-4 h-4" />
              <span>Add Customer</span>
            </button>
          </div>

          {/* Customer Cards List */}
          <div className="space-y-2">
            {filteredCustomers.length === 0 ? (
              <div className="text-center py-10 bg-slate-900 border border-slate-800 rounded-2xl p-4">
                <User className="w-10 h-10 text-slate-600 mx-auto mb-2" />
                <p className="text-sm text-slate-400 font-medium">No customers found</p>
                <p className="text-xs text-slate-500 mt-1">Tap 'Add Customer' to start recording Jama / Udhar</p>
              </div>
            ) : (
              filteredCustomers.map(cust => (
                <div
                  key={cust.id}
                  onClick={() => setSelectedCustomerId(cust.id)}
                  className="p-3 bg-slate-900 hover:bg-slate-850 border border-slate-800 hover:border-slate-700 rounded-2xl flex items-center justify-between cursor-pointer transition-all shadow-sm active:scale-[0.99]"
                >
                  <div className="flex items-center gap-3">
                    <div className="w-10 h-10 rounded-xl bg-emerald-950 border border-emerald-700/40 flex items-center justify-center font-bold text-emerald-300 text-sm">
                      {cust.name.substring(0, 2).toUpperCase()}
                    </div>
                    <div>
                      <h4 className="text-sm font-bold text-white">
                        {cust.name}
                      </h4>
                      <div className="flex items-center gap-2 text-xs text-slate-400 font-mono">
                        {cust.mobile && <span>{cust.mobile}</span>}
                        {cust.accountNumber && <span>• {cust.accountNumber}</span>}
                      </div>
                    </div>
                  </div>

                  <div className="flex items-center gap-2">
                    <div className="text-right">
                      <div className={`font-mono font-extrabold text-sm sm:text-base ${
                        cust.balance > 0 
                          ? 'text-rose-400' 
                          : cust.balance < 0 
                            ? 'text-emerald-400' 
                            : 'text-slate-400'
                      }`}>
                        {formatIndianCurrency(Math.abs(cust.balance), settings.currencySymbol)}
                      </div>
                      <span className={`text-[10px] font-bold ${
                        cust.balance > 0 
                          ? 'text-rose-400' 
                          : cust.balance < 0 
                            ? 'text-emerald-400' 
                            : 'text-slate-500'
                      }`}>
                        {cust.balance > 0 ? "You'll Get" : cust.balance < 0 ? "You'll Give" : "Settled"}
                      </span>
                    </div>
                    <ChevronRight className="w-4 h-4 text-slate-500" />
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      )}

      {/* MODAL: ADD NEW CUSTOMER */}
      {showAddCustomerModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/80 backdrop-blur-sm animate-in fade-in duration-200">
          <div className="bg-slate-900 border border-slate-700 rounded-2xl w-full max-w-md shadow-2xl overflow-hidden">
            <div className="px-4 py-3.5 bg-emerald-950/90 border-b border-emerald-800/40 flex items-center justify-between">
              <h3 className="text-base font-bold text-white flex items-center gap-2">
                <UserPlus className="w-4 h-4 text-emerald-400" /> Add New Customer
              </h3>
              <button
                onClick={() => setShowAddCustomerModal(false)}
                className="text-slate-400 hover:text-white"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <form onSubmit={handleCreateCustomer} className="p-4 space-y-3">
              <div>
                <label className="text-xs font-semibold text-slate-300 block mb-1">Customer Full Name *</label>
                <input
                  type="text"
                  required
                  placeholder="e.g. Ramesh Patel"
                  value={newCustName}
                  onChange={e => setNewCustName(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm focus:outline-none focus:border-emerald-500"
                />
              </div>

              <div>
                <label className="text-xs font-semibold text-slate-300 block mb-1">Mobile Number (10 Digits)</label>
                <input
                  type="tel"
                  placeholder="9876543210"
                  value={newCustPhone}
                  onChange={e => setNewCustPhone(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm focus:outline-none focus:border-emerald-500"
                />
              </div>

              <div className="grid grid-cols-2 gap-2">
                <div>
                  <label className="text-xs font-semibold text-slate-300 block mb-1">Khata / Account No</label>
                  <input
                    type="text"
                    placeholder="e.g. A-101"
                    value={newCustAcc}
                    onChange={e => setNewCustAcc(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm focus:outline-none focus:border-emerald-500 font-mono"
                  />
                </div>
                <div>
                  <label className="text-xs font-semibold text-slate-300 block mb-1">City / Address</label>
                  <input
                    type="text"
                    placeholder="Gorakhpur"
                    value={newCustAddress}
                    onChange={e => setNewCustAddress(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm focus:outline-none focus:border-emerald-500"
                  />
                </div>
              </div>

              <div className="pt-3 flex gap-2">
                <button
                  type="button"
                  onClick={() => setShowAddCustomerModal(false)}
                  className="flex-1 py-2.5 bg-slate-800 text-slate-300 font-bold rounded-xl text-sm"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="flex-1 py-2.5 bg-emerald-600 hover:bg-emerald-500 text-white font-bold rounded-xl text-sm shadow-md"
                >
                  Save Customer
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* MODAL: ADD JAMA / UDHAR TRANSACTION */}
      {showAddTxModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/80 backdrop-blur-sm animate-in fade-in duration-200">
          <div className="bg-slate-900 border border-slate-700 rounded-2xl w-full max-w-md shadow-2xl overflow-hidden">
            <div className={`px-4 py-3.5 border-b flex items-center justify-between ${
              txType === 'JAMA' 
                ? 'bg-emerald-950/90 border-emerald-800/40 text-emerald-300' 
                : 'bg-rose-950/90 border-rose-800/40 text-rose-300'
            }`}>
              <h3 className="text-base font-bold text-white flex items-center gap-2">
                {txType === 'JAMA' ? 'Enter Jama (Payment Received)' : 'Enter Udhar (Credit Given)'}
              </h3>
              <button
                onClick={() => setShowAddTxModal(false)}
                className="text-slate-400 hover:text-white"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <form onSubmit={handleCreateTransaction} className="p-4 space-y-3">
              <div>
                <label className="text-xs font-semibold text-slate-300 block mb-1">Amount (₹) *</label>
                <div className="relative">
                  <span className="absolute left-3 top-2.5 text-lg font-bold text-slate-400">₹</span>
                  <input
                    type="number"
                    required
                    step="any"
                    placeholder="0.00"
                    value={txAmount}
                    onChange={e => setTxAmount(e.target.value)}
                    className="w-full pl-8 pr-3 py-2 bg-white text-slate-950 font-mono font-bold text-xl rounded-xl border border-slate-300 focus:outline-none focus:ring-2 focus:ring-emerald-500"
                    autoFocus
                  />
                </div>
              </div>

              <div>
                <label className="text-xs font-semibold text-slate-300 block mb-1">Payment Mode</label>
                <div className="grid grid-cols-4 gap-1.5">
                  {(['CASH', 'UPI', 'BANK', 'OTHER'] as const).map(mode => (
                    <button
                      key={mode}
                      type="button"
                      onClick={() => setTxPaymentMode(mode)}
                      className={`py-1.5 text-xs font-bold rounded-lg border transition-all ${
                        txPaymentMode === mode
                          ? 'bg-emerald-600 text-white border-emerald-500 shadow-sm'
                          : 'bg-slate-800 text-slate-400 border-slate-700'
                      }`}
                    >
                      {mode}
                    </button>
                  ))}
                </div>
              </div>

              <div>
                <label className="text-xs font-semibold text-slate-300 block mb-1">Remark / Item Note</label>
                <input
                  type="text"
                  placeholder="e.g. Cash received, ration items, bill payment"
                  value={txRemark}
                  onChange={e => setTxRemark(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm focus:outline-none focus:border-emerald-500"
                />
              </div>

              <div className="pt-3 flex gap-2">
                <button
                  type="button"
                  onClick={() => setShowAddTxModal(false)}
                  className="flex-1 py-2.5 bg-slate-800 text-slate-300 font-bold rounded-xl text-sm"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className={`flex-1 py-2.5 font-bold rounded-xl text-sm shadow-md text-white ${
                    txType === 'JAMA' ? 'bg-emerald-600 hover:bg-emerald-500' : 'bg-rose-600 hover:bg-rose-500'
                  }`}
                >
                  Save Entry
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
